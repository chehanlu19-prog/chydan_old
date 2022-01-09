package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.AntifraudDataDto;
import com.sunyard.woopay.credit.dto.req.CustBorrowApplyReqDto;
import com.sunyard.woopay.credit.dto.req.OrderInfoDto;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.exchange.dto.ScenesInfoDto;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecAcctQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecAcctQueryRespDto;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
import com.sunyard.woopay.service.channel.dto.request.OrderColseDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.request.SplitItem;
import com.sunyard.woopay.service.channel.dto.response.OrderColseResDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.GalleryCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/3
 */
@Slf4j
@Service
public class GalleryRepayOrderManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired(required = false)
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired(required = false)
    private CoreFeign coreFeign;

    @Autowired(required = false)
    private IntoFeign intoFeign;

    @Autowired(required = false)
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired(required = false)
    private AccountServiceFeign accountServiceFeign;

	@Autowired(required = false)
	private TxnBaseFeign txnBaseFeign;

	//商户APPID
	@Value("${woopay.appId.applet}")
	private String appId;

	//平台名称
	@Value("${woopay.platformName}")
	private String platformName;

	public ApiRespDto<String> galleryRepayOrderCreate(OrderRepaymentPayReqDto reqContentDto) {
		try{
			reqContentDto.validateParam();
			//查询并校验订单信息
			PayOrderQueryInfoRespDto orderLogPayDto = validateOrderInfo(reqContentDto);
			//去支付通道下支付订单
//			OrderPayRespDto orderPayRespDto = customerPay(orderLogPayDto,reqContentDto);
//			log.info("下单结果：【{}】", orderPayRespDto);
			return ApiRespDto.success(ResponseDto.successResp(null));
		}catch (Exception e){
			log.error("通道下单异常失败！！！", e);
			return ApiRespDto.fail(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 校验订单信息
	 */
	private PayOrderQueryInfoRespDto validateOrderInfo(OrderRepaymentPayReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.info("请求订单服务查询支付订单信息：平台订单号【{}】", reqContentDto.getOutOrderId());
		//查询表中的订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		R result = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(result.isFail()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		PayOrderQueryInfoRespDto respDto  = ConvertUtils.convertData(result.getData(),PayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的支付订单信息：【{}】", respDto);

		//校验查询出来的订单信息
		if(new BigDecimal(reqContentDto.getPayAmt()).compareTo(respDto.getOrderPayAmt())!=0){
			log.info("支付金额和订单应付金额不符");
			throw new OrderPayDealException(OrderPayDealError.ORDER_PAY_AMT_ERROR);
		}
		if(respDto.getOrderStatus().equals(OrderStatusEnum.PAYING.getCode())){
			log.info("订单状态为支付中！");
			orderColse(respDto);
		}else if (!respDto.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
			log.info("订单状态非待支付状态");
			throw new OrderPayDealException(OrderPayDealError.ORDER_STATUS_ERROR);
		}
		//根据客户号查询客户名称
		respDto.setCustomerId(reqContentDto.getCustomer());
		CustNameResultDto custNameResultDto = new CustNameResultDto();
		CustNameQueryDto custNameQueryDto = new CustNameQueryDto();
		custNameQueryDto.setCustomerId(reqContentDto.getCustomer());
		R r1 = coreFeign.queryCustNameById(custNameQueryDto);
		if(r1.isSuccess()){
			custNameResultDto = ConvertUtils.convertData(r1.getData(),CustNameResultDto.class);
			respDto.setCustomerName(custNameResultDto.getCustomerName());
		}
		//如果是支付单，则校验商户和客户的额度是否充足；如果是还款单付款，则去信贷中心查询借据和还款计划，确定可以还款
		if(respDto.getBizType().equals("01")){
			log.info("进行分期支付，冻结额度信息");

		}else if(respDto.getBizType().equals("00")){
			log.info("进行全额支付");
		}
		return respDto;
	}

	private void orderColse(PayOrderQueryInfoRespDto ordPay ) {
		//查询通道流水信息-查询原通道流水号
		GalleryLogQueryReqDto reqDto = new GalleryLogQueryReqDto();
		reqDto.setOrderId(ordPay.getOrderId());
		reqDto.setOrderType("02");//支付订单
		R result= woopayOrderFeign.galleryLogQuery(reqDto);
		if(result.isFail()){
			throw new OrderPayDealException("","查询原通道流水号失败!");
		}
		log.info("查询通道流水信息返回结果：{}",result);
		GalleryQueryListRespDto galleryrespDto =ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
		List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
		for(GalleryQueryRespDto respDto:list){
			if(respDto.getTrxStatus().equals(GalleryOrderStatusEnum.PAYTING.getCode())){
				log.info("调通道接口关闭订单！");
				galleryOrderColse(ordPay,respDto.getGalleryOrderId());
			}
		}

	}

	private void galleryOrderColse(PayOrderQueryInfoRespDto respDto,String galleryId ) {
		//调用中金订单关闭
		OrderColseDto OrderColseDto = new OrderColseDto();
		OrderColseDto.setCloseType("10");//10 关单
		OrderColseDto.setPaymentTxSN(galleryId);
		OrderColseDto.setTxSN(sequence.nextNo());
		log.info("订单关闭输入信息：【{}】", OrderColseDto);
		R r = cpcnServiceFeign.orderColse(OrderColseDto);
		log.info("订单关闭返回结果：{}",r);
		if(r.isFail() || r.getData()==null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_CLOSE_ERROR);
		}
		OrderColseResDto orderColseResDto = ConvertUtils.convertData(r.getData(),OrderColseResDto.class);
		log.info("支付通道返回信息:{}",r);
		//关单状态，10=关单成功，20=关单失败
		if(orderColseResDto.getStatus().equals("20")){
			throw new OrderPayDealException(orderColseResDto.getResponseCode(),orderColseResDto.getResponseMessage());
		}
		//更新通道流水表状态为支付失败
		GalleryLogUpdateReqDto reqDto = new GalleryLogUpdateReqDto();
		reqDto.setTrxStatus(GalleryOrderStatusEnum.PAY_FAILD.getCode());
		reqDto.setRespCode(orderColseResDto.getResponseCode());
		reqDto.setRespMsg(orderColseResDto.getResponseMessage());
		reqDto.setGalleryOrderId(galleryId);
		log.info("更新通道流水表状态输入信息：【{}】", reqDto);
		R galleryResult = woopayOrderFeign.galleryLogUpdate(reqDto);
		log.info("更新通道流水表状态输出信息：【{}】", galleryResult);
		if(!galleryResult.isSuccess()){
			throw new OrderPayDealException(galleryResult.getCode()+"",galleryResult.getMsg());
		}
		//更新订单流水表状态为待支付
		PayOrderUpdateReqDto orderReqDto = new PayOrderUpdateReqDto();
		orderReqDto.setOrderStatus(OrderStatusEnum.WAIT_PAY.getCode());
		orderReqDto.setOrderId(respDto.getOrderId());
		log.info("更新订单流水表状态输入信息：【{}】", orderReqDto);
		R orderResult = woopayOrderFeign.updateById(orderReqDto);
		log.info("更新订单流水表状态输出信息：【{}】", orderResult);
		if(!orderResult.isSuccess()){
			throw new OrderPayDealException(orderResult.getCode()+"",orderResult.getMsg());
		}
	}
}
