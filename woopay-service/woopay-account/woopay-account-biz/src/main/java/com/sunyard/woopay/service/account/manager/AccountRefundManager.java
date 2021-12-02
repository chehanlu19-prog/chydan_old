package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.account.dto.resp.OpenAccountRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 退款下账
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class AccountRefundManager {

    /**
     * 受理退款下账
     * @param openAccountApplyReqDto
     * @return
     */
    public OpenAccountRespDto postOpenApply(OpenAccountReqDto openAccountApplyReqDto){
        log.info("收到退款下账请求:{}", JSONUtil.toJsonStr(openAccountApplyReqDto));
        // 参数校验

        // 业务校验

        return null;
    }
}
