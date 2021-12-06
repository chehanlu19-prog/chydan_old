package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.dto.OrgAndCustNameQueryDto;
import com.sunyard.woopay.service.core.manager.CoreInterfaceManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@RequestMapping(value = "/coreInterface")
@Api(value = "/机构&客户名称查询",tags = "内部接口-机构&客户名称查询")
public class CoreInterfaceController {

	@Autowired
	private CoreInterfaceManager coreInterfaceManager;

	@ApiOperation(value = "查询机构名和客户名")
	@PostMapping(value = "/queryOrgAndCustName")
	@Inner(value = false)
	public R queryOrgAndCustName(@RequestBody OrgAndCustNameQueryDto orgAndCustNameQueryDto) {
		log.info("查询机构名和客户名 请求参数：{}", JSON.toJSON(orgAndCustNameQueryDto));
//		orgAndCustNameQueryDto.validateParam();
		return coreInterfaceManager.OrgAndCustNameQuery(orgAndCustNameQueryDto);
	}

}
