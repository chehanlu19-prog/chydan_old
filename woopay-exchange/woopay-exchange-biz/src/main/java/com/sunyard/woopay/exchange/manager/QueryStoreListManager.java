package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.QueryStoreListDto;
import com.kuye.chydan.service.core.dto.resp.QueryStoreByMerchantRespDto;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.exchange.dto.QueryStoreByMerchantReq;
import com.sunyard.woopay.exchange.dto.QueryStoreByMerchantRes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author taoye
 * @description 根据商户id查询门店信息
 * @date 2022-09-29 15:33
 */
@Slf4j
@Service
public class QueryStoreListManager {

	@Autowired(required = false)
	private ChydanCoreFeign coreFeign;

	/**
	 * 根据商户id查询门店信息
	 *
	 * @param dto
	 * @return
	 */
	public ApiRespDto queryStore(QueryStoreByMerchantReq dto) {

		try {
			//入参转化
			QueryStoreByMerchantRes res = new QueryStoreByMerchantRes();
			QueryStoreListDto reqCoreDto = new QueryStoreListDto();
			reqCoreDto.setMerchantId(dto.getMerchantId());
			log.info("查询门店信息请求:{}", JSON.toJSONString(reqCoreDto));
			//请求core
			R<List<QueryStoreByMerchantRespDto>> r = coreFeign.storeList(reqCoreDto, SecurityConstants.FROM);

			if (r != null) {

				if (r.isSuccess()) {
					List<QueryStoreByMerchantRespDto> storeList = r.getData();

					List<QueryStoreByMerchantRes.StoreList> list = new ArrayList<>(storeList.size());
					storeList.stream()
							.forEach(queryStoreByMerchantRespDto -> {
								QueryStoreByMerchantRes.StoreList store = new QueryStoreByMerchantRes.StoreList();
								BeanUtils.copyProperties(queryStoreByMerchantRespDto, store);
								list.add(store);

							});
					List<QueryStoreByMerchantRes.StoreList> resList = list.stream()
							.distinct()
							.collect(Collectors.toList());
					res.setResult("S");
					res.setResultMsg("查询成功");
					res.setStoreList(resList);
					return ApiRespDto.success(ResponseDto.successResp(res));
				} else {
					//返回一个空的list
					res.setResult("S");
					res.setResultMsg("查询成功");
					res.setStoreList(new ArrayList<>(0));
					log.info("查询门店信息响应成功,未查询到门店信息");
					return ApiRespDto.success(ResponseDto.successResp(res));
				}
			} else {
				//返回失败
				res.setResult("F");
				res.setResultMsg("查询失败");
				res.setStoreList(new ArrayList<>(0));
				log.error("查询门店信息响应失败");
				return ApiRespDto.success(ResponseDto.successResp(res));
			}
		} catch (Exception e) {
			log.error("根据商户id查询门店信息异常,{}", e.getMessage());
			return ApiRespDto.fail(ResponseDto.failureResp(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg()));
		}
	}
}
