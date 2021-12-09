package com.sunyard.woopay.service.channel.dto.notify;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName UserSignNotifyDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.notify
 * @Description: 用户签约成功后台通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/9 16:40
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "退款结果通知")
public class UserSignNotifyDto {

	@ApiModelProperty(value = "申请流水号")
	private String applyNo;
	@ApiModelProperty(value = "状态：20=签约成功")
	private String status;
	@ApiModelProperty(value = "通过时间 格式：yyyyMMddHHmmssSSS")
	private String signTime;
	@ApiModelProperty(value = "签约手机号")
	private String phoneNumber;
}
