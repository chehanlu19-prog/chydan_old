package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:支付分账
 * @Auther: li.xiang
 * @create: 2021/12/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundSplitManage {


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogRefundService orderLogRefundService;
	/**
	 * 	退款分账 总流程
	 * 	退款备付金->商户收款账户
	 * 	退款备付金->资方收款账户
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public Map refundSplitDetail(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		log.info("退款分账开始");
		//通道余额转账参数列表
		List<OrderLogSplit> galleryList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookList = new ArrayList<>();
		Map splitMap = new HashMap();
		//查询支付的账簿信息 收款账簿+退款备付金账簿+营销账簿+平台收款账户
		R mchResult = accountManage.queryElecBook(orderLogPay, OrderTypeEnum.REFUND.getCode());//退款
		if (mchResult.isFail()) {
			throw new OrderException("调账户中心查询账簿信息返回结果：{}",mchResult.getMsg());
		}
		List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>) mchResult.getData();
		BookBatchQueryRespDto.ElecBookRespDto mchAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto mchRefundElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto funderElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList) {
			switch (elecBook.getBookType()) {
				case "01": //收款账户
					BeanUtils.copyProperties(elecBook, mchAcctElecBook);
					break;
				case "02":
					//订单总金额>退款备付金金额时，提示退款备付金余额不足
					if (orderLogRefund.getOrderSumAmt().compareTo(elecBook.getUsableAmt()) > 1) {
						log.info("退款备付金余额不足!");
						throw new OrderException("退款备付金余额不足!");
					}
					BeanUtils.copyProperties(elecBook, mchRefundElecBook);
					break;
				case "05":
					BeanUtils.copyProperties(elecBook, funderElecBook);
				default:
			}
		}

		//更新退款订单表分账状态为：分账中
		OrderLogRefund ordRefund = new OrderLogRefund();
		ordRefund.setSplitStatus(SplitStatusEnum.SPLITING.getCode());
		ordRefund.setUpdatedTime(LocalDateTime.now());
		if(!orderLogRefundService.updateById(ordRefund)){
			log.info("更新退款订单号：【{}】的分账状态为分账中时，更新失败",ordRefund.getRefundId());
			throw new OrderException("更新退款订单分账状态失败");
		}
		//商户收款户分账 生成分账流水 退款备付金-》商户收款户
		OrderLogSplit mchRefund = executePaySplitDetail.splitCreate("04", orderLogPay.getOrderPayAmt(), orderLogRefund.getRefundId(), mchRefundElecBook, mchAcctElecBook);
		orderLogSplitService.saveInfo(mchRefund);
		if(mchRefund.getSplitStatus().equals(SplitStatusEnum.SPLIT_SUCCESS.getCode())){
			bookList.add(mchRefund);
		}
		OrderLogSplit funderRefundSplit = new OrderLogSplit();
		//若已分账则需等待资方分账 退垫资金额 退款备付金-》资金方账户
		if (orderLogPay.getFunderPayStatus().equals(FunderPayStatusEnum.ACCT_SUCCESS.getCode())) { //已记账
			funderRefundSplit = executePaySplitDetail.splitCreate("05", orderLogPay.getFunderPayAmt(), orderLogRefund.getRefundId(), mchRefundElecBook, funderElecBook);
			orderLogSplitService.saveInfo(funderRefundSplit);
			if(funderRefundSplit.getSplitStatus().equals(SplitStatusEnum.WAIT_SPLIT.getCode())){
				galleryList.add(funderRefundSplit);
				bookList.add(funderRefundSplit);
			}
		}else if(!orderLogPay.getFunderPayStatus().equals(FunderPayStatusEnum.WAIT_FUNDER_PAY.getCode())){
			log.info("需等待资方垫支完成才可进行退款分账操作！");
			throw new OrderException("需等待资方垫支完成才可进行退款分账操作");
		}
		splitMap.put("galleryList",galleryList);
		splitMap.put("bookList",bookList);
		splitMap.put("loanSplit",funderRefundSplit);

		//TODO 退营销分账 根据订单号查询营销

		// TODO 调营销中心 核销营销
		return splitMap;
	}


}
