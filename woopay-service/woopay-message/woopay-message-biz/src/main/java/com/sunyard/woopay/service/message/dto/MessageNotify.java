package com.sunyard.woopay.service.message.dto;

import com.kuye.chydan.service.message.dto.EventParam;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/4/12 9:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageNotify implements Serializable {
    /**
     * 消息通知任务
     */
    private NotifyTask notifyTask;

    /**
     * 消息事件
     */
    private MessageEvent messageEvent;

	/**
	 * 事件内容
	 */
	private String eventContent;

	/**
	 * 事件参数
	 */
	private EventParam eventParam;

	/**
	 * 模板内容
	 */
	private Map<String,Object> templateParam;

	/**
	 * 发送到目标地址的请求报文
	 */
	private String reqContent;

	/**
	 * 通知目标地址返回的响应报文
	 */
	private String respContent;

 	/**
     * 已通知次数
     */
    private int notifyCount;

    public MessageNotify(NotifyTask notifyTask, MessageEvent messageEvent, MessageNotifyRequestDto messageNotifyRequestDto) {
        this.notifyTask = notifyTask;
        this.messageEvent = messageEvent;
        this.eventContent = messageNotifyRequestDto.getEventContent();
        this.eventParam = messageNotifyRequestDto.getEventParam();
        this.templateParam = messageNotifyRequestDto.getEventParam().getTemplateParam();
        this.notifyCount = 0;
    }

    /**
     * 是否首次读取到该消息
     *
     * @return
     */
    public boolean isFirst() {
        return notifyCount == 0;
    }

		public MessageNotify(NotifyTask notifyTask, MessageEvent messageEvent, MessageNotifyRequestDto messageNotifyRequestDto, Integer notifyCount) {
		this.notifyTask = notifyTask;
		this.messageEvent = messageEvent;
		this.eventContent = messageNotifyRequestDto.getEventContent();
		this.eventParam = messageNotifyRequestDto.getEventParam();
		this.templateParam = messageNotifyRequestDto.getEventParam().getTemplateParam();
		this.notifyCount = notifyCount;
	}
}
