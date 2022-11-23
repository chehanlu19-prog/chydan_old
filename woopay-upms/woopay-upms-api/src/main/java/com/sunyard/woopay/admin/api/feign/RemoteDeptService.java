package com.sunyard.woopay.admin.api.feign;

import com.sunyard.woopay.admin.api.dto.SysDeptDto;
import com.sunyard.woopay.admin.api.entity.SysDept;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.ServiceNameConstants;
import com.sunyard.woopay.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(value = ServiceNameConstants.UPMS_SERVICE, contextId = "RemoteDeptService")
public interface RemoteDeptService {

	/**
	 * 查询部门信息 organId deptId name
	 */
	@PostMapping("/dept/deptInner/query")
	R<SysDept> queryDept(@RequestBody SysDeptDto sysDeptDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 新增部门
	 * @param sysDeptDto
	 * @param from
	 * @return
	 */
	@PostMapping("/dept/add")
	R<SysDept> addDept(@RequestBody SysDeptDto sysDeptDto, @RequestHeader(SecurityConstants.FROM) String from);
}
