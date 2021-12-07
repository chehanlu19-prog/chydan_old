package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.exchange.dto.OrderPayReqDto;
import com.sunyard.woopay.exchange.dto.OrderPayRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.GalleryCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.util.GUIDGenerator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 通道订单创建
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("orderPayService")
public class OrderPayServiceImpl extends AbstractCommonReqService<OrderPayReqDto> {

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private OrderLogPayMapper orderLogPayMapper;

	@Autowired(required = false)
	private CpcnServiceFeign cpcnServiceFeign;

	@Override
	public void bizValidate(ApiReqDto request , OrderPayReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderPayReqDto reqContentDto, Map<String, Object> context) {
		//校验订单信息
		OrderLogPay orderLogPay = validateOrderInfo(reqContentDto);
		//调订单中心进行订单信息更新和生成（分账信息、商户客户额度冻结）
		//分期支付时冻结额度信息
		if(orderLogPay.getBizType() == "01"){
			freezeRuota(orderLogPay);
		}
		//调通道前置发起支付
		/*R r  = customerPay(reqContentDto,orderLogPay);*/
		R r  = null;
		//组装返回报文信息
		PayApiResDto payApiResDto = (PayApiResDto) r.getData();
		OrderPayRespDto orderPayRespDto = new OrderPayRespDto();
		String responseCode = payApiResDto.getResponseCode();
		String status = payApiResDto.getStatus();//支付状态:10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭
		log.debug("支付通道返回信息:【响应编码{},支付状态{}】", responseCode, status);
		if(r.getCode() == 1 || responseCode != "2000" || status == "40" || status == "50"){
			//支付通道下单失败
			orderPayRespDto.setResult("F");//处理结果
			orderPayRespDto.setResultMsg(r.getMsg());//结果描述
		}else{
			//支付通道下单成功
			orderPayRespDto.setResult("S");//处理结果
			orderPayRespDto.setResultMsg(r.getMsg());//结果描述
			orderPayRespDto.setPrepayId(payApiResDto.getEBankPayURL());//支付指令串
			orderPayRespDto.setReturnUrl(orderLogPay.getReturnUrl());//返回地址
			orderPayRespDto.setQuitUrl(orderLogPay.getQuitUrl());//中断地址
		}
		return ApiRespDto.success(ResponseDto.successResp(orderPayRespDto));
	}




	/**
	 * 校验订单信息
	 */
	private OrderLogPay validateOrderInfo(OrderPayReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.debug("请求订单服务查询支付订单信息：【平台订单号{}】", reqContentDto.getOrderId());
		//查询表中的订单信息
		OrderLogPay orderLogPay = null;
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		if(r == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}else if(r.getCode() != 1){
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
		}else{
			orderLogPay = ConvertUtils.convertData(r.getData(), OrderLogPay.class);
		}
		//校验查询出来的订单信息
		if(orderLogPay.getOrderStatus() != "00"){
			throw new OrderPayDealException(OrderPayDealError.ORDER_STATUS_ERROR);
		}
		if(orderLogPay.getOrderPayAmt() != reqContentDto.getPayAmt()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_PAY_AMT_ERROR);
		}
		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPay));
		//如果是支付单，则校验商户和客户的额度是否充足；如果是还款单付款，则去信贷中心查询借据和还款计划，确定可以还款
		if(orderLogPay.getBizType() == "01"){
			log.debug("进行分期支付，校验分期支付信息");
			orderLogPay = validateStagePayInfo(orderLogPay);
		}else if(orderLogPay.getBizType() == "02"){
			log.debug("进行还款，校验还款信息");
			orderLogPay = validateRepayInfo(orderLogPay);
		}else{
			log.debug("进行全额支付");
		}
		return orderLogPay;
	}

	/**
	 * 校验分期支付信息:校验商户和客户的额度是否充足
	 */
	private OrderLogPay validateStagePayInfo(OrderLogPay orderLogPay) {
		//商户额度
		CreditQuotaQueryReqDto merchantCreditQuotaQueryReqDto = new CreditQuotaQueryReqDto();
		merchantCreditQuotaQueryReqDto.setQueryType("M");
		merchantCreditQuotaQueryReqDto.setUserId(orderLogPay.getMerchantId());
		merchantCreditQuotaQueryReqDto.setOrderId(orderLogPay.getOrderId());
		ResponseDto<CreditQuotaQueryRespDto> responseMerchantDto = intoFeign.userCreditQuotaQuery(merchantCreditQuotaQueryReqDto);
		String merchantCanStage = responseMerchantDto.getBizContent().getCanStage();

		//客户额度
		CreditQuotaQueryReqDto customerCreditQuotaQueryReqDto = new CreditQuotaQueryReqDto();
		customerCreditQuotaQueryReqDto.setQueryType("C");
		customerCreditQuotaQueryReqDto.setUserId(orderLogPay.getCustomerId());
		customerCreditQuotaQueryReqDto.setOrderId(orderLogPay.getOrderId());
		ResponseDto<CreditQuotaQueryRespDto>  responseCustomerDto = intoFeign.userCreditQuotaQuery(customerCreditQuotaQueryReqDto);
		String customerCanStage = responseCustomerDto.getBizContent().getCanStage();

		//处理额度检查结果
		if(merchantCanStage != "Y" || customerCanStage != "Y"){
			//额度检查不通过，进行全额付款
			orderLogPay.setBizType("00");//支付类型--置为全额支付
			orderLogPay.setIouSumAmt(new BigDecimal(0));//借款总金额--置为0
			orderLogPay.setOrderPayAmt(orderLogPay.getOrderSumAmt());//应付总金额--置为订单总金额
			orderLogPay.setRuleId("");//分期规则编号--置为空
			//更新订单表
			int i = orderLogPayMapper.updateById(orderLogPay);
		}
		return orderLogPay;
	}

	/**
	 * 校验还款信息:去信贷中心查询借据和还款计划，确定可以还款
	 */
	private OrderLogPay validateRepayInfo(OrderLogPay orderLogPay) {
		//查询还款订单信息
		List<OrderLogPay> orderLogPayRepayList = new ArrayList<>();
		Map<String,Object> map = new HashMap<>();
		map.put("repayOriOrderId",orderLogPay.getOrderId());
		map.put("orderStatus","00");//查询已下单未支付的还款交易
		orderLogPayRepayList = orderLogPayMapper.selectByMap(map);
		if(orderLogPayRepayList == null || orderLogPayRepayList.size() == 0){
			//不存在需支付的还款订单信息
			throw new OrderPayDealException(OrderPayDealError.NO_SH_REPAY_ORDER_ERROR);
		}
		//查询借据和还款计划
		RepaymentPlanReqDto repaymentPlanReqDto = new RepaymentPlanReqDto();
		repaymentPlanReqDto.setOrderId(orderLogPay.getOrderId());
		repaymentPlanReqDto.setCustomerId(orderLogPay.getCustomerId());
		ResponseDto<List<RepayPlanListRespDto>> responseDto = intoFeign.repaymentPlanQueryInner(repaymentPlanReqDto);
		if(responseDto == null){
			//借据和还款计划查询失败
			throw new OrderPayDealException(OrderPayDealError.CREDIT_SERVICE_ERROR);
		}
		List<RepayPlanListRespDto> repaymentPlanList = responseDto.getBizContent();
		if(repaymentPlanList.size() == 0){
			//还款订单对应的借据和还款计划不存在
			throw new OrderPayDealException(OrderPayDealError.NO_REPAYMENT_PLAN_ERROR);
		}
		if(orderLogPayRepayList.size() != 1){
			//借据还款计划生成异常
			throw new OrderPayDealException(OrderPayDealError.REPAYMENT_PLAN_ERROR);
		}
		if(orderLogPayRepayList.size() != repaymentPlanList.size()){
			//借据还款计划生成和还款订单信息不一致
			throw new OrderPayDealException(OrderPayDealError.ORDER_INFO_AND_REPAYMENT_PLAN_ERROR);
		}
		return orderLogPay;
	}


	/**
	 * 冻结额度信息
	 */
	private void freezeRuota(OrderLogPay orderLogPay) {
		//调信贷接口进行额度冻结
		QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
		quotaChangeReqDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		quotaChangeReqDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
		quotaChangeReqDto.setChangeType("00");//变更类型-冻结
		quotaChangeReqDto.setChangeAmout(orderLogPay.getIouSumAmt());//变更金额
		R r = intoFeign.quotaChange(quotaChangeReqDto);
		if(r.getCode() == 1){
			throw new OrderPayDealException(OrderPayDealError.CREDIT_SERVICE_ERROR);
		}
		//通知订单中心更新额度冻结状态
		PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
		payOrderUpdateReqDto.setQuotaUpdateStatus("00");
		payOrderUpdateReqDto.setOrderId(orderLogPay.getOrderId());
		R result = woopayOrderFeign.updateById(payOrderUpdateReqDto);
		if(result.getCode() != 0){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
	}


	/**
	 * 去支付通道下支付单
	 */
	private R customerPay(OrderPayReqDto reqContentDto, OrderLogPay orderLogPay) throws Exception {
		PayApiDto payApiDto = new PayApiDto();
		//主要参数
		payApiDto.setInstitutionID("");//机构编号--由渠道前置设置
		payApiDto.setTxSN(GUIDGenerator.genGUID());//交易流水号
		payApiDto.setOrderNo("");//业务订单号
		payApiDto.setTerminalUserID("");//终端用户 ID
		payApiDto.setPayerUserID(orderLogPay.getCustomerId());//付款用户 ID
		payApiDto.setPayeeUserID(orderLogPay.getMerchantId());//收款用户 ID
		payApiDto.setPayeeAccountNumber(orderLogPay.getInAcctNo());//收款用户账号
		payApiDto.setPaymentWay("80");//支付方式--跳转支付
		payApiDto.setAmount(orderLogPay.getOrderPayAmt().toString());//支付金额
		payApiDto.setExpirePeriod(orderLogPay.getPayOrderOvertime());//交易失效时间
		payApiDto.setPageURL("");//回调 URL 地址
		payApiDto.setGoodsTag("");//订单优惠标记
		payApiDto.setGoodsName("");//商品名称
		payApiDto.setPlatformName("");//平台名称
		payApiDto.setClientIP("");//用户 IP
		payApiDto.setHasSubsequentSplit("");//是否有后续分账，1-否(默认)，2-是
		payApiDto.setNoticeURL("");//后台通知地址
		payApiDto.setRemark("");//备注
		payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
		payApiDto.setExtension("");//扩展域
		//跳转支付参数
		payApiDto.setPayWay("");//支付方式:45=H5支付 46=APP 支付 47=手机迷你付 48=手机 Pay 50=JSAPI
		payApiDto.setPayType("");//支付类型
		payApiDto.setRedirectPayBankID("");//发卡行
		payApiDto.setLimitPay("");//支付方式限制
		payApiDto.setSubAppID("");//AppID(商户进件录入)
		payApiDto.setSubOpenID("");//用户 ID
		payApiDto.setInstallmentType("");//分期控制标识
		payApiDto.setFeeMode("");//手续费收取模式，10-商户全额贴息，11=商户部分贴息，20-持卡人付息
		payApiDto.setBankAccountNumber("");//支付类型为 33、分期控制标识为 20- 指定分期必填(支付宝分期不需要填)
		payApiDto.setNumberOfInstallments("");//分期期数
		payApiDto.setRedirectSource("");//跳转前来源

		//调用支付API
		R r = cpcnServiceFeign.payApi(payApiDto);

		//去订单中心新增支付订单流水信息
		PayApiResDto payApiResDto = (PayApiResDto) r.getData();
		GalleryCreateReqDto galleryCreateReqDto = null;
		galleryCreateReqDto.setOrderId(orderLogPay.getOrderId());//订单号
		galleryCreateReqDto.setOrderId("00");//订单类别
		galleryCreateReqDto.setPyerNo(orderLogPay.getCustomerId());//付款方编号
		galleryCreateReqDto.setPyerId(payApiResDto.getPayerID());//付款方账号
		galleryCreateReqDto.setPyerName(orderLogPay.getCustomerName());//付款方名称
		galleryCreateReqDto.setPyeeNo(orderLogPay.getMerchantId());//收款方编号
		galleryCreateReqDto.setPyeeId(orderLogPay.getInAcctNo());//收款方账号
		galleryCreateReqDto.setPyeeName(orderLogPay.getMerchantName());//收款方名称
		galleryCreateReqDto.setAmt(orderLogPay.getPayAmt());//交易金额
		galleryCreateReqDto.setGalleryFeeAmt(new BigDecimal(payApiResDto.getPayeeUserFee()));//渠道手续费
		R response = woopayOrderFeign.galleryCreate(galleryCreateReqDto);
		if(response.getCode() == 1){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		return r;
	}


}
