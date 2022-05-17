package com.sunyard.woopay.credit.schedule;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金不足通知预警
 * @date 2022/5/2 14:34
 */
@Slf4j
@Service
public class DepositLessNotifySchedule {
	//临时阈值 25000
	public static Integer depositNum = 25000;

	@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;
	@Autowired
	private CrDepositFunderInfoService crDepositFunderInfoService;

	@Autowired
	private Environment env;

	@XxlJob("depositLessHandler")
	public void sendDepositLessInfo() {
		//1.查询cr_deposit_**表
		List<CrDepositFunderInfo> crDepositFunderInfos = crDepositFunderInfoService.list();

		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();

		//拿到保证金看板跳转链接地址
		String url = env.getProperty("depositLess.url");

		String dateTime = DateUtils.getDateTime(); //20220502122334
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();

		requestJson.put("year", dateTime.substring(0, 4));
		requestJson.put("month", dateTime.substring(4, 6));
		requestJson.put("day", dateTime.substring(6, 8));
		requestJson.put("url",url);
		messageNotifyRequestDto.setEventId("EventId_00018");
		//判断达到阈值
		for (CrDepositFunderInfo crDepositFunderInfo : crDepositFunderInfos) {
			/*- 当可取保证金余额 ＜ 可用金额下限 时
			- 可取保证金金额 = 可用金额X - [ ∑单订单未偿金额AR * （1-拆蛋出资比例r%）]*/
			//目前暂定我们可用金额少于阈值
			if (crDepositFunderInfo.getUsableAmt().intValue() < depositNum) {
				requestJson.put("funderName", crDepositFunderInfo.getFunderName());
				//这个变量应该不叫这个名字
				requestJson.put("usableAmt", crDepositFunderInfo.getUsableAmt().doubleValue());
				log.info("保证金不足通知邮件参数:{}", requestJson);
				eventParam.setTemplateParam(requestJson);
				messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
				messageNotifyRequestDto.setEventParam(eventParam);
				//发送消息
				messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
			}
		}
		log.info("保证金不足通知邮件结束");
	}
}
