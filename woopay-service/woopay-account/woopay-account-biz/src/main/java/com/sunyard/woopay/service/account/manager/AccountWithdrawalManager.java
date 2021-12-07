package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.account.dto.req.AmtWithdrawalAcctReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 资金提现
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class AccountWithdrawalManager {

    /**
     * 资金提现
     * @param amtWithdrawalAcctReqDto
     * @return
     */
    public R withdrawalAcctTradeAmt(AmtWithdrawalAcctReqDto amtWithdrawalAcctReqDto){
        log.info("收到资金提现请求:{}", JSONUtil.toJsonStr(amtWithdrawalAcctReqDto));
        // 参数校验

        // 业务校验

        return null;
    }
}
