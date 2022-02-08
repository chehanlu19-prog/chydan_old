package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:退款成功
 * @author: ali.lv
 * @create: 2021/12/12 11:14 上午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefundReqDto implements ApiReqContentDto {

	@ApiModelProperty("支付订单号")
	private String payOrderId;

	@Override
	public void validateParam() {
		IntoException.isEmpty("支付订单号",payOrderId);
	}

	public static RefundReqDto build(String payOrderId) {
		return new RefundReqDto(payOrderId);
	}
}
