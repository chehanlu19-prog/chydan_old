package com.sunyard.woopay.service.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/6 0005 10:17
 * @Description: TODO
 */
@Configuration
public class RuleConfig {

    /**
     * 补偿策略
     * @return
     */
    @Bean
    public Map<Integer,Integer> compensationRule(){
        Map map = new HashMap();
        map.put(1,0);//第一次 0分钟
        map.put(2,4);//第二次 4分钟
        map.put(3,10);//第三次 10分钟
        return map;
    }

    /**
     * 轮询策略
     * @return
     */
    @Bean
    public Map<Integer,Integer> pollQueryRule(){
        Map map = new HashMap();
        map.put(1,0);//第一次 0分钟
        map.put(2,2);//第二次 2分钟
        map.put(3,2);//第三次 6分钟
        map.put(4,4);//第四次 10分钟
        map.put(5,4);//第五次 1小时
        map.put(6,6);//第六次 2小时
        map.put(7,8);//第七次 6小时
        map.put(8,12);//第八次 15小时
        map.put(9,24);//第六次 2小时
        map.put(10,48);//第七次 6小时
        map.put(11,60);//第八次 15小时
        map.put(12,120);//第八次 15小时
        map.put(13,240);//第八次 15小时
        map.put(14,480);//第八次 15小时
        map.put(15,960);//第八次 15小时
        return map;
    }
}
