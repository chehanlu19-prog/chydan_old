package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.sign.dto.WoopayTokenCache;
import com.sunyard.woopay.common.sign.dto.WoopayTokenInfo;
import com.sunyard.woopay.common.sign.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.PrecreateRepayOrderReqDto;
import com.sunyard.woopay.exchange.dto.PrecreateRepayOrderRespDto;
import com.sunyard.woopay.exchange.dto.SubRrecreateRepayOrderInfoDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.OrderPaymentCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PaymentOrderInfoDto;
import com.sunyard.woopay.service.order.dto.resp.OrderPaymentCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @Description 还款订单预创建
 * @Author : zyf
 * @Date : 2021/12/02 19:41
 * @Version : 1.0
 */
@Slf4j
@Service("precreateRepayOrderService")
public class PrecreateRepayOrderServiceImpl extends AbstractCommonReqService<PrecreateRepayOrderReqDto> {

    @Autowired(required = false)
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired(required = false)
    private IntoFeign intoFeign;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private RedisServiceImpl redisService;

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

    @Override
    public void bizValidate(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto, Map<String, Object> context) {
        //验证主单请求订单号是否存在
        log.info("=================》请求订单服务查询主订单信息：【外部订单号：{}】", reqContentDto.getOutOrderId());
        PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
        payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
        R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
        if (r.isSuccess()) {
            throw new OrderPayDealException(OrderPayDealError.OUT_ORDER_ID_IS_REPEAT);
        }
    }


    /**
     * 还款订单预创建主流程
     */
    @Override
    public ApiRespDto doBiz(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto, Map<String, Object> context) {
        //校验原支付订单信息
        BigDecimal sumAmt = new BigDecimal(0);
        List<SubRrecreateRepayOrderInfoDto> subRrecreateRepayOrderInfoList = reqContentDto.getOrderInfo().getSubOrderList();
		PayOrderQueryInfoRespDto oriOrderLogPay = new PayOrderQueryInfoRespDto();
		for (SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfo : subRrecreateRepayOrderInfoList) {
            sumAmt = sumAmt.add(subRrecreateRepayOrderInfo.getAmt());
            log.info("=================》请求订单服务查询原支付订单信息：【原平台订单号：{}】", subRrecreateRepayOrderInfo.getOriOrderId());
            PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
            payOrderQueryReqDto.setOrderId(subRrecreateRepayOrderInfo.getOriOrderId());
            R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
            if (r.isFail()) {
                String msg = "原支付订单不存在，原支付订单号：" + subRrecreateRepayOrderInfo.getOriOrderId();
                return ApiRespDto.fail("40001080", msg);
            }
			oriOrderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
            log.info("原支付订单查询结果：【原支付订单：{}】", oriOrderLogPay);
            if (!oriOrderLogPay.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())) {
                //原支付订单状态既非待还款也非已逾期
                String msg = "原支付订单状态为非可还款状态，原支付订单号：" + subRrecreateRepayOrderInfo.getOriOrderId();
                return ApiRespDto.fail("40001098", msg);
            }

            //校验订单中的还款子单信息
        	RepaymentPlanReqDto repaymentPlanReqDto = new RepaymentPlanReqDto();
			repaymentPlanReqDto.setOrderId(subRrecreateRepayOrderInfo.getOriOrderId());
			ResponseDto responseDto = intoFeign.repaymentPlanQueryInner(repaymentPlanReqDto);
			if(responseDto.isFail()){
				return ApiRespDto.fail(responseDto.getCode(),responseDto.getMsg());
			}
			PaymentPlanRespDto paymentPlanRespDto = new PaymentPlanRespDto();
			BeanUtils.copyProperties(responseDto.getBizContent(),paymentPlanRespDto);
			List<RepayPlanListRespDto> repayPlanListRespDtoList = paymentPlanRespDto.getRepayPlanList();
			if(repayPlanListRespDtoList.size()==0 || repayPlanListRespDtoList.size()>1){
				return ApiRespDto.fail("40001085","借据还款计划查询异常");
			}
			if(!repayPlanListRespDtoList.get(0).getPayOrderId().equals(subRrecreateRepayOrderInfo.getOriOrderId())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的原支付订单号不一致");
			}
			if(!repayPlanListRespDtoList.get(0).getIouId().equals(subRrecreateRepayOrderInfo.getIouId())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的借据号不一致");
			}
			if(!(repayPlanListRespDtoList.get(0).getPlanRepayAmt().add(repayPlanListRespDtoList.get(0).getOverdueAmt())).equals(subRrecreateRepayOrderInfo.getAmt())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的应还金额不一致");
			}
        }

        if (sumAmt.compareTo(reqContentDto.getOrderInfo().getSumAmt()) != 0) {
            return ApiRespDto.fail("40002105", "订单总金额和子订单金额总和不一致");
        }

        //去订单中心登记还款信息
        OrderPaymentCreateReqDto orderPaymentCreateReqDto = new OrderPaymentCreateReqDto();
        BeanUtils.copyProperties(reqContentDto, orderPaymentCreateReqDto);
        try {
            orderPaymentCreateReqDto.setDevcInfo(JSONUtil.toJsonStr(reqContentDto.getDevcInfo()));
        } catch (Exception e) {
        }
        orderPaymentCreateReqDto.setCustomerName(oriOrderLogPay.getCustomerName());
        //订单信息
        PaymentOrderInfoDto paymentOrderInfoDto = new PaymentOrderInfoDto();
        paymentOrderInfoDto.setSubject(reqContentDto.getOrderInfo().getSubject());
        paymentOrderInfoDto.setSumAmt(reqContentDto.getOrderInfo().getSumAmt());
        paymentOrderInfoDto.setNum(String.valueOf(reqContentDto.getOrderInfo().getNum()));
        List<PaymentOrderInfoDto.SubOrderList> subOrderList = new ArrayList<>();
        PaymentOrderInfoDto.SubOrderList subOrder = new PaymentOrderInfoDto.SubOrderList();
        List<SubRrecreateRepayOrderInfoDto> subRrecreateRepayOrderInfoDtoList = reqContentDto.getOrderInfo().getSubOrderList();
        for (SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfo : subRrecreateRepayOrderInfoDtoList) {
            BeanUtils.copyProperties(subRrecreateRepayOrderInfo, subOrder);
            subOrderList.add(subOrder);
        }
        paymentOrderInfoDto.setSubOrderList(subOrderList);
        orderPaymentCreateReqDto.setOrderInfo(paymentOrderInfoDto);
        log.info("请求订单服务登记还款信息：【还款信息：{}】", orderPaymentCreateReqDto);
        R r = woopayOrderFeign.orderRepaymentCreate(orderPaymentCreateReqDto);
        if (r.isFail()) {
            return ApiRespDto.fail(r.getCode() + "", r.getMsg());
        }
		OrderPaymentCreateRespDto orderPaymentCreateRespDto = new OrderPaymentCreateRespDto();
		String orderId = orderPaymentCreateRespDto.getOrderId();

		//查询生成的还款信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(orderId);
		R res = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(res.isFail()){
			return ApiRespDto.fail(res.getCode() + "", res.getMsg());
		}
		PayOrderQueryInfoRespDto orderDto = ConvertUtils.convertData(res.getData(), PayOrderQueryInfoRespDto.class);

		//生成返回信息
		// 生成token
		WoopayTokenInfo woopayTokenInfo = createTokenUserInfo(request, reqContentDto, orderDto);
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
		String data = createPrecreateOrderData(orderDto, token);
		String url = cashierUrl + "?data=" + data;
		//返回成功信息
		PrecreateRepayOrderRespDto precreateRepayOrderRespDto = new PrecreateRepayOrderRespDto();
		precreateRepayOrderRespDto.setResult("S");
		precreateRepayOrderRespDto.setResultMsg("通过");
		precreateRepayOrderRespDto.setAppId(appId);
		precreateRepayOrderRespDto.setUrl(url);
		return ApiRespDto.success(ResponseDto.successResp(precreateRepayOrderRespDto));
    }


	/**
	 * token的User信息生成
	 */
	private WoopayTokenInfo createTokenUserInfo(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto,  PayOrderQueryInfoRespDto orderDto){
		return new WoopayTokenInfo(request.getSourceType(), request.getSourceId(), orderDto.getOrderId(), JSONUtil.toJsonStr(reqContentDto.getDevcInfo()), DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
	}


	private WoopayTokenCache packWoopayTokenCache(PrecreateRepayOrderReqDto content, WoopayTokenInfo tokenInfo, PayOrderQueryInfoRespDto orderDto, String token) {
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
	private String createPrecreateOrderData(PayOrderQueryInfoRespDto orderLogPay, String token) {
		PrecreatePayOrderDataDto preDataDto = new PrecreatePayOrderDataDto();
		preDataDto.setOrderId(orderLogPay.getOrderId());//平台订单号
		preDataDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
		preDataDto.setToken(token);//token
		//组装data
		String dataTxt = JSON.toJSONString(preDataDto);
		//BASE64转码
		return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
	}

}
