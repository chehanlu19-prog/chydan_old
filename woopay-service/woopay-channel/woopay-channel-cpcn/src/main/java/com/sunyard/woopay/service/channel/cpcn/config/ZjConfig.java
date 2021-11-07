package com.sunyard.woopay.service.channel.cpcn.config;

import com.sunyard.woopay.service.channel.factory.ChannelFeignFactory;
import cpcn.institution.tools.security.PfxSigner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/2 10:49
 */
@Configuration
public class ZjConfig {

    @Autowired
    private WoopayConfig woopayConfig;

    @Bean
    public PfxSigner pfxSigner() throws Exception {
        return new PfxSigner(woopayConfig.getMyFileName(), woopayConfig.getMyPassword());
    }

    @Bean
    public ChannelFeignFactory channelFeignFactory(){
        return new ChannelFeignFactory();
    }
}
