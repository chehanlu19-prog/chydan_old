package com.sunyard.woopay.auth.handler;

import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.service.core.api.feign.ChydanNewCoreFeign;
import com.kuye.chydan.service.core.dto.CustLoginLogDto;
import com.sunyard.woopay.auth.listen.CustomerLoginEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * @version 1.0
 * @Description
 * @Author: weix.hua
 * @Date: 2022/5/18 16:56
 */
@Component
@Slf4j
public class CustomerLoginHandler {

	@Autowired
	private ChydanNewCoreFeign chydanNewCoreFeign;

	/**
	 * @param event
	 */
	@TransactionalEventListener(fallbackExecution = true)
	public void handleEvent(CustomerLoginEvent event) {
		try {
			log.info("四次付用户记录登录日志。");
			CustLoginLogDto dto = (CustLoginLogDto) event.getSource();
			if (null != dto) {
				chydanNewCoreFeign.saveCustLoginLog(dto, SecurityConstants.FROM_IN);
			}
		} catch (Exception e) {
			log.info("四次付用户记录登录日志异常：{}", e.getMessage());
		}
	}

}
