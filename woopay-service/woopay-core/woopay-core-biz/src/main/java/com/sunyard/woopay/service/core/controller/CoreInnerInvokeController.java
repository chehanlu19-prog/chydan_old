package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.service.core.dto.req.*;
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

import java.util.List;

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
    public R<OrgNameResultDto> queryOrgNameById(@RequestBody OrgNameQueryDto reqDto) {
        return coreInnerInvokeManager.queryOrgNameById(reqDto);
    }

    @ApiOperation(value = "内部接口-查询机构信息")
    @PostMapping(value = "/queryOrgInfoByCondition")
    @Inner(false)
    R<CoreOrganInfo> queryOrgInfoByCondition(@RequestBody OrganInfoQueryDto reqDto) {
        return coreInnerInvokeManager.queryOrgInfoByCondition(reqDto);
    }

    @ApiOperation(value = "内部接口-查询客户名称")
    @PostMapping("/queryCustNameById")
    @Inner(value = false)
    public R<CustNameResultDto> queryCustNameById(@RequestBody CustNameQueryDto reqDto) {
        return coreInnerInvokeManager.queryCustNameById(reqDto);
    }

    @ApiOperation(value = "内部接口-查询商户路由")
    @PostMapping(value = "/queryAcqRouteInfByMerchantId")
    @Inner(value = false)
    public R<CoreAcqRoute> queryAcqRouteInfByMerchantId(@RequestBody AcqRuleQueryDto reqDto) {
        return coreInnerInvokeManager.queryAcqRouteInfByMerchantId(reqDto);
    }

    @ApiOperation(value = "内部接口-支付方式查询")
	@PostMapping(value = "/queryPayMethInfoByConditon")
	@Inner(value = false)
	public R<List<CorePayMethInfo>> queryPayMethodsByCondition(@RequestBody InnerPayMethInfoQueryDto reqDto) {
		return coreInnerInvokeManager.queryPayMethodsByCondition(reqDto);
	}

	@ApiOperation(value = "内部接口-查询机构列表信息")
	@PostMapping(value = "/queryOrgInfoListByCondition")
	@Inner(value = false)
	R<List<CoreOrganInfo>> queryOrgInfoListByCondition(@RequestBody OrganInfoQueryDto reqDto) {
		return coreInnerInvokeManager.queryOrgInfoListByCondition(reqDto);
	}

	@ApiOperation(value = "内部接口-查询客户信息")
	@PostMapping(value = "/queryCustomerInfByCondition")
	@Inner(value = false)
	R<CoreCustomerInf> queryCustomerInfByCondition(@RequestBody CoreCustomerInf reqDto) {
		return coreInnerInvokeManager.queryCustomerInfByCondition(reqDto);
	}
}
