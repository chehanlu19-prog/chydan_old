package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderRespDto;
import com.sunyard.woopay.exchange.dto.refund.RefundApplyManagerReqDto;
import com.sunyard.woopay.exchange.dto.refund.RefundApplyReqDto;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Description:退款申请
 * User: li.xiang
 * Date:2022/8/29 13:55
 */
public class RefundOrderManager {

	@Autowired
	private ChydanOrderFeign chydanOrderFeign;

	/**
	 * 订单退款-驿氪
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<RefundOrderRespDto> refundOrder(NewApiReqDto<RefundOrderReqDto> reqDto){


		return NewApiRespDto.success();
	}

	/**
	 * 订单退款-商家
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<RefundOrderRespDto> refundApply(NewApiReqDto<RefundApplyReqDto> reqDto){

		return NewApiRespDto.success();
	}

	/**
	 * 订单退款-管理端
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<RefundOrderRespDto> refundApplyInner(NewApiReqDto<RefundApplyManagerReqDto> reqDto){


		return NewApiRespDto.success();
	}
}
