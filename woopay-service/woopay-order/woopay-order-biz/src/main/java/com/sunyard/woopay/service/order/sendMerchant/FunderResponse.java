package com.sunyard.woopay.service.order.sendMerchant;

import com.alibaba.csp.sentinel.util.StringUtil;
import com.sunyard.woopay.common.core.annotation.SignField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 11:10
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FunderResponse<T> implements Serializable {

    /**
     * 应答码
     * <p>
     * 10000 接口调用成功，调用结果请参考具体的API文档所对应的业务返回参数
     * 20000 服务不可用
     * 20001 授权权限不足
     * 40001 缺少必选参数
     * 40002 非法的参数
     * 40004 业务处理失败,对应业务错误码，明细错误码和解决方案请参见具体的API接口文档
     * 40006 权限不足
     */
	@SignField
    private String code;

    /**
     * 应答码描述
     */
	@SignField
    private String msg;

    /**
     * 明细返回码
     */
    private String subCode;

    /**
     * 明细返回码描述
     */
    private String subMsg;

    /**
     * 签名
     */
    private String sign;

    /**
     * 应答业务参数
     */
    private T data;

    /**
     * 密文
     */
	@SignField
    private String bizContent;

    boolean isSuccess() {
        return StringUtil.equals("10000", code);
    }
}
