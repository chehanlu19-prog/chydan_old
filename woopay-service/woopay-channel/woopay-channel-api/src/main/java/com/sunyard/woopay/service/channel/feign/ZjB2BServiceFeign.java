package com.sunyard.woopay.service.channel.feign;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wd
 * @program: woopay
 * @description: 中金支付
 * @date 2021-07-09 10:16:02
 * @Version 1.0
 */
@Qualifier
@FeignClient(value = "woopay-channel-biz-zjb2b")
public interface ZjB2BServiceFeign extends ChannelFeign{
}
