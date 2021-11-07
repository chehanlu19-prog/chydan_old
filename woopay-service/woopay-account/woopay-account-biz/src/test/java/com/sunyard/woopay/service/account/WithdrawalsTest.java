package com.sunyard.woopay.service.account;

import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.account.manager.WithdrawalManage;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-05-25 16:45:48
 * @Version 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayAccountApplication.class)
public class WithdrawalsTest {

	@Autowired
	private WithdrawalManage withdrawalManage;


	@Test
	public void withdrawalsTest(){

		int day = 0;
		String lastDay = "20210520";
		while(true){
			lastDay = DateUtils.addDate(lastDay,day,DateUtils.STYLE_YYYYMMDD);
			day++;
			if(day>8){
				break;
			}
			boolean result = withdrawalManage.withdrawalStatistic(lastDay);
			System.out.println(lastDay+"的所有提现交易统计完毕，统计结果："+result);
		}



	}
}
