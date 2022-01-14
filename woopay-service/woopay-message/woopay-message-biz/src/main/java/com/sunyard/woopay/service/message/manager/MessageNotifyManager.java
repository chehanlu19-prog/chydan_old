package com.sunyard.woopay.service.message.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.AES;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.exception.ApiException;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.common.sign.tool.SignServiceFactory;
import com.sunyard.woopay.service.message.constant.enums.BizException;
import com.sunyard.woopay.service.message.constant.enums.ParamException;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.service.EncryptRuleService;
import com.sunyard.woopay.service.message.service.MessageEventService;
import com.sunyard.woopay.service.message.service.NotifyTaskService;
import com.sunyard.woopay.service.message.service.SignRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/4/9 10:10
 */
@Slf4j
@Service
public class MessageNotifyManager {

    @Autowired
    private MessageEventService messageEventService;

    @Autowired
    private NotifyTaskService notifyTaskService;

    @Autowired
	private SignServiceFactory signServiceFactory;

    @Autowired
	private EncryptRuleService encryptRuleService;

	@Autowired
	private SignRuleService signRuleService;

    @Autowired
    private Sequence sequence;

    /**
     * 受理消息
     * @param messageNotifyRequest
     * @return
     */
    public MessageNotifyResponseDto postMessage(MessageNotifyRequestDto messageNotifyRequest) {
        log.info("收到消息通知请求:{}", JSONUtil.toJsonStr(messageNotifyRequest));
        // 参数校验
        messageNotifyRequest.validateParam();
        // 查询事件信息
		Long start = System.currentTimeMillis();
        MessageEvent messageEvent = messageEventService.findOne(messageNotifyRequest.getEventId());
		Long end = System.currentTimeMillis();
		Date date = new Date(end-start);
		log.info("=====================>查询时间：", DateUtils.format(date,DateUtils.STYLE_YYYYMMDDHHMMSS_24));
        if(messageEvent == null){
        	throw new MessageNotifyException(BizException.MESSAGEEVENT_NO_ERROR);
		}
        log.info("查询到事件信息:{}", JSONUtil.toJsonStr(messageEvent));
        // 业务校验
        verifyLegality(messageNotifyRequest, messageEvent);
        //是否加密校验
		Boolean isEncrypt = encryptRuleService.validateEncrypt(messageEvent);
        //获取发送消息内容
		String messageContent = messageNotifyRequest.getEventContent();
		if(isEncrypt){
			//需要加密
			messageContent = encryptRuleService.encrypt(JSONUtil.parseObj(messageContent),messageEvent.getEncryptRule(),messageNotifyRequest.getEventParam().getEncryptKey());
		}
		//是否签名校验
		Boolean isSign = signRuleService.validateSign(messageEvent);
		if(isSign){
			SignService signService = SignServiceFactory.getService(messageEvent.getSignRule().getSignType());
			//json字符串转化为map
			Map<String,String> contentMap = JSON.parseObject(messageContent,Map.class);
			// 签名
			String sign = signService.sign(AnnotationUtils.read(contentMap, SignField.class),new SignKeys());
			contentMap.put(messageNotifyRequest.getEventParam().getSignKey(),sign);
			log.info("SDK签名:{}", sign);
			messageContent = JSONUtil.toJsonStr(contentMap);
		}
        // 组装通知任务
		NotifyTask task = pack(messageNotifyRequest,messageEvent,messageContent);
        // 记录任务
        boolean result = notifyTaskService.save(task);
        if (!result) {
            return MessageNotifyResponseDto.failed();
        }
        // 异步处理任务
		notifyTaskService.execute(task, messageEvent,messageNotifyRequest);
        // 同步返回受理结果
        return MessageNotifyResponseDto.ok(task.getTaskId());
    }



	private NotifyTask pack(MessageNotifyRequestDto messageNotifyRequest, MessageEvent messageEvent,String messageContent) {
		NotifyTask task = new NotifyTask();
        task.setTaskId(sequence.nextNo());
        task.setEventId(messageEvent.getEventId());
        task.setTaskParam(JSONUtil.toJsonStr(messageNotifyRequest.getEventParam()));
        task.setContent(messageContent);
        task.setDestination(messageNotifyRequest.getEventParam().getAddress());//目标地址
        task.setResult("A");
        task.setMsg("未执行");
        task.setSendCnt(0);
		task.setMetaData(messageEvent.getDataRule().getMetaData());
		task.setCreatedTime(LocalDateTime.now());
		task.setUpdatedTime(LocalDateTime.now());
        return task;
    }

    private void verifyLegality(MessageNotifyRequestDto messageNotifyRequest, MessageEvent messageEvent) {
        // 事件编号是否存在
        if (messageEvent == null) {
            throw new MessageNotifyException(ParamException.ILLEGAL_EVENT_ID);
        }
        // 动态路由目标, 必须通过接口发送目标地址
        if (StringUtils.equalsIgnoreCase(messageEvent.getRouteRule().getRouteType(), "D")
				&& (messageNotifyRequest.getEventParam()==null ||
				(messageNotifyRequest.getEventParam()!=null && StringUtils.isEmpty(messageNotifyRequest.getEventParam().getAddress())))) {
            throw new MessageNotifyException(ParamException.LACK_DESTINATION);
        }
    }
}
