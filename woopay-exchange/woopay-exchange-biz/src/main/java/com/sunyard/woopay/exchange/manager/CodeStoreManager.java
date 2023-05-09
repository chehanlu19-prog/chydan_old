package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.CodeStoreDto;
import com.kuye.chydan.service.core.dto.resp.CoreStoreResultDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.QueryCodeStoreDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Description:二维码相关接口
 * User: li.xiang
 * Date:2023/5/9 16:20
 */
@Slf4j
@Service
public class CodeStoreManager {

	@Autowired(required = false)
	private ChydanCoreFeign coreFeign;

	public NewApiRespDto<CoreStoreResultDto> preCodeStore(QueryCodeStoreDto reqDto){
		CodeStoreDto codeStoreDto=new CodeStoreDto();
		codeStoreDto.setCodeId(reqDto.getCodeId());
		log.info("向核心服务发起二维码信息查询请求：【{}】", codeStoreDto);
		Rresult<CoreStoreResultDto> result = coreFeign.queryStoreByCode(codeStoreDto);
		if(result.isFail()){
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		log.info("收到核心服务返回的二维码门店信息：【{}】", result);
		CoreStoreResultDto resultDto = result.getData();
		return NewApiRespDto.success(NewResponseDto.successResp(resultDto));
	}

}
