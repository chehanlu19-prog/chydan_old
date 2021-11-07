package com.sunyard.woopay.service.merchant.manager.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @Description 统一异常捕捉处理
 * @Author daoq.c
 * @Date 2019/8/20 16:04
 * @Version 1.0
 */
@ControllerAdvice
@ResponseBody
public class BizExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(BizExceptionHandler.class);

    /**
     * 全局捕捉所有异常
     * @author daoq.c
     * @date 2019/8/20 16:19
     * @param exception 异常
     * @return com.sunyard.epp.common.dto.ResponseDto
     */
    @ExceptionHandler(value = {Exception.class})
    public ResponseDto errorHandler(Exception exception) {
        log.error("==>未知异常", exception);
        ResponseDto responseDto = new ResponseDto();
        responseDto.setCode(RespCode.UNKNOWN_ERROR.value());
        responseDto.setMsg(RespCode.UNKNOWN_ERROR.name());
        return responseDto;
    }

    /**
     * 拦截捕捉自定义异常
     * @author daoq.c
     * @date 2019/8/20 16:19
     * @param exception 异常
     * @return com.sunyard.epp.common.dto.ResponseDto
     */
    @ExceptionHandler(value = {ParamValidateMissException.class})
    public ResponseDto myErrorHandler(ParamValidateMissException exception) {
        log.error("==>服务出现异常", exception);
        ResponseDto responseDto = new ResponseDto();
        responseDto.setCode(RespCode.FAIL.value());
        responseDto.setMsg(RespCode.FAIL.name());
        responseDto.setSubCode(exception.getErrCode());
        responseDto.setSubMsg(exception.getMessage());
        return responseDto;
    }
    
}
