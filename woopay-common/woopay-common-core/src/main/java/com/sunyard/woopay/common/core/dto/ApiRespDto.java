package com.sunyard.woopay.common.core.dto;

import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.exception.BaseException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "API统一应答格式")
public class ApiRespDto<T> implements Serializable {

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
    @ApiModelProperty(value = "应答码")
    private String code;

    /**
     * 应答码描述
     */
    @SignField
    @ApiModelProperty(value = "应答码描述")
    private String msg;

    /**
     * 明细返回码
     */
    @SignField
    @ApiModelProperty(value = "明细返回码")
    private String subCode;

    /**
     * 明细返回码描述
     */
    @SignField
    @ApiModelProperty(value = "明细返回码描述")
    private String subMsg;

    /**
     * 签名
     */
    @ApiModelProperty(value = "签名")
    private String sign;

    /**
     * 应答业务参数
     */
    @ApiModelProperty(value = "应答业务参数", hidden = true)
    private T content;

    @SignField
    @ApiModelProperty(value = "业务参数密文")
    private String bizContent;

    public static ApiRespDto success(ResponseDto response) {
        return new ApiRespDto(ApiRespCode.SUCCESS.code(), ApiRespCode.SUCCESS.msg(), response.getSubCode(), response.getSubMsg(), null, response.getBizContent(), null);

    }

    public static ApiRespDto fail(ResponseDto response) {
        return new ApiRespDto(ApiRespCode.FAIL.code(), ApiRespCode.FAIL.msg(), StringUtils.isEmpty(response.getSubCode()) ? response.getCode() : response.getSubCode(), StringUtils.isEmpty(response.getSubMsg()) ? response.getMsg() : response.getSubMsg(), null, response.getBizContent(), null);
    }

    public static ApiRespDto ok(ResponseDto response) {
        return new ApiRespDto(response.getCode(), response.getMsg(), response.getSubCode(), response.getSubMsg(), null, response.getBizContent(), null);
    }

    public static ApiRespDto success() {
        ApiRespDto apiRespDto = new ApiRespDto();
        apiRespDto.setCode(ApiRespCode.SUCCESS.code());
        apiRespDto.setMsg(ApiRespCode.SUCCESS.msg());
        return apiRespDto;
    }

    public ApiRespDto build(T response) {
        this.content = response;
        return this;
    }

    public static ApiRespDto fail(String code, String msg, String subCode, String subMsg, String sign) {
        return new ApiRespDto(code, msg, subCode, subMsg, sign);
    }

    public static ApiRespDto fail(String code, String msg) {
        return new ApiRespDto(code, msg, null, null, null);
    }

    public static ApiRespDto fail(ApiRespCode apiRespCode, BaseException baseException) {
        return new ApiRespDto(apiRespCode.getCode(), apiRespCode.getMsg(), baseException.getErrCode(), baseException.getMessage(), null);
    }

    public ApiRespDto(String code, String msg, String subCode, String subMsg, String sign) {
        this.code = code;
        this.msg = msg;
        this.subCode = subCode;
        this.subMsg = subMsg;
        this.sign = sign;
    }

}
