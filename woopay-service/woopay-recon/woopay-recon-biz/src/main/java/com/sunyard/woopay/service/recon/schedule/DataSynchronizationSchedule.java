package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

import static com.sunyard.woopay.service.recon.manager.FrontManagerReconManager.getDay;


/**
 * 对账数据同步
 */
@Slf4j
@Service
public class DataSynchronizationSchedule {

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@XxlJob("DataSynchronizationHandler")
	public void dataSynchronization(){
		log.info("====》执行数据同步");
		String param = XxlJobHelper.getJobParam(); // 获取参数
		String startTime = readTime(param, "startTime");
		String endTime = readTime(param, "endTime");
		try {
			if(StringUtils.isNotEmpty(startTime,endTime)){
				SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
				Calendar cal = Calendar.getInstance();
				cal.setTime(sdf.parse(startTime));
				for (long d = cal.getTimeInMillis(); d <= sdf.parse(endTime).getTime(); d = getDay(cal)) {
					String billDate = sdf.format(d);
					reProcessLogService.processLogStart(billDate);
				}
			}else{
				reProcessLogService.processLogStart(param);
			}

		} catch (Exception e){
			log.error("数据同步异常差错！！！",e);
			//发送异常至消息中心
			MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
			messageNotifyDto.setEventId("EventId_00012");
			messageNotifyDto.setBillDate(param.replace("-",""));
			messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			messageNotifyDto.setReconNode(ReconProcessNodeEnum.DATA_SYS.getMsg());
			sendMessageNotify.sendExceToMessage(messageNotifyDto);
			e.printStackTrace();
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
