package com.sunyard.woopay.service.account.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 平台提现，获取收款方和付款方信息
 * @date 2022/5/24 15:23
 */
@Data
public class PayeeAndPayerReqDto {


	@ApiModelProperty("机构编号")
	private String organId;

	@ApiModelProperty("通道编号")
	private String galleryId;

	@ApiModelProperty("账簿类型还是卡号")
	private String type;

	@ApiModelProperty("id")
	private String id;
}
