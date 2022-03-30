package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 上上签返回Dto
 * @Auther: ali.lv
 * @create: 2022/03/28
 */
@Data
@ApiModel
public class BestSignRespDto {

	@ApiModelProperty(value="任务编号")
	private String taskId;

	@ApiModelProperty(value="申请状态")
	private String status;

	@ApiModelProperty(value="账号")
	private String account;

	@ApiModelProperty(value="状态描述")
	private String message;

	@ApiModelProperty(value="企业类型")
	private String userType;

	@ApiModelProperty(value="证书编号")
	private String cert;

	@ApiModelProperty(value="用户编号")
	private String userId;

	@ApiModelProperty(value="注册申请证书账号")
	private String applyId;

	@ApiModelProperty(value="证书编号")
	private String certId;

	@ApiModelProperty(value="证书主题，即该证书代表的个人或企业的名称等信息")
	private String subjectDN;

	@ApiModelProperty(value="颁发机构")
	private String issuerDN;

	@ApiModelProperty(value="有效期开始时间")
	private String startTime;

	@ApiModelProperty(value="有效期截止时间")
	private String stopTime;

	@ApiModelProperty(value="吊销日期")
	private String revokedTime;

	@ApiModelProperty(value="吊销原因")
	private String revokedReason;

	@ApiModelProperty(value="申请状态码")
	private String applyStatus;

	@ApiModelProperty(value="状态描述")
	private String statusMsg;

	@ApiModelProperty(value="")
	private String serialNumber;

	@ApiModelProperty(value="")
	private String certHash;
}
