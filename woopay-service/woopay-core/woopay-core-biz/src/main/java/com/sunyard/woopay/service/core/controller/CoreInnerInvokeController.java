package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreOrganBizConf;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrgNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganBizConfQueryDto;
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

import java.util.Map;

/**
 * @description: 核心接口Controller
 * @author: jiy.fang
 * @create: 2021-12-04 09:37
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping(value = "/coreInnerInvoke")
@Api(value = "/核心内部接口调用",tags = "内部接口-核心内部接口调用")
public class CoreInnerInvokeController {

	@Autowired
	private CoreInnerInvokeManager coreInnerInvokeManager;

	@ApiOperation(value = "内部接口-查询机构名称")
	@PostMapping("/queryOrgNameById")
	@Inner(value = false)
	public R queryOrgNameById(@RequestBody OrgNameQueryDto reqDto) {
		 return coreInnerInvokeManager.queryOrgNameById(reqDto);
	}

	@ApiOperation(value = "内部接口-查询客户名称")
	@PostMapping("/queryCustNameById")
	@Inner(value = false)
	public R queryCustNameById(@RequestBody CustNameQueryDto reqDto) {
		return coreInnerInvokeManager.queryCustNameById(reqDto);
	}

	@ApiOperation(value = "内部接口-机构业务配置信息查询")
	@PostMapping("/queryOrganBizConfByOrgIdAndPayMethId")
	@Inner(value = false)
	public R queryOrganBizConfByOrgIdAndPayMethId(@RequestBody OrganBizConfQueryDto reqDto) {
		return coreInnerInvokeManager.queryOrganBizConfByOrgIdAndPayMethId(reqDto);
	}
}
