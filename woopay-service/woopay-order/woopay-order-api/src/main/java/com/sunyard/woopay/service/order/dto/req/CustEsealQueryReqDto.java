package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 注册个人用户并申请证书 dto
 * @Auther: ali.lv
 * @create: 2022/03/28
 */
@Data
@ApiModel
public class CustEsealQueryReqDto implements BaseReqContentDto {

	@ApiModelProperty("客户号")
	private String customerId;

	@ApiModelProperty("商户名称")
	private String merchantName;

	@Override
	public void validateParam() {
		OrderException.isEmpty("客户号",customerId);
	}
}
