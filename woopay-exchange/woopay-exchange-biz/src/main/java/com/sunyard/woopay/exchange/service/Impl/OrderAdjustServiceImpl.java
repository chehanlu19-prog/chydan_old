package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.exchange.dto.OrderAdjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.AdjustCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
	private AcctInfoElecBookMapper acctInfoElecBookMapper;

	@Override
	public void bizValidate(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {
		//校验支付订单信息
		OrderLogPay orderLogPay = validateOrderInfo(reqContentDto);
		//校验订单调整信息
		AcctInfoElecBook acctInfoElecBook = new AcctInfoElecBook();
		List<OrderAdjustDto> orderAdjustList = reqContentDto.getAdjustList();
		for(OrderAdjustDto orderAdjustDto : orderAdjustList){
			//营销活动时，校验订单调整信息
			if(orderAdjustDto.getAdjustSource() == "00"){
				validateAdjust(orderAdjustDto,orderLogPay);
			}
			//逾期违约金校验出账账簿号为客户编号
			if(orderAdjustDto.getAdjustSource() == "00"){
				if(orderAdjustDto.getOutAcctNo() != orderLogPay.getCustomerId()){
					throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_NO_ERROR);
				}
			}
		}

		//去订单中心记录订单调整信息
		AdjustCreateReqDto reqDto = new AdjustCreateReqDto();
		BeanUtils.copyProperties(reqContentDto,reqDto);
		R r = woopayOrderFeign.adjustCreate(reqDto);
		//生成返回信息
		OrderAdjustRespDto orderAdjustRespDto = new OrderAdjustRespDto();
		if(r.getCode() == 0){
			orderAdjustRespDto.setResult("S");
			orderAdjustRespDto.setResultMsg("成功下单");
			return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));
		}else {
			return ApiRespDto.fail(ResponseDto.failureResp("F",r.getData().toString()));
		}

	}


	/**
	 * 校验支付订单信息
	 */
	private OrderLogPay validateOrderInfo(OrderAdjustReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.debug("请求订单服务查询支付订单信息：【平台订单号{}】", reqContentDto.getOrderId());
		//查询表中的订单信息
		OrderLogPay orderLogPay = null;
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		if(r == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}else if(r.getCode() != 1){
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
		}else{
			orderLogPay = ConvertUtils.convertData(r.getData(), OrderLogPay.class);
		}
		if(orderLogPay.getOrderStatus() != "00"){
			throw new OrderPayDealException(OrderPayDealError.ORDER_STATUS_ERROR);
		}
		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPay));
		return orderLogPay;
	}

	/**
	 * 校验订单调整信息
	 */
	private void validateAdjust(OrderAdjustDto orderAdjustDto,OrderLogPay orderLogPay) {
		//去账户中心查询营销账簿信息
		AcctInfoElecBook acctInfoElecBook = acctInfoElecBookMapper.selectById(orderAdjustDto.getOutAcctNo());
		if(acctInfoElecBook == null){
			//账簿信息不存在
			throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_NO_ERROR);
		}
		if(acctInfoElecBook.getBookType() != "03"){
			//该出账账簿不是营销账簿
			throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_TYPE_ERROR);
		}
		if(acctInfoElecBook.getStatus() != "00"){
			//营销账簿状态非正常
			throw new OrderPayDealException(OrderPayDealError.ACCT_NO_STATUS_ERROR);
		}
		if(acctInfoElecBook.getAcctNo() != orderLogPay.getMerchantId() && acctInfoElecBook.getAcctNo() != ""){
			//该营销账簿既不属于该笔订单的商户，也不属于平台营销户（平台营销账簿取值未写）
			// TODO: 2021/12/3
			throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_NO_ERROR);
		}
	}

}
