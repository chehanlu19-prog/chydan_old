package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.service.core.service.CustomerService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.sunyard.woopay.service.core.dto.*;

/**
 * @description: 客户相关ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:52
 **/
@Slf4j
@Service
public class CoreCustomerServiceImpl implements CustomerService {

    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;

    @Override
    public ApiRespDto sync(ApiReqDto<CustomerSyncDto> apiReqDto) {
        try{
            //校验参数
            apiReqDto.validateParam();
            CustomerSyncDto syncDto = apiReqDto.getBizContent();
            //校验参数
            syncDto.validateParam();
            QueryWrapper<CoreCustomerInf> qw = new QueryWrapper<>();
            qw.eq("CUSTOMER_ID",syncDto.getCustomerId());
            int index = coreCustomerInfMapper.selectCount(qw);
            if(index > 0){
                return ApiRespDto.success(ResponseDto.successResp(
                        new ApiRespContentDto("F","同步失败,已存在的客户号")));
            }
            CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
            coreCustomerInf.setCustomerId(syncDto.getCustomerId());
            coreCustomerInf.setCustomerName(syncDto.getCustomerName());
            coreCustomerInf.setPhoneNumber(syncDto.getPhoneNumber());
            coreCustomerInf.setUnionId(syncDto.getUnionId());
            coreCustomerInf.setExt(syncDto.getExt());
            //人脸识别默认未通过
            coreCustomerInf.setFaceRecognition("01");
            //客户状态
            coreCustomerInf.setCustomerStatus("");
            //实名认证默认未通过
            coreCustomerInf.setRealNameStatus("01");
            int result = coreCustomerInfMapper.insert(coreCustomerInf);
            if(result > 0){
                return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S","同步成功")));
            }
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F","同步失败")));
        //参数不存在异常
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

    @Override
    public ApiRespDto<ApiRespContentDto> auth(ApiReqDto<CustomerAuthDto> apiReqDto) {
        return null;
    }

    @Override
    public ApiRespDto<ApiRespContentDto> face(ApiReqDto<CustomerFaceDto> apiReqDto) {
        return null;
    }

    @Override
    public ApiRespDto<CustomerResultDto> query(ApiReqDto<CustomerQueryDto> apiReqDto) {
        return null;
    }
}
