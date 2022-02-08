package com.sunyard.woopay.exchange;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderReqDto;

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
		String jsonstr = "{\n" +
				"    \"bizContent\":\"{\\\"goodInfoList\\\":[{\\\"goodImage\\\":\\\"5Zu+54mHMS5qcGc=\\\",\\\"mrchntName\\\":\\\"耐克\\\",\\\"goodPrice\\\":\\\"499\\\",\\\"goodName\\\":\\\"男运动鞋\\\",\\\"goodDesc\\\":\\\"绝对防水登山鞋38码\\\"},{\\\"goodImage\\\":\\\"5Zu+54mHMS5qcGc=\\\",\\\"mrchntName\\\":\\\"耐克2\\\",\\\"goodPrice\\\":\\\"699\\\",\\\"goodName\\\":\\\"男运动鞋2\\\",\\\"goodDesc\\\":\\\"绝对防水登山鞋38码2\\\"}],\\\"quitUrl\\\":\\\"http://www.baidu.com\\\",\\\"overTime\\\":\\\"60\\\",\\\"bizScenes\\\":\\\"00\\\",\\\"bizChannel\\\":\\\"00\\\",\\\"outOrderId\\\":\\\"011109a4a14c46ccb2c095de593e8b1e\\\",\\\"customerId\\\":\\\"10002\\\",\\\"orderInfo\\\":{\\\"subject\\\":\\\"测试\\\",\\\"inAcctNo\\\":\\\"20001\\\",\\\"merchantId\\\":\\\"122809647487778816\\\",\\\"sumAmt\\\":\\\"100\\\",\\\"disableStg\\\":\\\"0\\\"},\\\"notifyUrl\\\":\\\"http://10.204.63.156:6062/payResult/notify\\\",\\\"returnUrl\\\":\\\"http://www.baidu.com\\\",\\\"scenesInfo\\\":{\\\"storeId\\\":\\\"10001\\\",\\\"storeName\\\":\\\"上海路1号店\\\"},\\\"merchantRemark\\\":{\\\"mbrInfo\\\":{\\\"mbrPhn\\\":\\\"18900000001\\\",\\\"mbrRegTime\\\":\\\"20211203 143012\\\",\\\"mbrLastActTime\\\":\\\"20211204 152811\\\",\\\"mbrId\\\":\\\"20210000001\\\"},\\\"custHstCspInfo\\\":{\\\"lastCspMode\\\":\\\"4\\\",\\\"annCspCnt\\\":\\\"8\\\",\\\"lastCspTime\\\":\\\"20211204 132811\\\"}}}\",\n" +
				"    \"reqTime\":\"085516\",\n" +
				"    \"version\":\"1.0\",\n" +
				"    \"reqDate\":\"20211209\",\n" +
				"    \"sourceType\":\"M\",\n" +
				"    \"signType\":\"NA\",\n" +
				"    \"transCode\":\"2001\"\n" +
				"}";
		ApiReqDto apiReqDto = JSONUtil.toBean(jsonstr, ApiReqDto.class);

		PrecreatePayOrderReqDto precreatePayOrderReqDto = JSONUtil.toBean(apiReqDto.getBizContent(), PrecreatePayOrderReqDto.class);
		System.out.println(precreatePayOrderReqDto);
	}
}
