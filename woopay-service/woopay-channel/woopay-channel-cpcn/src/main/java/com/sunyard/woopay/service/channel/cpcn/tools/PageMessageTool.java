package com.sunyard.woopay.service.channel.cpcn.tools;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.UUID;

/**
 * @ClassName PageMessageTool
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.tools
 * @Description: 组装队列消息
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/8 20:21
 * @Version: V1.0
 */
public class PageMessageTool {

	/**
	 * 组装队列消息
	 * @param message
	 * @return
	 */
	public String pageMessageDto(String message) {
		MessageDto messageDto = new MessageDto();
		messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
		messageDto.setNotifyCount(0);
		messageDto.setCreateTime(DateUtils.getDateTime());
		messageDto.setMessageData(message);
		return JSONUtil.toJsonStr(messageDto);
	}
}
