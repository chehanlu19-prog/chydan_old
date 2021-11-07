package com.sunyard.woopay.service.recon.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.recon.dto.BoaTaskRequestDto;
import com.sunyard.woopay.service.recon.dto.BoaTaskResponseDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.enums.ParamException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.recon.service.BoaEventService;
import com.sunyard.woopay.service.recon.service.BoaEventTaskService;
import com.sunyard.woopay.service.report.feign.WoopayRouteFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 18:51
 * @Description: 对账处理服务
 */
@Slf4j
@Component
@Scope(value = "request", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class BoaTaskManager {

    @Autowired
    private TxnBaseFeign txnBaseFeign;

    @Autowired
    private WoopayRouteFeign woopayRouteFeign;

    @Autowired
    private BoaEventService boaEventService;

    @Autowired
    private BoaBillTaskService boaBillTaskService;

    @Autowired
    private BoaEventTaskService boaEventTaskService;

    /**
     * 对账任务主流程
     * @param boaTaskRequestDto
     * @return
     */
    public BoaTaskResponseDto execute(BoaTaskRequestDto boaTaskRequestDto){
        log.info("收到对账任务请求：{}", JSONUtil.toJsonStr(boaTaskRequestDto));
        // 校验请求参数
        boaTaskRequestDto.validateParam();
        // 查询对账事件详情
        List<BoaEvent> boaEvents = boaEventService.findBoaEvent(boaTaskRequestDto.getEventId());
        for(BoaEvent boaEvent : boaEvents){
            try {
                log.info("执行对账事件，事件内容【{}】", JSONObject.toJSON(boaEvent));
                // 校验对账事件
                verifyBoaEvent(boaEvent);
                // 根据对账事件类型，查询业务系统（默认查询所有）
                R bizSysResp = txnBaseFeign.findBizSysByEvent(boaTaskRequestDto.getBizSysId(), boaEvent.getEventType());
                if(bizSysResp.getCode() == 1 || bizSysResp.getData() == null){
                    continue;
                }
                List<BizSysInfo> bizSysInfos = JSON.parseArray(JSON.toJSONString(bizSysResp.getData()), BizSysInfo.class);
                for(BizSysInfo bizSysInfo : bizSysInfos){
                    // 记录对账任务
                    String eventId = boaEvent.getEventId();
                    String bizSysId = bizSysInfo.getBizSysId();
                    String boaDate = boaTaskRequestDto.getBoaDate();
                    BoaBillTask boaBillTask = boaBillTaskService.saveTask(eventId, bizSysId, boaDate);
                    log.info("记录对账任务：{}", JSONUtil.toJsonStr(boaBillTask));

                    log.info("异步执行对账任务：{}", boaBillTask.getId());
                    boaEventTaskService.execute(boaEvent, boaEvent.getBoaEventParamChannel(), boaBillTask);
                }
            } catch (Exception e) {
                log.error("对账事件任务【{}】，执行失败", boaEvent.getEventId(), e);
            }
        }
        return BoaTaskResponseDto.ok();
    }

    private void verifyBoaEvent(BoaEvent boaEvent) {
    	// 校验对账事件
        if(null == boaEvent){
            throw new BoaException(ParamException.ILLEGAL_EVENT_ID);
        }
        // 校验通道配置是否正常
		if(null == boaEvent.getBoaEventParamChannel()){
			throw new BoaException(ParamException.ILLEGAL_CHANNEL_ID);
		}
    }
}
