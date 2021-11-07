package com.sunyard.woopay.service.channel.cpcn.manager;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 16:48
 */
public class  ComDeal {
	public static ResponseDto  resDeal(CommonResHead commonResHead){
		ResponseDto responseDto = new ResponseDto();
		if (commonResHead == null) {
			responseDto.setCode(RespCode.UNKNOWN_ERROR.getCode());
			responseDto.setMsg(RespCode.UNKNOWN_ERROR.getMsg());
		}else if("2000".equals(commonResHead.getCode())){
			responseDto.setCode(RespCode.SUCCESS.getCode());
			responseDto.setMsg(RespCode.SUCCESS.getMsg());
//			支付订单查询订单不存在
		}else if("21020106".equals(commonResHead.getCode())){
			responseDto.setCode(RespCode.SUCCESS.getCode());
			responseDto.setMsg(RespCode.SUCCESS.getMsg());
//			退款订单查询订单不存在
		}else if("283210".equals(commonResHead.getCode())){
			responseDto.setCode(RespCode.SUCCESS.getCode());
			responseDto.setMsg(RespCode.SUCCESS.getMsg());
		}
		else {
			responseDto.setCode(RespCode.FAIL.getCode());
			responseDto.setMsg(RespCode.FAIL.getMsg());
			responseDto.setSubCode(commonResHead.getCode());
			responseDto.setSubMsg(commonResHead.getMessage());
		}
		return responseDto;
	}
}
