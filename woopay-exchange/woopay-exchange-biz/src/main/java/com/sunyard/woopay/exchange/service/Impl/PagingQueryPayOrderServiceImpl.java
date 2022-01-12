package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.dto.PagingOrderRepayInfoDto;
import com.sunyard.woopay.exchange.dto.PagingQueryPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.PagingQueryPayOrderRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.QueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRepayInfoDto;
import com.sunyard.woopay.service.order.dto.resp.QueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description 支付订单分页查询
 * @Author : zyf
 * @Date : 2021/12/01 17:20
 * @Version : 1.0
 */
@Slf4j
@Service("pagingQueryPayOrderService")
public class PagingQueryPayOrderServiceImpl extends AbstractCommonReqService<PagingQueryPayOrderReqDto> {


	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, PagingQueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, PagingQueryPayOrderReqDto reqContentDto, Map<String, Object> context) {

		PagingQueryPayOrderRespDto pagingRespDto = new PagingQueryPayOrderRespDto();
		QueryReqDto reqDto = new QueryReqDto();
		DecimalFormat df = new DecimalFormat("#0.00");
		BeanUtils.copyProperties(reqContentDto,reqDto);
		reqDto.setCustomerId(reqContentDto.getUserId());
		R r = woopayOrderFeign.custOrderListQuery(reqDto);
		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(r));
		if(r.isFail()){
			pagingRespDto.setResult("F");
			pagingRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(pagingRespDto));
		}
		//组装支付订单查询返回信息
		QueryRespDto queryRespDto =ConvertUtils.convertData(r.getData(),QueryRespDto.class);
		if(queryRespDto.getOrderInfoList().size()<=0){
			pagingRespDto.setResult("F");
			pagingRespDto.setResultMsg("查询结果为空");
			return ApiRespDto.success(ResponseDto.successResp(pagingRespDto));
		}

		List<PagingOrderRepayInfoDto> pagingOrderRepayInfoDtoList = new ArrayList<PagingOrderRepayInfoDto>();
		for(OrderRepayInfoDto orderRepayInfoDto : queryRespDto.getOrderInfoList()){
			PagingOrderRepayInfoDto pagingOrderRepayInfoDto = new PagingOrderRepayInfoDto();
			BeanUtils.copyProperties(orderRepayInfoDto,pagingOrderRepayInfoDto);
			pagingOrderRepayInfoDto.setPayAmt(df.format(orderRepayInfoDto.getPayAmt()));
			pagingOrderRepayInfoDto.setPaySumAmt(df.format(orderRepayInfoDto.getPaySumAmt()));
			if(orderRepayInfoDto.getRepayPlanList() != null){
				pagingOrderRepayInfoDto.setRepayPlanList(orderRepayInfoDto.getRepayPlanList());
			}
			pagingOrderRepayInfoDtoList.add(pagingOrderRepayInfoDto);
		}
		pagingRespDto.setOrderInfoList(pagingOrderRepayInfoDtoList);
		return ApiRespDto.success(ResponseDto.successResp(pagingRespDto));
	}



}
