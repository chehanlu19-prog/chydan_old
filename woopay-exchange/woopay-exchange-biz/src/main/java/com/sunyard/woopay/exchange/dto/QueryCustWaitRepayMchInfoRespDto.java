package com.sunyard.woopay.exchange.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description: 根据客户待还款订单查询商户信息
 * @author: ali.lv
 * @create: 2022/8/16 1:56 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryCustWaitRepayMchInfoRespDto{

	List<MerchantIdList> merchantInfos;

	@Data
	public static class MerchantIdList{

		private String merchantId;
		private String storeId;
		private String storeName;
	}
}
