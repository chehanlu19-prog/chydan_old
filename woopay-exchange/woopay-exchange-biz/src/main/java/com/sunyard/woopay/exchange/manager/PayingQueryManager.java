package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.order.dto.WaitPayAmountDto;
import com.kuye.chydan.service.order.dto.common.PayInfoList;
import com.kuye.chydan.service.order.dto.req.QueryCustWaitRepayMchInfoReq;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.FullPayQueryReqDto;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.QueryByAppReq;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.*;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.QueryCustWaitRepayMchInfoReqDto;
import com.sunyard.woopay.exchange.dto.QueryPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.query.FullPayResQueryReqDto;
import com.sunyard.woopay.exchange.dto.order.query.PayingQueryOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.query.QueryByAppReqDto;
import com.sunyard.woopay.exchange.enums.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/8/24 16:37
 */

@Service
@Slf4j
public class PayingQueryManager {

	@Autowired(required = false)
	private ChydanOrderFeign orderFeign;

	private final static  String PAY_SUCCESS = "PAY_SUCCESS";

	/**
	 * 用户订单列表查询
	 *
	 * @param dto
	 * @return
	 */
	public NewApiRespDto<List<OrderInfoListRespDto>> payingQuery(PayingQueryOrderReqDto dto) {

		try {

			//入参转化
			com.kuye.chydan.service.order.dto.req.orderbizinfo.PayingQueryOrderReqDto payingQueryOrderReqDto = BeanUtils.copyProperties(dto, com.kuye.chydan.service.order.dto.req.orderbizinfo.PayingQueryOrderReqDto.class);
			//请求order
			SingleResponse<List<OrderInfoListRespDto>> orderResponse = orderFeign.customerOrderList(payingQueryOrderReqDto, SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("用户订单列表查询成功,响应结果:{}", JSON.toJSONString(orderResponse.getData()));

				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("用户订单列表查询失败,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.error("用户订单列表查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}


	/**
	 * 支付订单查询—小程序
	 *
	 * @param
	 * @return
	 */
	public NewApiRespDto<QueryByAppRespDto> queryOrderByApp(NewApiReqDto<QueryByAppReqDto> apiReqDto) {

		try {
			//入参转化
			QueryByAppReqDto dto = apiReqDto.getContent();
			QueryByAppReq queryByAppReq = BeanUtils.copyProperties(dto, QueryByAppReq.class);
			//请求order
			SingleResponse<QueryByAppRespDto> orderResponse = orderFeign.payQueryByApp(queryByAppReq, SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("支付订单查询成功,响应结果:{}", JSON.toJSONString(orderResponse.getData()));

				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("支付订单查询失败,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.error("用户订单列表查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}

	/**
	 * 全额支付结果查询
	 *
	 * @param apiReqDto
	 * @return
	 */
	public NewApiRespDto<FullPayQueryRespDto> fullPayResQuery(NewApiReqDto<FullPayResQueryReqDto> apiReqDto) {
		try {
			//入参转化
			FullPayResQueryReqDto dto = apiReqDto.getContent();
			FullPayQueryReqDto fullPayQueryReqDto = BeanUtils.copyProperties(dto, FullPayQueryReqDto.class);
			//请求order
			SingleResponse<FullPayQueryRespDto> orderResponse = orderFeign.fullPayQueryRes(fullPayQueryReqDto, SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("全额支付结果查询,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
				if(OrderStatus.PAY_ING.getCode().equals(orderResponse.getData().getOrderStatus())){
					NewResponseDto newResponseDto = new NewResponseDto();
					newResponseDto.setCode("ORDER_PROCESSING");
					newResponseDto.setMsg("支付处理中，请稍候...");
					return NewApiRespDto.fail(newResponseDto);
				}
				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("全额支付结果查询,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.error("全额支付结果查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}

	public NewApiRespDto<WaitPayAmountDto> getWaitPayAmount(QueryCustWaitRepayMchInfoReqDto reqDto) {

		try {
			SingleResponse<WaitPayAmountDto> response = orderFeign.getWaitPayAmount(QueryCustWaitRepayMchInfoReq.build(reqDto.getUserId()), SecurityConstants.FROM_IN);
			if (response.isSuccess()) {
				//成功
				log.info("获取待还款总金额，最近一次待还款金额,响应结果:{}", JSON.toJSONString(response.getData()));
				return NewApiRespDto.success(NewResponseDto.successResp(response.getData()));
			} else {
				//失败
				log.info("获取待还款总金额，最近一次待还款金额,响应结果:{}", JSON.toJSONString(response));
				return NewApiRespDto.fail(response.getErrCode(), response.getErrMessage());
			}
		} catch (Exception e) {
			log.error("获取待还款总金额，最近一次待还款金额,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}

	/**
	 * 商户查询支付订单
	 *
	 * @param dto
	 * @return
	 */
	public NewApiRespDto<QueryByMchRespDto> queryOrderByMch(QueryPayOrderReqDto dto) {
		try {
			//入参转化
			QueryByAppReq queryByAppReq = BeanUtils.copyProperties(dto, QueryByAppReq.class);
			//请求order
			SingleResponse<QueryByAppRespDto> response = orderFeign.payQueryByMch(queryByAppReq, SecurityConstants.FROM_IN);
			if (response.isSuccess()) {
				//成功
				log.info("商户查询订单支付结果成功:{}", JSON.toJSONString(response.getData()));
				return NewApiRespDto.success(NewResponseDto.successResp(paySuccNotifyConverter(response.getData())));
			}
			return NewApiRespDto.fail(response.getErrCode(), response.getErrMessage());
		} catch (Exception e) {
			log.error("商户查询订单支付结果:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}

	}

	/**
	 * 组装响应
	 *
	 * @param queryByAppRespDto
	 * @return
	 */
	public QueryByMchRespDto paySuccNotifyConverter(QueryByAppRespDto queryByAppRespDto) {
		if (queryByAppRespDto == null) {
			return null;
		}
		QueryByMchRespDto reqDto = new QueryByMchRespDto();
		reqDto.setOrderId(queryByAppRespDto.getOrderId());
		reqDto.setOutOrderId(queryByAppRespDto.getOutOrderId());
		reqDto.setOrderStatus(transStatus(queryByAppRespDto.getOrderStatus()));
		//组装客户信息
		CustomerNoticeDto customerNoticeDto = new CustomerNoticeDto();
		customerNoticeDto.setCustomerId(queryByAppRespDto.getCustomerInfo().getCustomerId());
		customerNoticeDto.setCustomerName(queryByAppRespDto.getCustomerInfo().getCustomerName());
		reqDto.setCustomerInfo(customerNoticeDto);
		// 商户信息
		MerchantNoticeDto merchantNoticeDto = new MerchantNoticeDto();
		merchantNoticeDto.setMerchantId(queryByAppRespDto.getMerchantInfo().getMerchantId());
		merchantNoticeDto.setMerchantName(queryByAppRespDto.getMerchantInfo().getMerchantName());
		reqDto.setMerchantInfo(merchantNoticeDto);
		//组装订单信息
		OrderNoticeDto orderNoticeDto = new OrderNoticeDto();
		orderNoticeDto.setDisableStg(queryByAppRespDto.getDisableStg());
		orderNoticeDto.setSubject(queryByAppRespDto.getSubject());
		orderNoticeDto.setOrderAmt(queryByAppRespDto.getOrderAmt());
		PayInfoList payInfoList = queryByAppRespDto.getPayInfoList().stream().filter(i -> i.getSeqno() == 0).findFirst().orElse(null);
		if(payInfoList != null){
			orderNoticeDto.setPaidAmt(payInfoList == null ? queryByAppRespDto.getPaidAmt().toString() : payInfoList.getPaidAmt());
			reqDto.setPaidTime(payInfoList.getPaidTime());
		}
		reqDto.setOrderInfo(orderNoticeDto);
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		reqDto.setCreatedTime(dateTimeFormatter.format(queryByAppRespDto.getCreatedTime()));
		JSONObject extInfos = new JSONObject();
		BigDecimal surplusAmt = BigDecimal.ZERO;
		// 只要当支付成功（待还款，已结清），退款中，已退款 才计算这个值，
        if (PAY_SUCCESS.equals(reqDto.getOrderStatus())
		|| OrderStatus.REFUND_ING.getCode().equals(reqDto.getOrderStatus())
		|| OrderStatus.REFUND_SUCC.getCode().equals(reqDto.getOrderStatus())) {
            surplusAmt = new BigDecimal(queryByAppRespDto.getOrderAmt()).subtract(queryByAppRespDto.getRefundAmt());
        }
		extInfos.put("surplusAmt", String.valueOf(surplusAmt));
		reqDto.setExtInfos(extInfos);
		return reqDto;
	}

	/**
	 * 对外转义订单状态
	 * @param orderStatus
	 * @return
	 */
	public static String transStatus(String orderStatus) {
		if ("WAIT_REPAY".equals(orderStatus) || "COMPLET".equals(orderStatus)) {
			return PAY_SUCCESS;
		}
		return orderStatus;
	}
}

