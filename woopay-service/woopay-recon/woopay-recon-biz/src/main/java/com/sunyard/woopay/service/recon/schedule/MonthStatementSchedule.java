package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.manager.MonthStatementManager;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class MonthStatementSchedule {

	@Value("${recon.pageUrl}")
	private String pageUrl;

	@Autowired
	private SendMessageNotify sendMessageNotify;

    @Autowired
    private MonthStatementManager monthStatementManager;

	/**
     * 月度对账单生成
	 */
	@XxlJob("monthStatementHandler")
	public void monthStatementHandler(){
		log.info("=========>开始进行月度对账单生成");
		String billMonth = null;
		try {
			String param = XxlJobHelper.getJobParam(); // 获取参数
			String organId = readTime(param, "organId");
			billMonth = readTime(param, "billMonth");
			if(StringUtils.isEmpty(billMonth)){
			    billMonth = LocalDate.now().minusMonths(1).format(DateTimeFormatter.ofPattern("yyyyMM"));
            }
            monthStatementManager.generateStatement(organId, billMonth);
		} catch (Exception e){
			log.error("月度对账单生成异常失败！",e);
			//发送异常至消息中心
			MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
			messageNotifyDto.setEventId("EventId_00017");
			messageNotifyDto.setEventType("2");
			messageNotifyDto.setPageUrl(pageUrl);
			messageNotifyDto.setBillDate(billMonth);
			messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			sendMessageNotify.sendMonthExceToMessage(messageNotifyDto);
		}
	}

	private String readTime(String param, String time) {
		if (StringUtils.isEmpty(param)) {
			return null;
		}
		if (JSONUtil.isJson(param)) {
			return JSONUtil.parseObj(param).get(time, String.class);
		}
		return null;
	}
}
