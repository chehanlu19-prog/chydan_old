package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 注册企业用户并申请证书 dto
 * @Auther: ali.lv
 * @create: 2022/03/28
 */
@Data
@ApiModel
public class EntEsealQueryReqDto implements BaseReqContentDto {

	@NotNull
	@ApiModelProperty("用户类型")
	private String userType;

	@NotNull
	@ApiModelProperty("用户编号")
	private String userId;

	@NotNull
	@ApiModelProperty("通道编号")
	private String galleryId;

	/*@NotNull
	@ApiModelProperty("通道编号")
	private String galleryId;*/

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
