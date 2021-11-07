package com.sunyard.woopay.service.merchant.manager.dto;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;

import java.util.Map;

public class ComResultDispose{

	/**
	 * 封装查询类处理结果
	 */
	public static ResponseDto res(Map<String, Object> recvData) {
		if(recvData == null){
			return new ResponseDto(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
		// 业务结果
		String resultCode = recvData.get("status").toString();
		if(StringUtils.equals(resultCode, "succeeded")){
			return new ResponseDto(RespCode.SUCCESS.value(), RespCode.SUCCESS.msg(), null, null, recvData);
		}else if(StringUtils.equals(resultCode, "failed")){
			// 错误代码
			String reason = recvData.get("reason").toString();

			return new ResponseDto(RespCode.FAIL.value(), RespCode.FAIL.msg(), "999", reason, null);
		}else {
			return new ResponseDto(RespCode.UNKNOWN_ERROR.value(), RespCode.UNKNOWN_ERROR.msg(), null, null, null);
		}
	}

}
