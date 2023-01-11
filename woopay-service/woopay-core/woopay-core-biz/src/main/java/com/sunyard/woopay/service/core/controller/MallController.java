package com.sunyard.woopay.service.core.controller;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.CoreStoreInfoReqDto;
import com.kuye.chydan.service.core.dto.resp.EnterpriseInfoResp;
import com.kuye.chydan.service.core.dto.resp.RelateInfoResp;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.manager.MallManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @description:商城关联
 * @author: ali.lv
 * @create: 2022/11/20 11:03
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/mall")
@Api(value = "商城", tags = "商城")
public class MallController {

	@Autowired
	private MallManager mallManager;

	/**
	 * 根据统一社会信用代码查询企业信息
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据统一社会信用代码查询企业信息", notes = "根据统一社会信用代码查询企业信息")
	@GetMapping("/getEnt/byUscc")
	public SingleResponse<EnterpriseInfoResp> getByUscc(@Param("succ") String uscc) {
		log.info("根据统一社会信用代码查询企业信息入参{}",uscc);
		return mallManager.getEntInfo(uscc);
	}

	/**
	 * 根据统一社会信用代码查询关联商户
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据统一社会信用代码查询关联商户", notes = "根据统一社会信用代码查询关联商户")
	@GetMapping("/relate/merchant/byUscc")
	public SingleResponse<RelateInfoResp> getRelateMerchant(@Param("succ") String uscc) {
		log.info("根据统一社会信用代码查询关联商户入参{}",uscc);
		return mallManager.getMerchantInfo(uscc);
	}

	/**
	 * 根据关联收款账号查询门店
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据统一社会信用代码查询门店", notes = "根据统一社会信用代码查询门店")
	@GetMapping("/relate/store/byAcct")
	public SingleResponse<List<RelateInfoResp>> getChydanStore(@RequestParam("account") String account) {
		log.info("根据关联收款账号查询门店入参{}",account);
		return mallManager.getStoreList(account);
	}

	/**
	 * 根据关联收款账号新增门店
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据关联收款账号新增门店", notes = "根据关联收款账号新增门店")
	@PostMapping("/relate/store/add")
	public SingleResponse<RelateInfoResp> addMallStore(@RequestBody CoreStoreInfoReqDto coreStoreInfoReqDto) {
		log.info("根据关联收款账号新增门店入参{}{}",coreStoreInfoReqDto);
		return mallManager.storeAdd(coreStoreInfoReqDto);
	}
}
