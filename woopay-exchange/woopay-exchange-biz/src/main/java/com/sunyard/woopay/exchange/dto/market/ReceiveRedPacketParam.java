package com.sunyard.woopay.exchange.dto.market;

import com.kuye.chydan.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author lvzhen
 * @Date 2023/02/22 11:21:32
 */
@Data
public class ReceiveRedPacketParam implements ApiReqContentDto {

	@NotNull
	private String redPacketCode;
	@NotNull
	private String customerId;
	private String customerName;
	private String customerPhone;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
