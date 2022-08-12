package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.sign.dto.WoopayTokenCache;
import com.sunyard.woopay.common.sign.dto.WoopayTokenInfo;
import com.sunyard.woopay.common.sign.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CaclStageRuleReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.staticdto.PrecreatePayOrderStaticReqDto;
import com.sunyard.woopay.exchange.dto.staticdto.PrecreateStaticOrderReqOrderInfoDto;
import com.sunyard.woopay.exchange.dto.staticdto.PrecreateStaticPayOrderRespDto;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.AcqRuleQueryDto;
import com.sunyard.woopay.service.core.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.core.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.service.order.dto.req.PayStaticOrderCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayStaticOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.ScenesInfoDto;
import com.sunyard.woopay.service.order.dto.req.StaticOrderInfoDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @Description:
 * @Auther: hwx
 * @create: 2022/01/10
 */
@Slf4j
@Service
public class PreStaticPayOrderManager {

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
     * 收银台地址
     */
    @Value("${woopay.cashier.url}")
    private String cashierUrl;

    /**
     * 收银台
     */
    @Value("${woopay.appId.applet}")
    private String appId;

    @Value("${order.over.time:60}")
    private String overTime;


    /**
     * 静态码支付订单预创建
     *
     * @param reqDto
     * @param reqContentDto
     * @return
     */
    public ApiRespDto preOrderCreateStatic(ApiReqDto reqDto, PrecreatePayOrderStaticReqDto reqContentDto) throws Exception {
		log.info("<========================静态码支付订单预创建开始========================>");
		reqContentDto.validateParam();
        // 参数校验
        log.info("判断外部订单号是否重复!");
        validateDuplicate(reqContentDto.getOutOrderId(),reqDto.getSourceId());
        // 查询商户信息
        CoreOrganInfo organInfo = queryOrgInfoAndVerify(reqContentDto.getOrderInfo().getMerchantId());
        // 查询商户路由  TODO 增加返回资方名称
        CoreAcqRoute coreAcqRoute = queryRouteAndVerify(reqContentDto.getOrderInfo().getMerchantId());
        // 查询商户支付方式
        validatePayMethod(coreAcqRoute.getMerchantId(), coreAcqRoute.getGalleryId());
        // 查询并验证商户授信状态
        log.info("查询商户进件和授信信息!");
        CreditQuotaQueryRespDto mechartCreditQuota = getUserCreditInfo(reqContentDto.getOrderInfo().getMerchantId(), "M");
        log.info("查询商户进件和授信信息结果：{}", mechartCreditQuota);
        // 如果输入了客户号可查询客户名称,但是不能做强制校验
        CustNameResultDto custNameResultDto = queryCustName(reqContentDto.getCustomerId());
		//TODO 门店信息校验
		queryStoreInfo(reqContentDto.getScenesInfo().getStoreId(),reqContentDto.getOrderInfo());
        // 组装支付订单
		PayStaticOrderCreateReqDto payStaticOrderCreateReqDto = createPayOrder(reqDto,reqContentDto, mechartCreditQuota, organInfo, custNameResultDto, coreAcqRoute);
        log.info("创建订单支付流水入参：{}", payStaticOrderCreateReqDto);
        R createResult = woopayOrderFeign.payStaticOrderCreate(payStaticOrderCreateReqDto);
        if (createResult.isFail()) {
			return ApiRespDto.fail(ResponseDto.failureResp(createResult.getCode() + "", createResult.getMsg()));
//            return ApiRespDto.fail(createResult.getCode() + "", createResult.getMsg());
        }
        log.info("创建订单支付流水出参：{}", createResult.getData());
        //查询订单信息
        PayStaticOrderQueryReqDto payStaticOrderQueryReqDto = new PayStaticOrderQueryReqDto();
		payStaticOrderQueryReqDto.setOutOrderId(payStaticOrderCreateReqDto.getOutOrderId());
		payStaticOrderQueryReqDto.setSourceId(payStaticOrderCreateReqDto.getSourceId());
        R orderQueryResault = woopayOrderFeign.payStaticOrderQueryInfo(payStaticOrderQueryReqDto);
        if (orderQueryResault.isFail()) {
			return ApiRespDto.fail(ResponseDto.failureResp(orderQueryResault.getCode() + "",orderQueryResault.getMsg()));
//            return ApiRespDto.fail(orderQueryResault.getCode() + "", orderQueryResault.getMsg());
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
        String data = createPrecreateOrderData(orderDto, payStaticOrderCreateReqDto,token, mechartCreditQuota);
//        String url = cashierUrl + "?data=" + data;
        //返回成功信息
        PrecreateStaticPayOrderRespDto precreateStaticPayOrderRespDto = new PrecreateStaticPayOrderRespDto();
        precreateStaticPayOrderRespDto.setResult("S");
        precreateStaticPayOrderRespDto.setResultMsg("通过");
        precreateStaticPayOrderRespDto.setData(data);
		log.info("<========================静态码支付订单预创建结束========================>");
        return ApiRespDto.success(ResponseDto.successResp(precreateStaticPayOrderRespDto));
    }

    private CustNameResultDto queryCustName(String customerId) {
        if (StringUtils.isEmpty(customerId)) {
            return null;
        }
        R<CustNameResultDto> r1 = coreFeign.queryCustNameById(CustNameQueryDto.build(customerId));
		CustNameResultDto result=r1.getData();
		if (result == null) {
			throw new BusinessProcessFailException("CUSTOMERID_NOT_FOUND_ERROR","客户不存在！");
		}
        return r1.getData();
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
        R<CoreAcqRoute> coreAcqRouteR = coreFeign.queryAcqRouteInfByMerchantId(AcqRuleQueryDto.build(merchantId));
        if (coreAcqRouteR.isSuccess()) {
            return coreAcqRouteR.getData();
        }
        // 路由不存在
        throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_ROUTE_NOT_EXIST);
        // TODO 通过路由查询账户开户状态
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
        if (!StringUtils.equals("00", result.getStatus())) {
            throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_STATUS_ABNORMAL);
        }
        // 校验商户开户状态
        /*if (!StringUtils.equals("1", result.getAcctStatus())) {
            throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_ACCT_STATUS_ABNORMAL);
        }*/
        return result;
    }

    /**
     * 验证是否重复订单
     *
     * @param outOrderId
     */
    private void validateDuplicate(String outOrderId,String sourceId) {
		R result = woopayOrderFeign.payStaticOrderQuery(PayStaticOrderQueryReqDto.build(outOrderId,sourceId));
		if (result.isSuccess()) {
			throw new BusinessProcessFailException(OrderPayDealError.REQ_ORDID_IS_REPEAT);
		}
    }

    private WoopayTokenCache packWoopayTokenCache(PrecreatePayOrderStaticReqDto content, WoopayTokenInfo tokenInfo, PayOrderQueryInfoRespDto orderDto, String token) {
        WoopayTokenCache cache = BeanUtils.copyProperties(tokenInfo, WoopayTokenCache.class);
        if (StringUtils.isEmpty(content.getOverTime())) {
            content.setOverTime(this.overTime);
        }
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
    private String createPrecreateOrderData(PayOrderQueryInfoRespDto orderLogPay,PayStaticOrderCreateReqDto payStaticOrderCreateReqDto, String token, CreditQuotaQueryRespDto userRespDto) {
        PrecreatePayOrderDataDto preDataDto = new PrecreatePayOrderDataDto();
        preDataDto.setOrderId(orderLogPay.getOrderId());//平台订单号
        preDataDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
        preDataDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
        preDataDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
        preDataDto.setGalleryId(orderLogPay.getGalleryId());//通道编号
        preDataDto.setDefaultQuota(userRespDto.getDefaultQuota());//授信额度
        preDataDto.setUsableQuota(userRespDto.getUsableQuota());//可用额度
        //是否可分期
        if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
            preDataDto.setCanStage("Y");
        } else {
            preDataDto.setCanStage("N");
        }
        preDataDto.setMsg(payStaticOrderCreateReqDto.getStageResult());//描述
        preDataDto.setToken(token);//token
		//log.info("preDataDto:{}",preDataDto);
        //组装data
        String dataTxt = JSON.toJSONString(preDataDto);
        //BASE64转码
        return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * token的User信息生成
     */
    private WoopayTokenInfo createTokenUserInfo(ApiReqDto reqDto, PrecreatePayOrderStaticReqDto reqContentDto, PayOrderQueryInfoRespDto orderDto) {
        return new WoopayTokenInfo(reqDto.getSourceType(), reqDto.getSourceId(), orderDto.getOrderId(), JSONUtil.toJsonStr(reqContentDto.getDevcInfo()), DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
    }

    /**
     * 支付单流水reqdto
     *
     * @param reqContentDto
     * @param coreAcqRoute
     * @return
     */
    private PayStaticOrderCreateReqDto createPayOrder(ApiReqDto reqDto,PrecreatePayOrderStaticReqDto reqContentDto, CreditQuotaQueryRespDto custCrDto, CoreOrganInfo organInfo, CustNameResultDto custNameResultDto, CoreAcqRoute coreAcqRoute) throws Exception {
		PayStaticOrderCreateReqDto payStaticOrderCreateReqDto = BeanUtils.copyProperties(reqContentDto, PayStaticOrderCreateReqDto.class);
        //ip及设备信息
        if (reqContentDto.getDevcInfo() != null) {
			payStaticOrderCreateReqDto.setDevcInfo(JSONObject.toJSONString(reqContentDto.getDevcInfo()));
        }
		//发起方源类型/发起方源编号
		payStaticOrderCreateReqDto.setSourceId(reqDto.getSourceId());
		payStaticOrderCreateReqDto.setSourceType(reqDto.getSourceType());
		//推广信息
		/*PromotionInfoDto promotionInfoDto=BeanUtils.copyProperties(reqContentDto.getPromotionInfo(),PromotionInfoDto.class);
		if(!promotionInfoDto.getStaffId().isEmpty()){//店员编号
			payStaticOrderCreateReqDto.setStaffId(promotionInfoDto.getStaffId());
		}*/
		if(reqContentDto.getPromotionInfo() != null && StringUtils.isNotEmpty(reqContentDto.getPromotionInfo().getStaffId())){
            payStaticOrderCreateReqDto.setStaffId(reqContentDto.getPromotionInfo().getStaffId());
        }

        // 订单信息
        StaticOrderInfoDto staticOrderInfoDto = BeanUtils.copyProperties(reqContentDto.getOrderInfo(), StaticOrderInfoDto.class);
        // 处理金额,设置小数位统一格式
		staticOrderInfoDto.setOrderSumAmt(new BigDecimal(reqContentDto.getOrderInfo().getSumAmt()).setScale(2));//订单总金额
        // 商户名称和客户名称
		staticOrderInfoDto.setMerchantName(organInfo.getName());
        // 客户名称不做强制规定
		payStaticOrderCreateReqDto.setCustomerName(custNameResultDto == null ? null : custNameResultDto.getCustomerName());
        // 写入资方信息
		staticOrderInfoDto.setFunderId(coreAcqRoute.getFunderId());
        // TODO 写入资方名称
		staticOrderInfoDto.setGalleryId(coreAcqRoute.getGalleryId());
        // 场景信息
		payStaticOrderCreateReqDto.setScenesInfo(reqContentDto.getScenesInfo() == null ? null : ScenesInfoDto.build(reqContentDto.getScenesInfo().getStoreId(), reqContentDto.getScenesInfo().getStoreName()));
        // 判断商户是否禁用分期，未禁用默认分期
		//TODO 静态码订单默认全额付，也计算分期数据。最终有信贷确认是否全额还是分期
        //if (StringUtils.equals(reqContentDto.getOrderInfo().getDisableStg(), "1")) {
            // 全额付
			payStaticOrderCreateReqDto.setBizType("00");
			staticOrderInfoDto.setOrderPayAmt(staticOrderInfoDto.getOrderSumAmt());
        //} else {
            // 分期付
			boolean canStage = false;
			List<CaclStageRuleRespDto.RepayListDto> stageList = null;
            //计算分期信息
			CaclStageRuleRespDto caclStageRuleRespDto = calcStageInfo(organInfo, staticOrderInfoDto);
			payStaticOrderCreateReqDto.setStageResult(caclStageRuleRespDto.getStageResult());
			if (StringUtils.equals(caclStageRuleRespDto.getIsStage(), "0")) { //0-可分期 1-不可分期
				stageList = caclStageRuleRespDto.getRepayList();
				if (CollectionUtils.isEmpty(stageList)) {
					throw new BusinessProcessFailException(OrderPayDealError.STAGE_CALC_ABNORMAL);
				}
				// 计算商户额度是否足够
//				canStage = calcCanStage(stageList, custCrDto, staticOrderInfoDto.getOrderSumAmt());
                canStage = true;
			}
            /*if (!canStage) {
                // 全额付
                payOrderCreateReqDto.setBizType(BizTypeEnum.ALL.getCode());
                orderInfoDto.setOrderPayAmt(orderInfoDto.getOrderSumAmt());
            } else {
                // 分期
                payOrderCreateReqDto.setBizType(BizTypeEnum.STAGE.getCode());
                orderInfoDto.setOrderPayAmt(new BigDecimal(stageList.get(0).getPlanRepayAmt()));
                orderInfoDto.setStageInfo(JSONUtil.toJsonStr(stageList));
            }*/

			//修改内容：预下单时，应付金额仍是总金额，bizType支付类型仍是全额付
			payStaticOrderCreateReqDto.setBizType(BizTypeEnum.ALL.getCode());
			staticOrderInfoDto.setOrderPayAmt(staticOrderInfoDto.getOrderSumAmt());
			staticOrderInfoDto.setPayAmt(staticOrderInfoDto.getOrderSumAmt());
			if(canStage){
				staticOrderInfoDto.setStageInfo(JSONUtil.toJsonStr(stageList));
			}

//        }

		payStaticOrderCreateReqDto.setOrderInfo(staticOrderInfoDto);
		payStaticOrderCreateReqDto.setGoodInfoList(reqContentDto.getGoodInfoList());
		payStaticOrderCreateReqDto.setMerchantRemark(JSONUtil.toJsonStr(reqContentDto.getMerchantRemark()));
        if (StringUtils.isEmpty(payStaticOrderCreateReqDto.getOverTime())) {
			payStaticOrderCreateReqDto.setOverTime(this.overTime);
        }
        log.info("请求订单服务创建支付订单信息：{}", JSON.toJSON(payStaticOrderCreateReqDto));
        return payStaticOrderCreateReqDto;
    }

    private boolean calcCanStage(List<CaclStageRuleRespDto.RepayListDto> stageList, CreditQuotaQueryRespDto custCrDto, BigDecimal orderSumAmt) {
        // 首付
        CaclStageRuleRespDto.RepayListDto repayListDto = stageList.get(0);
        // 计算分期金额
        BigDecimal repayAmt = orderSumAmt.subtract(new BigDecimal(repayListDto.getPlanRepayAmt()));
        // 商户可用额度
        BigDecimal usableQuota = new BigDecimal(custCrDto.getUsableQuota());
        return usableQuota.compareTo(repayAmt) > -1;
    }

	/**
	 * 计算分期
	 * @param organInfo
	 * @param staticOrderInfoDto
	 * @return
	 */
    private CaclStageRuleRespDto calcStageInfo(CoreOrganInfo organInfo, StaticOrderInfoDto staticOrderInfoDto) {
        R<CaclStageRuleRespDto> caclStageRuleRespDtoR = intoFeign.caclStageRule(CaclStageRuleReqDto.build("M", organInfo.getOrganId(), staticOrderInfoDto.getOrderSumAmt().toString()));
        if (caclStageRuleRespDtoR.isFail()) {
            throw new BusinessProcessFailException(OrderPayDealError.STAGE_CALC_ABNORMAL);
        }
        return caclStageRuleRespDtoR.getData();
    }


    /**
     * 调信贷中心查询用户授信信息
     *
     * @param userId
     */
    private CreditQuotaQueryRespDto getUserCreditInfo(String userId, String userType) {
        ResponseDto<CreditQuotaQueryRespDto> responseDto = coreFeign.userCreditQuotaQuery(CreditQuotaQueryReqDto.build(userType, userId, null,null));
        log.info("调信贷中心查询用户授信结果：{}", responseDto);
        // 查询授信失败
        if (responseDto.isFail()) {
            throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_CREDIT_STATUS_ABNORMAL);
        }
        CreditQuotaQueryRespDto creditQuotaQueryRespDto = responseDto.getBizContent();
        // 判断授信状态
        if (StringUtils.equals(creditQuotaQueryRespDto.isResult(), "F")) {
            throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_CREDIT_STATUS_ABNORMAL);
        }
        // 判断授信额度
        return creditQuotaQueryRespDto;
    }

	/**
	 * 校验门店信息
	 */
	private void queryStoreInfo(String storeId , PrecreateStaticOrderReqOrderInfoDto orderInfoDto){
		CoreStoreInfo coreStoreInfo=new CoreStoreInfo();
		coreStoreInfo.setStoreId(storeId);
		coreStoreInfo.setOrganId(orderInfoDto.getMerchantId());
		R r = coreFeign.queryStaticStore(coreStoreInfo, SecurityConstants.FROM_IN);
		if (r.isFail()) {
			throw new BusinessProcessFailException("STORE_STATUS_ERROR",r.getMsg());
		}
		if (r.getData() == null) {
			throw new BusinessProcessFailException(OrderPayDealError.STORE_ERROR);
		}

	}

}

