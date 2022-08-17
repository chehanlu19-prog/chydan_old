package com.sunyard.woopay.common.core.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 内部服务调用统一返回对象
 * @Author zhangxin
 * @Date 2018/7/3 10:32
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@ApiModel(value = "内部服务调用统一返回对象")
public class NewResponseDto<T> {
	/**
	 * 返回码
	 * <p>
	 * 10000 接口调用成功，调用结果请参考具体的API文档所对应的业务返回参数
	 */
	@ApiModelProperty(value="返回码")
	private String code;
	/**
	 * 返回码描述
	 */
	@ApiModelProperty(value="返回码描述")
	private String msg;
	/**
	 * 详细的业务数据
	 */
	@ApiModelProperty(value="详细的业务数据")
	private T data;

	public static NewResponseDto successResp(Object data) {
		return new NewResponseDto(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(),data);
	}

	public static NewResponseDto failureResp(String code, String msg) {
		return new NewResponseDto( code, msg, null);
	}


	/**
	 * 判断接口是否调用成功
	 */
	public boolean isSuccess() {
		if (!code.equals(ResultCode.SUCCESS.getCode())) {
			return false;
		} else {
			return true;
		}
	}

	/**
	 * 接口不知道是否调用成功
	 *
	 * @return
	 */
	public boolean isUnknow() {
		if (code.equals(RespCode.UNKNOWN_ERROR.value())) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 明确接口调用失败（业务失败）
	 *
	 * @return
	 */
	public boolean isFail() {
		if (!code.equals(ResultCode.SUCCESS.getCode())) {
			return true;
		} else {
			return false;
		}
	}


}
