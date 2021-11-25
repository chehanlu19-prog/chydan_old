package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:风控（准入）
 * @Auther: li.xiang
 * @create: 2021/11/24
 */
@Data
@ApiModel
public class AccessReqDto extends ApiRespContentDto {

	@ApiModelProperty("业务流水号")
	private String requestNo;

	@ApiModelProperty("渠道编号")
	private String channelNo;

	@ApiModelProperty("交易类型")
	private String scene;

	@ApiModelProperty("证件号码")
	private String idNo;

	@ApiModelProperty("客户姓名")
	private String customerName;

	@ApiModelProperty("手机号码")
	private String mobile;

	@ApiModelProperty("IMEI设备识别码")
	private String imei;

	@ApiModelProperty("用户IP地址")
	private String ip;

	@ApiModelProperty("登录时间")
	private String loginTime;

	@ApiModelProperty("当日密码错误次数")
	private String passwordErrorNum;

	@ApiModelProperty("当日验证码错误次数")
	private String msgErrorNum;

	@ApiModelProperty("当日验证码超时次数")
	private String msgTimeoutNum;



}
