package com.sunyard.woopay.common.core.dto;

import com.sunyard.woopay.common.core.exception.ParamValidateException;
import com.sunyard.woopay.common.core.util.StringUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description 统一请求基类
 * @Author zhangxin
 * @Date 2020/2/11 15:51
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseReqDto<T extends BaseReqContentDto> implements Serializable {

    /**
     * 系统编号
     */
    private String bizSysId;


    /**
     * 用户编号
     */
    private String bizUsrId;


    /**
     * 系统参数
     */
    private T bizContent;

    public void validateParam() {
        if(StringUtils.isEmpty(bizSysId)){
            throw ParamValidateException.BIZSYSId_PARAM_IS_NULL;
        }
    }
}
