package com.sunyard.woopay.service.message.dto;

import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.service.message.dto.SmsRespDto;
import com.sunyard.woopay.service.message.enums.SmsRespCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/4/15 10:24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class MessageNotifyResult implements Serializable{

    /**
     * 结果
     */
    private boolean result;

    /**
     * 返回信息
     */
    private String returnMessage;


	public static MessageNotifyResult deal(SmsRespDto smsRespDto, MessageNotify messageNotify, String json) {
		MessageNotifyResult messageNotifyResult = new MessageNotifyResult();
		messageNotifyResult.setReturnMessage(SmsRespCodeEnum.get(smsRespDto.getCode()).getMsg());
		if(messageNotify.getMessageEvent().getDataRule().getRespDataValue().equals(JSONObject.parseObject(json).get(messageNotify.getMessageEvent().getDataRule().getRespDataKey()))){
			messageNotifyResult.setResult(true);
		}else{
			messageNotifyResult.setResult(false);
			log.error("通知消息短信发送失败，失败码：{}，失败原因：{}",messageNotifyResult.getReturnMessage());
		}
		return messageNotifyResult;
	}
}
