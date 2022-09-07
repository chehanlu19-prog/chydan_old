package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.QueryCustWaitRepayMchInfoReq;
import com.kuye.chydan.service.order.dto.resp.QueryCustWaitRepayMchInfoResp;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.QueryCustWaitRepayMchInfoReqDto;
import com.sunyard.woopay.exchange.dto.QueryCustWaitRepayMchInfoRespDto;
import com.sunyard.woopay.exchange.util.CopyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ali.lv
 * @description 根据客户待还款订单查询商户信息
 * @createTime 2021/10/05 10:05
 */
@Slf4j
@Service
public class QueryCustWaitRepayMchInfoManager {

	@Autowired
	private ChydanOrderFeign chydanOrderFeign;

	public NewApiRespDto<QueryCustWaitRepayMchInfoRespDto> queryCustWaitRepayMchInfo(QueryCustWaitRepayMchInfoReqDto reqDto){
		log.info("校验参数");
		reqDto.validateParam();
		QueryCustWaitRepayMchInfoRespDto queryCustWaitRepayMchInfoRespDto = new QueryCustWaitRepayMchInfoRespDto();
		NewResponseDto newResponseDto = new NewResponseDto();
		//查询订单信息
		SingleResponse<QueryCustWaitRepayMchInfoResp> resDto = chydanOrderFeign.queryCustWaitRepayMchInfo(QueryCustWaitRepayMchInfoReq.build(reqDto.getUserId()));
		if(null == resDto){
			newResponseDto.setCode(BizDealError.MCHINFO_QUERY_ERROR.getCode());
			newResponseDto.setMsg(BizDealError.MCHINFO_QUERY_ERROR.getMsg());
			return NewApiRespDto.fail(newResponseDto);
		}
		QueryCustWaitRepayMchInfoResp QueryCustWaitRepayMchInfoResp = resDto.getData();
		if(!QueryCustWaitRepayMchInfoResp.getMerchantInfos().isEmpty()){
			List<QueryCustWaitRepayMchInfoRespDto.MerchantIdList> merchantIdLists = CopyUtil.copyList(QueryCustWaitRepayMchInfoResp.getMerchantInfos(), QueryCustWaitRepayMchInfoRespDto.MerchantIdList::new);
			queryCustWaitRepayMchInfoRespDto.setMerchantInfos(merchantIdLists);
		}
		return NewApiRespDto.success(NewResponseDto.successResp(queryCustWaitRepayMchInfoRespDto));
	}



}
