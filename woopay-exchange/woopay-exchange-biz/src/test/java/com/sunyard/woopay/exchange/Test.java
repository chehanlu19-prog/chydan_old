package com.sunyard.woopay.exchange;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.order.create.CreatePayOrderReqDto;
import org.apache.commons.codec.binary.Base64;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-04-15 14:41:55
 * @Version 1.0
 */
public class Test {

//	public static void main(String[] args) {
//
//
////		String b = "https://www.baidu.com/a/b/c";
////		System.out.println(RegularUtil.regularEx(Regulars.regEx3,b) || RegularUtil.regularEx(Regulars.regEx12,b) || RegularUtil.regularEx(Regulars.regEx13,b)|| RegularUtil.regularEx(Regulars.regEx14,b));
////		System.out.println(RegularUtil.regularEx(Regulars.regEx13,b));
////		String overTime = null;
////		System.out.println(RegularUtil.regularEx(Regulars.regEx1,overTime));
////		if(StringUtils.isNotEmpty(overTime) && !RegularUtil.regularEx(Regulars.regEx1,overTime)){//超时时间只能是非零整数
////			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_ILLEGAL);
////		}
////		if((StringUtils.isNotEmpty(overTime) && !(Integer.valueOf(overTime)>=5 && Integer.valueOf(overTime)<=1440))){//支付超时时间
////			throw new ParamValidateIllegalException(ParamValidateError.ORDER_PAY_NO_OVER_TIME_ERROR);
////		}
////		System.out.println("校验完毕！");
////		BigDecimal a = new BigDecimal(0.1);
////		BigDecimal c = new BigDecimal("10,000.00");
//
////		String gular = "\\d+(\\.\\d{1,2})?";
////
////		boolean b  = RegularUtil.regularEx(gular,"120565465.990");
////
////		System.out.println(b);
////		String reqTime = "180000";
////		if (!DateUtils.isValidDate(reqTime, DateUtils.STYLE_HHMMSS_24)) {
////			throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_TIME);
////		}
//
////		Integer expires = 30;
////		Date date = new Date();
////		Calendar calendar = new GregorianCalendar();
////		calendar.setTime(date);
////		calendar.add(Calendar.SECOND, expires);
////		System.out.println("失效时间："+calendar.getTime());
//
//
//
////		Date today = new Date();
////		Date lastDate = DateUtils.subtractDate(today,1);
////		String lastDay = DateUtils.toDateStr(lastDate);
////		System.out.println(lastDay);
//
////		System.out.println(ParamResolver.getStr("FEE_TYPE"));
//
//
//
//
//
//
//
//	}

	@org.junit.jupiter.api.Test
	public void test(){
		Date d = new Date();
		System.out.println(d);
		SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
		String dateNowStr = sdf.format(new Date());
		System.out.println("格式化后的日期：" + dateNowStr);
	}

	public static void main(String[] args) {

		String bizContent = new String(Base64.decodeBase64("eyJvdXRPcmRlcklkIjoiRTAxMDAwMDQwMjA1MjMwNjIwNTAwMDQiLCJiaXpDaGFubmVsIjoiMDEiLCJiaXpTY2VuZXMiOiIwMCIsImRldmNJbmZvIjp7IkltZWkiOiIiLCJJcCI6IjE5Mi4xNjguMC4xIiwiR3BzTG9uZ2l0dWRlIjoiIiwiR3BzTGF0aXR1ZGUiOiIiLCJEZXZpY2VUeXBlIjoiIiwiRGV2aWNlTmFtZSI6IiIsIk5ldHdvcmtUeXBlIjoiIiwiV2lmaU1hYyI6IiIsIldpZmlTc2lkIjoiIiwiV2lmaU5hbWUiOiIifSwicmV0dXJuVXJsIjoiL3N1YlBhZ2VzL3RyYWRlL3BheW1lbnQtaW50ZXJtZWRpYXRlLXBhZ2UvaW5kZXg/T3JkZXJJZD0xNzE0MTEyIiwicXVpdFVybCI6InN1YlBhZ2VzL29yZGVycy9vcmRlci1kZXRhaWxzL29yZGVyLWRldGFpbHM/T3JkZXJJZD0xNzE0MTEyIiwibm90aWZ5VXJsIjoiaHR0cHM6Ly93eGEtdHAuZXpycHJvLmNvbS9jYi9DRWdncy9QYXltZW50Tm90aWZ5LzEwMDAiLCJvdmVyVGltZSI6IjE1IiwiY3VzdG9tZXJJZCI6IiIsIm9yZGVySW5mbyI6eyJzdWJqZWN0Ijoid293IGNvbG91ciA4MzAyMDkyMjUwMDAxIiwic3VtQW10IjoiMC4xIiwibWVyY2hhbnRJZCI6IjUyMzU3ODg4ODg4ODg4ODg4OCIsImluQWNjdE5vIjoiIiwibWVyY2hhbnROYW1lIjoiIiwiZGlzYWJsZVN0ZyI6IjAifSwiZ29vZEluZm9MaXN0IjpbeyJtcmNobnROYW1lIjoiIiwiZ29vZE5hbWUiOiJ3b3cgY29sb3VyIDgzMDIwOTIyNTAwMDEiLCJnb29kSW1hZ2UiOiJodHRwczovL2ltZ2MxLXRwLmV6cnByby5jb20vaW1nLzEwMDAvMjMwMzIxMmQ4ZDY4OTJlNmQ2Y2M1OGMxNzViOTBjLnBuZyIsImdvb2REZXNjIjoid293IGNvbG91ciA4MzAyMDkyMjUwMDAxIiwiZ29vZFByaWNlIjoiMC4xMCJ9XSwibWVyY2hhbnRSZW1hcmsiOnsiY3VzdEhzdENzcEluZm8iOiIiLCJpc0V4aXN0SGlzVHJhbnMiOiIwIiwibGFzdENzcFRpbWUiOiIiLCJsYXN0Q3NwTW9kZSI6IiIsIm1ickluZm8iOnsiTWJySWQiOiIxNDI5NTczMSIsIk1iclBobiI6IiIsIk1iclJlZ1RpbWUiOiIiLCJNYnJMYXN0QWN0VGltZSI6IiJ9fSwic2NlbmVzSW5mbyI6eyJzdG9yZUlkIjoiMjE4NDMzMzIiLCJzdG9yZU5hbWUiOiIyMTg0MzMzMiJ9fQ=="));
		Type type = CreatePayOrderReqDto.class;
		// 转换实体
		CreatePayOrderReqDto reqDto = JSONUtil.toBean(bizContent, type, true);
		System.out.println("reqDto:"+reqDto);
	}



}
