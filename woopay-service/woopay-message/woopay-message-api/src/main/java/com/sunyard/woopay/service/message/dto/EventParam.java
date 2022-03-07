package com.sunyard.woopay.service.message.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 任务参数
 * @date 2022-01-10 13:44:21
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "任务参数")
public class EventParam implements Serializable {

	@ApiModelProperty(value="目标地址")
	private String address;

	@ApiModelProperty(value="通知事件类型 ：1-常规通知  2-异常通知（当为异常通知时必输2）")
	private String eventType;

	@ApiModelProperty(value="RSA密钥参数")
	private SignRSAParam signRSAParam;

	@ApiModelProperty(value="短信模板参数")
	private Map<String,Object> templateParam;

	@ApiModelProperty(value="微信相关参数")
	private WechatParam wechatParam;


}
