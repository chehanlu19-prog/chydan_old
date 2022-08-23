package com.sunyard.woopay.service.message.manager;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.service.message.dto.EmailUserDto;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.message.dto.MessageNotifyResponseDto;
import com.kuye.chydan.service.message.dto.UserInfoDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.entity.UserInfo;
import com.sunyard.woopay.service.message.enums.*;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.service.EncryptRuleService;
import com.sunyard.woopay.service.message.service.MessageEventService;
import com.sunyard.woopay.service.message.service.NotifyTaskService;
import com.sunyard.woopay.service.message.service.SignRuleService;
import com.sunyard.woopay.service.message.service.util.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
	private EncryptRuleService encryptRuleService;

	@Autowired
	private SignRuleService signRuleService;

	@Autowired
	private UserInfoService userInfoService;

    @Autowired
    private Sequence sequence;

    /**
     * 受理消息
     * @param messageNotifyRequest
     * @return
     */
    public MessageNotifyResponseDto postMessage(MessageNotifyRequestDto messageNotifyRequest) {
    	String reqJson = JSONUtil.toJsonStr(messageNotifyRequest);
        log.info("=================》收到内部服务消息通知发送请求:{}", reqJson);
        // 参数校验
        messageNotifyRequest.validateParam();
        // 查询事件信息
        MessageEvent messageEvent = messageEventService.findOne(messageNotifyRequest.getEventId());
        if(messageEvent == null){
        	throw new MessageNotifyException(BizExceptionEnum.MESSAGEEVENT_NO_ERROR);
		}
        log.info("根据事件编号：{}查询到事件信息:{}", messageNotifyRequest.getEventId(),JSONUtil.toJsonStr(messageEvent));
        // 业务校验
        verifyLegality(messageNotifyRequest, messageEvent);
        //加密处理
		String enventContent = encryptRuleService.encryptReqParam(messageNotifyRequest.getEventParam().getSignRSAParam(),messageEvent.getEncryptRule(),messageNotifyRequest.getEventContent());
		//签名处理
		enventContent = signRuleService.sign(messageEvent.getSignRule(),enventContent);
		//更新消息请求内容
		messageNotifyRequest.setEventContent(enventContent);
        // 组装通知任务
		NotifyTask task = pack(messageNotifyRequest,messageEvent,enventContent);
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



	private NotifyTask pack(MessageNotifyRequestDto messageNotifyRequest, MessageEvent messageEvent, String messageContent) {
		NotifyTask task = new NotifyTask();
        task.setTaskId(sequence.nextNo());
        task.setEventId(messageEvent.getEventId());
        //暂存消息发送调用方的请求内容
        task.setTaskParam(JSONUtil.toJsonStr(messageNotifyRequest));
        task.setContent(messageContent);
		//目标地址
        task.setDestination(messageNotifyRequest.getEventParam().getAddress());
        task.setResult(TaskDealResultEnum.UNEXECUTETED.getCode());
        task.setMsg(TaskDealResultEnum.UNEXECUTETED.getMsg());
        task.setSendCnt(0);
		task.setCreatedTime(LocalDateTime.now());
		task.setUpdatedTime(LocalDateTime.now());
        return task;
    }

    private void verifyLegality(MessageNotifyRequestDto messageNotifyRequest, MessageEvent messageEvent) {
        // 事件编号是否存在
        if (messageEvent == null) {
            throw new MessageNotifyException(ParamExceptionEnum.ILLEGAL_EVENT_ID);
        }
		if(messageEvent.getEmailTemplate()==null){
			throw new MessageNotifyException("emailTemplate_no_error","邮件模板未配置");
		}
		if(messageEvent.getRouteRule()==null){
			throw new MessageNotifyException("routeRule_no_error","路由规则未配置");
		}
        //邮件通知，则请求通知地址数据库配置，无需调用方传递
        if(RouteTypeEnum.EMAIL.getCode().equals(messageEvent.getRouteRule().getRouteComponent())){
            //1. 将邮件接收人信息暂存到address中
			EmailUserDto emailUserDto = new EmailUserDto();
			List<UserInfo> senUserInfoList = userInfoService.selectUserListByTemplateId(messageEvent.getEmailTemplate().getEmailTemplateId(),UserTypeEnum.SENDER.getCode());
			List<UserInfo> ccUserInfoList = userInfoService.selectUserListByTemplateId(messageEvent.getEmailTemplate().getEmailTemplateId(),UserTypeEnum.CC.getCode());
			List<UserInfoDto> senUserInfoDtos = new ArrayList<>();
			List<UserInfoDto> ccUserInfoDtos = new ArrayList<>();
			BeanUtils.copyProperties(senUserInfoList,senUserInfoDtos);
			BeanUtils.copyProperties(ccUserInfoList,ccUserInfoDtos);

			emailUserDto.setSenderList(senUserInfoDtos);
			emailUserDto.setCcList(ccUserInfoDtos);
			String userStr = JSONUtil.toJsonStr(emailUserDto);
			messageNotifyRequest.getEventParam().setAddress(userStr);
		}
		if(messageEvent.getRouteRule()==null){
			throw new MessageNotifyException("routeRule_no_error","路由规则未配置");
		}
        // 动态路由目标, 必须通过接口发送目标地址
        if (StringUtils.equalsIgnoreCase(messageEvent.getRouteRule().getRouteType(), RouteAddrType.DYNAMIC.getCode())
				&& (messageNotifyRequest.getEventParam()==null ||
				(messageNotifyRequest.getEventParam()!=null && StringUtils.isEmpty(messageNotifyRequest.getEventParam().getAddress())))) {
            throw new MessageNotifyException(ParamExceptionEnum.LACK_DESTINATION);
        }

		//检验各消息规则配置
		if(messageEvent.getDataRule()==null){
			throw new MessageNotifyException("dataRule_no_error","数据规则未配置");
		}
		if(messageEvent.getSignRule()==null){
			throw new MessageNotifyException("signRule_no_error","签名规则未配置");
		}

		if(messageEvent.getSmsTemplate()==null){
			throw new MessageNotifyException("smsTemplate_no_error","短息模板规则未配置");
		}
		if(messageEvent.getRetryRule()==null){
			throw new MessageNotifyException("retryRule_no_error","重试模板规则未配置");
		}

    }
}
