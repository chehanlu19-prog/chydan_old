package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayPlanStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.common.sign.dto.WoopayTokenCache;
import com.sunyard.woopay.common.sign.dto.WoopayTokenInfo;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.exchange.dto.DevcInfo;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.PrecreateRepayOrderReqDto;
import com.sunyard.woopay.exchange.dto.SubRrecreateRepayOrderInfoDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.PayMethQueryDto;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.order.dto.req.OrderPaymentCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PaymentOrderInfoDto;
import com.sunyard.woopay.service.order.dto.resp.OrderPaymentCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.dto.resp.RepayOrderCreateRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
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

	@Value("${pay.method.query.funderId}")
	private String funderId ;

	@Value("${pay.method.query.galleryId}")
	private String galleryId ;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public void bizValidate(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto, Map<String, Object> context) {
		reqContentDto.validateParam();
		DevcInfo devcInfo = reqContentDto.getDevcInfo();
		devcInfo.validateParam();
		log.info("请求的还款计划编号：{}",JSONUtil.toJsonStr(reqContentDto.getSubOrderList()));
		//判断还款计划编号是否有重复
		List<SubRrecreateRepayOrderInfoDto> infoDtoList = reqContentDto.getSubOrderList();
		Set<SubRrecreateRepayOrderInfoDto> stringSet=new HashSet<>(infoDtoList);
		if (infoDtoList.size() != stringSet.size()) {
			throw new OrderPayDealException(OrderPayDealError.REPAY_PLAN_ID_IS_REPEAT);
		}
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
		List<SubRrecreateRepayOrderInfoDto> subRrecreateRepayOrderInfoList = reqContentDto.getSubOrderList();
		PayOrderQueryInfoRespDto oriOrderLogPay = new PayOrderQueryInfoRespDto();
		RepayPlanListRespDto repayPlanListRespDto = new RepayPlanListRespDto();
		String payeeId = null;
		for (SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfo : subRrecreateRepayOrderInfoList) {
			log.info("=================》请求订单服务查询原支付订单信息：【还款计划编号：{}】", subRrecreateRepayOrderInfo.getRepayPlanId());
			//根据还款计划编号查询借据和还款计划信息
			R r = intoFeign.queryRepaymentById(subRrecreateRepayOrderInfo.getRepayPlanId());
			if (r.isFail()) {
				String msg = "还款计划不存在，还款计划编号：" + subRrecreateRepayOrderInfo.getRepayPlanId();
				return ApiRespDto.fail("40001080", msg);
			}
			repayPlanListRespDto = ConvertUtils.convertData(r.getData(), RepayPlanListRespDto.class);
			if(repayPlanListRespDto == null){
				return ApiRespDto.fail("40001085","借据还款计划查询异常");
			}
			log.info("查询借据和还款计划信息：【{}】", repayPlanListRespDto);
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(repayPlanListRespDto.getPayOrderId());
			//通过原支付订单号查询原支付订单信息
			R r1 = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
			if (r1.isFail()) {
				String msg = "原支付订单不存在，原支付订单号：" + repayPlanListRespDto.getPayOrderId();
				return ApiRespDto.fail("40001080", msg);
			}
			oriOrderLogPay = ConvertUtils.convertData(r1.getData(), PayOrderQueryInfoRespDto.class);
			log.info("原支付订单查询结果：【原支付订单：{}】", oriOrderLogPay);
			if (RepayStatusEnum.REPAY_SUCCESS.getCode().equals(oriOrderLogPay.getRepayStatus()) || RepayPlanStatusEnum.REPAY_OVER.getCode().equals(repayPlanListRespDto.getRepayStatus())) {
				//原支付订单还款状态为已完成
				String msg = "该订单已还款，原支付订单号：【{}】" + repayPlanListRespDto.getPayOrderId()+"还款订单号：【{}】"+repayPlanListRespDto.getRepayPlanId();
				return ApiRespDto.fail("40001098", msg);
			}
			if (OrderStatusEnum.REFUND_SUCCESS.getCode().equals(oriOrderLogPay.getOrderStatus()) || RepayPlanStatusEnum.REFUND.getCode().equals(repayPlanListRespDto.getRepayStatus())) {
				//原支付订单还款状态为已完成
				String msg = "该订单已退款，原支付订单号：" + repayPlanListRespDto.getPayOrderId();
				return ApiRespDto.fail("40001098", msg);
			}
			if (!OrderStatusEnum.PAY_SUCCESS.getCode().equals(oriOrderLogPay.getOrderStatus()) && !(
					RepayStatusEnum.WAIT_REPAY.getCode().equals(oriOrderLogPay.getRepayStatus()) ||
							RepayStatusEnum.PART_REPAY.getCode().equals(oriOrderLogPay.getRepayStatus()) ||
							RepayStatusEnum.OVERDUE.getCode().equals(oriOrderLogPay.getRepayStatus()))) {
				//原支付订单还款状态既非待还款也非已逾期也非部分还款
				String msg = "原支付订单状态为非可还款状态，原支付订单号：" + repayPlanListRespDto.getPayOrderId();
				return ApiRespDto.fail("40001098", msg);
			}
			if(!repayPlanListRespDto.getPayOrderId().equals(oriOrderLogPay.getOrderId())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的原支付订单号不一致");
			}
			if(!repayPlanListRespDto.getIouId().equals(oriOrderLogPay.getIouId())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的借据号不一致");
			}
			//计算还款计划表中计划还款金额总和
			sumAmt = sumAmt.add(repayPlanListRespDto.getPlanRepayAmt());
			//判断客户号是否与原支付单一致
			if(!reqContentDto.getCustomerId().equals(oriOrderLogPay.getCustomerId())){
				return ApiRespDto.fail(OrderPayDealError.ORDER_CUSTOMER_ID_ERROR.getCode(),OrderPayDealError.ORDER_CUSTOMER_ID_ERROR.getMsg());
			}
			//判断合并还款订单是否为同一商户，不是同一商户的情况下资方编号取系统配置的资方编号--xiangli
			if (StringUtils.isEmpty(payeeId)){
				payeeId = oriOrderLogPay.getMerchantId();
			}else if(!payeeId.equals(oriOrderLogPay.getMerchantId())){
				payeeId = funderId;
			}
		}

		if (sumAmt.compareTo(reqContentDto.getSumAmt()) != 0) {
			return ApiRespDto.fail("40002105", "订单总金额和子订单金额总和不一致");
		}
		//去订单中心登记还款信息
		OrderPaymentCreateReqDto orderPaymentCreateReqDto = new OrderPaymentCreateReqDto();
		BeanUtils.copyProperties(reqContentDto, orderPaymentCreateReqDto);
		orderPaymentCreateReqDto.setDevcInfo(JSONUtil.toJsonStr(reqContentDto.getDevcInfo()));
		// 如果输入了客户号可查询客户名称,但是不能做强制校验
		R<CustNameResultDto> custRes = coreFeign.queryCustNameById(CustNameQueryDto.build(reqContentDto.getCustomerId()));
		if (custRes.isFail()) {
			String msg = "该用户不存在：{}" + reqContentDto.getCustomerId();
			return ApiRespDto.fail("40001080", msg);
		}
		CustNameResultDto custNameResultDto = ConvertUtils.convertData(custRes.getData(), CustNameResultDto.class);
		log.info("客户信息查询结果：{}】", custNameResultDto);
		if (custNameResultDto == null || StringUtils.isEmpty(custNameResultDto.getCustomerId())){
			String msg = "该用户不存在：{}" + reqContentDto.getCustomerId();
			return ApiRespDto.fail("40001080", msg);
		}
		orderPaymentCreateReqDto.setCustomerName(custNameResultDto.getCustomerName());
		//支付场景固定为03-平台小程序
		orderPaymentCreateReqDto.setBizScenes("03");
		//还款父订单信息
		PaymentOrderInfoDto paymentOrderInfoDto = new PaymentOrderInfoDto();
		if(subRrecreateRepayOrderInfoList.size() == 1){
			paymentOrderInfoDto.setSubject(oriOrderLogPay.getSubject());
		}else {
			SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
			String dateNowStr = sdf.format(new Date());
			paymentOrderInfoDto.setSubject(dateNowStr+"合并付款");
		}
		paymentOrderInfoDto.setSumAmt(reqContentDto.getSumAmt());
		paymentOrderInfoDto.setNum(String.valueOf(reqContentDto.getSubOrderSize()));
		List<PaymentOrderInfoDto.SubOrderList> subOrderList = new ArrayList<>();
		List<SubRrecreateRepayOrderInfoDto> subRrecreateRepayOrderInfoDtoList = reqContentDto.getSubOrderList();
		for (SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfo : subRrecreateRepayOrderInfoDtoList) {
			PaymentOrderInfoDto.SubOrderList subOrder = new PaymentOrderInfoDto.SubOrderList();
			//根据还款计划编号查询借据和还款计划信息
			R r = intoFeign.queryRepaymentById(subRrecreateRepayOrderInfo.getRepayPlanId());
			repayPlanListRespDto = ConvertUtils.convertData(r.getData(), RepayPlanListRespDto.class);
			log.info("查询借据和还款计划信息：【{}】", repayPlanListRespDto);
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(repayPlanListRespDto.getPayOrderId());
			//通过原支付订单号查询原支付订单信息
			R r1 = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
			oriOrderLogPay = ConvertUtils.convertData(r1.getData(), PayOrderQueryInfoRespDto.class);
			log.info("原支付订单查询结果：【原支付订单：{}】", oriOrderLogPay);
			//资方编号
			subOrder.setFunderId(repayPlanListRespDto.getFunderId());
			//订单金额
			subOrder.setAmt(repayPlanListRespDto.getPlanRepayAmt());
			//商品描述
			subOrder.setDescription(oriOrderLogPay.getGoodInfoList());
			//还款原订单号
			subOrder.setOriOrderId(repayPlanListRespDto.getPayOrderId());
			//借据号
			subOrder.setIouId(repayPlanListRespDto.getIouId());
			//还款计划编号
			subOrder.setRepayPlanId(subRrecreateRepayOrderInfo.getRepayPlanId());
			subOrderList.add(subOrder);
		}
		paymentOrderInfoDto.setSubOrderList(subOrderList);
		orderPaymentCreateReqDto.setOrderInfo(paymentOrderInfoDto);
		log.info("请求订单服务登记还款信息：【还款信息：{}】", orderPaymentCreateReqDto);
		R r2 = woopayOrderFeign.orderRepaymentCreate(orderPaymentCreateReqDto);
		if (r2.isFail()) {
			return ApiRespDto.fail(r2.getCode() + "", r2.getMsg());
		}
		OrderPaymentCreateRespDto orderPaymentCreateRespDto = ConvertUtils.convertData(r2.getData(), OrderPaymentCreateRespDto.class);
		log.info("【还款订单预创建响应参数：{}】", orderPaymentCreateRespDto);
		String orderId = orderPaymentCreateRespDto.getOrderId();

		//查询生成的还款信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(orderId);
		R res = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(res.isFail()){
			return ApiRespDto.fail(res.getCode() + "", res.getMsg());
		}
		PayOrderQueryInfoRespDto orderDto = ConvertUtils.convertData(res.getData(), PayOrderQueryInfoRespDto.class);
		log.info("【生成的还款信息：{}】", orderDto);
		//查询支付方式
		RepayOrderCreateRespDto repayOrderCreateRespDto = new RepayOrderCreateRespDto();
		PayMethQueryDto payMethQueryDto = new PayMethQueryDto();
		payMethQueryDto.setType(payeeId.equals(funderId) ? "F" : "M");
		payMethQueryDto.setOrganId(payeeId);
		payMethQueryDto.setGalleryId(galleryId);
		payMethQueryDto.setCustomerId(orderDto.getCustomerId());
		payMethQueryDto.setPayChannel("02");
		log.info("查询支付方式{}"+paymentOrderInfoDto);
		R<PayMethResultDto> meth = coreFeign.queryPayMethodsInner(payMethQueryDto);
		if(meth.isFail()){
			log.info("查询支付方式失败");
			repayOrderCreateRespDto.setResult("F");
			repayOrderCreateRespDto.setResultMsg(meth.getMsg());
			return ApiRespDto.fail(ResponseDto.successResp(repayOrderCreateRespDto));
		}
		PayMethResultDto payMethResultDto = meth.getData();
		log.info("【查询支付方式信息：{}】", payMethResultDto);
		List<com.sunyard.woopay.service.order.dto.resp.CorePayMethInfo> payMethList1 = new ArrayList<>();
		List<CorePayMethInfo> payMethList = payMethResultDto.getPayMethList();
		for (CorePayMethInfo info : payMethList ) {
			com.sunyard.woopay.service.order.dto.resp.CorePayMethInfo corePayMethInfo = new com.sunyard.woopay.service.order.dto.resp.CorePayMethInfo();
			corePayMethInfo.setPayMethId(info.getPayMethId());
			corePayMethInfo.setPayMethName(info.getPayMethName());
			payMethList1.add(corePayMethInfo);
		}
		//生成返回信息
		repayOrderCreateRespDto.setOutOrderId(orderDto.getOutOrderId());
		repayOrderCreateRespDto.setPayMethList(payMethList1);
		repayOrderCreateRespDto.setOrderId(orderDto.getOrderId());
		repayOrderCreateRespDto.setResult("S");
		repayOrderCreateRespDto.setResultMsg("订单预创建成功");
		return ApiRespDto.success(ResponseDto.successResp(repayOrderCreateRespDto));
	}


	/**
	 * token的User信息生成
	 */
	private WoopayTokenInfo createTokenUserInfo(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto,  RepayOrderCreateRespDto orderDto){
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

	private CustNameResultDto queryCustName(String customerId) {
		if (StringUtils.isEmpty(customerId)) {
			return null;
		}
		R<CustNameResultDto> r1 = coreFeign.queryCustNameById(CustNameQueryDto.build(customerId));
		if(r1.isFail()){
			throw new ParamValidateMissException(ParamValidateError.CUSTOMER_NO_ERROR);
		}
		return r1.getData();
	}

}

