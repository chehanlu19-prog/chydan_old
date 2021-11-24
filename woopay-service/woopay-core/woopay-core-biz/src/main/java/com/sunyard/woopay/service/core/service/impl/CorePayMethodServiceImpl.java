package com.sunyard.woopay.service.core.service.impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.mapper.CoreOrganBizConfMapper;
import com.sunyard.woopay.service.core.dto.PayMeth;
import com.sunyard.woopay.service.core.dto.PayMethQueryDto;
import com.sunyard.woopay.service.core.dto.PayMethResultDto;
import com.sunyard.woopay.service.core.service.PayMethodService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 支付方式查询ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:17
 **/
@Slf4j
@Service
public class CorePayMethodServiceImpl implements PayMethodService {

    @Autowired
    private CoreOrganBizConfMapper coreOrganBizConfMapper;

    @Override
    public ApiRespDto<PayMethResultDto> queryPayMethods(ApiReqDto<PayMethQueryDto> apiReqDto) {
        try {
            //校验参数
            apiReqDto.validateParam();
            PayMethQueryDto payMethQueryDto = apiReqDto.getBizContent();
            //校验参数
            payMethQueryDto.validateParam();
            //根据机构号查询支付方式
            List<PayMeth> resultDto = coreOrganBizConfMapper.queryPayMeth(payMethQueryDto.getOrganId());
            if(!resultDto.isEmpty()){
                PayMethResultDto payMethResultDto = new PayMethResultDto();
                payMethResultDto.setResult("S");
                payMethResultDto.setResultMsg("查询成功");
                payMethResultDto.setPayMethList(resultDto);
                //如果分类为商户
                //TODO 后续还有协议支付相关的需要添加
                if("M".equals(payMethQueryDto.getType())){

                }
                return ApiRespDto.success(ResponseDto.successResp(payMethResultDto));
            }
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "查询失败")));
        }catch (ParamValidateMissException e){
            e.printStackTrace();
            log.error(e.toString());
            return ApiRespDto.fail(ResponseDto.failureResp(e.getErrCode(),e.toString()));
            //其他异常
        } catch (Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),e.getMessage()));
        }
    }
}
