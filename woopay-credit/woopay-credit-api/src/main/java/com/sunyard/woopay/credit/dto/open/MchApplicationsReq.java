package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ValidatorUtil;
import com.sunyard.woopay.credit.dto.open.entity.*;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "二级商户进件申请")
public class MchApplicationsReq implements ApiReqContentDto {

	@ApiModelProperty(value="请求唯一编号")
	private String reqApplyId;

	@ApiModelProperty(value="平台编号")
	private String applyId;

	@ApiModelProperty(value="主体类型")
	private String organizationType;

	@ApiModelProperty(value="商户简称")
	private String shortName;

	@ApiModelProperty(value="营业执照信息")
	private BusinessLicense businessLicense;

	@ApiModelProperty(value="组织机构代码证")
	private OrganizationCert organizationCert;

	@ApiModelProperty(value="税务登记证")
	private TaxRegistrationCert taxRegistrationCert;

	@ApiModelProperty(value="绑定账户信息")
	private SettleAcct settleAcct;

	@ApiModelProperty(value="法人证件信息")
	private LegalPersonIdCard legalPersonIdCard;

	@ApiModelProperty(value="联系人证件信息")
	private ContactIdCard contactIdCard;

	@ApiModelProperty(value="法人手机号")
	private String legalPersonMobileNumber;

	/**
	 * 二级商户主体类型为个体工商户时，
	 * 如绑定账户为法人个人账户，需要对手机号进行验证码校验。
	 * 短信验证码是否必传，最终取决于平台业务参数配置（当前不用）
	 */
	@ApiModelProperty(value="短信验证码")
	private String smsCode;

	@ApiModelProperty(value="联系人手机号")
	private String contactMobileNumber;

	@ApiModelProperty(value="联系人邮箱")
	private String contactEmail;

	@ApiModelProperty(value="企业信息")
	private BusinessInfo businessInfo;

	@ApiModelProperty(value="实际控制企业信息")
	private HoldingCompany holdingCompany;

	@ApiModelProperty(value="补充说明图片")
	private Arrays additionImgs;

	@ApiModelProperty(value="补充文字说明")
	private String additionDesc;

	@ApiModelProperty(value="交易授权码")
	private String password;

	@ApiModelProperty(value="自定义参数")
	private Object metadata;

	@ApiModelProperty(value="系统Id")
	private String bizSysId;

	@ApiModelProperty(value="用户Id")
	private String bizUserId;

	@ApiModelProperty(value="是否设置为默认收款户")
	private String defaultFlag;

	@ApiModelProperty(value="账户路由编号")
	private String accountRouteId;

	@Override
	public void validateParam() {
		IntoException.isEmpty("请求进件编号",reqApplyId);
		IntoException.isEmpty("主体类型",organizationType);
		IntoException.isEmpty("交易授权密码",password);
		IntoException.isEmpty("商户简称",shortName);
		IntoException.isEmpty("法人手机号",legalPersonMobileNumber);
		IntoException.isEmpty("业务系统编号",bizSysId);
		IntoException.isEmpty("用户号",bizUserId);
		IntoException.isEmpty("默认收款户标志",defaultFlag);
		IntoException.isEmpty("账户路由编号",accountRouteId);
		IntoException.isEmpty("联系人邮箱",contactEmail);
		// 营业执照校验
		businessLicense.validateParam();
		// 绑定账户校验
		settleAcct.validateParam();
		// 法人证件信息校验
		legalPersonIdCard.validateParam();

		if(!ValidatorUtil.isMobile(legalPersonMobileNumber)){
			IntoException.noLegal("法人手机号",legalPersonMobileNumber);
		}
	}
}
