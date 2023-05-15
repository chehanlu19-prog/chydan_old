package com.sunyard.woopay.auth.listen;

import com.kuye.chydan.service.core.dto.CustLoginLogDto;
import org.springframework.context.ApplicationEvent;

/**
 * @version 1.0
 * @Description
 * @Author: weix.hua
 * @Date: 2023/05/09 10:57
 */
public class CustomerLoginEvent extends ApplicationEvent {


	public CustomerLoginEvent(CustLoginLogDto dto) {
		super(dto);
	}


}
