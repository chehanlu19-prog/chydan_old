package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.recon.service.DataboardService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

import static com.sunyard.woopay.service.recon.manager.FrontManagerReconManager.getDay;

/**
 * @description:数据看板
 * @author: ali.lv
 * @create: 2022/6/13 9:31 上午
 **/
@Slf4j
@Service
public class DataboardSchedule {

	@Autowired
	private DataboardService databoardService;

	@XxlJob("databoardHandler")
	public void databoardHandler(){
		log.info("====》执行数据看板{}",XxlJobHelper.getJobParam());
		String param = XxlJobHelper.getJobParam(); // 获取参数
		String startTime = readTime(param, "startTime");
		String endTime = readTime(param, "endTime");
		try {
			if(StringUtils.isNotEmpty(startTime,endTime)){
				// 校验日期格式
				verifyDate(startTime);
				verifyDate(endTime);
				// 根据起始日期，拆分获取所有日期
				SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
				Calendar cal = Calendar.getInstance();
				cal.setTime(sdf.parse(startTime));
				for (long d = cal.getTimeInMillis(); d <= sdf.parse(endTime).getTime(); d = getDay(cal)) {
					String exeDate = sdf.format(d);
					databoardService.execute(exeDate);
				}
			}else{
				String ydayExeDate = DateUtils.subtractDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),1,DateUtils.STYLE_YYYYMMDD);
				databoardService.execute(ydayExeDate);
			}
		}catch (Exception e){
			log.error("执行数据看板异常报错！！！",e);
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

	private void verifyDate(String billDate){
		try {
			// 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
			SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
			// 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
			format.setLenient(false);
			format.parse(billDate);
		}catch (Exception e){
			throw new BusinessProcessFailException("RE_SYNCDATE_FAILD","日期范围，时间格式错误");
		}
	}

}
