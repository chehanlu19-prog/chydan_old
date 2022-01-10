package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.exchange.dto.OrderAdjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.order.dto.req.AdjustCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.AdjustDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description 订单调整
 * @Author : zyf
 * @Date : 2021/11/26 17:20
 * @Version : 1.0
 */
@Slf4j
@Service("orderAdjustService")
public class OrderAdjustServiceImpl extends AbstractCommonReqService<OrderAdjustReqDto> {

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Override
	public void bizValidate(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {
		OrderAdjustRespDto orderAdjustRespDto = new OrderAdjustRespDto();
		//校验支付订单信息
		R result= validateOrderInfo(reqContentDto);
		if(result.isFail()){
			orderAdjustRespDto.setResult("F");
			orderAdjustRespDto.setResultMsg(result.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));
		}
		PayOrderQueryInfoRespDto orderLogPayDto = (PayOrderQueryInfoRespDto)result.getData();
		//校验订单调整信息
		List<OrderAdjustDto> orderAdjustList = reqContentDto.getAdjustList();
		for(OrderAdjustDto adjustDto : orderAdjustList){
			//校验订单调整信息
			R res = validateAdjust(adjustDto,orderLogPayDto);
			if(res.isFail()){
				orderAdjustRespDto.setResult("F");
				orderAdjustRespDto.setResultMsg(res.getMsg());
				return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));
			}
		}

		//去订单中心记录订单调整信息
		AdjustCreateReqDto reqDto = new AdjustCreateReqDto();
		List<AdjustDto> list = new ArrayList<>();
		for(OrderAdjustDto orderAdjustDto : reqContentDto.getAdjustList()){
			AdjustDto adjustDto = new AdjustDto();
			adjustDto.setAdjustSource("00");//调整流水源-00营销活动
			adjustDto.setAdjustMktId(orderAdjustDto.getAdjustMktId());
			adjustDto.setAdjustAmt(new BigDecimal(orderAdjustDto.getAdjustAmt()));
			adjustDto.setOutAcctNo(orderAdjustDto.getOutAcctNo());
			adjustDto.setAdjustDrctn("0");//调整方向：0-减
			list.add(adjustDto);
		}
		reqDto.setOrderId(reqContentDto.getOrderId());
		reqDto.setAdjustList(list);
		R r = woopayOrderFeign.adjustCreate(reqDto);
		//生成返回信息
		if(r.isFail()){
			orderAdjustRespDto.setResult("F");
			orderAdjustRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));
		}
		orderAdjustRespDto.setResult("S");
		orderAdjustRespDto.setResultMsg("已调整");
		return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));

	}


	/**
	 * 校验支付订单信息
	 */
	private R validateOrderInfo(OrderAdjustReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.info("请求订单服务查询支付订单信息：【平台订单号{}】", reqContentDto.getOrderId());
		//查询表中的订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		log.info("订单服务查询结果：【{}】", r);
		if(r.isFail()){
			return r;
		}
		PayOrderQueryInfoRespDto orderLogPayRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		if(!orderLogPayRespDto.getOrderStatus().equals("1")){
			return R.failed("该订单为非可调整状态");
		}
		log.info("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPayRespDto));
		return R.ok(orderLogPayRespDto);
	}

	/**
	 * 校验订单调整信息
	 */
	private R validateAdjust(OrderAdjustDto adjustDto,PayOrderQueryInfoRespDto orderLogPay) {
		//去账户中心查询营销账簿信息
		R<ElecBookPo> r = accountServiceFeign.findOne(adjustDto.getOutAcctNo(), AcctBookTypeEnum.MKT_BOOK.getCode(), SecurityConstants.FROM_IN);
		log.info("账户中心查询结果：【{}】", r);
		if(r.isFail()){
			return r;
		}
		return R.ok(r);
	}

}
