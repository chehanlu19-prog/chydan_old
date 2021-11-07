package com.sunyard.woopay.service.recon.handler;

import com.sunyard.woopay.service.recon.dto.BillsDetailDataDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaDataBills;
import com.sunyard.woopay.service.recon.entity.BoaEvent;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/11 0011 17:00
 * @Description: 对账单业务
 */
public interface BoaBillHandlerService {

	/**
	 * 处理平台订单数据（入口）
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerPlatOrder(BoaEvent boaEvent, BoaBillTask boaBillTask);

	/**
	 * 处理账单统一规范（入口）
	 * @param boaEvent
	 * @param billsDetailDataDtos
	 * @return
	 */
	List<BoaDataBills> handlerUnifiedSpecBill(BoaEvent boaEvent, List<BillsDetailDataDto> billsDetailDataDtos);
}
