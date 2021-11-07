package com.sunyard.woopay.service.recon.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.recon.dto.BillCreateRequestDto;
import com.sunyard.woopay.service.recon.dto.BoaTaskRequestDto;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * @author wd
 * @program: woopay
 * @description: 对账feign服务
 * @date 2021-06-01 10:31:32
 * @Version 1.0
 */
@FeignClient(value = "woopay-recon-biz", contextId = "92")
public interface WoopayBoafeign {

	/**
	 * 对账事件任务
	 * @param boaTaskRequestDto
	 * @return
	 */
	@ApiOperation(value = "对账事件任务", notes = "对账事件任务")
	@PostMapping("/boabill/task")
	R boaTask(@RequestBody BoaTaskRequestDto boaTaskRequestDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 对账文件生成任务
	 * @param billCreateRequestDto
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "对账文件生成任务", notes = "对账文件生成任务")
	@PostMapping("/boabill/create")
	R boaFileCreateTask(@RequestBody BillCreateRequestDto billCreateRequestDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 对账单下载
	 * @param bizSysId
	 * @param billType
	 * @param boaDate
	 * @return
	 */
	@RequestMapping("/boafilerecord/downloadBill")
	ResponseDto downloadBill(@RequestParam("bizSysId") String bizSysId, @RequestParam("billType") String billType, @RequestParam("boaDate") String boaDate);


}
