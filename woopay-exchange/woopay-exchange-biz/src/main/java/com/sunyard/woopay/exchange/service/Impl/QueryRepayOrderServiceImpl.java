package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.QueryRepayOrderInfoRespDto;
import com.sunyard.woopay.exchange.dto.QueryRepayOrderReqDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.RePayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.Map;

/**
 * @Description 还款订单查询
 * @Author : zyf
 * @Date : 2021/12/02 19:44
 * @Version : 1.0
 */
@Slf4j
@Service("queryRepayOrderService")
public class QueryRepayOrderServiceImpl extends AbstractCommonReqService<QueryRepayOrderReqDto> {

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryRepayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryRepayOrderReqDto reqContentDto, Map<String, Object> context) {
		QueryRepayOrderInfoRespDto queryRepayOrderInfoRespDto = new QueryRepayOrderInfoRespDto();
		//查询支付订单信息
		log.info("请求订单服务查询支付订单信息：【请求源编号：{},外部订单号{},平台订单号{}】", request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
		//查询表中的订单信息
		PayOrderQueryReqDto PayOrderQueryReqDto = new PayOrderQueryReqDto();
		//当平台订单号不为空时，优先按照平台订单号进行查询
		if(StringUtils.isNotEmpty(reqContentDto.getOrderId())){
			PayOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		}else{
			PayOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		}
		R r = woopayOrderFeign.rePayOrderQueryInfo(PayOrderQueryReqDto);
		if(r.isFail()){
			queryRepayOrderInfoRespDto.setResult("F");
			queryRepayOrderInfoRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(queryRepayOrderInfoRespDto));
		}
		RePayOrderQueryInfoRespDto orderLogPay  = ConvertUtils.convertData(r.getData(),RePayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的还款订单信息：【{}】", orderLogPay);
		BeanUtils.copyProperties(orderLogPay,queryRepayOrderInfoRespDto);
		queryRepayOrderInfoRespDto.setOrderPayAmt(String.valueOf(orderLogPay.getPayAmt()));
		queryRepayOrderInfoRespDto.setOrderMktAmt(String.valueOf(orderLogPay.getOrderPayAjustAmt()));
		if(null !=orderLogPay.getOrderSumAmt()){
			queryRepayOrderInfoRespDto.setSumAmt(orderLogPay.getOrderSumAmt().toString());
		}
		log.info("组装完成的返回数据：【{}】", queryRepayOrderInfoRespDto);
		queryRepayOrderInfoRespDto.setResult("S");
		queryRepayOrderInfoRespDto.setResultMsg("查询成功");
		return ApiRespDto.success(ResponseDto.successResp(queryRepayOrderInfoRespDto));
	}
}
