package com.sunyard.woopay.credit.schedule;

import com.sunyard.woopay.credit.manager.DepositPlatManager;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/30 9:52
 */
@Service
@Slf4j
public class DepositReconSchedule {


	@Autowired
	private DepositPlatManager depositPlatManager;

	/**
	 * 记录逾期
	 * 保证金对账
	 */
	@XxlJob("depositReconHandler")
	public void depositReconHandler() {
		// 先记录逾期。
		// 在对账：只需要对总金额。
		try {
			log.info("开始处理逾期订单保证金记账。。。");
			depositPlatManager.overdue();
		} catch (Exception e) {
			log.error("逾期订单保证金记账异常：{}", e.getMessage());
		}
		try {
			// 对账
			log.info("开始处理保证金对账操作。。。");
			depositPlatManager.recon();
		} catch (Exception e) {
			log.error("保证金对账异常：{}", e.getMessage());
		}

	}
}
