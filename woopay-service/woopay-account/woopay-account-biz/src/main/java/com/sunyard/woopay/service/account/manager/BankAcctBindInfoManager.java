package com.sunyard.woopay.service.account.manager;

import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.service.account.service.BankAcctBindInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2022/1/19 9:40
 */
@Service
public class BankAcctBindInfoManager {

    @Autowired
    private BankAcctBindInfoService bankAcctBindInfoService;

    public List<BankAcctBindInfo> selectOrganWithdraw(BankAcctBindInfo bankAcctBindInfo) {
        BankAcctBindInfo condition = new BankAcctBindInfo();
        condition.setBindType("0");
        condition.setBlngSrcTp(bankAcctBindInfo.getBlngSrcTp());
        condition.setBlngSrcId(bankAcctBindInfo.getBlngSrcId());
        condition.setBindStatus("0");
        return null;
    }
}
