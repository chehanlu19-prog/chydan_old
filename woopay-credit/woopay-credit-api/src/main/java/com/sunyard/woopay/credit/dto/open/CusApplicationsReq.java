package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.ValidatorUtil;
import com.sunyard.woopay.credit.dto.open.entity.IdCard;
import com.sunyard.woopay.credit.dto.open.entity.SettleAcct;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "个人进件申请")
public class CusApplicationsReq implements ApiReqContentDto {

	@ApiModelProperty(value="请求唯一编号")
	private String reqApplyId;

	@ApiModelProperty(value="证件信息")
	private IdCard idCard;

	@ApiModelProperty(value="手机号码")
	private String mobileNumber;

	@ApiModelProperty(value="绑定账户信息")
	private SettleAcct settleAcct;

	@ApiModelProperty(value="短信验证码")
	private String smsCode;

	@ApiModelProperty(value="交易授权码")
	private String password;

	@ApiModelProperty(value="系统Id")
	private String bizSysId;

	@ApiModelProperty(value="用户Id")
	private String bizUserId;

	@ApiModelProperty(value="是否设置为默认收款户")
	private String defaultFlag;

	@ApiModelProperty(value="账户路由编号")
	private String accountRouteId;

	@ApiModelProperty(value="自定义参数")
	private Object metadata;
	@Override
	public void validateParam() {

		if(StringUtils.isEmpty(reqApplyId)){
			throw IntoException.REQ_APPLY_ID_NO_DATA;
		}
		if(StringUtils.isEmpty(mobileNumber)){
			throw IntoException.MOBILE_NUMBER_NO_DATA;
		}
		settleAcct.validateParam();
		if(StringUtils.isEmpty(bizSysId)){
			throw IntoException.BIZ_SYS_ID_NO_DATA;
		}
		if(StringUtils.isEmpty(bizUserId)){
			throw IntoException.BIZ_USER_ID_NO_DATA;
		}
		if(StringUtils.isEmpty(smsCode)){
			throw IntoException.SMS_CODE_NO_DATA;
		}
		if(StringUtils.isEmpty(password)){
			throw IntoException.PASSWORD_NO_DATA;
		}
		if(StringUtils.isEmpty(defaultFlag)){
			throw IntoException.DEFAULT_FLAG_NO_DATA;
		}
		if(StringUtils.isEmpty(accountRouteId)){
			throw IntoException.ACCOUNT_ROUTE_ID_NO_DATA;
		}
		if(!ValidatorUtil.isMobile(mobileNumber)){
			IntoException.noLegal("手机号码",mobileNumber);
		}
		idCard.validateParam();
		settleAcct.validateParam();
	}
}
