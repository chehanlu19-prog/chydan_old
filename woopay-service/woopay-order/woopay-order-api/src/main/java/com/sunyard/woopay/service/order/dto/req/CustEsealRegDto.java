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
public class CustEsealRegDto implements BaseReqContentDto {

	@ApiModelProperty("用户帐号")
	private String account;

	@ApiModelProperty("用户名称")
	private String name;

	@ApiModelProperty("用户类型")
	private String userType;

	@ApiModelProperty("用户邮箱")
	private String mail;

	@ApiModelProperty("用户手机号")
	private String mobile;

	@ApiModelProperty("用户证件信息对象")
	private Credential credential;

	//1-需要申请 0-无需申请
	@ApiModelProperty("是否申请证书")
	private String applyCert;

	@Data
	public static class Credential{

		@ApiModelProperty("用户证件号")
		private String identity;

		//默认用“0”, "0"表示身份证，会校验18位身份证号格式。0-居民身份证； 1-护照；6-社会保障卡； B-港澳居民往来内地通行证； C-台湾居民来往大陆通行证； E-户口簿； F-临时居民身份证；P-外国人永久居留证；Z-其他证件
		@ApiModelProperty("用户证件类型")
		private String identityType;

		//支持国际区号，根据“+”和国际区号来判断，比如"+001"为美国区号
		@ApiModelProperty("联系手机")
		private String contactMobile;

		@ApiModelProperty("联系邮箱")
		private String contactMail;

		@ApiModelProperty("省份")
		private String province;

		@ApiModelProperty("城市")
		private String city;

		@ApiModelProperty("地址")
		private String address;

	}

	@Override
	public void validateParam() {

	}
}
