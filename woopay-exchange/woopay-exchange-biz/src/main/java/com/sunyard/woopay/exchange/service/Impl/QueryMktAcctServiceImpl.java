package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.exchange.dto.QueryMktAcctReqDto;
import com.sunyard.woopay.exchange.dto.QueryMktAcctRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 营销账簿信息查询
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("queryMktAcctService")
public class QueryMktAcctServiceImpl extends AbstractCommonReqService<QueryMktAcctReqDto> {

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryMktAcctReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryMktAcctReqDto reqContentDto, Map<String, Object> context) {
		log.info("开始进行营销账簿信息查询，机构编号：{}", reqContentDto.getOrganId());
		QueryMktAcctRespDto queryMktAcctRespDto = new QueryMktAcctRespDto();

		log.info("查询该机构的营销账簿信息");
		ElecBookBatchQueryReqDto elecBookBatchQueryReqDto = new ElecBookBatchQueryReqDto();
		elecBookBatchQueryReqDto.setBlngSrcId(reqContentDto.getOrganId());
		elecBookBatchQueryReqDto.setBookType(AcctBookTypeEnum.MKT_BOOK.getCode());

		// TODO
		//暂无只通过机构号查询营销账簿的接口，等账户中心提供


		return ApiRespDto.success(ResponseDto.successResp(queryMktAcctRespDto));
	}



}
