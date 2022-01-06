package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.QueryRefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.QueryRefundOrderRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Description 退款订单查询
 * @Author : zyf
 * @Date : 2021/11/25 10:10
 * @Version : 1.0
 */
@Slf4j
@Service("queryRefundOrderService")
public class QueryRefundOrderServiceImpl extends AbstractCommonReqService<QueryRefundOrderReqDto> {


	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryRefundOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryRefundOrderReqDto reqContentDto, Map<String, Object> context) {

		// 组装退款订单查询请求参数
		OrderRefundQueryReqDto orderRefundQueryReqDto = new OrderRefundQueryReqDto();
		//当平台订单号不为空时，优先按照平台订单号进行查询
		if(StringUtils.isNotEmpty(reqContentDto.getRfndOrdId())){
			orderRefundQueryReqDto.setRefundId(reqContentDto.getRfndOrdId());
		}else{
			orderRefundQueryReqDto.setOutRefundId(reqContentDto.getOutRfndOrdId());
		}

		// 调用查询退款预下单流水接口
		R result = woopayOrderFeign.queryOrderRefund(orderRefundQueryReqDto);
		log.info("查询退款预下单流水，回执：{}", JSONUtil.toJsonStr(result));

		QueryRefundOrderRespDto queryRefundOrderRespDto = new QueryRefundOrderRespDto();
		if(result.getCode() != CommonConstants.SUCCESS){
			queryRefundOrderRespDto.setResult("F");
			queryRefundOrderRespDto.setResultMsg(result.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(queryRefundOrderRespDto));
		}

		// 处理回执数据，封装应答
		return buildBackResponse(result, reqContentDto);
	}

	/**
	 * 解析回执，封装应答
	 * @param result
	 * @return
	 */
	private ApiRespDto buildBackResponse(R result, QueryRefundOrderReqDto reqContentDto){
		// 解析回执明细数据
		OrderRefundQueryRespDto orderRefundQueryRespDto = ConvertUtils.convertData(result.getData(), OrderRefundQueryRespDto.class);
		List<OrderRefundQueryRespDto.RefundDetail> refundDetails = orderRefundQueryRespDto.getRfndDetailList();
		if(refundDetails.isEmpty()){
			return ApiRespDto.fail(result.getCode()+"", result.getMsg());
		}
		// 处理回执数据，封装应答
		QueryRefundOrderRespDto outRefundOrderRespDto = BeanUtils.copyProperties(orderRefundQueryRespDto, QueryRefundOrderRespDto.class);
		outRefundOrderRespDto.setOutRfndOrdId(orderRefundQueryRespDto.getOutRefundId());
		outRefundOrderRespDto.setRfndOrdId(orderRefundQueryRespDto.getRefundId());
		outRefundOrderRespDto.setCustomerRefundedAmt(String.valueOf(orderRefundQueryRespDto.getOrderShRefundAmt()));
		outRefundOrderRespDto.setCustomerPayAmt(String.valueOf(orderRefundQueryRespDto.getOrderShRefundAmt()));
		outRefundOrderRespDto.setOrderStatus(orderRefundQueryRespDto.getRefundStatus());
		if(null != orderRefundQueryRespDto.getRefundTime()){
			outRefundOrderRespDto.setFinishedTime(orderRefundQueryRespDto.getRefundTime());
			outRefundOrderRespDto.setBillDate(orderRefundQueryRespDto.getRefundTime().substring(0,8));
		}
		if(null != orderRefundQueryRespDto.getMchRefundAmt()){
			outRefundOrderRespDto.setApplyAmt(orderRefundQueryRespDto.getMchRefundAmt().toString());
			outRefundOrderRespDto.setRefundedAmt(orderRefundQueryRespDto.getMchRefundAmt().toString());
		}
		// 返回应答
		outRefundOrderRespDto.setResult("S");
		outRefundOrderRespDto.setResultMsg("查询成功");
		return ApiRespDto.success(ResponseDto.successResp(outRefundOrderRespDto));
	}
}