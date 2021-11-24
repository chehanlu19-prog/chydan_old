//package com.sunyard.woopay.service.channel.cpcn.manager;
//
//import cn.hutool.json.JSONUtil;
//import com.alibaba.fastjson.JSONObject;
//import com.sunyard.woopay.common.core.constant.enums.AppTypeEnum;
//import com.sunyard.woopay.common.core.constant.enums.RefStatusEnum;
//import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
//import com.sunyard.woopay.common.core.dto.ResponseDto;
//import com.sunyard.woopay.common.core.exception.BizException;
//import com.sunyard.woopay.common.core.exception.OrderPayDealException;
//import com.sunyard.woopay.common.core.util.NumberUtils;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.core.util.StringUtils;
//import com.sunyard.woopay.common.core.util.XmlUtils;
//import com.sunyard.woopay.common.core.util.enums.RespCode;
//import com.sunyard.woopay.common.sequence.sequence.Sequence;
//import com.sunyard.woopay.exchange.enums.OrderPayDealError;
//import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
//import com.sunyard.woopay.service.calc.entity.BizSysInfo;
//import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayClose2841.AgPayCloseReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayClose2841.AgPayCloseRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayClose2841.AgPayCloseResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayQuery2820.PayQueryReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayQuery2820.PayQueryRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayQuery2820.PayQueryResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayRefQuery2832.AgPayRefQueryReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayRefQuery2832.AgPayRefQueryRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.agPayRefQuery2832.AgPayRefQueryResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.agQrPayRef2831.QrPayRefQeqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.agQrPayRef2831.QrPayRefRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.agQrPayRef2831.QrPayRefResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.agScanPay2811.ScanPayReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.agScanPay2811.ScanPayRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.agScanPay2811.ScanPayResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPay2101.JumpPayReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPay2101.JumpPayRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPay2101.JumpPayResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayClose2121.JumpPayCloseReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayClose2121.JumpPayCloseRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayClose2121.JumpPayCloseResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayQuery2102.JumpPayQueryReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayQuery2102.JumpPayQueryRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayQuery2102.JumpPayQueryResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRef2111.JumpPayRefReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRef2111.JumpPayRefRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRef2111.JumpPayRefResponse;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRefQuery2112.JumpPayRefQueryReqBody;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRefQuery2112.JumpPayRefQueryRequest;
//import com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRefQuery2112.JumpPayRefQueryResponse;
//import com.sunyard.woopay.service.channel.cpcn.service.SendService;
//import com.sunyard.woopay.service.channel.dto.*;
//import com.sunyard.woopay.service.report.entity.BizSysMchChannelConf;
//import com.sunyard.woopay.service.report.feign.WoopayRouteFeign;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang.StringEscapeUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//
///**
// * @author hongfu
// * @version 1.0
// * @date 2021/7/8 15:37
// */
//@Service
//@Slf4j
//public class PayManager {
//    @Autowired
//    private SendService sendService;
//    @Autowired
//    private WoopayConfig woopayConfig;
//
//    @Autowired
//    private TxnBaseFeign txnBaseFeign;
//    @Autowired
//    private WoopayRouteFeign routeServiceFeign;
//    @Autowired
//    @Qualifier("snowflakeSequence")
//    private Sequence sequence;
//
//    private BizSysMchChannelConf getBizSysMchChannelConf(String bizSysId, String gateChnId) {
//        //根据网关渠道id获取应用商户号
//        ResponseDto<BizSysMchChannelConf> result = routeServiceFeign.findMchChannel(bizSysId, gateChnId);
//        if (result.isFail() || result.getBizContent() == null) {
//            throw new OrderPayDealException(OrderPayDealError.NO_MCH_CHANNEL_CONF_ERROR);
//        }
//        BizSysMchChannelConf bizSysMchChannelConf = result.getBizContent();
//        return bizSysMchChannelConf;
//    }
//
//    public ResponseDto<ScanPayRespDto> scanPay(ScanPayReqDto scanPayReqDto) {
//        log.info("中金B2C渠道扫码支付请求参数{}", JSONUtil.toJsonStr(scanPayReqDto));
//        ScanPayReqBody scanPayReqBody = new ScanPayReqBody();
//        //订单金额
//        scanPayReqBody.setAmount(NumberUtils.yuanToCent(scanPayReqDto.getOrdAmt()));
//        //机构编号
//        scanPayReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//        //支付交易订单号
//        scanPayReqBody.setPaymentNo(scanPayReqDto.getPayOrdId());
//        scanPayReqBody.setSettlementFlag("0001");
//        scanPayReqBody.setSplitType("10");
//        scanPayReqBody.setExpirePeriod(scanPayReqDto.getExpirePeriod());
//        scanPayReqBody.setGoods(scanPayReqDto.getSubject());
//        scanPayReqBody.setDiscountAmount(NumberUtils.yuanToCent(BigDecimal.ZERO));
//        scanPayReqBody.setRemark(StringUtils.isEmpty(scanPayReqDto.getRemark()) ? "备注" : scanPayReqDto.getRemark());
//        //支付方式 10=微信扫码支付 20=支付宝扫码支付 30=银联扫码支付 40=聚合扫码支付
//        String paymentWay = dealScanPaymentWay(scanPayReqDto.getGateBankId());
//        scanPayReqBody.setPaymentWay(paymentWay);
//        String pageUrlType = "10";
//        if ("10".equals(paymentWay)) {
//            if (AppTypeEnum.JSAPI.getCode().equals(scanPayReqDto.getAppType())) {
//                pageUrlType = "10";
//            } else if (AppTypeEnum.MINI.getCode().equals(scanPayReqDto.getAppType())) {
//                pageUrlType = "20";
//            }
//        }
//        scanPayReqBody.setPageUrlType(pageUrlType);
//        scanPayReqBody.setReturnUrl(scanPayReqDto.getReturnUrl());
//        scanPayReqBody.setQuitUrl(scanPayReqDto.getQuitUrl());
//        ScanPayRequest scanPayRequest = new ScanPayRequest(scanPayReqBody, woopayConfig.getInterfaceII());
//        try {
//            String result = sendService.execute(scanPayRequest);
//            ScanPayResponse scanPayResponse = XmlUtils.toBean(result, ScanPayResponse.class);
//            log.info("中金B2C渠道扫码支付,解析应答数据：{}", JSONObject.toJSON(scanPayResponse));
//
////            if("10".equals(scanPayResponse.getScanPayResBody().getStatus())){
//            if (null != scanPayResponse.getScanPayResBody()) {
//                ScanPayRespDto scanPayRespDto = dealScanPayRespDto(scanPayResponse, scanPayReqDto);
//                return ResponseDto.successResp(scanPayRespDto);
//            } else {
//                return ResponseDto.failureResp(scanPayResponse.getCommonResHead().getCode(), scanPayResponse.getCommonResHead().getMessage());
//            }
//
//        } catch (Exception e) {
//            log.error("中金B2C渠道聚合扫码支付异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg(e.getMessage());
//            throw bizException;
//        }
//    }
//
//    private ScanPayRespDto dealScanPayRespDto(ScanPayResponse scanPayResponse, ScanPayReqDto scanPayReqDto) {
//        ScanPayRespDto scanPayRespDto = new ScanPayRespDto();
//        scanPayRespDto.setCodeUrl(scanPayResponse.getScanPayResBody().getCodeUrl());
//        scanPayRespDto.setCodeImgUrl(scanPayResponse.getScanPayResBody().getImageUrl());
//        scanPayRespDto.setOrdAmt(scanPayReqDto.getOrdAmt());
//        scanPayRespDto.setPayOrdId(scanPayReqDto.getPayOrdId());
//        return scanPayRespDto;
//    }
//
//    /**
//     * 根据请求参数中的渠道编号获取中金B2C渠道支付方式
//     *
//     * @param gateBankId
//     * @return
//     */
//    private String dealScanPaymentWay(String gateBankId) {
//        if (StringUtils.isEmpty(gateBankId)) {
//            return "";
//        }
//        if (gateBankId.contains("ALIPAY")) {
//            return "20";
//        } else if (gateBankId.contains("WECHATPAY")) {
//            return "10";
//        } else {
//            return "";
//        }
//    }
//
//
//    /**
//     * 支付订单查询接口
//     *
//     * @param orderQueryReqDto
//     * @return
//     */
//    public ResponseDto<OrderQueryRespDto> orderQuery(OrderQueryReqDto orderQueryReqDto) {
//        //根据应用类型判断所要查询的订单属于聚合支付还是跳转支付
//        log.info("中金B2C渠道-支付订单查询，请求参数{}", JSONUtil.toJsonStr(orderQueryReqDto));
//        try {
//            //聚合支付-扫码支付
//            if (AppTypeEnum.WEB.getCode().equals(orderQueryReqDto.getAppType())) {
//                log.info("中金B2C渠道聚合支付查询请求参数{}", JSONUtil.toJsonStr(orderQueryReqDto));
//                PayQueryReqBody payQueryReqBody = new PayQueryReqBody();
//                payQueryReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                payQueryReqBody.setPaymentNo(orderQueryReqDto.getPayOrdId());
//                PayQueryRequest payQueryRequest = new PayQueryRequest(payQueryReqBody, woopayConfig.getInterfaceII());
//                String result = sendService.execute(payQueryRequest);
//                PayQueryResponse payQueryResponse = XmlUtils.toBean(result, PayQueryResponse.class);
//                if ("2000".equals(payQueryResponse.getCommonResHead().getCode()) || "21020106".equals(payQueryResponse.getCommonResHead().getCode())) {
//                    OrderQueryRespDto orderQueryRespDto = null;
//                    if ("2000".equals(payQueryResponse.getCommonResHead().getCode())) {
//                        orderQueryRespDto = dealOrderQueryRespDto(payQueryResponse);
//                    }
//                    return ResponseDto.successResp(orderQueryRespDto);
//                } else {
//                    return ResponseDto.failureResp(payQueryResponse.getCommonResHead().getCode(), payQueryResponse.getCommonResHead().getMessage());
//                }
//            } else {//跳转支付查询
//                log.info("中金跳转支付查询请求参数{}", JSONUtil.toJsonStr(orderQueryReqDto));
//                JumpPayQueryReqBody jumpPayQueryReqBody = new JumpPayQueryReqBody();
//                jumpPayQueryReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                jumpPayQueryReqBody.setPaymentNo(orderQueryReqDto.getPayOrdId());
//                jumpPayQueryReqBody.setSourceTxTime(orderQueryReqDto.getTxnDate());
//                JumpPayQueryRequest jumpPayQueryRequest = new JumpPayQueryRequest(jumpPayQueryReqBody, woopayConfig.getInterfaceII());
//                String result = sendService.execute(jumpPayQueryRequest);
//                JumpPayQueryResponse res = XmlUtils.toBean(result, JumpPayQueryResponse.class);//JSONObject.parseObject(result,JumpPayQueryResponse.class);
//                if ("2000".equals(res.getCommonResHead().getCode()) || "21020106".equals(res.getCommonResHead().getCode())) {
//                    OrderQueryRespDto orderQueryRespDto = null;
//                    if ("2000".equals(res.getCommonResHead().getCode())) {
//                        orderQueryRespDto = jumpPayQueryDeal(res);
//                    }
//                    return ResponseDto.successResp(orderQueryRespDto);
//                } else {
//                    return ResponseDto.failureResp(res.getCommonResHead().getCode(), res.getCommonResHead().getMessage());
//                }
//            }
//        } catch (Exception e) {
//            log.error("中金B2C渠道支付订单查询异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg(e.getMessage());
//            throw bizException;
//        }
//
//
//    }
//
//    /**
//     * 组装聚合支付订单查询返回参数
//     *
//     * @param payQueryResponse
//     * @return
//     */
//    private OrderQueryRespDto dealOrderQueryRespDto(PayQueryResponse payQueryResponse) {
//        OrderQueryRespDto orderQueryRespDto = new OrderQueryRespDto();
//        orderQueryRespDto.setChnDate(payQueryResponse.getPayQueryResBody().getBankNotificationTime());
//        orderQueryRespDto.setChnOrdId(payQueryResponse.getPayQueryResBody().getBankTraceNo());
////		orderQueryRespDto.setBankID();
//        orderQueryRespDto.setBankNotificationTime(payQueryResponse.getPayQueryResBody().getBankNotificationTime());
//        orderQueryRespDto.setBankTraceNo(payQueryResponse.getPayQueryResBody().getBankTraceNo());
////		orderQueryRespDto.setCardType();
//        orderQueryRespDto.setOrdAmt(NumberUtils.centToYuan(payQueryResponse.getPayQueryResBody().getAmount()));
//        orderQueryRespDto.setPayOrdId(payQueryResponse.getPayQueryResBody().getPaymentNo());
//        String status = dealStatus(payQueryResponse.getPayQueryResBody().getStatus());
//        orderQueryRespDto.setTxnStatus(status);
//        orderQueryRespDto.setUserId(payQueryResponse.getPayQueryResBody().getPayerId());
//        return orderQueryRespDto;
//    }
//
//    /**
//     * 订单交易状态处理
//     *
//     * @param status
//     * @return
//     */
//    private String dealStatus(String status) {
//        String txnStatus = "";
//        if ("10".equals(status)) {
//            txnStatus = TradeStatusEnum.INIT.getCode();
//        } else if ("20".equals(status)) {
//            txnStatus = TradeStatusEnum.SUCCESS.getCode();
//        } else if ("30".equals(status)) {
//            txnStatus = TradeStatusEnum.FAIL.getCode();
//        } else if ("40".equals(status)) {
//            txnStatus = TradeStatusEnum.CLOSE.getCode();
//        }
//        return txnStatus;
//    }
//
//    /**
//     * 退款接口
//     *
//     * @param orderRefundReqDto
//     * @return
//     */
//    public ResponseDto<OrderRefundRespDto> refund(OrderRefundReqDto orderRefundReqDto) {
//        log.info("中金B2C渠道-订单退款，请求参数{}", JSONUtil.toJsonStr(orderRefundReqDto));
//        try {
//            //聚合支付-二维码支付订单退款
//            if (AppTypeEnum.WEB.getCode().equals(orderRefundReqDto.getAppType())) {
//                QrPayRefQeqBody qrPayRefQeqBody = new QrPayRefQeqBody();
//                qrPayRefQeqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                qrPayRefQeqBody.setPaymentNo(orderRefundReqDto.getPayOrdId());
//                qrPayRefQeqBody.setSerialNumber(orderRefundReqDto.getRefOrdId());
//                qrPayRefQeqBody.setAmount(NumberUtils.yuanToCent(orderRefundReqDto.getRefAmt()));
//                qrPayRefQeqBody.setRemark(orderRefundReqDto.getRemark());
//                QrPayRefRequest qrPayRefRequest = new QrPayRefRequest(qrPayRefQeqBody, woopayConfig.getInterfaceII());
//                log.info("中金B2C渠道-订单退款（聚合支付），请求参数{}", JSONUtil.toJsonStr(qrPayRefRequest));
//
//                String result = sendService.execute(qrPayRefRequest);
//                QrPayRefResponse qrPayRefResponse = XmlUtils.toBean(result, QrPayRefResponse.class);
//                OrderRefundRespDto orderRefundRespDto = dealQrPayRefResponse(orderRefundReqDto, qrPayRefResponse);
//                if ("2000".equals(qrPayRefResponse.getCommonResHead().getCode())) {
//                    return ResponseDto.successResp(orderRefundRespDto);
//                } else {
//                    return ResponseDto.failureResp(qrPayRefResponse.getCommonResHead().getCode(), qrPayRefResponse.getCommonResHead().getMessage());
//                }
//            } else {//跳转支付订单退款
//                JumpPayRefReqBody jumpPayRefReqBody = new JumpPayRefReqBody();
//                jumpPayRefReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                jumpPayRefReqBody.setRefundNo(orderRefundReqDto.getRefOrdId());
//                jumpPayRefReqBody.setPaymentNo(orderRefundReqDto.getPayOrdId());
//                jumpPayRefReqBody.setAmount(NumberUtils.yuanToCent(orderRefundReqDto.getRefAmt()));
//                jumpPayRefReqBody.setSourceTxTime(orderRefundReqDto.getTxnDate());
//                JumpPayRefRequest jumpPayRefRequest = new JumpPayRefRequest(jumpPayRefReqBody, woopayConfig.getInterfaceII());
//                log.info("中金B2C渠道-订单退款（跳转支付），请求参数{}", JSONUtil.toJsonStr(jumpPayRefRequest));
//
//                String result = sendService.execute(jumpPayRefRequest);
//                JumpPayRefResponse jumpPayRefResponse = XmlUtils.toBean(result, JumpPayRefResponse.class);
//                if ("2000".equals(jumpPayRefResponse.getCommonResHead().getCode())) {
//                    OrderRefundRespDto orderRefundRespDto = dealJumpPayRefResponse(orderRefundReqDto, jumpPayRefResponse);
//                    return ResponseDto.successResp(orderRefundRespDto);
//                } else {
//                    return ResponseDto.failureResp(jumpPayRefResponse.getCommonResHead().getCode(), jumpPayRefResponse.getCommonResHead().getMessage());
//                }
//
//            }
//        } catch (Exception e) {
//            log.error("中金B2C渠道支付订单查询异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg(e.getMessage());
//            throw bizException;
//        }
//    }
//
//    /**
//     * 处理退款订单响应结果
//     *
//     * @param orderRefundReqDto
//     * @param qrPayRefResponse
//     * @return
//     */
//    private OrderRefundRespDto dealQrPayRefResponse(OrderRefundReqDto orderRefundReqDto, QrPayRefResponse qrPayRefResponse) {
//        OrderRefundRespDto orderRefundRespDto = new OrderRefundRespDto();
//        orderRefundRespDto.setPayOrdId(orderRefundReqDto.getPayOrdId());
//        orderRefundRespDto.setRefOrdId(orderRefundReqDto.getRefOrdId());
//        ResponseDto responseDto = ComDeal.resDeal(qrPayRefResponse.getCommonResHead());
//        if (responseDto.isSuccess()) {
//            orderRefundRespDto.setRefundStatus(RefStatusEnum.SUCCESS.getCode());
//        } else {
//            orderRefundRespDto.setRefundStatus(RefStatusEnum.FAIL.getCode());
//        }
//        return orderRefundRespDto;
//    }
//
//    /**
//     * 处理跳转退款订单响应结果
//     *
//     * @param orderRefundReqDto
//     * @param jumpPayRefResponse
//     * @return
//     */
//    private OrderRefundRespDto dealJumpPayRefResponse(OrderRefundReqDto orderRefundReqDto, JumpPayRefResponse jumpPayRefResponse) {
//        OrderRefundRespDto orderRefundRespDto = new OrderRefundRespDto();
//        orderRefundRespDto.setPayOrdId(orderRefundReqDto.getPayOrdId());
//        orderRefundRespDto.setRefOrdId(orderRefundReqDto.getRefOrdId());
//        ResponseDto responseDto = ComDeal.resDeal(jumpPayRefResponse.getCommonResHead());
//        if (responseDto.isSuccess()) {
//            orderRefundRespDto.setRefundStatus(RefStatusEnum.SUCCESS.getCode());
//        } else {
//            orderRefundRespDto.setRefundStatus(RefStatusEnum.FAIL.getCode());
//        }
//        return orderRefundRespDto;
//    }
//
//    /**
//     * 订单退款查询
//     *
//     * @param ordRefQueryReqDto
//     * @return
//     */
//    public ResponseDto<OrdRfdQueryRespDto> orderRfdQuery(OrdRefQueryReqDto ordRefQueryReqDto) {
//        log.info("中金B2C渠道-订单退款查询，请求参数{}", JSONUtil.toJsonStr(ordRefQueryReqDto));
//        try {
//            //聚合支付-二维码支付订单退款查询
//            if (AppTypeEnum.WEB.getCode().equals(ordRefQueryReqDto.getAppType())) {
//                AgPayRefQueryReqBody agPayRefQueryReqBody = new AgPayRefQueryReqBody();
//                agPayRefQueryReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                agPayRefQueryReqBody.setSerialNumber(ordRefQueryReqDto.getRefOrdId());
//                AgPayRefQueryRequest agPayRefQueryRequest = new AgPayRefQueryRequest(agPayRefQueryReqBody, woopayConfig.getInterfaceII());
//                log.info("中金B2C渠道-订单退款查询（聚合支付），请求参数{}", JSONUtil.toJsonStr(agPayRefQueryReqBody));
//
//                String result = sendService.execute(agPayRefQueryRequest);
//                AgPayRefQueryResponse agPayRefQueryResponse = XmlUtils.toBean(result, AgPayRefQueryResponse.class);
//                ResponseDto responseDto = ComDeal.resDeal(agPayRefQueryResponse.getCommonResHead());
//                if (responseDto.isSuccess()) {
//                    OrdRfdQueryRespDto ordRfdQueryRespDto = dealOrdRfdQueryRespDto(agPayRefQueryResponse);
//                    return ResponseDto.successResp(ordRfdQueryRespDto);
//                } else {
//                    return ResponseDto.failureResp(agPayRefQueryResponse.getCommonResHead().getCode(), agPayRefQueryResponse.getCommonResHead().getMessage());
//                }
//            } else {//跳转支付订单退款
//                JumpPayRefQueryReqBody jumpPayRefQueryReqBody = new JumpPayRefQueryReqBody();
//                jumpPayRefQueryReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                jumpPayRefQueryReqBody.setRefundNo(ordRefQueryReqDto.getRefOrdId());
////				jumpPayRefQueryReqBody.setSourceTxTime(ordRefQueryReqDto.getTimeOut());
//                JumpPayRefQueryRequest jumpPayRefQueryRequest = new JumpPayRefQueryRequest(jumpPayRefQueryReqBody, woopayConfig.getInterfaceII());
//                log.info("中金B2C渠道-订单退款查询（跳转支付），请求参数{}", JSONUtil.toJsonStr(jumpPayRefQueryRequest));
//
//                String result = sendService.execute(jumpPayRefQueryRequest);
//                JumpPayRefQueryResponse jumpPayRefQueryResponse = XmlUtils.toBean(result, JumpPayRefQueryResponse.class);
//                ResponseDto responseDto = ComDeal.resDeal(jumpPayRefQueryResponse.getCommonResHead());
//                if (responseDto.isSuccess()) {
//                    OrdRfdQueryRespDto ordRfdQueryRespDto = dealJumpRfdQueryRespDto(jumpPayRefQueryResponse);
//                    return ResponseDto.successResp(ordRfdQueryRespDto);
//                } else {
//                    return ResponseDto.failureResp(jumpPayRefQueryResponse.getCommonResHead().getCode(), jumpPayRefQueryResponse.getCommonResHead().getMessage());
//                }
//            }
//        } catch (Exception e) {
//            log.error("中金B2C渠道退款订单查询异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg(e.getMessage());
//            throw bizException;
//        }
//    }
//
//    private OrdRfdQueryRespDto dealOrdRfdQueryRespDto(AgPayRefQueryResponse agPayRefQueryResponse) {
//        if (agPayRefQueryResponse.getAgPayRefQueryResBody() == null) {
//            return null;
//        }
//        OrdRfdQueryRespDto ordRfdQueryRespDto = new OrdRfdQueryRespDto();
//        ordRfdQueryRespDto.setPayOrdId(agPayRefQueryResponse.getAgPayRefQueryResBody().getPaymentNo());
//        ordRfdQueryRespDto.setRefAmt(NumberUtils.yuanToCentString(agPayRefQueryResponse.getAgPayRefQueryResBody().getAmount()));
//        String refStatus = getRefStatus(agPayRefQueryResponse.getAgPayRefQueryResBody().getStatus());
//        ordRfdQueryRespDto.setRefStatus(refStatus);
//        ordRfdQueryRespDto.setRefOrdId(agPayRefQueryResponse.getAgPayRefQueryResBody().getSerialNumber());
//        return ordRfdQueryRespDto;
//    }
//
//    private OrdRfdQueryRespDto dealJumpRfdQueryRespDto(JumpPayRefQueryResponse jumpPayRefQueryResponse) {
//        if (jumpPayRefQueryResponse.getJumpPayRefQueryResBody() == null) {
//            return null;
//        }
//        OrdRfdQueryRespDto ordRfdQueryRespDto = new OrdRfdQueryRespDto();
//        ordRfdQueryRespDto.setPayOrdId(jumpPayRefQueryResponse.getJumpPayRefQueryResBody().getPaymentNo());
//        ordRfdQueryRespDto.setRefAmt(NumberUtils.yuanToCentString(jumpPayRefQueryResponse.getJumpPayRefQueryResBody().getAmount()));
//        String refStatus = getRefStatus(jumpPayRefQueryResponse.getJumpPayRefQueryResBody().getStatus());
//        ordRfdQueryRespDto.setRefStatus(refStatus);
//        ordRfdQueryRespDto.setRefOrdId(jumpPayRefQueryResponse.getJumpPayRefQueryResBody().getRefundNo());
//        return ordRfdQueryRespDto;
//    }
//
//    /**
//     * 处理退款订单查询退款状态
//     *
//     * @param status
//     * @return
//     */
//    private String getRefStatus(String status) {
//        String refStatus = "";
//        switch (status) {
//            case "10":
//            case "30":
//                refStatus = RefStatusEnum.REFING.getCode();
//                break;
//            case "20":
//                refStatus = RefStatusEnum.FAIL.getCode();
//                break;
//            case "40":
//                refStatus = RefStatusEnum.SUCCESS.getCode();
//                break;
//            default:
//                refStatus = RefStatusEnum.WAIT.getCode();
//                break;
//        }
//        return refStatus;
//    }
//
//    /**
//     * 订单关闭
//     *
//     * @param orderCloseReqDto
//     * @return
//     */
//    public ResponseDto<OrderCloseRespDto> orderClose(OrderCloseReqDto orderCloseReqDto) {
//        log.info("中金B2C渠道-订单关闭，请求参数{}", JSONUtil.toJsonStr(orderCloseReqDto));
//        try {
//            if (AppTypeEnum.WEB.getCode().equals(orderCloseReqDto.getAppType())) {
//                AgPayCloseReqBody agPayCloseReqBody = new AgPayCloseReqBody();
//                agPayCloseReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                agPayCloseReqBody.setCloseNo(sequence.nextNo());
//                agPayCloseReqBody.setPaymentNo(orderCloseReqDto.getPayOrdId());
//                AgPayCloseRequest agPayCloseRequest = new AgPayCloseRequest(agPayCloseReqBody, woopayConfig.getInterfaceII());
//                String result = sendService.execute(agPayCloseRequest);
//                AgPayCloseResponse agPayCloseResponse = JSONObject.parseObject(result, AgPayCloseResponse.class);
//                if ("2000".equals(agPayCloseResponse.getCommonResHead().getCode())) {
//                    OrderCloseRespDto orderQueryRespDto = dealOrderCloseRespDto(agPayCloseResponse);
//                    /**
//                     * 状态：
//                     * 10=关闭成功
//                     * 20=关闭失败
//                     */
//                    if ("10".equals(agPayCloseResponse.getAgPayCloseResBody().getStatus())) {
//                        return ResponseDto.successResp(orderQueryRespDto);
//                    } else {
//                        return ResponseDto.failureResp("40000887", "订单关闭失败！");
//                    }
//                } else {
//                    return ResponseDto.failureResp(agPayCloseResponse.getCommonResHead().getCode(), agPayCloseResponse.getCommonResHead().getMessage());
//                }
//            } else {
//                JumpPayCloseReqBody jumpPayCloseReqBody = new JumpPayCloseReqBody();
//                jumpPayCloseReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//                jumpPayCloseReqBody.setCloseNo(sequence.nextNo());
//                jumpPayCloseReqBody.setPaymentNo(orderCloseReqDto.getPayOrdId());
//                //关单类型10=关单
//                jumpPayCloseReqBody.setCloseType("10");
//                JumpPayCloseRequest jumpPayCloseRequest = new JumpPayCloseRequest(jumpPayCloseReqBody, woopayConfig.getInterfaceII());
//                String result = sendService.execute(jumpPayCloseRequest);
//                JumpPayCloseResponse jumpPayCloseResponse = XmlUtils.toBean(result, JumpPayCloseResponse.class);
//                if ("2000".equals(jumpPayCloseResponse.getCommonResHead().getCode())) {
//                    OrderCloseRespDto orderQueryRespDto = dealJumpCloseRespDto(jumpPayCloseResponse);
//                    /**
//                     * 状态：
//                     * 10=关闭成功
//                     * 20=关闭失败
//                     */
//                    if ("10".equals(jumpPayCloseResponse.getJumpPayCloseResBody().getStatus())) {
//                        return ResponseDto.successResp(orderQueryRespDto);
//                    } else {
//                        return ResponseDto.failureResp("40000887", "订单关闭失败！");
//                    }
//                } else {
//                    return ResponseDto.failureResp(jumpPayCloseResponse.getCommonResHead().getCode(), jumpPayCloseResponse.getCommonResHead().getMessage());
//                }
//            }
//        } catch (Exception e) {
//            log.error("订单关闭出现异常，异常原因：", e);
//            return ResponseDto.failureResp("4000888", e.getMessage());
//        }
//
//
//    }
//
//    /**
//     * 组装中金B2C渠道订单关闭返回参数
//     *
//     * @param agPayCloseResponse
//     * @return
//     */
//    private OrderCloseRespDto dealOrderCloseRespDto(AgPayCloseResponse agPayCloseResponse) {
//        OrderCloseRespDto orderCloseRespDto = new OrderCloseRespDto();
//        orderCloseRespDto.setPayOrdId(agPayCloseResponse.getAgPayCloseResBody().getPaymentNo());
//        return orderCloseRespDto;
//    }
//
//    /**
//     * 组装中金B2C跳转支付关单返回参数
//     *
//     * @param jumpPayCloseResponse
//     * @return
//     */
//    private OrderCloseRespDto dealJumpCloseRespDto(JumpPayCloseResponse jumpPayCloseResponse) {
//        OrderCloseRespDto orderCloseRespDto = new OrderCloseRespDto();
//        orderCloseRespDto.setPayOrdId(jumpPayCloseResponse.getJumpPayCloseResBody().getPaymentNo());
//        orderCloseRespDto.setCloseNo(jumpPayCloseResponse.getJumpPayCloseResBody().getCloseNo());
//        return orderCloseRespDto;
//    }
//
//    /**
//     * 跳转支付-h5、小程序
//     *
//     * @param h5PayReqDto
//     * @return
//     */
//    public ResponseDto jumpPayH5(H5PayReqDto h5PayReqDto) {
//        log.info("中金B2C渠道-跳转支付-h5网页或小程序，请求参数{}", JSONUtil.toJsonStr(h5PayReqDto));
//        JumpPayReqBody jumpPayReqBody = new JumpPayReqBody();
//        //机构编号
//        jumpPayReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//        //订单金额
//        jumpPayReqBody.setAmount(NumberUtils.yuanToCent(h5PayReqDto.getOrdAmt()));
//        //支付交易订单号
//        jumpPayReqBody.setPaymentNo(h5PayReqDto.getPayOrdId());
//        jumpPayReqBody.setPayType(dealJumpPayType(h5PayReqDto.getGateBankId()));
//        jumpPayReqBody.setPayWay(dealJumpPayWay(h5PayReqDto.getAppType()));
//        //RedirectSource跳转前来源10=App 20=H5 30=公众号 40=小程序
//        jumpPayReqBody.setRedirectSource(dealJumpRedirectSource(h5PayReqDto.getAppType()));
//
//        if (StringUtils.isNotEmpty(h5PayReqDto.getBankId())) {
//            jumpPayReqBody.setBankID(h5PayReqDto.getBankId());
//        }
//        /*if(StringUtils.isNotEmpty(h5PayReqDto.getOpenID())){
//			jumpPayReqBody.setOpenID(h5PayReqDto.getOpenID());
//		}*/
//        if (StringUtils.isNotEmpty(h5PayReqDto.getAppID())) {
//            jumpPayReqBody.setAppID(h5PayReqDto.getAppID());
//        }
//        if (h5PayReqDto.getGateBankId().contains("WECHATPAY")) {
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(h5PayReqDto.getPlatformName()) || "31".equals(h5PayReqDto.getPlatformName())) ? "31" : h5PayReqDto.getPlatformName());
//            jumpPayReqBody.setOpenID(h5PayReqDto.getOpenID());
//            String appId = getBizSysMchChannelConf(h5PayReqDto.getBizSysId(), h5PayReqDto.getGateChnId()).getAppId();
//            jumpPayReqBody.setAppID(appId);
//        } else {
//            jumpPayReqBody.setOpenID(h5PayReqDto.getPayerID());
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(h5PayReqDto.getPlatformName()) || "32".equals(h5PayReqDto.getPlatformName())) ? "32" : h5PayReqDto.getPlatformName());
//        }
//
//        jumpPayReqBody.setLimitPay(h5PayReqDto.getLimitPay() == null ? "10" : h5PayReqDto.getLimitPay());
//        jumpPayReqBody.setClientIP(h5PayReqDto.getTerminalIp());
//        jumpPayReqBody.setGoodsName(h5PayReqDto.getSubject());
//        jumpPayReqBody.setExpirePeriod(h5PayReqDto.getExpirePeriod() == 0 ? 10L : h5PayReqDto.getExpirePeriod());
//        jumpPayReqBody.setFeeMode(h5PayReqDto.getFeeMode());
//        jumpPayReqBody.setSettlementFlag("0001");
//        JumpPayRequest jumpPayRequest = new JumpPayRequest(jumpPayReqBody, woopayConfig.getInterfaceII());
//        try {
//            String result = sendService.execute(jumpPayRequest);
//            JumpPayResponse jumpPayResponse = XmlUtils.toBean(result, JumpPayResponse.class);
//            if ("2000".equals(jumpPayResponse.getCommonResHead().getCode())) {
//                /**
//                 * 状态：
//                 * 10-授权码获取成功
//                 * 20-授权码获取失败
//                 */
//                H5PayRespDto h5PayRespDto = dealJumpPayH5RespDto(jumpPayResponse, h5PayReqDto);
//                if ("10".equals(jumpPayResponse.getJumpPayResBody().getStatus())) {
//                    return ResponseDto.successResp(h5PayRespDto);
//                } else {
//                    return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getJumpPayResBody().getEsponseMessage());
//                }
//            } else {
//                return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getCommonResHead().getMessage());
//            }
//        } catch (Exception e) {
//            log.error("中金跳转支付-h5异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg("中金跳转支付-h5异常");
//            throw bizException;
//        }
//
//    }
//
//    /**
//     * 跳转支付-app
//     *
//     * @param appPayReqDto
//     * @return
//     */
//    public ResponseDto jumpPayApp(AppPayReqDto appPayReqDto) {
//        log.info("中金B2C渠道-跳转支付-app，请求参数{}", JSONUtil.toJsonStr(appPayReqDto));
//        JumpPayReqBody jumpPayReqBody = new JumpPayReqBody();
//        //机构编号
//        jumpPayReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//        //订单金额
//        jumpPayReqBody.setAmount(NumberUtils.yuanToCent(appPayReqDto.getOrdAmt()));
//        //支付交易订单号
//        jumpPayReqBody.setPaymentNo(appPayReqDto.getPayOrdId());
//        jumpPayReqBody.setPayType(dealJumpPayType(appPayReqDto.getGateBankId()));
//        jumpPayReqBody.setPayWay(dealJumpPayWay(appPayReqDto.getAppType()));
//        //RedirectSource跳转前来源10=App 20=H5 30=公众号 40=小程序
//        jumpPayReqBody.setRedirectSource(dealJumpRedirectSource(appPayReqDto.getAppType()));
//
//        if (StringUtils.isNotEmpty(appPayReqDto.getBankId())) {
//            jumpPayReqBody.setBankID(appPayReqDto.getBankId());
//        }
//        if (appPayReqDto.getGateBankId().contains("WECHATPAY")) {
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(appPayReqDto.getPlatformName()) || "31".equals(appPayReqDto.getPlatformName())) ? "31" : appPayReqDto.getPlatformName());
//            jumpPayReqBody.setOpenID(appPayReqDto.getOpenID());
//            String appId = getBizSysMchChannelConf(appPayReqDto.getBizSysId(), appPayReqDto.getGateChnId()).getAppId();
//            jumpPayReqBody.setAppID(appId);
//        } else {
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(appPayReqDto.getPlatformName()) || "32".equals(appPayReqDto.getPlatformName())) ? "32" : appPayReqDto.getPlatformName());
//        }
//        jumpPayReqBody.setLimitPay(appPayReqDto.getLimitPay() == null ? "10" : appPayReqDto.getLimitPay());
//        jumpPayReqBody.setClientIP(appPayReqDto.getTerminalIp());
//        jumpPayReqBody.setGoodsName(appPayReqDto.getSubject());
//        jumpPayReqBody.setExpirePeriod(appPayReqDto.getExpirePeriod() == 0 ? 10L : appPayReqDto.getExpirePeriod());
//        jumpPayReqBody.setFeeMode(appPayReqDto.getFeeMode());
//        jumpPayReqBody.setSettlementFlag("0001");
//        JumpPayRequest jumpPayRequest = new JumpPayRequest(jumpPayReqBody, woopayConfig.getInterfaceII());
//        try {
//            String result = sendService.execute(jumpPayRequest);
//            JumpPayResponse jumpPayResponse = XmlUtils.toBean(result, JumpPayResponse.class);
//
//            if ("2000".equals(jumpPayResponse.getCommonResHead().getCode())) {
//                /**
//                 * 状态：
//                 * 10-授权码获取成功
//                 * 20-授权码获取失败
//                 */
//                AppPayRespDto appPayRespDto = dealJumpPayAppRespDto(jumpPayResponse, appPayReqDto);
//                if ("10".equals(jumpPayResponse.getJumpPayResBody().getStatus())) {
//                    return ResponseDto.successResp(appPayRespDto);
//                } else {
//                    return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getCommonResHead().getMessage());
//                }
//            } else {
//                return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getCommonResHead().getMessage());
//            }
//
//        } catch (Exception e) {
//            log.error("中金跳转支付-公众号异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg("中金跳转支付-公众号异常");
//            throw bizException;
//        }
//    }
//
//    /**
//     * 跳转支付-公众号
//     *
//     * @param pubPayReqDto
//     * @return
//     */
//    public ResponseDto jumpPayPub(PubPayReqDto pubPayReqDto) {
//        log.info("中金B2C渠道-跳转支付-公众号，请求参数{}", JSONUtil.toJsonStr(pubPayReqDto));
//        JumpPayReqBody jumpPayReqBody = new JumpPayReqBody();
//        //机构编号
//        jumpPayReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//        //订单金额
//        jumpPayReqBody.setAmount(NumberUtils.yuanToCent(pubPayReqDto.getOrdAmt()));
//        //支付交易订单号
//        jumpPayReqBody.setPaymentNo(pubPayReqDto.getPayOrdId());
//        jumpPayReqBody.setPayType(dealJumpPayType(pubPayReqDto.getGateBankId()));
//        jumpPayReqBody.setPayWay(dealJumpPayWay(pubPayReqDto.getAppType()));
//        //RedirectSource跳转前来源10=App 20=H5 30=公众号 40=小程序
//        jumpPayReqBody.setRedirectSource(dealJumpRedirectSource(pubPayReqDto.getAppType()));
//
//        if (StringUtils.isNotEmpty(pubPayReqDto.getBankId())) {
//            jumpPayReqBody.setBankID(pubPayReqDto.getBankId());
//        }
//        if (pubPayReqDto.getGateBankId().contains("WECHATPAY")) {
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(pubPayReqDto.getPlatformName()) || "31".equals(pubPayReqDto.getPlatformName())) ? "31" : pubPayReqDto.getPlatformName());
//            jumpPayReqBody.setOpenID(pubPayReqDto.getOpenid());
//            String appId = getBizSysMchChannelConf(pubPayReqDto.getBizSysId(), pubPayReqDto.getGateChnId()).getAppId();
//            jumpPayReqBody.setAppID(appId);
//        } else {
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(pubPayReqDto.getPlatformName()) || "32".equals(pubPayReqDto.getPlatformName())) ? "32" : pubPayReqDto.getPlatformName());
//        }
//        jumpPayReqBody.setLimitPay(pubPayReqDto.getLimitPay() == null ? "10" : pubPayReqDto.getLimitPay());
//        jumpPayReqBody.setClientIP(pubPayReqDto.getTerminalIp());
//        jumpPayReqBody.setGoodsName(pubPayReqDto.getSubject());
//        jumpPayReqBody.setExpirePeriod(pubPayReqDto.getExpirePeriod() == 0 ? 10L : pubPayReqDto.getExpirePeriod());
//        jumpPayReqBody.setSettlementFlag("0001");
//        JumpPayRequest jumpPayRequest = new JumpPayRequest(jumpPayReqBody, woopayConfig.getInterfaceII());
//        try {
//            String result = sendService.execute(jumpPayRequest);
//            JumpPayResponse jumpPayResponse = XmlUtils.toBean(result, JumpPayResponse.class);
//
//            if ("2000".equals(jumpPayResponse.getCommonResHead().getCode())) {
//                PubPayRespDto pubPayRespDto = dealJumpPayPubRespDto(jumpPayResponse, pubPayReqDto);
//                /**
//                 * 状态：
//                 * 10-授权码获取成功
//                 * 20-授权码获取失败
//                 */
//                if ("10".equals(jumpPayResponse.getJumpPayResBody().getStatus())) {
//                    return ResponseDto.successResp(pubPayRespDto);
//                } else {
//                    return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getCommonResHead().getMessage());
//                }
//            } else {
//                return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getCommonResHead().getMessage());
//            }
//
//        } catch (Exception e) {
//            log.error("中金跳转支付-app异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg("中金跳转支付-app异常");
//            throw bizException;
//        }
//    }
//
//    /**
//     * 跳转支付-小程序
//     *
//     * @param h5PayReqDto
//     * @return
//     */
//    public ResponseDto jumpPayMini(H5PayReqDto h5PayReqDto) {
//        log.info("中金B2C渠道-跳转支付-小程序，请求参数{}", JSONUtil.toJsonStr(h5PayReqDto));
//        JumpPayReqBody jumpPayReqBody = new JumpPayReqBody();
//        //机构编号
//        jumpPayReqBody.setInstitutionID(woopayConfig.getInstitutionID());
//        //订单金额
//        jumpPayReqBody.setAmount(NumberUtils.yuanToCent(h5PayReqDto.getOrdAmt()));
//        //支付交易订单号
//        jumpPayReqBody.setPaymentNo(h5PayReqDto.getPayOrdId());
//        jumpPayReqBody.setPayType(dealJumpPayType(h5PayReqDto.getGateBankId()));
//        jumpPayReqBody.setPayWay(dealJumpPayWay(h5PayReqDto.getAppType()));
//        //RedirectSource跳转前来源10=App 20=H5 30=公众号 40=小程序
//        jumpPayReqBody.setRedirectSource(dealJumpRedirectSource(h5PayReqDto.getAppType()));
//
//        if (StringUtils.isNotEmpty(h5PayReqDto.getBankId())) {
//            jumpPayReqBody.setBankID(h5PayReqDto.getBankId());
//        }
//        if (StringUtils.isNotEmpty(h5PayReqDto.getOpenID())) {
//            jumpPayReqBody.setOpenID(h5PayReqDto.getOpenID());
//        }
//        if (StringUtils.isNotEmpty(h5PayReqDto.getAppID())) {
//            jumpPayReqBody.setAppID(h5PayReqDto.getAppID());
//        }
//        jumpPayReqBody.setLimitPay(h5PayReqDto.getLimitPay() == null ? "10" : h5PayReqDto.getLimitPay());
//        jumpPayReqBody.setClientIP(h5PayReqDto.getTerminalIp());
//        jumpPayReqBody.setGoodsName(h5PayReqDto.getSubject());
//        jumpPayReqBody.setExpirePeriod(h5PayReqDto.getExpirePeriod() == 0 ? 10L : h5PayReqDto.getExpirePeriod());
//        if (h5PayReqDto.getGateBankId().contains("WECHATPAY")) {
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(h5PayReqDto.getPlatformName()) || "31".equals(h5PayReqDto.getPlatformName())) ? "31" : h5PayReqDto.getPlatformName());
//        } else {
//            jumpPayReqBody.setPlatformName((StringUtils.isEmpty(h5PayReqDto.getPlatformName()) || "32".equals(h5PayReqDto.getPlatformName())) ? "32" : h5PayReqDto.getPlatformName());
//        }
//        jumpPayReqBody.setFeeMode(h5PayReqDto.getFeeMode());
//        jumpPayReqBody.setSettlementFlag("0001");
//        JumpPayRequest jumpPayRequest = new JumpPayRequest(jumpPayReqBody, woopayConfig.getInterfaceII());
//        try {
//            String result = sendService.execute(jumpPayRequest);
//            JumpPayResponse jumpPayResponse = XmlUtils.toBean(result, JumpPayResponse.class);
//
//            if ("2000".equals(jumpPayResponse.getCommonResHead().getCode())) {
//                H5PayRespDto h5PayRespDto = dealJumpPayMinibRespDto(jumpPayResponse, h5PayReqDto);
//                /**
//                 * 状态：
//                 * 10-授权码获取成功
//                 * 20-授权码获取失败
//                 */
//                if ("10".equals(jumpPayResponse.getJumpPayResBody().getStatus())) {
//                    return ResponseDto.successResp(h5PayRespDto);
//                } else {
//                    return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getCommonResHead().getMessage());
//                }
//            } else {
//                return ResponseDto.failureResp(jumpPayResponse.getCommonResHead().getCode(), jumpPayResponse.getCommonResHead().getMessage());
//            }
//        } catch (Exception e) {
//            log.error("中金跳转支付-小程序异常{}", e.getMessage());
//            BizException bizException = new BizException();
//            bizException.setCode(RespCode.FAIL.value());
//            bizException.setMsg("中金跳转支付-小程序异常");
//            throw bizException;
//        }
//    }
//
//
//    /**
//     * 跳转支付查询报文体转换
//     *
//     * @param jumpPayQueryResponse
//     * @return
//     */
//    public OrderQueryRespDto jumpPayQueryDeal(JumpPayQueryResponse jumpPayQueryResponse) {
//        OrderQueryRespDto orderQueryRespDto = new OrderQueryRespDto();
//        orderQueryRespDto.setChnDate(jumpPayQueryResponse.getJumpPayQueryResBody().getBankTxTime());
//        orderQueryRespDto.setChnOrdId(jumpPayQueryResponse.getJumpPayQueryResBody().getTraceNo());
////		orderQueryRespDto.setBankID();
//        orderQueryRespDto.setBankNotificationTime(jumpPayQueryResponse.getJumpPayQueryResBody().getBankTxTime());
//        orderQueryRespDto.setBankTraceNo(jumpPayQueryResponse.getJumpPayQueryResBody().getTraceNo());
//        orderQueryRespDto.setCardType(jumpPayQueryResponse.getJumpPayQueryResBody().getCardType());
//        orderQueryRespDto.setOrdAmt(NumberUtils.centToYuan(jumpPayQueryResponse.getJumpPayQueryResBody().getAmount()));
//        orderQueryRespDto.setBalance(NumberUtils.centToYuan(jumpPayQueryResponse.getJumpPayQueryResBody().getBalance()));
//        orderQueryRespDto.setPayOrdId(jumpPayQueryResponse.getJumpPayQueryResBody().getPaymentNo());
//        String status = dealStatus(jumpPayQueryResponse.getJumpPayQueryResBody().getStatus());
//        orderQueryRespDto.setTxnStatus(status);
//        orderQueryRespDto.setUserId(jumpPayQueryResponse.getJumpPayQueryResBody().getOpenID());
//        orderQueryRespDto.setPayerFee(NumberUtils.centToYuan(jumpPayQueryResponse.getJumpPayQueryResBody().getPayerFee()));
//        orderQueryRespDto.setCouponAmount(NumberUtils.centToYuan(jumpPayQueryResponse.getJumpPayQueryResBody().getCouponAmount()));
//        orderQueryRespDto.setSplitType(jumpPayQueryResponse.getJumpPayQueryResBody().getSplitType());
//        orderQueryRespDto.setSplitResult(jumpPayQueryResponse.getJumpPayQueryResBody().getSplitResult());
//        return orderQueryRespDto;
//    }
//
//    private String dealJumpRedirectSource(String appType) {
//        String redirectSource = "20";
//        if (AppTypeEnum.JSAPI.getCode().equals(appType)) {
//            redirectSource = "30";
//        } else if (AppTypeEnum.MINI.getCode().equals(appType)) {
//            redirectSource = "40";
//        } else if (AppTypeEnum.APP.getCode().equals(appType)) {
//            redirectSource = "10";
//        } else if (AppTypeEnum.H5.getCode().equals(appType)) {
//            redirectSource = "20";
//        }
//        return redirectSource;
//    }
//
//    private String dealJumpPayWay(String appType) {
//        String payWay = "45";
//        if (AppTypeEnum.JSAPI.getCode().equals(appType)) {
//            payWay = "50";
//        } else if (AppTypeEnum.MINI.getCode().equals(appType)) {
//            payWay = "51";
//        } else if (AppTypeEnum.APP.getCode().equals(appType)) {
//            payWay = "46";
//        } else if (AppTypeEnum.LIFE.getCode().equals(appType)) {
//            payWay = "50";
//        } else if (AppTypeEnum.H5.getCode().equals(appType)) {
//            payWay = "45";
//        }
//        return payWay;
//    }
//
//
//    /**
//     * 根据请求参数中的渠道编号获取中金B2C渠道支付方式
//     *
//     * @param gateBankId
//     * @return
//     */
//    private String dealJumpPayType(String gateBankId) {
//        if (StringUtils.isEmpty(gateBankId)) {
//            return "";
//        }
//        if (gateBankId.contains("ALIPAY")) {
//            return "32";
//        } else if (gateBankId.contains("WECHATPAY")) {
//            return "31";
//        } else {
//            return "";
//        }
//    }
//
//    private H5PayRespDto dealJumpPayH5RespDto(JumpPayResponse jumpPayResponse, H5PayReqDto h5PayReqDto) {
//        H5PayRespDto h5PayRespDto = new H5PayRespDto();
//        h5PayRespDto.setAuthCode(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        h5PayRespDto.setResponseCode(jumpPayResponse.getJumpPayResBody().getResponseCode());
//        h5PayRespDto.setSplitType(jumpPayResponse.getJumpPayResBody().getSplitType());
//        h5PayRespDto.setSplitResult(jumpPayResponse.getJumpPayResBody().getSplitResult());
//        h5PayRespDto.setResponseMessage(jumpPayResponse.getJumpPayResBody().getEsponseMessage());
//        h5PayRespDto.setBankTxTime(jumpPayResponse.getJumpPayResBody().getBankTxTime());
//        h5PayRespDto.setExpireTime(jumpPayResponse.getJumpPayResBody().getExpireTime());
//        h5PayRespDto.setMessage(jumpPayResponse.getJumpPayResBody().getEsponseMessage());
//        h5PayRespDto.setPayInfo(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        h5PayRespDto.setOrdAmt(h5PayReqDto.getOrdAmt());
//        h5PayRespDto.setPayOrdId(h5PayReqDto.getPayOrdId());
//        return h5PayRespDto;
//    }
//
//    private AppPayRespDto dealJumpPayAppRespDto(JumpPayResponse jumpPayResponse, AppPayReqDto appPayReqDto) {
//        AppPayRespDto appPayRespDto = new AppPayRespDto();
//        appPayRespDto.setAuthCode(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        appPayRespDto.setResponseCode(jumpPayResponse.getJumpPayResBody().getResponseCode());
//        appPayRespDto.setSplitType(jumpPayResponse.getJumpPayResBody().getSplitType());
//        appPayRespDto.setSplitResult(jumpPayResponse.getJumpPayResBody().getSplitResult());
//        String payInfo = StringEscapeUtils.unescapeJava(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        appPayRespDto.setPayInfo(payInfo);
//        appPayRespDto.setBankTxTime(jumpPayResponse.getJumpPayResBody().getBankTxTime());
//        appPayRespDto.setExpireTime(jumpPayResponse.getJumpPayResBody().getExpireTime());
//        appPayRespDto.setMessage(jumpPayResponse.getJumpPayResBody().getEsponseMessage());
//        appPayRespDto.setOrdAmt(appPayReqDto.getOrdAmt());
//        appPayRespDto.setPayOrdId(appPayReqDto.getPayOrdId());
//        return appPayRespDto;
//    }
//
//    private PubPayRespDto dealJumpPayPubRespDto(JumpPayResponse jumpPayResponse, PubPayReqDto pubPayReqDto) {
//        PubPayRespDto pubPayRespDto = new PubPayRespDto();
//        pubPayRespDto.setAuthCode(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        pubPayRespDto.setResponseCode(jumpPayResponse.getJumpPayResBody().getResponseCode());
//        pubPayRespDto.setSplitType(jumpPayResponse.getJumpPayResBody().getSplitType());
//        pubPayRespDto.setSplitResult(jumpPayResponse.getJumpPayResBody().getSplitResult());
//        pubPayRespDto.setPayInfo(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        pubPayRespDto.setBankTxTime(jumpPayResponse.getJumpPayResBody().getBankTxTime());
//        pubPayRespDto.setExpireTime(jumpPayResponse.getJumpPayResBody().getExpireTime());
//        pubPayRespDto.setMessage(jumpPayResponse.getJumpPayResBody().getEsponseMessage());
//        pubPayRespDto.setOrdAmt(pubPayReqDto.getOrdAmt());
//        pubPayRespDto.setPayOrdId(pubPayReqDto.getPayOrdId());
//        return pubPayRespDto;
//    }
//
//    private H5PayRespDto dealJumpPayMinibRespDto(JumpPayResponse jumpPayResponse, H5PayReqDto h5PayReqDto) {
//        H5PayRespDto h5PayRespDto = new H5PayRespDto();
//        h5PayRespDto.setAuthCode(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        h5PayRespDto.setResponseCode(jumpPayResponse.getJumpPayResBody().getResponseCode());
//        h5PayRespDto.setSplitType(jumpPayResponse.getJumpPayResBody().getSplitType());
//        h5PayRespDto.setSplitResult(jumpPayResponse.getJumpPayResBody().getSplitResult());
//        h5PayRespDto.setPayInfo(jumpPayResponse.getJumpPayResBody().getAuthCode());
//        h5PayRespDto.setBankTxTime(jumpPayResponse.getJumpPayResBody().getBankTxTime());
//        h5PayRespDto.setExpireTime(jumpPayResponse.getJumpPayResBody().getExpireTime());
//        h5PayRespDto.setMessage(jumpPayResponse.getJumpPayResBody().getEsponseMessage());
//        h5PayRespDto.setOrdAmt(h5PayReqDto.getOrdAmt());
//        h5PayRespDto.setPayOrdId(h5PayReqDto.getPayOrdId());
//        return h5PayRespDto;
//    }
//
//    public String verifyBizSys(String bizSysId) {
//        R result = txnBaseFeign.findOne(bizSysId);
//        if (result.getData() == null) {
//            return "未知";
//        }
//        BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), BizSysInfo.class);
//        return bizSysInfo.getName();
//    }
//
//}
