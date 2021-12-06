package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 资金分账
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class AccountSplitManager {

    /**
     * 资金分账
     * @param amtSplitAcctReqDto
     * @return
     */
    public R splitAcctTradeAmt(AmtSplitAcctReqDto amtSplitAcctReqDto){
        log.info("收到资金分账请求:{}", JSONUtil.toJsonStr(amtSplitAcctReqDto));
        // 参数校验

        // 业务校验

        return null;
    }
}
