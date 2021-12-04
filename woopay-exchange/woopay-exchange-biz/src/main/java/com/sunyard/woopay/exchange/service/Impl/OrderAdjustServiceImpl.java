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
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.exchange.dto.OrderAdjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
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

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Override
	public void bizValidate(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {
		//校验支付订单信息
		PayOrderQueryInfoRespDto orderLogPay = validateOrderInfo(reqContentDto);
		//校验订单调整信息
		AcctInfoElecBook acctInfoElecBook = new AcctInfoElecBook();
		List<AdjustDto> orderAdjustList = reqContentDto.getAdjustList();
		for(AdjustDto adjustDto : orderAdjustList){
			//营销活动时，校验订单调整信息
			if(adjustDto.getAdjustSource().equals("00")){
				//validateAdjust(orderAdjustDto,orderLogPay);
			}
			//逾期违约金校验出账账簿号为客户编号
			if(adjustDto.getAdjustSource().equals("01")){
				if(!adjustDto.getOutAcctNo().equals(orderLogPay.getCustomerId())){
					throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_NO_ERROR);
				}
			}
		}

		//去订单中心记录订单调整信息
		AdjustCreateReqDto reqDto = new AdjustCreateReqDto();
		BeanUtils.copyProperties(reqContentDto,reqDto);
		reqDto.setAdjustList(reqContentDto.getAdjustList());
		R r = woopayOrderFeign.adjustCreate(reqDto);
		//生成返回信息
		OrderAdjustRespDto orderAdjustRespDto = new OrderAdjustRespDto();
		if(r.isFail()){
			return ApiRespDto.fail(ResponseDto.failureResp("F",r.getMsg()));
		}
		orderAdjustRespDto.setResult("S");
		orderAdjustRespDto.setResultMsg("已调整");
		return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));

	}


	/**
	 * 校验支付订单信息
	 */
	private PayOrderQueryInfoRespDto validateOrderInfo(OrderAdjustReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.debug("请求订单服务查询支付订单信息：【平台订单号{}】", reqContentDto.getOrderId());
		//查询表中的订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(r.isFail()){
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
		}
		PayOrderQueryInfoRespDto orderLogPayRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		if(!orderLogPayRespDto.getOrderStatus().equals("1")){
			throw new OrderPayDealException(OrderPayDealError.ORDER_STATUS_ERROR);
		}
		log.info("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPayRespDto));
		return orderLogPayRespDto;
	}

	/**
	 * 校验订单调整信息
	 */
	private void validateAdjust(OrderAdjustDto orderAdjustDto,PayOrderQueryInfoRespDto orderLogPay) {
		//去账户中心查询营销账簿信息
		AcctInfoElecBook acctInfoElecBook = acctInfoElecBookMapper.selectById(orderAdjustDto.getOutAcctNo());

		if(acctInfoElecBook == null){
			//账簿信息不存在
			throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_NO_ERROR);
		}
		if(!acctInfoElecBook.getBookType().equals("03")){
			//该出账账簿不是营销账簿
			throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_TYPE_ERROR);
		}
		if(!acctInfoElecBook.getStatus().equals("00")){
			//营销账簿状态非正常
			throw new OrderPayDealException(OrderPayDealError.ACCT_NO_STATUS_ERROR);
		}
		if(!acctInfoElecBook.getAcctNo().equals(orderLogPay.getMerchantId())){
			//TODO 该营销账簿既不属于该笔订单的商户，也不属于平台营销户（平台营销账簿取值未写）
			throw new OrderPayDealException(OrderPayDealError.OUT_ACCT_NO_NO_ERROR);
		}
	}

}
