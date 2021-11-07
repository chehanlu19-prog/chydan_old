package com.sunyard.woopay.service.message;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.manager.MessageNotifyManager;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Description 通知服务单元测试
 * @Author : zhangxin
 * @Date : 2021/1/29 16:44
 * @Version : 1.0
 */
@Slf4j
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayMessageApplication.class)
public class NotifyTest {

    @Autowired
    private MessageNotifyManager messageNotifyManager;

    @Test
    public void test() {
        MessageNotifyRequestDto request = new MessageNotifyRequestDto();
        request.setEventId("202104090001");
        request.setSystemId("0001");
        MessageEvent messageEvent = new MessageEvent();
        messageEvent.setEventId("111");
        messageEvent.setEventDescription("测试");
        request.setContent(JSONUtil.toJsonStr(messageEvent));
        request.setDestination("http://2d2s5n.natappfree.cc/pay/notificationResults");
        MessageNotifyResponseDto r = messageNotifyManager.postMessage(request);
        log.info(JSONObject.toJSONString(r));
    }
}
