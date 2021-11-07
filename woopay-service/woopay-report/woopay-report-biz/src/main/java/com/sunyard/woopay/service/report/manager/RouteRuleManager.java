package com.sunyard.woopay.service.report.manager;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.report.entity.BizSysRouteInfo;
import com.sunyard.woopay.service.report.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.report.exception.WoopayRouteBizException;
import com.sunyard.woopay.service.report.service.BizSysRouteInfoService;
import com.sunyard.woopay.service.report.service.BizSysRouteRuleInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

/**
 * @Description 业务系统路由
 * @Author : daoq.c
 * @Date : 2021/2/1 16:30
 * @Version : 1.0
 */
@Slf4j
@Service
public class RouteRuleManager {

    @Autowired
    private BizSysRouteInfoService bizSysRouteInfoService;

    @Autowired
    private BizSysRouteRuleInfoService bizSysRouteRuleInfoService;

    /**
     * 筛选路由规则信息
     * @param bizSysId
     * @param routeId
     * @param gateBankId
     * @param txnAmt
     * @return
     */
    public ResponseDto lookForRouteRule(String bizSysId, String routeId, String gateBankId, String txnAmt){
        // 查找路由信息
        BizSysRouteInfo bizSysRouteInfo = bizSysRouteInfoService.getOne(bizSysId, routeId);
        if(null ==  bizSysRouteInfo){
            throw WoopayRouteBizException.ROUTE_INFO_NOT_EXIST;
        }

        // 查找并筛选路由规则信息
        List<BizSysRouteRuleInfo> routeRuleInfos = bizSysRouteRuleInfoService.findAll(bizSysId, routeId, gateBankId);
        // 生成随机数
        int probablity = new Random().nextInt(100);
        for(BizSysRouteRuleInfo routeRuleInfo : routeRuleInfos){
            try {
                // 校验订单交易时间，必须要在可允许交易的时间段内
                if(! verifyTimeScope(routeRuleInfo.getTimeScope())){
                    continue;
                }
                // 校验金额下限，下限金额值大于订单金额时，不采用这条路由规则
                if(routeRuleInfo.getMinAmt().compareTo(BigDecimal.ZERO)==1 && routeRuleInfo.getMinAmt().compareTo(new BigDecimal(txnAmt))==1){
                    continue;
                }
                // 校验金额上限，订单金额大于上限金额值时，不采用这条路由规则
                if(routeRuleInfo.getMaxAmt().compareTo(BigDecimal.ZERO)==1 && new BigDecimal(txnAmt).compareTo(routeRuleInfo.getMaxAmt())==1){
                    continue;
                }
                // 随机数小于或等于执行概率时，选择该路由规则配置
                if (new BigDecimal(probablity).compareTo(new BigDecimal(routeRuleInfo.getProbability())) == -1
                        || new BigDecimal(probablity).compareTo(new BigDecimal(routeRuleInfo.getProbability())) == 0) {
                    return ResponseDto.successResp(routeRuleInfo);
                }
            }catch (Exception e){
                log.error("筛选路由规则，执行异常：{}", e);
				return ResponseDto.failureResp("400041",e.getMessage());
            }
        }
        return ResponseDto.successResp(null);
    }


    /**
     * 校验交易是否在可允许的交易时间段内
     * @param timeScope
     * @return
     */
    private boolean verifyTimeScope(String timeScope){
        try{
            if(StringUtils.isNotEmpty(timeScope.trim())){
                // 处理数据
                int startTime = Integer.valueOf(timeScope.substring(0, 6));
                int endTime = Integer.valueOf(timeScope.substring(6));

                // 获取当前系统时间，进行比较
                int sysTime = Integer.valueOf(DateUtils.getTime());
                if(startTime <= sysTime && endTime >= sysTime){
                    return true;
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }

}
