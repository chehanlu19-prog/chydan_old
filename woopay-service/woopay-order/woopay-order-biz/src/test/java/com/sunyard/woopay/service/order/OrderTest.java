package com.sunyard.woopay.service.order;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.exchange.token.util.JsonUtils;
import com.sunyard.woopay.service.order.manager.OrderManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author wd
 * @program: woopay
 * @description: 订单测试
 * @date 2021-05-18 15:29:10
 * @Version 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayOrderApplication.class)
public class OrderTest {

	@Autowired
	private OrderManager ordLogManager;

	@Test
	public void test() {
//		int day = 0;
//		String lastDay = "20210429";
//		while(true){
//			lastDay = DateUtils.addDate(lastDay,day,DateUtils.STYLE_YYYYMMDD);
//			day++;
//			if(day>2){
//				break;
//			}
//			boolean result = ordLogManager.dealTradeStatistics(lastDay);
//			System.out.println(lastDay+"的所有交易统计完毕，统计结果："+result);
//		}
		ResponseDto responseDto = ordLogManager.selectAndUpdateOverTimeOrders();
		System.out.println("响应结果信息："+ JsonUtils.toJsonString(responseDto));


	}


}
