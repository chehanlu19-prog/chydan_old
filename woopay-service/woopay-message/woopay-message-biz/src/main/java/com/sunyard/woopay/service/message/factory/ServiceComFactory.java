package com.sunyard.woopay.service.message.factory;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author wd
 * @program: woopay
 * @description: 业务工厂类
 * @date 2022-01-11 20:09:54
 * @Version 1.0
 */
@Component
public class ServiceComFactory implements ApplicationContextAware {

	private ApplicationContext applicationContext;

	@Override
	public void setApplicationContext(ApplicationContext arg0)
			throws BeansException {
		this.applicationContext = arg0;
	}

	public <T> T getBean(String serviceId, Class<T> c){
		return applicationContext.getBean(serviceId, c);
	}
}
