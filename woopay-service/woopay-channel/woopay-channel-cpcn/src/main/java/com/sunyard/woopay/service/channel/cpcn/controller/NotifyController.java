//package com.sunyard.woopay.service.channel.cpcn.controller;
//
//import cn.hutool.json.JSONUtil;
//import com.sunyard.woopay.common.core.util.XmlUtils;
//import com.sunyard.woopay.common.security.annotation.Inner;
//import com.sunyard.woopay.common.security.service.SignService;
//import com.sunyard.woopay.service.channel.cpcn.dto.BaseRes;
//import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
//import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
//import com.sunyard.woopay.service.channel.cpcn.dto.NotifyRequest;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import payment.api.notice.Notice4618Request;
//import payment.api.notice.NoticeRequest;
//import payment.api.tx.TxBaseResponse;
//
//import java.util.Map;
//
///**
// * @author wd
// * @program: epay
// * @description: 微信支付结果异步通知
// * @date 2021-04-21 09:57:41
// * @Version 1.0
// */
//@Slf4j
//@RestController
//@RequestMapping("/zjpay")
//public class NotifyController {
//
//    @Autowired
//    private SignService signService;
//
//    @Autowired
//    @Qualifier
//    private Map<String, NotifyService> notifyServiceMap;
//    /**
//     * 接收通知
//     * @param request
//     * @return
//     */
//    @Inner(value = false)
//    @RequestMapping("/notify")
//    public String notify(InteractionDto request) throws Exception{
//        log.info("收到消息:{}", JSONUtil.toJsonStr(request));
//        //进行验签
//		NoticeRequest noticeRequest = new NoticeRequest(request.getMessage(),request.getSignature());
//		//获取报文
//		Notice4618Request notice4618Request = new Notice4618Request(noticeRequest.getDocument())
//        String message  = signService.decode(request.getMessage());
//        log.info("收到消息明文:{}", message);
//        // 验证签名
//        boolean signResult = signService.verify(request.getMessage(), request.getSignature());
//        if(!signResult){
//            throw new RuntimeException("收到异步通知, 签名验证未通过");
//        }
//        // 解析报文, 识别交易码
//        NotifyRequest notifyRequest = XmlUtils.toBean(message, NotifyRequest.class);
//        NotifyService notifyService = notifyServiceMap.get(notifyRequest.getTxCode());
//        if(notifyService == null){
//            throw new RuntimeException("不支持该交易类型");
//        }
//        notifyService.execute(message);
//        // 组装返回报文
//        CommonResHead resHead = new CommonResHead("2000", "OK.");
//        BaseRes res = new BaseRes(resHead, "2.1");
//        String plaintext = XmlUtils.toXml(res);
//		TxBaseResponse
//        // 加密签名
//        return signService.encode(plaintext);
//    }
//
//	@Inner(value = false)
//	@RequestMapping("/test")
//    public String test(){
//    	return "222";
//	}
//}
