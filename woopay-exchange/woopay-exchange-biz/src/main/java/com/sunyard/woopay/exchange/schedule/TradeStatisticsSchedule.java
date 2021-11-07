package com.sunyard.woopay.exchange.schedule;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wd
 * @program: woopay
 * @description: 交易统计任务
 * @date 2021-05-18 10:30:55
 * @Version 1.0
 */
@Slf4j
@Service
public class TradeStatisticsSchedule {

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;


	public void dealTradeStatistics(){
		try {
			//获取前一天的日期
			String today = DateUtils.getDate();
			String lastDay = DateUtils.subtractDate(today,1,DateUtils.STYLE_YYYYMMDD);
			//根据日期统计交易数据报表
			ResponseDto responseDto = woopayOrderFeign.dealTradeStatistics(lastDay);
			if(responseDto == null){
				log.error("订单服务不可用！");
			}
			boolean result = (boolean) responseDto.getBizContent();
			if(result){
				log.info("交易日期为{}的订单交易统计完毕！",lastDay);
			}
		}catch (Exception e){
			log.error("交易统计任务出现异常，异常原因：{}",e.getMessage());
		}
	}

}
