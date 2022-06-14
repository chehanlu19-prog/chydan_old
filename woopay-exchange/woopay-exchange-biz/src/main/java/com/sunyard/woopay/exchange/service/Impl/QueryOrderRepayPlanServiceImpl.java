package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanCreateReqDto;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.LoanNotifyRespDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.GalleryLogQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description 根据订单号主动查询该笔订单支付结果信息
 * @Author : ali.lv
 * @Date : 2022/01/22 18:06
 * @Version : 1.0
 */
@Slf4j
@Service("queryOrderRepayPlanService")
public class QueryOrderRepayPlanServiceImpl extends AbstractCommonReqService<QueryPayOrderReqDto> {


	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
		QueryPayOrderRespDto queryPayOrderRespDto = new QueryPayOrderRespDto();
		PayOrderQueryInfoRespDto payOrderResultResp = null;
		//查询支付订单信息
		log.info("请求订单服务查询支付订单信息：【请求源编号：{},外部订单号{},平台订单号{}】", request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
		//查询表中的订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		//当平台订单号不为空时，优先按照平台订单号进行查询
		if(StringUtils.isNotEmpty(reqContentDto.getOrderId())){
			payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		}else{
			payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		}
		R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(r.isFail()){
			queryPayOrderRespDto.setResult("F");
			queryPayOrderRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
		}
		PayOrderQueryInfoRespDto orderLogPay  = ConvertUtils.convertData(r.getData(),PayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的支付订单信息：【{}】", orderLogPay);

		//如果当前订单查询结果为支付中，则去调中金查询接口
		if(OrderStatusEnum.PAYING.getCode().equals(orderLogPay.getOrderStatus())){
			R queryPayResult = woopayOrderFeign.queryPayResult(orderLogPay.getOrderId());
			payOrderResultResp  = ConvertUtils.convertData(queryPayResult.getData(),PayOrderQueryInfoRespDto.class);
			log.info("当订单为支付中，主动查询订单支付结果：【{}】"+payOrderResultResp);
			if(queryPayResult.isFail() && null == payOrderResultResp){
				queryPayOrderRespDto.setResult("F");
				queryPayOrderRespDto.setResultMsg("查询当前订单支付结果失败【{}】"+r.getMsg());
				return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
			}
			if(OrderStatusEnum.PAYING.getCode().equals(payOrderResultResp.getOrderStatus())){
				queryPayOrderRespDto.setResult("S");
				queryPayOrderRespDto.setResultMsg("支付结果处理中请稍后再查");
				return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
			}
		}
		if(null == payOrderResultResp){
			queryPayOrderRespDto = pageQueryPayOrderRespDto(orderLogPay);
		}else{
			queryPayOrderRespDto = pageQueryPayOrderRespDto(payOrderResultResp);
		}
		queryPayOrderRespDto.setResult("S");
		queryPayOrderRespDto.setResultMsg("查询成功");
		log.info("支付订单信息{}"+queryPayOrderRespDto);
		return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
	}

	/**
	 * 组装支付订单查询返回信息
	 *
	 * @param orderLogPay
	 */
	private QueryPayOrderRespDto pageQueryPayOrderRespDto(PayOrderQueryInfoRespDto orderLogPay) {
		QueryPayOrderRespDto queryPayOrderRespDto = new QueryPayOrderRespDto();

		BeanUtils.copyProperties(orderLogPay,queryPayOrderRespDto);

		//客户信息
		CustomerInfoDto customerInfoDto = new CustomerInfoDto();
		customerInfoDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
		customerInfoDto.setCustomerName(orderLogPay.getCustomerName());//客户名称
		queryPayOrderRespDto.setCustomerInfoDto(customerInfoDto);

		//订单信息
		QueryPayOrderRespOrderInfoDto queryPayOrderRespOrderInfoDto = new QueryPayOrderRespOrderInfoDto();
		queryPayOrderRespOrderInfoDto.setSubject(orderLogPay.getSubject());//订单标题
		queryPayOrderRespOrderInfoDto.setSumAmt(String.valueOf(orderLogPay.getOrderSumAmt()));//订单总金额
		// 订单首付金额
		queryPayOrderRespOrderInfoDto.setOrderPayAmt(String.valueOf(orderLogPay.getPayAmt()));
		// 订单用户应付总金额
		queryPayOrderRespOrderInfoDto.setPayableAmount(String.valueOf(orderLogPay.getOrderSumAmt().subtract(orderLogPay.getOrderSumAjustAmt())));
		// 订单调整总金额
		queryPayOrderRespOrderInfoDto.setDiscountAmount(String.valueOf(orderLogPay.getOrderSumAjustAmt()));
		queryPayOrderRespOrderInfoDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		queryPayOrderRespOrderInfoDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		queryPayOrderRespOrderInfoDto.setDisableStg(orderLogPay.getDisableStg());//禁用分期标识
		queryPayOrderRespDto.setOrderInfoDto(queryPayOrderRespOrderInfoDto);

		//场景信息
		ScenesInfoDto scenesInfoDto = new ScenesInfoDto();
		scenesInfoDto.setStoreId(orderLogPay.getStoreId());//门店编号
		scenesInfoDto.setStoreName(orderLogPay.getStoreName());//门店名称
		queryPayOrderRespDto.setScenesInfoDto(scenesInfoDto);

		//分期信息
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
			List<StageInfoDto> stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), StageInfoDto.class);
			queryPayOrderRespDto.setStageInfoDtos(stageInfoDtos);
		}

		//devcInfo
		if(orderLogPay.getDevcInfo()!=null && orderLogPay.getDevcInfo()!=""){
			String devcInfoStr = StringEscapeUtils.unescapeJava(orderLogPay.getDevcInfo());
			if (devcInfoStr.startsWith("\"")) {
				devcInfoStr = devcInfoStr.substring(1, devcInfoStr.length());
			}
			if (devcInfoStr.endsWith("\"")) {
				devcInfoStr = devcInfoStr.substring(0, devcInfoStr.length() - 1);
			}
			DevcInfo devcInfo = ConvertUtils.convertData(JSONObject.parseObject(devcInfoStr),DevcInfo.class);
			queryPayOrderRespDto.setDevcInfo(devcInfo);
		}

		//goodInfoList
		if(orderLogPay.getGoodInfoList()!=null && orderLogPay.getGoodInfoList()!=""){
			List<GoodInfo> goodInfoList = JSONUtil.toList(orderLogPay.getGoodInfoList(), GoodInfo.class);
			queryPayOrderRespDto.setGoodInfoList(goodInfoList);
		}

		//merchantRemark
		if(orderLogPay.getMerchantRemark()!=null && orderLogPay.getMerchantRemark()!=""){
			String merchantRemarkStr = StringEscapeUtils.unescapeJava(orderLogPay.getMerchantRemark());
			if (merchantRemarkStr.startsWith("\"")) {
				merchantRemarkStr = merchantRemarkStr.substring(1, merchantRemarkStr.length());
			}
			if (merchantRemarkStr.endsWith("\"")) {
				merchantRemarkStr = merchantRemarkStr.substring(0, merchantRemarkStr.length() - 1);
			}
			MerchantRemarkDto merchantRemark = ConvertUtils.convertData(JSONObject.parseObject(merchantRemarkStr),MerchantRemarkDto.class);
			queryPayOrderRespDto.setMerchantRemark(merchantRemark);
		}

		//如果无还款计划
		if(StringUtils.isEmpty(orderLogPay.getIouId())){
			//如果该订单为支付成功的分期订单且还未生成还款计划，则调借据及还款计划生成
			boolean successFlag = orderLogPay.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode()) ? true:false;
			if(successFlag && BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())){
				RepaymentPlanCreateReqDto repayReqDto = loanNotifyReqDto(orderLogPay);
				log.info("支付结果查询生成借据还款计划及额度扣除服务入参：{}",repayReqDto);
				R result = intoFeign.planCreat(repayReqDto, SecurityConstants.FROM_IN);
				if(result.isFail() || null == result.getData()){
					throw new OrderPayDealException(OrderPayDealError.REPAY_PLAN_CREATE_ERROR);
				}
				LoanNotifyRespDto loanNotifyRespDto = ConvertUtils.convertData(result.getData(),LoanNotifyRespDto.class);
				//因为支付结果查询的时候未生成借据及还款计划的时候，会去生成借据及还款计划，所以这边要判断是否已经生成
				if("20001".equals(loanNotifyRespDto.getResultCode())){
					log.info("该订单已经生成借据及还款计划还款");
				}else{
					//更新订单表借据信息
					PayOrderUpdateReqDto creditOrdPay = new PayOrderUpdateReqDto();
					//更新订单表额度冻结状态 //00 额度冻结、01 取消冻结、02 额度扣除
					creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.DEDUCT.getCode());
					creditOrdPay.setIouId(loanNotifyRespDto.getIouId());
					creditOrdPay.setIouSumAmt(orderLogPay.getFunderPayAmt());
					//1 全额无借据、2 未生成、3 已生成
					creditOrdPay.setIouCreateStatus("3");
					//更新订单表的额度变更状态
					creditOrdPay.setOrderId(orderLogPay.getOrderId());
					R payOrderResult = woopayOrderFeign.updateById(creditOrdPay);
					if(payOrderResult.isFail()){
						log.error("更新订单流水入参失败");
						throw new OrderPayDealException(OrderPayDealError.ORDER_UPDATE_ERROR);
					}
				}
			}
		}
		List<QueryPayOrderRespDto.RepayPlanDtoList> repayPlanDtos = queryRepayPlanList(orderLogPay.getOrderId());
		queryPayOrderRespDto.setRepayPlanList(repayPlanDtos);

		return queryPayOrderRespDto;
	}

	/**
	 * 查询还款计划
	 * @param orderId
	 * @return
	 */
	public List<QueryPayOrderRespDto.RepayPlanDtoList> queryRepayPlanList(String orderId){
		List<QueryPayOrderRespDto.RepayPlanDtoList> repayPlanDtos = new ArrayList<>();
		//根据订单号查询还款计划
		RepaymentPlanReqDto reqDto1 = new RepaymentPlanReqDto();
		reqDto1.setOrderId(orderId);
		ResponseDto result = intoFeign.repaymentPlanQueryInner(reqDto1);
		if (result.isFail()) {
			log.info("查询还款计划失败");
			return null;
		}
		PaymentPlanRespDto respDtos = ConvertUtils.convertData(result.getBizContent(), PaymentPlanRespDto.class);
		List<RepayPlanListRespDto> repayList = respDtos.getRepayPlanList();
		log.info("还款计划{}"+repayList);
		//还款计划列表
		if(null != repayList && repayList.size() > 0){
			for(RepayPlanListRespDto list:repayList){
				QueryPayOrderRespDto.RepayPlanDtoList repayPlanDto = new QueryPayOrderRespDto.RepayPlanDtoList();
				BeanUtils.copyProperties(list,repayPlanDto);
				repayPlanDto.setPlanRepayAmt(list.getPlanRepayAmt().toString());
				if(null != list.getOverdueAmt()){
					repayPlanDto.setOverdueAmt(list.getOverdueAmt().toString());
				}
				if(null != list.getActualRepayAmt()){
					repayPlanDto.setActualRepayAmt(list.getActualRepayAmt().toString());
				}
				repayPlanDto.setPlanRepayDate(list.getPlanRepayDate());
				repayPlanDto.setActualRepayDate(list.getActualRepayDate());
				repayPlanDtos.add(repayPlanDto);
			}
		}
		return repayPlanDtos;
	}

	public RepaymentPlanCreateReqDto loanNotifyReqDto(PayOrderQueryInfoRespDto orderLogPay){
		//生成还款计划
		RepaymentPlanCreateReqDto repayReqDto = new RepaymentPlanCreateReqDto();
		//查询通道流水信息-查询原通道流水号
		GalleryLogQueryReqDto reqDto = new GalleryLogQueryReqDto();
		reqDto.setOrderId(orderLogPay.getOrderId());
		R result= woopayOrderFeign.galleryLogQuery(reqDto);
		if(result.isFail()){
			throw new OrderPayDealException("F","查询原通道流水号失败!");
		}
		GalleryQueryListRespDto galleryrespDto =ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
		List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
		for(GalleryQueryRespDto respDto:list){
			if(respDto.getOrderId().equals(orderLogPay.getOrderId())){
				repayReqDto.setGalleryOrderId(respDto.getGalleryOrderId());
			}
		}
		BeanUtils.copyProperties(orderLogPay,repayReqDto);
		repayReqDto.setBorrowDate(orderLogPay.getCreatedTime().substring(0,8));
		repayReqDto.setLoanAmt(orderLogPay.getFunderPayAmt().toString());
		JSONUtil.toJsonStr(orderLogPay.getStageInfo());
		//分期信息
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
			List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			repayReqDto.setRepayList(stageInfoDtos);
		}
		return repayReqDto;
	}
}
