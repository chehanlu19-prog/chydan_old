package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.exchange.dto.GoodInfo;
import com.sunyard.woopay.exchange.dto.OrderPayReqDto;
import com.sunyard.woopay.exchange.dto.OrderPayRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecAcctQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecAcctQueryRespDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.order.dto.req.GalleryCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.GalleryLogUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/3
 */
@Slf4j
@Service
@AllArgsConstructor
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

    /**
     *通道订单创建
     * @param reqContentDto
     * @return
     */
    public ApiRespDto galleryOrderCreate(OrderPayReqDto reqContentDto) {
        try{
            reqContentDto.validateParam();
            //查询并校验订单信息
            PayOrderQueryInfoRespDto orderLogPayDto = validateOrderInfo(reqContentDto);
            //更新订单表信息
            PayOrderUpdateReqDto updateReqDto = new PayOrderUpdateReqDto();
            BeanUtils.copyProperties(orderLogPayDto,updateReqDto);
            woopayOrderFeign.updateById(updateReqDto);

            //分期支付时冻结额度信息
            if(orderLogPayDto.getBizType() == "01"){
                freezeRuota(orderLogPayDto);
            }

            //调通道前置发起支付
            R r  = customerPay(orderLogPayDto,reqContentDto);
            log.info("通道下单结果信息：【{}】", r);
            PayApiResDto payApiResDto = ConvertUtils.convertData(r.getData(),PayApiResDto.class);

            //组装返回报文信息
			OrderPayRespDto orderPayRespDto = new OrderPayRespDto();
			String responseCode = null;
			String status = null;
			if(r.getData()!=null){
				BeanUtils.copyProperties(r.getData(),payApiResDto);
				status = payApiResDto.getStatus();//支付状态:10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭
			}
            log.info("支付通道返回信息:【响应编码{},支付状态{}】", responseCode, status);
            if(r.isFail() || status.equals("40")|| status.equals("50")){
                //支付通道下单失败
                orderPayRespDto.setResult("F");//处理结果
                orderPayRespDto.setResultMsg(r.getMsg());//结果描述
            }else{
                //支付通道下单成功
                orderPayRespDto.setResult("S");//处理结果
                orderPayRespDto.setResultMsg(r.getMsg());//结果描述
                orderPayRespDto.setPrepayId(payApiResDto.getEBankPayURL());//支付指令串
                orderPayRespDto.setReturnUrl(orderLogPayDto.getReturnUrl());//返回地址
                orderPayRespDto.setQuitUrl(orderLogPayDto.getQuitUrl());//中断地址
            }
            return ApiRespDto.success(ResponseDto.successResp(orderPayRespDto));
        }catch (Exception e){
            log.error("通道下单异常失败！！！", e);
            return ApiRespDto.fail(RespCode.FAIL.value(), e.getMessage());
        }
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
        log.info("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(respDto));

		//更新实付金额信息
		BigDecimal payAmt = new BigDecimal(0);
		if(respDto.getPayAmt()==null){
			respDto.setPayAmt(respDto.getOrderPayAmt());
		}

		//更新订单表里的客户信息
		respDto.setCustomerId(reqContentDto.getCustomer());
		CustNameResultDto custNameResultDto = new CustNameResultDto();
		CustNameQueryDto custNameQueryDto = new CustNameQueryDto();
		custNameQueryDto.setCustomerId(reqContentDto.getCustomer());
		R r1 = coreFeign.queryCustNameById(custNameQueryDto);
		if(r1.isSuccess()){
			custNameResultDto = ConvertUtils.convertData(r1.getData(),CustNameResultDto.class);
			respDto.setCustomerName(custNameResultDto.getCustomerName());
		}

        //校验查询出来的订单信息
        if(!respDto.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
            log.info("订单状态非待支付状态");
            throw new OrderPayDealException(OrderPayDealError.ORDER_STATUS_ERROR);
        }
        //如果是支付单，则校验商户和客户的额度是否充足；如果是还款单付款，则去信贷中心查询借据和还款计划，确定可以还款
        if(respDto.getBizType().equals("01")){
            log.info("进行分期支付，校验分期支付信息");
            respDto = validateStagePayInfo(respDto);
        }else if(respDto.getBizType().equals("02")){
            log.info("进行还款，校验还款信息");
            respDto = validateRepayInfo(respDto);
        }else{
            log.info("进行全额支付");
        }
        return respDto;
    }

    /**
     * 校验分期支付信息:校验商户和客户的额度是否充足
     * 更新订单支付流水表的分期规则，状态为:支付中
     */
    private PayOrderQueryInfoRespDto validateStagePayInfo(PayOrderQueryInfoRespDto orderLogPay) {
        //商户额度
        CreditQuotaQueryReqDto merchantReqDto = new CreditQuotaQueryReqDto();
        merchantReqDto.setQueryType("M");
        merchantReqDto.setUserId(orderLogPay.getMerchantId());
        ResponseDto<CreditQuotaQueryRespDto> merchantRespDto = intoFeign.userCreditQuotaQuery(merchantReqDto);
        if(merchantRespDto.isFail()){
            throw new OrderPayDealException(OrderPayDealError.CREDIT_STATUS_ERROR);
        }
        BigDecimal mUsableQuota = new BigDecimal(merchantRespDto.getBizContent().getUsableQuota());

        //客户额度
        CreditQuotaQueryReqDto customerReqDto = new CreditQuotaQueryReqDto();
        customerReqDto.setQueryType("C");
        customerReqDto.setUserId(orderLogPay.getCustomerId());
        ResponseDto<CreditQuotaQueryRespDto>  customerRespDto = intoFeign.userCreditQuotaQuery(customerReqDto);
        if(customerRespDto.isFail()){
            throw new OrderPayDealException(OrderPayDealError.CREDIT_STATUS_ERROR);
        }
        BigDecimal cUsableQuota = new BigDecimal(customerRespDto.getBizContent().getUsableQuota());

        //比较借款总金额和额度
		BigDecimal iouSumAmt = new BigDecimal(0);
		if(orderLogPay.getIouSumAmt()==null){
			iouSumAmt = orderLogPay.getOrderSumAmt().subtract(orderLogPay.getOrderPayAmt());
		}else {
			iouSumAmt = orderLogPay.getIouSumAmt();
		}
        //处理额度检查结果
        if(mUsableQuota.compareTo(iouSumAmt)==-1 || cUsableQuota.compareTo(iouSumAmt)==-1){
            //额度检查不通过，进行全额付款
            orderLogPay.setBizType("00");//支付类型--置为全额支付
            orderLogPay.setIouSumAmt(new BigDecimal(0));//借款总金额--置为0
            orderLogPay.setOrderPayAmt(orderLogPay.getOrderSumAmt());//应付金额--置为订单总金额
            orderLogPay.setPayAmt(orderLogPay.getOrderSumAmt());//实付金额--置为订单总金额
            orderLogPay.setRuleId("");//分期规则编号--置为空
        }
        orderLogPay.setOrderStatus(OrderStatusEnum.PAYING.getCode());//设置订单状态为支付中
        return orderLogPay;
    }

    /**
     * 冻结额度信息
     */
    private void freezeRuota(PayOrderQueryInfoRespDto orderLogPay) {
        //调信贷接口进行额度冻结
        QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
        quotaChangeReqDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
        quotaChangeReqDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
        quotaChangeReqDto.setChangeType("00");//变更类型-冻结
        quotaChangeReqDto.setChangeAmout(orderLogPay.getIouSumAmt());//变更金额
        R result = intoFeign.quotaChange(quotaChangeReqDto);
        if(result.isFail()){
            throw new OrderPayDealException(OrderPayDealError.CREDIT_SERVICE_ERROR);
        }
        //通知订单中心更新额度冻结状态
        PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
        payOrderUpdateReqDto.setQuotaUpdateStatus("00");
        payOrderUpdateReqDto.setOrderId(orderLogPay.getOrderId());
        R upResult = woopayOrderFeign.updateById(payOrderUpdateReqDto);
        if(upResult.isFail()){
            throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
        }
    }

    /**
     * 校验还款信息:去信贷中心查询借据和还款计划，确定可以还款
     */
    private PayOrderQueryInfoRespDto validateRepayInfo(PayOrderQueryInfoRespDto orderLogPay) {
        //查询还款订单信息
        List<OrderLogPay> orderLogPayRepayList = new ArrayList<>();
        Map<String,Object> map = new HashMap<>();
        map.put("repayOriOrderId",orderLogPay.getOrderId());
        map.put("orderStatus","00");//查询已下单未支付的还款交易
        // TODO: 2021/12/9
        orderLogPayRepayList = null;//根据map查询订单信息，暂无接口，以后处理
        if(orderLogPayRepayList == null || orderLogPayRepayList.size() == 0){
            //不存在需支付的还款订单信息
            throw new OrderPayDealException(OrderPayDealError.NO_SH_REPAY_ORDER_ERROR);
        }
        //查询借据和还款计划
        RepaymentPlanReqDto repaymentPlanReqDto = new RepaymentPlanReqDto();
        repaymentPlanReqDto.setOrderId(orderLogPay.getOrderId());
        repaymentPlanReqDto.setCustomerId(orderLogPay.getCustomerId());
        ResponseDto<List<RepayPlanListRespDto>> responseDto = intoFeign.repaymentPlanQueryInner(repaymentPlanReqDto);
        if(responseDto == null){
            //借据和还款计划查询失败
            throw new OrderPayDealException(OrderPayDealError.CREDIT_SERVICE_ERROR);
        }
        List<RepayPlanListRespDto> repaymentPlanList = responseDto.getBizContent();
        if(repaymentPlanList.size() == 0){
            //还款订单对应的借据和还款计划不存在
            throw new OrderPayDealException(OrderPayDealError.NO_REPAYMENT_PLAN_ERROR);
        }
        if(orderLogPayRepayList.size() != 1){
            //借据还款计划生成异常
            throw new OrderPayDealException(OrderPayDealError.REPAYMENT_PLAN_ERROR);
        }
        if(orderLogPayRepayList.size() != repaymentPlanList.size()){
            //借据还款计划生成和还款订单信息不一致
            throw new OrderPayDealException(OrderPayDealError.ORDER_INFO_AND_REPAYMENT_PLAN_ERROR);
        }
        return orderLogPay;
    }


    /**
     * 去支付通道下支付单
     */
    private R customerPay( PayOrderQueryInfoRespDto orderLogPay,OrderPayReqDto reqContentDto) throws Exception {
        PayApiDto payApiDto = new PayApiDto();
        R r = new R();
        //主要参数
        payApiDto.setPayerUserID(orderLogPay.getCustomerId());//付款用户 ID
        payApiDto.setAmount(String.format("%.0f", orderLogPay.getPayAmt().multiply(new BigDecimal(100))));//支付金额(单位分)--订单实付金额
        payApiDto.setGoodsTag("");//订单优惠标记
        payApiDto.setPlatformName("31");//平台名称
        payApiDto.setHasSubsequentSplit("");//是否有后续分账，1-否(默认)，2-是
        payApiDto.setNoticeURL("");//后台通知地址
        payApiDto.setRemark("");//备注
        payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识

        //设置商品名称：使用订单中商品信息list的第一条数据的商品名称
        JSONArray jsonArray = JSONArray.parseArray(orderLogPay.getGoodInfoList());
        if(jsonArray.size()==0){
            return R.failed("订单中的商品信息不全！");
        }
        GoodInfo goodInfo = ConvertUtils.convertData((JSONObject) jsonArray.get(0),GoodInfo.class);
        payApiDto.setGoodsName(goodInfo.getGoodName());
		/*payApiDto.setGoodsName("10");*///测试代码

        //设置收款用户信息参数
        ElecAcctQueryReqDto elecAcctQueryReqDto = new ElecAcctQueryReqDto();
        elecAcctQueryReqDto.setBlngSrcTp("M");
        elecAcctQueryReqDto.setBlngSrcId(orderLogPay.getMerchantId());
        elecAcctQueryReqDto.setGalleryId(orderLogPay.getGalleryId());
        R res = accountServiceFeign.queryElecAcct(elecAcctQueryReqDto);
        if(res.isFail()){
            return res;
        }
        ElecAcctQueryRespDto elecAcctQueryRespDto = ConvertUtils.convertData(res.getData(),ElecAcctQueryRespDto.class);
        payApiDto.setPayeeUserID(elecAcctQueryRespDto.getBlngSrcId());//收款用户 ID
        payApiDto.setPayeeAccountNumber(elecAcctQueryRespDto.getOutAcctNo());//收款用户账号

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
            payApiDto.setSubOpenID(reqContentDto.getOpenId());//用户 ID：微信：openid、支付宝：buyer_user_id、（PayWay=50/51 必填）
            payApiDto.setInstallmentType("");//分期控制标识：10-不指定分期、20-指定分期、PayType=32、33，PayWay=45-H5 支付时必填
            payApiDto.setFeeMode("");//手续费收取模式，10-商户贴息，20-持卡人付息，InstallmentType=20 时必填
            payApiDto.setBankAccountNumber("");//支付类型为 33、分期控制标识为 20- 指定分期必填(支付宝分期不需要填)
            payApiDto.setNumberOfInstallments("");//分期期数
            payApiDto.setSplitItemsList(new ArrayList<>());//分账结算域

            //跳转前来源: 10=App、20=H5、30=公众号、40=小程序
            //支付方式:45=H5支付（PayType=30、31、32、33）、46=APP支付（PayType=30、31、 32、33）、47=手机迷你付（PayType=33）、
            //       48=手机Pay（PayType=34、35）、50=JSAPI(PayType=31、32）、51=小程序支付（PayType=31）
            if(orderLogPay.getBizChannel().equals("00")){
                payApiDto.setRedirectSource("10");
                payApiDto.setPayWay("46");
            }else if(orderLogPay.getBizChannel().equals("01") || orderLogPay.getBizChannel().equals("03")){
                payApiDto.setRedirectSource("40");
                payApiDto.setPayWay("51");
            }else {
                payApiDto.setRedirectSource("20");
                payApiDto.setPayWay("45");
            }

            //用户ip，使用订单中IP及其他设备信息里的IP地址
            /*if(orderLogPay.getDevcInfo()==null || orderLogPay.getDevcInfo().equals("")){
                return R.failed("订单中的IP及其他设备信息不全！");
            }
            DevcInfo devcInfo = ConvertUtils.convertData(JSONObject.parseObject(orderLogPay.getDevcInfo()),DevcInfo.class);
            if(devcInfo.getIp()==null || devcInfo.getIp().equals("")){
                return R.failed("订单中的IP地址信息不全！");
            }
            payApiDto.setClientIP(devcInfo.getIp());*/
			// TODO: 2021/12/12
			payApiDto.setClientIP("www.test123.com");//用户ip测试数据

            //设置AppId，直接查询本地数据
			// TODO: 2021/12/12
            payApiDto.setSubAppID("1111111111");//AppID(商户进件录入)微信必填PayType=31、支付宝选填（支付宝直连必填）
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
        r = cpcnServiceFeign.payApi(payApiDto);

		//更新通道订单表
		GalleryLogUpdateReqDto galleryLogUpdateReqDto = new GalleryLogUpdateReqDto();
		galleryLogUpdateReqDto.setGalleryOrderId(payApiDto.getTxSN());
		if(r.isFail()){
			galleryLogUpdateReqDto.setTrxStatus("4");//支付失败
		}
		woopayOrderFeign.galleryLogUpdate(galleryLogUpdateReqDto);
        return r;
    }

    //去订单中心新增支付订单流水信息
    private String saveGalleryInfo(PayApiDto payApiDto, PayOrderQueryInfoRespDto orderLogPay) {
        GalleryCreateReqDto galleryCreateReqDto = new GalleryCreateReqDto();
        galleryCreateReqDto.setOrderId(orderLogPay.getOrderId());//订单号
        galleryCreateReqDto.setOrderType("00");//订单类别
        galleryCreateReqDto.setPyerNo(orderLogPay.getCustomerId());//付款方编号
        galleryCreateReqDto.setPyerName(orderLogPay.getCustomerName());//付款方名称
        galleryCreateReqDto.setPyerId(orderLogPay.getCustomerId());//付款方账号
        galleryCreateReqDto.setPyeeNo(orderLogPay.getMerchantId());//收款方编号
        galleryCreateReqDto.setPyeeId(payApiDto.getPayeeAccountNumber());//收款方账号
        galleryCreateReqDto.setPyeeName(orderLogPay.getMerchantName());//收款方名称
        galleryCreateReqDto.setAmt(orderLogPay.getPayAmt());//交易金额
        R result = woopayOrderFeign.galleryCreate(galleryCreateReqDto);
        if(result.isFail()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		GalleryCreateRespDto galleryCreateRespDto = ConvertUtils.convertData(result.getData(), GalleryCreateRespDto.class);
		return galleryCreateRespDto.getGalleryOrderId();

    }


}
