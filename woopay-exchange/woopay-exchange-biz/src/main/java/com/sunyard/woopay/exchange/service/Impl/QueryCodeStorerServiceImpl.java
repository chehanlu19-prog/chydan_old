package com.sunyard.woopay.exchange.service.Impl;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.CodeStoreDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.exchange.dto.QueryCodeStoreDto;
import com.sunyard.woopay.exchange.dto.QueryCodeStoreRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 二维码查询
 * @Author : hwx
 * @Date : 2022/01/10
 * @Version : 1.0
 */
@Slf4j
@Service("queryCodeStoreService")
public class QueryCodeStorerServiceImpl extends AbstractCommonReqService<QueryCodeStoreDto> {

	@Autowired(required = false)
	private ChydanCoreFeign coreFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryCodeStoreDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryCodeStoreDto reqContentDto, Map<String, Object> context) {
		log.info("开始进行二维码信息查询，二维码编号：{}", reqContentDto.getCodeId());
		QueryCodeStoreRespDto queryCodeStoreRespDto=new QueryCodeStoreRespDto();
	/*	log.info("查询该二维码的门店信息信息");
		CodeStoreDto codeStoreDto=new CodeStoreDto();
		codeStoreDto.setCodeId(reqContentDto.getCodeId());
		log.info("向核心服务发起二维码信息查询请求：【{}】", codeStoreDto);
		R r = coreFeign.queryStoreByCode(codeStoreDto);
		if(r.isFail()){
			queryCodeStoreRespDto.setResult("F");
			queryCodeStoreRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(queryCodeStoreRespDto));
		}
		QueryCodeStoreRespDto codeStoreInfo  = ConvertUtils.convertData(r.getData(),QueryCodeStoreRespDto.class);
		log.info("收到核心服务返回的二维码门店信息：【{}】", codeStoreInfo);
		//组装支付订单查询返回信息
		log.info("组装完成的返回数据：【{}】", queryCodeStoreRespDto);
		queryCodeStoreRespDto.setResult("S");
		queryCodeStoreRespDto.setResultMsg("查询成功");
		queryCodeStoreRespDto.setStoreId(codeStoreInfo.getStoreId());
		queryCodeStoreRespDto.setStoreName(codeStoreInfo.getStoreName());
		queryCodeStoreRespDto.setOrganId(codeStoreInfo.getOrganId());*/
		return ApiRespDto.success(ResponseDto.successResp(queryCodeStoreRespDto));
	}
}
