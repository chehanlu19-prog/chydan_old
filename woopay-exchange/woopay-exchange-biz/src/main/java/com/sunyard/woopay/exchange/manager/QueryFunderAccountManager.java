package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.api.feign.ChydanFunderFeign;
import com.kuye.chydan.service.core.dto.account.BankAcctListRespDto;
import com.kuye.chydan.service.core.dto.req.QueryFunderReqDto;
import com.kuye.chydan.service.core.dto.resp.AcctInfoRespDto;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.*;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.exchange.dto.QueryFunderAccountReqDto;
import com.sunyard.woopay.exchange.dto.account.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description:
 * @Auther: zyf
 * @create: 2021/12/10 17:06
 */
@Slf4j
@Service
@AllArgsConstructor
public class QueryFunderAccountManager {

	@Autowired(required = false)
	private ChydanFunderFeign chydanFunderFeign;

    /**
     * 资金方账户信息查询
     *
     * @param reqDto
     * @return
     */
    public NewApiRespDto queryFunderAccount(NewApiReqDto<QueryFunderAccountReqDto> reqDto){
        //参数校验
        BaseRespContentDto validateParam = validateParam(reqDto);
        if (!validateParam.getResult()) {
            log.info("参数校验失败,返回失败");
            ResponseDto response = new ResponseDto();
            response.setMsg(ApiRespCode.ILLEGAL_PARAM.getMsg()); //40002
            response.setCode(ApiRespCode.ILLEGAL_PARAM.getCode());
            response.setSubMsg(validateParam.getResultMsg());
            response.setSubCode("ERR_SOURCEID");
            return NewApiRespDto.fail(NewResponseDto.failureResp(ApiRespCode.ILLEGAL_PARAM.getCode(),ApiRespCode.ILLEGAL_PARAM.getMsg()));
        }

        QueryFunderReqDto queryFunderReqDto=new QueryFunderReqDto();
        queryFunderReqDto.setFunderId(reqDto.getSourceId());
        AcctInfoRespDto respDto=chydanFunderFeign.queryFunderAccount(queryFunderReqDto, SecurityConstants.FROM_IN);
        if(respDto.getResult().equals("S")){
            return NewApiRespDto.success(NewResponseDto.successResp(respDto));
        }else {
            return NewApiRespDto.fail(NewResponseDto.failureResp(respDto.getResult(),respDto.getResultMsg()));
        }

    }


    /**
     * 查询账户信息参数校验
     *
     * @param reqDto
     * @return
     */
    private BaseRespContentDto validateParam(NewApiReqDto reqDto) {
        BaseRespContentDto respDto = new BaseRespContentDto();
        respDto.setResult(true);
        if (StringUtils.isEmpty(reqDto.getSourceId())) {
            respDto.setResult(false);
            respDto.setResultMsg("sourceId不能为空");
        }
        return respDto;
    }

    /**
     * 资方查询银行卡信息
     *
     * @param reqDto
     * @return
     */
    public NewApiRespDto queryBankAcct(NewApiReqDto<BankAcctReqDto> reqDto) {
        reqDto.validateParam();
        com.kuye.chydan.service.core.dto.account.BankAcctReqDto bankAcctReqDto=new com.kuye.chydan.service.core.dto.account.BankAcctReqDto();
        bankAcctReqDto.setGalleryId(reqDto.getContent().getGalleryId());
        bankAcctReqDto.setOrganId(reqDto.getSourceId());
        bankAcctReqDto.setOrganType(reqDto.getSourceType());
        SingleResponse<BankAcctListRespDto> response=chydanFunderFeign.queryBankAcct(bankAcctReqDto,SecurityConstants.FROM_IN);
        if(response.isSuccess()){
            return NewApiRespDto.success(NewResponseDto.successResp(response.getData()));
        }else {
            return NewApiRespDto.fail(NewResponseDto.failureResp(response.getErrCode(),response.getErrMessage()));
        }

    }
}

