package com.sunyard.woopay.service.message.service;

import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.NotifyTask;

import java.util.Map;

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
	MessageNotifyResult dealSendResult(MessageNotifyResult result,MessageNotify messageNotify);

    /**
     * 判断是否重发
     *
     * @param messageNotify
     * @return
     */
    boolean retry(MessageNotify messageNotify);

    /**
     * 获取下次通知时间间隔
     *
     * @param messageNotify
     * @return
     */
    int getNextNotifyTime(MessageNotify messageNotify);

    /**
     * 设置通知任务为失败
     *
     * @param task
     * @return
     */
    boolean failTask(NotifyTask task);

    /**
     * 是否剩余重试次数
     *
     * @param messageNotify
     * @return
     */
    boolean retryCountResidue(MessageNotify messageNotify);
}
