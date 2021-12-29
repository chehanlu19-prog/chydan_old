package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Description 支付订单查询--返回info
 * @Author : hwx
 * @Date : 2021/12/29 11:28
 * @Version : 1.0
 */
@Slf4j
@Service("queryPayOrderInfoService")
public class QueryPayOrderInfoServiceImpl extends AbstractCommonReqService<QueryPayOrderReqDto> {


	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
		QueryPayOrderInfoRespDto queryPayOrderInfoRespDto = new QueryPayOrderInfoRespDto();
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
			queryPayOrderInfoRespDto.setResult("F");
			queryPayOrderInfoRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(queryPayOrderInfoRespDto));
		}
		PayOrderQueryInfoRespDto orderLogPay  = ConvertUtils.convertData(r.getData(),PayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的支付订单信息：【{}】", orderLogPay);
		//组装支付订单查询返回信息
		queryPayOrderInfoRespDto = pageQueryPayOrderInfoRespDto(orderLogPay);
		log.info("组装完成的返回数据：【{}】", queryPayOrderInfoRespDto);
		queryPayOrderInfoRespDto.setResult("S");
		queryPayOrderInfoRespDto.setResultMsg("查询成功");
		return ApiRespDto.success(ResponseDto.successResp(queryPayOrderInfoRespDto));
	}

	/**
	 * 组装支付订单查询返回信息
	 *
	 * @param orderLogPay
	 */
	private QueryPayOrderInfoRespDto pageQueryPayOrderInfoRespDto(PayOrderQueryInfoRespDto orderLogPay) {
		QueryPayOrderInfoRespDto queryPayOrderInfoRespDto = new QueryPayOrderInfoRespDto();
		BeanUtils.copyProperties(orderLogPay,queryPayOrderInfoRespDto);

		//客户信息
		CustomerInfoDto customerInfoDto = new CustomerInfoDto();
		customerInfoDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
		customerInfoDto.setCustomerName(orderLogPay.getCustomerName());//客户名称
		queryPayOrderInfoRespDto.setCustomerInfo(customerInfoDto);

		//订单信息
		QueryPayOrderRespOrderInfoDto queryPayOrderRespOrderInfoDto = new QueryPayOrderRespOrderInfoDto();
		queryPayOrderRespOrderInfoDto.setSubject(orderLogPay.getSubject());//订单标题
		queryPayOrderRespOrderInfoDto.setSumAmt(String.valueOf(orderLogPay.getOrderSumAmt()));//订单总金额
		queryPayOrderRespOrderInfoDto.setOrderPayAmt(String.valueOf(orderLogPay.getPayAmt()));//订单应付金额
		queryPayOrderRespOrderInfoDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		queryPayOrderRespOrderInfoDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		queryPayOrderRespOrderInfoDto.setDisableStg(orderLogPay.getDisableStg());//禁用分期标识
		queryPayOrderInfoRespDto.setOrderInfo(queryPayOrderRespOrderInfoDto);

		//场景信息
		ScenesInfoDto scenesInfoDto = new ScenesInfoDto();
		scenesInfoDto.setStoreId(orderLogPay.getStoreId());//门店编号
		scenesInfoDto.setStoreName(orderLogPay.getStoreName());//门店名称
		queryPayOrderInfoRespDto.setScenesInfo(scenesInfoDto);

		//分期信息
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
			List<StageInfoDto> stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), StageInfoDto.class);
			queryPayOrderInfoRespDto.setStageInfo(stageInfoDtos);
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
			queryPayOrderInfoRespDto.setDevcInfo(devcInfo);
		}


		//goodInfoList
		if(orderLogPay.getGoodInfoList()!=null && orderLogPay.getGoodInfoList()!=""){
			List<GoodInfo> goodInfoList = JSONUtil.toList(orderLogPay.getGoodInfoList(), GoodInfo.class);
			queryPayOrderInfoRespDto.setGoodInfoList(goodInfoList);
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
			queryPayOrderInfoRespDto.setMerchantRemark(merchantRemark);
		}


		return queryPayOrderInfoRespDto;
	}

}
