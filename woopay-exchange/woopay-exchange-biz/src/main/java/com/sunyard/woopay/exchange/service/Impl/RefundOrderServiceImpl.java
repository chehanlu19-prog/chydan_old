package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.exchange.dto.RefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.RefundOrderRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.InvokeRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.InvokeRefundRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        //当平台订单号不为空时，优先按照平台订单号进行查询
        if (StringUtils.isNotEmpty(reqContentDto.getOrderId())) {
            payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
        } else {
            payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
        }
        R result = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
        log.info("查询到原支付订单流水：{}", JSONUtil.toJsonStr(result));
        verifyPayOrder(result, context);
        PayOrderQueryRespDto payOrderQueryRespDto = (PayOrderQueryRespDto) context.get("PayOrderQueryRespDto");
        if (StringUtils.equals("02", reqContentDto.getSource())) {
            WoopayUser user = getUser();
            if (!StringUtils.equals(user.getOrganId(), request.getSourceId())) {
                throw new OrderPayDealException(OrderPayDealError.ORDER_REF_DIFF_USER_ORGAN);
            }
            // 存入
            reqContentDto.setOperatorId(user.getId().toString());
            reqContentDto.setOperatorName(user.getUsername());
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
        context.put("PayOrderQueryRespDto", payOrderQueryRespDto);
    }


    private WoopayUser getUser() {
        WoopayUser user = SecurityUtils.getUser();
        if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
            throw new AuthValidateException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.USER_NOT_LOGIN);
        }
        return user;
    }

    @Override
    public ApiRespDto doBiz(ApiReqDto request, RefundOrderReqDto reqContentDto, Map<String, Object> context) {

        // 取出缓存对象数据
        PayOrderQueryRespDto payOrderQueryRespDto = (PayOrderQueryRespDto) context.get("PayOrderQueryRespDto");
        // 组装退款订单流水数据
        InvokeRefundReqDto orderRefundCreateReqDto = getOrderLogRefund(payOrderQueryRespDto, reqContentDto);
        log.info("创建退款预下单，请求：{}", JSONUtil.toJsonStr(orderRefundCreateReqDto));

 		// 调用退款预下单接口
        R result = woopayOrderFeign.invokeRefund(orderRefundCreateReqDto);
        log.info("创建退款预下单，回执：{}", JSONUtil.toJsonStr(result));
        if (result.getCode() != CommonConstants.SUCCESS) {
            return ApiRespDto.fail(ResponseDto.failureResp(result.getCode() + "", result.getMsg()));
        }
        // 解析退款预下单回执结果
        InvokeRefundRespDto orderRefundCreateRespDto = ConvertUtils.convertData(result.getData(), InvokeRefundRespDto.class);
        // 组装应答返回报文
        RefundOrderRespDto refundOrderRespDto = new RefundOrderRespDto();
        refundOrderRespDto.setOutRfndOrdId(orderRefundCreateRespDto.getOutRefundId());
        refundOrderRespDto.setRfndOrdId(orderRefundCreateRespDto.getRefundId());
        refundOrderRespDto.setRfndAmt(String.valueOf(orderRefundCreateRespDto.getOrderShRefundAmt()));
        refundOrderRespDto.setOrderStatus(orderRefundCreateRespDto.getRefundStatus());
        return ApiRespDto.success(ResponseDto.successResp(refundOrderRespDto));
    }

    /**
     * 封装退款主订单信息
     *
     * @param orderLogPay
     * @param reqContentDto
     */
    // TODO: 2021/11/24
    private InvokeRefundReqDto getOrderLogRefund(PayOrderQueryRespDto orderLogPay, RefundOrderReqDto reqContentDto) {
        //生成退款主订单信息
        InvokeRefundReqDto prntOrderLogRefund = new InvokeRefundReqDto();
        prntOrderLogRefund.setOrderId(orderLogPay.getOrderId());
        prntOrderLogRefund.setOutOrderId(reqContentDto.getOutOrderId());//外部订单号
        prntOrderLogRefund.setOutRefundId(reqContentDto.getOutRfndOrdId());
        prntOrderLogRefund.setSource(reqContentDto.getSource());//来源
        prntOrderLogRefund.setNotifyUrl(reqContentDto.getNotifyUrl());//通知地址
        prntOrderLogRefund.setOperatorId(reqContentDto.getOperatorId());//操作者编号
        prntOrderLogRefund.setOperatorName(reqContentDto.getOperatorName());//操作者名称
        prntOrderLogRefund.setReason(reqContentDto.getReason());//退款原因
		prntOrderLogRefund.setStoreId(orderLogPay.getStoreId());
		prntOrderLogRefund.setStoreName(orderLogPay.getStoreName());
        return prntOrderLogRefund;
    }

}