package com.sunyard.woopay.service.channel.cpcn.service.impl;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.MapUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.XmlUtils;
import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.service.SendService;
import com.sunyard.woopay.service.channel.cpcn.service.SignService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 19:12
 */
@Slf4j
@Service
public class DefaultSendService implements SendService {

    @Autowired
    private SignService signService;

    @Override
    public String execute(BaseRequest request) throws Exception {
        // 原始xml报文
        String plainMessage = XmlUtils.toXml(request);
		log.info("组装的原始xml报文：{}",plainMessage);
        // 生成发送报文
        InteractionDto interactionDto = signService.sign(plainMessage);
        log.info("生成的发送中金的报文：{}",JSONUtil.toJsonStr(interactionDto));
        if (StringUtils.isEmpty(request.getUrl())) {
            return JSONUtil.toJsonStr(interactionDto);
        }
        // 请求中金接口
        String response = HttpUtil.post(request.getUrl(), MapUtils.toMap(interactionDto));
        // 处理返回数据
        String data[] = response.split(",");
        if (ArrayUtil.isEmpty(data)) {
            throw new RuntimeException("通道返回数据格式异常");
        }
        log.info("======================收到中金系统返回数据:{}", response);
        String respMessage = data[0];
        String respSignaure = data[1];
        String message = signService.decode(respMessage);
        log.info("返回报文：{}", message);
        boolean verifyResult = signService.verify(respMessage, respSignaure);
        if (!verifyResult) {
            throw new RuntimeException("返回数据未通过签名验证");
        }
        // 解密报文
        return message;
    }
}
