package com.sunyard.woopay.exchange.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.refund.InvokeRefundReqDto;
import com.kuye.chydan.service.order.dto.req.refund.QueryRefundReqDto;
import com.kuye.chydan.service.order.dto.resp.refund.InvokeRefundRespDto;
import com.kuye.chydan.service.order.dto.resp.refund.QueryRefundRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.dto.*;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.refund.QueryRefundOrderMchReqDto;
import com.sunyard.woopay.exchange.dto.refund.QueryRefundOrderMchRespDto;
import com.sunyard.woopay.exchange.dto.refund.RefundApplyReqDto;
import com.sunyard.woopay.exchange.dto.refund.RefundApplyRespDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderRespDto;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Description:退款申请
 * User: li.xiang
 * Date:2022/8/29 13:55
 */
@Slf4j
@Service
public class RefundOrderManager {

	@Autowired
	private ChydanOrderFeign chydanOrderFeign;

	/**
	 * 订单退款-驿氪
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto<RefundOrderRespDto> refundOrder(ApiReqDto<RefundOrderReqDto> reqDto){
		if(StringUtils.isEmpty(reqDto.getSourceId())){
			throw new ParamValidateMissException(ParamValidateError.PARAM_IS_NULL,"sourceId");
		}
		//reqDto.validateParam();
		RefundOrderReqDto refundApplyReqDto = reqDto.getContent();
		InvokeRefundReqDto invokeRefundReqDto = new InvokeRefundReqDto();
		BeanUtil.copyProperties(refundApplyReqDto,invokeRefundReqDto);
		invokeRefundReqDto.setOutRefundOrderId(refundApplyReqDto.getOutRfndOrdId());
		invokeRefundReqDto.setMerchantId(reqDto.getSourceId());
		invokeRefundReqDto.setSource("INTERFACE");
		SingleResponse<InvokeRefundRespDto> result = chydanOrderFeign.invokeRefund(invokeRefundReqDto);
/*		if (result == null) {
			log.error("订单退款申请失败：调用order模块失败");
			return ApiRespDto.fail(ResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}*/
		if (!result.isSuccess()) {
			log.info("订单退款申请失败：{}", JSONUtil.toJsonStr(result));
			return ApiRespDto.fail(ResponseDto.failureResp(result.getErrCode(), result.getErrMessage()));
		}
		InvokeRefundRespDto invokeRefundRespDto = result.getData();
		RefundOrderRespDto refundOrderRespDto = new RefundOrderRespDto();
		refundOrderRespDto.setRfndAmt(invokeRefundRespDto.getRefundAmt());
		refundOrderRespDto.setOutRfndOrdId(invokeRefundRespDto.getOutRefundOrderId());
		refundOrderRespDto.setOrderStatus(invokeRefundRespDto.getRefundStatus());
		refundOrderRespDto.setRfndOrdId(invokeRefundRespDto.getRefundOrderId());
		refundOrderRespDto.setResult("S");
		refundOrderRespDto.setResultMsg("成功");
		return ApiRespDto.success(ResponseDto.successResp(refundOrderRespDto));
	}

	/**
	 * 订单退款-商家
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<RefundApplyRespDto> refundApply(NewApiReqDto<RefundApplyReqDto> reqDto){
		if(StringUtils.isEmpty(reqDto.getSourceId())){
			throw new ParamValidateMissException(ParamValidateError.PARAM_IS_NULL,"sourceId");
		}
		reqDto.validateParam();
		RefundApplyReqDto refundApplyReqDto = reqDto.getContent();
		InvokeRefundReqDto invokeRefundReqDto = new InvokeRefundReqDto();
		BeanUtil.copyProperties(refundApplyReqDto,invokeRefundReqDto);
		invokeRefundReqDto.setReqTime(LocalDateTime.parse(reqDto.getReqTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		invokeRefundReqDto.setSource("INTERFACE");
		invokeRefundReqDto.setMerchantId(reqDto.getSourceId());
		SingleResponse<InvokeRefundRespDto> result = chydanOrderFeign.invokeRefund(invokeRefundReqDto);
	/*	if (result == null) {
			log.error("订单退款申请失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}*/
		if (!result.isSuccess()) {
			log.info("订单退款申请失败：{}", JSONUtil.toJsonStr(result));
			return NewApiRespDto.fail(NewResponseDto.failureResp(result.getErrCode(), result.getErrMessage()));
		}
		InvokeRefundRespDto invokeRefundRespDto = result.getData();
		RefundApplyRespDto refundApplyRespDto = new RefundApplyRespDto();
		BeanUtil.copyProperties(invokeRefundRespDto,refundApplyRespDto);
		return NewApiRespDto.success(NewResponseDto.successResp(refundApplyRespDto));
	}

	/**
	 * 退款订单查询-驿氪
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto<QueryRefundOrderMchRespDto> queryRefundOrder(ApiReqDto<QueryRefundOrderMchReqDto> reqDto){
		reqDto.validateParam();
		QueryRefundOrderMchReqDto queryRefundOrderMchReqDto = reqDto.getContent();
		QueryRefundReqDto orderReqDto = new QueryRefundReqDto();
		BeanUtil.copyProperties(queryRefundOrderMchReqDto,orderReqDto);
		//调交易中心-退款订单查询
		SingleResponse<QueryRefundRespDto> result = chydanOrderFeign.queryRefundInfo(orderReqDto);
		if(!result.isSuccess()){
			return ApiRespDto.fail(result.getErrCode(),result.getErrMessage());
		}
		QueryRefundRespDto orderRespDto = result.getData();
		QueryRefundOrderMchRespDto queryRefundOrderMchRespDto = new QueryRefundOrderMchRespDto();
		BeanUtil.copyProperties(orderRespDto, queryRefundOrderMchRespDto);
		return ApiRespDto.success(ResponseDto.successResp(queryRefundOrderMchRespDto));
	}

	/**
	 * 退款订单查询-新商家
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<QueryRefundOrderMchRespDto> queryRefundInfo(NewApiReqDto<QueryRefundOrderMchReqDto> reqDto){
		reqDto.validateParam();
		QueryRefundOrderMchReqDto queryRefundOrderMchReqDto = reqDto.getContent();
		QueryRefundReqDto orderReqDto = new QueryRefundReqDto();
		BeanUtil.copyProperties(queryRefundOrderMchReqDto,orderReqDto);
		//调交易中心-退款订单查询
		SingleResponse<QueryRefundRespDto> result = chydanOrderFeign.queryRefundInfo(orderReqDto);
		if(!result.isSuccess()){
			return NewApiRespDto.fail(result.getErrCode(),result.getErrMessage());
		}
		QueryRefundRespDto orderRespDto = result.getData();
		QueryRefundOrderMchRespDto queryRefundOrderMchRespDto = new QueryRefundOrderMchRespDto();
		BeanUtil.copyProperties(orderRespDto, queryRefundOrderMchRespDto);
		return NewApiRespDto.success(NewResponseDto.successResp(queryRefundOrderMchRespDto));
	}
}
