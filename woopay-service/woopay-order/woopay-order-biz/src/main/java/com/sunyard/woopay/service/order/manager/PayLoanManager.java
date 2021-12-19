package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustLoanNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:支付放款
 * @Auther: li.xiang
 * @create: 2021/12/7
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayLoanManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private SplitAcctDetail splitAcctDetail;

	@Autowired
	private CpcnServiceFeign cannelFeign;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;
	private final OrderLogSplitService orderLogSplitService;

	public void invokeLoan(){
		log.info("放款服务开始：");
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(), FunderPayStatusEnum.WAIT_FUNDER_PAY.getCode(),"","");
		if(orderList.isEmpty()){
			log.info("未查询到可放款的订单列表！");
			return;
		}
		for(OrderLogPay ordPay :orderList){
			log.info("查询商户收款户账簿信息+商户对应的资金方账户信息");
			R mchResult = accountManage.queryLoanElecBook(ordPay);
			if(!mchResult.isSuccess()){
				log.info("查询账簿信息失败：{}",mchResult.getMsg());
				continue;
			}
			List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>)  mchResult.getData();
			log.info("查询账簿信息返回结果：{}",mElecBookList);
			BookBatchQueryRespDto.ElecBookRespDto mchAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
			BookBatchQueryRespDto.ElecBookRespDto funderElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
			for (BookBatchQueryRespDto.ElecBookRespDto elecBook: mElecBookList) {
				switch (elecBook.getBookType()) {
					case "01": //收款账户
						BeanUtils.copyProperties(elecBook, mchAcctElecBook);
						break;
					case "05"://资方账户
						BeanUtils.copyProperties(elecBook, funderElecBook);
						break;
					default:
				}
			}
			//更新订单表放款状态为：放款中
			ordPay.setFunderPayStatus(FunderPayStatusEnum.FUNDER_PAYING.getCode());//1 待垫资、2 垫资中  3 已垫资
			if(!orderLogPayService.updateById(ordPay)){
				log.info("更新订单号：【{}】的订单状态为放款中时，更新失败",ordPay.getOrderId());
				continue;
			}
			//生成分账流水信息
			List<OrderLogSplit> bookList = new ArrayList<>();
			BigDecimal funderPayAmt = ordPay.getOrderSumAmt().subtract(ordPay.getOrderPayAmt());
			OrderLogSplit platSplit = splitAcctDetail.splitCreate("02",funderPayAmt,ordPay.getOrderId(),funderElecBook,mchAcctElecBook);
			if(!orderLogSplitService.saveInfo(platSplit)){
				log.info("登记分账流水信息失败！");
				continue;
			}
			bookList.add(platSplit);
			//生成订单通道流水信息
			OrderLogGallery orderLogGallery = orderLogGalleryDto(ordPay,mchAcctElecBook,funderElecBook);
			if(!orderLogGalleryService.saveInfo(orderLogGallery)){
				log.info("登记通道流水信息失败！");
				continue;
			}
			//更新分账流水状态为：分账中
			orderLogSplitService.updateSplitStatus(platSplit, SplitStatusEnum.SPLITING.getCode());
			//更新通道流水状态为：支付中
			orderLogGalleryService.updateGalleryStatus(orderLogGallery, GalleryOrderStatusEnum.PAYTING.getCode());

			PayApiDto payApiDto =payApiDto(orderLogGallery);
			log.info("调通道【余额转账】发起放款入参：{}",payApiDto);
			R fResult = cannelFeign.payApi(payApiDto(orderLogGallery), SecurityConstants.FROM_IN);
			log.info("调通道【余额转账】发起放款出参：{}",fResult);
			if(fResult.isFail()){
				log.info("调通道余额转账，发起放款失败，失败原因：【{}】",fResult.getMsg());
				return;
			}
			PayApiResDto resDto = ConvertUtils.convertData(fResult.getData(),PayApiResDto.class);
			//更新通道流水状态 根据返回的结果，更新状态为3 支付成功或 4 支付失败
			if(resDto.getStatus().equals("40") || resDto.getStatus().equals("50")){
				orderLogGallery.setTrxStatus("4");
			}else if(resDto.getStatus().equals("30")){
				orderLogGallery.setTrxStatus("3");
			}
			orderLogGallery.setRespCode(resDto.getResponseCode());
			orderLogGallery.setRespMsg(resDto.getResponseMessage());
			//调放款成功通知服务
			loanNotice(orderLogGallery,bookList,ordPay);
		}
	}

	public OrderLogGallery orderLogGalleryDto(OrderLogPay ordPay,BookBatchQueryRespDto.ElecBookRespDto fBook, BookBatchQueryRespDto.ElecBookRespDto mBook){
		//登记通道流水表
		OrderLogGallery orderLogGallery = new OrderLogGallery();
		orderLogGallery.setOrderId(ordPay.getOrderId());
		orderLogGallery.setOrderType(OrderTypeEnum.LOAN.getCode());//放款
		orderLogGallery.setGalleryOrderId(sequence.nextNo());
		orderLogGallery.setPyerId(fBook.getOutUserId());
		orderLogGallery.setPyerNo(fBook.getBlngSrcId());
		orderLogGallery.setPyerName(fBook.getAcctName());
		orderLogGallery.setPyeeId(mBook.getOutUserId());
		orderLogGallery.setPyeeNo(mBook.getBlngSrcId());
		orderLogGallery.setPyeeName(mBook.getAcctName());
		orderLogGallery.setAmt(ordPay.getOrderSumAmt().subtract(ordPay.getOrderPayAmt()));//总金额-应付金额
		return orderLogGallery;
	}

	public PayApiDto payApiDto(OrderLogGallery orderLogGallery){
		PayApiDto payApiDto = new PayApiDto();
		payApiDto.setTxSN(sequence.nextNo());//交易流水号
		payApiDto.setPayerUserID(orderLogGallery.getPyerId());//付款用户id
		payApiDto.setPayeeUserID(orderLogGallery.getPyeeId());//收款用户id
		payApiDto.setPayeeAccountNumber("");//收款用户账号
		payApiDto.setPaymentWay("00");//00=余额支付
		payApiDto.setNoticeURL("");//后台通知地址
		payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
		payApiDto.setAmount(orderLogGallery.getAmt().toString());//放款金额
		return payApiDto;
	}

	/**
	 * 放款结果通知服务
	 * @return
	 */
	public void loanNotice(OrderLogGallery orderLogGallery, List<OrderLogSplit> bookList,OrderLogPay ordPay){

		//更新通道状态：支付成功，支付失败
		orderLogGalleryService.updateGalleryStatus(orderLogGallery,orderLogGallery.getTrxStatus());
		//更新分账流水状态为：分账成功，分账失败
		OrderLogSplit orderLogSplit = bookList.get(0);
		orderLogSplit.setRespCode(orderLogGallery.getRespCode());
		orderLogSplit.setRespMsg(orderLogGallery.getRespMsg());
		orderLogSplitService.updateSplitStatus(orderLogSplit, orderLogGallery.getTrxStatus());
		boolean successFlag = orderLogGallery.getTrxStatus().equals("3");
		if (successFlag){
			//调账户中心-资金分账
			if(!accountManage.tradeAcctSplit(bookList)){
				return;
			}
			//更新分账流水状态 已记账
			orderLogSplitService.updateSplitStatus(bookList.get(0), SplitStatusEnum.ACCT_SUCCESS.getCode());
			//更新支付订单表的订单状态为：已垫资
			OrderLogPay orderLogPay = new OrderLogPay();
			orderLogPay.setFunderPayStatus(FunderPayStatusEnum.ACCT_SUCCESS.getCode());
			orderLogPay.setOrderId(orderLogGallery.getOrderId());
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			orderLogPayService.updateById(orderLogPay);

			//调信贷中心 放款结果通知
			R loanResult =intoFeign.loanNotify(loanNotifyReqDto(ordPay,orderLogGallery));
			log.info("调信贷中心发起放款服务返回结果：【{}】",loanResult);
			if(!loanResult.isSuccess()){
				log.info("调信贷中心发起放款服务失败，失败原因：【{}】",loanResult.getMsg());
				return;
			}
			orderLogPay.setOrderId(orderLogGallery.getOrderId());
			orderLogPay.setIouCreateStatus("3");//1 全额无借据、2 未生成、3 已生成
			orderLogPay.setQuotaUpdateStatus("02");//00 额度冻结、01 取消冻结、02 额度扣除
			orderLogPay.setIouId("");
			orderLogPay.setIouSumAmt(orderLogGallery.getAmt());
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			orderLogPayService.updateById(orderLogPay);
		}
	}

	public CustLoanNotifyReqDto loanNotifyReqDto(OrderLogPay ordPay, OrderLogGallery galleryOrder){
		CustLoanNotifyReqDto reqDto = new CustLoanNotifyReqDto();
		BeanUtils.copyProperties(ordPay,reqDto);
		reqDto.setGalleryName("");
		reqDto.setGalleryOrderId(galleryOrder.getGalleryOrderId());
		reqDto.setBorrowDate(ordPay.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		reqDto.setLoanAmt(galleryOrder.getAmt().toString());
		JSONUtil.toJsonStr(ordPay.getStageInfo());
		//分期信息
		if(StringUtils.isNotEmpty(ordPay.getStageInfo())){
			List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = JSONUtil.toList(ordPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			reqDto.setRepayList(stageInfoDtos);
		}
		return reqDto;
	}
}
