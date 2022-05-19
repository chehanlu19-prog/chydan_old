package com.sunyard.woopay.credit.handler;

import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.event.DepositPlatEvent;
import com.sunyard.woopay.credit.manager.DepositPlatManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/18 16:56
 */
@Component
@Slf4j
public class DepositPlatHandler {

	@Autowired
	private DepositPlatManager depositPlatManager;

	@TransactionalEventListener(fallbackExecution = true)
	public void handleEvent(DepositPlatEvent event) {
		try {
			DepositDTO dto = (DepositDTO) event.getSource();
			if (null != dto) {
				depositPlatManager.saveDepositPlat(dto);
			}
		} catch (Exception e) {
			log.info("记录平台保证金异常：{}", e.getMessage());
		}
	}
}
