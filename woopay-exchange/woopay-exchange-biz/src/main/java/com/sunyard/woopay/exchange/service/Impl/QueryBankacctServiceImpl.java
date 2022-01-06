package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.data.mapper.AcctLogApplyMapper;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.exchange.dto.QueryAcctRespDto;
import com.sunyard.woopay.exchange.dto.QueryBankacctReqDto;
import com.sunyard.woopay.exchange.dto.QueryBankacctRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 机构绑定银行账户查询
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("queryBankacctService")
public class QueryBankacctServiceImpl extends AbstractCommonReqService<QueryBankacctReqDto> {


	@Autowired(required = false)
	private AcctLogApplyMapper acctLogApplyMapper;

	@Override
	public void bizValidate(ApiReqDto request, QueryBankacctReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryBankacctReqDto reqContentDto, Map<String, Object> context) {
		//查询账户信息表
		log.debug("请求查询账户信息表：【所属源类型：{},所属源编号{}】",reqContentDto.getBlngSrcTp(),reqContentDto.getBlngSrcId());
		List<AcctLogApply> acctLogApplyList = new ArrayList<AcctLogApply>();
		Map<String,Object> map = new HashMap<>();
		map.put("blngSrcId",reqContentDto.getBlngSrcId());
		map.put("blngSrcTp",reqContentDto.getBlngSrcTp());
		acctLogApplyList = acctLogApplyMapper.selectByMap(map);
		if(acctLogApplyList == null || acctLogApplyList.size() == 0){
			//无账户信息
			throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_MAIN_ERROR);
		}
		if(acctLogApplyList.size() > 1){
			//账户信息异常，一个所属源只能有一个账户
			throw new OrderPayDealException(OrderPayDealError.ACCT_INFO_MAIN_NUM_ERROR);
		}
		AcctLogApply acctLogApply = acctLogApplyList.get(0);
		//组装返回信息
		QueryBankacctRespDto queryBankacctRespDto = new QueryBankacctRespDto();
		// TODO: 2021/11/29
		//开户申请表里的开户信息、签约信息未定，需后续修改
		

		return ApiRespDto.success(ResponseDto.successResp(queryBankacctRespDto));




	}



}
