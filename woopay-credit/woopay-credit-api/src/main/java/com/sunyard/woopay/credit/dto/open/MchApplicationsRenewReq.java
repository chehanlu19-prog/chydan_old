package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.Map;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class MchApplicationsRenewReq implements ApiReqContentDto {
	private String mchId;
	private String outRequestNo;
	private String shortName;
	private Map<String, String> businessLicense;
	private Map<String, String> organizationCert;
	private Map<String, String> taxRegistrationCert;
	private Map<String, String> settleAcct;
	private Map<String, String> legalPersonIdCard;
	private Map<String, String> contactIdCard;

	private String reqApplyId;
	private String legalPersonMobileNumber;
	private String contactMobileNumber;
	private String contactEmail;
	private Map<String, String> businessInfo;
	private Map<String, String> holdingCompany;
	private Arrays additionImgs;
	private String additionDesc;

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

	}
}
