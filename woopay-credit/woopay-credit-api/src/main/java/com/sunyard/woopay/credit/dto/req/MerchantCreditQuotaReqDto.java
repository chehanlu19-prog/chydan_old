package com.sunyard.woopay.credit.dto.req;

import cn.hutool.json.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel(value = "商户额度授信")
public class MerchantCreditQuotaReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty(value="渠道编号")
	private String channelId;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="通道编号")
	private String galleryId;

	@ApiModelProperty(value="级别")
	private String level;

	@ApiModelProperty(value="星级")
	private String star_level;

	@ApiModelProperty(value="联系人")
	private String contact_person;

	@ApiModelProperty(value="联系人手机号")
	private String contact_person_phone;

	@ApiModelProperty(value="扩展信息")
	private JSON expand_info;
	@Override
	public void validateParam() {

	}
}
