package com.sunyard.woopay.common.core.dto;

import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.exception.BaseException;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description Api 统一响应体
 * @Author : li.xiang
 * @Date : 2022/7/14 11:10
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "API统一应答格式")
public class NewApiRespDto<T> implements Serializable {

    /**
     * 应答码
     * <p>
     * 10000 接口调用成功，调用结果请参考具体的API文档所对应的业务返回参数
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
     * 签名
     */
    @ApiModelProperty(value = "签名")
    private String sign;

	/**
	 * 应答业务参数
	 */
/*	@ApiModelProperty(value = "应答业务参数", hidden = true)
	private T content;*/

	@ApiModelProperty(value = "应答业务参数", hidden = true)
	private T data;

	@SignField
	@ApiModelProperty(value = "应答业务字符串")
	private String bizContent;



	public static NewApiRespDto success(NewResponseDto response) {
        return new NewApiRespDto(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(),  null,response.getData(),null);


    }

    public static NewApiRespDto fail(NewResponseDto response) {
        return new NewApiRespDto( response.getCode() , response.getMsg(), null,response.getData(),null);
    }

    public static NewApiRespDto ok(NewResponseDto response) {
        return new NewApiRespDto(response.getCode(), response.getMsg(),null, response.getData(),null);
    }

    public static NewApiRespDto success() {
        NewApiRespDto apiRespDto = new NewApiRespDto();
        apiRespDto.setCode(ResultCode.SUCCESS.getCode());
        apiRespDto.setMsg(ResultCode.SUCCESS.getMsg());
        return apiRespDto;
    }

    public NewApiRespDto build(T response) {
        this.data = response;
        return this;
    }

    public static NewApiRespDto fail(String code, String msg, String sign) {
        return new NewApiRespDto(code, msg, sign);
    }

    public static NewApiRespDto fail(String code, String msg) {
        return new NewApiRespDto(code, msg,null);
    }

    public static NewApiRespDto fail(BaseException baseException) {
        return new NewApiRespDto(baseException.getErrCode(), baseException.getMessage(), null);
    }

    public NewApiRespDto(String code, String msg, String sign) {
        this.code = code;
        this.msg = msg;
        this.sign = sign;
    }

}
