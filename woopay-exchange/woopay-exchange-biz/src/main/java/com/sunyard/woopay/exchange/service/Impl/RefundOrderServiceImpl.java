package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.RefundOrderReqDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    private WoopayOrderFeign woopayOrderFeign;

    @Override
    public void bizValidate(ApiReqDto request, RefundOrderReqDto reqContentDto, Map<String, Object> context) {

        // 1. 查询原支付订单流水记录
        PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
        payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
        payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
        R result = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
        log.info("查询到原支付订单流水：{}", JSONUtil.toJsonStr(result));
        verifyPayOrder(result, context);

		/*// 2. 查询退款订单流水记录
        OrderRefundQueryReqDto orderRefundQueryReqDto = new OrderRefundQueryReqDto();
		orderRefundQueryReqDto.setOutRfndOrdId(reqContentDto.getOutRfndOrdId());
		R result1 = woopayOrderFeign.queryOrderRefund(orderRefundQueryReqDto);
		log.info("查询退款预下单流水，回执：{}", JSONUtil.toJsonStr(result));
		verifyRefundOrder(result1);
	}
		// 2. 查询退款订单流水记录
		OrderRefundQueryReqDto orderRefundQueryReqDto = new OrderRefundQueryReqDto();
		orderRefundQueryReqDto.setOutRefundId(reqContentDto.getOutRfndOrdId());
		R result1 = woopayOrderFeign.queryOrderRefund(orderRefundQueryReqDto);
		log.info("查询退款预下单流水，回执：{}", JSONUtil.toJsonStr(result));
		verifyRefundOrder(result1);*/
    }

    /**
     * 校验退款订单流水
     * @param result
     */
    /*private void verifyRefundOrder(R result){
        if(result.getCode() != CommonConstants.SUCCESS){
			// 未查询到退款订单流水
			return;
		}
		if(null != result.getData()){
			OrderRefundQueryRespDto orderRefundQueryRespDto = ConvertUtils.convertData(result.getData(), OrderRefundQueryRespDto.class);
			List<OrderRefundQueryRespDto.RefundDetail> refundDetails = orderRefundQueryRespDto.getRefundDetails();
			if(refundDetails.size() == 0){
				return;
			}
			for(OrderRefundQueryRespDto.RefundDetail refundDetail : refundDetails){
				if(StringUtils.equals(refundDetail.getPrntOrderId(), "/")){
					// 退款采用整笔退款模式，
					throw new OrderPayDealException(OrderPayDealError.REQ_REF_ORDID_IS_REPEAT_ERROR);
				}
			}
		}
	}*/

    /**
     * 校验退款订单流水
     *
     * @param result
     */
    private void verifyRefundOrder(R result) {
        if (result.getCode() != CommonConstants.SUCCESS) {
            // 未查询到退款订单流水
            return;
        }
        if (null != result.getData()) {
            OrderRefundQueryRespDto orderRefundQueryRespDto = ConvertUtils.convertData(result.getData(), OrderRefundQueryRespDto.class);
            List<OrderRefundQueryRespDto.RefundDetail> refundDetails = orderRefundQueryRespDto.getRfndDetailList();
            if (refundDetails.size() == 0) {
                return;
            }
			/*for(OrderRefundQueryRespDto.RefundDetail refundDetail : refundDetails){
				if(StringUtils.equals(refundDetail.getPrntOrderId(), "/")){
					// 退款采用整笔退款模式，
					throw new OrderPayDealException(OrderPayDealError.REQ_REF_ORDID_IS_REPEAT_ERROR);
				}
			}*/
        }
    }


    /**
     * 对原支付订单流水，并进行业务校验
     *
     * @param result
     * @param context
     * @return
     */
    private void verifyPayOrder(R result, Map<String, Object> context) {
        if (result.getCode() != CommonConstants.SUCCESS) {
            throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
        }
        PayOrderQueryRespDto payOrderQueryRespDto = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), PayOrderQueryRespDto.class);
        if (null == payOrderQueryRespDto) {
            throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_NO_ERROR);
        }
        // 1 已下单、2 支付中、3 已支付、 4 已取消、5 已退款 TODO(待添加该状态)
        if (StringUtils.equals("5", payOrderQueryRespDto.getOrderStatus())) {
            throw new OrderPayDealException(OrderPayDealError.ORDER_HAS_BEEN_REFUND_ERROR);
        }
        if (!StringUtils.equals("3", payOrderQueryRespDto.getOrderStatus())) {
            throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_STATUS_FAILD);
        }
        context.put("PayOrderQueryRespDto", payOrderQueryRespDto);
    }

    @Override
    public ApiRespDto doBiz(ApiReqDto request, RefundOrderReqDto reqContentDto, Map<String, Object> context) {

		/*// 取出缓存对象数据
		PayOrderQueryRespDto payOrderQueryRespDto = (PayOrderQueryRespDto) context.get("PayOrderQueryRespDto");
		// 组装退款订单流水数据
		OrderRefundCreateReqDto orderRefundCreateReqDto = getOrderLogRefund(payOrderQueryRespDto, reqContentDto);
		InvokeRefundReqDto orderRefundCreateReqDto = getOrderLogRefund(payOrderQueryRespDto, reqContentDto);
		log.info("创建退款预下单，请求：{}", JSONUtil.toJsonStr(orderRefundCreateReqDto));

		// 调用退款预下单接口
		R result = woopayOrderFeign.orderRefundCreate(orderRefundCreateReqDto);
		R result = woopayOrderFeign.invokeRefund(orderRefundCreateReqDto);
		log.info("创建退款预下单，回执：{}", JSONUtil.toJsonStr(result));

		if(result.getCode() != CommonConstants.SUCCESS){
			return ApiRespDto.fail(ResponseDto.failureResp(result.getCode()+"", result.getMsg()));
		}
		// 解析退款预下单回执结果
		OrderRefundCreateRespDto orderRefundCreateRespDto = ConvertUtils.convertData(result.getData(), OrderRefundCreateRespDto.class);
		InvokeRefundRespDto orderRefundCreateRespDto = ConvertUtils.convertData(result.getData(), InvokeRefundRespDto.class);

		// TODO 异步调用退款接口，发起退款处理

		// 组装应答返回报文
		RefundOrderRespDto refundOrderRespDto = new RefundOrderRespDto();
		refundOrderRespDto.setOutRfndOrdId(reqContentDto.getOutRfndOrdId());//外部退款订单号
		refundOrderRespDto.setRfndOrdId(orderRefundCreateRespDto.getOrderId());//获取退款的平台订单号，需后续修改
		refundOrderRespDto.setRfndAmt(payOrderQueryRespDto.getPayAmt().toString());//获取退款的总退款金额，需后续修改
		refundOrderRespDto.setOrderStatus(orderRefundCreateRespDto.getOrderStatus());//订单状态
		refundOrderRespDto.setOrderStatus(orderRefundCreateRespDto.getRefundStatus());//订单状态
		return ApiRespDto.success(ResponseDto.successResp(refundOrderRespDto));*/
        return null;
    }

/**
 * 封装退款主订单信息
 *
 * @param orderLogPay
 * @param reqContentDto
 */
// TODO: 2021/11/24
   /* private OrderRefundCreateReqDto getOrderLogRefund(PayOrderQueryRespDto orderLogPay, RefundOrderReqDto reqContentDto) {
        private InvokeRefundReqDto getOrderLogRefund (PayOrderQueryRespDto orderLogPay, RefundOrderReqDto reqContentDto)
        {
            //生成退款主订单信息
            OrderRefundCreateReqDto prntOrderLogRefund = new OrderRefundCreateReqDto();
            InvokeRefundReqDto prntOrderLogRefund = new InvokeRefundReqDto();
            prntOrderLogRefund.setOrderId(orderLogPay.getOrderId());
            prntOrderLogRefund.setOutOrderId(reqContentDto.getOutOrderId());//外部订单号
            prntOrderLogRefund.setOutRfndOrdId(reqContentDto.getOutRfndOrdId());
            prntOrderLogRefund.setOutRefundId(reqContentDto.getOutRfndOrdId());
            prntOrderLogRefund.setSource(reqContentDto.getSource());//来源
            prntOrderLogRefund.setNotifyUrl(reqContentDto.getNotifyUrl());//通知地址
            prntOrderLogRefund.setOperatorId(reqContentDto.getOperatorId());//操作者编号
            prntOrderLogRefund.setOperatorName(reqContentDto.getOperatorName());//操作者名称
            prntOrderLogRefund.setReason(reqContentDto.getReason());//退款原因
            prntOrderLogRefund.setPrntOrderId("/");*/
//		prntOrderLogRefund.setPrntOrderId("/");
//		prntOrderLogRefund.setOrderStatus("00");//订单状态
//		prntOrderLogRefund.setRefundOriOrderId(orderLogPay.getOrderId());//退款源订单号
//		prntOrderLogRefund.setCreatedTime(LocalDateTime.now());//创建时间
//		prntOrderLogRefund.setReqTime(LocalDateTime.now());//请求时间
//		prntOrderLogRefund.setMerchantId(orderLogPay.getMerchantId());//商户编号
//		prntOrderLogRefund.setMerchantName(orderLogPay.getMerchantName());//商户名称
//		prntOrderLogRefund.setCustomerId(orderLogPay.getCustomerId());//客户编号
//		prntOrderLogRefund.setCustomerName(orderLogPay.getCustomerName());//客户名称
//		prntOrderLogRefund.setFunderId(orderLogPay.getFunderId());//资金方编号
//		prntOrderLogRefund.setFunderName(orderLogPay.getFunderName());//资金方名称
//		prntOrderLogRefund.setGalleryId(orderLogPay.getGalleryId());//支付通道编号
//		prntOrderLogRefund.setCurrency("CNY");//币种
//		prntOrderLogRefund.setOrderSumAmt(orderLogPay.getOrderSumAmt());//订单总金额
       /*     return prntOrderLogRefund;
        }

    }*/


//package com.sunyard.woopay.exchange;
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.sunyard.woopay.common.core.dto.ApiReqDto;
//import com.sunyard.woopay.common.core.dto.ApiRespDto;
//import com.sunyard.woopay.common.core.dto.ResponseDto;
//import com.sunyard.woopay.common.core.exception.OrderPayDealException;
//import com.sunyard.woopay.data.entity.OrderLogPay;
//import com.sunyard.woopay.data.entity.OrderLogRefund;
//import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
//import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
//import com.sunyard.woopay.exchange.dto.RefundOrderReqDto;
//import com.sunyard.woopay.exchange.dto.RefundOrderRespDto;
//import com.sunyard.woopay.exchange.enums.OrderPayDealError;
//import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * @Description 订单退款
// * @Author : zyf
// * @Date : 2021/11/24 15:13
// * @Version : 1.0
// */
//@Slf4j
//@Service("refundOrderService")
//public class RefundOrderServiceImpl extends AbstractCommonReqService<RefundOrderReqDto> {
//
//
//	@Autowired(required = false)
//	private OrderLogRefundMapper orderLogRefundMapper;
//
//	@Autowired(required = false)
//	private OrderLogPayMapper orderLogPayMapper;
//
//	@Override
//	public void bizValidate(ApiReqDto request, RefundOrderReqDto reqContentDto, Map<String, Object> context) {
//		//1. 查询发起方是否能发起退款交易
//		/// TODO: 2021/11/26
//
//		//2. 校验外部订单号
//		log.debug("=================》请求订单服务查询主订单信息：【请求源编号：{},外部订单号：{}】", request.getSourceId(), reqContentDto.getOutRfndOrdId());
//		Map<String,Object> map = new HashMap<String,Object>();
//		map.put("outOrderId",reqContentDto.getOutRfndOrdId());
//		List<OrderLogRefund> orderLogRefundList = orderLogRefundMapper.selectByMap(map);
//		//外部订单号已存在
//		if (orderLogRefundList.size() != 0) {
//			throw new OrderPayDealException(OrderPayDealError.OUT_ORDER_ID_IS_REPEAT);
//		}
//	}
//
//	@Override
//	public ApiRespDto doBiz(ApiReqDto request, RefundOrderReqDto reqContentDto, Map<String, Object> context) {
//		//1.查询原支付主订单信息及校验状态
//		OrderLogPay orderLogPay = validateOriPayOrders(reqContentDto);
//		//2.在退款表中查询该笔支付单是否已被退款
//		validateRefundedOrders(orderLogPay);
//		//3.生成退款订单信息
//		//封装退款订单信息(退款必有一笔主订单，必有一笔支付的退款子订单，可能有多笔还款的退款子订单)
//		List<OrderLogRefund> orderLogRefundList = getOrderLogRefund(orderLogPay, reqContentDto);
//		log.debug("=================》请求订单服务创建订单信息：{}", JSON.toJSON(orderLogRefundList));
//		//4.将退款订单信息暂存到退款订单表中
//		Integer i = orderLogRefundMapper.insertBatchSomeColumn(orderLogRefundList);
//		if(orderLogRefundList.size() != i){
//			throw new OrderPayDealException(OrderPayDealError.ORDER_DATA_INSERT_ERROR);
//		}
//		//5.组装退款回执报文信息
//		RefundOrderRespDto refundOrderRespDto = new RefundOrderRespDto();
//		refundOrderRespDto.setOutRfndOrdId(reqContentDto.getOutRfndOrdId());//外部退款订单号
//		refundOrderRespDto.setRfndOrdId("");//获取退款的平台订单号，需后续修改
//		refundOrderRespDto.setRfndAmt(new BigDecimal(0));//获取退款的总退款金额，需后续修改
//		refundOrderRespDto.setOrderStatus("00");//订单状态
//		return ApiRespDto.success(ResponseDto.successResp(refundOrderRespDto));
//	}
//
//
//	/**
//	 * 校验原支付订单信息及状态
//	 * @param reqContentDto
//	 */
//	private OrderLogPay validateOriPayOrders(RefundOrderReqDto reqContentDto) {
//		//查询原支付订单信息
//		log.debug("退款询原支付订单信息：【原平台订单号{},原外部订单号{}】", reqContentDto.getOrderId() , reqContentDto.getOutOrderId());
//		OrderLogPay orderLogPay = new OrderLogPay();
//		if(reqContentDto.getOrderId() != null){
//			orderLogPay = orderLogPayMapper.selectById(reqContentDto.getOrderId());
//			if (null == orderLogPay) {
//				throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_NO_ERROR);
//			}
//		}else{
//			Map<String,Object> map = new HashMap<String,Object>();
//			map.put("outOrderId",reqContentDto.getOutOrderId());
//			List<OrderLogPay> orderLogPayList = orderLogPayMapper.selectByMap(map);
//			if(orderLogPayList.size() == 1){
//				orderLogPay = orderLogPayList.get(0);
//			}else if(orderLogPayList.size() == 0){
//				throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_NO_ERROR);
//			}else {
//				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
//			}
//		}
//		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPay));
//		//校验原支付订单状态
//		if (orderLogPay.getOrderStatus() != "02") {
//			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_TXN_STATUS_ERROR);
//		}
//		return orderLogPay;
//	}
//
//	/**
//	 * 在退款表中查询该笔支付单是否已被退款
//	 * @param orderLogPay
//	 */
//	private void validateRefundedOrders(OrderLogPay orderLogPay) {
//		//查询退款表信息
//		log.debug("退款询原支付订单信息：【原平台订单号{}】", orderLogPay.getOrderId());
//		Map<String,Object> map = new HashMap<String,Object>();
//		map.put("refundOriOrderId",orderLogPay.getOrderId());
//		List<OrderLogRefund> orderLogRefundList = orderLogRefundMapper.selectByMap(map);
//		log.debug("收到订单服务返回的退款订单信息条数：【{}】", orderLogRefundList.size());
//		if (orderLogRefundList.size() != 0) {
//			throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_REFUNDED_ERROR);
//		}
//	}
//
//
//	/**
//	 * 封装退款主订单信息
//	 * @param orderLogPay
//	 * @param reqContentDto
//	 */
//	// TODO: 2021/11/24
//	private List<OrderLogRefund> getOrderLogRefund(OrderLogPay orderLogPay, RefundOrderReqDto reqContentDto) {
//		List<OrderLogRefund> orderLogRefundList = new ArrayList<>();
//		//生成退款主订单信息
//		OrderLogRefund prntOrderLogRefund = new OrderLogRefund();
//		//平台订单号,生成规则没写，需后续补充
//		// TODO: 2021/11/25
//		prntOrderLogRefund.setOrderId("");
//		prntOrderLogRefund.setOutOrderId(reqContentDto.getOutRfndOrdId());//外部订单号
//		prntOrderLogRefund.setReqTime(LocalDateTime.now());//请求时间
//		prntOrderLogRefund.setSource(reqContentDto.getSource());//来源
//		prntOrderLogRefund.setNotifyUrl(reqContentDto.getNotifyUrl());//通知地址
//		prntOrderLogRefund.setOperatorId(reqContentDto.getOperatorId());//操作者编号
//		prntOrderLogRefund.setOperatorName(reqContentDto.getOperatorName());//操作者名称
//		prntOrderLogRefund.setMerchantId(orderLogPay.getMerchantId());//商户编号
//		prntOrderLogRefund.setMerchantName(orderLogPay.getMerchantName());//商户名称
//		prntOrderLogRefund.setCustomerId(orderLogPay.getCustomerId());//客户编号
//		prntOrderLogRefund.setCustomerName(orderLogPay.getCustomerName());//客户名称
//		prntOrderLogRefund.setFunderId(orderLogPay.getFunderId());//资金方编号
//		prntOrderLogRefund.setFunderName(orderLogPay.getFunderName());//资金方名称
//		prntOrderLogRefund.setGalleryId(orderLogPay.getGalleryId());//支付通道编号
//		prntOrderLogRefund.setCurrency("CNY");//币种
//		prntOrderLogRefund.setOrderSumAmt(orderLogPay.getOrderSumAmt());//订单总金额
//		prntOrderLogRefund.setReason(reqContentDto.getReason());//退款原因
//		prntOrderLogRefund.setOrderStatus("00");//订单状态
//		prntOrderLogRefund.setRefundOriOrderId(orderLogPay.getOrderId());//退款源订单号
//		prntOrderLogRefund.setCreatedTime(LocalDateTime.now());//创建时间
//
//		//计算退款主订单的订单应退金额，由支付的退款子订单应退金额和还款的退款子订单应退金额相加而来
//		BigDecimal sumOrderShRefundAmt = new BigDecimal(0);
//		//生成支付的退款子订单信息
//		OrderLogRefund subOrderLogRefundbyPay = new OrderLogRefund();
//		//平台订单号,生成规则没写，需后续补充
//		// TODO: 2021/11/26
//		subOrderLogRefundbyPay.setOrderId("");
//		subOrderLogRefundbyPay.setPrntOrderId(prntOrderLogRefund.getOrderId());//父订单编号
//		subOrderLogRefundbyPay.setReqTime(LocalDateTime.now());//请求时间
//		subOrderLogRefundbyPay.setSource(reqContentDto.getSource());//来源
//		subOrderLogRefundbyPay.setOperatorId(reqContentDto.getOperatorId());//操作者编号
//		subOrderLogRefundbyPay.setOperatorName(reqContentDto.getOperatorName());//操作者名称
//		subOrderLogRefundbyPay.setMerchantId(orderLogPay.getMerchantId());//商户编号
//		subOrderLogRefundbyPay.setMerchantName(orderLogPay.getMerchantName());//商户名称
//		subOrderLogRefundbyPay.setCustomerId(orderLogPay.getCustomerId());//客户编号
//		subOrderLogRefundbyPay.setCustomerName(orderLogPay.getCustomerName());//客户名称
//		subOrderLogRefundbyPay.setFunderId(orderLogPay.getFunderId());//资金方编号
//		subOrderLogRefundbyPay.setFunderName(orderLogPay.getFunderName());//资金方名称
//		subOrderLogRefundbyPay.setGalleryId(orderLogPay.getGalleryId());//支付通道编号
//		subOrderLogRefundbyPay.setCurrency("CNY");//币种
//		subOrderLogRefundbyPay.setOrderSumAmt(orderLogPay.getOrderSumAmt());//订单总金额
//		subOrderLogRefundbyPay.setOrderShRefundAmt(orderLogPay.getPayAmt());//订单应退金额
//		subOrderLogRefundbyPay.setReason(reqContentDto.getReason());//退款原因
//		subOrderLogRefundbyPay.setOrderStatus("00");//订单状态
//		subOrderLogRefundbyPay.setRefundOriOrderId(orderLogPay.getOrderId());//退款源订单号
//		subOrderLogRefundbyPay.setCreatedTime(LocalDateTime.now());//创建时间
//		orderLogRefundList.add(subOrderLogRefundbyPay);
//		sumOrderShRefundAmt.add(subOrderLogRefundbyPay.getOrderShRefundAmt());
//
//		//查询可能存在的需退款的还款单信息
//		Map<String,Object> map = new HashMap<String,Object>();
//		map.put("repayOriOrderId",orderLogPay.getOrderId());
//		map.put("bitType","02");//支付类型-还款
//		map.put("orderStatus","02");//订单状态-已支付
//		List<OrderLogPay> orderLogPayListByRepay = orderLogPayMapper.selectByMap(map);
//		if (orderLogPayListByRepay.size() != 0) {
//			log.debug("收到订单服务返回的原还款订单信息条数：【{}】", orderLogPayListByRepay.size());
//			//生成还款的退款子订单信息
//			for(OrderLogPay orderLogPayByRepay : orderLogPayListByRepay){
//				OrderLogRefund subOrderLogRefundbyRepay = new OrderLogRefund();
//				//平台订单号,生成规则没写，需后续补充
//				// TODO: 2021/11/26
//				subOrderLogRefundbyRepay.setOrderId("");
//				subOrderLogRefundbyRepay.setPrntOrderId(prntOrderLogRefund.getOrderId());//父订单编号
//				subOrderLogRefundbyRepay.setReqTime(LocalDateTime.now());//请求时间
//				subOrderLogRefundbyRepay.setSource(reqContentDto.getSource());//来源
//				subOrderLogRefundbyRepay.setOperatorId(reqContentDto.getOperatorId());//操作者编号
//				subOrderLogRefundbyRepay.setOperatorName(reqContentDto.getOperatorName());//操作者名称
//				subOrderLogRefundbyRepay.setMerchantId(orderLogPay.getMerchantId());//商户编号
//				subOrderLogRefundbyRepay.setMerchantName(orderLogPay.getMerchantName());//商户名称
//				subOrderLogRefundbyRepay.setCustomerId(orderLogPay.getCustomerId());//客户编号
//				subOrderLogRefundbyRepay.setCustomerName(orderLogPay.getCustomerName());//客户名称
//				subOrderLogRefundbyRepay.setFunderId(orderLogPay.getFunderId());//资金方编号
//				subOrderLogRefundbyRepay.setFunderName(orderLogPay.getFunderName());//资金方名称
//				subOrderLogRefundbyRepay.setGalleryId(orderLogPayByRepay.getGalleryId());//支付通道编号
//				subOrderLogRefundbyRepay.setCurrency("CNY");//币种
//				subOrderLogRefundbyRepay.setOrderSumAmt(orderLogPay.getOrderSumAmt());//订单总金额
//				subOrderLogRefundbyRepay.setOrderShRefundAmt(orderLogPayByRepay.getPayAmt());//订单应退金额
//				subOrderLogRefundbyRepay.setReason(reqContentDto.getReason());//退款原因
//				subOrderLogRefundbyRepay.setOrderStatus("00");//订单状态
//				subOrderLogRefundbyRepay.setRefundOriOrderId(orderLogPayByRepay.getOrderId());//退款源订单号
//				subOrderLogRefundbyRepay.setCreatedTime(LocalDateTime.now());//创建时间
//				orderLogRefundList.add(subOrderLogRefundbyRepay);
//				sumOrderShRefundAmt.add(subOrderLogRefundbyRepay.getOrderShRefundAmt());
//			}
//		}
//
//		//将退款主订单信息插入到orderLogRefundList中
//		prntOrderLogRefund.setOrderShRefundAmt(sumOrderShRefundAmt);
//		orderLogRefundList.add(prntOrderLogRefund);
//		return orderLogRefundList;
//	}
//
//}
}