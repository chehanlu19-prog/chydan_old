package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.QueryFunderReqDto;
import com.kuye.chydan.service.core.dto.resp.AcctInfoRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.BaseRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.exchange.dto.QueryFunderAccountReqDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
	private ChydanCoreFeign chydanCoreFeign;

    /**
     * 资金方账户信息查询
     *
     * @param reqDto
     * @return
     */
    public ApiRespDto queryFunderAccount(ApiReqDto reqDto){
        //参数校验
        BaseRespContentDto validateParam = validateParam(reqDto);
        if (!validateParam.getResult()) {
            log.info("参数校验失败,返回失败");
            ResponseDto response = new ResponseDto();
            response.setMsg(ApiRespCode.ILLEGAL_PARAM.getMsg()); //40002
            response.setCode(ApiRespCode.ILLEGAL_PARAM.getCode());
            response.setSubMsg(validateParam.getResultMsg());
            response.setSubCode("ERR_SOURCEID");
            return ApiRespDto.ok(response);
        }

        QueryFunderReqDto queryFunderReqDto=new QueryFunderReqDto();
        queryFunderReqDto.setFunderId(reqDto.getSourceId());
        AcctInfoRespDto respDto=chydanCoreFeign.queryFunderAcct(queryFunderReqDto, SecurityConstants.FROM_IN);
        return ApiRespDto.success().build(respDto);

//		QueryFunderAccountRespDto queryFunderAccountRespDto = new QueryFunderAccountRespDto();
//		log.info("请求查询账户信息：【所属源类型：{},所属源编号{}】",reqContentDto.getBlngSrcTp(),reqContentDto.getBlngSrcId());
//
//		//去账户中心查询账簿信息表
//		R result = new R();
//		//查询该账户下的账簿号
//		ElecAcctQueryReqDto elecAcctQueryReqDto = new ElecAcctQueryReqDto();
//		elecAcctQueryReqDto.setBlngSrcTp(reqContentDto.getBlngSrcTp());
//		elecAcctQueryReqDto.setBlngSrcId(reqContentDto.getBlngSrcId());
//		result = chydanOrderFeign.queryElecAcct(elecAcctQueryReqDto);
//		if(result.isFail()){
//			return ApiRespDto.fail(ResponseDto.failureResp(result.getCode()+"",result.getMsg()));
////			return ApiRespDto.fail(result.getCode()+"",result.getMsg());
//		}
//
//		ElecAcctQueryRespDto elecAcctQueryRespDto = ConvertUtils.convertData(result.getData(), ElecAcctQueryRespDto.class);
//		log.info("查询账簿信息结果：【电子账簿信息{}】",elecAcctQueryRespDto);
//		BeanUtils.copyProperties(elecAcctQueryRespDto,queryFunderAccountRespDto);
//		queryFunderAccountRespDto.setTotalAmt(String.valueOf(elecAcctQueryRespDto.getTotalAmt()));
//		queryFunderAccountRespDto.setUsableAmt(String.valueOf(elecAcctQueryRespDto.getUsableAmt()));
//		queryFunderAccountRespDto.setPendAmt(String.valueOf(elecAcctQueryRespDto.getPendAmt()));
//		//queryFunderAccountRespDto.setCreatedTime(DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN).format(elecAcctQueryRespDto.getCreatedTime()));
//        return ApiRespDto.success(ResponseDto.successResp(queryFunderAccountRespDto));
    }


    /**
     * 查询账户信息参数校验
     *
     * @param reqDto
     * @return
     */
    private BaseRespContentDto validateParam(ApiReqDto reqDto) {
        BaseRespContentDto respDto = new BaseRespContentDto();
        respDto.setResult(true);
        if (StringUtils.isEmpty(reqDto.getSourceId())) {
            respDto.setResult(false);
            respDto.setResultMsg("sourceId不能为空");
        }
        return respDto;
    }
}

