package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventParam;
import com.kuye.chydan.service.message.dto.MessageNotifyReqDto;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.order.dto.common.EmailInfoDto;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.MessageStatusReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

/**
 * @author taoye
 * @version 1.0
 * @desc 短信平台通知拆蛋⽅短信通知结果
 * @date 2022/7/14 15:00
 */
@Slf4j
@Service
public class MessageManager {

	@Autowired(required = false)
	private ChydanMessageNotifyFeign messageNotifyFeign;

	@Autowired
	private Environment env;

	/**
	 * 短信平台通知拆蛋⽅短信通知结果
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto messageStatusNotify(MessageStatusReqDto reqDto) {

		//预警邮件参数
		EmailInfoDto emailInfoDto = new EmailInfoDto();
		emailInfoDto.setParam(JSONObject.toJSONString(reqDto));
		String fileNameAndLine = getFileNameAndLine();
		emailInfoDto.setFileInfo(fileNameAndLine);
		emailInfoDto.setName("taoye");
		emailInfoDto.setInteface("短信平台通知拆蛋⽅短信通知结果");
		//消息中心dto
		MessageNotifyReqDto dto = new MessageNotifyReqDto();
		dto.setTaskNo(reqDto.getTaskNo());
		dto.setStatusMessage(reqDto.getStatusMessage());
		dto.setMessageInfo(reqDto.getMessageInfo());
		dto.setMobile(reqDto.getMobile());
		dto.setSendTime(reqDto.getSendTime());
		try {
			R r = messageNotifyFeign.getMessageStatus(dto, SecurityConstants.FROM_IN);
			if (r == null){
				log.info("短信平台通知拆蛋⽅短信通知结果,task_no:{},消息中心异常",reqDto.getTaskNo());
				emailInfoDto.setRes(JSONObject.toJSONString("调消息中心异常"));
				sendEmailToIt(emailInfoDto);
				return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.ALL_SYS_ERROR.getCode(),BizDealError.ALL_SYS_ERROR.getMsg()));
			}else if (r.isFail()){
				log.info("短信平台通知拆蛋⽅短信通知结果,task_no:{},消息中心返回失败",reqDto.getTaskNo());
				emailInfoDto.setRes(JSONObject.toJSONString("消息中心返回失败"));
				sendEmailToIt(emailInfoDto);
				return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.BIZSYSID_STATUS_ERROR.getCode(),BizDealError.BIZSYSID_STATUS_ERROR.getMsg()));
			}else {
				log.info("短信平台通知拆蛋⽅短信通知结果,task_no:{},消息中心返回成功",reqDto.getTaskNo());
				return NewApiRespDto.ok(NewResponseDto.successResp("通知成功"));
			}
		}catch (Exception e){
			log.error("短信平台通知拆蛋⽅短信通知结果,task_no:{},异常信息:{}",reqDto.getTaskNo(),e.getMessage());
			emailInfoDto.setRes(JSONObject.toJSONString(e.getMessage()));
			sendEmailToIt(emailInfoDto);
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.ALL_SYS_ERROR.getCode(),BizDealError.ALL_SYS_ERROR.getMsg()));
		}
	}

	/**
	 * 获取当前文件当前行数
	 * @return
	 */
	public  String getFileNameAndLine(){
		StringBuffer stringBuffer = new StringBuffer();
		String fileName = Thread.currentThread().getStackTrace()[1].getFileName();
		int number = Thread.currentThread().getStackTrace()[1].getLineNumber();
		return  stringBuffer.append(fileName + "第" + number + "行").toString();
	}

	/**
	 * 发送邮件给技术
	 * @param
	 */
	public void sendEmailToIt(EmailInfoDto dto) {
		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();
		eventParam.setTemplateParam(requestJson);
		//参数
		requestJson.put("env", env.getProperty("envir"));
		requestJson.put("inteface", dto.getInteface());
		requestJson.put("fileInfo",dto.getFileInfo());
		requestJson.put("param",dto.getParam());
		requestJson.put("res",dto.getRes());
		requestJson.put("name",dto.getName());
		log.info("短信平台通知拆蛋⽅短信通知结果,异常邮件预警参数:{}", requestJson);
		messageNotifyRequestDto.setEventId("EventId_00028");
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
	}
}
