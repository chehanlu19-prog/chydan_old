package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventParam;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.DepositCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.EmailInfoDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方保证金通知
 * @date 2022/5/22 17:12
 */
@Slf4j
@Service
public class DepositManager {

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired
	private Environment env;

	@Autowired(required = false)
	private ChydanMessageNotifyFeign messageNotifyFeign;

	/**
	 * 资方保证金变动通知
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto notify(ApiReqDto<DepositNotifyReqDto> reqDto) {
		EmailInfoDto emailInfoDto = new EmailInfoDto();
		emailInfoDto.setParam(JSONObject.toJSONString(reqDto));
		String fileNameAndLine = getFileNameAndLine();
		emailInfoDto.setFileInfo(fileNameAndLine);
		emailInfoDto.setName("taoye");
		emailInfoDto.setInteface("资方保证金通知4012接口");
		try {
			R<ResultRespDto> res = intoFeign.depositChangeNotify(reqDto, SecurityConstants.FROM_IN);
			emailInfoDto.setRes(JSONObject.toJSONString(res));
			if (!res.isSuccess()){
				//发送邮件预警技术人员
				sendEmailToIt(emailInfoDto);
			}
			return ApiRespDto.success().build(res.getData());
		}catch (Exception e){
			log.error("资方保证金通知发生异常,{}", e.getMessage());
			ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
			objectApiRespDto.setCode(RespCode.UNKNOWN_EXCEPTION.getCode());
			objectApiRespDto.setMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
			objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
			sendEmailToIt(emailInfoDto);
			return objectApiRespDto;
		}
	}

	public ApiRespDto depositCancelNotify(ApiReqDto<DepositCancelNotifyReqDto> reqDto) {
		//异常错误邮件
		reqDto.validateParam();
		EmailInfoDto emailInfoDto = new EmailInfoDto();
		try {
			//异常邮件参数
			emailInfoDto.setParam(JSONObject.toJSONString(reqDto));
			String fileNameAndLine = getFileNameAndLine();
			emailInfoDto.setFileInfo(fileNameAndLine);
			emailInfoDto.setName("taoye");
			emailInfoDto.setInteface("资方收买撤销通知4014接口");
			//调信贷
			R<ResultRespDto> res = intoFeign.depositCancelNotify(reqDto, SecurityConstants.FROM_IN);
			emailInfoDto.setRes(JSONObject.toJSONString(res));
			if (!res.isSuccess()){
				//发送邮件预警技术人员
				sendEmailToIt(emailInfoDto);
			}
			return ApiRespDto.success().build(res.getData());
		}catch (Exception e){
			log.error("收买撤销通知异常,{}",e.getMessage());
			ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
			objectApiRespDto.setCode(RespCode.UNKNOWN_EXCEPTION.getCode());
			objectApiRespDto.setMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
			objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
			sendEmailToIt(emailInfoDto);
			return objectApiRespDto;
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
		/**
		 *         - 邮件模板：
		 *           - 标题：$env$的$inteface$发生异常、错误
		 *           - 正文：报错地址:$fileInfo$，请求参数:$param$，响应结果;$res$，负责人;$name$,请核对
		 */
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
		log.info("异常邮件预警参数:{}", requestJson);
		messageNotifyRequestDto.setEventId("EventId_00028");
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
	}

}
