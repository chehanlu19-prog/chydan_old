package com.sunyard.woopay.service.account.service.impl.open;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueRespDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplySmsCodeIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplySmsCodeIssueRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 个人用户进件，验证手机号
 *
 * @author daoq.c
 * @date 2021-03-21 11:10:55
 */
@Slf4j
@Service("userApplySmsCodeService")
public class UserApplySmsCodeServiceImpl extends AbstractCommonReqService<UserApplySmsCodeIssueReqDto>{

    @Autowired
    private OutAccountSystemApi outAccountApiClient;

    @Override
    public void bizValidate(UserApplySmsCodeIssueReqDto reqDto, Map<String, Object> context) {

    }

    @Override
    public ResponseDto doBiz(UserApplySmsCodeIssueReqDto reqDto, Map<String, Object> context) {
        // 组装手机号验证请求参数
        CusSmsCodeProvideReqDto cusSmsCodeProvideReqDto = buildUserApplySmsCodeData(reqDto);
        log.info("个人手机号验证请求参数：{}", JSONObject.toJSON(cusSmsCodeProvideReqDto));
        try {
            // 调用验证接口
            ResponseDto responseDto = outAccountApiClient.userApplySmsCode(cusSmsCodeProvideReqDto);
            log.info("个人手机号验证，响应结果：{}", JSONObject.toJSON(responseDto));
            // 组装响应参数
            return buildRespContent(responseDto, reqDto);
        }catch (Exception e){
            log.error("个人手机号验证失败：", e);
            throw new AccountException(AcctBusinessError.MOBILE_VERIFY_FAIL);
        }
    }

    /**
     * 组装下游返回数据
     * @param responseDto
     * @return
     */
    private ResponseDto<UserApplyIssueRespDto> buildRespContent(ResponseDto responseDto, UserApplySmsCodeIssueReqDto reqDto) {
        ResponseDto bizResp = new ResponseDto();
        bizResp.setCode(responseDto.getCode());
        bizResp.setMsg(responseDto.getMsg());
        bizResp.setSubCode(responseDto.getSubCode());
        bizResp.setSubMsg(responseDto.getSubMsg());

        UserApplySmsCodeIssueRespDto respDto = new UserApplySmsCodeIssueRespDto();
        respDto.setMobileNumber(reqDto.getMobileNumber());
        if(responseDto.isSuccess() && null!=responseDto.getBizContent()){
            respDto.setStatus("S");
        } else {
            respDto.setStatus("F");
        }
        bizResp.setBizContent(respDto);
        return bizResp;
    }

    /**
     * 组装手机号验证请求参数
     * @param reqDto
     * @return
     */
    private CusSmsCodeProvideReqDto buildUserApplySmsCodeData(UserApplySmsCodeIssueReqDto reqDto) {
        CusSmsCodeProvideReqDto cusSmsCodeProvideReqDto = new CusSmsCodeProvideReqDto();
        cusSmsCodeProvideReqDto.setMobileNumber(reqDto.getMobileNumber());
        return cusSmsCodeProvideReqDto;
    }


}
