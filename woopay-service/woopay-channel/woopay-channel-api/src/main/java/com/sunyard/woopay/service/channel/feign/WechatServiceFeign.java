package com.sunyard.woopay.service.channel.feign;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wd
 * @program: woopay
 * @description: 微信feign服务
 * @date 2021-03-23 11:02:37
 * @Version 1.0
 */
@Qualifier
@FeignClient(value = "woopay-channel-biz-wechat")
public interface WechatServiceFeign extends ChannelFeign{

}
