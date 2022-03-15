package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.JsonUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.constant.enums.EventTypeEnum;
import com.sunyard.woopay.service.message.constant.enums.UserTypeEnum;
import com.sunyard.woopay.service.message.dto.EmailUserDto;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.UserInfo;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import com.sunyard.woopay.service.message.util.MailUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 邮箱发送通知
 * @date 2022-01-11 19:46:47
 * @Version 1.0
 */
@Slf4j
@Service("SendMessageByRouteServiceEMAIL")
public class SendMessageByEmailImpl implements SendMessageByRouteService {

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		try{
			log.info("开始进入发送邮件流程...");
			//邮件主题
			String subject = messageNotify.getMessageEvent().getEmailTemplate().getSubject();
			//开始组装发送的邮件内容
			String emailContent = StringUtils.dealTemplate(messageNotify.getMessageEvent().getEmailTemplate().getEmailTemplateContent(),messageNotify.getEventParam().getTemplateParam());
			//获取收件人信息
			List<UserInfo> userInfos = JSONUtil.toList(messageNotify.getEventParam().getAddress(),UserInfo.class);
			if(userInfos==null || userInfos.size()==0){
				log.error("邮件编号为：{}的发送人员信息未配置！",messageNotify.getMessageEvent().getEmailTemplateId());
				return new MessageNotifyResult(false,"邮件编号为：{"+ messageNotify.getMessageEvent().getEmailTemplateId()+"}的人员信息未配置！");
			}
			EmailUserDto emailUserDto = dealUserInfos(userInfos);
			String[] sendUsers = new String[emailUserDto.getSenderList().size()];
			String[] ccUsers = new String[emailUserDto.getCcList().size()];
			for(int i=0;i<emailUserDto.getSenderList().size();i++){
				sendUsers[i] = emailUserDto.getSenderList().get(i).getEmail();
			}
			for(int j=0;j<emailUserDto.getSenderList().size();j++){
				ccUsers[j] = emailUserDto.getCcList().get(j).getEmail();
			}
			if(sendUsers.length ==0){
				log.error("邮件编号为：{}的发送人员信息未配置！",messageNotify.getMessageEvent().getEmailTemplateId());
				return new MessageNotifyResult(false,"邮件编号为：{"+ messageNotify.getMessageEvent().getEmailTemplateId()+"}的收件人员信息未配置！");
			}
			if(ccUsers.length ==0){
				MailUtils.sendText(subject,emailContent,sendUsers);
			}else{
				MailUtils.sendText(subject,emailContent,sendUsers,ccUsers);
			}
			log.info("邮件发送成功...");
			return new MessageNotifyResult(true,"邮件发送成功！");
		}catch (Exception e){
            log.error("邮件发送出现异常！异常原因：{}",e);
			return new MessageNotifyResult(false,"邮件发送失败！");
		}
	}


	private EmailUserDto dealUserInfos(List<UserInfo> userInfos) {
		EmailUserDto emailUserDto = new EmailUserDto();
		if(userInfos.size()==0){
			return emailUserDto;
		}
		List<UserInfo> userInfos1 = new ArrayList<>();
		List<UserInfo> userInfos2 = new ArrayList<>();
		for(int i=0;i<userInfos.size();i++){
			if(UserTypeEnum.SENDER.getCode().equals(userInfos.get(i).getUserType())){
				userInfos1.add(userInfos.get(i));
				emailUserDto.setSenderList(userInfos1);
			}else if(UserTypeEnum.CC.getCode().equals(userInfos.get(i).getUserType())){
				userInfos2.add(userInfos.get(i));
				emailUserDto.setCcList(userInfos2);
			}
		}
		return emailUserDto;
	}
}
