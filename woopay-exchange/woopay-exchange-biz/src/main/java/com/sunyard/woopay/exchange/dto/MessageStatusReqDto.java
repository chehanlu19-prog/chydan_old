package com.sunyard.woopay.exchange.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @author taoye
 * @version 1.0
 * @desc 短信平台通知拆蛋⽅短信通知结果状态dto
 * @date 2022/7/14 14:36
 */
@Data
@ApiModel(value = "短信平台通知拆蛋⽅短信通知结果状态dto")
public class MessageStatusReqDto implements ApiReqContentDto {

	@NotNull
	@MaxLength(64)
	@JSONField(name = "task_no")
	@ApiModelProperty(value = "任务编号")
	private String taskNo;

	@NotNull
	@JSONField(name = "status_message")
	@ApiModelProperty(value = "状态")
	private String statusMessage;

	@NotNull
	@JSONField(name = "message_info")
	@ApiModelProperty(value = "状态码释义")
	private String messageInfo;


	@NotNull
	@ApiModelProperty(value = "手机号")
	private String mobile;

	@NotNull
	@JSONField(name = "send_time")
	@ApiModelProperty(value = "时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private String sendTime;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
