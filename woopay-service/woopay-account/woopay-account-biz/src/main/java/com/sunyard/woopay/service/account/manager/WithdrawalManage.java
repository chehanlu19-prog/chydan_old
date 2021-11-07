package com.sunyard.woopay.service.account.manager;

import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.entity.GuaranteeConfirmStatistic;
import com.sunyard.woopay.service.account.entity.WithdrawalsReport;
import com.sunyard.woopay.service.account.service.GuaranteeConfirmStatisticService;
import com.sunyard.woopay.service.account.service.VAcctWithdrawalsLogService;
import com.sunyard.woopay.service.account.service.WithdrawalsReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 提现统计业务管理
 * @date 2021-05-25 11:13:09
 * @Version 1.0
 */
@Slf4j
@Service
public class WithdrawalManage {

	@Autowired
	private WithdrawalsReportService withdrawalsReportService;

	@Autowired
	private VAcctWithdrawalsLogService vAcctWithdrawalsLogService;

	@Autowired
	private GuaranteeConfirmStatisticService guaranteeConfirmStatisticService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;


	public boolean withdrawalStatistic(String date) {
		try {
			//1.查询二级商户提现流水表，并统计相关数据
			List<WithdrawalsReport> withdrawalsReportList = vAcctWithdrawalsLogService.withdrawalStatistic(date);
			//2.将统计的数据记录到二级商户提现统计表中
			return withdrawalsReportService.saveBatch(withdrawalsReportList);
		}catch (Exception e){
			log.error("提现统计失败，失败原因：{}",e.getMessage());
			return false;
		}
	}

	public boolean dealConfirmStatistics(String lastDay) {
		try {
			List<GuaranteeConfirmStatistic> tradeStatisticsList = guaranteeConfirmStatisticService.selectConfirmStatisticsByDate(lastDay);
			if (tradeStatisticsList == null || tradeStatisticsList.size() == 0) {
				return true;
			}

			Iterator var3 = tradeStatisticsList.iterator();

			while(var3.hasNext()) {
				GuaranteeConfirmStatistic tradeStatistics = (GuaranteeConfirmStatistic)var3.next();
				if (tradeStatistics == null) {
					return true;
				}

				tradeStatistics = pageTradeStatistics(tradeStatistics, lastDay);
				if (tradeStatistics == null) {
					log.debug("交易日期为{}不存在交易！", lastDay);
					return true;
				}

				log.debug("交易日期为{}的所有交易统计完毕！", lastDay);
				guaranteeConfirmStatisticService.save(tradeStatistics);
			}
		} catch (Exception var5) {
			log.error("交易统计错误，错误原因：", var5);
		}

		return true;
	}

	private GuaranteeConfirmStatistic pageTradeStatistics(GuaranteeConfirmStatistic tradeStatistics, String lastDay) {
		tradeStatistics.setId(sequence.nextNo());
		tradeStatistics.setAcctDate(lastDay);
		tradeStatistics.setStatisticsTime(LocalDateTime.now());
		return tradeStatistics;
	}
}
