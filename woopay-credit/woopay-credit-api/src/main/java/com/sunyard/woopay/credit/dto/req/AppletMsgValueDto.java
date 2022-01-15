package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:小程序通知内容
 * @author: ali.lv
 * @create: 2021/12/6 3:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppletMsgValueDto {

	@ApiModelProperty("值")
	private String value;

	public static AppletMsgValueDto build(String value) {
		return new AppletMsgValueDto(value);
	}

}
