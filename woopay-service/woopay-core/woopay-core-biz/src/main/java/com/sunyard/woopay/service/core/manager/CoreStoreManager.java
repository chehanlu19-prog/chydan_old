package com.sunyard.woopay.service.core.manager;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.service.core.dto.req.QueryStoreCardDto;
import com.sunyard.woopay.service.core.dto.req.StoreCardDto;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Description:门店卡片信息
 * User: li.xiang
 * Date:2023/5/4 16:18
 */
@Slf4j
@Service
public class CoreStoreManager {

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreStoreInfoService coreStoreInfoService;

	/**
	 * 新增/修改门店卡片信息
	 * @param storeCardDto
	 * @return
	 */
	public Rresult updateStoreCard(StoreCardDto storeCardDto){
		//参数检查
		storeCardDto.validateParam();
		//检查机构是否存在
		CoreOrganInfo coreOrganInfo = coreOrganInfoService.getOne(Wrappers.lambdaQuery(CoreOrganInfo.class)
				.eq(CoreOrganInfo::getOrganId,storeCardDto.getMerchantId()));
		if(coreOrganInfo == null){
			return Rresult.failed("ORGAN_NOT_FIND","机构信息不存在!");
		}
		//检查门店是否存在
		CoreStoreInfo coreStoreInfo = coreStoreInfoService.getOne(Wrappers.lambdaQuery(CoreStoreInfo.class)
				.eq(CoreStoreInfo::getOrganId,storeCardDto.getMerchantId())
				.eq(CoreStoreInfo::getStoreId,storeCardDto.getStoreId()));
		if(coreStoreInfo == null){
			return Rresult.failed("STORE_NOT_FIND","门店信息不存在!");
		}
		//新增门店卡片信息
		boolean flag = coreStoreInfoService.update(Wrappers.lambdaUpdate(CoreStoreInfo.class)
				.set(storeCardDto.getCardId() != null,CoreStoreInfo::getCardId,storeCardDto.getStoreId())
				.set(storeCardDto.getContentLibraryId() != null,CoreStoreInfo::getContentLibraryId,storeCardDto.getContentLibraryId())
				.set(StringUtils.isNotEmpty(storeCardDto.getStaticCodeUrl()),CoreStoreInfo::getStaticCodeUrl,storeCardDto.getStaticCodeUrl())
				.eq(CoreStoreInfo::getOrganId,storeCardDto.getMerchantId())
				.eq(CoreStoreInfo::getStoreId,storeCardDto.getStoreId()));
		if (!flag){
			return Rresult.failed("UPDATE_STORE_CARD_FAIL","更新门店卡片信息失败!");
		}
		return Rresult.ok();

	}

	/**
	 * 删除门店卡片信息
	 * @param id
	 * @return
	 */
	public Rresult removeStoreCard(String id){
		//参数检验
		if(StringUtils.isEmpty(id)){
			return Rresult.failed("ID_IS_NULL","门店id不能为空！");
		}
		//检查门店是否存在
		CoreStoreInfo coreStoreInfo = coreStoreInfoService.getOne(Wrappers.lambdaQuery(CoreStoreInfo.class)
				.eq(CoreStoreInfo::getId,id));
		if(coreStoreInfo == null){
			return Rresult.failed("STORE_NOT_FIND","门店信息不存在!");
		}
		//删除门店卡片信息
		boolean flag = coreStoreInfoService.update(Wrappers.lambdaUpdate(CoreStoreInfo.class)
				.set(CoreStoreInfo::getCardId,null)
				.set(CoreStoreInfo::getContentLibraryId,null)
				.set(CoreStoreInfo::getStaticCodeUrl,null)
				.eq(CoreStoreInfo::getId,id));
		if (!flag){
			return Rresult.failed("DELETE_STORE_CARD_FAIL","删除门店卡片信息失败!");
		}
		return Rresult.ok();

	}

	/**
	 * 查询门店卡片信息
	 * @param reqDto
	 * @return
	 */
	public Rresult<Page<CoreStoreInfo>> getStoreCard(QueryStoreCardDto reqDto){
		Page page = new Page<>();
		page.setCurrent(reqDto.getCurrent())
				.setSize(reqDto.getSize() != 0 ? reqDto.getSize() : 20);
		//分页查询
		Page<CoreStoreInfo> list = coreStoreInfoService.page(page,Wrappers.lambdaQuery(CoreStoreInfo.class)
				.eq(StringUtils.isNotEmpty(reqDto.getMerchantId()),CoreStoreInfo::getOrganId,reqDto.getMerchantId())
				.eq(StringUtils.isNotEmpty(reqDto.getStoreId()),CoreStoreInfo::getStoreId,reqDto.getStoreId())
				.eq(StringUtils.isNotEmpty(reqDto.getStoreName()),CoreStoreInfo::getStoreName,reqDto.getStoreName())
				.and(queryWrapper -> {
					queryWrapper.isNotNull(CoreStoreInfo::getCardId)
							.or()
							.isNotNull(CoreStoreInfo::getContentLibraryId)
							.or()
							.isNotNull(CoreStoreInfo::getStaticCodeUrl);
				})
				.orderByDesc(CoreStoreInfo::getCreatedTime)
		);
		return Rresult.ok(list);

	}


}
