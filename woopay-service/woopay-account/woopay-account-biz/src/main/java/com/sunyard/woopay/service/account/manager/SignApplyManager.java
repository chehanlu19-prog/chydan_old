package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.account.service.AcctLogProcessService;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 签约申请
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class SignApplyManager {

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AcctLogProcessService acctLogProcessService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    /**
     * 签约申请
     * @param openAccountReqDto
     * @return
     */
    public R signApplyHandler(OpenAccountReqDto openAccountReqDto){
        try {
            log.info("收到开户申请请求:{}", JSONUtil.toJsonStr(openAccountReqDto));

            return null;
        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 签约结果查询
     * @param openAccountReqDto
     * @return
     */
    public R signApplyQueryHandler(OpenAccountReqDto openAccountReqDto){
        try {
            log.info("收到开户申请请求:{}", JSONUtil.toJsonStr(openAccountReqDto));

            return null;
        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}
