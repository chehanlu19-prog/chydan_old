package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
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
public class EntEsealRegDto implements BaseReqContentDto {

	@ApiModelProperty("用户帐号")
	private String account;

	@ApiModelProperty("企业名称（或组织机构名称）")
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

		//该证件类型会影响实际CA证书中的描述信息（仅支持CFCA企业证书），请慎用，该字段为非必填，默认为8-企业营业执照； 其他示例值： 3-工商登记证；4-税务登记证；-5-股东代码证；7-组织机构代码证；8-企业营业执照；9-法人代码证；H-事业单位法人证书；J-社会团体登记证书；K-民办非企业登记证书；L-外国（地区）企业常驻代表机构；M-政府批文；N-统一社会信用代码证； 使用该字段时，证件号码仅使用regCode即可
		@ApiModelProperty("证件类型")
		private String enterpriseIdentityType;

		@ApiModelProperty("统一社会信用代码")
		private String regCode;

		@ApiModelProperty("组织机构代码")
		private String orgCode;

		@ApiModelProperty("税务登记证号")
		private String taxCode;

		@ApiModelProperty("经办人（或法定代表人）姓名")
		private String legalPerson;

		@ApiModelProperty("经办人（或法定代表人）证件号")
		private String legalPersonIdentity;

		//经办人证件类型或法人代表证件类型，与“legalPersonIdentity”要匹配，默认为“0”，为0时会校验18位身份证号格式。 0-居民身份证 1-护照 B-港澳居民往来内地通行证 C-台湾居民来往大陆通行证 E-户口簿 F-临时居民身份证
		@ApiModelProperty("经办人（或法定代表人）证件类型")
		private String legalPersonIdentityType;

		@ApiModelProperty("法定代表人或经办人手机号")
		private String legalPersonMobile;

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
