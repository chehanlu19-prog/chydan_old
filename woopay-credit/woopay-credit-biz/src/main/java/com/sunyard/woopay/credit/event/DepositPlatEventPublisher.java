package com.sunyard.woopay.credit.event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/18 16:54
 */
@Component
public class DepositPlatEventPublisher {

	@Autowired
	private ApplicationEventPublisher applicationEventPublisher;


	public void publish(DepositDTO dto) {
		applicationEventPublisher.publishEvent(new DepositPlatEvent(dto));
	}
}
