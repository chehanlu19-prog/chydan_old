package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @Auther: zyf
 * @create: 2022/01/14
 */
@Data
@ApiModel
public class FunderBorrowApplyReqDto  implements ApiReqContentDto {

	/**
	 * 订单编号
	 */
	@NotNull
	@ApiModelProperty(value="订单编号")
	private String orderId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}


}
