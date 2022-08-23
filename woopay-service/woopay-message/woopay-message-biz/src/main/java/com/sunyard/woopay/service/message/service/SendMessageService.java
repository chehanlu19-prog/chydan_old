package com.sunyard.woopay.service.message.service;

import com.kuye.chydan.service.message.dto.MessageNotifyDto;
import com.kuye.chydan.service.message.dto.MessageNotifyResult;
import com.kuye.chydan.service.message.dto.NotifyTaskDto;
import com.sunyard.woopay.service.message.entity.NotifyTask;

/**
 * 发送消息
 *
 * @author zhangxin
 */
public interface SendMessageService {

	/**
	 * 处理消息发送结果
	 * @param result
	 * @param messageNotify
	 * @return
	 */
	MessageNotifyResult dealSendResult(MessageNotifyResult result, MessageNotifyDto messageNotify);

    /**
     * 判断是否重发
     *
     * @param messageNotify
     * @return
     */
    boolean retry(MessageNotifyDto messageNotify);

    /**
     * 获取下次通知时间间隔
     *
     * @param messageNotify
     * @return
     */
    int getNextNotifyTime(MessageNotifyDto messageNotify);

    /**
     * 设置通知任务为失败
     *
     * @param task
     * @return
     */
    boolean failTask(NotifyTaskDto task);

    /**
     * 是否剩余重试次数
     *
     * @param messageNotify
     * @return
     */
    boolean retryCountResidue(MessageNotifyDto messageNotify);
}
