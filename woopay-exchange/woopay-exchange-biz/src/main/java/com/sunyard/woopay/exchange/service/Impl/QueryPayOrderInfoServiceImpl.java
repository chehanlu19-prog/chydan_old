package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.QueryByAppReq;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.QueryByAppRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.exchange.dto.CustomerInfoDto;
import com.sunyard.woopay.exchange.dto.QueryPayOrderInfoRespDto;
import com.sunyard.woopay.exchange.dto.QueryPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.QueryPayOrderRespOrderInfoDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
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
	private ChydanOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

/*	@Override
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
	}*/

	// TODO: 2022/9/15   上面为旧的支付订单查询,下面为修改后兼容
	public ApiRespDto doBiz(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
		QueryPayOrderInfoRespDto queryPayOrderInfoRespDto = new QueryPayOrderInfoRespDto();
		//查询支付订单信息
		log.info("请求订单服务查询支付订单信息：【请求源编号：{},外部订单号{},平台订单号{}】", request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
		//查询表中的订单信息
		/**
		 * 修改为下面
		 */
		try {
			QueryByAppReq queryByAppReq = new QueryByAppReq();
			if (com.kuye.chydan.common.core.util.StringUtils.isNotEmpty(reqContentDto.getOrderId())) {
				queryByAppReq.setOrderId(reqContentDto.getOrderId());
			} else if (StringUtils.isNotEmpty(reqContentDto.getOutOrderId())) {
				queryByAppReq.setOutOrderId(reqContentDto.getOutOrderId());
			}
			//请求新的支付订单查询
			SingleResponse<QueryByAppRespDto> response = woopayOrderFeign.payQueryByApp(queryByAppReq, SecurityConstants.FROM_IN);
			if (response != null) {
				if (response.isSuccess()) {
					//成功
					if (response.getData() != null) {
						QueryPayOrderInfoRespDto respDto = pageQueryPayOrderInfoRespDto(response.getData());
						log.info("组装完成的返回数据：【{}】", JSON.toJSONString(respDto));
						BeanUtils.copyProperties(respDto, queryPayOrderInfoRespDto);
						queryPayOrderInfoRespDto.setResult("S");
						queryPayOrderInfoRespDto.setResultMsg("查询成功");
					} else {
						queryPayOrderInfoRespDto.setResult("F");
						queryPayOrderInfoRespDto.setResultMsg(response.getErrMessage());

					}
				} else {
					//失败
					queryPayOrderInfoRespDto.setResult("F");
					queryPayOrderInfoRespDto.setResultMsg(response.getErrMessage());

				}
			}
		} catch (Exception e) {
			queryPayOrderInfoRespDto.setResult("F");
			queryPayOrderInfoRespDto.setResultMsg(BizDealError.ALL_SYS_ERROR.getMsg());

		}

		return ApiRespDto.success(ResponseDto.successResp(queryPayOrderInfoRespDto));
	}

	/**
	 * 组装支付订单查询返回信息
	 *
	 * @param orderLogPay
	 */
//	private QueryPayOrderInfoRespDto pageQueryPayOrderInfoRespDto(PayOrderQueryInfoRespDto orderLogPay) {
//		QueryPayOrderInfoRespDto queryPayOrderInfoRespDto = new QueryPayOrderInfoRespDto();
//		BeanUtils.copyProperties(orderLogPay, queryPayOrderInfoRespDto);
//
//		//客户信息
//		CustomerInfoDto customerInfoDto = new CustomerInfoDto();
//		customerInfoDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
//		customerInfoDto.setCustomerName(orderLogPay.getCustomerName());//客户名称
//		queryPayOrderInfoRespDto.setCustomerInfo(customerInfoDto);
//
//		//订单信息
//		QueryPayOrderRespOrderInfoDto queryPayOrderRespOrderInfoDto = new QueryPayOrderRespOrderInfoDto();
//		queryPayOrderRespOrderInfoDto.setSubject(orderLogPay.getSubject());//订单标题
//		queryPayOrderRespOrderInfoDto.setSumAmt(String.valueOf(orderLogPay.getOrderSumAmt()));//订单总金额
//		queryPayOrderRespOrderInfoDto.setOrderPayAmt(String.valueOf(orderLogPay.getPayAmt()));//订单应付金额
//		queryPayOrderRespOrderInfoDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
//		queryPayOrderRespOrderInfoDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
//		queryPayOrderRespOrderInfoDto.setDisableStg(orderLogPay.getDisableStg());//禁用分期标识
//		queryPayOrderInfoRespDto.setOrderInfo(queryPayOrderRespOrderInfoDto);
//		if (StringUtils.isNotEmpty(orderLogPay.getOrderPayTime())) {
//			queryPayOrderInfoRespDto.setBillDate(orderLogPay.getOrderPayTime().substring(0, 8));
//		}
//		return queryPayOrderInfoRespDto;
//	}

	/**
	 * 组装支付订单查询返回信息-兼容老版本
	 *
	 * @param dto
	 */
	private QueryPayOrderInfoRespDto pageQueryPayOrderInfoRespDto(QueryByAppRespDto dto) {
		QueryPayOrderInfoRespDto queryPayOrderInfoRespDto = new QueryPayOrderInfoRespDto();
		BeanUtils.copyProperties(dto, queryPayOrderInfoRespDto);


		switch (dto.getOrderStatus()) {
			/**
			 * "1 待支付
			 * 2 支付中
			 * 3 支付成功
			 * 4 支付失败
			 * 5 已关闭
			 * 6 已退款"
			 * 7-退款中
			 */
			case "WAIT_PAY"://待支付
				queryPayOrderInfoRespDto.setOrderStatus("1");
				break;

			case "PAY_ING"://支付中
				queryPayOrderInfoRespDto.setOrderStatus("2");
				break;

			case "PAY_FAIL"://支付失败
				queryPayOrderInfoRespDto.setOrderStatus("4");
				break;
			case "PAY_CANCEL"://已取消
				queryPayOrderInfoRespDto.setOrderStatus("5");
				break;

			case "WAIT_REPAY"://待还款

			case "COMPLET"://已结清
				queryPayOrderInfoRespDto.setOrderStatus("3");
				break;
			case "REFUND_ING"://退款中
				queryPayOrderInfoRespDto.setOrderStatus("7");
				break;

			case "REFUND_SUCC"://已退款
				queryPayOrderInfoRespDto.setOrderStatus("6");
				break;
			default:
				queryPayOrderInfoRespDto.setOrderStatus("");
				break;
		}

		//客户信息
		CustomerInfoDto customerInfoDto = new CustomerInfoDto();
		customerInfoDto.setCustomerId(dto.getCustomerInfo().getCustomerId() != null ? dto.getCustomerInfo().getCustomerId() : "");//客户编号
		customerInfoDto.setCustomerName(dto.getCustomerInfo().getCustomerName());//客户名称
		queryPayOrderInfoRespDto.setCustomerInfo(customerInfoDto);

		//订单信息
		QueryPayOrderRespOrderInfoDto queryPayOrderRespOrderInfoDto = new QueryPayOrderRespOrderInfoDto();
		queryPayOrderRespOrderInfoDto.setSubject(dto.getSubject());//订单标题
		queryPayOrderRespOrderInfoDto.setSumAmt(String.valueOf(dto.getOrderAmt()));//订单总金额
		queryPayOrderRespOrderInfoDto.setOrderPayAmt(String.valueOf(dto.getPayableAmt()));//订单应付金额
		queryPayOrderRespOrderInfoDto.setMerchantId(dto.getMerchantInfo().getMerchantId() != null ? dto.getMerchantInfo().getMerchantId() : "");//商户编号
		queryPayOrderRespOrderInfoDto.setMerchantName(dto.getMerchantInfo().getMerchantName() != null ? dto.getMerchantInfo().getMerchantName() : "");//商户名称
		/**
		 CAN_STAGE  0-非禁用分期商品
		 DIS_STAGE 1-禁用分期商品
		 */
		if ("CAN_STAGE".equals(dto.getDisableStg())) {

			queryPayOrderRespOrderInfoDto.setDisableStg("0");//非禁用分期商品
		} else if ("DIS_STAGE".equals(dto.getDisableStg())) {
			queryPayOrderRespOrderInfoDto.setDisableStg("1");//禁用分期商品
		}
		queryPayOrderInfoRespDto.setOrderInfo(queryPayOrderRespOrderInfoDto);
		if (dto.getPayTime() != null) {
			queryPayOrderInfoRespDto.setBillDate(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(dto.getPayTime()).substring(0, 8));

		}
		if (dto.getPayTime() != null) {
			queryPayOrderInfoRespDto.setOrderPayTime(DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(dto.getPayTime()) + "000");
		}
		return queryPayOrderInfoRespDto;
	}
}
