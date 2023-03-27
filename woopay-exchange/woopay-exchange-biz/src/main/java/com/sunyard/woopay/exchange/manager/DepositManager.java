package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.api.common.constant.enums.ChannelTypeEnum;
import com.kuye.chydan.api.common.constant.enums.MessageTransType;
import com.kuye.chydan.api.common.constant.enums.ReceiverType;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventParam;
import com.kuye.chydan.service.message.dto.EventReqParam;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.message.dto.MessageSendNotifyRequestDto;
import com.kuye.chydan.service.order.dto.common.EmailInfoDto;
import com.kuye.chydan.service.order.dto.common.ResultRespDto;
import com.kuye.chydan.service.order.dto.req.deposit.CancelNotifyReqDto;
import com.kuye.chydan.service.order.dto.req.deposit.DepositNotifyReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.exchange.dto.DepositAmtChgInfo;
import com.sunyard.woopay.exchange.dto.DepositAmtInfo;
import com.sunyard.woopay.exchange.dto.DepositCancelNotifyReqDto;
import com.sunyard.woopay.exchange.dto.DepositFunderNotifyReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @author taoye
 * @description
 * @date 2022-09-27 15:05
 */
@Slf4j
@Service
public class DepositManager {

	@Autowired(required = false)
	private ChydanOrderFeign orderFeign;

	@Autowired(required = false)
	private ChydanMessageNotifyFeign messageNotifyFeign;

	@Autowired
	private Environment env;

	public ApiRespDto depositChange(ApiReqDto<DepositFunderNotifyReqDto> reqDto) {
		try {
			//入参转化
			//请求订单服务的入参
			DepositNotifyReqDto reqOrderDto = new DepositNotifyReqDto();
			reqOrderDto.setFunderId(reqDto.getSourceId());
			//资方通知的参数
			DepositFunderNotifyReqDto funderReq = reqDto.getContent();
			if (funderReq != null) {
				reqOrderDto.setNoticeType(funderReq.getNoticeType());
				reqOrderDto.setOrderId(funderReq.getOrderId());
				reqOrderDto.setRepayPlanList(CollectionUtils.isEmpty(funderReq.getRepayPlanList()) ? new ArrayList<>(0) : funderReq.getRepayPlanList());
				reqOrderDto.setChangedTime(funderReq.getChangedTime());
				reqOrderDto.setContent(funderReq.getContent());
				DepositAmtChgInfo funderAmtChgInfo = funderReq.getDepositAmtChgInfo();
				if (funderAmtChgInfo != null) {
					DepositNotifyReqDto.DepositAmtChgInfo reqOrderAmtChgInfo = new DepositNotifyReqDto.DepositAmtChgInfo();
					BeanUtils.copyProperties(funderAmtChgInfo, reqOrderAmtChgInfo);
					reqOrderAmtChgInfo.setChangeFrozenAmt(funderAmtChgInfo.getChangeFrozenAmt());
					reqOrderAmtChgInfo.setChangeUsableAmt(funderAmtChgInfo.getChangeUsableAmt());
					reqOrderAmtChgInfo.setDepositRatio(funderAmtChgInfo.getDepositRatio());
					reqOrderDto.setDepositAmtChgInfo(reqOrderAmtChgInfo);
				}
				DepositAmtInfo funderAmtInfo = funderReq.getDepositAmtInfo();
				if (funderAmtInfo != null) {
					DepositNotifyReqDto.DepositAmtInfo reqOrderAmtInfo = new DepositNotifyReqDto.DepositAmtInfo();
					reqOrderAmtInfo.setFrozenAmt(funderAmtInfo.getFrozenAmt());
					reqOrderAmtInfo.setUsableAmt(funderAmtInfo.getUsableAmt());
					reqOrderDto.setDepositAmtInfo(reqOrderAmtInfo);
				}
			}

			log.info("资方保证金通知,入参转化的结果:{}", JSON.toJSONString(reqOrderDto));
			SingleResponse<com.kuye.chydan.service.order.dto.common.ResultRespDto> response = orderFeign.depositChangeNotify(reqOrderDto, SecurityConstants.FROM_IN);
			log.info("资方保证金通知,响应结果:{}", JSON.toJSONString(response));
			if (response != null) {
				if (response.isSuccess()) {
					//成功
					ResultRespDto respDto = new ResultRespDto();
					respDto.setResult("S");
					respDto.setResultMsg("通知成功");
					return ApiRespDto.success().build(respDto);
				} else {
					//失败
					log.error("资方保证金通知,响应失败:{}", JSON.toJSONString(response));
					errMsgParam("资方保证金通知",JSON.toJSONString(reqDto),JSON.toJSONString(response));
					ResultRespDto respDto = new ResultRespDto();
					respDto.setResult(response.getErrCode());
					respDto.setResultMsg(response.getErrMessage());
					errMsgParam("资方保证金通知",JSON.toJSONString(reqDto),JSON.toJSONString(respDto));
					return ApiRespDto.success().build(respDto);
				}
			} else {
				//服务调用异常
				log.error("资方保证金通知,响应为空");
				ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
				objectApiRespDto.setCode(RespCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setMsg(RespCode.UNKNOWN_ERROR.getMsg());
				objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
				errMsgParam("资方保证金通知",JSON.toJSONString(reqDto),JSON.toJSONString(objectApiRespDto));
				return objectApiRespDto;
			}
		} catch (Exception e) {
			log.error("资方保证金通知异常,{}", e.getMessage());
			ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
			objectApiRespDto.setCode(RespCode.UNKNOWN_EXCEPTION.getCode());
			objectApiRespDto.setMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
			objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
			errMsgParam("资方保证金通知",JSON.toJSONString(reqDto),JSON.toJSONString(e.getMessage()));
			return objectApiRespDto;
		}

	}

	public ApiRespDto depositCancelNotify(ApiReqDto<DepositCancelNotifyReqDto> reqDto) {

		try {

			//入参转换
			CancelNotifyReqDto reqOrderDto = new CancelNotifyReqDto();

			if (reqDto != null) {
				reqOrderDto.setFunderId(reqDto.getSourceId());
				if (reqDto.getContent() != null) {
					DepositCancelNotifyReqDto funderNotifyDto = reqDto.getContent();
					reqOrderDto.setOrderId(funderNotifyDto.getOrderId());
					reqOrderDto.setCustomerId(funderNotifyDto.getCustomerId());
					reqOrderDto.setRefundAmt(funderNotifyDto.getRefundAmt());
					reqOrderDto.setRepayPlanList(funderNotifyDto.getRepayPlanList());
					reqOrderDto.setChangedTime(funderNotifyDto.getChangedTime());
					reqOrderDto.setContent(funderNotifyDto.getContent());
					reqOrderDto.setReserved(funderNotifyDto.getReserved());
				}

			}
			log.info("资金方撤销放款通知,转化为请求的入参:{}", JSON.toJSONString(reqOrderDto));

			//请求order
			SingleResponse<ResultRespDto> r = orderFeign.depositCancelNotify(reqOrderDto, SecurityConstants.FROM_IN);
			log.info("资金方撤销放款通知,收到订单服务响应:{}",JSON.toJSONString(r));
			if (r != null) {
				if (r.isSuccess()) {
					//成功
					return ApiRespDto.success().build(r.getData());
				} else {
					//失败
					errMsgParam("资金方取消收买通知",JSON.toJSONString(reqDto),JSON.toJSONString(r));
					ResultRespDto respDto = new ResultRespDto();
					respDto.setResult(r.getErrCode());
					respDto.setResultMsg(r.getErrMessage());
					return ApiRespDto.success().build(respDto);
				}
			} else {
				//请求order异常
				ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
				objectApiRespDto.setCode(RespCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setMsg(RespCode.UNKNOWN_ERROR.getMsg());
				objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
				errMsgParam("资金方取消收买通知",JSON.toJSONString(reqDto),JSON.toJSONString(objectApiRespDto));
				return objectApiRespDto;
			}

		} catch (Exception e) {
			log.error("资金方撤销放款通知,异常:{}", e.getMessage());
			ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
			objectApiRespDto.setCode(RespCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setMsg(RespCode.UNKNOWN_ERROR.getMsg());
			objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
			errMsgParam("资金方取消收买通知",JSON.toJSONString(reqDto),e.getMessage());
			return objectApiRespDto;
		}

	}

	private void errMsgParam(String inteface,String param,String res){
		EmailInfoDto dto = new EmailInfoDto();
		dto.setInteface(inteface);
		dto.setFileInfo(Thread.currentThread().getStackTrace()[1].getFileName());
		dto.setParam(param);
		dto.setRes(res);
		dto.setName("");
		sendErrorEmail(dto);
	}


	/**
	 * 发送错误邮件
	 * @param
	 */
	public void sendErrorEmail(EmailInfoDto dto) {
		/**
		 *         - 邮件模板：
		 *           - 标题：$env$的$inteface$发生异常、错误
		 *           - 正文：报错地址:$fileInfo$，请求参数:$param$，响应结果;$res$，负责人;$name$,请核对
		 */
		//封装消息参数

		MessageSendNotifyRequestDto messageSendNotifyRequestDto = new MessageSendNotifyRequestDto();
		messageSendNotifyRequestDto.setRouteMeth(ChannelTypeEnum.FEI_SHU_ROBOT.getCode()); //路由方式-飞书机器人
		messageSendNotifyRequestDto.setTransType(MessageTransType.BIZ_SYS_ERROR.getCode()); //系统处理异常
		messageSendNotifyRequestDto.setReceiveType(ReceiverType.P.getCode()); //平台接收
		EventReqParam eventReqParam = new EventReqParam();

		Map<String, Object> map = new HashMap();
		//日期
		String nowDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		map.put("year", nowDate.substring(0, 4));
		map.put("month", nowDate.substring(4, 6));
		map.put("day", nowDate.substring(6, 8));
		map.put("errorFun", "资方通知保证金变动");
		map.put("errorMsg", dto.getRes());
		map.put("name", "taoye");
		eventReqParam.setTemplateParam(map);
		messageSendNotifyRequestDto.setEventParam(eventReqParam);
		log.info("发送异常邮件入参:【{}】",JSON.toJSON(messageSendNotifyRequestDto));
		messageNotifyFeign.sendMessage(messageSendNotifyRequestDto,com.sunyard.woopay.common.core.constant.SecurityConstants.FROM_IN);
	}
}
