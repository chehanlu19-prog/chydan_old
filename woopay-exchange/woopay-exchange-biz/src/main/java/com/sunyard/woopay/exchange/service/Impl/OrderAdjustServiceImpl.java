package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.OrderLogAdjustMapper;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
	private OrderLogPayMapper orderLogPayMapper;

	@Autowired(required = false)
	private OrderLogAdjustMapper orderLogAdjustMapper;

	@Autowired(required = false)
	private AcctInfoElecBookMapper acctInfoElecBookMapper;

	@Override
	public void bizValidate(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {
		//校验支付订单信息
		OrderLogPay orderLogPay = validateOrderInfo(reqContentDto);
		//营销活动时，校验订单调整信息
		AcctInfoElecBook acctInfoElecBook = new AcctInfoElecBook();
		if(reqContentDto.getAdjustSource() == "00"){
			acctInfoElecBook = validateAdjust(reqContentDto);
		}
		//去订单中心记录订单调整信息
		saveAdjustInfo(reqContentDto);
		//去订单中心修改订单应付金额
		saveOrderPayAmt(orderLogPay,reqContentDto);
		//生成返回信息
		OrderAdjustRespDto orderAdjustRespDto = new OrderAdjustRespDto();
		orderAdjustRespDto.setResult("S");
		orderAdjustRespDto.setResultMsg("成功下单");
		return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));
	}

	/**
	 * 去订单中心修改订单应付金额
	 */
	private void saveOrderPayAmt(OrderLogPay orderLogPay, OrderAdjustReqDto reqContentDto) {
		BigDecimal newOrderPayAmt = orderLogPay.getOrderPayAmt();
		if(reqContentDto.getAdjustDrctn() == "0"){
			newOrderPayAmt = orderLogPay.getOrderPayAmt().subtract(reqContentDto.getAdjustAmt());
		}
		if(reqContentDto.getAdjustDrctn() == "1"){
			newOrderPayAmt = orderLogPay.getOrderPayAmt().add(reqContentDto.getAdjustAmt());
		}
		orderLogPay.setOrderPayAmt(newOrderPayAmt);
		int i = orderLogPayMapper.updateById(orderLogPay);
		if(i != 1){
			//订单应付金额修改失败
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
	}


	/**
	 * 校验支付订单信息
	 */
	private OrderLogPay validateOrderInfo(OrderAdjustReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.debug("请求订单服务查询支付订单信息：【平台订单号{}】", reqContentDto.getOrderId());
		OrderLogPay orderLogPay = orderLogPayMapper.selectById(reqContentDto.getOrderId());
		if (null == orderLogPay) {
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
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
	private AcctInfoElecBook validateAdjust(OrderAdjustReqDto reqContentDto) {
		//去账户中心查询营销账簿信息
		AcctInfoElecBook acctInfoElecBook = acctInfoElecBookMapper.selectById(reqContentDto.getOutAcctNo());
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
		return acctInfoElecBook;
	}


	/**
	 * 保存订单调整信息
	 */
	private void saveAdjustInfo(OrderAdjustReqDto reqContentDto) {
		OrderLogAdjust orderLogAdjust = new OrderLogAdjust();
		orderLogAdjust.setAdjustId("");//订单调整编号
		orderLogAdjust.setOrderId(reqContentDto.getOrderId());//所属订单编号
		orderLogAdjust.setAdjustSource(reqContentDto.getAdjustSource());//调整流水源
		orderLogAdjust.setAdjustMktId(reqContentDto.getAdjustMktId());//调整流水编号
		orderLogAdjust.setAdjustMktAmt(reqContentDto.getAdjustMktAmt());//调整流水调整值
		orderLogAdjust.setAdjustMktStatus("01");//调整流水状态：调整中
		orderLogAdjust.setAdjustDrctn(reqContentDto.getAdjustDrctn());//调整方向
		orderLogAdjust.setOutAcctNo(reqContentDto.getOutAcctNo());//出账账簿号
		orderLogAdjust.setCurrency("CNY");//币种
		orderLogAdjust.setCreatedTime(LocalDateTime.now());//创建时间
		//去订单中心新增订单调整信息
		int i = orderLogAdjustMapper.insert(orderLogAdjust);
		if(i != 1){
			//订单调整信息保存失败
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
	}





}
