/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */
package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.core.api.feign.ChydanNewCoreFeign;
import com.kuye.chydan.service.core.dto.card.CardLibraryBatchReqDto;
import com.kuye.chydan.service.core.dto.card.CardLibraryBatchRespDto;
import com.kuye.chydan.service.core.dto.card.CardQueryRespDto;
import com.kuye.chydan.service.core.dto.card.ContentLibraryDto;
import com.kuye.chydan.service.core.dto.funder.FunderAllDto;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.dto.resp.FunderAllInfoDto;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.po.OrgAndExpandQueryDto;
import com.sunyard.woopay.data.po.OrgExpandResultDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.service.core.dto.resp.CoreOrganInfoRespDto;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

import static com.sunyard.woopay.common.core.util.StringUtils.isNotEmpty;

/**
 * 机构信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 14:32:48
 */
@Service
@Slf4j
public class CoreOrganInfoServiceImpl extends ServiceImpl<CoreOrganInfoMapper, CoreOrganInfo> implements CoreOrganInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ChydanNewCoreFeign chydanNewCoreFeign;



	@Override
	public CoreOrganInfo getPTDetail() {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("type", BlngSrcTpEnum.PLATFORM.getCode());
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public Boolean AddOrUpd(CoreOrganInfo coreOrganInfo) {
		CoreOrganInfo info = getPTDetail();
		int result = 0;
		if (info != null) {
			coreOrganInfo.setUpdatedTime(LocalDateTime.now());
			result = baseMapper.updateById(coreOrganInfo);
		} else {
			coreOrganInfo.setOrganId(sequence.nextNo());
			coreOrganInfo.setUpdatedTime(LocalDateTime.now());
			coreOrganInfo.setCreatedTime(LocalDateTime.now());
			result = baseMapper.insert(coreOrganInfo);
		}
		return SqlHelper.retBool(result);
	}

	@Override
	public R<Page<CoreOrganInfoRespDto>> pageList(Page page, CoreOrganInfo coreOrganInfo) {
		QueryWrapper queryWrapper = new QueryWrapper();
		WoopayUser woopayUser = SecurityUtils.getUser();
		if (!StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.PLATFORM.getType())) {
			queryWrapper.eq("organ_id", SecurityUtils.getUser().getOrganId());
		}
		queryWrapper.like(coreOrganInfo.getName() != null, "name", coreOrganInfo.getName())
				.eq(coreOrganInfo.getType() != null, "type", coreOrganInfo.getType())
				.eq(coreOrganInfo.getStatus() != null, "status", coreOrganInfo.getStatus());
		queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
//		queryWrapper.ne("type",ParamResolver.getStr("CORE_ORGAN_TYPE_P"));
		queryWrapper.orderByDesc("organ_id");
		Page<CoreOrganInfo> pageList =  baseMapper.selectPage(page, queryWrapper);

		if (pageList.getTotal()<=0){
			Rresult.ok(pageList);
		}
		Page<CoreOrganInfoRespDto> respDtoPage = new Page<>();
		//根据卡片id和商户库id列表查询其名称
		List<CoreOrganInfo> storeList = pageList.getRecords();
		List<Long> cardIds = new ArrayList<>();
		List<Long> libraryIds = new ArrayList<>();
		for (CoreOrganInfo organInfo: storeList){
			if (organInfo.getCardId()!=null){
				cardIds.add(organInfo.getCardId());
			}
			if (organInfo.getContentLibraryId()!=null){
				libraryIds.add(organInfo.getContentLibraryId());
			}
		}
		//未配置卡片或者内容库，则无需查询卡片及内容库名称
		CardLibraryBatchRespDto respDto = new CardLibraryBatchRespDto();
		if (cardIds.size()>0 || libraryIds.size()>0){
			CardLibraryBatchReqDto batchReqDto = new CardLibraryBatchReqDto();
			batchReqDto.setCardIds(cardIds);
			batchReqDto.setLibraryIds(libraryIds);
			Rresult<CardLibraryBatchRespDto> result = chydanNewCoreFeign.getCardLibraryBatch(batchReqDto);
			if (!result.isSuccess()){
				return R.failed("查询卡片或内容库名称失败");
			}
			respDto = result.getData();
		}
		List<CoreOrganInfoRespDto> respDtos = new ArrayList<>();
		for (CoreOrganInfo organCardInfo:storeList) {
			CoreOrganInfoRespDto coreOrganRespDto = new CoreOrganInfoRespDto();
			BeanUtils.copyProperties(organCardInfo,coreOrganRespDto);
			if (organCardInfo.getCardId()!=null){
				CardQueryRespDto cardDto = respDto.getCardList().stream().filter(s -> Objects.equals(s.getCardId(), organCardInfo.getCardId())).findFirst().orElse(null);
				if (cardDto != null){
					coreOrganRespDto.setCardName(cardDto.getCardName());
				}
			}
			if (organCardInfo.getContentLibraryId()!=null){
				ContentLibraryDto libraryDto = respDto.getLibraryList().stream().filter(s -> Objects.equals(s.getContentLibraryId(), organCardInfo.getContentLibraryId())).findFirst().orElse(null);
				if (libraryDto!=null){
					coreOrganRespDto.setContentLibraryName(libraryDto.getContentLibraryName());
				}
			}
			respDtos.add(coreOrganRespDto);
		}
		respDtoPage.setSize(pageList.getSize());
		respDtoPage.setCurrent(pageList.getCurrent());
		respDtoPage.setRecords(respDtos);
		respDtoPage.setTotal(pageList.getTotal());
		return R.ok(respDtoPage);
	}

	@Override
	public Boolean saveInfo(CoreOrganInfo coreOrganInfo) {
		coreOrganInfo.setOrganId(sequence.nextNo());
//        coreOrganInfo.setUniqueId(sequence.nextNo());
		coreOrganInfo.setCreatedTime(LocalDateTime.now());
		coreOrganInfo.setUpdatedTime(LocalDateTime.now());
		coreOrganInfo.setStatus(ParamResolver.getStr("CORE_ORGAN_STATUS"));
		coreOrganInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
		coreOrganInfo.setAcctStatus("00");
		return SqlHelper.retBool(baseMapper.insert(coreOrganInfo));
	}

	@Override
	public Boolean checkName(CoreOrganInfo coreOrganInfo) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("name", coreOrganInfo.getName());
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());

		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}

	@Override
	public Boolean deleteById(String id) {
		CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
		coreOrganInfo.setOrganId(id);
		coreOrganInfo.setDeletedFlag(DeletedFlagEnum.DELETED.getCode());
		return SqlHelper.retBool(baseMapper.updateById(coreOrganInfo));
	}

	@Override
	public List<CoreOrganInfo> selectDic(String type) {
		QueryWrapper queryWrapper = new QueryWrapper();
		WoopayUser woopayUser = SecurityUtils.getUser();
		if (!StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.PLATFORM.getType())) {
			queryWrapper.eq("organ_id", SecurityUtils.getUser().getOrganId());
		}
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		queryWrapper.eq(StringUtils.isNotEmpty(type),"type", type);
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<CoreOrganInfo> selectDicAll() {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("DELETED_FLAG", "0");
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public OrgNameResultDto queryOrgNameById(String organId) {
		return baseMapper.queryOrgNameById(organId);
	}

	@Override
	public CoreOrganInfo queryOrgInfo(CoreOrganInfo coreOrganInfo) {
		QueryWrapper<CoreOrganInfo> queryWrapper = new QueryWrapper<>();
		if(!"P".equals(coreOrganInfo.getType())){
			queryWrapper.eq("ORGAN_ID", coreOrganInfo.getOrganId());
		}
		queryWrapper.eq("TYPE", coreOrganInfo.getType());
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public List<CoreOrganInfo> queryOrgInfoListByCondition(CoreOrganInfo coreOrganInfo) {
		QueryWrapper<CoreOrganInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("DELETED_FLAG", "0");
		queryWrapper.eq(isNotEmpty(coreOrganInfo.getOrganId()), "ORGAN_ID", coreOrganInfo.getOrganId());
		queryWrapper.eq(isNotEmpty(coreOrganInfo.getType()), "TYPE", coreOrganInfo.getType());
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<CoreOrganInfo> queryAllFunderInfo() {
		QueryWrapper<CoreOrganInfo> wrapper = new QueryWrapper<>();
		wrapper.eq("TYPE", "F")
				.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		return baseMapper.selectList(wrapper);
	}

	@Override
	public OrgExpandResultDto queryOrganAndExpandInfo(String organId) {
		OrgAndExpandQueryDto orgAndExpandQueryDto = baseMapper.queryOrganAndExpandInfo(organId);
		OrgExpandResultDto orgExpandResultDto = new OrgExpandResultDto();
		Map map = (Map) JSON.parse(String.valueOf(orgAndExpandQueryDto.getParamValue()));
		log.info("获取拓展信息为:{}", map);
		BeanUtils.copyProperties(orgAndExpandQueryDto, orgExpandResultDto);
		orgExpandResultDto.setDepositRatio((String) map.get("depositRatio"));
		orgExpandResultDto.setMinUsableAmt((String) map.get("minUsableAmt"));
		orgExpandResultDto.setInterestRatio((String) map.get("interestRatio"));
		orgExpandResultDto.setDepositPrerevRatio((String) map.get("depositPrerevRatio"));
		orgExpandResultDto.setDepositAdequateRatio((String) map.get("depositAdequateRatio"));
		return orgExpandResultDto;

	}

	@Override
	public CoreOrganInfo getOrganInfo(String organId) {
		return this.getOne(Wrappers.lambdaQuery(CoreOrganInfo.class)
				.eq(CoreOrganInfo::getOrganId,organId)
				.eq(CoreOrganInfo::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode()));

	}

	/**
	 * 查询资方列表
	 *
	 * @return
	 */
	@Override
	public List<FunderAllDto> queryFunderList() {

		List<FunderAllInfoDto>  funderAllInfoDtos = baseMapper.queryFunderList();

		if( funderAllInfoDtos.isEmpty()){
			return Collections.EMPTY_LIST;
		}

		List<FunderAllDto> funderAllDtos = new ArrayList<>(funderAllInfoDtos.size());

		for (FunderAllInfoDto funderAllInfoDto : funderAllInfoDtos ){
			funderAllDtos.add(convertToFunderDto(funderAllInfoDto));
		}

		return funderAllDtos;
	}

	private FunderAllDto convertToFunderDto(FunderAllInfoDto funderAllInfoDto){
		FunderAllDto funderAllDto = new FunderAllDto();
		BeanUtils.copyProperties(funderAllInfoDto,funderAllDto);
		funderAllDto.setFunderId(funderAllInfoDto.getOrganId());
		funderAllDto.setLabel(funderAllInfoDto.getDescription());
		funderAllDto.setFunderName(funderAllInfoDto.getName());

		if( null != funderAllInfoDto.getOrganKey() ){
			funderAllDto.setKey(JSONUtil.parseObj(funderAllInfoDto.getOrganKey()).get("key").toString());
		}

		return funderAllDto;
	}


}
