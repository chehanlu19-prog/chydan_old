package com.sunyard.woopay.service.account.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.service.account.dto.BoaAcctConsumeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRechargeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRefundConsumeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRefundRechargeDto;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import com.sunyard.woopay.service.account.entity.VAcctRefundConsumeLog;
import com.sunyard.woopay.service.account.entity.VAcctRefundRechargeLog;
import com.sunyard.woopay.service.account.mapper.VAcctConsumeLogMapper;
import com.sunyard.woopay.service.account.mapper.VAcctRechargeLogMapper;
import com.sunyard.woopay.service.account.mapper.VAcctRefundConsumeLogMapper;
import com.sunyard.woopay.service.account.mapper.VAcctRefundRechargeLogMapper;
import com.sunyard.woopay.service.account.service.BoaAcctOrderDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by Administrator on 2021/6/4 0004.
 */
@Slf4j
@Service
public class BoaAcctOrderDataServiceImpl implements BoaAcctOrderDataService {

    @Autowired
    private VAcctConsumeLogMapper vAcctConsumeLogMapper;

    @Autowired
    private VAcctRechargeLogMapper vAcctRechargeLogMapper;

    @Autowired
    private VAcctRefundConsumeLogMapper vAcctRefundConsumeLogMapper;

    @Autowired
    private VAcctRefundRechargeLogMapper vAcctRefundRechargeLogMapper;

    @Override
    public int countBoaAcctConsume(String boaDate, String bizSysId) {
        return vAcctConsumeLogMapper.selectCount(
                Wrappers.<VAcctConsumeLog>lambdaQuery()
                        .eq(VAcctConsumeLog::getBizSysId, bizSysId)
                        .eq(VAcctConsumeLog::getAcctDate, boaDate));
    }

    @Override
    public List<BoaAcctConsumeDto> pageQueryBoaAcctConsume(int pageSize, int start,
                                                           String boaDate, String bizSysId) {
        return vAcctConsumeLogMapper.pageQueryBoaAcctConsume(pageSize, start, boaDate, bizSysId);
    }

    @Override
    public int countBoaAcctRecharge(String boaDate, String bizSysId) {
        return vAcctRechargeLogMapper.selectCount(
                Wrappers.<VAcctRechargeLog>lambdaQuery()
                        .eq(VAcctRechargeLog::getBizSysId, bizSysId)
                        .eq(VAcctRechargeLog::getAcctDate, boaDate));
    }

    @Override
    public List<BoaAcctRechargeDto> pageQueryBoaAcctRecharge(int pageSize, int startIndex,
                                                             String boaDate, String bizSysId) {
        return vAcctRechargeLogMapper.pageQueryBoaAcctRecharge(pageSize, startIndex, boaDate, bizSysId);
    }

    @Override
    public int countBoaAcctRefundConsume(String boaDate, String bizSysId) {
        return vAcctRefundConsumeLogMapper.selectCount(
                Wrappers.<VAcctRefundConsumeLog>lambdaQuery()
                        .eq(VAcctRefundConsumeLog::getBizSysId, bizSysId)
                        .eq(VAcctRefundConsumeLog::getAcctDate, boaDate));
    }

    @Override
    public List<BoaAcctRefundConsumeDto> pageQueryBoaAcctRefundConsume(int pageSize, int start,
                                                                       String boaDate, String bizSysId) {
        return vAcctRefundConsumeLogMapper.pageQueryBoaAcctRefundConsume(pageSize, start, boaDate, bizSysId);
    }

    @Override
    public int countBoaAcctRefundRecharge(String boaDate, String bizSysId) {
        return vAcctRefundRechargeLogMapper.selectCount(
                Wrappers.<VAcctRefundRechargeLog>lambdaQuery()
                        .eq(VAcctRefundRechargeLog::getBizSysId, bizSysId)
                        .eq(VAcctRefundRechargeLog::getAcctDate, boaDate));
    }

    @Override
    public List<BoaAcctRefundRechargeDto> pageQueryBoaAcctRefundRecharge(int pageSize, int startIndex,
                                                                         String boaDate, String bizSysId) {
        return vAcctRefundRechargeLogMapper.pageQueryBoaAcctRefundRecharge(pageSize, startIndex, boaDate, bizSysId);
    }
}
