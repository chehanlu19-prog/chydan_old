package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.DataRule;
import com.sunyard.woopay.service.message.entity.NotifyLog;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.entity.RouteRule;
import com.sunyard.woopay.service.message.factory.ServiceComFactory;
import com.sunyard.woopay.service.message.service.*;

import lombok.extern.slf4j.Slf4j;


import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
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

	@Override
    public MessageNotifyResult dealSendResult(MessageNotifyResult result,MessageNotify messageNotify) {
		if (result == null) {
			result = new MessageNotifyResult(false, "通知消息发送失败");
		}
		messageNotify.setNotifyCount(messageNotify.getNotifyCount() + 1);
		// 判断是否正常收到应答，判定成功的方式: 0-通讯 1-返回值
		if (result.isResult()) {
			if("0".equals(messageNotify.getMessageEvent().getDataRule().getJudgeType())){
				//根据状态码判断响应结果


			}else if("1".equals(messageNotify.getMessageEvent().getDataRule().getJudgeType())){
				//根据返回值判断响应结果
				DataRule dataRule = messageNotify.getMessageEvent().getDataRule();
				if(StringUtils.isEmpty(dataRule.getRespDataKey())){
					//如果应答数据key为空,即直接返回响应结果
					if(result.getReturnMessage().equals(dataRule.getRespDataValue())){
						//返回成功
						result = new MessageNotifyResult(true,"消息发送成功！");
					}
				}else{
					//如果应答数据key不为空,即返回响应结果为json字符串
					if(JSONUtil.isJson(result.getReturnMessage())){
						JSONObject resJson = (JSONObject) JSONUtil.parse(result.getReturnMessage());
						if(resJson.containsKey(dataRule.getRespDataKey()) && resJson.get(dataRule.getRespDataKey()).equals(dataRule.getRespDataValue())){
							//返回成功
							result = new MessageNotifyResult(true,"消息发送成功！");
						}
					}

				}
			}
			log.info("返回信息:{}", result.getReturnMessage());
		}
		// 记录发送日志
		recordLog(messageNotify, result);
		// 如果发送成功 更新任务状态
		if (result.isResult()) {
			updateTaskStatus(messageNotify.getNotifyTask(), result);
		}


		//一. 数据规则
//		String dataType = messageNotify.getMessageEvent().getDataRule().getDataType();
//		String judgeType = messageNotify.getMessageEvent().getDataRule().getJudgeType();
//		if("0".equals(dataType)){
//			// JSON类型
//			if("0".equals(judgeType)){
//				//根据通讯状态码判断
//				HttpClient client = new DefaultHttpClient();
//
//				HttpGet httpGet = new HttpGet(messageNotify.getMessageEvent().getEventDescription());
//
//				HttpResponse resp = client.execute(httpGet);
//
//				int statusCode = resp.getStatusLine().getStatusCode();
//
//				if(200<=statusCode && statusCode<300){
//					//通讯成功
//					result.setResult(true);
//				}else{
//					//通讯失败
//					result.setResult(false);
//				}
//			}else{
//
//
//			}
//
//		}else if("1".equals(dataType)){
//			//String类型
//
//		}


		// 是否回写内部系统,通过配置获取feign, feign统一继承一个接口, 接口提供执行方法
		return result;
    }

    private void updateTaskStatus(NotifyTask notifyTask, MessageNotifyResult result) {
		notifyTask.setResult("D");
		notifyTask.setMsg(result.getReturnMessage());
		notifyTaskService.updateById(notifyTask);
    }

    private void recordLog(MessageNotify messageNotify, MessageNotifyResult result) {
        NotifyLog log = new NotifyLog();
        log.setLogId(sequence.nextNo());
        log.setEventId(messageNotify.getMessageEvent().getEventId());
        log.setTaskId(messageNotify.getNotifyTask().getTaskId());
        log.setReqContent(messageNotify.getEventContent());
        log.setRespContent(JSONUtil.toJsonStr(result));
        log.setDestination(messageNotify.getMessageEvent().getEventDescription());
        log.setNotifyDate(DateUtils.getDate());
        log.setNotifyTime(DateUtils.getTime());
        log.setResult("F");
		log.setMsg(result.getReturnMessage());
		if (result.isResult()) {
			log.setResult("S");
			log.setMsg("通知发送成功！");
		}
		log.setMetaData(messageNotify.getMessageEvent().getMetaData());
		log.setCreatedTime(LocalDateTime.now());
		log.setUpdatedTime(LocalDateTime.now());
        notifyLogService.save(log);
    }

    @Override
    public boolean retry(MessageNotify messageNotify) {
        String isRetry = messageNotify.getMessageEvent().getRetryRule().getIsRetry();
        return !StringUtils.equalsIgnoreCase(isRetry, "N");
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
        task.setResult("C");
        task.setMsg("超出通知次数");
        return notifyTaskService.updateById(task);
    }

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
