package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.dto.QueryFunderAccountReqDto;
import com.sunyard.woopay.exchange.dto.QueryFunderAccountRespDto;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecAcctQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecAcctQueryRespDto;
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
	private AccountServiceFeign accountServiceFeign;

    /**
     * 资金方账户信息查询
     *
     * @param reqDto
     * @param reqContentDto
     * @return
     */
    public ApiRespDto queryFunderAccount(ApiReqDto reqDto, QueryFunderAccountReqDto reqContentDto) throws Exception {

		QueryFunderAccountRespDto queryFunderAccountRespDto = new QueryFunderAccountRespDto();
		log.info("请求查询账户信息：【所属源类型：{},所属源编号{}】",reqContentDto.getBlngSrcTp(),reqContentDto.getBlngSrcId());

		//去账户中心查询账簿信息表
		R result = new R();
		//查询该账户下的账簿号
		ElecAcctQueryReqDto elecAcctQueryReqDto = new ElecAcctQueryReqDto();
		elecAcctQueryReqDto.setBlngSrcTp(reqContentDto.getBlngSrcTp());
		elecAcctQueryReqDto.setBlngSrcId(reqContentDto.getBlngSrcId());
		result = accountServiceFeign.queryElecAcct(elecAcctQueryReqDto);
		if(result.isFail()){
			return ApiRespDto.fail(ResponseDto.failureResp(result.getCode()+"",result.getMsg()));
//			return ApiRespDto.fail(result.getCode()+"",result.getMsg());
		}

		ElecAcctQueryRespDto elecAcctQueryRespDto = ConvertUtils.convertData(result.getData(), ElecAcctQueryRespDto.class);
		log.info("查询账簿信息结果：【电子账簿信息{}】",elecAcctQueryRespDto);
		BeanUtils.copyProperties(elecAcctQueryRespDto,queryFunderAccountRespDto);
		queryFunderAccountRespDto.setTotalAmt(String.valueOf(elecAcctQueryRespDto.getTotalAmt()));
		queryFunderAccountRespDto.setUsableAmt(String.valueOf(elecAcctQueryRespDto.getUsableAmt()));
		queryFunderAccountRespDto.setPendAmt(String.valueOf(elecAcctQueryRespDto.getPendAmt()));
		//queryFunderAccountRespDto.setCreatedTime(DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN).format(elecAcctQueryRespDto.getCreatedTime()));
        return ApiRespDto.success(ResponseDto.successResp(queryFunderAccountRespDto));
    }


}

