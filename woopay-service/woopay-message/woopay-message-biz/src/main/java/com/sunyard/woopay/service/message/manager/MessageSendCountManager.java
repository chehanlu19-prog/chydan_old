package com.sunyard.woopay.service.message.manager;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.message.dto.*;
import com.kuye.chydan.service.order.dto.resp.RepayMsgSendRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.enums.CreditTemplateTypeEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.service.MessageEventService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * @author ali.lv
 * @version 1.0
 * @desc 还款信息统计通知
 * @date 2022/7/23 17:02
 */

@Service
@Slf4j
public class MessageSendCountManager {

	@Autowired
	private MessageEventService messageEventService;

	@Autowired
	private MessageNotifyManager messageNotifyManager;

	@Autowired
	private ChydanOrderFeign chydanOrderFeign;
	/**
	 * 还款短信通知统计定时任务（提醒前一天晚上的逾期预警+早上的还款提醒和逾期提醒）
	 * 10：30
	 */
	@XxlJob("MsgSendCountHandler")
	public void msgSendCount() {
		try{
			LocalDateTime currentZero = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN);
			MsgSendCountDto smsFailEmailDto = new MsgSendCountDto();
			smsFailEmailDto.setMouth(String.valueOf(LocalDateTime.now().getMonth().getValue()));
			smsFailEmailDto.setDay(String.valueOf(LocalDateTime.now().getDayOfMonth()));

			StringBuilder content = new StringBuilder("<html><head></head><body>");
			content.append("<table border=\"1\" cellspacing=\"0\">");
			content.append("<tr><th align=\"center\">数据时间："+LocalDateTime.now().getYear()+"年"+LocalDateTime.now().getMonth().getValue()+"月"+LocalDateTime.now().getDayOfMonth()+"日</th></tr>");
			content.append("<tr><th align=\"center\">通知名称</th><th align=\"center\">通知类型</th><th align=\"center\">应发条数</th><th align=\"center\">成功条数</th><th align=\"center\">失败条数</th><th align=\"center\">失败原因</th></tr>");

			//TODO
			SingleResponse<RepayMsgSendRespDto> msgSendRespDto = chydanOrderFeign.repayMsgSend(SecurityConstants.FROM_IN);
			if(!msgSendRespDto.isSuccess()){
				log.info("查询消息发送条数失败");
				return;
			}
			List<RepayMsgSendRespDto.MsgSendListDto> msgCountList = msgSendRespDto.getData().getMsgSendList();
			List<String> sendTypeList = Arrays.asList(CreditTemplateTypeEnum.PENGING_REPAY.getCode(),CreditTemplateTypeEnum.OVERDUE_WARN.getCode(),CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode(),CreditTemplateTypeEnum.EXPIRE_REPAY.getCode());
			String sendType = "";
			boolean sendMsgFailFlag = false;
			List<String> msgFailPhoneList = new ArrayList<>();
			for(int i=0;i<sendTypeList.size();i++){
				if(CreditTemplateTypeEnum.PENGING_REPAY.getCode().equals(sendTypeList.get(i))){
					sendType = "待付款提醒(今日)";
				}else if(CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(sendTypeList.get(i))){
					sendType = "逾期预警提醒(昨日)";
				}else if(CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode().equals(sendTypeList.get(i))){
					sendType = "逾期提醒(今日)";
				}else if(CreditTemplateTypeEnum.EXPIRE_REPAY.getCode().equals(sendTypeList.get(i))){
					sendType = "到期提醒(今日)";
				}
				boolean flag = false;
				String msgFailPhone = "";
				if(!msgCountList.isEmpty()){
					for(RepayMsgSendRespDto.MsgSendListDto msgSendCount:msgCountList){
						MsgSendCountReqDto smsFailReqDto = new MsgSendCountReqDto();
						if(CreditTemplateTypeEnum.PENGING_REPAY.getCode().equals(sendTypeList.get(i)) && sendTypeList.get(i).equals(msgSendCount.getSendType())){
							flag = true;
							//TODO 查询待付款信息
							smsFailReqDto.setStartTime(currentZero);
							smsFailReqDto.setEndTime(currentZero.plusHours(23).plusMinutes(59));
							smsFailReqDto.setType(1);
							log.info("查询当天短信发送情况,入参:{}", JSON.toJSONString(smsFailReqDto));
						}else if(CreditTemplateTypeEnum.EXPIRE_REPAY.getCode().equals(sendTypeList.get(i)) &&sendTypeList.get(i).equals(msgSendCount.getSendType())){
							flag = true;
							//TODO 查询到期提醒信息
							smsFailReqDto.setStartTime(currentZero);
							smsFailReqDto.setEndTime(currentZero.plusHours(23).plusMinutes(59));
							smsFailReqDto.setType(7);
							log.info("查询当天短信发送情况,入参:{}", JSON.toJSONString(smsFailReqDto));
						}else if(CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(sendTypeList.get(i)) && sendTypeList.get(i).equals(msgSendCount.getSendType())){
							flag = true;
							//TODO 查询逾期预警信息
							smsFailReqDto.setStartTime(currentZero.minusDays(1));
							smsFailReqDto.setEndTime(currentZero);
							smsFailReqDto.setType(2);
							log.info("查询当天短信发送情况,入参:{}", JSON.toJSONString(smsFailReqDto));
						}else if(CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode().equals(sendTypeList.get(i)) && sendTypeList.get(i).equals(msgSendCount.getSendType())) {
							flag = true;
							//TODO 查询逾期通知信息
							smsFailReqDto.setStartTime(currentZero);
							smsFailReqDto.setEndTime(currentZero.plusHours(23).plusMinutes(59));
							smsFailReqDto.setType(3);
							log.info("查询当天短信发送情况,入参:{}", JSON.toJSONString(smsFailReqDto));
						}else{
							continue;
						}
						content.append("<tr>");
						content.append("<td align=\"center\" rowspan=\""+2+"\">"+sendType+"</td>");
						content.append("<td align=\"center\">短信</td>");
						content.append("<td align=\"center\">"+msgSendCount.getShouldMsgSendNum()+"</td>");
						//查询短信
						smsFailReqDto.setResult(1);
						int pRSuccNum = messageEventService.queryMsgTotal(smsFailReqDto);
						content.append("<td align=\"center\">"+pRSuccNum+"</td>");
						smsFailReqDto.setResult(2);
						int pRFailNum = messageEventService.queryMsgTotal(smsFailReqDto);
						pRFailNum = pRFailNum + msgSendCount.getSendMsgFailNum();
						content.append("<td align=\"center\">"+pRFailNum+"</td>");
						List<FailReasonPo> pRFailReasonList = messageEventService.smsFailReason(smsFailReqDto);
						String pRFailReason = "";
						int msgSendFailNum = 0;
						int msgSysBrokenNum = 0;
						String unKnowResultPhone = "";
						String sysBrokenPhone = "";
						String sendFPhone = "";
						for(FailReasonPo reasonPo:pRFailReasonList){
							sendMsgFailFlag = true;
							if("S".equals(reasonPo.getResult())){
								reasonPo.setMsg("发送结果未知");
								pRFailReason = pRFailReason + reasonPo.getMsg()+":"+reasonPo.getNum()+"个;<br/>";
								unKnowResultPhone = "发送结果未知 " + reasonPo.getPhoneNumber();
							}else if("F".equals(reasonPo.getResult())){
								msgSysBrokenNum = msgSysBrokenNum + reasonPo.getNum();
								sysBrokenPhone = "系统故障失败 " + reasonPo.getPhoneNumber();
							}else{
								msgSendFailNum = msgSendFailNum + reasonPo.getNum();
								sendFPhone = "通道发送失败 " + reasonPo.getPhoneNumber();
							}
						}
						if(msgSendFailNum > 0){
							pRFailReason = pRFailReason + "通道发送失败:"+msgSendFailNum+"个;<br/>";
						}
						if(msgSendCount.getSendMsgFailNum()>0){
							sendMsgFailFlag = true;
							if(StringUtils.isNotEmpty(sysBrokenPhone)){
								sysBrokenPhone = sysBrokenPhone + "," + msgSendCount.getSendMsgFailPhone();
							}else{
								sysBrokenPhone = "系统故障失败 " + msgSendCount.getSendMsgFailPhone();
							}
							msgSysBrokenNum = msgSysBrokenNum + msgSendCount.getSendMsgFailNum();
						}
						if(msgSysBrokenNum>0){
							pRFailReason = pRFailReason + "系统故障失败:"+msgSysBrokenNum+"个;";
						}
						if(StringUtils.isNotEmpty(unKnowResultPhone) || StringUtils.isNotEmpty(sysBrokenPhone) || StringUtils.isNotEmpty(sendFPhone)){
							msgFailPhone = sendType +":" +unKnowResultPhone + sysBrokenPhone + sendFPhone;
							msgFailPhoneList.add(msgFailPhone);
						}
						content.append("<td align=\"center\">"+pRFailReason+"</td>");
						content.append("</tr>");
						//查询微信
						if(CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(sendTypeList.get(i)) || CreditTemplateTypeEnum.EXPIRE_REPAY.getCode().equals(sendTypeList.get(i))){
							content.append("<tr>");
							content.append("<td align=\"center\">微信</td>");
							content.append("<td align=\"center\">/</td>");
							content.append("<td align=\"center\">/</td>");
							content.append("<td align=\"center\">/</td>");
							content.append("<td align=\"center\">/</td>");
							content.append("</tr>");
						}else{
							//查询微信
							content.append("<tr>");
							content.append("<td align=\"center\">微信</td>");
							content.append("<td align=\"center\">"+msgSendCount.getShouldWechatSendNum()+"</td>");
							smsFailReqDto.setResult(1);
							int pRSuccWechatNum = messageEventService.queryWechatTotal(smsFailReqDto);
							content.append("<td align=\"center\">"+pRSuccWechatNum+"</td>");
							smsFailReqDto.setResult(2);
							int pRFailWechatNum = messageEventService.queryWechatTotal(smsFailReqDto);
							pRFailWechatNum = pRFailWechatNum + msgSendCount.getSendWechatFailNum();
							content.append("<td align=\"center\">"+pRFailWechatNum+"</td>");
							List<FailReasonPo> pRWechatFailReasonList = messageEventService.wechatFailReason(smsFailReqDto);
							String pRWechatFailReason = "";
							for(FailReasonPo reasonPo:pRWechatFailReasonList){
								if("43101".equals(reasonPo.getMsg())){
									reasonPo.setMsg("取消订阅");
								}else{
									reasonPo.setMsg("其他技术问题");
								}
								pRWechatFailReason = pRWechatFailReason + reasonPo.getMsg()+":"+reasonPo.getNum()+"个;<br/>";
							}
							if(msgSendCount.getSendWechatFailNum()>0){
								pRWechatFailReason = pRWechatFailReason + "系统故障失败:"+msgSendCount.getSendWechatFailNum()+"个;<br/>";
							}
							content.append("<td align=\"center\">"+pRWechatFailReason+"</td>");
							content.append("</tr>");
						}
					}
				}
				if(!flag){
					content.append("<tr>");
					content.append("<td align=\"center\" rowspan=\""+2+"\">"+sendType+"</td>");
					content.append("<td align=\"center\">短信</td>");
					content.append("<td align=\"center\">0</td>");
					content.append("<td align=\"center\">0</td>");
					content.append("<td align=\"center\">0</td>");
					content.append("<td align=\"center\"></td>");
					content.append("</tr>");
					//查询微信
					if(CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(sendTypeList.get(i)) || CreditTemplateTypeEnum.EXPIRE_REPAY.getCode().equals(sendTypeList.get(i))){
						content.append("<tr>");
						content.append("<td align=\"center\">微信</td>");
						content.append("<td align=\"center\">/</td>");
						content.append("<td align=\"center\">/</td>");
						content.append("<td align=\"center\">/</td>");
						content.append("<td align=\"center\">/</td>");
						content.append("</tr>");
					}else{
						content.append("<tr>");
						content.append("<td align=\"center\">微信</td>");
						content.append("<td align=\"center\">0</td>");
						content.append("<td align=\"center\">0</td>");
						content.append("<td align=\"center\">0</td>");
						content.append("<td align=\"center\"></td>");
						content.append("</tr>");
					}
				}
			}
			content.append("</table>");
			if(sendMsgFailFlag){
				content.append("<br/>发送结果为失败及未知的短信收件人手机号（只展示有失败/未知的通知名称，没有的不展示）:<br/>");
				for(int i=0;i<msgFailPhoneList.size();i++){
					content.append(i+1 + "、" + msgFailPhoneList.get(i) + "<br/>");
				}
			}
			content.append("</body></html>");
			smsFailEmailDto.setContent(content.toString());
			todayFail(smsFailEmailDto);
			log.info("还款通知监控定时任务完毕");
		}catch (Exception e){
			log.error("定时邮件发送还款通知监控任务异常{}",e);
		}
	}

	/**
	 * 还款通知监控
	 * @param
	 */
	public void todayFail(MsgSendCountDto dto) {
		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequest = new MessageNotifyRequestDto();
		messageNotifyRequest.setEventId("EventId_00037");
		EventParam eventParam = new EventParam();
		Map<String,Object> map = new HashMap();
		map.put("mouth",dto.getMouth());
		map.put("day",dto.getDay());
		map.put("content",dto.getContent());
		eventParam.setTemplateParam(map);
		messageNotifyRequest.setEventParam(eventParam);
		log.info("【还款通知监控】入参：{}",messageNotifyRequest);
		messageNotifyManager.postMessage(messageNotifyRequest);
	}

}

