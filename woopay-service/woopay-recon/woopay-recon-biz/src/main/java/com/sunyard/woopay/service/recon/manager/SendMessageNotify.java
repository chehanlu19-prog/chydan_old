package com.sunyard.woopay.service.recon.manager;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventParam;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.data.entity.ReTaskErrorLog;
import com.sunyard.woopay.service.recon.service.ReTaskErrorLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Description:对账相关异常处理
 * User: li.xiang
 * Date:2022/3/17 11:12
 */
@Slf4j
@Service
public class SendMessageNotify {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${recon.pageUrl}")
	private String pageUrl;

	@Autowired
	private ChydanMessageNotifyFeign messageNotifyFeign;

	@Autowired
	private ReTaskErrorLogService reTaskErrorLogService;

	/**
	 * 登记对账任务执行异常记录表
	 * @return
	 */
	public void saveExceLog(ReProcessLog reProcessLog, String errorCode, String errorMsg){
		ReTaskErrorLog reTaskErrorLog = new ReTaskErrorLog();
		reTaskErrorLog.setErrorId(sequence.nextNo());
		reTaskErrorLog.setProcessId(reProcessLog.getProcessId());
		reTaskErrorLog.setReconScenes("01");
		reTaskErrorLog.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		reTaskErrorLog.setErrorMsg(errorMsg);
		reTaskErrorLog.setExcpType("");
		if(!reTaskErrorLogService.save(reTaskErrorLog)){
			log.error("新增对账任务执行异常记录表失败！！！");
		}
	}

	/**
	 * 发送异常至消息中心dto
	 * @return
	 */
	public void sendExceToMessage(MessageNotifyDto messageNotifyDto){
		//调消息中心通知
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId(messageNotifyDto.getEventId());
		EventParam eventParam = new EventParam();
		Map<String,Object> map = new HashMap();
		//账单日期
		map.put("billYear",messageNotifyDto.getBillDate().substring(0,4));
		map.put("billMonth",messageNotifyDto.getBillDate().substring(4,6));
		map.put("billDay",messageNotifyDto.getBillDate().substring(6,8));
		//对账日期
		map.put("year",messageNotifyDto.getReconDate().substring(0,4));
		map.put("month",messageNotifyDto.getReconDate().substring(4,6));
		map.put("day",messageNotifyDto.getReconDate().substring(6,8));
		if(StringUtils.isNotEmpty(messageNotifyDto.getReconNode())){
			map.put("node", messageNotifyDto.getReconNode());
		}
		if(StringUtils.isNotEmpty(pageUrl)){
			map.put("pageUrl",pageUrl);
		}
		if(StringUtils.isNotEmpty(messageNotifyDto.getOrderNum())){
			map.put("orderNum",messageNotifyDto.getOrderNum());
		}
		if(StringUtils.isNotEmpty(messageNotifyDto.getRepaymentNum())){
			map.put("repaymentNum",messageNotifyDto.getRepaymentNum());
		}
		if(StringUtils.isNotEmpty(messageNotifyDto.getRefundNum())){
			map.put("refundNum",messageNotifyDto.getRefundNum());
		}
		if(StringUtils.isNotEmpty(messageNotifyDto.getTotalAmt())){
			map.put("totalAmt",messageNotifyDto.getTotalAmt());
		}
		eventParam.setTemplateParam(map);
		messageNotifyRequestDto.setEventParam(eventParam);
		log.info("通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
		R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
		log.info("通知消息中心【异常通知】出参：{}",resultMess);
		if(!resultMess.isSuccess()){
			log.info("发消息中心失败");
		}

	}

	public void sendMonthExceToMessage(MessageNotifyDto messageNotifyDto){
		//调消息中心通知
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId(messageNotifyDto.getEventId());
		EventParam eventParam = new EventParam();
		Map<String,Object> map = new HashMap();
		//账单日期
		map.put("billYear",messageNotifyDto.getBillDate().substring(0,4));
		map.put("billMonth",messageNotifyDto.getBillDate().substring(4,6));
		//对账日期
		map.put("year",messageNotifyDto.getReconDate().substring(0,4));
		map.put("month",messageNotifyDto.getReconDate().substring(4,6));
		map.put("day",messageNotifyDto.getReconDate().substring(6,8));
		if(StringUtils.isNotEmpty(pageUrl)){
			map.put("pageUrl",pageUrl);
		}
		eventParam.setTemplateParam(map);
		messageNotifyRequestDto.setEventParam(eventParam);
		log.info("通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
		R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
		log.info("通知消息中心【异常通知】出参：{}",resultMess);
		if(!resultMess.isSuccess()){
			log.info("发消息中心失败");
		}

	}


}
