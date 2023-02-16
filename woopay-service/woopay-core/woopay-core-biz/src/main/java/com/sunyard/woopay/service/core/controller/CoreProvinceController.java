package com.sunyard.woopay.service.core.controller;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.resp.ProvinceResp;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.service.CoreProvinceInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:归属地表
 * @author: ali.lv
 * @create: 2023/2/15 14:36
 **/
@RestController
@RequestMapping(value = "/core")
@Api(value = "归属地信息", tags = "开放接口")
@Slf4j
public class CoreProvinceController {

	@Autowired
	private CoreProvinceInfoService coreProvinceInfoService;

	/**
	 * 根据客户号查询客户身份证号归属地
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据客户号查询客户身份证号归属地", notes = "根据客户号查询客户身份证号归属地")
	@PostMapping("/area/query")
	public SingleResponse<ProvinceResp> getByUscc(@Param("customerId") String customerId) {
		log.info("根据客户号查询客户身份证号归属地{}",customerId);
		return coreProvinceInfoService.getArea(customerId);
	}

}
