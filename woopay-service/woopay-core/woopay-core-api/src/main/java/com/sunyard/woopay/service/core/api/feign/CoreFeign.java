package com.sunyard.woopay.service.core.api.feign;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.req.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.MerchantCreditQuotaReqDto;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrgNameQueryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @description: 核心feign
 * @author: jiaB.Jin
 * @create: 2021-11-24 16:09
 **/
@FeignClient(name = "woopay-core-biz", contextId = "1")
public interface CoreFeign {

    @PostMapping(value = "cr/customer/credit/quota")
    R customerCreditQuota(@RequestBody CustomerCreditQuotaReqDto req);

    @PostMapping(value = "cr/merchant/credit/quota")
    R merchantCreditQuota(@RequestBody MerchantCreditQuotaReqDto req);

    @PostMapping(value = "/core/plat/info/get")
    R getPTDetail();

    @PostMapping(value = "/core/organ/key/conf/getOne")
    R<String> findOneKeyConf(@RequestParam("organType") String organType, @RequestParam("organId") String organId, @RequestParam("signType") String signType);

    @PostMapping(value = "/coreInnerInvoke/queryCustNameById")
	R queryCustNameById(@RequestBody CustNameQueryDto reqDto);

	@PostMapping(value = "/coreInnerInvoke/queryOrgNameById")
	R queryOrgNameById(@RequestBody OrgNameQueryDto reqDto);
}
