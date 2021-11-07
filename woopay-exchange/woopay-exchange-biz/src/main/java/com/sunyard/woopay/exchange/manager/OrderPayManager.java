package com.sunyard.woopay.exchange.manager;

import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateException;
import com.sunyard.woopay.common.core.exception.PayOrderBizException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.dto.PayReqDto;
import com.sunyard.woopay.exchange.dto.PayRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.exchange.token.util.JsonUtils;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.channel.dto.*;
import com.sunyard.woopay.service.channel.factory.ChannelFeignFactory;
import com.sunyard.woopay.service.channel.feign.ChannelFeign;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayChnLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import com.sunyard.woopay.service.report.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.report.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.report.feign.WoopayRouteFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author wd
 * @program: woopay
 * @description: 支付业务流程
 * @date 2021-03-26 09:03:58
 * @Version 1.0
 */
@Slf4j
@Service
public class OrderPayManager {

    @Autowired
    private WoopayOrderFeign orderServiceFeign;

    @Autowired
    private WoopayRouteFeign routeServiceFeign;

	@Autowired
	private ChannelFeignFactory channelFeignFactory;

    @Autowired
    private TxnBaseFeign txnBaseFeign;

    @Autowired
    private RabbitService rabbitService;

    @Value("${order.direct2.exchange.name}")
    private String exchangeName;

    @Value("${order.direct2.report.key}")
    private String routeKey;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    public ApiRespDto<com.sunyard.woopay.exchange.dto.PayRespDto> pay(PayReqDto reqDto) {
        ApiRespDto<PayRespDto> apiRespDto = new ApiRespDto<PayRespDto>();
        //1. 校验上传的请求参数
        log.info("=======================支付流程正式发起，开始校验请求业务参数===========================");
        log.info("支付请求参数：{}", JsonUtils.toJsonString(reqDto));
        try {
            reqDto.validateParam();
            //2. 查询主订单信息
            log.info("=================》请求订单服务查询主订单信息：【系统编号：{},请求订单号：{}】", reqDto.getBizSysId(), reqDto.getReqOrdId());
            ResponseDto<OrdLog> ordLogResponseDto = orderServiceFeign.findOneByReq(reqDto.getBizSysId(), reqDto.getReqOrdId());
            if (ordLogResponseDto == null) {
                throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
            }
            log.info("=================》收到订单服务返回的主订单信息：{}：", JSONObject.toJSON(ordLogResponseDto));
            OrdLog ordLog = ordLogResponseDto.getBizContent();
            if (null == ordLog) {
                throw new OrderPayDealException(OrderPayDealError.NO_ORDER_DATA_ERROR);
            }
            //4. 业务校验
			log.info("开始进行订单业务校验");
            validate(ordLog, reqDto);

            //5. 根据请求参数（业务系统，业务类型，应用类型）查询网关业务权限
            log.info("请求路由服务查询路由信息：【系统编号：{},网关银行编号：{},业务类型：{},应用类型：{}】", reqDto.getBizSysId(), reqDto.getGateBankId(), reqDto.getBizType(), reqDto.getAppType());
            ResponseDto<String> responseDto = routeServiceFeign.findOneByAuth(reqDto.getBizSysId(), reqDto.getGateBankId(), reqDto.getBizType(), reqDto.getAppType());
            if (responseDto == null) {
                throw new OrderPayDealException(OrderPayDealError.ROUTE_SERVICE_ERROR);
            }
            log.info("收到路由服务返回的路由信息：{}：", JSONObject.toJSON(responseDto));
            //获取所配置的路由编号
            String routerId = responseDto.getBizContent();
            if (null == routerId) {
                throw new OrderPayDealException(OrderPayDealError.ROUTE_NO_ERROR);
            }
            //查询路由规则
            BigDecimal totalAmt = new BigDecimal(reqDto.getTotalAmt());
            log.info("请求路由服务查询路由规则信息：【系统编号：{},路由编号：{},网关银行编号：{},订单金额：{}】", reqDto.getBizSysId(), routerId, reqDto.getGateBankId(), totalAmt.setScale(2, BigDecimal.ROUND_HALF_DOWN).toString());
            ResponseDto<BizSysRouteRuleInfo> responseDto1 = routeServiceFeign.findRouteInfo(reqDto.getBizSysId(), routerId, reqDto.getGateBankId(), totalAmt.setScale(2, BigDecimal.ROUND_HALF_DOWN).toString());
            if (responseDto1 == null) {
                throw new OrderPayDealException(OrderPayDealError.ROUTE_SERVICE_ERROR);
            }
            log.info("收到路由服务返回的路由规则信息：{}", JSONObject.toJSON(responseDto1));
            if (responseDto1.isFail() || responseDto1.getBizContent() == null) {
                throw new OrderPayDealException(OrderPayDealError.NO_ROUTE_RULE_ERROR);
            }
            BizSysRouteRuleInfo bizSysRouteRuleInfo = responseDto1.getBizContent();
            //从路由规则中获取网关渠道id
            String gateChnId = bizSysRouteRuleInfo.getGateChnId();
            //创建商户线上支付订单
            ordLog = createChnOnlinePayOrdLog(ordLog, gateChnId, reqDto.getGateBankId());

            //根据网关渠道id获取应用商户号
            ResponseDto<BizSysMchChannelConf> result = routeServiceFeign.findMchChannel(reqDto.getBizSysId(), gateChnId);
            if (result.isFail() || result.getBizContent() == null) {
                throw new OrderPayDealException(OrderPayDealError.NO_MCH_CHANNEL_CONF_ERROR);
            }
            BizSysMchChannelConf bizSysMchChannelConf = result.getBizContent();
            String costRate = bizSysMchChannelConf.getCostRate();
            if (StringUtils.isEmpty(costRate)) {
                log.error("渠道{}的网关渠道配置中手续费率公式未配置！", gateChnId);
                throw new OrderPayDealException(OrderPayDealError.CHANNEL_CONF_NO_COST_RATE_ERROR);
            }
            //计算并记录当前订单相关手续费
            log.info("==================开始计算订单手续费。。。。。。。。。。。。。。。");
            ResponseDto dealOrdersFeeAmtResponse = orderServiceFeign.dealOrdersFeeAmt(ordLog, bizSysMchChannelConf.getCostRate());
            if (!dealOrdersFeeAmtResponse.isSuccess()) {
                throw new OrderPayDealException(dealOrdersFeeAmtResponse.getSubCode(), dealOrdersFeeAmtResponse.getSubMsg());
            }
            boolean dealOrdersFeeAmtResult = (boolean) dealOrdersFeeAmtResponse.getBizContent();
            if (!dealOrdersFeeAmtResult) {
                throw new OrderPayDealException(OrderPayDealError.ORDER_FEE_AMT_DEAL_ERROR);
            }
            //6.发送下单请求到第三方请求支付
            //组装渠道请求参数
            //app支付请求参数封装
            AppPayReqDto appPayReqDto = null;
            //H5支付请求参数封装
            H5PayReqDto h5PayReqDto = null;
            //公众号或生活号支付请求参数封装
            PubPayReqDto pubPayReqDto = null;
			ChannelFeign channelFeign = channelFeignFactory.getFeign(reqDto.getPayChannel());
			//APP 01
			if (AppTypeEnum.APP.getCode().equals(reqDto.getAppType())) {
				appPayReqDto = createAppPayReqDto(ordLog, reqDto,gateChnId);
				log.info("=================》发送到{}渠道的下单请求:{}", GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(), JSON.toJSON(appPayReqDto));
				ResponseDto<AppPayRespDto> response = channelFeign.appPay(appPayReqDto);
				log.info("=================》收到{}渠道的下单响应:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(),JSON.toJSON(response));
				if (response == null) {
					throw new OrderPayDealException(OrderPayDealError.CHANNEL_SERVICE_ERROR);
				}
				if (response.isSuccess()) {
					return ApiRespDto.success(response);
				} else {
					return ApiRespDto.fail(response);
				}
			//公众号 02
			} else if (AppTypeEnum.JSAPI.getCode().equals(reqDto.getAppType())) {
                    pubPayReqDto = createPubReqDto(ordLog, reqDto,gateChnId);
				    log.info("=================》发送到{}渠道的下单请求:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(),JSON.toJSON(pubPayReqDto));
                    ResponseDto<PubPayRespDto> response = channelFeign.pubPay(pubPayReqDto);
                    if (response == null) {
                        throw new OrderPayDealException(OrderPayDealError.CHANNEL_SERVICE_ERROR);
                    }
				    log.info("=================》发送到{}渠道的下单请求:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(), JSON.toJSON(response));
                    if (response.isSuccess()) {
                        return ApiRespDto.success(response);
                    } else {
                        return ApiRespDto.fail(response);
                    }
              // 生活号支付 04
             }else if (AppTypeEnum.LIFE.getCode().equals(reqDto.getAppType())) {
				pubPayReqDto = createPubReqDto(ordLog, reqDto,gateChnId);
				log.info("=================》发送到{}渠道的下单请求:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(),JSON.toJSON(pubPayReqDto));
				ResponseDto<PubPayRespDto> response = channelFeign.pubPay(pubPayReqDto);
				if (response == null) {
					throw new OrderPayDealException(OrderPayDealError.CHANNEL_SERVICE_ERROR);
				}
				log.info("=================》发送到{}渠道的下单请求:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(), JSON.toJSON(response));
				if (response.isSuccess()) {
					return ApiRespDto.success(response);
				} else {
					return ApiRespDto.fail(response);
				}
				//pc网页支付 05
			} else if (AppTypeEnum.WEB.getCode().equals(reqDto.getAppType())) {
				if(GateChnTypeEnum.WXPAY.getCode().equals(reqDto.getPayChannel()) || GateChnTypeEnum.ZJB2C.getCode().equals(reqDto.getPayChannel())){
					ScanPayReqDto scanPayReqDto = pageScanPayReqDto(ordLog, reqDto,gateChnId);
					log.info("=================》发送到{}渠道的下单请求:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(), JSON.toJSON(scanPayReqDto));
					ResponseDto<ScanPayRespDto> response = channelFeign.scanCodePay(scanPayReqDto);
					if (response == null) {
						throw new OrderPayDealException(OrderPayDealError.WECHAT_SERVICE_ERROR);
					}
					log.info("=================》收到到{}渠道的响应结果:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(),JSON.toJSON(response));
					if (response.isSuccess()) {
						PayRespDto payRespDto = new PayRespDto();
						payRespDto.setPayOrdId(response.getBizContent().getPayOrdId());
						payRespDto.setPayInfo(response.getBizContent().getCodeUrl());
						payRespDto.setCodeImgUrl(response.getBizContent().getCodeImgUrl());
						return ApiRespDto.success(ResponseDto.successResp(payRespDto));
					} else {
						return ApiRespDto.fail(response);
					}
				}else{
					h5PayReqDto = createH5PayReqDto(ordLog, reqDto,gateChnId);
					log.info("=================》发送到{}渠道的下单请求:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(), JSON.toJSON(h5PayReqDto));
					ResponseDto<H5PayRespDto> response = channelFeign.pagePay(h5PayReqDto);
					if (response == null) {
						throw new OrderPayDealException(OrderPayDealError.CHANNEL_SERVICE_ERROR);
					}
					log.info("=================》收到到{}渠道的响应结果:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(),JSON.toJSON(response));
					if (response.isSuccess()) {
						return ApiRespDto.success(response);
					} else {
						return ApiRespDto.fail(response);
					}
				}
			} else {//H5支付 06  或小程序支付 03

                h5PayReqDto = createH5PayReqDto(ordLog, reqDto,gateChnId);
                if(reqDto.getGateBankId().contains("WECHATPAY") || reqDto.getGateBankId().contains("WXPAY")){
                    // 微信
                    h5PayReqDto.setOpenID(reqDto.getOpenid());
                } else if(reqDto.getGateBankId().contains("ALIPAY")){
                    // 支付宝
                    h5PayReqDto.setPayerID(reqDto.getBuyerId());
                }

				log.info("=================》发送到{}渠道的下单请求:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(),JSON.toJSON(h5PayReqDto));
				ResponseDto<H5PayRespDto> response = channelFeign.h5Pay(h5PayReqDto);
				if (response == null) {
					throw new OrderPayDealException(OrderPayDealError.CHANNEL_SERVICE_ERROR);
				}
				log.info("=================》收到到{}渠道的响应结果:{}",GateChnTypeEnum.get(reqDto.getPayChannel()).getCode(),JSON.toJSON(response));
				if (response.isSuccess()) {
					return ApiRespDto.success(response);
				} else {
					return ApiRespDto.fail(response);
				}
			}
        } catch (Exception e) {
            log.error("业务异常：", e);
            if (e instanceof PayOrderBizException) {
                apiRespDto.setCode(ApiRespCode.FAIL.value());
                apiRespDto.setMsg(ApiRespCode.FAIL.name());
                apiRespDto.setSubCode(((PayOrderBizException) e).getCode());
                apiRespDto.setSubMsg(((PayOrderBizException) e).getMsg());
			} else if (e instanceof OrderPayDealException) {
				apiRespDto.setCode(ApiRespCode.FAIL.value());
				apiRespDto.setMsg(ApiRespCode.FAIL.name());
				apiRespDto.setSubCode(((OrderPayDealException) e).getErrCode());
				apiRespDto.setSubMsg(((OrderPayDealException) e).getMessage());
            } else if (e instanceof ParamValidateException) {
                apiRespDto.setCode(ApiRespCode.MISS_PARAM.value());
                apiRespDto.setMsg(ApiRespCode.MISS_PARAM.name());
                apiRespDto.setSubCode(((ParamValidateException) e).getCode());
                apiRespDto.setSubMsg(((ParamValidateException) e).getMsg());
            } else {
                log.error("系统错误：", e);
                apiRespDto.setCode(ApiRespCode.FAIL.value());
                apiRespDto.setMsg(ApiRespCode.FAIL.name());
                apiRespDto.setSubCode("20000001");
                apiRespDto.setSubMsg(e.getMessage());
            }
        }
        return apiRespDto;
    }

    /**
     * 组装扫码支付请求参数
     *
     * @param ordLog
     * @param reqDto
     * @return
     */
    private ScanPayReqDto pageScanPayReqDto(OrdLog ordLog, PayReqDto reqDto,String gateChnId) {
        ScanPayReqDto scanPayReqDto = new ScanPayReqDto();
        scanPayReqDto.setBizSysId(reqDto.getBizSysId());
        scanPayReqDto.setOrdAmt(ordLog.getOrdAmt());
		//渠道请求支付订单号
        scanPayReqDto.setPayOrdId(ordLog.getChnReqPayOrdId());
        scanPayReqDto.setSubject(ordLog.getSubject());
        scanPayReqDto.setGateChnId(gateChnId);
        scanPayReqDto.setGateBankId(reqDto.getGateBankId());
        scanPayReqDto.setReturnUrl(ordLog.getReturnUrl());
        scanPayReqDto.setQuitUrl(ordLog.getQuitUrl());
		long expireTime = Long.parseLong(ordLog.getOverTime());
		scanPayReqDto.setExpirePeriod(expireTime>120L?120L:expireTime);
		scanPayReqDto.setPlatformName(ordLog.getPlatName());
        scanPayReqDto.setAppType(reqDto.getAppType());
        return scanPayReqDto;
    }

    private OrdLog createChnOnlinePayOrdLog(OrdLog ordLog, String gateChnId, String gateBankId) {
        //更新订单状态为等待支付
        ordLog.setTxnStatus(TradeStatusEnum.WAIT.getCode());
        ordLog.setGateBankId(gateBankId);
        ordLog.setGateChnId(gateChnId);
        DateTime updateTime = new DateTime();
        ordLog.setUpdTime(updateTime);
        Boolean updateResult = (Boolean) orderServiceFeign.updateOrder(ordLog).getBizContent();
        if (updateResult) {
            log.info("================================》主订单已更新为支付中状态！");
        } else {
            log.error("主订单信息更新失败！");
            throw PayOrderBizException.UPDATE_ORDER_STATUS_ERROR;
        }
        //根据主单信息获取商户订单信息
        log.debug("根据主单信息获取商户订单信息开始..............");
        List<MchOrdLog> mchOrdLogs = orderServiceFeign.findMchOrdById(ordLog.getBizSysId(), ordLog.getPayOrdId()).getBizContent();
        //更新商户单信息
        log.debug("开始更新商户单信息..............");
        updateMchOrdLog(ordLog, mchOrdLogs, gateChnId, gateBankId);
        //查询商户线上支付订单信息
        log.debug("查询商户线上支付订单信息..............");
        List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs = new ArrayList<>();
        for (MchOrdLog mchOrdLog : mchOrdLogs) {
            MchOrdOnlinePayLog mchOrdOnlinePayLog = orderServiceFeign.findMchOnlineById(mchOrdLog.getBizSysId(), mchOrdLog.getMchOrdId(), mchOrdLog.getMerchantId()).getBizContent();
            mchOrdOnlinePayLog = pageMchOrdOnlinePayLog(mchOrdOnlinePayLog, ordLog, gateChnId, gateBankId);
            mchOrdOnlinePayLogs.add(mchOrdOnlinePayLog);
        }
        //更新商户线上支付单信息
        log.debug("开始更新商户线上支付单信息================================》");
        updateMchOrdOnlinePaylog(mchOrdOnlinePayLogs);
        //创建线上渠道支付流水
        return createMchOrdOnlinePayChnLog(ordLog, mchOrdOnlinePayLogs, gateChnId, gateBankId);
    }

    private MchOrdOnlinePayLog pageMchOrdOnlinePayLog(MchOrdOnlinePayLog mchOrdOnlinePayLog, OrdLog ordLog, String gateChnId, String gateBankId) {
        mchOrdOnlinePayLog.setTxnStatus(TradeStatusEnum.WAIT.getCode());
        mchOrdOnlinePayLog.setGateBankId(gateBankId);
        mchOrdOnlinePayLog.setGateChnId(gateChnId);
        mchOrdOnlinePayLog.setUpdTime(ordLog.getUpdTime());
        return mchOrdOnlinePayLog;
    }

    private OrdLog createMchOrdOnlinePayChnLog(OrdLog ordLog, List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs, String gateChnId, String gateBankId) {
        List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = new ArrayList<>();
        String chnReqPayOrdId = sequence.nextNo();
        for (MchOrdOnlinePayLog mchOrdOnlinePayLog : mchOrdOnlinePayLogs) {
            MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog = new MchOrdOnlinePayChnLog();
            mchOrdOnlinePayChnLog.setId(sequence.nextNo());
            mchOrdOnlinePayChnLog.setBizSysId(mchOrdOnlinePayLog.getBizSysId());
            mchOrdOnlinePayChnLog.setMchOrdId(mchOrdOnlinePayLog.getMchOrdId());
            mchOrdOnlinePayChnLog.setMchPayOrdId(mchOrdOnlinePayLog.getMchPayOrdId());//商户支付流水号
            //渠道请求支付流水号
            mchOrdOnlinePayChnLog.setChnReqPayOrdId(chnReqPayOrdId);
            mchOrdOnlinePayChnLog.setMerchantId(mchOrdOnlinePayLog.getMerchantId());//商户号
            mchOrdOnlinePayChnLog.setOrdAmt(mchOrdOnlinePayLog.getOrdAmt());
            mchOrdOnlinePayChnLog.setFeeAmt(mchOrdOnlinePayLog.getFeeAmt());
            mchOrdOnlinePayChnLog.setPayEndTime(ordLog.getPayEndTime());
            mchOrdOnlinePayChnLog.setTxnStatus(mchOrdOnlinePayLog.getTxnStatus());
            mchOrdOnlinePayChnLog.setGateBankId(gateBankId);
            mchOrdOnlinePayChnLog.setGateChnId(gateChnId);
            mchOrdOnlinePayChnLog.setRemark(mchOrdOnlinePayLog.getRemark());
//			mchOrdOnlinePayChnLog.setRespCode();//返回码
//			mchOrdOnlinePayChnLog.setRespMsg();//返回描述
//			mchOrdOnlinePayChnLog.setBankDate();//上游返回日期
//			mchOrdOnlinePayChnLog.setBankSeqId();//上游返回流水
            mchOrdOnlinePayChnLog.setCrtDate(DateUtils.getDate());
            mchOrdOnlinePayChnLog.setCrtTime(ordLog.getUpdTime());
            mchOrdOnlinePayChnLog.setUpdTime(ordLog.getUpdTime());
            mchOrdOnlinePayChnLogList.add(mchOrdOnlinePayChnLog);
        }
        log.info("=======================开始创建商户线上渠道支付流水============================");
        ResponseDto responseDto = orderServiceFeign.createMchOrdOnlinePayChnLogs(mchOrdOnlinePayChnLogList);
        log.info("=======================》商户线上渠道支付流水入库结果：{}", JSONObject.toJSON(responseDto));
        if (!responseDto.isSuccess()) {
            throw PayOrderBizException.PAY_CHN_ORD_CREATE_ERROR;
        }
        Boolean createResult = (Boolean) responseDto.getBizContent();
        if (!createResult) {
            throw PayOrderBizException.PAY_CHN_ORD_CREATE_ERROR;
        }
        //将渠道请求支付订单号更新到主订单表中
        ordLog.setChnReqPayOrdId(chnReqPayOrdId);
        orderServiceFeign.updateOrder(ordLog);
        log.info("商户线上渠道申请支付订单号更新到主订单成功！");
        return ordLog;
    }

    /**
     * 更新商户线上支付订单信息
     *
     * @param mchOrdOnlinePayLogs
     */
    private void updateMchOrdOnlinePaylog(List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs) {
        log.debug("开始更新商户线上支付订单信息...............");
        ResponseDto responseDto = orderServiceFeign.updateMchOrdOnlinePayLogs(mchOrdOnlinePayLogs);
        log.debug("=======================》更新商户线上支付订单信息结果：{}", responseDto.getBizContent());
        if (!responseDto.isSuccess()) {
            throw PayOrderBizException.PAY_ONLINE_ORD_UPDATE_ERROR;
        }
    }

    /**
     * 更新商户订单信息
     *
     * @param mchOrdLogs
     * @param gateChnId
     * @param gateBankId
     */
    private void updateMchOrdLog(OrdLog ordLog, List<MchOrdLog> mchOrdLogs, String gateChnId, String gateBankId) {
        List<MchOrdLog> mchOrdLogList = new ArrayList<>();
        for (MchOrdLog mchOrdLog : mchOrdLogs) {
            mchOrdLog.setGateBankId(gateBankId);
            mchOrdLog.setGateChnId(gateChnId);
            mchOrdLog.setTxnStatus(ordLog.getTxnStatus());
            mchOrdLog.setUpdTime(ordLog.getUpdTime());
            mchOrdLogList.add(mchOrdLog);
        }
        log.debug("开始更新商户订单信息.................");
        ResponseDto responseDto = orderServiceFeign.updateMchOrdLogs(mchOrdLogList);
        log.debug("=======================》更新商户订单信息结果：{}", JSONObject.toJSON(responseDto));
        if (!responseDto.isSuccess()) {
            throw PayOrderBizException.PAY_ORD_UPDATE_ERROR;
        }
    }

    /***
     * 组装公众号支付请求参数
     * @param ordLog
     * @param reqDto
     * @return
     */
    private PubPayReqDto createPubReqDto(OrdLog ordLog, PayReqDto reqDto,String gateChnId) {
        PubPayReqDto pubPayReqDto = new PubPayReqDto();
        pubPayReqDto.setBizSysId(reqDto.getBizSysId());
        pubPayReqDto.setUserId(ordLog.getBizUsrId());
        pubPayReqDto.setOutTime(Integer.parseInt(ordLog.getOverTime()));
        pubPayReqDto.setOrdAmt(ordLog.getOrdAmt());
        pubPayReqDto.setPayOrdId(ordLog.getChnReqPayOrdId());//渠道请求支付订单号
        pubPayReqDto.setSubject(ordLog.getSubject());
        pubPayReqDto.setGateBankId(reqDto.getGateBankId());
        pubPayReqDto.setTerminalIp(ordLog.getTerminalIp());
        if (AppTypeEnum.JSAPI.getCode().equals(reqDto.getAppType())) {
            pubPayReqDto.setSubAppId(reqDto.getOpenid());//微信公众号商户appid
			pubPayReqDto.setOpenid(reqDto.getOpenid());
        } else if (AppTypeEnum.LIFE.getCode().equals(reqDto.getAppType())) {
            pubPayReqDto.setBuyerId(reqDto.getBuyerId());//支付宝生活号用户号
        }
        pubPayReqDto.setGateChnId(gateChnId);
        pubPayReqDto.setAppType(ordLog.getAppType());
		long expireTime = Long.parseLong(ordLog.getOverTime());
		pubPayReqDto.setExpirePeriod(expireTime>120L?120L:expireTime);
		pubPayReqDto.setPlatformName(ordLog.getPlatName());
        pubPayReqDto.setAppType(reqDto.getAppType());
        return pubPayReqDto;
    }

    /**
     * 组装 网页支付请求参数
     *
     * @param ordLog
     * @param reqDto
     * @return
     */
    private H5PayReqDto createH5PayReqDto(OrdLog ordLog, PayReqDto reqDto,String gateChnId) {
        H5PayReqDto h5PayReqDto = new H5PayReqDto();
        h5PayReqDto.setOrdAmt(ordLog.getOrdAmt());// 订单金额
        h5PayReqDto.setSubject(ordLog.getSubject()); //订单标题
        h5PayReqDto.setGateBankId(reqDto.getGateBankId());//网关银行编号
        h5PayReqDto.setPayOrdId(ordLog.getChnReqPayOrdId());//渠道请求支付订单号
        h5PayReqDto.setTerminalIp(ordLog.getTerminalIp());
        String returnUrl = ordLog.getReturnUrl();
        returnUrl = getUrl(ordLog, returnUrl, NotifyTypeEnum.RETURN_URL.getCode());
        h5PayReqDto.setQuitUrl(ordLog.getQuitUrl());
        h5PayReqDto.setReturnUrl(returnUrl);
        h5PayReqDto.setBizSysId(reqDto.getBizSysId());
        h5PayReqDto.setGateChnId(gateChnId);
		long expireTime = Long.parseLong(ordLog.getOverTime());
		h5PayReqDto.setExpirePeriod(expireTime>120L?120L:expireTime);
		h5PayReqDto.setPlatformName(ordLog.getPlatName());
		h5PayReqDto.setAppType(reqDto.getAppType());
        return h5PayReqDto;
    }

    private String getUrl(OrdLog ordLog, String url, String urlType) {
        if (StringUtils.isEmpty(url)) {
            ResponseDto<String> responseDto = txnBaseFeign.selectNotifyUrlByBizAndType(ordLog.getBizSysId(), urlType, SecurityConstants.FROM_IN);
            if (responseDto == null) {
                throw new OrderPayDealException(OrderPayDealError.ZJB2B_SERVICE_ERROR);
            }
            url = responseDto.getBizContent()==null?"":responseDto.getBizContent();
            return url;
        }
        return url;
    }


    /**
     * 组装app支付请求参数
     *
     * @param ordLog
     * @param reqDto
     * @return
     */
    private AppPayReqDto createAppPayReqDto(OrdLog ordLog, PayReqDto reqDto,String gateChnId) {
        AppPayReqDto appPayReqDto = new AppPayReqDto();
        appPayReqDto.setOrdAmt(ordLog.getOrdAmt());//订单金额
        appPayReqDto.setSubject(ordLog.getSubject());//订单标题
        appPayReqDto.setGateBankId(reqDto.getGateBankId());//网关银行
        appPayReqDto.setPayOrdId(ordLog.getChnReqPayOrdId());//渠道请求支付订单号
        appPayReqDto.setTerminalIp(ordLog.getTerminalIp());//中断ip
        appPayReqDto.setBizSysId(reqDto.getBizSysId());
        appPayReqDto.setGateChnId(gateChnId);
        appPayReqDto.setAppType(ordLog.getAppType());
        appPayReqDto.setPlatformName(ordLog.getPlatName());
        long expireTime = Long.parseLong(ordLog.getOverTime());
        appPayReqDto.setExpirePeriod(expireTime>120L?120L:expireTime);
        appPayReqDto.setAppType(reqDto.getAppType());
        return appPayReqDto;
    }


    /**
     * 订单支付校验
     *
     * @param ordLog
     * @param reqDto
     */
    private void validate(OrdLog ordLog, PayReqDto reqDto) {
        //订单基本信息一致性校验
        validateParamsData(ordLog, reqDto);
        //是否重复支付校验
        validateOrderRepeatability(ordLog);
    }


    /**
     * 订单基本信息一致性校验
     */
    private void validateParamsData(OrdLog ordLog, PayReqDto reqDto) {
        //订单金额不一致
        if (!reqDto.getTotalAmt().equals(ordLog.getOrdAmt().toString())) {
            throw new OrderPayDealException(OrderPayDealError.DIF_ORDER_AMT_ERROR);
        }
        //应用类型不一致
        if (!reqDto.getAppType().equals(ordLog.getAppType())) {
            throw new OrderPayDealException(OrderPayDealError.ORDER_APP_TYPE_ERROR);
        }
    }

    /**
     * 是否重复支付校验
     *
     * @return
     */
    private void validateOrderRepeatability(OrdLog ordLog) {
        //如何订单状态是待支付状态，则可直接发起支付
        if (TradeStatusEnum.INIT.getCode().equals(ordLog.getTxnStatus())) {
            return;
            //如何主订单已是支付中状态，则查询其更新时间离现在最近的商户线上渠道支付订单；
        } else if (TradeStatusEnum.WAIT.getCode().equals(ordLog.getTxnStatus())) {
            //查询商户订单中的上次支付过的网关渠道
            log.info("发送到订单服务的请求参数：【业务系统：{} ，支付订单号：{}】", ordLog.getBizSysId(), ordLog.getPayOrdId());
            String gateChnId = orderServiceFeign.selectMchOrdLogGateChnIdByMasterOrdId(ordLog.getBizSysId(), ordLog.getPayOrdId()).getBizContent();
            if (gateChnId == null) {
                return;
            }
            //根据商户上次支付的网关渠道及其渠道请求支付流水号查询对应渠道流水数组
            List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogs = orderServiceFeign.findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(ordLog.getBizSysId(), ordLog.getChnReqPayOrdId(), gateChnId).getBizContent();
            //暂无线上渠道支付流水
            if (mchOrdOnlinePayChnLogs == null || mchOrdOnlinePayChnLogs.size() == 0) {
                return;
            }
            OrderQueryReqDto orderQueryReqDto = pageOrderQueryReqDto(ordLog);
            log.info("发到渠道的订单信息查询请求参数：{}", JsonUtils.toJsonString(orderQueryReqDto));
            ResponseDto<OrderQueryRespDto> orderQueryRespDtoResponseDto = null;
			ChannelFeign channelFeign = channelFeignFactory.getFeign(gateChnId);
            String txnStatus = TradeStatusEnum.INIT.getCode();
			orderQueryRespDtoResponseDto = channelFeign.orderQuery(orderQueryReqDto);
			log.info("收到渠道{}返回的订单查询结果信息{}",gateChnId,JsonUtils.toJsonString(orderQueryRespDtoResponseDto));
			txnStatus = dealResponseDto(orderQueryRespDtoResponseDto, ordLog, gateChnId, txnStatus);
            List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = new ArrayList<>();
            for (MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog : mchOrdOnlinePayChnLogs) {
                mchOrdOnlinePayChnLog.setTxnStatus(txnStatus);
                mchOrdOnlinePayChnLogList.add(mchOrdOnlinePayChnLog);
            }
            //更新该笔商户支付订单状态
            orderServiceFeign.updateMchOrdOnlinePayChnLogs(mchOrdOnlinePayChnLogList);
        } else {
            throw new OrderPayDealException(OrderPayDealError.ORDER_BEEN_PAID_ERROR);
        }
    }

    private String dealResponseDto(ResponseDto<OrderQueryRespDto> orderQueryRespDtoResponseDto, OrdLog ordLog, String gateChnId, String txnStatus) {
        if (orderQueryRespDtoResponseDto == null) {
			throw new OrderPayDealException(OrderPayDealError.CHANNEL_SERVICE_ERROR);
        }
        OrderQueryRespDto orderQueryRespDto = orderQueryRespDtoResponseDto.getBizContent();
        log.info("收到渠道查询的订单信息结果：{}", JsonUtils.toJsonString(orderQueryRespDto));
        //渠道订单不存在
        if (orderQueryRespDto == null) {
            return txnStatus;
            //如何渠道查询到该交易，且该笔交易成功的话
        } else if (TradeStatusEnum.SUCCESS.getCode().equals(orderQueryRespDto.getTxnStatus())) {
            //发送支付结果消息到支付结果处理队列
            sendPayResultToMq(ordLog, orderQueryRespDto);
            throw new OrderPayDealException(OrderPayDealError.ORDER_BEEN_PAID_ERROR);
        } else if (TradeStatusEnum.FAIL.getCode().equals(orderQueryRespDto.getTxnStatus())) {
            txnStatus = TradeStatusEnum.FAIL.getCode();
        } else {
            txnStatus = TradeStatusEnum.INIT.getCode();
        }
        return txnStatus;
    }


    private void sendPayResultToMq(OrdLog ordLog, OrderQueryRespDto orderQueryRespDto) {
        log.info("开始将需要更新的订单信息存放到队列中............");
        //组装订单信息更新内容
        OrderStatusDealDto orderStatusDealDto = pageOrderStatusDealDto(ordLog);
        // 交易处理
        //渠道返回流水号
        orderStatusDealDto.setBackSeqId(orderQueryRespDto.getChnOrdId());
        //支付时间
        orderStatusDealDto.setBackTime(orderQueryRespDto.getChnDate());
        // 放到队列中
        String message = JsonUtils.toJsonString(orderStatusDealDto);
        log.info("放入到队列中的接收到的订单结果信息【{}】：", JSONObject.toJSON(orderStatusDealDto));
        //将支付成功的订单放入队列中
        MessageDto messageDto = pageMessageDto(message);
        rabbitService.sendMsgDelay(exchangeName, routeKey, messageDto, 0);
        log.info("支付成功的结果信息存放队列成功！");
    }

    /**
     * 组装队列消息
     *
     * @param message
     * @return
     */
    private MessageDto pageMessageDto(String message) {
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(DateUtils.getDateTime());
        messageDto.setMessageData(message);
        return messageDto;
    }

    private OrderStatusDealDto pageOrderStatusDealDto(OrdLog ordLog) {
        OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
        orderStatusDealDto.setBizSysId(ordLog.getBizSysId());//系统编号
        orderStatusDealDto.setBizUsrId(ordLog.getBizUsrId());//付款方用户号
        orderStatusDealDto.setReqOrdId(ordLog.getReqOrdId());//请求订单号
        orderStatusDealDto.setPayOrdId(ordLog.getPayOrdId());//支付订单号
        orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.PAY.getCode());//流程类型
        orderStatusDealDto.setTxnStatus(TradeStatus.TRADE_STATU_SUCCESS.value());
        orderStatusDealDto.setCount(0);//初始化重回队列次数
        return orderStatusDealDto;
    }

    /**
     * 组装订单查询请求参数
     *
     * @param ordLog
     * @return
     */
    private OrderQueryReqDto pageOrderQueryReqDto(OrdLog ordLog) {
        OrderQueryReqDto orderQueryReqDto = new OrderQueryReqDto();
        orderQueryReqDto.setPayOrdId(ordLog.getChnReqPayOrdId());
        orderQueryReqDto.setBizSysId(ordLog.getBizSysId());
        return orderQueryReqDto;
    }
}
