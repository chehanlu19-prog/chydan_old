package com.sunyard.woopay.service.core.manager;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.po.OrgExpandResultDto;
import com.sunyard.woopay.service.core.enums.CreditConstants;
import com.sunyard.woopay.service.core.service.CoreOrganExpandInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author taoye
 * @version 1.0
 * @desc 机构信息以及扩展信息，新增，修改
 * @date 2022/5/29 20:08
 */
@Service
@Slf4j
public class OrganAndExpandManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreOrganExpandInfoService coreOrganExpandInfoService;

	/**
	 * 修改机构信息和关联的扩展信息，目前适用于富盛
	 *
	 * @param orgExpandResultDto
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public Rresult updateOrganAndExpand(OrgExpandResultDto orgExpandResultDto) {
		CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
		BeanUtils.copyProperties(orgExpandResultDto, coreOrganInfo);
		if (StringUtils.isNotEmpty(coreOrganInfo.getOrganId())) {
			Boolean info = coreOrganInfoService.updateById(coreOrganInfo);
			if (info) {
				//先将原来的资方计费规则保存到日志表中,todo

				//true 是保存流水成功
				if (true) {
					//更新资方计费规则

					UpdateWrapper<CoreOrganExpandInfo> updateWrapper = new UpdateWrapper<>();
					updateWrapper.set("UPDATED_TIME", LocalDateTime.now())
							.eq("ORGAN_ID", coreOrganInfo.getOrganId())
							.eq("PARAM_NAME", CreditConstants.DEPOSITRULE);//资方计费规则

					Map map = new HashMap<String, String>();
					map.put("depositRatio", orgExpandResultDto.getDepositRatio());
					map.put("minUsableAmt", orgExpandResultDto.getMinUsableAmt());
					map.put("interestRatio", orgExpandResultDto.getInterestRatio());
					map.put("depositPrerevRatio", orgExpandResultDto.getDepositPrerevRatio());
					map.put("depositAdequateRatio", orgExpandResultDto.getDepositAdequateRatio());
					String paramValue = JSON.toJSONString(map);
					updateWrapper.set("PARAM_VALUE", paramValue);
					boolean save = coreOrganExpandInfoService.update(null, updateWrapper);
					if (save) {
						log.info("修改资方信息及计费规则完成");
						return Rresult.ok();
					}
				}
			}
		}
		return Rresult.failed(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg());
	}

	@Transactional(rollbackFor = Exception.class)
	public Rresult addOrganAndExpandInfo(OrgExpandResultDto orgExpandResultDto) {
		CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
		BeanUtils.copyProperties(orgExpandResultDto, coreOrganInfo);
		Boolean saveInfo = coreOrganInfoService.saveInfo(coreOrganInfo);
		if (saveInfo) {

			QueryWrapper<CoreOrganInfo> coreOrganInfoQueryWrapper = new QueryWrapper<>();
			coreOrganInfoQueryWrapper.eq("CONTACT_PERSON_PHONE", orgExpandResultDto.getContactPersonPhone())
					.eq("CONTACT_PERSON", orgExpandResultDto.getContactPerson())
					.eq("name", coreOrganInfo.getName())
					.eq("UNIQUE_ID", coreOrganInfo.getUniqueId())
					.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
			CoreOrganInfo coreOrganInfo1 = coreOrganInfoService.getOne(coreOrganInfoQueryWrapper);
			Map map = new HashMap<String, String>();
			map.put("depositRatio", orgExpandResultDto.getDepositRatio());
			map.put("minUsableAmt", orgExpandResultDto.getMinUsableAmt());
			map.put("interestRatio", orgExpandResultDto.getInterestRatio());
			map.put("depositPrerevRatio", orgExpandResultDto.getDepositPrerevRatio());
			map.put("depositAdequateRatio", orgExpandResultDto.getDepositAdequateRatio());
			String paramValue = JSON.toJSONString(map);
			CoreOrganExpandInfo coreOrganExpandInfo = new CoreOrganExpandInfo();
			coreOrganExpandInfo.setOrganId(coreOrganInfo1.getOrganId());
			coreOrganExpandInfo.setOrganExpandId(sequence.nextNo());
			//这个新增只适合于资方计费规则
			coreOrganExpandInfo.setParamName(CreditConstants.DEPOSITRULE);
			//todo上线删除
			coreOrganExpandInfo.setParamName("tt");
			coreOrganExpandInfo.setParamValue(paramValue);
			coreOrganExpandInfo.setCreatedTime(LocalDateTime.now());
			coreOrganExpandInfo.setUpdatedTime(LocalDateTime.now());
			boolean save = coreOrganExpandInfoService.save(coreOrganExpandInfo);
			if (save) {
				return Rresult.ok();
			}
		}
		return Rresult.failed(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg());
	}

	@Transactional(rollbackFor = Exception.class)
	public Rresult deleteFunderInfoAndExpand(String organId) {
		//先删除扩展信息，目前只适合于资方
		QueryWrapper<CoreOrganExpandInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("ORGAN_ID", organId);
		boolean remove = coreOrganExpandInfoService.remove(queryWrapper);
		if (remove) {
			//再逻辑删除资方基本信息
			UpdateWrapper<CoreOrganInfo> coreOrganInfoUpdateWrapper = new UpdateWrapper<>();

			coreOrganInfoUpdateWrapper.set("DELETED_FLAG", DeletedFlagEnum.DELETED.getCode())
					.eq("ORGAN_ID", organId);
			boolean update = coreOrganInfoService.update(null, coreOrganInfoUpdateWrapper);
			if (update) {
				return Rresult.ok();
			}
		}
		return Rresult.failed(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg());
	}

}
