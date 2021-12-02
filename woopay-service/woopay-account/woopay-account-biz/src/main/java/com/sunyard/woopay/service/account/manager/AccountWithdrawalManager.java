package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.account.dto.resp.OpenAccountRespDto;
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
     * 受理资金提现
     * @param openAccountApplyReqDto
     * @return
     */
    public OpenAccountRespDto postOpenApply(OpenAccountReqDto openAccountApplyReqDto){
        log.info("收到资金提现请求:{}", JSONUtil.toJsonStr(openAccountApplyReqDto));
        // 参数校验

        // 业务校验

        return null;
    }
}
