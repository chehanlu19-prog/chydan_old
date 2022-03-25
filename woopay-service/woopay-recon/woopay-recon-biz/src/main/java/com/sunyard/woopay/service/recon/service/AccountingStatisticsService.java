package com.sunyard.woopay.service.recon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.ReBillRecordLog;

public interface AccountingStatisticsService{

	void accountStatistics(String billTime,String reconTime);
}
