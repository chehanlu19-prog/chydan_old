package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.request.AcctInfoRespDto;
import com.kuye.chydan.service.core.api.feign.ChydanFunderFeign;
import com.kuye.chydan.service.core.dto.resp.FunderRechargeRespContent;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.exchange.dto.FunderWithdrawReqDto;
import com.sunyard.woopay.exchange.dto.QueryFunderAccountReqDto;
import com.sunyard.woopay.exchange.dto.funder.AcctFundRechargeDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author ：hwx
 * @date ：Created in 2022/8/31 15:30
 * @description：
 * @modified By：
 * @version:
 */
@Slf4j
@Service
public class FunderManager {
    @Autowired
    private ChydanFunderFeign chydanFunderFeign;

    public ApiRespDto<FunderWithdrawRespDto> funderWithdraw(ApiReqDto<FunderWithdrawReqDto> reqDto){
        com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto dto=new com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto();
        BeanUtils.copyProperties(reqDto.getContent(),dto);
        dto.setUserType(reqDto.getSourceType());
        dto.setUserId(reqDto.getSourceId());
        SingleResponse<FunderWithdrawRespDto> response=chydanFunderFeign.funderWithdraw(dto, SecurityConstants.FROM_IN);
        if(response.isSuccess()){
            return ApiRespDto.ok(ResponseDto.successResp(response.getData()));
        }else {
            return  ApiRespDto.ok(ResponseDto.failureResp(response.getErrCode(),response.getErrMessage()));
        }
    }

    public ApiRespDto<FunderRechargeRespContent> funderRecharge(ApiReqDto<AcctFundRechargeDto> reqDto){
        com.kuye.chydan.service.core.dto.req.AcctFundRechargeDto dto=new com.kuye.chydan.service.core.dto.req.AcctFundRechargeDto();
        BeanUtils.copyProperties(reqDto.getContent(),dto);
        dto.setOrganId(reqDto.getSourceId());
        dto.setOrganType(reqDto.getSourceType());
        SingleResponse<FunderRechargeRespContent> response=chydanFunderFeign.recharge(dto, SecurityConstants.FROM_IN);
        if(response.isSuccess()){
            return ApiRespDto.ok(ResponseDto.successResp(response.getData()));
        }else {
            return  ApiRespDto.ok(ResponseDto.failureResp(response.getErrCode(),response.getErrMessage()));
        }
    }

}
