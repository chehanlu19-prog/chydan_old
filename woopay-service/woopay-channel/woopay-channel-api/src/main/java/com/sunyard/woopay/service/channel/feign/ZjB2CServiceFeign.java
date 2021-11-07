package com.sunyard.woopay.service.channel.feign;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wd
 * @program: woopay
 * @description: 中金B2C支付
 * @date 2021-07-27 09:35:12
 * @Version 1.0
 */
@Qualifier
@FeignClient(value = "woopay-channel-biz-cpcn")
public interface ZjB2CServiceFeign extends ChannelFeign{

}
