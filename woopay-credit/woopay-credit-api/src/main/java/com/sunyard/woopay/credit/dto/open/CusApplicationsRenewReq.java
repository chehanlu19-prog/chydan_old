package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.dto.open.entity.IdCard;
import com.sunyard.woopay.credit.dto.open.entity.SettleAcct;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class CusApplicationsRenewReq implements ApiReqContentDto {
	private String cusId;
	private String outRequestNo;
	private IdCard idCard;
	private String mobileNumber;
	private SettleAcct settleAcct;
	private String smsCode;

	@ApiModelProperty(value="平台单号")
	private String ApplyId;
	@ApiModelProperty(value="请求唯一编号")
	private String reqApplyId;
	@ApiModelProperty(value="用户Id")
	private String bizUserId;
	@ApiModelProperty(value="系统Id")
	private String bizSysId;
	@ApiModelProperty(value="是否设置为默认收款户")
	private String defaultFlag;
	@ApiModelProperty(value="账户路由编号")
	private String accountRouteId;

	@Override
	public void validateParam() {

	}
}
