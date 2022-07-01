package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayPlanStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.exchange.dto.DevcInfo;
import com.sunyard.woopay.exchange.dto.FunderInfoDto;
import com.sunyard.woopay.exchange.dto.OrderPayRespDto;
import com.sunyard.woopay.exchange.dto.OrderRepaymentPayReqDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecAcctQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecAcctQueryRespDto;
import com.sunyard.woopay.service.channel.dto.request.OrderColseDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.request.SplitItem;
import com.sunyard.woopay.service.channel.dto.response.OrderColseResDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.*;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.encoder.org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Auther: guangw.dang
 * @create: 2021/12/3
 */
@Slf4j
@Service
public class GalleryRepayOrderManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired(required = false)
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired(required = false)
    private CoreFeign coreFeign;

    @Autowired(required = false)
    private IntoFeign intoFeign;

    @Autowired(required = false)
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired(required = false)
    private AccountServiceFeign accountServiceFeign;

	//商户APPID
	@Value("${woopay.appId.applet}")
	private String appId;

	//平台名称
	@Value("${woopay.platformName}")
	private String platformName;

	@Value("${pay.method.query.funderId}")
	private String funderId ;

	public ApiRespDto<String> galleryRepayOrderCreate(OrderRepaymentPayReqDto reqContentDto) {
		/*try{*/
		reqContentDto.validateParam();
		//查询并校验订单信息
		PayOrderQueryInfoRespDto orderLogPayDto = validateOrderInfo(reqContentDto);
		//去支付通道下支付订单
		OrderPayRespDto orderPayRespDto = customerPay(orderLogPayDto,reqContentDto);
		log.info("下单结果：【{}】", orderPayRespDto);
		return ApiRespDto.success(ResponseDto.successResp(orderPayRespDto));
	/*	}catch (Exception e){
			log.error("通道下单异常失败！！！", e);
			return ApiRespDto.fail(RespCode.FAIL.value(), e.getMessage());
		}*/
	}

	/**
	 * 校验订单信息
	 */
	private PayOrderQueryInfoRespDto validateOrderInfo(OrderRepaymentPayReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.info("请求订单服务查询支付订单信息：原预下单外部订单号【{}】", reqContentDto.getOutOrderId());
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		R result = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(result.isFail()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_ID_NOT_EXIST);
		}
		PayOrderQueryInfoRespDto respDto  = ConvertUtils.convertData(result.getData(),PayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的父支付订单信息：【{}】", respDto);

		//校验查询出来的订单信息
		if(new BigDecimal(reqContentDto.getPayAmt()).compareTo(respDto.getPayAmt())!=0){
			log.info("支付金额和订单实付金额不符");
			throw new OrderPayDealException(OrderPayDealError.ORDER_PAY_AMT_ERROR);
		}
		if(respDto.getOrderStatus().equals(OrderStatusEnum.PAYING.getCode())){
			log.info("订单状态为支付中！");
			orderColse(respDto);
		}else if (!respDto.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
			log.info("订单状态非待支付状态");
			throw new OrderPayDealException(OrderPayDealError.ORDER_STATUS_ERROR);
		}
		//根据客户号查询客户名称
		respDto.setCustomerId(reqContentDto.getCustomerId());
		CustNameResultDto custNameResultDto = new CustNameResultDto();
		CustNameQueryDto custNameQueryDto = new CustNameQueryDto();
		custNameQueryDto.setCustomerId(reqContentDto.getCustomerId());
		R r1 = coreFeign.queryCustNameById(custNameQueryDto);
		if(r1.isSuccess()){
			custNameResultDto = ConvertUtils.convertData(r1.getData(),CustNameResultDto.class);
			respDto.setCustomerName(custNameResultDto.getCustomerName());
		}
		//如果是还款单付款，则去信贷中心查询借据和还款计划，确定可以还款
		/*if(respDto.getBizType().equals("02")){
		}*/
		PayOrdQryBatchReqDto payOrdQryBatchReqDto = new PayOrdQryBatchReqDto();
		payOrdQryBatchReqDto.setPrntOrderId(respDto.getOrderId());
		log.info("查询还款订单信息入参：{}",payOrdQryBatchReqDto);
		R r3 = woopayOrderFeign.payOrderQueryBatch(payOrdQryBatchReqDto);
		log.info("获取到的子支付订单信息：【{}】", r3.getData());
		if(r3.isFail()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		if(r3.getData() == null){
			throw new OrderPayDealException(OrderPayDealError.NO_SH_REPAY_ORDER_ERROR);
		}
		PayOrderQueryInfoListRespDto orderLogPayListDto = ConvertUtils.convertData(r3.getData(),PayOrderQueryInfoListRespDto.class);
		List<PayOrderQueryInfoRespDto> orderLogPayList = orderLogPayListDto.getPayOrderQueryInfoRespDtoList();

		String merchantId = null;
		for(PayOrderQueryInfoRespDto orderLogPay : orderLogPayList) {
			if (!orderLogPay.getPrntOrderId().equals(orderLogPay.getOrderId())){
				//根据还款计划编号查询借据和还款计划信息
				log.info("子订单对应的借据还款计划查询入参：repayPlanId={}",orderLogPay.getRepayPlanId());
				R r = intoFeign.queryRepaymentById(orderLogPay.getRepayPlanId());
				if (r.isFail()) {
					throw new OrderPayDealException(OrderPayDealError.NO_REPAYMENT_PLAN_ERROR);
				}
				RepayPlanListRespDto repayPlanListRespDto = ConvertUtils.convertData(r.getData(), RepayPlanListRespDto.class);
				log.info("子订单对应的借据还款计划：{}",repayPlanListRespDto);
				if (!RepayPlanStatusEnum.NOT_REPAY.getCode().equals(repayPlanListRespDto.getRepayStatus()) && !RepayPlanStatusEnum.OVERDUE.getCode().equals(repayPlanListRespDto.getRepayStatus())){
					throw new OrderPayDealException(OrderPayDealError.NO_REPAYMENT_PLAN_ERROR);
				}
					/*respDto.setMerchantId(orderLogPay.getMerchantId());
					respDto.setFunderId(orderLogPay.getFunderId());*/
				//判断合并还款订单是否为同一商户，不是同一商户的情况下资方编号取系统配置的资方编号--xiangli
				if (StringUtils.isEmpty(merchantId)){
					merchantId = orderLogPay.getMerchantId();
					respDto.setMerchantId(orderLogPay.getMerchantId());
					respDto.setMerchantName(orderLogPay.getMerchantName());
					respDto.setFunderId(orderLogPay.getFunderId());
					respDto.setFunderName(orderLogPay.getFunderName());
				}else if(!merchantId.equals(orderLogPay.getMerchantId())){
					respDto.setMerchantId(null);
					respDto.setMerchantName(null);
					respDto.setFunderId(funderId);
					respDto.setFunderName(null);
				}
			}
		}
		return respDto;
	}

	/**
	 * 订单关闭
	 * @param ordPay
	 */
	private void orderColse(PayOrderQueryInfoRespDto ordPay ) {
		//查询通道流水信息-查询原通道流水号
		GalleryLogQueryReqDto reqDto = new GalleryLogQueryReqDto();
		reqDto.setOrderId(ordPay.getOrderId());
		reqDto.setOrderType("06");//还款单
		log.info("订单关闭入参{}"+reqDto);
		R result= woopayOrderFeign.galleryLogQuery(reqDto);
		if(result.isFail()){
			throw new OrderPayDealException("","查询原通道流水号失败!");
		}
		log.info("查询通道流水信息返回结果：{}",result);
		GalleryQueryListRespDto galleryrespDto =ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
		List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
		for(GalleryQueryRespDto respDto:list){
			if(respDto.getTrxStatus().equals(GalleryOrderStatusEnum.PAY_SUCCESS.getCode())){
				throw new OrderPayDealException("","该笔订单已经完成支付，请勿重复支付!");
			}
			if(respDto.getTrxStatus().equals(GalleryOrderStatusEnum.PAYTING.getCode())){
				log.info("调通道接口关闭订单！");
				galleryOrderColse(ordPay,respDto.getGalleryOrderId());
			}
		}
	}

	/**
	 * 通道订单关闭
	 * @param respDto
	 * @param galleryId
	 */
	private void galleryOrderColse(PayOrderQueryInfoRespDto respDto,String galleryId ) {
		//调用中金订单关闭
		OrderColseDto OrderColseDto = new OrderColseDto();
		OrderColseDto.setCloseType("10");//10 关单
		OrderColseDto.setPaymentTxSN(galleryId);
		OrderColseDto.setTxSN(sequence.nextNo());
		log.info("订单关闭输入信息：【{}】", OrderColseDto);
		R r = cpcnServiceFeign.orderColse(OrderColseDto, SecurityConstants.FROM_IN);
		if(r.isFail() || r.getData()==null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_CLOSE_ERROR);
		}
		OrderColseResDto orderColseResDto = ConvertUtils.convertData(r.getData(),OrderColseResDto.class);
		log.info("订单关闭返回结果:{}",orderColseResDto);
		//关单状态，10=关单成功，20=关单失败
		if(orderColseResDto.getStatus().equals("20")){
			throw new OrderPayDealException(orderColseResDto.getResponseCode(),orderColseResDto.getResponseMessage());
		}
		//更新通道流水表状态为支付失败
		GalleryLogUpdateReqDto reqDto = new GalleryLogUpdateReqDto();
		reqDto.setTrxStatus(GalleryOrderStatusEnum.PAY_FAILD.getCode());
		reqDto.setRespCode(orderColseResDto.getResponseCode());
		reqDto.setRespMsg(orderColseResDto.getResponseMessage());
		reqDto.setGalleryOrderId(galleryId);
		log.info("更新通道流水表状态输入信息：【{}】", reqDto);
		R galleryResult = woopayOrderFeign.galleryLogUpdate(reqDto);
		log.info("更新通道流水表状态输出信息：【{}】", galleryResult);
		if(!galleryResult.isSuccess()){
			throw new OrderPayDealException(galleryResult.getCode()+"",galleryResult.getMsg());
		}
		//更新订单流水表状态为待支付
		PayOrderUpdateReqDto orderReqDto = new PayOrderUpdateReqDto();
		orderReqDto.setOrderStatus(OrderStatusEnum.WAIT_PAY.getCode());
		orderReqDto.setOrderId(respDto.getOrderId());
		log.info("更新订单流水表状态输入信息：【{}】", orderReqDto);
		R orderResult = woopayOrderFeign.updateById(orderReqDto);
		log.info("更新订单流水表状态输出信息：【{}】", orderResult);
		if(!orderResult.isSuccess()){
			throw new OrderPayDealException(orderResult.getCode()+"",orderResult.getMsg());
		}
	}
	/**
	 * 去支付通道下支付单
	 */
	private OrderPayRespDto customerPay(PayOrderQueryInfoRespDto orderLogPay, OrderRepaymentPayReqDto reqContentDto){
		OrderPayRespDto orderPayRespDto = new OrderPayRespDto();
		PayApiDto payApiDto = new PayApiDto();
		//主要参数
		payApiDto.setPayerUserID(orderLogPay.getCustomerId());//付款用户 ID
		payApiDto.setAmount(String.valueOf(orderLogPay.getPayAmt()));//支付金额
		payApiDto.setGoodsTag("");//订单优惠标记
		payApiDto.setPlatformName(platformName);//平台名称
		payApiDto.setHasSubsequentSplit("2");//是否有后续分账，1-否(默认)，2-是
		payApiDto.setNoticeURL("");//后台通知地址
		payApiDto.setRemark("");//备注
		payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
		payApiDto.setOrderNo(orderLogPay.getOrderId());
		//设置商品名称：使用订单中商品信息list的第一条数据的商品名称
		payApiDto.setGoodsName(orderLogPay.getSubject());
		payApiDto.setExpirePeriod(orderLogPay.getReserve3());
		//设置收款用户信息参数
		ElecAcctQueryReqDto elecAcctQueryReqDto = new ElecAcctQueryReqDto();
		if(StringUtils.isNotEmpty(orderLogPay.getMerchantId())){
			elecAcctQueryReqDto.setBlngSrcTp("M");
			elecAcctQueryReqDto.setBlngSrcId(orderLogPay.getMerchantId());
		}else{
			elecAcctQueryReqDto.setBlngSrcTp("F");
			elecAcctQueryReqDto.setBlngSrcId(funderId);
		}
		elecAcctQueryReqDto.setGalleryId(orderLogPay.getGalleryId());
		log.info("查询还款收款户信息入参：{}",elecAcctQueryReqDto);
		R res = accountServiceFeign.queryElecAcct(elecAcctQueryReqDto);
		log.info("查询还款收款户信息出参：{}",res);
		if(res.isFail()){
			orderPayRespDto.setResult("F");//处理结果
			orderPayRespDto.setResultMsg(res.getMsg());//结果描述
			return orderPayRespDto;
		}
		ElecAcctQueryRespDto elecAcctQueryRespDto = ConvertUtils.convertData(res.getData(),ElecAcctQueryRespDto.class);
		payApiDto.setPayeeUserID(elecAcctQueryRespDto.getOutUserId());//收款用户 ID

		//区分支付方式
		if(reqContentDto.getPayMethId().equals("01")){
			//支付方式为协议支付
			payApiDto.setPaymentWay("10");//支付方式--00=余额支付，10=快捷支付，80-跳转支付
			payApiDto.setSMSVerification("0");//是否需要短信验证，0-不需要，1-需要
			payApiDto.setBindingTxSN("");//快捷绑定流水号
			payApiDto.setRemark("10");//测试快捷支付时的备注
		}else if(reqContentDto.getPayMethId().equals("00")){
			//支付方式为跳转支付
			payApiDto.setPaymentWay("80");//支付方式--00=余额支付，10=快捷支付，80-跳转支付
			payApiDto.setPayType("31");//支付类型：30=手机网银、31=微信、32=支付宝、33=银联、34=Apple Pay、35=Android Pay
			payApiDto.setRedirectPayBankID("");//发卡行：PayType=30 时必填，InstallmentType=20 时必填（支付宝分期不需要填）
			payApiDto.setLimitPay("10");//支付方式限制：10=不限定(默认值)、20=仅支持借记卡、30=仅支持贷记卡、(PayType=30、PayWay=45/46 时可用，并且不为空）
			payApiDto.setSubAppID(appId);//AppID微信必填PayType=31、支付宝选填（支付宝直连必填）
			payApiDto.setSubOpenID(reqContentDto.getOpenId());//用户 ID：微信：openid、支付宝：buyer_user_id、（PayWay=50/51 必填）
			payApiDto.setInstallmentType("");//分期控制标识：10-不指定分期、20-指定分期、PayType=32、33，PayWay=45-H5 支付时必填
			payApiDto.setFeeMode("");//手续费收取模式，10-商户贴息，20-持卡人付息，InstallmentType=20 时必填
			payApiDto.setBankAccountNumber("");//支付类型为 33、分期控制标识为 20- 指定分期必填(支付宝分期不需要填)
			payApiDto.setNumberOfInstallments("");//分期期数
			payApiDto.setPayeeAccountNumber("");
			//组分账结算域
			ArrayList<SplitItem> splitItems = new ArrayList<>();
			PayOrdQryBatchReqDto payOrdQryBatchReqDto = new PayOrdQryBatchReqDto();
			payOrdQryBatchReqDto.setPrntOrderId(orderLogPay.getOrderId());
			R r3 = woopayOrderFeign.payOrderQueryBatch(payOrdQryBatchReqDto);
			log.info("分账-获取到的子支付订单信息：【{}】", r3.getData());
			if(r3.isFail()){
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
			if(r3.getData() == null){
				throw new OrderPayDealException(OrderPayDealError.NO_SH_REPAY_ORDER_ERROR);
			}
			PayOrderQueryInfoListRespDto orderLogPayListDto = ConvertUtils.convertData(r3.getData(),PayOrderQueryInfoListRespDto.class);
			List<PayOrderQueryInfoRespDto> orderLogPayList = orderLogPayListDto.getPayOrderQueryInfoRespDtoList();
			Map<String,FunderInfoDto> map = new HashMap<>();
			//组分账结算域 计算每个资方需要收的金额
			for(PayOrderQueryInfoRespDto subOrder : orderLogPayList) {
				if(subOrder.getOrderId().equals(subOrder.getPrntOrderId())){
					log.info("组分账结算域时，该笔订单为父订单，不进行金额计算");
					continue;
				}
				boolean flag = true;
				if(!map.isEmpty()){
					for(Map.Entry<String,FunderInfoDto> entry:map.entrySet()){
						if(entry.getKey().equals(subOrder.getFunderId())){
							FunderInfoDto funderInfoDto = entry.getValue();
							funderInfoDto.setFunderPayAmount(funderInfoDto.getFunderPayAmount().add(subOrder.getPayAmt()));
							map.put(subOrder.getFunderId(),funderInfoDto);
							flag = false;
						}
					}
				}
				if(flag){
					ElecAcctQueryReqDto elecAcctQueryReqDto1 = new ElecAcctQueryReqDto();
					elecAcctQueryReqDto1.setBlngSrcTp("F");
					elecAcctQueryReqDto1.setBlngSrcId(subOrder.getFunderId());
					elecAcctQueryReqDto1.setGalleryId(subOrder.getGalleryId());
					R r4 = accountServiceFeign.queryElecAcct(elecAcctQueryReqDto1);
					if(r4.isFail()){
						throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_MAIN_ERROR);
					}
					ElecAcctQueryRespDto elecAcctQueryRespDto1 = ConvertUtils.convertData(r4.getData(), ElecAcctQueryRespDto.class);
					log.info("分账-查询账簿信息结果：【电子账簿信息{}】",elecAcctQueryRespDto1);
					FunderInfoDto funderInfoDto = new FunderInfoDto();
					funderInfoDto.setOutUserId(elecAcctQueryRespDto1.getOutUserId());
					funderInfoDto.setFunderId(subOrder.getFunderId());
					funderInfoDto.setFunderPayAmount(subOrder.getPayAmt());
					map.put(subOrder.getFunderId(),funderInfoDto);
				}
			}
			for(Map.Entry<String,FunderInfoDto> entry:map.entrySet()){
				SplitItem splitMchFee = new SplitItem();
				splitMchFee.setSplitTxSN(sequence.nextNo());
				splitMchFee.setSplitUserID(entry.getValue().getOutUserId());
				splitMchFee.setSplitAmount(entry.getValue().getFunderPayAmount().toString());
				splitItems.add(splitMchFee);
			}
			//分账结算域
			payApiDto.setSplitItemsList(splitItems);
			//跳转前来源 10=App,20=H5,30=公众号,40=小程序
			payApiDto.setRedirectSource("40");
			//支付方式 51=小程序支付（PayType=31）
			payApiDto.setPayWay("51");
//			payApiDto.setDeductionSettlementFlag("0001");
			//用户ip，使用订单中IP及其他设备信息里的IP地址
			if(StringUtils.isEmpty(orderLogPay.getDevcInfo())){
				orderPayRespDto.setResult("F");//处理结果
				orderPayRespDto.setResultMsg(OrderPayDealError.NO_IP_ERROR.getMsg());//结果描述
				return orderPayRespDto;
			}
			String devcInfoStr = StringEscapeUtils.unescapeJava(orderLogPay.getDevcInfo());
			if (devcInfoStr.startsWith("\"")) {
				devcInfoStr = devcInfoStr.substring(1, devcInfoStr.length());
			}
			if (devcInfoStr.endsWith("\"")) {
				devcInfoStr = devcInfoStr.substring(0, devcInfoStr.length() - 1);
			}
			DevcInfo devcInfo = ConvertUtils.convertData(JSONObject.parseObject(devcInfoStr),DevcInfo.class);
			if(StringUtils.isEmpty(devcInfo.getIp())){
				throw new OrderPayDealException(OrderPayDealError.NO_IP_ERROR);
			}
			payApiDto.setClientIP(devcInfo.getIp());
		}else{
			//支付方式为余额支付
			payApiDto.setPaymentWay("00");//支付方式--00=余额支付，10=快捷支付，80-跳转支付
		}
		//去订单中心保存支付订单流水信息
		String galleryOrderId = saveGalleryInfo(payApiDto,orderLogPay);
		//设置通道流水号
		payApiDto.setTxSN(galleryOrderId);//交易流水号
		//调用中金通道下单
		log.info("通道下单输入信息：【{}】", payApiDto);
		R r = cpcnServiceFeign.payApi(payApiDto, SecurityConstants.FROM_IN);
		log.info("通道下单返回结果：{}",r);
		if(r.isFail() || r.getData()==null){
			orderPayRespDto.setResult("F");//处理结果
			orderPayRespDto.setResultMsg(r.getMsg());//结果描述
			return orderPayRespDto;
		}
		PayApiResDto payApiResDto = ConvertUtils.convertData(r.getData(),PayApiResDto.class);
		log.info("支付通道返回信息:{}",payApiResDto);
		//10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭
		if(payApiResDto.getStatus().equals("40") || payApiResDto.getStatus().equals("50")){
			orderPayRespDto.setResult("F");//处理结果
			orderPayRespDto.setResultMsg(payApiResDto.getResponseMessage());//结果描述
		}else {
			//更新通道流水状态为：支付中
			GalleryLogUpdateReqDto reqDto = new GalleryLogUpdateReqDto();
			reqDto.setGalleryOrderId(galleryOrderId);
			reqDto.setTrxStatus(GalleryOrderStatusEnum.PAYTING.getCode());
			log.info("更新通道流水状态为支付中,galleryOrderId={}",galleryOrderId);
			woopayOrderFeign.galleryLogUpdate(reqDto);
			//更新支付流水状态为：支付中
			PayOrdQryBatchReqDto payOrdQryBatchReqDto = new PayOrdQryBatchReqDto();
			payOrdQryBatchReqDto.setPrntOrderId(orderLogPay.getOrderId());
			R r3 = woopayOrderFeign.payOrderQueryBatch(payOrdQryBatchReqDto);
			log.info("更新支付流水状态-获取到的子支付订单信息：【{}】", r3.getData());
			PayOrderQueryInfoListRespDto orderLogPayListDto = ConvertUtils.convertData(r3.getData(),PayOrderQueryInfoListRespDto.class);
			List<PayOrderQueryInfoRespDto> orderLogPayList = orderLogPayListDto.getPayOrderQueryInfoRespDtoList();
			for(PayOrderQueryInfoRespDto subOrder : orderLogPayList) {
				PayOrderUpdateReqDto payReqDto = new PayOrderUpdateReqDto();
				if (orderLogPay.getPrntOrderId().equals(orderLogPay.getOrderId())){
					payReqDto.setFunderId(orderLogPay.getFunderId());
					payReqDto.setFunderName(orderLogPay.getFunderName());
					payReqDto.setMerchantId(orderLogPay.getMerchantId());
					payReqDto.setMerchantName(orderLogPay.getMerchantName());
				}
				payReqDto.setOrderId(subOrder.getOrderId());
				payReqDto.setOrderStatus(OrderStatusEnum.PAYING.getCode());
//				payReqDto.setGalleryId(galleryOrderId);
				payReqDto.setOrderStatusDesc(OrderStatusEnum.PAYING.getMsg());
				log.info("更新支付流水状态为支付中,orderId={}",subOrder.getOrderId());
				woopayOrderFeign.updateById(payReqDto);
			}
			//组装返回报文信息
			orderPayRespDto.setResult("S");//处理结果
			orderPayRespDto.setResultMsg(payApiResDto.getResponseMessage());//结果描述
			orderPayRespDto.setPrepayId(payApiResDto.getQRAuthCode());//支付指令串
		}
		return orderPayRespDto;
	}

	/**
	 * 去订单中心新增支付通道流水信息
	 * @param payApiDto
	 * @param orderLogPay
	 * @return
	 */
	private String saveGalleryInfo(PayApiDto payApiDto, PayOrderQueryInfoRespDto orderLogPay) {
		log.info("还款生成通道订单流水表");
		GalleryCreateReqDto galleryCreateReqDto = new GalleryCreateReqDto();
		//订单号
		galleryCreateReqDto.setOrderId(orderLogPay.getOrderId());
		//订单类别
		galleryCreateReqDto.setOrderType("06");
		//付款方编号
		galleryCreateReqDto.setPyerNo(orderLogPay.getCustomerId());
		//付款方名称
		galleryCreateReqDto.setPyerName(orderLogPay.getCustomerName());
		//收款方编号
		galleryCreateReqDto.setPyeeNo(StringUtils.isNotEmpty(orderLogPay.getMerchantId()) ? orderLogPay.getMerchantId() : orderLogPay.getFunderId());
		//收款方账号
		galleryCreateReqDto.setPyeeId(payApiDto.getPayeeUserID());
		// 查询商户信息
		OrganInfoQueryDto organInfoQueryDto = StringUtils.isNotEmpty(orderLogPay.getMerchantId()) ? OrganInfoQueryDto.build("M", orderLogPay.getMerchantId()) : OrganInfoQueryDto.build("f", orderLogPay.getFunderId());
		log.info("查询收款方机构信息入参：{}",organInfoQueryDto);
		R<CoreOrganInfo> r = coreFeign.queryOrgInfoByCondition(organInfoQueryDto);
		log.info("查询收款方机构信息出参{}",r.getData());
		CoreOrganInfo coreOrganInfo = r.getData();
		if (coreOrganInfo == null) {
			throw new BusinessProcessFailException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.MERCHANT_NOT_EXIST);
		}
		// 校验商户状态
		if (!StringUtils.equals("00", coreOrganInfo.getStatus())) {
			throw new BusinessProcessFailException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.MERCHANT_STATUS_ABNORMAL);
		}
		//收款方名称
		galleryCreateReqDto.setPyeeName(coreOrganInfo.getName());
		//交易金额
		galleryCreateReqDto.setAmt(orderLogPay.getPayAmt());
		galleryCreateReqDto.setRemark(JSONUtil.toJsonStr(payApiDto.getSplitItemsList()));
		log.info("通道订单登记入参{}",galleryCreateReqDto);
		R result = woopayOrderFeign.galleryCreate(galleryCreateReqDto);
		if(result.isFail()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		GalleryCreateRespDto galleryCreateRespDto = ConvertUtils.convertData(result.getData(), GalleryCreateRespDto.class);
		log.info("通道订单登记出参{}",galleryCreateRespDto);
		return galleryCreateRespDto.getGalleryOrderId();
	}
}
