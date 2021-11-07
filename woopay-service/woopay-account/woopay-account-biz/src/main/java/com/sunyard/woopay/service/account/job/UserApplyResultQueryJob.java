package com.sunyard.woopay.service.account.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.QueryFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.account.entity.VAccountApplyLog;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.ApplyRabbitConfig;
import com.sunyard.woopay.service.account.service.VAccountApplyLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 18:56
 * @Description: 进件结果同步
 */
@Slf4j
@Component
public class UserApplyResultQueryJob{

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private ApplyRabbitConfig rabbitDirectConfig;

    @Autowired
    private VAccountApplyLogService vAccountApplyLogService;


    /**
     * 轮询用户进件结果
     */
    public void executeQueryUserApplyResult(){

        // 查询佣进件状态不明确的进件流水
        List<VAccountApplyLog> vAccountApplyLogs = vAccountApplyLogService.list(
                Wrappers.<VAccountApplyLog>lambdaQuery()
                        .eq(VAccountApplyLog::getIsQuery, QueryFlagEnum.NO.getCode())
                        .eq(VAccountApplyLog::getStatus, UserApplyEnum.APPLY_INIT.getCode())
                        .or().eq(VAccountApplyLog::getStatus, UserApplyEnum.APPLY_EXECUTE.getCode()));
        log.info("等待查询用户进件结果 size：{}", vAccountApplyLogs.size());

        for (VAccountApplyLog vAccountApplyLog : vAccountApplyLogs){
            try {
                MessageDto messageDto = buildMessage(vAccountApplyLog);
                // 存放队列（延迟处理）
                rabbitService.sendMsgDelay(
                        rabbitDirectConfig.getAccountApplyExchangeName(),
                        rabbitDirectConfig.getAccountApplyRouteKey(), messageDto, 0);

                // 触发轮询，下一次轮询不再进入队列
                vAccountApplyLog.setIsQuery(QueryFlagEnum.YES.getCode());
                vAccountApplyLogService.update(vAccountApplyLog);

            } catch (Exception e){
                log.error("用户进件状态查询，存放队列失败，{}", vAccountApplyLog.getApplyId(), e);
            }
        }
    }

    /**
     * 组装消息
     * @param vAccountApplyLog
     * @return
     */
    private MessageDto buildMessage(VAccountApplyLog vAccountApplyLog){
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        // 进件数据
        Map<String, Object> data = new HashMap<>();
        data.put("applyId", vAccountApplyLog.getApplyId());
        messageDto.setMessageData(JSONObject.toJSONString(data));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(DateUtils.getDateTime());
        return messageDto;
    }

}
