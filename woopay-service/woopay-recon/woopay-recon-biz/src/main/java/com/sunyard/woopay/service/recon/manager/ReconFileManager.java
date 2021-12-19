package com.sunyard.woopay.service.recon.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 对账文件
 * @createTime 2021/12/18 10:10
 */
@Slf4j
@Service
public class ReconFileManager {

    @XxlJob("")
    public R ReconFile(){
        try {
            return null;
        } catch (Exception e) {
            log.error("对账文件生成，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}
