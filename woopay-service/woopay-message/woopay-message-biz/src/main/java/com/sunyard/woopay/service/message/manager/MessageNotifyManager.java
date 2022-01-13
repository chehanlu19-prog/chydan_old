package com.sunyard.woopay.service.message.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.message.constant.enums.ParamException;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyTask;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.service.MessageEventNotifyTaskService;
import com.sunyard.woopay.service.message.service.MessageEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    private MessageEventNotifyTaskService messageEventNotifyTaskService;

    @Autowired
    private Sequence sequence;

    /**
     * 受理消息
     *
     * @param messageNotifyRequest
     * @return
     */
    public MessageNotifyResponseDto postMessage(MessageNotifyRequestDto messageNotifyRequest) {
        log.info("收到消息通知请求:{}", JSONUtil.toJsonStr(messageNotifyRequest));
        // 参数校验
        messageNotifyRequest.validateParam();
        // 查询事件信息
        MessageEvent messageEvent = messageEventService.findOne(messageNotifyRequest.getEventId());
        log.info("查询事件信息:{}", JSONUtil.toJsonStr(messageEvent));
        // 业务校验
        verifyLegality(messageNotifyRequest, messageEvent);
        // 组装任务
        MessageEventNotifyTask task = pack(messageNotifyRequest, messageEvent);
        // 记录任务
        boolean result = messageEventNotifyTaskService.save(task);
        if (!result) {
            return MessageNotifyResponseDto.failed();
        }
        // 异步处理任务
        messageEventNotifyTaskService.execute(task, messageEvent);
        // 同步返回受理结果
        return MessageNotifyResponseDto.ok(task.getTaskId());
    }

    private MessageEventNotifyTask pack(MessageNotifyRequestDto messageNotifyRequest, MessageEvent messageEvent) {
        MessageEventNotifyTask task = new MessageEventNotifyTask();
        task.setTaskId(sequence.nextNo());
        task.setContent(messageNotifyRequest.getContent());
        task.setSystemId(messageNotifyRequest.getSystemId());
        String destination = messageNotifyRequest.getDestination();
        if (StringUtils.isEmpty(destination)) {
            destination = messageEvent.getRouteParam().getRouteDestination();
        }
        task.setDestination(destination);
        task.setEventId(messageEvent.getEventId());
        task.setResult("A");
        task.setResultDescription("未执行");
        return task;
    }

    private void verifyLegality(MessageNotifyRequestDto messageNotifyRequest, MessageEvent messageEvent) {
        // 事件编号是否存在
        if (messageEvent == null) {
            throw new MessageNotifyException(ParamException.ILLEGAL_EVENT_ID);
        }
        // 动态路由目标, 必须通过接口发送目标地址
        if (StringUtils.equalsIgnoreCase(messageEvent.getRouteParam().getRouteType(), "D") && StringUtils.isEmpty(messageNotifyRequest.getDestination())) {
            throw new MessageNotifyException(ParamException.LACK_DESTINATION);
        }
    }


}
