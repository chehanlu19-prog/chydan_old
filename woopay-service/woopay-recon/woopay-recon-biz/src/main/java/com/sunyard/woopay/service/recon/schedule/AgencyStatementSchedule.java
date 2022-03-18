package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.sunyard.woopay.service.recon.service.AgencyStatementService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class AgencyStatementSchedule {

	@Autowired
	private AgencyStatementService agencyStatementService;

	@Value("${recon.pageUrl}")
	private String pageUrl;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@XxlJob("AgencyStatementHandler")
	public void agencyStatement(){
		log.info("=========>开始进行对账单生成");
		try {
			agencyStatementService.agencyStatementGeneration();
		} catch (Exception e){
			//发送异常至消息中心
			MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
			messageNotifyDto.setEventId("EventId_00013");
			messageNotifyDto.setEventType("2");
			messageNotifyDto.setPageUrl(pageUrl);
			messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			messageNotifyDto.setReconNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getMsg());
			sendMessageNotify.sendExceToMessage(messageNotifyDto);
		}
	}
}
