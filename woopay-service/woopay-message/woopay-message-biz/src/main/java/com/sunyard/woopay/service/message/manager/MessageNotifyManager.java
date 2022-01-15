package com.sunyard.woopay.service.message.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.AES;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.exception.ApiException;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.common.sign.tool.SignServiceFactory;
import com.sunyard.woopay.service.message.constant.enums.ParamException;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.service.MessageEventService;
import com.sunyard.woopay.service.message.service.NotifyTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Base64;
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
        MessageEvent messageEvent = messageEventService.findOne(messageNotifyRequest.getEventId());
        log.info("查询事件信息:{}", JSONUtil.toJsonStr(messageEvent));
        // 业务校验
        verifyLegality(messageNotifyRequest, messageEvent);
		//一. 解析加密规则
		String encryptType = messageEvent.getEncryptRule().getEncryptType();
		String messageContent = messageNotifyRequest.getEventContent();
		if(!"0".equals(encryptType)){
			//获取加密字段:a.b.c
			String encryptKey = messageNotifyRequest.getEventParam().getEncryptKey();
			JSONObject jsonObject = JSONUtil.parseObj(messageContent);
			//对加密字段进行加密
			messageContent = encryptData(jsonObject,encryptKey,encryptType);
		}
		//二. 解析签名规则
		String signType = messageEvent.getSignRule().getSignType();
		// 获取签名处理服务
		if(!"0".equals(signType)){
			SignService signService = SignServiceFactory.getService(signType);
			//json字符串转化为map
			Map<String,String> contentMap = JSON.parseObject(messageContent,Map.class);
			// 签名
			String sign = signService.sign(AnnotationUtils.read(contentMap, SignField.class),new SignKeys());
			contentMap.put(messageNotifyRequest.getEventParam().getSignKey(),sign);
			log.info("SDK签名:{}", sign);
			messageContent = JSONUtil.toJsonStr(contentMap);
		}
        // 组装任务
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

	/**
	 * 报文加密
	 * @param jsonObject
	 * @param encryptKey
	 * @param encryptType
	 * @return
	 */
	private String encryptData(JSONObject jsonObject, String encryptKey,String encryptType) {
    	if(encryptKey.contains(".")){
    		String [] arr = encryptKey.split(".");
    		for(int i=0;i<arr.length;i++){
				if(jsonObject.containsKey(arr[i])){
					if(i<arr.length-1){
						jsonObject = JSONUtil.parseObj(jsonObject.get(arr[i]));
					}else{
						encryptKey = arr[arr.length-1];
						//找到加密的目标字段
						String encryptValue= jsonObject.get(encryptKey).toString();
						//对加密字段进行加密
						encryptParam(encryptKey,encryptValue,encryptType);
						//将加密字段值放回原json对象中
						jsonObject.set(arr[arr.length-1],encryptValue);
					}
				}else {
					throw new ApiException("0001","数据加密出现异常！请检查加密字段是否符合规范");
				}
			}
		}else{
			//找到加密的目标字段
			String encryptValue= jsonObject.get(encryptKey).toString();
			//对加密字段进行加密
			encryptParam(encryptKey,encryptValue,encryptType);
			//将加密字段值放回原json对象中
			jsonObject.set(encryptKey,encryptValue);
		}
    	return JSONUtil.toJsonStr(jsonObject);
	}

	/**
	 * 对字段进行加密
	 * @param encryptKey
	 * @param encryptData
	 * @param encryptType
	 */
	private String encryptParam(String encryptKey,String encryptData, String encryptType) {
		try {
			if("0".equals(encryptType)){
				//（1）无加密

			}else if("1".equals(encryptType)){
				//（2）BASE64加密
				encryptData = Base64.getEncoder().encodeToString(encryptData.getBytes("UTF-8"));
			}else if("2".equals(encryptType)){
				//（1）AES加密
				encryptData = AES.encrypt(encryptData,encryptKey);

			}else if("3".equals(encryptType)){
				//（1）RSA加密
//				encryptData = RsaUtils.encryptByPublicKey(encryptData,);

			}
		}catch (Exception e){

		}
		return "";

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
