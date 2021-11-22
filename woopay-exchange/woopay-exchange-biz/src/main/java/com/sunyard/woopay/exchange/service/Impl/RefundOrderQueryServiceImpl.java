package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.exchange.dto.RefundOrderQueryReqDto;
import com.sunyard.woopay.exchange.dto.RefundOrderQueryRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.RefOrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 退款订单查询接口
 * @date 2021-03-03 09:08:29
 * @Version 1.0
 */
@Slf4j
@Service("refundOrderQueryService")
public class RefundOrderQueryServiceImpl extends AbstractCommonReqService<RefundOrderQueryReqDto> {

    @Autowired
    private WoopayOrderFeign orderServiceFeign;


    @Override
    public void bizValidate(ApiReqDto request, RefundOrderQueryReqDto reqContentDto, Map<String, Object> context) {
        //查询退款订单信息
        log.debug("请求订单服务查询退款订单信息：【系统编号：{},收款方用户号{},请求退款订单号{},退款订单号{}】", request.getSourceId(), reqContentDto.getSellerId(),
                reqContentDto.getReqRefOrdId(), reqContentDto.getRefOrdId());
        ResponseDto<RefOrdLog> refOrdLogResponseDto = orderServiceFeign.selectRefOrdLog(request.getSourceId(), reqContentDto.getSellerId(),
                reqContentDto.getReqRefOrdId(), reqContentDto.getRefOrdId());
        if (refOrdLogResponseDto == null) {
            throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
        }
        RefOrdLog refOrdLog = refOrdLogResponseDto.getBizContent();
        log.debug("收到订单服务返回的退款订单信息：【{}】", JSONObject.toJSON(refOrdLog));
        if (null == refOrdLog) {
            throw new OrderPayDealException(OrderPayDealError.REFUND_ORDER_NO_ERROR);
        }
        log.debug("请求订单服务查询商户订单信息：【系统编号：{},请求订单号：{},收款方用户号{}】", request.getSourceId(), refOrdLog.getOrgReqOrdId(), reqContentDto.getSellerId());
        ResponseDto<MchOrdLog> mchOrdLogResponseDto = orderServiceFeign.selectMchOrdLog(request.getSourceId(), refOrdLog.getOrgReqOrdId(), reqContentDto.getSellerId());
        if (mchOrdLogResponseDto == null) {
            throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
        }
        MchOrdLog mchOrdLog = mchOrdLogResponseDto.getBizContent();
        if (mchOrdLog == null) {
            throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_NO_ERROR);
        }
        log.debug("收到订单服务返回的商户订单信息【{}】：", JSONObject.toJSON(mchOrdLog));
        context.put("refOrdLog", refOrdLog);
        context.put("mchOrdLog", mchOrdLog);
    }

    @Override
    public ApiRespDto doBiz(ApiReqDto request, RefundOrderQueryReqDto reqContentDto, Map<String, Object> context) {
        log.debug("退款订单查询业务正在处理==============================================");
        RefOrdLog refOrdLog = (RefOrdLog) context.get("refOrdLog");
        MchOrdLog mchOrdLog = (MchOrdLog) context.get("mchOrdLog");
        //封装退款信息响应结果
        RefundOrderQueryRespDto refundOrderQueryRespDto = pageRefundOrderQueryRespDto(refOrdLog, mchOrdLog);
        return ApiRespDto.success(ResponseDto.successResp(refundOrderQueryRespDto));
    }

    private RefundOrderQueryRespDto pageRefundOrderQueryRespDto(RefOrdLog refOrdLog, MchOrdLog mchOrdLog) {
        RefundOrderQueryRespDto refundOrderQueryRespDto = new RefundOrderQueryRespDto();
        refundOrderQueryRespDto.setReqOrdId(mchOrdLog.getMasterReqOrdId());//主单请求订单号
        refundOrderQueryRespDto.setPayOrdId(mchOrdLog.getMasterOrdId());//主单支付订单号
        refundOrderQueryRespDto.setMchOrdId(refOrdLog.getOrgReqOrdId());//商户请求订单号
        refundOrderQueryRespDto.setMchPayOrdId(refOrdLog.getOrgPayOrdId());//商户支付订单号
        refundOrderQueryRespDto.setReqRefOrdId(refOrdLog.getReqRefOrdId());//请求退款订单号
        refundOrderQueryRespDto.setRefOrdId(refOrdLog.getRefOrdId());//退款业务订单号
        refundOrderQueryRespDto.setCreateTime(refOrdLog.getCrtTime().toString());//退款创建时间
        refundOrderQueryRespDto.setRefAmt(refOrdLog.getRefAmt());//退款金额
        refundOrderQueryRespDto.setRefundStatus(refOrdLog.getTxnStatus());//退款状态
        return refundOrderQueryRespDto;
    }
}
