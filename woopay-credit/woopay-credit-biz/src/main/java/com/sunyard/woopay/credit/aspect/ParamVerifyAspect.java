package com.sunyard.woopay.credit.aspect;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.credit.exception.IntoException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Aspect
@Component
@Slf4j
public class ParamVerifyAspect {

    @Pointcut("@annotation(com.sunyard.woopay.common.security.annotation.ParamVerify)")
    public void takeNotes() {
    }

    @Around("takeNotes()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        ApiReqDto apiReqDto = (ApiReqDto) point.getArgs()[0];
		ResponseDto responseDto = new ResponseDto();
        //参数校验
		try {
			apiReqDto.validateParam();
			apiReqDto.getBizContent().validateParam();
		}catch (ParamValidateMissException e){
			responseDto.setCode(ApiRespCode.MISS_PARAM.code());
			responseDto.setMsg(ApiRespCode.MISS_PARAM.msg());
			responseDto.setSubCode(e.getErrCode());
			responseDto.setSubMsg(e.getMessage());
			return ApiRespDto.ok(responseDto);
		}catch (ParamValidateIllegalException e){
			responseDto.setCode(ApiRespCode.ILLEGAL_PARAM.code());
			responseDto.setMsg(ApiRespCode.ILLEGAL_PARAM.msg());
			responseDto.setSubCode(e.getErrCode());
			responseDto.setSubMsg(e.getMessage());
			return ApiRespDto.ok(responseDto);
		}catch (IntoException e){
			responseDto.setCode(ApiRespCode.MISS_PARAM.code());
			responseDto.setMsg(ApiRespCode.MISS_PARAM.msg());
			responseDto.setSubCode(e.getCode());
			responseDto.setSubMsg(e.getMsg());
			return ApiRespDto.ok(responseDto);
		}catch (Exception e){
			responseDto.setCode(ApiRespCode.FAIL.code());
			responseDto.setMsg(ApiRespCode.FAIL.msg());
			responseDto.setSubCode("20000888");
			responseDto.setSubMsg(e.getMessage());
			return ApiRespDto.ok(responseDto);
		}
        ApiRespDto resp = (ApiRespDto) point.proceed();
        return resp;
    }


}
