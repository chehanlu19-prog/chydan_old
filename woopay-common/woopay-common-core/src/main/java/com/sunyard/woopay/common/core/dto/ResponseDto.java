package com.sunyard.woopay.common.core.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.sunyard.woopay.common.core.util.enums.RespCode;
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
public class ResponseDto<T> {
	/**
	 * 返回码
	 * <p>
	 * 10000 接口调用成功，调用结果请参考具体的API文档所对应的业务返回参数
	 * 20000 服务不可用
	 * 20001 授权权限不足
	 * 40001 缺少必选参数
	 * 40002 非法的参数
	 * 40004 业务处理失败,对应业务错误码，明细错误码和解决方案请参见具体的API接口文档
	 * 40006 权限不足
	 */
	@ApiModelProperty(value="返回码")
	private String code;
	/**
	 * 返回码描述
	 */
	@ApiModelProperty(value="返回码描述")
	private String msg;
	/**
	 * 明细返回码
	 */
	@ApiModelProperty(value="明细返回码")
	private String subCode;
	/**
	 * 明细返回码描述
	 */
	@ApiModelProperty(value="明细返回码描述")
	private String subMsg;

	/**
	 * 详细的业务数据
	 */
	@ApiModelProperty(value="详细的业务数据")
	private T bizContent;


	public static ResponseDto successResp(Object bizContent) {
		return new ResponseDto(RespCode.SUCCESS.code(), RespCode.SUCCESS.msg(), null, null, bizContent);
	}

	public static ResponseDto successResp(String subCode, String subMsg,Object bizContent) {
		return new ResponseDto(RespCode.SUCCESS.code(), RespCode.SUCCESS.msg(), subCode, subMsg, bizContent);
	}

	public static ResponseDto failureResp(String subCode, String subMsg) {
		return new ResponseDto(RespCode.FAIL.code(), RespCode.FAIL.msg(), subCode, subMsg, null);
	}


	/**
	 * 判断接口是否调用成功
	 */
	public boolean isSuccess() {
		if (!code.equals(RespCode.SUCCESS.value())) {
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
		if (code.equals(RespCode.FAIL.value())) {
			return true;
		} else {
			return false;
		}
	}


}
