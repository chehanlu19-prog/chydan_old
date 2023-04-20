package com.sunyard.woopay.exchange.dto.core.customer;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description 还款提醒弹窗
 * @Author: ali.lv
 * @Date: 2022/6/13 13:52
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "还款提醒弹窗")
public class CustomerRepayRemindPopupReqDto implements ApiReqContentDto {

	private String customerId;

	private String openId;

	private String ipAddress;

	private String eventType;

	private String remark;

	private String userBehavior;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
