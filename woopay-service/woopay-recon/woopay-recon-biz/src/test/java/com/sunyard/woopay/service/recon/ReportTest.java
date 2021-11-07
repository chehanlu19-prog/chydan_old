package com.sunyard.woopay.service.recon;

import com.sunyard.woopay.service.recon.manager.StatisticsManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-05-26 15:17:40
 * @Version 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayReconApplication.class)
public class ReportTest {

	@Autowired
	private StatisticsManager statisticsManager;

	@Test
	public void statisticsBoaResult(){
		String eventId = "boa000001";
		String processId = "59761631256641536";
		String boaDate = "20210513";
		statisticsManager.statisticsBoaResult(eventId,processId,boaDate);

	}
}
