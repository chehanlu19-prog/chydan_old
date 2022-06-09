package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.RepayStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
/**
 * @Description 支付订单查询
 * @Author : zyf
 * @Date : 2021/11/23 18:06
 * @Version : 1.0
 */
@Slf4j
@Service("queryPayOrderService")
public class QueryPayOrderServiceImpl extends AbstractCommonReqService<QueryPayOrderReqDto> {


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
		//组装支付订单查询返回信息
		if(null == pageQueryPayOrderRespDto(orderLogPay)){
			queryPayOrderRespDto.setResult("F");
			queryPayOrderRespDto.setResultMsg("查询还款计划失败");
			return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
		}
		queryPayOrderRespDto = pageQueryPayOrderRespDto(orderLogPay);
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
		queryPayOrderRespOrderInfoDto.setOrderPayAmt(String.valueOf(orderLogPay.getPayAmt()));//订单应付金额
		// 订单用户应付总金额
		queryPayOrderRespOrderInfoDto.setPayableAmount(String.valueOf(orderLogPay.getOrderSumAmt().subtract(orderLogPay.getOrderSumAjustAmt())));

		queryPayOrderRespOrderInfoDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		queryPayOrderRespOrderInfoDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		queryPayOrderRespOrderInfoDto.setDisableStg(orderLogPay.getDisableStg());//禁用分期标识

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

		BigDecimal discountAmt = orderLogPay.getOrderSumAjustAmt();
		//如果有还款计划
		if(StringUtils.isNotEmpty(orderLogPay.getIouId())){
			List<QueryPayOrderRespDto.RepayPlanDtoList> repayPlanDtos = queryRepayPlanList(orderLogPay.getOrderId());
			queryPayOrderRespDto.setRepayPlanList(repayPlanDtos);
			// 设置还款营销金额
			BigDecimal repayDiscountAmt = BigDecimal.ZERO;
			for (QueryPayOrderRespDto.RepayPlanDtoList item : repayPlanDtos) {
				if (item != null && RepayStatusEnum.REPAY_SUCCESS.getCode().equals(item.getRepayStatus())) {
					repayDiscountAmt = repayDiscountAmt.add(new BigDecimal(item.getPlanRepayAmt()).subtract(new BigDecimal(item.getActualRepayAmt())));
				}
			}
			discountAmt = discountAmt.add(repayDiscountAmt);
		}
		// 订单调整总金额:首付营销+还款营销
		queryPayOrderRespOrderInfoDto.setDiscountAmount(String.valueOf(discountAmt));
		// 设置订单
		queryPayOrderRespDto.setOrderInfoDto(queryPayOrderRespOrderInfoDto);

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
				if(list.getRepayStatus().equals(RepayStatusEnum.REPAY_SUCCESS.getCode())){
					repayPlanDto.setCustomerRepayAmt(String.valueOf(list.getActualRepayAmt()));
				}
				repayPlanDtos.add(repayPlanDto);
			}
		}
		return repayPlanDtos;
	}

}
