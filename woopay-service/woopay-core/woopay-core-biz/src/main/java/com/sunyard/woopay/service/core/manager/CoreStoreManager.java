package com.sunyard.woopay.service.core.manager;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.service.core.api.feign.ChydanNewCoreFeign;
import com.kuye.chydan.service.core.dto.card.*;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.kuye.chydan.common.core.constant.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.service.core.dto.req.QueryStoreCardDto;
import com.sunyard.woopay.service.core.dto.req.StoreCardDelReqDto;
import com.sunyard.woopay.service.core.dto.req.StoreCardDto;
import com.sunyard.woopay.service.core.dto.resp.CoreStoreInfoRespDto;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

	@Autowired
	private ChydanNewCoreFeign chydanNewCoreFeign;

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
				.set(CoreStoreInfo::getCardId,storeCardDto.getStoreId())
				.set(CoreStoreInfo::getContentLibraryId,storeCardDto.getContentLibraryId())
				.set(CoreStoreInfo::getStaticCodeUrl,storeCardDto.getStaticCodeUrl())
				.eq(CoreStoreInfo::getOrganId,storeCardDto.getMerchantId())
				.eq(CoreStoreInfo::getStoreId,storeCardDto.getStoreId()));
		if (!flag){
			return Rresult.failed("UPDATE_STORE_CARD_FAIL","更新门店卡片信息失败!");
		}
		return Rresult.ok();

	}

	/**
	 * 删除门店卡片信息
	 * @param reqDto
	 * @return
	 */
	public Rresult removeStoreCard(StoreCardDelReqDto reqDto){
		//参数检验
		reqDto.validateParam();
		//检查门店是否存在
		CoreStoreInfo coreStoreInfo = coreStoreInfoService.getOne(Wrappers.lambdaQuery(CoreStoreInfo.class)
				.eq(CoreStoreInfo::getId,reqDto.getId()));
		if(coreStoreInfo == null){
			return Rresult.failed("STORE_NOT_FIND","门店信息不存在!");
		}
		//删除门店卡片信息
		boolean flag = coreStoreInfoService.update(Wrappers.lambdaUpdate(CoreStoreInfo.class)
				.set(CoreStoreInfo::getCardId,null)
				.set(CoreStoreInfo::getContentLibraryId,null)
				.set(CoreStoreInfo::getStaticCodeUrl,null)
				.eq(CoreStoreInfo::getId,reqDto.getId()));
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
	public Rresult<Page<CoreStoreInfoRespDto>> getStoreCard(QueryStoreCardDto reqDto){
		Page page = new Page<>();
		if(reqDto.getCurrent() !=null){
			page.setCurrent(reqDto.getCurrent());
		}
		page.setSize(reqDto.getSize() != null ? reqDto.getSize() : 20);
		//分页查询
		Page<CoreStoreInfo> pageList = coreStoreInfoService.page(page,Wrappers.lambdaQuery(CoreStoreInfo.class)
				.eq(StringUtils.isNotEmpty(reqDto.getMerchantId()),CoreStoreInfo::getOrganId,reqDto.getMerchantId())
				.eq(StringUtils.isNotEmpty(reqDto.getStoreId()),CoreStoreInfo::getStoreId,reqDto.getStoreId())
				.eq(StringUtils.isNotEmpty(reqDto.getStoreName()),CoreStoreInfo::getStoreName,reqDto.getStoreName())
				.eq(CoreStoreInfo::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
				.and(queryWrapper -> {
					queryWrapper.isNotNull(CoreStoreInfo::getCardId)
							.or()
							.isNotNull(CoreStoreInfo::getContentLibraryId)
							.or()
							.isNotNull(CoreStoreInfo::getStaticCodeUrl);
				})
				.orderByDesc(CoreStoreInfo::getCreatedTime)
		);
		if (pageList.getTotal()<=0){
			Rresult.ok(pageList);
		}
		//根据卡片id和商户库id列表查询其名称
		List<CoreStoreInfo> storeList = pageList.getRecords();
		List<Long> cardIds = new ArrayList<>();
		List<Long> libraryIds = new ArrayList<>();
		for (CoreStoreInfo coreStoreInfo: storeList){
			if (coreStoreInfo.getCardId()!=null){
				cardIds.add(coreStoreInfo.getCardId());
			}
			if (coreStoreInfo.getContentLibraryId()!=null){
				libraryIds.add(coreStoreInfo.getContentLibraryId());
			}
		}
		//未配置卡片或者内容库，则无需查询卡片及内容库名称
		CardLibraryBatchRespDto respDto = new CardLibraryBatchRespDto();
		if (cardIds.size()>0 || libraryIds.size()>0){
			CardLibraryBatchReqDto batchReqDto = new CardLibraryBatchReqDto();
			batchReqDto.setCardIds(cardIds);
			batchReqDto.setLibraryIds(libraryIds);
			Rresult<CardLibraryBatchRespDto> result =  chydanNewCoreFeign.getCardLibraryBatch(batchReqDto);
			if (!result.isSuccess()){
				return Rresult.failed("查询卡片或内容库名称失败");
			}
			respDto = result.getData();
		}
		List<CoreStoreInfoRespDto> respDtos = new ArrayList<>();
		for (CoreStoreInfo coreStoreInfo:storeList) {
			CoreStoreInfoRespDto coreStoreRespDto = new CoreStoreInfoRespDto();
			BeanUtils.copyProperties(coreStoreInfo,coreStoreRespDto);
			if (coreStoreInfo.getCardId()!=null){
				CardQueryRespDto cardDto = respDto.getCardList().stream().filter(s -> Objects.equals(s.getCardId(), coreStoreInfo.getCardId())).findFirst().orElse(null);
				if (cardDto != null){
					coreStoreRespDto.setCardName(cardDto.getCardName());
				}
			}
			if (coreStoreInfo.getContentLibraryId()!=null){
				ContentLibraryDto libraryDto = respDto.getLibraryList().stream().filter(s -> Objects.equals(s.getContentLibraryId(), coreStoreInfo.getContentLibraryId())).findFirst().orElse(null);
				if (libraryDto!=null){
					coreStoreRespDto.setContentLibraryName(libraryDto.getContentLibraryName());
				}
			}
			respDtos.add(coreStoreRespDto);
		}
		page.setRecords(respDtos);
		page.setTotal(pageList.getTotal());
		return Rresult.ok(page);

	}

	public Rresult removeContentLibrary(StoreIdDto dto){
		if(CollectionUtils.isEmpty(dto.getIds())){
			log.error("门店列表为空");
			return Rresult.failed("ID_LIST_NULL","门店列表为空");
		}
		boolean flag = coreStoreInfoService.update(Wrappers.lambdaUpdate(CoreStoreInfo.class)
				.set(CoreStoreInfo::getContentLibraryId,null)
				.in(CoreStoreInfo::getId,dto.getIds()));
		if (!flag){
			return Rresult.failed("DELETE_STORE_CARD_FAIL","删除门店与内容库关联信息失败!");
		}
		return Rresult.ok();
	}


}
