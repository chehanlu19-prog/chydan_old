package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.core.util.NumberUtil;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.message.constant.enums.NotifyResultEnum;
import com.sunyard.woopay.service.message.constant.enums.RetryTypeEnum;
import com.sunyard.woopay.service.message.constant.enums.TaskDealResultEnum;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.NotifyLog;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.factory.ServiceComFactory;
import com.sunyard.woopay.service.message.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author Nemo
 * @description 发送消息
 * @createTime 2021/4/15 9:42
 */
@Slf4j
@Service
public class SendMessageServiceImpl implements SendMessageService {

    @Autowired
    private NotifyLogService notifyLogService;

    @Autowired
    private NotifyTaskService notifyTaskService;

    @Autowired
    private Sequence sequence;

	@Autowired
	private ServiceComFactory serviceFactory;

	@Autowired
	private EncryptRuleService encryptRuleService;

	@Autowired
	private SignRuleService signRuleService;



	@Override
    public MessageNotifyResult dealSendResult(MessageNotifyResult result, MessageNotify messageNotify) {
		if (result == null) {
			result = new MessageNotifyResult(false, "通知消息发送失败");
		}
		// 记录发送日志
		recordLog(messageNotify, result);
		// 根据通知消息结果更新任务状态
		updateTaskStatus(messageNotify, result);

		//验签
		boolean signResult = signRuleService.validateSign(messageNotify.getMessageEvent().getSignRule(),result.getReturnMessage());
		if (!signResult) {
			throw new MessageNotifyException("validateSign_fail","验签失败");
		}
		//解密
		String resultJsonStr = encryptRuleService.decryptRespParam(messageNotify.getEventParam().getSignRSAParam(),messageNotify.getMessageEvent().getEncryptRule(),result.getReturnMessage());
		result.setReturnMessage(resultJsonStr);
		return result;
    }

    private void updateTaskStatus(MessageNotify messageNotify, MessageNotifyResult result) {
		NotifyTask notifyTask = messageNotify.getNotifyTask();
		if(result.isResult()){
			notifyTask.setResult(TaskDealResultEnum.NOTIFY_SUCCESS.getCode());
			notifyTask.setMsg(TaskDealResultEnum.NOTIFY_SUCCESS.getMsg());
		}else{
			notifyTask.setResult(TaskDealResultEnum.NOTIFY_FAIL.getCode());
			notifyTask.setMsg(TaskDealResultEnum.NOTIFY_FAIL.getMsg());
		}
		notifyTask.setUpdatedTime(LocalDateTime.now());
		notifyTaskService.updateById(notifyTask);
    }

    private void recordLog(MessageNotify messageNotify, MessageNotifyResult result) {
        NotifyLog log = new NotifyLog();
        log.setLogId(sequence.nextNo());
        log.setEventId(messageNotify.getMessageEvent().getEventId());
        log.setTaskId(messageNotify.getNotifyTask().getTaskId());
        log.setNotifyAddr(messageNotify.getNotifyTask().getDestination());
        log.setReqContent(messageNotify.getReqContent());
        log.setRespContent(messageNotify.getRespContent());
        log.setDestination(messageNotify.getMessageEvent().getEventDescription());
        log.setNotifyDate(DateUtils.getDate());
        log.setNotifyTime(DateUtils.getTime());
        log.setResult(NotifyResultEnum.NOTIFY_FAIL.getCode());
		log.setMsg(NotifyResultEnum.NOTIFY_FAIL.getMsg());
		if (result.isResult()) {
			log.setResult(NotifyResultEnum.NOTIFY_SUCCESS.getCode());
			log.setMsg(NotifyResultEnum.NOTIFY_SUCCESS.getMsg());
		}
		//日志中该字段暂存请求参数
		log.setMetaData(messageNotify.getNotifyTask().getTaskParam());
		log.setCreatedTime(LocalDateTime.now());
		log.setUpdatedTime(LocalDateTime.now());
        notifyLogService.save(log);
    }

    @Override
    public boolean retry(MessageNotify messageNotify) {
        String isRetry = messageNotify.getMessageEvent().getRetryRule().getIsRetry();
        return !StringUtils.equalsIgnoreCase(isRetry, RetryTypeEnum.NO_RETRY.getCode());
    }

    @Override
    public int getNextNotifyTime(MessageNotify messageNotify) {
        String isRetry = messageNotify.getMessageEvent().getRetryRule().getIsRetry();
        String retryRule = messageNotify.getMessageEvent().getRetryRule().getRetryRule();
        switch (isRetry) {
			case "A":
				//固定间隔重试
                return NumberUtil.parseInt(retryRule);
            case "B":
				//指定间隔重试
                String[] rule = retryRule.split(",");
                return NumberUtil.parseInt(rule[messageNotify.getNotifyCount() - 1]);
			case "C":
				//设置间隔公式:暂未处理
				return 10000;
            default:
                return 10000;
        }
    }

    @Override
    public boolean failTask(NotifyTask task) {
        task.setResult(TaskDealResultEnum.NOTIFY_FAIL.getCode());
        task.setMsg("超出通知次数");
		task.setUpdatedTime(LocalDateTime.now());
        return notifyTaskService.updateById(task);
    }

	/**
	 * 是否剩余重试次数
	 * @param messageNotify
	 * @return
	 */
	@Override
    public boolean retryCountResidue(MessageNotify messageNotify) {
        String isRetry = messageNotify.getMessageEvent().getRetryRule().getIsRetry();
        switch (isRetry) {
            case "A":
                return messageNotify.getNotifyCount() - 1 < messageNotify.getMessageEvent().getRetryRule().getRetryUpperLimit();
            case "B":
                String retryRule = messageNotify.getMessageEvent().getRetryRule().getRetryRule();
                String[] rule = retryRule.split(",");
                return messageNotify.getNotifyCount() - 1 < rule.length;
            default:
                return false;
        }
    }
}
