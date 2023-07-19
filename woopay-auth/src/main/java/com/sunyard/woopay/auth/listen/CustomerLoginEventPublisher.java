package com.sunyard.woopay.auth.listen;

import com.kuye.chydan.service.core.dto.CustLoginLogDto;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @version 1.0
 * @Description
 * @Author: weix.hua
 * @Date: 2023/05/08 10:54
 */
@Component
public class CustomerLoginEventPublisher {

	@Resource
	private ApplicationEventPublisher applicationEventPublisher;


	public void publish(CustLoginLogDto dto) {
		applicationEventPublisher.publishEvent(new CustomerLoginEvent(dto));
	}
}
