package com.sunyard.woopay.service.core.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.core.dto.card.StoreIdDto;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.dto.req.QueryStoreCardDto;
import com.sunyard.woopay.service.core.dto.req.StoreCardDelReqDto;
import com.sunyard.woopay.service.core.dto.req.StoreCardDto;
import com.sunyard.woopay.service.core.dto.resp.StoreCardQueryRespDto;
import com.sunyard.woopay.service.core.manager.CoreStoreManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description:
 * User: li.xiang
 * Date:2023/5/12 16:31
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/corestoreinfo" )
@Slf4j
@Api(value = "corestoreinfo", tags = "门店信息表管理")
public class StoreController {

	@Autowired
	private CoreStoreManager coreStoreManager;

	/**
	 * 新增/修改门店卡片信息
	 * @param storeCardDto 门店信息表
	 * @return Rresult
	 */
	@ApiOperation(value = "新增/修改门店卡片信息", notes = "新增/修改门店卡片信息")
	@SysLog("新增/修改门店卡片信息" )
	@PostMapping(value = "/update/card")
	@PreAuthorize("@pms.hasPermission('store_card_update')" )
	public Rresult addStoreCard(@RequestBody StoreCardDto storeCardDto) {
		log.info("新增/修改门店卡片信息入参：{}",storeCardDto);
		Rresult rresult =  coreStoreManager.updateStoreCard(storeCardDto);
		log.info("新增/修改门店卡片信息出参：{}",rresult);
		return rresult;
	}

	/**
	 * 通过id删除门店卡片信息
	 * @param storeCardDelReqDto
	 * @return Rresult
	 */
	@ApiOperation(value = "通过id删除门店卡片信息", notes = "通过id删除门店卡片信息")
	@SysLog("通过id删除门店卡片信息" )
	@PostMapping(value = "/delete/card")
	@PreAuthorize("@pms.hasPermission('store_card_delete')" )
	public Rresult removeStoreCard(@RequestBody StoreCardDelReqDto storeCardDelReqDto) {
		log.info("删除门店卡片信息入参：{}",storeCardDelReqDto);
		Rresult rresult =  coreStoreManager.removeStoreCard(storeCardDelReqDto);
		log.info("删除门店卡片信息出参：{}",rresult);
		return rresult;
	}

	/**
	 * 查询门店卡片信息
	 * @param queryStoreCardDto 门店信息表
	 * @return Rresult
	 */
	@ApiOperation(value = "查询门店卡片信息", notes = "查询门店卡片信息")
	@PostMapping(value = "/get/card")
	@PreAuthorize("@pms.hasPermission('store_card_get')" )
	//@Inner(value = false)
	public Rresult<Page<StoreCardQueryRespDto>> getStoreCard(@RequestBody QueryStoreCardDto queryStoreCardDto) {
		log.info("查询门店卡片信息入参：{}",queryStoreCardDto);
		Rresult<Page<StoreCardQueryRespDto>> rresult =  coreStoreManager.getStoreCard(queryStoreCardDto);
		log.info("查询门店卡片信息出参：{}",rresult);
		return rresult;
	}

	/**
	 * 批量解除门店与商品库关联
	 */
	@Inner(value = false)
	@ApiOperation(value = "批量解除门店与商品库关联", notes = "批量解除门店与商品库关联")
	@PostMapping(value = "/remove/store/contentLibrary")
	public Rresult removeContentLibrary(@RequestBody StoreIdDto dto) {
		log.info("批量解除门店与商品库关联入参：{}",dto);
		Rresult rresult =  coreStoreManager.removeContentLibrary(dto);
		log.info("批量解除门店与商品库关联出参：{}",rresult);
		return rresult;
	}
}
