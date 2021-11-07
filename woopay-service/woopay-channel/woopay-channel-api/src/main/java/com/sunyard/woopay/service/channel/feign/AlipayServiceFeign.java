package com.sunyard.woopay.service.channel.feign;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wd
 * @program: woopay
 * @description: 支付宝feign服务
 * @date 2021-03-23 11:00:43
 * @Version 1.0
 */
@Qualifier
@FeignClient(value = "woopay-channel-biz-alipay")
public interface AlipayServiceFeign extends ChannelFeign{

}
