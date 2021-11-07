package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyLog;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyTask;
import com.sunyard.woopay.service.message.entity.MessageEventRouteParam;
import com.sunyard.woopay.service.message.service.MessageEventNotifyLogService;
import com.sunyard.woopay.service.message.service.MessageEventNotifyTaskService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author Nemo
 * @description 发送消息
 * @createTime 2021/4/15 9:42
 */
@Slf4j
@Service
public class SendMessageServiceImpl implements SendMessageService {

    @Autowired
    private MessageEventNotifyLogService messageEventNotifyLogService;

    @Autowired
    private MessageEventNotifyTaskService messageEventNotifyTaskService;

    @Autowired
    private Sequence sequence;

    @Override
    public MessageNotifyResult sendOut(MessageNotify messageNotify) {
        // 发送规则
        MessageEventRouteParam routeParam = messageNotify.getMessageEvent().getRouteParam();
        MessageNotifyResult result = null;
        // 发送消息
        switch (routeParam.getRouteComponent()) {
            case "http":
                result = sendOutHttp(messageNotify.getMessageEventNotifyTask());
                break;
            case "https":
                result = sendOutHttp(messageNotify.getMessageEventNotifyTask());
                break;
            default:
                result = null;
                break;
        }
        if (result == null) {
            result = new MessageNotifyResult(false, "消息发送失败");
        }
        messageNotify.setNotifyCount(messageNotify.getNotifyCount() + 1);
        // 判断是否正常收到应答
        if (result.isResult() && messageNotify.getMessageEvent().getBasicParam().getWaitResponse() == 1) {
            log.info("返回信息:{}", result.getReturnMessage());
            if (!JSONUtil.isJson(result.getReturnMessage())) {
                result.setResult(false);
            } else {
                JSONObject response = JSONUtil.parseObj(result.getReturnMessage());
                String resultMsg = (String) response.get("result");
                result.setResult(StringUtils.equalsIgnoreCase(resultMsg, "S"));
            }
        }
        // 记录发送日志
        recordLog(messageNotify, result);
        // 如果发送成功 更新任务状态
        if (result.isResult()) {
            updateTaskStatus(messageNotify.getMessageEventNotifyTask(), result);
        }
        // 是否回写内部系统,通过配置获取feign, feign统一继承一个接口, 接口提供执行方法
        return result;
    }

    private void updateTaskStatus(MessageEventNotifyTask messageEventNotifyTask, MessageNotifyResult result) {
        messageEventNotifyTask.setResult("D");
        messageEventNotifyTask.setResultDescription(result.getReturnMessage());
        messageEventNotifyTaskService.updateById(messageEventNotifyTask);
    }

    private void recordLog(MessageNotify messageNotify, MessageNotifyResult result) {
        MessageEventNotifyLog log = new MessageEventNotifyLog();
        log.setLogId(sequence.nextNo());
        log.setEventId(messageNotify.getMessageEventNotifyTask().getEventId());
        log.setSystemId(messageNotify.getMessageEventNotifyTask().getSystemId());
        log.setTaskId(messageNotify.getMessageEventNotifyTask().getTaskId());
        Date current = new Date();
        log.setNotifyDate(DateUtil.format(current, "yyyyMMdd"));
        log.setNotifyTime(DateUtil.format(current, "HHmmss"));
        log.setResult("F");
        if (result.isResult()) {
            log.setResult("S");
        }
        log.setDestination(messageNotify.getMessageEventNotifyTask().getDestination());
        messageEventNotifyLogService.save(log);
    }

    private MessageNotifyResult sendOutHttp(MessageEventNotifyTask messageEventNotifyTask) {
        // 发送数据
        String sendData = messageEventNotifyTask.getContent();
        // 发送地址
        String sendUrl = messageEventNotifyTask.getDestination();

        MessageNotifyResult result = null;
        try {
            // 执行发送
            String responseMsg = HttpUtil.post(sendUrl, sendData);
            result = new MessageNotifyResult(true, responseMsg);
        } catch (Exception e) {
            log.error("发送http消息通知出现异常:{}", sendData, e);
            result = new MessageNotifyResult(false, e.getMessage());
        }
        return result;
    }

    @Override
    public boolean retry(MessageNotify messageNotify) {
        String isRetry = messageNotify.getMessageEvent().getBasicParam().getIsRetry();
        return !StringUtils.equalsIgnoreCase(isRetry, "N");
    }

    @Override
    public int getNextNotifyTime(MessageNotify messageNotify) {
        String isRetry = messageNotify.getMessageEvent().getBasicParam().getIsRetry();
        String retryRule = messageNotify.getMessageEvent().getBasicParam().getRetryRule();
        switch (isRetry) {
            case "A":
                return NumberUtil.parseInt(retryRule);
            case "B":
                String[] rule = retryRule.split(",");
                return NumberUtil.parseInt(rule[messageNotify.getNotifyCount() - 1]);
            default:
                return 10000;
        }
    }

    @Override
    public boolean failTask(MessageEventNotifyTask task) {
        task.setResult("C");
        task.setResultDescription("超出通知次数");
        return messageEventNotifyTaskService.updateById(task);
    }

    @Override
    public boolean retryCountResidue(MessageNotify messageNotify) {
        String isRetry = messageNotify.getMessageEvent().getBasicParam().getIsRetry();
        switch (isRetry) {
            case "A":
                return messageNotify.getNotifyCount() - 1 < messageNotify.getMessageEvent().getBasicParam().getRetryUpperLimit();
            case "B":
                String retryRule = messageNotify.getMessageEvent().getBasicParam().getRetryRule();
                String[] rule = retryRule.split(",");
                return messageNotify.getNotifyCount() - 1 < rule.length;
            default:
                return false;
        }
    }
}
