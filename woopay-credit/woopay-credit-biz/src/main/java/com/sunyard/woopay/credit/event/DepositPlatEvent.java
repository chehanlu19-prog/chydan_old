package com.sunyard.woopay.credit.event;

import org.springframework.context.ApplicationEvent;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/18 16:57
 */
public class DepositPlatEvent extends ApplicationEvent {


	public DepositPlatEvent(DepositDTO dto) {
		super(dto);
	}


}
