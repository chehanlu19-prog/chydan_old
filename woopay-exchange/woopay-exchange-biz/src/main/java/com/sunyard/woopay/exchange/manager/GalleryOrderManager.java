package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.req.RiskSpendReqDto;
import com.sunyard.woopay.credit.dto.resp.RiskSpendRespDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.DevcInfo;
import com.sunyard.woopay.exchange.dto.OrderPayReqDto;
import com.sunyard.woopay.exchange.dto.OrderPayRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecAcctQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.ElecAcctQueryRespDto;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
import com.sunyard.woopay.service.channel.dto.request.OrderColseDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.request.SplitItem;
import com.sunyard.woopay.service.channel.dto.response.OrderColseResDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.GalleryCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * @Description:支付通道下单
 * @Auther: li.xiang
 * @create: 2021/12/3
 */
@Slf4j
@Service
public class GalleryOrderManager {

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

	@Autowired(required = false)
	private TxnBaseFeign txnBaseFeign;

	//商户APPID
	@Value("${woopay.appId.applet}")
	private String appId;

	//平台名称
	@Value("${woopay.platformName}")
	private String platformName;

    /**
     *通道订单创建
     * @param reqContentDto
     * @return
     */
    public ApiRespDto galleryOrderCreate(OrderPayReqDto reqContentDto) {
        /*try{*/
		reqContentDto.validateParam();
		//查询并校验订单信息
		PayOrderQueryInfoRespDto orderLogPayDto = validateOrderInfo(reqContentDto);
		//去支付通道下支付订单
		OrderPayRespDto orderPayRespDto = customerPay(orderLogPayDto,reqContentDto);
		log.info("下单结果：【{}】", orderPayRespDto);
		return ApiRespDto.success(ResponseDto.successResp(orderPayRespDto));
       /* }catch (Exception e){
            log.error("通道下单异常失败！！！", e);
            return ApiRespDto.fail(RespCode.FAIL.value(), e.getMessage());
        }*/
    }

    /**
     * 校验订单信息
     */
    private PayOrderQueryInfoRespDto validateOrderInfo(OrderPayReqDto reqContentDto) {
        //查询订单中心的订单信息，校验订单状态为未支付
        log.info("请求订单服务查询支付订单信息：平台订单号【{}】", reqContentDto.getOrderId());
        //查询表中的订单信息
        PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
        payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
        R result = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
        if(result.isFail()){
            throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
        }
        PayOrderQueryInfoRespDto respDto  = ConvertUtils.convertData(result.getData(),PayOrderQueryInfoRespDto.class);
        log.info("收到订单服务返回的支付订单信息：【{}】", respDto);
		//如果支付类型为：全额付，更新支付订单的实付金额为订单总金额
		if(BizTypeEnum.ALL.getCode().equals(respDto.getBizType()) && respDto.getOrderSumAjustAmt().compareTo(BigDecimal.ZERO)==1){
			//更新订单中心的额度冻结状态
			PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
			payOrderUpdateReqDto.setOrderPayAmt(respDto.getOrderSumAmt());
			payOrderUpdateReqDto.setPayAmt(respDto.getOrderSumAmt());
			payOrderUpdateReqDto.setOrderId(respDto.getOrderId());
			payOrderUpdateReqDto.setOrderPayAjustAmt(BigDecimal.ZERO);
			payOrderUpdateReqDto.setOrderSumAjustAmt(BigDecimal.ZERO);
			R upResult = woopayOrderFeign.updateById(payOrderUpdateReqDto);
			if(!upResult.isSuccess()){
				throw new OrderPayDealException(upResult.getCode()+"",upResult.getMsg());
			}
			//更新订单调整流水表状态为已关闭
			OrderLogPay orderLogPay = new OrderLogPay();
			orderLogPay.setOrderId(reqContentDto.getOrderId());
			R adResult = woopayOrderFeign.orderAdjustClose(orderLogPay);
			if(!adResult.isSuccess()){
				throw new OrderPayDealException(adResult.getCode()+"",adResult.getMsg());
			}
			respDto.setOrderPayAmt(respDto.getOrderSumAmt());
			respDto.setPayAmt(respDto.getOrderSumAmt());
			respDto.setOrderPayAjustAmt(BigDecimal.ZERO);
			respDto.setOrderSumAjustAmt(BigDecimal.ZERO);
		}

        //校验查询出来的订单信息
		if(new BigDecimal(reqContentDto.getPayAmt()).compareTo(respDto.getPayAmt())!=0){
			log.info("支付金额和订单应付金额不符");
			throw new OrderPayDealException(OrderPayDealError.ORDER_PAY_AMT_ERROR);
		}
		if(respDto.getOrderStatus().equals(OrderStatusEnum.PAYING.getCode())){
			log.info("订单状态为支付中！");
			orderColse(respDto);
		}else if (!respDto.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
			log.info("订单状态非待支付状态");
			throw new OrderPayDealException(OrderPayDealError.ORDER_STATUS_ERROR);
		}
		//校验订单是否调过支用，未做支用则不可下单 ---add by ali.lv 2022/03/06
		if(null == respDto.getRiskSpendStatus() || !respDto.getRiskSpendStatus().equals("01")){
			log.info("该订单未做支用，不可下单");
			throw new OrderPayDealException(OrderPayDealError.ORDER_RISK_SPEND_STATUS_ERROR);
		}
		//根据客户号查询客户名称
		respDto.setCustomerId(reqContentDto.getCustomer());
		CoreCustomerInf coreCustomerInfResp = null;
		CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
		coreCustomerInf.setCustomerId(reqContentDto.getCustomer());
		R<CoreCustomerInf> r1 = coreFeign.queryCustomerInfByCondition(coreCustomerInf);
		if(r1.isSuccess()){
			coreCustomerInfResp = r1.getData();
			respDto.setCustomerName(coreCustomerInfResp.getCustomerName());
		}
        //如果是支付单，则校验商户和客户的额度是否充足
        if(respDto.getBizType().equals("01")){
            log.info("进行分期支付");
            //商户额度冻结
			mchFreeze(respDto);
        }
//        else if(respDto.getBizType().equals("00")){
//			log.info("进行全额支付");
//        	//风险控制--风控支用
//			if(r1.isSuccess() && coreCustomerInfResp.getIdCardInfo() !=null){
//				riskSpend(respDto,coreCustomerInfResp,reqContentDto);
//			}
//
//        }
        return respDto;
    }

	private void orderColse(PayOrderQueryInfoRespDto ordPay ) {
    	//查询通道流水信息-查询原通道流水号
		GalleryLogQueryReqDto reqDto = new GalleryLogQueryReqDto();
		reqDto.setOrderId(ordPay.getOrderId());
		reqDto.setOrderType("00");//支付订单
		R result= woopayOrderFeign.galleryLogQuery(reqDto);
		if(result.isFail()){
			throw new OrderPayDealException("","查询原通道流水号失败!");
		}
		log.info("查询通道流水信息返回结果：{}",result);
		GalleryQueryListRespDto galleryrespDto =ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
		List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
		for(GalleryQueryRespDto respDto:list){
			if(respDto.getTrxStatus().equals(GalleryOrderStatusEnum.PAYTING.getCode())){
				log.info("调通道接口关闭订单！");
				galleryOrderColse(ordPay,respDto.getGalleryOrderId());
			}
		}

	}
	private void galleryOrderColse(PayOrderQueryInfoRespDto respDto,String galleryId ) {
		//调用中金订单关闭
		OrderColseDto OrderColseDto = new OrderColseDto();
		OrderColseDto.setCloseType("10");//10 关单
		OrderColseDto.setPaymentTxSN(galleryId);
		OrderColseDto.setTxSN(sequence.nextNo());
		log.info("订单关闭输入信息：【{}】", OrderColseDto);
		R r = cpcnServiceFeign.orderColse(OrderColseDto, SecurityConstants.FROM_IN);
		log.info("订单关闭返回结果：{}",r);
		if(r.isFail() || r.getData()==null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_CLOSE_ERROR);
		}
		OrderColseResDto orderColseResDto = ConvertUtils.convertData(r.getData(),OrderColseResDto.class);
		log.info("支付通道返回信息:{}",r);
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
	 * 调风控支用接口---全额付时，需调风控支付接口
	 */
//	private void riskSpend(PayOrderQueryInfoRespDto respDto,CoreCustomerInf customerInf,OrderPayReqDto reqContentDto){
//		RiskSpendReqDto riskSpendReqDto = new RiskSpendReqDto();
//		//证件信息
//		JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
//		riskSpendReqDto.setIdNo(idCardJson.getString("idNo"));
//		riskSpendReqDto.setPhoneNumber(customerInf.getPhoneNumber());
//		riskSpendReqDto.setCanStage("N");
//		riskSpendReqDto.setCustomerId(respDto.getCustomerId());
//		riskSpendReqDto.setCustomerName(respDto.getCustomerName());
//		riskSpendReqDto.setOrderId(respDto.getOrderId());
//		riskSpendReqDto.setOtherInfo(JSONUtil.toJsonStr(reqContentDto.getDevcInfo()));
//		//全额付，调分控支用接口，调借款申请借款，并更新订单信息为分期付
//		log.info("风控支用 请求信贷中心参数{}", JSONUtil.toJsonStr(riskSpendReqDto));
//		R<RiskSpendRespDto> resultBySpend = intoFeign.riskSpend(riskSpendReqDto);
//		log.info("风控支用 信贷中心返回结果{}", JSONUtil.toJsonStr(resultBySpend));
//		if(!resultBySpend.isSuccess()){
//			throw new OrderPayDealException(resultBySpend.getCode()+"",resultBySpend.getMsg());
//		}
//		//如果不能支付，报错风控支用失败，则直接返回
//		if(CanStageEnum.NO.getCode().equals(resultBySpend.getData().getAllowPay())){
//			log.info("风控支用接口返回结果：不能支付");
//			throw new OrderPayDealException(OrderPayDealError.ORDER_RISK_ERROR);
//		}
//
//	}
	/**
	 * 商户额度冻结
	 */
	private void mchFreeze(PayOrderQueryInfoRespDto orderLogPay) {
		if(orderLogPay.getQuotaUpdateStatus()!=null && QuotaChangeEnum.FREEZE.getCode().equals(orderLogPay.getQuotaUpdateStatus())){
			log.warn("已发起商户额度冻结，不再重复冻结！");
			return;
		}
		//计算贷款金额
		//BigDecimal amt = orderLogPay.getOrderSumAmt().subtract(orderLogPay.getOrderPayAmt());
		//冻结商户额度
		QuotaChangeReqDto changeReqDto = new QuotaChangeReqDto();
		changeReqDto.setChangeAmout(orderLogPay.getFunderPayAmt());
		changeReqDto.setCustomerId(orderLogPay.getCustomerId());
		changeReqDto.setMerchantId(orderLogPay.getMerchantId());
		changeReqDto.setChangeType(QuotaChangeEnum.FREEZE.getCode());
		changeReqDto.setOrderId(orderLogPay.getOrderId());
		changeReqDto.setPayScenes(orderLogPay.getBizScenes());
		log.info("调信贷中心解除冻结入参:{}",changeReqDto);
		R result = intoFeign.quotaChange(changeReqDto, SecurityConstants.FROM_IN);
		if(result.isFail()){
			log.error("调信贷中心解除冻结服务失败原因：【{}】",result.getMsg());
			throw new OrderPayDealException(result.getCode()+"",result.getMsg());
		}
		//更新订单中心的额度冻结状态
		PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
		payOrderUpdateReqDto.setQuotaUpdateStatus(QuotaChangeEnum.FREEZE.getCode());
		//payOrderUpdateReqDto.setFunderPayAmt(amt);
		payOrderUpdateReqDto.setOrderId(orderLogPay.getOrderId());
		R upResult = woopayOrderFeign.updateById(payOrderUpdateReqDto);
		if(!upResult.isSuccess()){
			throw new OrderPayDealException(upResult.getCode()+"",upResult.getMsg());
		}
	}

    /**
     * 去支付通道下支付单
     */
    private OrderPayRespDto customerPay( PayOrderQueryInfoRespDto orderLogPay,OrderPayReqDto reqContentDto) {
		//计算各类费用
		PayOrderQueryInfoRespDto feeDto =calclateFee(orderLogPay,reqContentDto);

    	OrderPayRespDto orderPayRespDto = new OrderPayRespDto();
        PayApiDto payApiDto = new PayApiDto();
        //主要参数
        payApiDto.setPayerUserID(orderLogPay.getCustomerId());//付款用户 ID
        payApiDto.setAmount(String.valueOf(orderLogPay.getPayAmt()));//支付金额
		payApiDto.setGoodsTag("");//订单优惠标记
        payApiDto.setPlatformName(platformName);//平台名称
        payApiDto.setHasSubsequentSplit("");//是否有后续分账，1-否(默认)，2-是
        payApiDto.setNoticeURL("");//后台通知地址
        payApiDto.setRemark("");//备注
        payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
		payApiDto.setOrderNo(orderLogPay.getOrderId());
		payApiDto.setExpirePeriod(orderLogPay.getReserve3());
        //设置商品名称：使用订单中商品信息list的第一条数据的商品名称
		// 2022-01-17 不判断商品信息list是否大于0
//        JSONArray jsonArray = JSONArray.parseArray(orderLogPay.getGoodInfoList());
//        if(jsonArray.size()==0){
//			orderPayRespDto.setResult("F");//处理结果
//			orderPayRespDto.setResultMsg("订单中的商品信息不全");//结果描述
//			return orderPayRespDto;
//        }
//        GoodInfo goodInfo = ConvertUtils.convertData((JSONObject) jsonArray.get(0),GoodInfo.class);
//        payApiDto.setGoodsName(goodInfo.getGoodName());

		// update by zhangxin at 20220124: 标题字段长度过长截取
		String subject = orderLogPay.getSubject();
		Matcher matcher = StringUtils.filterSpecialCharCpcn(subject);
		if (matcher != null && matcher.find()) {
			subject = matcher.replaceAll("").trim();
			log.info("通道下支付单时标题：{}包含特殊字符，去除后的值为：{}", orderLogPay.getSubject(), subject);
		}
		int subjectByteLength = StringUtils.getByteLength(subject);
		if (subjectByteLength > 64) {
			payApiDto.setGoodsName(subject.substring(0, 32));
		} else {
			payApiDto.setGoodsName(subject);
		}
		/*if(orderLogPay.getSubject().length() > 5){
			payApiDto.setGoodsName(orderLogPay.getSubject().substring(0, 5));
		} else {
			payApiDto.setGoodsName(orderLogPay.getSubject());
		}*/
        //设置收款用户信息参数
        ElecAcctQueryReqDto elecAcctQueryReqDto = new ElecAcctQueryReqDto();
        elecAcctQueryReqDto.setBlngSrcTp("M");
        elecAcctQueryReqDto.setBlngSrcId(orderLogPay.getMerchantId());
        elecAcctQueryReqDto.setGalleryId(orderLogPay.getGalleryId());
        log.info("查询商户收款户信息入参：{}",elecAcctQueryReqDto);
        R res = accountServiceFeign.queryElecAcct(elecAcctQueryReqDto);
		log.info("查询商户收款户信息出参：{}",res);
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
		/*	//注释原代码
			if(feeDto.getGalleryFeeAmt().compareTo(BigDecimal.ZERO)==1){
				SplitItem splitGalleryFee = new SplitItem();
				splitGalleryFee.setSplitTxSN(sequence.nextNo());
				splitGalleryFee.setSplitUserID("007441");
				splitGalleryFee.setSplitAccountNumber("0001");
				splitGalleryFee.setSplitAmount(feeDto.getGalleryFeeAmt().toString());
				splitItems.add(splitGalleryFee);
			}*/
			//手续费分账结算域-金额为0时则不送手续费的分账结算域
			if(feeDto.getGalleryFeeAmt().compareTo(BigDecimal.ZERO)==1){
				R coreResult = coreFeign.getPTDetail(SecurityConstants.FROM_IN);
				log.info("查平台信息出参{}",coreResult);
				if(coreResult.isFail() || coreResult.getData() == null){
					throw new OrderException("查平台信息失败"+coreResult.getMsg());
				}
				//CoreOrganInfo coreOrganInfo =ConvertUtils.convertData(coreResult.getData(),CoreOrganInfo.class);
				Map coreOrganInfo = (Map) coreResult.getData();
				//查询营销付款账户
				BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
				bookQueryReqDto.setBlngSrcId(coreOrganInfo.get("organId").toString());
				bookQueryReqDto.setBookType(AcctBookTypeEnum.CHANNEL_FEE_BOOK.getCode());
				log.info("营销查询付款账户信息入参：{}",bookQueryReqDto);
				R<BookQueryRespDto> platResult = accountServiceFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
				log.info("营销查询付款账户信息出参：{}",platResult);
				if(platResult.isFail() || platResult.getData() == null){
					throw new OrderException("查询到平台通道手续费账户信息："+platResult.getMsg());
				}
				SplitItem splitGalleryFee = new SplitItem();
				splitGalleryFee.setSplitTxSN(sequence.nextNo());
				splitGalleryFee.setSplitUserID(platResult.getData().getOutUserId());
				splitGalleryFee.setSplitAmount(feeDto.getGalleryFeeAmt().toString());
				splitItems.add(splitGalleryFee);
			}
			//商户收款金额结算域
			SplitItem splitMchFee = new SplitItem();
			splitMchFee.setSplitTxSN(sequence.nextNo());
			splitMchFee.setSplitUserID(elecAcctQueryRespDto.getOutUserId());
			splitMchFee.setSplitAmount(orderLogPay.getPayAmt().subtract(feeDto.getGalleryFeeAmt()).toString());
			splitItems.add(splitMchFee);
			payApiDto.setSplitItemsList(splitItems);//分账结算域

            //跳转前来源: 10=App、20=H5、30=公众号、40=小程序
            //支付方式:45=H5支付（PayType=30、31、32、33）、46=APP支付（PayType=30、31、 32、33）、47=手机迷你付（PayType=33）、
            //       48=手机Pay（PayType=34、35）、50=JSAPI(PayType=31、32）、51=小程序支付（PayType=31）
          /*  if(orderLogPay.getBizChannel().equals("00")){
                payApiDto.setRedirectSource("10");
                payApiDto.setPayWay("46");
            }else if(orderLogPay.getBizChannel().equals("01") || orderLogPay.getBizChannel().equals("03")){
                payApiDto.setRedirectSource("40");
                payApiDto.setPayWay("51");
            }else {
                payApiDto.setRedirectSource("20");
                payApiDto.setPayWay("45");
            }*/
			payApiDto.setRedirectSource("40");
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
		String galleryOrderId = saveGalleryInfo(payApiDto,orderLogPay,feeDto);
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
		log.info("支付通道返回信息:{}",r);
		//10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭
		if(payApiResDto.getStatus().equals("40") || payApiResDto.getStatus().equals("50")){
			orderPayRespDto.setResult("F");//处理结果
			orderPayRespDto.setResultMsg(payApiResDto.getResponseMessage());//结果描述
		}else {
			//更新通道流水状态为：支付中
			GalleryLogUpdateReqDto reqDto = new GalleryLogUpdateReqDto();
			reqDto.setGalleryOrderId(galleryOrderId);
			reqDto.setTrxStatus(GalleryOrderStatusEnum.PAYTING.getCode());
			woopayOrderFeign.galleryLogUpdate(reqDto);
			//更新支付流水状态为：支付中
			PayOrderUpdateReqDto payReqDto = new PayOrderUpdateReqDto();
			payReqDto.setOrderId(orderLogPay.getOrderId());
			payReqDto.setOrderStatus(OrderStatusEnum.PAYING.getCode());
			payReqDto.setOrderStatusDesc(OrderStatusEnum.PAYING.getMsg());
			woopayOrderFeign.updateById(payReqDto);
			//组装返回报文信息
			orderPayRespDto.setResult("S");//处理结果
			orderPayRespDto.setResultMsg(payApiResDto.getResponseMessage());//结果描述
			orderPayRespDto.setPrepayId(payApiResDto.getQRAuthCode());//支付指令串
			orderPayRespDto.setReturnUrl(orderLogPay.getReturnUrl());//返回地址
			orderPayRespDto.setQuitUrl(orderLogPay.getQuitUrl());//中断地址
		}
        return orderPayRespDto;
    }

	/**
	 * 计算各类费用 平台服务费 退款备付金费用 通道手续费
	 * @param orderLogPay
	 * @param reqContentDto
	 * @return
	 */
	private PayOrderQueryInfoRespDto calclateFee(PayOrderQueryInfoRespDto orderLogPay,OrderPayReqDto reqContentDto){
		//计算平台服务费
		CalcuFeeReqDto platCalcuFee = new CalcuFeeReqDto();
		platCalcuFee.setBlingSrcId(orderLogPay.getMerchantId());
		platCalcuFee.setBlingSrcType("01");//01 平台 02 商户 03 资方
		//TODO 根据使用场景计算费率
//		platCalcuFee.setCategory(reqContentDto.getPayMethId());//00 跳转支付
		platCalcuFee.setCategory(orderLogPay.getBizScenes());
		platCalcuFee.setOrderPayAmt(orderLogPay.getOrderSumAmt().toString());
		platCalcuFee.setType("01");//01-平台服务费 02-退款备付金 03-通道手续费 04-提现手续费
		platCalcuFee.setBlngGalleryNo(orderLogPay.getGalleryId());//所属通道编号
		log.info("调【计费中心】计算平台服务费入参:{}",platCalcuFee);
		String platFeeAmt = "";
		if(orderLogPay.getBizType().equals(BizTypeEnum.ALL.getCode())){//全额付不收平台服务费
			platFeeAmt="0";
		}else {
			R platCalcResult =txnBaseFeign.calclateFee(platCalcuFee);
			log.info("调【计费中心】计算平台服务费出参:{}",platCalcResult);
			if(!platCalcResult.isSuccess()){
				throw new OrderPayDealException(platCalcResult.getCode()+"",platCalcResult.getMsg());
			}
			platFeeAmt = (String) platCalcResult.getData();
		}

/*		//注释退款备付金的计算逻辑--xiangli
		//调计费中心计算退款备付金费用
		CalcuFeeReqDto refundCalcuFee = new CalcuFeeReqDto();
		refundCalcuFee.setBlingSrcId(orderLogPay.getMerchantId());
		refundCalcuFee.setBlingSrcType("01");//01 平台 02 商户 03 资方
		//TODO 根据使用场景计算费率
		refundCalcuFee.setCategory(orderLogPay.getBizScenes());
//		refundCalcuFee.setCategory(reqContentDto.getPayMethId());//00 跳转支付
		refundCalcuFee.setOrderPayAmt(orderLogPay.getOrderSumAmt().toString());
		refundCalcuFee.setType("02");//01-平台服务费 02-退款备付金 03-通道手续费 04-提现手续费
		refundCalcuFee.setBlngGalleryNo(orderLogPay.getGalleryId());//所属通道编号
		log.info("调【计费中心】计算退款备付金费用入参:{}",refundCalcuFee);
		String refundPreAmt = "";
		if(orderLogPay.getBizType().equals(BizTypeEnum.ALL.getCode())){//全额付不收退款备付金
			refundPreAmt="0";
		}else {
			R refundCalcResult =txnBaseFeign.calclateFee(refundCalcuFee);
			log.info("调【计费中心】计算退款备付金费用出参:{}",refundCalcResult);
			if(!refundCalcResult.isSuccess()){
				throw new OrderPayDealException(refundCalcResult.getCode()+"",refundCalcResult.getMsg());
			}
			refundPreAmt = (String) refundCalcResult.getData();
		}*/
		//计算通道支付总金额
		if(orderLogPay.getOrderSumAjustAmt() == null){
			orderLogPay.setOrderSumAjustAmt(BigDecimal.ZERO);
		}
		BigDecimal sumGalleryAmt = orderLogPay.getOrderSumAmt().subtract(orderLogPay.getOrderSumAjustAmt());
		//调计费中心计算通道手续费
		CalcuFeeReqDto gallerycalcuFee = new CalcuFeeReqDto();
		gallerycalcuFee.setBlingSrcId(orderLogPay.getMerchantId());//
		gallerycalcuFee.setCategory(reqContentDto.getPayMethId());//00 跳转支付
		gallerycalcuFee.setOrderPayAmt(String.valueOf(sumGalleryAmt));
		gallerycalcuFee.setType("03");//01-平台服务费 02-退款备付金 03-通道手续费 04-提现手续费
		gallerycalcuFee.setBlngGalleryNo(orderLogPay.getGalleryId());//所属通道编号
		gallerycalcuFee.setPayMethId(reqContentDto.getPayMethId());
		gallerycalcuFee.setPayChannel("02");
		log.info("调【计费中心】计算通道手续费入参:{}",gallerycalcuFee);
		R galleryCalcResult =txnBaseFeign.calclateFee(gallerycalcuFee);
		log.info("调【计费中心】计算通道手续费出参:{}",galleryCalcResult);
		if(!galleryCalcResult.isSuccess()){
			throw new OrderPayDealException(galleryCalcResult.getCode()+"",galleryCalcResult.getMsg());
		}
		String galleryFeeAmt = (String) galleryCalcResult.getData();
		//更新平台手续费 退款备付金 通道手续费
		PayOrderUpdateReqDto updateReqDto = new PayOrderUpdateReqDto();
		updateReqDto.setPlatFeeAmt(new BigDecimal(platFeeAmt));
		updateReqDto.setGalleryFeeAmt(new BigDecimal(galleryFeeAmt));
		//updateReqDto.setRefundPreAmt(new BigDecimal(refundPreAmt));
		updateReqDto.setOrderId(orderLogPay.getOrderId());
		updateReqDto.setPayMethId(reqContentDto.getPayMethId());
		log.info("调【订单中心】更新手续费信息入参:{}",updateReqDto);
		R upResult = woopayOrderFeign.updateById(updateReqDto);
		log.info("调【订单中心】更新手续费信息出参:{}",upResult);
		if(!upResult.isSuccess()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		orderLogPay.setPlatFeeAmt(new BigDecimal(platFeeAmt));
		//orderLogPay.setRefundPreAmt(new BigDecimal(refundPreAmt));
		orderLogPay.setGalleryFeeAmt(new BigDecimal(galleryFeeAmt));
		return orderLogPay;
	}

    //去订单中心新增支付订单流水信息
    private String saveGalleryInfo(PayApiDto payApiDto, PayOrderQueryInfoRespDto orderLogPay,PayOrderQueryInfoRespDto feeDto) {
        GalleryCreateReqDto galleryCreateReqDto = new GalleryCreateReqDto();
        galleryCreateReqDto.setOrderId(orderLogPay.getOrderId());//订单号
        galleryCreateReqDto.setOrderType("00");//订单类别
        galleryCreateReqDto.setPyerNo(orderLogPay.getCustomerId());//付款方编号
        galleryCreateReqDto.setPyerName(orderLogPay.getCustomerName());//付款方名称
        galleryCreateReqDto.setPyeeNo(orderLogPay.getMerchantId());//收款方编号
        galleryCreateReqDto.setPyeeId(payApiDto.getPayeeUserID());//收款方账号
        galleryCreateReqDto.setPyeeName(orderLogPay.getMerchantName());//收款方名称
        galleryCreateReqDto.setGalleryFeeAmt(feeDto.getGalleryFeeAmt());//通道手续费
        galleryCreateReqDto.setAmt(orderLogPay.getPayAmt());//交易金额
		galleryCreateReqDto.setRemark(JSONUtil.toJsonStr(payApiDto.getSplitItemsList()));
        R result = woopayOrderFeign.galleryCreate(galleryCreateReqDto);
        if(result.isFail()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		GalleryCreateRespDto galleryCreateRespDto = ConvertUtils.convertData(result.getData(), GalleryCreateRespDto.class);
		return galleryCreateRespDto.getGalleryOrderId();
    }


}
