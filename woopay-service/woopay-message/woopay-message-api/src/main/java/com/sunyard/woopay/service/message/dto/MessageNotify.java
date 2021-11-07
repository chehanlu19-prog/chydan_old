package com.sunyard.woopay.service.message.dto;

import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyTask;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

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
    private MessageEventNotifyTask messageEventNotifyTask;

    /**
     * 消息事件
     */
    private MessageEvent messageEvent;

    /**
     * 已通知次数
     */
    private int notifyCount;

    public MessageNotify(MessageEventNotifyTask messageEventNotifyTask, MessageEvent messageEvent) {
        this.messageEventNotifyTask = messageEventNotifyTask;
        this.messageEvent = messageEvent;
    }

    /**
     * 是否首次读取到该消息
     *
     * @return
     */
    public boolean isFirst() {
        return notifyCount == 0;
    }
}
