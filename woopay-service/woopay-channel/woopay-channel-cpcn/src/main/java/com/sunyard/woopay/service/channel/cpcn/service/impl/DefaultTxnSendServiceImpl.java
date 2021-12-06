package com.sunyard.woopay.service.channel.cpcn.service.impl;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.http.HttpUtil;
import com.sunyard.woopay.common.core.util.MapUtils;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.service.SignService;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.tx.TxBaseRequest;

import java.net.URLEncoder;
import java.util.Map;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/11/22 10:03
 */
@Slf4j
@Service
public class DefaultTxnSendServiceImpl implements TxnSendService {

    @Autowired
    private SignService signService;

    @Override
    public String execute(String url, TxBaseRequest baseRequest) throws Exception {
        // 组装报文
        baseRequest.process();
		String requestSignature = URLEncoder.encode(baseRequest.getRequestSignature(), "UTF-8");
		String requestMessage = URLEncoder.encode(baseRequest.getRequestMessage(), "UTF-8");
        log.debug("txnCode=[{}],request plaintext=[{}]", baseRequest.getTxCode(), baseRequest.getRequestPlainText());
        log.debug("txnCode=[{}],request message=[{}]", baseRequest.getTxCode(), requestMessage);
        log.debug("txnCode=[{}],request signature=[{}]", baseRequest.getTxCode(), requestSignature);
        // 生成发送报文
        InteractionDto interactionDto = new InteractionDto(requestMessage, requestSignature);
		log.debug("message={}",interactionDto.getMessage());
		Map<String, Object> map = MapUtils.toMap(interactionDto);
		String response = HttpUtil.post(url, MapUtils.toMap(interactionDto));
        log.debug("txnCode=[{}],response data=[{}]", baseRequest.getTxCode(), response);
        // 处理返回数据
        String data[] = response.split(",");
        if (ArrayUtil.isEmpty(data) || data.length < 2) {
            throw new RuntimeException("CPCN response data format is incorrect!!");
        }
        String respMessage = data[0];
        String respSignaure = data[1];
        String message = signService.decode(respMessage);
        log.debug("txnCode=[{}],response plaintext=[{}]", baseRequest.getTxCode(), message);
        boolean verifyResult = signService.verify(respMessage, respSignaure);
        if (!verifyResult) {
            throw new RuntimeException("CPCN response signature verification failed");
        }
        // 解密报文
        return message;
    }
}
