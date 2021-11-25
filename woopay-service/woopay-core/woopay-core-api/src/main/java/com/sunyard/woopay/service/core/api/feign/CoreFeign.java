package com.sunyard.woopay.service.core.api.feign;

import com.sunyard.woopay.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * @description: 核心feign
 * @author: jiaB.Jin
 * @create: 2021-11-24 16:09
 **/
@FeignClient(name = "woopay-credit-biz")
public interface CoreFeign {

    @PostMapping( value = "cr/customer/credit/quota" )
    R customerCreditQuota(@RequestBody Map<String,Object> req);

    @PostMapping( value = "cr/merchant/credit/quota" )
    R merchantCreditQuota(@RequestBody Map<String,Object> req);


}
