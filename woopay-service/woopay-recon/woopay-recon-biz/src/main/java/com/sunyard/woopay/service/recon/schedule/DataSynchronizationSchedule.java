package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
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
				// 校验日期格式
				verifyDate(startTime);
				verifyDate(endTime);
				// 根据起始日期，拆分获取所有日期
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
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

	private void verifyDate(String billDate){
		try {
			// 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			// 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
			format.setLenient(false);
			format.parse(billDate);
		}catch (Exception e){
			throw new BusinessProcessFailException("RE_SYNCDATE_FAILD","日期范围，时间格式错误");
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
