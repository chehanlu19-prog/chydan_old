package com.sunyard.woopay.service.account.api.feign;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(value = "woopay-account-biz")
public interface ApplicationApi {

	// TODO 用于提供内部服务接口

}
