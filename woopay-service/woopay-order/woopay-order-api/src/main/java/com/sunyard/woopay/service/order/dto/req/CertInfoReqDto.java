package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 查询证书信息dto
 * @Auther: ali.lv
 * @create: 2022/03/29
 */
@Data
@ApiModel
public class CertInfoReqDto implements BaseReqContentDto {

	@ApiModelProperty("用户唯一标识")
	private String account;

	@ApiModelProperty("证书编号")
	private String certId;

	@Override
	public void validateParam() {

	}
}
