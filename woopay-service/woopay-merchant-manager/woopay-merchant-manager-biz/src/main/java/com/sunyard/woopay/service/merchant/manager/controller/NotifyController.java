package com.sunyard.woopay.service.merchant.manager.controller;

import com.sunyard.woopay.common.security.annotation.Inner;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 14:31
 * @Description: 通知管理
 */
@Slf4j
@RestController
@Api(value = "/yunzhitong", tags = "入金通知")
public class NotifyController {

    @Inner(value = false)
    @RequestMapping("/notify/outAmountRecv")
    public void recvNotify(@RequestBody String newMssage){
        try {
            System.out.println("入金通知："+newMssage);
            log.info("========================================================");
            log.info("入金通知，通知数据：{}", newMssage);


            // 返回响应
//            response.getOutputStream().print("success");

        } catch (Exception e) {
            log.error("");
            e.printStackTrace();
        }
    }
}
