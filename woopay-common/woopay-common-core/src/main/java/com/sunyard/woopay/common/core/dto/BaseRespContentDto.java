package com.sunyard.woopay.common.core.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description 统一应答业务数据基类
 * @Author zhangxin
 * @Date 2020/3/16 11:32
 * @Version 1.0
 */
@Data
public class BaseRespContentDto implements Serializable {
    /**
     * 业务结果
     */
    private boolean result;

    /**
     * 结果描述
     */
    private String resultMsg;

    public boolean isResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }

    public Boolean getResult() {
        return result;
    }

    public String getResultMsg() {
        return resultMsg;
    }

    public void setResultMsg(String resultMsg) {
        this.resultMsg = resultMsg;
    }

    public BaseRespContentDto(boolean result, String resultMsg) {
        this.result = result;
        this.resultMsg = resultMsg;
    }

    public BaseRespContentDto() {
    }
}
