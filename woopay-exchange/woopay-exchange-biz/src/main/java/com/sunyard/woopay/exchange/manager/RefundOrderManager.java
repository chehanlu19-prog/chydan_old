package com.sunyard.woopay.exchange.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.refund.InvokeRefundReqDto;
import com.kuye.chydan.service.order.dto.resp.refund.InvokeRefundRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.refund.RefundApplyReqDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
	public NewApiRespDto<RefundOrderRespDto> refundOrder(NewApiReqDto<RefundOrderReqDto> reqDto){
		reqDto.validateParam();
		RefundOrderReqDto refundApplyReqDto = reqDto.getContent();
		InvokeRefundReqDto invokeRefundReqDto = new InvokeRefundReqDto();
		BeanUtil.copyProperties(refundApplyReqDto,invokeRefundReqDto);
		invokeRefundReqDto.setOutRefundOrderId(refundApplyReqDto.getOutRfndOrdId());
		SingleResponse<InvokeRefundRespDto> result = chydanOrderFeign.invokeRefund(invokeRefundReqDto);
		if (result == null) {
			log.error("订单退款申请失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!result.isSuccess()) {
			log.info("订单退款申请失败：{}", JSONUtil.toJsonStr(result));
			return NewApiRespDto.fail(NewResponseDto.failureResp(result.getErrCode(), result.getErrMessage()));
		}
		return NewApiRespDto.success();
	}

	/**
	 * 订单退款-商家
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<RefundOrderRespDto> refundApply(NewApiReqDto<RefundApplyReqDto> reqDto){
		reqDto.validateParam();
		RefundApplyReqDto refundApplyReqDto = reqDto.getContent();
		InvokeRefundReqDto invokeRefundReqDto = new InvokeRefundReqDto();
		BeanUtil.copyProperties(refundApplyReqDto,invokeRefundReqDto);
		SingleResponse<InvokeRefundRespDto> result = chydanOrderFeign.invokeRefund(invokeRefundReqDto);
		if (result == null) {
			log.error("订单退款申请失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!result.isSuccess()) {
			log.info("订单退款申请失败：{}", JSONUtil.toJsonStr(result));
			return NewApiRespDto.fail(NewResponseDto.failureResp(result.getErrCode(), result.getErrMessage()));
		}
		return NewApiRespDto.success();
	}

}
