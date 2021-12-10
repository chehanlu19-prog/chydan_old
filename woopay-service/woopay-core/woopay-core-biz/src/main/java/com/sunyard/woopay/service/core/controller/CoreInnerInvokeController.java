package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.service.core.dto.req.AcqRuleQueryDto;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrgNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.core.manager.CoreInnerInvokeManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 核心接口Controller
 * @author: jiy.fang
 * @create: 2021-12-04 09:37
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping(value = "/coreInnerInvoke")
@Api(value = "/核心内部接口调用", tags = "内部接口-核心内部接口调用")
public class CoreInnerInvokeController {

    @Autowired
    private CoreInnerInvokeManager coreInnerInvokeManager;

    @ApiOperation(value = "内部接口-查询机构名称")
    @PostMapping("/queryOrgNameById")
    @Inner(value = false)
    public R queryOrgNameById(@RequestBody OrgNameQueryDto reqDto) {
        return coreInnerInvokeManager.queryOrgNameById(reqDto);
    }

    @ApiOperation(value = "内部接口-查询机构名称")
    @PostMapping(value = "/coreInnerInvoke/queryOrgInfoByCondition")
    @Inner(false)
    R<CoreOrganInfo> queryOrgInfoByCondition(@RequestBody OrganInfoQueryDto reqDto) {
        return coreInnerInvokeManager.queryOrgInfoByCondition(reqDto);
    }

    @ApiOperation(value = "内部接口-查询客户名称")
    @PostMapping("/queryCustNameById")
    @Inner(value = false)
    public R queryCustNameById(@RequestBody CustNameQueryDto reqDto) {
        return coreInnerInvokeManager.queryCustNameById(reqDto);
    }

    @ApiOperation(value = "内部接口-根据机构编号查询")
    @PostMapping(value = "/queryAcqRouteInfByMerchantId")
    @Inner(value = false)
    public R<CoreOrganInfo> queryAcqRouteInfByMerchantId(@RequestBody AcqRuleQueryDto reqDto) {
        return coreInnerInvokeManager.queryAcqRouteInfByMerchantId(reqDto);
    }

    @ApiOperation(value = "内部接口-支付方式查询")
	public R<CorePayMethInfo> queryPayMethodsByCondition(@RequestBody AcqRuleQueryDto reqDto) {
		return coreInnerInvokeManager.queryPayMethodsByCondition(reqDto);
	}
}
