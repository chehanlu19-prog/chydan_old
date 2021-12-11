package com.sunyard.woopay.service.core.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.service.core.dto.req.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description: 核心feign
 * @author: jiaB.Jin
 * @create: 2021-11-24 16:09
 **/
@FeignClient(name = "woopay-core-biz", contextId = "1")
public interface CoreFeign {

    /**
     * 通过key 查询参数配置
     * @param key key
     * @param from 声明成内部调用，避免MQ 等无法调用
     * @return
     */
    @GetMapping("/param/publicValue/{key}")
    R<String> getByKey(@PathVariable("key") String key, @RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping(value = "/core/plat/info/get")
    R getPTDetail();

    @PostMapping(value = "/core/organ/key/conf/getOne")
    R<String> findOneKeyConf(@RequestParam("organType") String organType, @RequestParam("organId") String organId, @RequestParam("signType") String signType);

    @PostMapping(value = "/coreInnerInvoke/queryCustNameById")
    R queryCustNameById(@RequestBody CustNameQueryDto reqDto);

    @PostMapping(value = "/coreInnerInvoke/queryOrgNameById")
    R queryOrgNameById(@RequestBody OrgNameQueryDto reqDto);

    @PostMapping(value = "/coreInnerInvoke/queryOrgInfoByCondition")
    R<CoreOrganInfo> queryOrgInfoByCondition(@RequestBody OrganInfoQueryDto reqDto);

    @PostMapping(value = "/coreInnerInvoke/queryAcqRouteInfByMerchantId")
    R queryAcqRouteInfByMerchantId(@RequestBody AcqRuleQueryDto reqDto);

	@PostMapping(value = "/coreInnerInvoke/queryPayMethInfoByConditon")
	R<List<CorePayMethInfo>> queryPayMethodsByCondition(@RequestBody InnerPayMethInfoQueryDto reqDto);

	}
