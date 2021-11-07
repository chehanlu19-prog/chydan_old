package com.sunyard.woopay.service.recon.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.BoaTaskEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.recon.dto.BillCreateRequestDto;
import com.sunyard.woopay.service.recon.dto.BillCreateResponseDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.service.BillFileHandlerService;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.report.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.report.feign.WoopayRouteFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 18:51
 * @Description: 对账文件生成
 */
@Slf4j
@Component
public class BillCreateManager {

    @Autowired
    private TxnBaseFeign txnBaseFeign;

    @Autowired
    private WoopayRouteFeign woopayRouteFeign;

    @Autowired
    private BoaBillTaskService boaBillTaskService;

    @Autowired
    private BillFileHandlerService billFileHandlerService;

    /**
     * 对账单生成（主流程）
     * @param billCreateRequestDto
     */
    public BillCreateResponseDto boaBillCreateHandler(BillCreateRequestDto billCreateRequestDto){
        // 查询开通了支付通道的业务系统
        R result = txnBaseFeign.findBizSysAndChannel(billCreateRequestDto.getBizSysId());
        log.info("查询业务系统，数据:{}", JSONUtil.toJsonStr(result));
        if(result.getCode() == 1 || result.getData() == null){
            throw new RuntimeException("业务系统配置查询失败");
        }
        // 解析转换数据集合
        List<BizSysInfo> bizSysInfos = JSON.parseArray(JSON.toJSONString(result.getData()), BizSysInfo.class);
        for(BizSysInfo bizSysInfo : bizSysInfos){
            log.info("校验业务系统{}对账任务进度", bizSysInfo.getBizSysId());
            verifyFinishBoaTask(bizSysInfo, billCreateRequestDto.getBoaDate());

            log.info("开始执行对账文件生成");
            billFileHandlerService.createBillFile(bizSysInfo, billCreateRequestDto);
        }
        return BillCreateResponseDto.ok(billCreateRequestDto.getBoaDate(), billCreateRequestDto.getBizSysId());
    }

    /**
     * 校验对账任务是否完成
     * @param bizSysInfo
     * @param boaDate
     */
    private void verifyFinishBoaTask(BizSysInfo bizSysInfo, String boaDate) {
        // 查询业务系统支付通道配置
        R result = woopayRouteFeign.findBizSysMchChannelConf(bizSysInfo.getBizSysId());
        if(result.getCode()==1 || null==result.getData()){
            throw new RuntimeException("查询业务系统支付通道配置失败");
        }
        List<BizSysMchChannelConf> bizSysMchChannelConfs = JSON.parseArray(JSON.toJSONString(result.getData()), BizSysMchChannelConf.class);
        for(BizSysMchChannelConf bizSysMchChannelConf: bizSysMchChannelConfs){
            // 查询对账任务，判断是否已成功完成任务进度
            List<BoaBillTask> boaBillTasks = boaBillTaskService.findBoaBillTasks(bizSysInfo.getBizSysId(), boaDate, bizSysMchChannelConf.getGateChnId());
            if(boaBillTasks.size() == 0){
                throw new RuntimeException("业务系统["+bizSysInfo.getBizSysId()+"]未完成对账任务");
            }
            boolean finish = boaBillTasks.stream().anyMatch(
                    boaBillTask -> boaBillTask.getState().equals(BoaTaskEnum.FINISH.getStatus()));
            if(!finish){
                throw new RuntimeException("业务系统["+bizSysInfo.getBizSysId()+"]未完成对账任务");
            }
        }
    }
}