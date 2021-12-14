package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CreatePaymentPlanReqDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
	private IntoFeign intoFeign;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CpcnServiceFeign cannelFeign;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;

	public void invokeLoan(){
		log.info("放款服务开始：");
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(), FunderPayStatusEnum.WAIT_FUNDER_PAY.getCode(),"");
		if(orderList.isEmpty()){
			log.info("未查询到可放款的订单列表！");
			return;
		}
		for(OrderLogPay ordPay :orderList){
			log.info("查询商户收款户账簿信息+商户对应的资金方账户信息");
			R mchResult = accountManage.queryLoanElecBook(ordPay);
			List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>)  mchResult.getData();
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
				return;
			}
			//生成订单通道流水信息
			OrderLogGallery orderLogGallery = orderLogGalleryDto(ordPay,mchAcctElecBook,funderElecBook);
			if(!orderLogGalleryService.saveInfo(orderLogGallery)){
				log.info("登记通道流水信息失败！");
				return;
			}
			//调信贷中心 生成借据还款计划
			CreatePaymentPlanReqDto reqDto = repaymentPlanCreateDto(ordPay);
			/*R loanResult =intoFeign.repaymentPlanCreate(reqDto);
			if(loanResult.isFail()){
				log.info("调信贷中心发起放款服务失败，失败原因：【{}】",loanResult.getMsg());
				return;
			}*/
			//更新通道流水状态为：支付中
			orderLogGalleryService.updateGalleryStatus(orderLogGallery, GalleryOrderStatusEnum.PAYTING.getCode());
			//调通道发起放款
			//余额转账
		/*	R fResult = cannelFeign.payApi(payApiDto(orderLogGallery));
			if(fResult.isFail()){
				log.info("调通道余额转账，发起放款失败，失败原因：【{}】",loanResult.getMsg());
				return;
			}*/
			//todo 模拟返回 通道转账结果
			PayApiResDto resDto = new PayApiResDto();
			resDto.setAmount("100");
			resDto.setStatus("30");//放款状态:10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭

			//更新通道流水状态 根据返回的结果，更新状态为3 支付成功或 4 支付失败
			if(resDto.getStatus().equals("40")){
				orderLogGallery.setTrxStatus("4");
			}else if(resDto.getStatus().equals("30")){
				orderLogGallery.setTrxStatus("3");
			}
			orderLogGallery.setActualAmt(new BigDecimal(resDto.getAmount()));
			orderLogGallery.setUpdatedTime(LocalDateTime.now());
			orderLogGalleryService.updateById(orderLogGallery);
			//去账户中心记账
			if (resDto.getStatus().equals("30")){
				accountManage.loanBookKeeping(orderLogGallery);
			}
			// todo 通知信贷中心放款成功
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

	public CreatePaymentPlanReqDto repaymentPlanCreateDto(OrderLogPay ordPay){
		CreatePaymentPlanReqDto reqDto = new CreatePaymentPlanReqDto();
		BeanUtils.copyProperties(ordPay,reqDto);
		reqDto.setGalleryName("");
		reqDto.setRuleId(ordPay.getRuleId());
		reqDto.setPayAmount(ordPay.getOrderPayAmt());
		reqDto.setLoanDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		reqDto.setBorrowDate(ordPay.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		return reqDto;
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

}
