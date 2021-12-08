package com.sunyard.woopay.service.channel.cpcn.controller;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.OrderNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import cpcn.institution.tools.security.SignatureFactory;
import cpcn.institution.tools.util.Base64;
import cpcn.institution.tools.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import payment.api.notice.Notice4618Request;
import payment.api.notice.NoticeRequest;
import payment.api.notice.NoticeResponse;

import java.net.URLEncoder;

/**
 * @author wd
 * @program: epay
 * @description: 微信支付结果异步通知
 * @date 2021-04-21 09:57:41
 * @Version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/cpcn/notify")
public class NotifyController {

    //@Autowired
    //@Qualifier
    //private Map<String, NotifyService> notifyServiceMap;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private OrderNotifyQueueConfig config;

    @Autowired
    private MqExchangeConfig mqExchangeConfig;

    /**
     * 接收通知
     *
     * @param request
     * @return
     */
    @Inner(value = false)
    @RequestMapping("/notify")
    public String notify(String request) throws Exception {

        System.out.println("request=" + request);
        String data1[] = request.split(",");
        if (ArrayUtil.isEmpty(data1) || data1.length < 2) {
            throw new RuntimeException("CPCN response data format is incorrect!!");
        }
        InteractionDto interactionDto = new InteractionDto(StringUtils.trim(data1[0]), StringUtils.trim(data1[1]));
        log.info("收到消息:{}", JSONUtil.toJsonStr(request));
        //进行验签
        NoticeRequest noticeRequest = new NoticeRequest(interactionDto.getMessage(), interactionDto.getSignature());
        log.info("接收到的报文={}", noticeRequest.getDocument());
        //获取报文
        Notice4618Request notice4618Request = new Notice4618Request(noticeRequest.getDocument());
        log.info("接收到的报文信息={}", notice4618Request);
        //// 解析报文, 识别交易码
        //NotifyService notifyService = notifyServiceMap.get(noticeRequest.getTxCode());
        //if(notifyService == null){
        //    throw new RuntimeException("不支持该交易类型");
        //}
        //notifyService.execute(message);
        // 组装返回报文
        String resMessage = new NoticeResponse().getMessage();
        byte[] data = resMessage.getBytes("UTF-8");
        resMessage = new String(Base64.encode(data));
        byte[] signature = SignatureFactory.getSigner().sign(data);
        String reqSignature = StringUtil.bytes2hex(signature);
        String requestSignature = URLEncoder.encode(reqSignature, "UTF-8");
        String requestMessage = URLEncoder.encode(resMessage, "UTF-8");
        log.debug("response message=[{}]", requestMessage);
        log.debug("response signature=[{}]", requestSignature);
        // 生成发送报文
        String sendMessage = new StringBuffer().append("message=").append(requestMessage).append("&signature=").append(requestSignature).toString();
        // 加密签名
        return sendMessage;
    }

    @Inner(value = false)
    @RequestMapping("/test")
    public void test(@RequestBody String request) throws Exception {
        rabbitService.send(request, mqExchangeConfig.getExchangeName(), config.getRouteKey());
    }
}
