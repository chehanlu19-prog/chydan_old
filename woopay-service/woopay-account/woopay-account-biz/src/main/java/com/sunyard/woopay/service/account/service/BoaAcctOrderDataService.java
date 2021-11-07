package com.sunyard.woopay.service.account.service;

import com.sunyard.woopay.service.account.dto.BoaAcctConsumeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRechargeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRefundConsumeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRefundRechargeDto;

import java.util.List;

/**
 * Created by Administrator on 2021/6/4 0004.
 */
public interface BoaAcctOrderDataService {

    int countBoaAcctConsume(String boaDate, String bizSysId);

    List<BoaAcctConsumeDto> pageQueryBoaAcctConsume(int pageSize, int start, String boaDate, String bizSysId);

    int countBoaAcctRecharge(String boaDate, String bizSysId);

    List<BoaAcctRechargeDto> pageQueryBoaAcctRecharge(int pageSize, int startIndex, String boaDate, String bizSysId);

    int countBoaAcctRefundConsume(String boaDate, String bizSysId);

    List<BoaAcctRefundConsumeDto> pageQueryBoaAcctRefundConsume(int pageSize, int start, String boaDate, String bizSysId);

    int countBoaAcctRefundRecharge(String boaDate, String bizSysId);

    List<BoaAcctRefundRechargeDto> pageQueryBoaAcctRefundRecharge(int pageSize, int startIndex, String boaDate, String bizSysId);

}
