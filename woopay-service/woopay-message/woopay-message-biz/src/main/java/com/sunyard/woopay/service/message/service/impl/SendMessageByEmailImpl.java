package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.JsonUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.service.message.dto.EmailUserDto;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.enums.BizExceptionEnum;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import com.sunyard.woopay.service.message.util.MailUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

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

	@Resource
	private SendMessageService sendMessageService;
	@Resource
	private OssService ossService;

	@Value("${email.attachFilePath}")
	private String attachFilePath;

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		MessageNotifyResult result = new MessageNotifyResult(false,"邮件发送失败！");
		try{
			log.info("开始进入发送邮件流程...");
			//邮件主题
			String subject = StringUtils.dealTemplate(messageNotify.getMessageEvent().getEmailTemplate().getSubject(),messageNotify.getEventParam().getTemplateParam());
			//开始组装发送的邮件内容
			String fileName = messageNotify.getNotifyTask().getContent();
			String emailContent = StringUtils.dealTemplate(messageNotify.getMessageEvent().getEmailTemplate().getEmailTemplateContent(),messageNotify.getEventParam().getTemplateParam());
			messageNotify.getNotifyTask().setContent(emailContent);
			messageNotify.setReqContent("主题：{"+subject+"},消息内容：{"+emailContent+"}");
			//获取收件人信息
			EmailUserDto emailUserDto = JsonUtil.jsonStrToBean(messageNotify.getEventParam().getAddress(),EmailUserDto.class);
			if(emailUserDto == null || emailUserDto.getSenderList().size()==0){
				log.error("邮件编号为：{}的发送人员信息未配置！",messageNotify.getMessageEvent().getEmailTemplateId());
				return new MessageNotifyResult(false,"邮件编号为：{"+ messageNotify.getMessageEvent().getEmailTemplateId()+"}的人员信息未配置！");
			}
			String[] sendUsers = new String[emailUserDto.getSenderList().size()];
			for(int i=0;i<emailUserDto.getSenderList().size();i++){
				sendUsers[i] = emailUserDto.getSenderList().get(i).getEmail();
			}
			if(emailUserDto.getCcList().size()>0){
				String[] ccUsers = new String[emailUserDto.getCcList().size()];
				for(int j=0;j<emailUserDto.getSenderList().size();j++){
					ccUsers[j] = emailUserDto.getCcList().get(j).getEmail();
				}
				log.info("邮件发送相关参数：标题:{},邮件内容：{}，收件人：{}，抄送人：{}",subject,emailContent,sendUsers,ccUsers);
				messageNotify.getNotifyTask().setDestination(JsonUtil.beanToJsonAsStr(sendUsers)+JsonUtil.beanToJsonAsStr(ccUsers));
				MailUtils.sendText(subject,emailContent,sendUsers,ccUsers);
			}else {
				log.info("邮件发送相关参数：标题:{},邮件内容：{}，收件人：{}",subject,emailContent,sendUsers);
				messageNotify.getNotifyTask().setDestination(JsonUtil.beanToJsonAsStr(sendUsers));
				if("EventId_00037".equals(messageNotify.getMessageEvent().getEventId())){
					MailUtils.sendHtml(subject,emailContent,sendUsers);
				}else if("EventId_00052".equals(messageNotify.getMessageEvent().getEventId())){
					//发送商城订单到店员
					//取订单文件
					log.info("文件名{}",fileName);
					if( StringUtils.isEmpty(fileName)){
						log.error("事件:{}发送订单,订单明细文件为空!",messageNotify.getMessageEvent().getEventId());
						throw new MessageNotifyException(BizExceptionEnum.ATTACH_NOT_EXIST.getCode(),BizExceptionEnum.ATTACH_NOT_EXIST.getMsg());
					}
					//TODO 没有检查文件是否存在的方法
					//从OSS上下载文件
					File tmpFile = ossService.download(fileName,attachFilePath) ;
					if(0 == tmpFile.length()){
						log.error("事件:{}发送订单,下载文件失败，文件名{}!",messageNotify.getMessageEvent().getEventId(),fileName);
						throw new MessageNotifyException(BizExceptionEnum.ATTACH_NOT_EXIST.getCode(),BizExceptionEnum.ATTACH_NOT_EXIST.getMsg());
					}
					Map<String ,File > attachFiles = new HashMap<>();
					attachFiles.put(tmpFile.getName(),tmpFile);
					//带附件发送
					MailUtils.sendHtml(subject,emailContent,null,attachFiles,null,null,sendUsers);
				}else{
					MailUtils.sendText(subject,emailContent,sendUsers);
				}
			}
			log.info("邮件发送成功...");
			result =new MessageNotifyResult(true,"邮件发送成功！");
			messageNotify.setRespContent("邮件发送成功!");
		}catch (Exception e){
            log.error("邮件发送出现异常！异常原因：{}",e);
			messageNotify.setRespContent("邮件发送失败!失败原因{"+e.toString().substring(0,1028)+"}");
		}
		return sendMessageService.dealSendResult(result,messageNotify);
	}



}
