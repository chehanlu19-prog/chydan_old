package com.sunyard.woopay.service.account.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QueryFlagEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.account.entity.VAcctLog;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.TradeRabbitConfig;
import com.sunyard.woopay.service.account.service.VAcctLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description:
 */
@Slf4j
@Component
public class VirtualAcctPayQueryJob {

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private TradeRabbitConfig tradeRabbitDirectConfig;

    @Autowired
    private VAcctLogService vAcctLogService;

    /**
     * 轮询支付记账流水状态
     */
    public void executeQueryAcctPayResult(){
        List<VAcctLog> vAcctLogs = vAcctLogService.list(
                Wrappers.<VAcctLog>lambdaQuery()
                        .eq(VAcctLog::getQueryFlag, QueryFlagEnum.NO.getCode())
                        .eq(VAcctLog::getStatus, AcctStatusEnum.INIT.getCode())
                        .or().eq(VAcctLog::getStatus, AcctStatusEnum.EXECUTE.getCode())
                        .or().eq(VAcctLog::getStatus, AcctStatusEnum.PARTIALLY_SUCCEE.getCode()));
        log.info("等待查询支付记账结果 size：{}", vAcctLogs.size());
        for (VAcctLog vAcctLog : vAcctLogs){
            try {
                // 存放队列（延迟处理）
                MessageDto messageDto = buildMessage(vAcctLog);
                // 将消息数据，携带绑定键值，发送到交换机
                rabbitService.sendMsgDelay(
                        tradeRabbitDirectConfig.getPollPayExchangeName(),
                        tradeRabbitDirectConfig.getPollPayRouteKey(), messageDto, 0);
                // 触发轮询，下一次轮询不再进入队列
                vAcctLog.setQueryFlag(QueryFlagEnum.YES.getCode());
                vAcctLogService.updateVacctLog(vAcctLog);
            } catch (Exception e){
                log.error("轮询支付记账流水状态，存放队列失败，AcctId：{}", vAcctLog.getAcctId(), e);
            }
        }
    }

    /**
     * 组装消息
     * @param vAcctLog
     */
    private MessageDto buildMessage(VAcctLog vAcctLog) {

        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        // 进件数据
        Map<String, Object> data = new HashMap<>();
        data.put("acctId", vAcctLog.getAcctId());
        messageDto.setMessageData(JSONObject.toJSONString(data));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(DateUtils.getDateTime());
        return messageDto;
    }
}
