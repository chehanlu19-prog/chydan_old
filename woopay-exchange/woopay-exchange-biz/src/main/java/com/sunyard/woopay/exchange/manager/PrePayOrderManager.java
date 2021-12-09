package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.security.token.dto.WoopayTokenCache;
import com.sunyard.woopay.common.security.token.dto.WoopayTokenInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderRespDto;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.AcqRuleQueryDto;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrgNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.core.dto.resp.CustNameResultDto;
import com.sunyard.woopay.service.core.dto.resp.OrgNameResultDto;
import com.sunyard.woopay.service.order.dto.req.OrderInfoDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.ScenesInfoDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/3
 */
@Slf4j
@Service
@AllArgsConstructor
public class PrePayOrderManager {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisServiceImpl redisService;

    @Autowired(required = false)
    private IntoFeign intoFeign;

    @Autowired(required = false)
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired(required = false)
    private CoreFeign coreFeign;

    /**
     * 支付订单预创建
     *
     * @param reqDto
     * @param reqContentDto
     * @return
     */
    public ApiRespDto preOrderCreate(ApiReqDto reqDto, PrecreatePayOrderReqDto reqContentDto) throws Exception {
        // 参数校验
        log.info("判断外部订单号是否重复!");
        validateDuplicate(reqContentDto.getOutOrderId());
        // 查询商户信息
        CoreOrganInfo organInfo = queryOrgInfoAndVerify(reqContentDto.getOrderInfo().getMerchantId());
        // 查询商户路由
        CoreAcqRoute coreAcqRoute = queryRouteAndVerify(reqContentDto.getOrderInfo().getMerchantId());
        // 查询商户支付方式
        validatePayMethod(coreAcqRoute.getMerchantId(), coreAcqRoute.getGalleryId());
        // 验证商户是否存在、开户、开通支付方式、存在授信额度
        log.info("查询商户进件和授信信息!");
        R crResult = getUserCreditInfo(reqContentDto.getOrderInfo().getMerchantId(), "M");
        if (crResult.isFail()) {
            return ApiRespDto.fail(crResult.getCode() + "", crResult.getMsg());
        }
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(crResult.getData());
        if (!jsonObject.getString("result").equals("S")) {
            return ApiRespDto.fail(jsonObject.getString("result"), jsonObject.getString("resultMsg"));
        }
        CreditQuotaQueryRespDto userCreditDto = (CreditQuotaQueryRespDto) crResult.getData();
        log.info("查询商户进件和授信信息结果：{}", userCreditDto);

        //查询商户名称
        OrgNameQueryDto orgNameQueryDto = new OrgNameQueryDto();
        orgNameQueryDto.setOrganId(reqContentDto.getOrderInfo().getMerchantId());
        R r = coreFeign.queryOrgNameById(orgNameQueryDto);
        if (r.isFail() || r.getData() == null) {
            return ApiRespDto.fail("", "机构信息中不存在该商户信息");
        }
        OrgNameResultDto orgNameResultDto = ConvertUtils.convertData(r.getData(), OrgNameResultDto.class);

        //查询客户名称
        CustNameResultDto custNameResultDto = new CustNameResultDto();
        if (reqContentDto.getCustomerId() == null || reqContentDto.getCustomerId().equals("")) {
            CustNameQueryDto custNameQueryDto = new CustNameQueryDto();
            custNameQueryDto.setCustomerId(reqContentDto.getCustomerId());
            R r1 = coreFeign.queryCustNameById(custNameQueryDto);
            if (r1.isSuccess()) {
                custNameResultDto = ConvertUtils.convertData(r1.getData(), CustNameResultDto.class);
            }
        }

        PayOrderCreateReqDto payOrderCreateReqDto = createPayOrder(reqContentDto, userCreditDto, orgNameResultDto, custNameResultDto);
        log.info("创建订单支付流水入参：{}", payOrderCreateReqDto);
        R createResult = woopayOrderFeign.payOrderCreate(payOrderCreateReqDto);
        if (createResult.isFail()) {
            return ApiRespDto.fail(createResult.getCode() + "", createResult.getMsg());
        }
        log.info("创建订单支付流水出参：{}", createResult.getData());
        //查询订单信息
        PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
        payOrderQueryReqDto.setOutOrderId(payOrderCreateReqDto.getOutOrderId());
        R orderQueryResault = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
        if (orderQueryResault.isFail()) {
            return ApiRespDto.fail(orderQueryResault.getCode() + "", orderQueryResault.getMsg());
        }
        PayOrderQueryInfoRespDto orderDto = ConvertUtils.convertData(orderQueryResault.getData(), PayOrderQueryInfoRespDto.class);
        log.info("订单查询结果：{}", orderDto);
        // 生成token
        WoopayTokenInfo woopayTokenInfo = createTokenUserInfo(reqDto, reqContentDto, orderDto);
        String token = tokenService.sign(woopayTokenInfo);
        if (StringUtils.isEmpty(token)) {
            log.error("token生成异常！");
            return ApiRespDto.fail("40001015", "token生成异常");
        }
        // 存放token
        WoopayTokenCache cache = packWoopayTokenCache(reqContentDto, woopayTokenInfo, orderDto, token);
        //将token存放到redis中
//        String tokenKey = reqDto.getSourceId() + "|" + orderDto.getOrderId();
        redisService.set(token, cache, cache.getActiveTime());
        //创建data信息
        String data = createPrecreateOrderData(orderDto, token, userCreditDto);
        //TODO 收银台地址，woopay的APPID，取值方式未定，需后续修改
        String cashierUrl = "https://iaopyts12o.feishu.cn/docs/";
        String appId = "wecat-woopayId";
        String url = cashierUrl + "?data=" + data;
        //返回成功信息
        PrecreatePayOrderRespDto precreatePayOrderRespDto = new PrecreatePayOrderRespDto();
        precreatePayOrderRespDto.setResult("S");
        precreatePayOrderRespDto.setResultMsg("通过");
        precreatePayOrderRespDto.setAppId(appId);
        precreatePayOrderRespDto.setUrl(url);
        return ApiRespDto.success(ResponseDto.successResp(precreatePayOrderRespDto));
    }

    private void validatePayMethod(String merchantId, String galleryId) {
        
    }

    /**
     * 查询并校验路由信息
     *
     * @param merchantId
     * @return
     */
    private CoreAcqRoute queryRouteAndVerify(String merchantId) {
        CoreAcqRoute coreAcqRoute = null;
        R<CoreAcqRoute> coreAcqRouteR = coreFeign.queryAcqRouteInfByMerchantId(AcqRuleQueryDto.build(merchantId));
        if (coreAcqRouteR.isSuccess()) {
            return coreAcqRouteR.getData();
        }
        // 路由不存在
        throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_ROUTE_NOT_EXIST);
    }

    /**
     * 查询并校验商户状态、开户状态
     *
     * @param merchantId
     * @return
     */
    private CoreOrganInfo queryOrgInfoAndVerify(String merchantId) {
        // 查询商户信息
        R<CoreOrganInfo> r = coreFeign.queryOrgInfoByCondition(OrganInfoQueryDto.build("M", merchantId));
        CoreOrganInfo result = null;
        if (r.isSuccess()) {
            result = r.getData();
        }
        if (result == null) {
            throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_NOT_EXIST);
        }
        // 校验商户状态
        if (!StringUtils.equals("00", result.getStatus()) || StringUtils.equals("N", result.getDeletedFlag())) {
            throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_STATUS_ABNORMAL);
        }
        // 校验商户开户状态
        if (!StringUtils.equals("1", result.getAcctStatus())) {
            throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_ACCT_STATUS_ABNORMAL);
        }
        return result;
    }

    /**
     * 验证是否重复订单
     *
     * @param outOrderId
     */
    private void validateDuplicate(String outOrderId) {
        R result = woopayOrderFeign.payOrderQuery(PayOrderQueryReqDto.build(outOrderId));
        if (result.isSuccess()) {
            throw new BusinessProcessFailException(OrderPayDealError.REQ_ORDID_IS_REPEAT);
        }
    }

    private WoopayTokenCache packWoopayTokenCache(PrecreatePayOrderReqDto content, WoopayTokenInfo tokenInfo, PayOrderQueryInfoRespDto orderDto, String token) {
        WoopayTokenCache cache = BeanUtils.copyProperties(tokenInfo, WoopayTokenCache.class);
        int overTimeMill = TimeUtils.minutesToMilliseconds(Integer.valueOf(content.getOverTime()));
        cache.setActiveTime(overTimeMill);
        // 创建时间转换为日期
        Date createdDate = DateUtils.toDate(cache.getCreateTime(), DateUtils.STYLE_YYYYMMDDHHMMSS_24);
        // 计算失效时间
        Date expireTime = DateUtils.addDateTime(createdDate, overTimeMill, Calendar.MILLISECOND);
        cache.setExpireTime(DateUtils.format(expireTime, DateUtils.STYLE_YYYYMMDDHHMMSS_24));
        cache.setToken(token);
        return cache;
    }

    /**
     * 组装data信息以及BASE64转码
     */
    private String createPrecreateOrderData(PayOrderQueryInfoRespDto orderLogPay, String token, CreditQuotaQueryRespDto userRespDto) {
        PrecreatePayOrderDataDto preDataDto = new PrecreatePayOrderDataDto();
        preDataDto.setOrderId(orderLogPay.getOrderId());//平台订单号
        preDataDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
        preDataDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
        preDataDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
        preDataDto.setDefaultQuota(userRespDto.getDefaultQuota());//授信额度
        preDataDto.setUsableQuota(userRespDto.getUsableQuota());//可用额度
        preDataDto.setCanStage(userRespDto.getCanStage());//是否可分期
        preDataDto.setMsg(userRespDto.getMsg());//描述
        preDataDto.setToken(token);//token
        //组装data
        String dataTxt = JSON.toJSONString(preDataDto);
        //BASE64转码
        return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * token的User信息生成
     */
    private WoopayTokenInfo createTokenUserInfo(ApiReqDto reqDto, PrecreatePayOrderReqDto reqContentDto, PayOrderQueryInfoRespDto orderDto) {
        return new WoopayTokenInfo(reqDto.getSourceType(), reqDto.getSourceId(), orderDto.getOrderId(), JSONUtil.toJsonStr(reqContentDto.getDevcInfo()), DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
    }

    /**
     * 支付单流水reqdto
     *
     * @param reqContentDto
     * @return
     */
    private PayOrderCreateReqDto createPayOrder(PrecreatePayOrderReqDto reqContentDto, CreditQuotaQueryRespDto custCrDto, OrgNameResultDto orgNameResultDto, CustNameResultDto custNameResultDto) throws Exception {
        PayOrderCreateReqDto payOrderCreateReqDto = new PayOrderCreateReqDto();
        BeanUtils.copyProperties(reqContentDto, payOrderCreateReqDto);

        //订单信息
        OrderInfoDto orderInfoDto = new OrderInfoDto();
        BeanUtils.copyProperties(reqContentDto.getOrderInfo(), orderInfoDto);
        orderInfoDto.setOrderSumAmt(new BigDecimal(reqContentDto.getOrderInfo().getSumAmt()));//订单总金额

        //商户名称和客户名称
        orderInfoDto.setMerchantName(orgNameResultDto.getName());
        payOrderCreateReqDto.setCustomerName(custNameResultDto.getCustomerName());

        //场景信息
        ScenesInfoDto scenesInfoDto = new ScenesInfoDto();
        scenesInfoDto.setStoreId(reqContentDto.getScenesInfo().getStoreId());
        scenesInfoDto.setStoreName(reqContentDto.getScenesInfo().getStoreName());
        payOrderCreateReqDto.setScenesInfo(scenesInfoDto);

        BigDecimal sumAmt = new BigDecimal(reqContentDto.getOrderInfo().getSumAmt());
        //支付类型判断(判断全额还是分期，以及生成分期规则编号和订单应付金额)
        if (reqContentDto.getOrderInfo().getDisableStg() == "1") {
            //禁用分期商品，直接置为全额支付
            payOrderCreateReqDto.setBizType("00");//支付类型
            orderInfoDto.setOrderPayAmt(sumAmt);//订单应付金额
        } else {
            //TODO 去计费中心计算该分期规则下，订单的应付金额
            BigDecimal orderPayAmt = sumAmt.divide(new BigDecimal(0.25));

            //判断借款金额和可用额度的大小
            BigDecimal usableQuota = new BigDecimal(custCrDto.getUsableQuota());
            if (sumAmt.subtract(orderPayAmt).compareTo(usableQuota) <= 0) {
                //商户可用额度不足，置为全额支付
                payOrderCreateReqDto.setBizType("00");//支付类型
                orderInfoDto.setOrderPayAmt(sumAmt);//订单应付金额
            } else {
                //商户可用额度充足，置为分期支付
                payOrderCreateReqDto.setBizType("01");//支付类型
                //payOrderCreateReqDto.setRuleId("");//分期规则编号
                // TODO: 2021/11/30
                orderInfoDto.setOrderPayAmt(orderPayAmt);//订单应付金额
            }
        }
        payOrderCreateReqDto.setOrderInfo(orderInfoDto);
        payOrderCreateReqDto.setGoodInfoList(reqContentDto.getGoodInfoList());
        payOrderCreateReqDto.setMerchantRemark(JSONUtil.toJsonStr(reqContentDto.getMerchantRemark()));
        log.info("请求订单服务创建支付订单信息：{}", JSON.toJSON(payOrderCreateReqDto));
        return payOrderCreateReqDto;
    }


    /**
     * 调信贷中心查询用户授信信息
     *
     * @param userId
     */
    private R getUserCreditInfo(String userId, String userType) {
        CreditQuotaQueryReqDto creditQuotaQueryReqDto = new CreditQuotaQueryReqDto();
        creditQuotaQueryReqDto.setQueryType(userType);
        creditQuotaQueryReqDto.setUserId(userId);
        ResponseDto responseDto = intoFeign.userCreditQuotaQuery(creditQuotaQueryReqDto);
        log.info("调信贷中心查询用户授信结果：{}", responseDto);
        if (responseDto.isFail()) {
            return R.failed(responseDto.getCode(), responseDto.getMsg());
        }
        CreditQuotaQueryRespDto respDto = ConvertUtils.convertData(responseDto.getBizContent(), CreditQuotaQueryRespDto.class);
        return R.ok(respDto);

    }


}

