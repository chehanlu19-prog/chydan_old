package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitTypeEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.schedule.PaySplitSchedule;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description:执行放款
 * @Auther: li.xiang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecutePayLoan {

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogSplitService orderLogSplitService;

	@Klock(keys = {"#ordPay.orderId"})
	@Transactional(rollbackFor = {Exception.class} )
	public OrderLogSplit executePayLoan(OrderLogPay ordPay) {
		log.info("查询商户收款户账簿信息+商户对应的资金方账户信息");
		//查询订单分账流水 --add by ali.lv
		QueryWrapper splitQuery = new QueryWrapper();
		splitQuery.eq("order_id",ordPay.getOrderId());
		splitQuery.eq("split_type", SplitTypeEnum.FUN_LEND.getCode());
		OrderLogSplit splitLog = orderLogSplitService.getOne(splitQuery);
		if(null != splitLog){
			log.info("该订单资方已经完成放款");
			return splitLog;
		}
		R mchResult = accountManage.queryLoanElecBook(ordPay);
		if(!mchResult.isSuccess()){
			throw new OrderException("查询账簿信息失败:"+mchResult.getMsg());
		}
		List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>)  mchResult.getData();
		log.info("查询账簿信息返回结果：{}",mElecBookList);
		BookBatchQueryRespDto.ElecBookRespDto mchAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto funderElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		for (BookBatchQueryRespDto.ElecBookRespDto elecBook: mElecBookList) {
			switch (elecBook.getBookType()) {
				case "07": //商户在途账户
					mchAcctElecBook = elecBook;
					break;
				case "05"://资方账户
					funderElecBook = elecBook;
					break;
				default:
			}
		}
		if(funderElecBook.getUsableAmt().compareTo(BigDecimal.ZERO)<=0){
			log.info("资方账户【{}】余额不足，放款失败！",funderElecBook.getOutAcctNo());
			throw new OrderException("资方账户【"+funderElecBook.getOutAcctNo()+"】余额不足，放款失败！");
		}
		//更新订单表放款状态为：放款中
		OrderLogPay updateLoanStatus = new OrderLogPay();
		updateLoanStatus.setFunderPayStatus(FunderPayStatusEnum.FUNDER_PAYING.getCode());//1 待垫资、2 垫资中  3 已垫资
		updateLoanStatus.setUpdatedTime(LocalDateTime.now());
		updateLoanStatus.setOrderId(ordPay.getOrderId());
		if(!orderLogPayService.updateById(updateLoanStatus)){
			log.info("更新订单号：【{}】的订单状态为放款中时，更新失败",ordPay.getOrderId());
			throw new OrderException("更新订单号：【{"+ordPay.getOrderId()+"}】的订单状态为放款中时，更新失败");
		}
		//生成放款分账流水
		OrderLogSplit platSplit = executePaySplitDetail.splitCreate("02",ordPay.getFunderPayAmt(),ordPay.getOrderId(),funderElecBook,mchAcctElecBook);
		//更新分账流水状态为：分账中
		boolean updateSplitFlag = orderLogSplitService.updateSplitStatus(platSplit, SplitStatusEnum.SPLITING.getCode());
		if(!updateSplitFlag){
			log.info("更新分账流水状态失败！");
			throw new OrderException("更新分账流水状态失败");
		}
		PayApiDto payApiDto = paySplitSchedule.payApiDto(platSplit);
		log.info("调通道【余额转账】发起放款入参：{}",payApiDto);
		R fResult = cannelFeign.payApi(payApiDto,SecurityConstants.FROM_IN);
		log.info("调通道【余额转账】发起放款出参：{}",fResult);
		if(fResult.isFail()){
			log.info("调通道余额转账失败原因：【{}】",fResult.getMsg());
			throw new OrderException("调通道余额转账失败："+fResult.getMsg());
		}
		PayApiResDto resDto = ConvertUtils.convertData(fResult.getData(),PayApiResDto.class);
		//更新通道流水状态 根据返回的结果，更新状态为3 支付成功或 4 支付失败
		if(resDto.getStatus().equals("40") || resDto.getStatus().equals("50")){
			platSplit.setSplitStatus("4");
		}else if(resDto.getStatus().equals("30")){
			platSplit.setSplitStatus("3");
		}
		platSplit.setTrxPayTime(resDto.getResponseTime());
		platSplit.setRespCode(resDto.getResponseCode());
		platSplit.setRespMsg(resDto.getResponseMessage());
		return platSplit;
	}

}
