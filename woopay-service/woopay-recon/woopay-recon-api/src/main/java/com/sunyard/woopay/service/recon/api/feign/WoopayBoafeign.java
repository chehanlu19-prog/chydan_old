package com.sunyard.woopay.service.recon.api.feign;

import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wd
 * @program: woopay
 * @description: 对账feign服务
 * @date 2021-06-01 10:31:32
 * @Version 1.0
 */
@FeignClient(value = "woopay-recon-biz", contextId = "92")
public interface WoopayBoafeign {

}
