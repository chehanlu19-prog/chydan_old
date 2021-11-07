package com.sunyard.woopay.service.message.service;

import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyTask;

/**
 * 发送消息
 *
 * @author zhangxin
 */
public interface SendMessageService {

    /**
     * 发送消息到外部服务
     *
     * @param messageNotify
     * @return
     */
    MessageNotifyResult sendOut(MessageNotify messageNotify);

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
    boolean failTask(MessageEventNotifyTask task);

    /**
     * 是否剩余重试次数
     *
     * @param messageNotify
     * @return
     */
    boolean retryCountResidue(MessageNotify messageNotify);
}
