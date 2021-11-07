package com.sunyard.woopay.service.recon.config;/**
 * Created by L470 on 2019/8/2.
 */

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.entity.BoaEventParamChannel;
import com.sunyard.woopay.service.recon.service.BoaEventTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description 异步任务
 * @Author caodaoqiang
 * @Date 2019/8/2 9:37
 * @Version 1.0
 */
@Slf4j
//@Component
public class AsyncTasks {

    @Autowired
    private BoaEventTaskService boaEventTaskService;

    /**
     * 对账任务
     * @param boaEvent
     * @param boaEventParamChannel
     * @param boaBillTask
     * @throws Exception
     */
//    @Async("taskExecutors")
    public void boaEventTask(BoaEvent boaEvent, BoaEventParamChannel boaEventParamChannel, BoaBillTask boaBillTask){
        try {
            boaEventTaskService.execute(boaEvent, boaEvent.getBoaEventParamChannel(), boaBillTask);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
