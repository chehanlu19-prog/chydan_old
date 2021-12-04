package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.RefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.RefundOrderRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.OrderRefundCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 订单退款
 * @Author : zyf
 * @Date : 2021/11/24 15:13
 * @Version : 1.0
 */
@Slf4j
@Service("refundOrderService")
public class RefundOrderServiceImpl extends AbstractCommonReqService<RefundOrderReqDto> {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, RefundOrderReqDto reqContentDto, Map<String, Object> context) {

		// 查询原支付订单流水，校验是否可发起退款
		PayOrderQueryRespDto payOrderQueryRespDto = queryPayOrder(reqContentDto);
		context.put("PayOrderQueryRespDto", payOrderQueryRespDto);

		// TODO 查询并校验退款订单流水

	}

	/**
	 * 查询原支付订单流水，并进行业务校验
	 * @param reqContentDto
	 * @return
	 */
	private PayOrderQueryRespDto queryPayOrder(RefundOrderReqDto reqContentDto){

		// 组装查询请求参数
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());

		// 查询支付订单流水表
		R result = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		log.info("查询到原支付订单流水：{}", JSONUtil.toJsonStr(result));

		if(result.getCode() != CommonConstants.SUCCESS){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		PayOrderQueryRespDto payOrderQueryRespDto = ConvertUtils.convertData(result.getData(), PayOrderQueryRespDto.class);
		if(null == payOrderQueryRespDto){
			throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_NO_ERROR);
		}
		// TOOD 校验原支付订单流水状态
		if(!StringUtils.equals(payOrderQueryRespDto.getOrderStatus(), "6") || !StringUtils.equals(payOrderQueryRespDto.getOrderStatus(), "7")){
			throw new OrderPayDealException("", "未查询到原支付订单流水！");
		}
		return payOrderQueryRespDto;
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, RefundOrderReqDto reqContentDto, Map<String, Object> context) {
		// 取出缓存对象数据
		PayOrderQueryRespDto payOrderQueryRespDto = (PayOrderQueryRespDto) context.get("PayOrderQueryRespDto");

		// 组装退款订单流水数据
		OrderRefundCreateReqDto orderRefundCreateReqDto = getOrderLogRefund(payOrderQueryRespDto, reqContentDto);
		log.info("组装退款预下单流水：{}", JSONUtil.toJsonStr(orderRefundCreateReqDto));

		// 调用退款预下单接口
		R result = woopayOrderFeign.orderRefundCreate(orderRefundCreateReqDto);
		if(result.getCode() != CommonConstants.SUCCESS){
			return ApiRespDto.fail(result.getCode()+"", result.getMsg());
		}
		// 解析退款预下单回执结果
		OrderRefundCreateRespDto orderRefundCreateRespDto = ConvertUtils.convertData(result.getData(), OrderRefundCreateRespDto.class);

		// TODO 异步调用退款接口，发起退款处理

		// 组装应答返回报文
		RefundOrderRespDto refundOrderRespDto = new RefundOrderRespDto();
		refundOrderRespDto.setOutRfndOrdId(reqContentDto.getOutRfndOrdId());//外部退款订单号
		refundOrderRespDto.setRfndOrdId(orderRefundCreateRespDto.getOrderId());//获取退款的平台订单号，需后续修改
		refundOrderRespDto.setRfndAmt(payOrderQueryRespDto.getPayAmt());//获取退款的总退款金额，需后续修改
		refundOrderRespDto.setOrderStatus(orderRefundCreateRespDto.getOrderStatus());//订单状态
		return ApiRespDto.success(ResponseDto.successResp(refundOrderRespDto));
	}


	/**
	 * 校验原支付订单信息及状态
	 * @param reqContentDto
	 */
	/*private OrderLogPay validateOriPayOrders(RefundOrderReqDto reqContentDto) {
		//查询原支付订单信息
		log.debug("退款询原支付订单信息：【原平台订单号{},原外部订单号{}】", reqContentDto.getOrderId() , reqContentDto.getOutOrderId());
		OrderLogPay orderLogPay = new OrderLogPay();
		if(reqContentDto.getOrderId() != null){
			orderLogPay = orderLogPayMapper.selectById(reqContentDto.getOrderId());
			if (null == orderLogPay) {
				throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_NO_ERROR);
			}
		}else{
			Map<String,Object> map = new HashMap<String,Object>();
			map.put("outOrderId",reqContentDto.getOutOrderId());
			List<OrderLogPay> orderLogPayList = orderLogPayMapper.selectByMap(map);
			if(orderLogPayList.size() == 1){
				orderLogPay = orderLogPayList.get(0);
			}else if(orderLogPayList.size() == 0){
				throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_NO_ERROR);
			}else {
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
		}
		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPay));
		//校验原支付订单状态
		if (orderLogPay.getOrderStatus() != "02") {
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_TXN_STATUS_ERROR);
		}
		return orderLogPay;
	}*/


	/**
	 * 封装退款主订单信息
	 * @param orderLogPay
	 * @param reqContentDto
	 */
	// TODO: 2021/11/24
	private OrderRefundCreateReqDto getOrderLogRefund(PayOrderQueryRespDto orderLogPay, RefundOrderReqDto reqContentDto) {
		//生成退款主订单信息
		OrderRefundCreateReqDto prntOrderLogRefund = new OrderRefundCreateReqDto();
		prntOrderLogRefund.setOrderId(sequence.nextNo());
		prntOrderLogRefund.setOutOrderId(reqContentDto.getOutRfndOrdId());//外部订单号
//		prntOrderLogRefund.setReqTime(LocalDateTime.now());//请求时间
		prntOrderLogRefund.setSource(reqContentDto.getSource());//来源
		prntOrderLogRefund.setNotifyUrl(reqContentDto.getNotifyUrl());//通知地址
		prntOrderLogRefund.setOperatorId(reqContentDto.getOperatorId());//操作者编号
		prntOrderLogRefund.setOperatorName(reqContentDto.getOperatorName());//操作者名称
//		prntOrderLogRefund.setMerchantId(orderLogPay.getMerchantId());//商户编号
//		prntOrderLogRefund.setMerchantName(orderLogPay.getMerchantName());//商户名称
//		prntOrderLogRefund.setCustomerId(orderLogPay.getCustomerId());//客户编号
//		prntOrderLogRefund.setCustomerName(orderLogPay.getCustomerName());//客户名称
//		prntOrderLogRefund.setFunderId(orderLogPay.getFunderId());//资金方编号
//		prntOrderLogRefund.setFunderName(orderLogPay.getFunderName());//资金方名称
//		prntOrderLogRefund.setGalleryId(orderLogPay.getGalleryId());//支付通道编号
//		prntOrderLogRefund.setCurrency("CNY");//币种
//		prntOrderLogRefund.setOrderSumAmt(orderLogPay.getOrderSumAmt());//订单总金额
		prntOrderLogRefund.setReason(reqContentDto.getReason());//退款原因
//		prntOrderLogRefund.setOrderStatus("00");//订单状态
//		prntOrderLogRefund.setRefundOriOrderId(orderLogPay.getOrderId());//退款源订单号
//		prntOrderLogRefund.setCreatedTime(LocalDateTime.now());//创建时间

		return prntOrderLogRefund;
	}

}
