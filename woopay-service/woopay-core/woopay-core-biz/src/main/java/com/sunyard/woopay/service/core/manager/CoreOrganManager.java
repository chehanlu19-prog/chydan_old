package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.service.core.dto.card.*;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Description:
 * User: li.xiang
 * Date:2023/5/8 10:04
 */
@Slf4j
@Service
public class CoreOrganManager {

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreStoreInfoService coreStoreInfoService;

	/**
	 * 查询机构门店卡片信息（批量）
	 * @param reqDto
	 * @return
	 */
	public Rresult getOrganCardBatch(OrganCardBatchQueryReqDto reqDto){
		//参数校验
		reqDto.validateParam();
		for(OrganCardBatchDto cardDto : reqDto.getOrganList()){
			cardDto.validateParam();
		}
		OrganCardQueryRespDto respDto = new OrganCardQueryRespDto();
		//根据门店编号查询卡片信息
		List<OrganCardBatchDto> storeList = reqDto.getOrganList().stream().filter(cardDto -> StringUtils.isNotEmpty(cardDto.getStoreId())).collect(Collectors.toList());
		if(storeList !=null){
			List<StoreCardDto> storeCardList = new ArrayList<>();
			for(OrganCardBatchDto cardDto : storeList){
				//查询门店卡片信息
				List<CoreStoreInfo> coreStoreInfos = coreStoreInfoService.list(Wrappers.lambdaQuery(CoreStoreInfo.class)
						.eq(CoreStoreInfo::getOrganId,cardDto.getOrganId())
						.eq(CoreStoreInfo::getStoreId,cardDto.getStoreId())
						.eq(CoreStoreInfo::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
						/*.and(queryWrapper -> {
							queryWrapper.isNotNull(CoreStoreInfo::getCardId)
									.or()
									.isNotNull(CoreStoreInfo::getContentLibraryId);
						})*/
				);
				List<StoreCardDto> storeLists = JSONUtil.toList(JSONUtil.toJsonStr(coreStoreInfos), StoreCardDto.class);
				storeCardList.addAll(storeLists);
			}
			respDto.setStoreCardList(storeCardList);
		}
		List<String> organIdList = reqDto.getOrganList().stream().map(OrganCardBatchDto::getOrganId).collect(Collectors.toList());
		//根据机构卡片id或者内容库id查询
		List<CoreOrganInfo> organCardList = coreOrganInfoService.list(Wrappers.lambdaQuery(CoreOrganInfo.class)
						.in(CoreOrganInfo::getOrganId,organIdList)
						.eq(CoreOrganInfo::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
			/*	.and(queryWrapper -> {
					queryWrapper.isNotNull(CoreOrganInfo::getCardId)
							.or()
							.isNotNull(CoreOrganInfo::getContentLibraryId);
				})*/
		);
		List<OrganCardDto> organLists = new ArrayList<>();
		for (CoreOrganInfo coreOrganInfo : organCardList) {
			OrganCardDto organCardDto = new OrganCardDto();
			BeanUtils.copyProperties(coreOrganInfo,organCardDto);
			organCardDto.setOrganName(coreOrganInfo.getName());
			organLists.add(organCardDto);
		}
		respDto.setOrganCardList(organLists);
		return Rresult.ok(respDto);
	}

	/**
	 * 查询机构门店卡片信息
	 * @param reqDto
	 * @return
	 */
	public Rresult<OrganCardQueryRespDto> getOrganCard(OrganCardQueryReqDto reqDto){
		//参数检查
		reqDto.validateParam();
		OrganCardQueryRespDto respDto = new OrganCardQueryRespDto();
		//若门店编号不为空
		if(StringUtils.isNotEmpty(reqDto.getStoreId())
				|| StringUtils.isNotEmpty(reqDto.getCardId())
				|| StringUtils.isNotEmpty(reqDto.getContentLibraryId())){
			//查询门店卡片信息
			List<CoreStoreInfo> storeCardList = coreStoreInfoService.list(Wrappers.lambdaQuery(CoreStoreInfo.class)
					.eq(StringUtils.isNotEmpty(reqDto.getOrganId()),CoreStoreInfo::getOrganId,reqDto.getOrganId())
					.eq(StringUtils.isNotEmpty(reqDto.getStoreId()),CoreStoreInfo::getStoreId,reqDto.getStoreId())
					.eq(StringUtils.isNotEmpty(reqDto.getCardId()),CoreStoreInfo::getCardId,reqDto.getCardId())
					.eq(StringUtils.isNotEmpty(reqDto.getContentLibraryId()),CoreStoreInfo::getContentLibraryId,reqDto.getContentLibraryId())
					.eq(CoreStoreInfo::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
			);
			List<StoreCardDto> storeLists = JSONUtil.toList(JSONUtil.toJsonStr(storeCardList), StoreCardDto.class);
			respDto.setStoreCardList(storeLists);
		}
		//根据机构卡片id或者内容库id查询
		List<CoreOrganInfo> organCardList = coreOrganInfoService.list(Wrappers.lambdaQuery(CoreOrganInfo.class)
				.eq(StringUtils.isNotEmpty(reqDto.getOrganId()),CoreOrganInfo::getOrganId,reqDto.getOrganId())
				.eq(StringUtils.isNotEmpty(reqDto.getCardId()),CoreOrganInfo::getCardId,reqDto.getCardId())
				.eq(StringUtils.isNotEmpty(reqDto.getContentLibraryId()),CoreOrganInfo::getContentLibraryId,reqDto.getContentLibraryId())
				.eq(CoreOrganInfo::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
		);
		List<OrganCardDto> organLists = new ArrayList<>();
		for (CoreOrganInfo coreOrganInfo : organCardList) {
			OrganCardDto organCardDto = new OrganCardDto();
			BeanUtils.copyProperties(coreOrganInfo,organCardDto);
			organCardDto.setOrganName(coreOrganInfo.getName());
			organLists.add(organCardDto);
		}
		respDto.setOrganCardList(organLists);
		return Rresult.ok(respDto);
	}


}
