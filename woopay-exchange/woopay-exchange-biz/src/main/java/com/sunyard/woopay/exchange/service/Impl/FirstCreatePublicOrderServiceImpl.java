package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import com.sunyard.woopay.exchange.dto.GeneralOrderReqDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.order.dto.PayOrderRespDto;
import com.sunyard.woopay.service.order.dto.PublicOrderDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import com.sunyard.woopay.service.report.feign.WoopayRouteFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description 普通支付首次创建订单服务
 * @Author : diao.w
 * @Date : 2021/1/22 15:30
 * @Version : 1.0
 */
@Slf4j
@Service("firstCreatePublicOrderService")
public class FirstCreatePublicOrderServiceImpl extends AbstractCommonReqService<GeneralOrderReqDto> {


    @Autowired
    private WoopayOrderFeign orderServiceFeign;

    @Autowired
    private WoopayRouteFeign routeServiceFeign;

    @Autowired
    private TxnBaseFeign txnBaseFeign;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisServiceImpl redisService;

    @Autowired
    private IntoFeign intoFeign;

    @Value("${cashier.url}")
    private String cashierUrl_pre;

    @Value("${cashier.corpUrl}")
    private String corpCashierUrl;

    @Override
    public void bizValidate(ApiReqDto request, GeneralOrderReqDto reqContentDto, Map<String, Object> context) {
        //校验业务系统信息
        verifyBizSysId(request.getSourceId(), reqContentDto, context);
        //验证主单请求订单号是否存在
        log.debug("=================》请求订单服务查询主订单信息：【系统编号：{},请求订单号：{}】", request.getSourceId(), reqContentDto.getReqOrdId());
        ResponseDto<OrdLog> responseDto =
                orderServiceFeign.findOneByReq(request.getSourceId(), reqContentDto.getReqOrdId());
        log.debug("=================》收到订单服务返回的主订单信息：【{}】", JSON.toJSON(responseDto));
        if (responseDto == null) {
            throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
        }
        OrdLog ordLog = responseDto.getBizContent();
        //订单号已存在
        if (null != ordLog) {
            throw new OrderPayDealException(OrderPayDealError.REQ_ORDID_IS_REPEAT);
        }
        //查询业务系统支付方式权限
        log.debug("=================》请求路由服务查询支付权限信息：【系统编号：{},业务类型：{},应用类型：{}】", request.getSourceId(), reqContentDto.getSceneInfoDto().getBizType(), reqContentDto.getSceneInfoDto().getAppType());
        ResponseDto<List<Map<String, String>>> bizSysMchResult = routeServiceFeign.findAllPayAuth(request.getSourceId(), reqContentDto.getSceneInfoDto().getBizType(), reqContentDto.getSceneInfoDto().getAppType());
        if (bizSysMchResult == null) {
            throw new OrderPayDealException(OrderPayDealError.ROUTE_SERVICE_ERROR);
        }
        log.debug("=================》收到路由服务查询到的支付权限信息：【{}】", JSON.toJSON(bizSysMchResult));
        // 查找异常
        if (!bizSysMchResult.isSuccess()) {
            throw new OrderPayDealException(OrderPayDealError.PAY_AUTH_QUERY_ERROR);
        }
        List<Map<String, String>> bizSysMchGateConfDtos = bizSysMchResult.getBizContent();
        //不存在支付方式权限
        if (bizSysMchGateConfDtos.size() <= 0) {
            throw new OrderPayDealException(OrderPayDealError.PAY_AUTH_QUERY_NO_ERROR);
        }
    }

    /**
     * 业务系统校验
     *
     * @param bizSysId
     */
    private void verifyBizSysId(String bizSysId, GeneralOrderReqDto reqContentDto, Map<String, Object> context) {
        R result = txnBaseFeign.searchBizSysInfo(bizSysId);
        if (result.getData() == null) {
            throw new OrderPayDealException(OrderPayDealError.BIZSYSID_NO_ERROR);
        }
        BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), BizSysInfo.class);
        String bizSysType = bizSysInfo.getType();
        context.put("bizSysType", bizSysType);
        if (!SysStatusEnum.NORMAL.getCode().equals(bizSysInfo.getStatus())) {
            throw new OrderPayDealException(OrderPayDealError.BIZSYSID_STATUS_ERROR);
        }
        //只有非直连交易需校验用户进件信息
        /*if(!BizSysTypeEnum.DirectLink.getCode().equals(bizSysType)){
            //查询并校验用户进件结果
			validateUserAuth(reqContentDto,bizSysType);
		}*/
    }

    /**
     * 校验用户号进件状态
     *
     * @param reqContentDto
     * @param bizSysType
     */
    private void validateUserAuth(GeneralOrderReqDto reqContentDto, String bizSysType) {
        //普通电商平台
        if (BizSysTypeEnum.Ecommerce.getCode().equals(bizSysType)) {
            //1. 校验付款方用户信息
            validateUserInfo(reqContentDto.getPayerInfoDto().getPayerId(), BizUserTypeEnum.PERSON.getCode(), "payyer");
            //2. 校验二级商户用户信息
            validateUserInfo(reqContentDto.getGeneralOrderInfoDto().getSellerId(), BizUserTypeEnum.MERCHANT.getCode(), "seller");
        } else if (BizSysTypeEnum.SupplyChain.getCode().equals(bizSysType)) {
            //1. 校验收款方用户信息
            validateUserInfo(reqContentDto.getGeneralOrderInfoDto().getSellerId(), BizUserTypeEnum.MERCHANT.getCode(), "payyer");
            //2. 校验付款方用户信息
            validateUserInfo(reqContentDto.getPayerInfoDto().getPayerId(), BizUserTypeEnum.MERCHANT.getCode(), "seller");
        }

    }

    /**
     * 校验用户号进件状态
     *
     * @param userId
     * @param userType
     * @param userType
     */
    private void validateUserInfo(String userId, String userType, String userFlag) {
        ResponseDto<VUsrInfo> vUsrInfoResponseDto = intoFeign.queryUserInfo(userId, userType);
        if (vUsrInfoResponseDto == null) {
            throw new OrderPayDealException(OrderPayDealError.INTO_SERVICE_ERROR);
        }
        if (!vUsrInfoResponseDto.isSuccess()) {
            throw new OrderPayDealException(vUsrInfoResponseDto.getSubCode(), vUsrInfoResponseDto.getSubMsg());
        }
        if (!UserApplyEnum.APPLY_SUCCESS.getCode().equals(vUsrInfoResponseDto.getBizContent().getApplyFlag())) {
            String userName = "";
            String userTypeName = "";
            if ("payyer".equals(userFlag)) {
                userTypeName = "付款方";
            } else {
                userTypeName = "收款方";
            }
            if (BizUserTypeEnum.MERCHANT.getCode().equals(userType)) {
                userName = BizUserTypeEnum.MERCHANT.getMsg();
            } else {
                userName = BizUserTypeEnum.PERSON.getMsg();
            }
            throw new OrderPayDealException("40001047", userName + "用户号为{" + userId + "}的" + userTypeName + "的进件结果状态异常！,当前状态为：{" + UserApplyEnum.get(vUsrInfoResponseDto.getBizContent().getApplyFlag()).getMsg() + "}");
        }
    }

    @Override
    public ApiRespDto doBiz(ApiReqDto request, GeneralOrderReqDto reqContentDto, Map<String, Object> context) {
        log.info("普通支付订单创建业务正在处理==============================================");
        //封装请求参数
        PublicOrderDto publicOrderDto = createReqDto(request, reqContentDto);
        //调用订单服务下单
        log.debug("=================》请求订单服务创建订单信息：{}", JSON.toJSON(publicOrderDto));
        ResponseDto<PayOrderRespDto> response = orderServiceFeign.createOrder(publicOrderDto);
        log.debug("=================》收到订单服务的响应信息：{}", JSON.toJSON(response));
        if (!response.isSuccess()) {
            //封装失败结果
            throw new OrderPayDealException(response.getSubCode(), response.getSubMsg());
        }
        TokenUserInfo tokenUserInfo = createTokenUserInfo(request, reqContentDto, publicOrderDto);
        TokenCreateResult result = tokenService.sign(tokenUserInfo);

        String token = "";
        String bizSysId = request.getSourceId();
        String reqOrdId = reqContentDto.getReqOrdId();
        if (!result.isResult()) {
            log.error("token生成异常！");
            throw new OrderPayDealException(OrderPayDealError.CREATE_TOKEN_ERROR);
        }
        String terminalType = publicOrderDto.getOrdLog().getTerminalType();
        String bizSysType = (String) context.get("bizSysType");
        String cashierUrl = "";
        if (BizSysTypeEnum.SupplyChain.getCode().equals(bizSysType)) {
            //供应链企业B2B支付
            cashierUrl = corpCashierUrl + "/pages/pay/pc/corpCashier";
        } else {
            cashierUrl = pageUrl(terminalType);
        }
        //获取token
        token = result.getToken();
        //组装存放tokenInfo信息，以便存放到redis中
        TokenInfo tokenInfo = createTokenInfo(result, tokenUserInfo);
        //将token存放到redis中
        String tokenKey = bizSysId + "|" + reqOrdId;
        redisService.set(tokenKey, tokenInfo, tokenInfo.getActiveTime());
        //返回成功拼装token
        String url = cashierUrl + "?id=" + token + "&a=" + bizSysId + "&b=" + reqOrdId;
        PayOrderRespDto payOrderRespDto = response.getBizContent();
        payOrderRespDto.setCashierUrl(url);
        response.setBizContent(payOrderRespDto);
        return ApiRespDto.success(response);
    }

    /**
     * 组装收银台url
     *
     * @param terminalType
     * @return
     */
    private String pageUrl(String terminalType) {
        String url_suffix = "";
        switch (TerminalTypeEnum.get(terminalType)) {
            case PC:
                url_suffix = "/#/pages/pay/pc/cashier";
                break;
            case MB:
                url_suffix = "/#/pages/pay/app/cashier";
                break;
            case IPAD:
                url_suffix = "/#/pages/pay/ipad/cashier";
                break;
            default:
                break;
        }
        return cashierUrl_pre + url_suffix;
    }

    private TokenInfo createTokenInfo(TokenCreateResult result, TokenUserInfo tokenUserInfo) {
        TokenInfo tokenInfo = new TokenInfo();
        tokenInfo.setActiveTime(tokenUserInfo.getActiveTime());
        tokenInfo.setExpireTime(result.getTokenInfo().getExpireTime());
        tokenInfo.setBizSysId(tokenUserInfo.getBizSysId());
        tokenInfo.setCreateTime(tokenUserInfo.getCreateTime());
        tokenInfo.setOrdLogId(tokenUserInfo.getOrdLogId());
        tokenInfo.setUserId(tokenUserInfo.getUserId());
        tokenInfo.setToken(result.getToken());
        return tokenInfo;
    }

    private TokenUserInfo createTokenUserInfo(ApiReqDto request, GeneralOrderReqDto reqContentDto, PublicOrderDto publicOrderDto) {
        TokenUserInfo tokenUserInfo = new TokenUserInfo();
        tokenUserInfo.setBizSysId(request.getSourceId());
        tokenUserInfo.setUserId(reqContentDto.getPayerInfoDto().getPayerId());
        tokenUserInfo.setDeviceIp(reqContentDto.getSceneInfoDto().getTerninalIp());
        tokenUserInfo.setCreateTime(DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
        tokenUserInfo.setActiveTime(Integer.parseInt(publicOrderDto.getOrdLog().getOverTime()));
        tokenUserInfo.setOrdLogId(reqContentDto.getReqOrdId());
        tokenUserInfo.setAppType(reqContentDto.getSceneInfoDto().getAppType());
        tokenUserInfo.setTerminalType(reqContentDto.getSceneInfoDto().getTerminalType());
        return tokenUserInfo;
    }


    /**
     * 封装内部服务请求参数
     *
     * @param request
     * @param reqContentDto
     */
    private PublicOrderDto createReqDto(ApiReqDto request, GeneralOrderReqDto reqContentDto) {
        PublicOrderDto publicOrderDto = new PublicOrderDto();
        String bizSysId = request.getSourceId();
        String payEndTime = getPayEndTime(StringUtils.isEmpty(reqContentDto.getOverTime()) ? "30" : reqContentDto.getOverTime());
        OrdLog ordLog = getOrdLog(bizSysId, reqContentDto, payEndTime);
        MchOrdLog mchOrdLog = getMchOrdLog(bizSysId, reqContentDto, payEndTime);
        MchOrdOnlinePayLog mchOrdOnlinePayLog = getMchOrdOnlinePayLog(bizSysId, reqContentDto);
        publicOrderDto.setOrdLog(ordLog);
        publicOrderDto.setMchOrdLog(mchOrdLog);
        publicOrderDto.setMchOrdOnlinePayLog(mchOrdOnlinePayLog);
        return publicOrderDto;
    }


    /**
     * 封装主订单流水
     *
     * @param bizSysId
     * @param reqContentDto
     * @return
     */
    private OrdLog getOrdLog(String bizSysId, GeneralOrderReqDto reqContentDto, String payEndTime) {
        OrdLog ordLog = new OrdLog();
//		ordLog.setId(  );//主键id
        ordLog.setBizSysId(bizSysId);//系统编号
        ordLog.setBizUsrId(reqContentDto.getPayerInfoDto().getPayerId());//付款方用户号
//		ordLog.setPayOrdId(  );//支付订单号
        ordLog.setReqOrdId(reqContentDto.getReqOrdId());//请求订单号
        ordLog.setBizType(reqContentDto.getSceneInfoDto().getBizType());//业务类型
        ordLog.setOrdType(OrderTypeEnum.GENERAL.getCode());//支付类型: A - 合单支付 B - 普通支付
        ordLog.setSettleType(reqContentDto.getSceneInfoDto().getSettleType());//结算类型
        ordLog.setTerminalType(reqContentDto.getSceneInfoDto().getTerminalType());//终端类型
        ordLog.setTerminalIp(reqContentDto.getSceneInfoDto().getTerninalIp());//终端 Ip
        ordLog.setAppType(reqContentDto.getSceneInfoDto().getAppType());//应用类型
//		ordLog.setOrdSource("");//订单来源
        ordLog.setSubject(reqContentDto.getGeneralOrderInfoDto().getSubject());//订单标题
        ordLog.setOrdAmt(reqContentDto.getGeneralOrderInfoDto().getTotalAmt());//订单总金额
        ordLog.setSysPayAmt(BigDecimal.ZERO);//系统支付金额
        ordLog.setSysDiscountAmt(BigDecimal.ZERO);//系统优惠金额
        ordLog.setChannelPayAmt(BigDecimal.ZERO);//通道支付金额
        ordLog.setChannelDiscountAmt(BigDecimal.ZERO);//通道优惠金额
        String bizFeeType = reqContentDto.getBizFeeType();
        if (StringUtils.isEmpty(bizFeeType)) {
            bizFeeType = ParamResolver.getStr("FEE_TYPE");
        }
        ordLog.setFeeType(bizFeeType);//系统费项
        ordLog.setFeeAmt(BigDecimal.ZERO);//订单手续费
        ordLog.setTxnDate(DateUtils.getDate());//请求日期
        ordLog.setTxnTime(DateUtils.getTime());//请求时间
        ordLog.setReturnUrl(reqContentDto.getReturnUrl());//返回地址
        ordLog.setNotifyUrl(reqContentDto.getNotifyUrl());//通知地址
        ordLog.setQuitUrl(reqContentDto.getQuitUrl());//中断地址
        ordLog.setOverTime(StringUtils.isEmpty(reqContentDto.getOverTime()) ? "30" : reqContentDto.getOverTime());//超时时间
        ordLog.setPayEndTime(payEndTime);//支付截至时间 :当前时间+超时时间
        ordLog.setTxnStatus(TradeStatusEnum.INIT.getCode());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
        ordLog.setRefCnt(0);//已退款次数
        ordLog.setRefAmt(BigDecimal.ZERO);//已退款金额
        ordLog.setChkStatus(AcctStatusEnum.INIT.getCode());//对账状态
//		ordLog.setChkDate("");//对账日期
        ordLog.setAcctStatus(AcctStatusEnum.INIT.getCode());//虚拟记账状态 I – 未对账 S – 已对账
//		ordLog.setAcctDate("");//记账日期
//		ordLog.setGateBankId("");//网关银行
        ordLog.setRemark(reqContentDto.getGeneralOrderInfoDto().getRemark());//备注
        String crtDate = DateUtils.getDate();
        String[] crtDateList = {crtDate};
        ordLog.setCrtDate(crtDateList);//创建日期getPayEndTime
//		ordLog.setCrtTime(new Date());//创建时间 由订单服务生成
//		ordLog.setUpdTime(new Date());//修改时间
        ordLog.setPlatName(reqContentDto.getPlatName());
        return ordLog;
    }

    /**
     * 获取支付截至时间T
     *
     * @param overTime
     * @return
     */
    private String getPayEndTime(String overTime) {
        Date payEnd = new Date(System.currentTimeMillis() + 1000L * Integer.parseInt(overTime) * 60);
        SimpleDateFormat sdf = new SimpleDateFormat(DateUtils.STYLE_YYYYMMDDHHMMSS_24);
        return sdf.format(payEnd);
    }


    private MchOrdLog getMchOrdLog(String bizSysId, GeneralOrderReqDto generalOrderReqDto, String payEndTime) {
        MchOrdLog mchOrdLog = new MchOrdLog();
//		mchOrdLog.setId(  );//主键
        mchOrdLog.setBizSysId(bizSysId);//业务系统
        mchOrdLog.setBizUsrId(generalOrderReqDto.getPayerInfoDto().getPayerId());//付款方用户号
        mchOrdLog.setMerchantId(generalOrderReqDto.getGeneralOrderInfoDto().getSellerId());//商户号（收款方用户号）
        mchOrdLog.setMasterReqOrdId(generalOrderReqDto.getReqOrdId());//主单请求订单号
        mchOrdLog.setMchOrdId(generalOrderReqDto.getGeneralOrderInfoDto().getMchOrdId());//商户请求订单号
        mchOrdLog.setOrdAmt(generalOrderReqDto.getGeneralOrderInfoDto().getTotalAmt());//订单金额
        String feeType = generalOrderReqDto.getGeneralOrderInfoDto().getMchFeeType();
        if (StringUtils.isEmpty(feeType)) {
            feeType = ParamResolver.getStr("FEE_TYPE");
        }
        mchOrdLog.setFeeType(feeType);//商户费项
        mchOrdLog.setFeeAmt(BigDecimal.ZERO);//手续费
        mchOrdLog.setTxnDate(DateUtils.getDate());//请求日期
        mchOrdLog.setTxnTime(DateUtils.getTime());//请求时间
        mchOrdLog.setPayEndTime(payEndTime);//支付截至时间
        mchOrdLog.setTxnStatus(TradeStatusEnum.INIT.getCode());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
        mchOrdLog.setChkStatus(AcctStatusEnum.INIT.getCode());//虚拟记账状态 I – 未对账 S – 已对账
//		mchOrdLog.setChkDate("");//对账日期
//		mchOrdLog.setGateBankId("");//网关银行
//		mchOrdLog.setGateChnId("");//网关渠道
        mchOrdLog.setChnCost(BigDecimal.ZERO);//渠道成本
        mchOrdLog.setRefCnt(0);//已退款次数
        mchOrdLog.setRefAmt(BigDecimal.ZERO);//已退款金额
//		mchOrdLog.setSettlePayAcct( "" );//付款账户
//		mchOrdLog.setSettleRecvAcct( "" );//收款账户
        mchOrdLog.setSettleStatus(AcctStatusEnum.INIT.getCode());//结算状态
        mchOrdLog.setAcctStatus(AcctStatusEnum.INIT.getCode());//记账状态
        mchOrdLog.setRemark(generalOrderReqDto.getGeneralOrderInfoDto().getRemark());//备注
//		mchOrdLog.setRespCode("");//返回码
//		mchOrdLog.setRespMsg("");//返回描述
        mchOrdLog.setCrtDate(DateUtils.getDate());//创建日期
        mchOrdLog.setCrtTime(new Date());//创建时间
        mchOrdLog.setUpdTime(new Date());//修改时间
        mchOrdLog.setDescription(generalOrderReqDto.getGeneralOrderInfoDto().getDescription());
        return mchOrdLog;
    }

    private MchOrdOnlinePayLog getMchOrdOnlinePayLog(String bizSysId, GeneralOrderReqDto generalOrderReqDto) {
        MchOrdOnlinePayLog mchOrdOnlinePayLog = new MchOrdOnlinePayLog();
//		mchOrdOnlinePayLog.setId();//主键id
        mchOrdOnlinePayLog.setBizSysId(bizSysId);//业务系统
        mchOrdOnlinePayLog.setMchOrdId(generalOrderReqDto.getGeneralOrderInfoDto().getMchOrdId());//商户请求订单号
        mchOrdOnlinePayLog.setMerchantId(generalOrderReqDto.getGeneralOrderInfoDto().getSellerId());//商户号（收款方用户号）
        mchOrdOnlinePayLog.setBizUsrId(generalOrderReqDto.getPayerInfoDto().getPayerId());//付款方用户号
//		mchOrdOnlinePayLog.setMchOrdId(  );//商户流水号
        mchOrdOnlinePayLog.setOrdAmt(generalOrderReqDto.getGeneralOrderInfoDto().getTotalAmt());//订单金额
        mchOrdOnlinePayLog.setFeeAmt(BigDecimal.ZERO);//商户手续费
        mchOrdOnlinePayLog.setTxnStatus(TradeStatusEnum.INIT.getCode());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
        mchOrdOnlinePayLog.setChkStatus(AcctStatusEnum.INIT.getCode());//虚拟记账状态 I – 未对账 S – 已对账
//		mchOrdOnlinePayLog.setChkDate("");//对账日期
//		mchOrdOnlinePayLog.setGateBankId("");//网关银行
//		mchOrdOnlinePayLog.setGateChnId("");//网关渠道
        mchOrdOnlinePayLog.setChnCost(BigDecimal.ZERO);//渠道成本
        mchOrdOnlinePayLog.setRefCnt(0);//已退款次数
        mchOrdOnlinePayLog.setRefAmt(BigDecimal.ZERO);//已退款金额
        mchOrdOnlinePayLog.setRemark(generalOrderReqDto.getGeneralOrderInfoDto().getRemark());//备注
        mchOrdOnlinePayLog.setCrtDate(DateUtils.getDate());//创建日期
        mchOrdOnlinePayLog.setCrtTime(new Date());//创建时间
        return mchOrdOnlinePayLog;
    }
}
