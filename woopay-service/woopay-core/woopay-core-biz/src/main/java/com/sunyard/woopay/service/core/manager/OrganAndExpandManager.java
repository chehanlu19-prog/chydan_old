package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.core.dto.resp.EnterpriseInfoResp;
import com.kuye.chydan.service.core.dto.resp.RelateInfoResp;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.mapper.CoreOrganExpandInfoMapper;
import com.sunyard.woopay.data.po.OrgExpandResultDto;
import com.sunyard.woopay.service.core.dto.req.CorporationInfo;
import com.sunyard.woopay.service.core.entity.LegalPersonPo;
import com.sunyard.woopay.service.core.entity.PhotoCopyPo;
import com.sunyard.woopay.service.core.entity.RetailerBussPo;
import com.sunyard.woopay.service.core.entity.RetailerCertPo;
import com.sunyard.woopay.service.core.enums.CreditConstants;
import com.sunyard.woopay.service.core.service.CoreOrganExpandInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
	private CoreStoreInfoService coreStoreInfoService;

	@Autowired
	private CoreOrganExpandInfoService coreOrganExpandInfoService;

	@Autowired
	private CoreOrganExpandInfoMapper coreOrganExpandInfoMapper;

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
			//更新基本信息
			Boolean info = coreOrganInfoService.updateById(coreOrganInfo);
			if (info) {
				/**
				 * 修改计费规则，要记录历史的计费规则
				 * 就是将原paramValue这个json里面放一个list,这个list里面每次修改就将历史的add进去
				 */

				//先将原记录查询出来
				QueryWrapper<CoreOrganExpandInfo> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("ORGAN_ID", coreOrganInfo.getOrganId())
						.eq("PARAM_NAME", CreditConstants.DEPOSITRULE); //查询资方计费规则
				CoreOrganExpandInfo expandInfo = coreOrganExpandInfoService.getOne(queryWrapper);
				Object paramValue1 = expandInfo.getParamValue();

				log.info("查到原扩展信息:{}", paramValue1);
				Map<String, Object> valueMap = JSON.parseObject(String.valueOf(expandInfo.getParamValue()), Map.class);

				//记录原拓展信息和操作人，原创建时间，现在做更新的时间
				WoopayUser woopayUser = SecurityUtils.getUser();
				valueMap.put("updatedTime", LocalDateTime.now());
				valueMap.put("createdTime", expandInfo.getCreatedTime());
				//上线放开下面这行
				valueMap.put("operator", woopayUser.getUsername());

				List<Object> changedLogInfo = (List<Object>) valueMap.get("changedLogInfo");

				changedLogInfo.add(valueMap);

				UpdateWrapper<CoreOrganExpandInfo> updateWrapper = new UpdateWrapper<>();
				updateWrapper.set("UPDATED_TIME", LocalDateTime.now())
						.eq("ORGAN_ID", coreOrganInfo.getOrganId())
						.eq("PARAM_NAME", CreditConstants.DEPOSITRULE);//资方计费规则

				Map<String, Object> map = new HashMap<String, Object>();

				BigDecimal depositRatio = new BigDecimal(orgExpandResultDto.getDepositRatio());
				if (depositRatio.doubleValue() >= 0 && depositRatio.doubleValue() <= 1) {

					map.put("depositRatio", orgExpandResultDto.getDepositRatio());
				} else {
					return Rresult.failed(ResultCode.FAIL.getCode(), "保证金比例必须大于等于0且小于等于1");
				}
				BigDecimal minUsableAmt = new BigDecimal(orgExpandResultDto.getMinUsableAmt());
				if (minUsableAmt.doubleValue() > 0 && minUsableAmt.doubleValue() <= 99999999999999L) {

					map.put("minUsableAmt", orgExpandResultDto.getMinUsableAmt());
				} else {
					return Rresult.failed(ResultCode.FAIL.getCode(), "可用金额预警必须大于0且小于等于99999999999999");
				}
				BigDecimal interestRatio = new BigDecimal(orgExpandResultDto.getInterestRatio());
				if (interestRatio.doubleValue() >= 0 && interestRatio.doubleValue() <= 1) {

					map.put("interestRatio", orgExpandResultDto.getInterestRatio());
				} else {
					return Rresult.failed(ResultCode.FAIL.getCode(), "息费费率必须大于等于0且小于等于1");
				}
				BigDecimal depositPrerevRatio = new BigDecimal(orgExpandResultDto.getDepositPrerevRatio());
				if (depositPrerevRatio.doubleValue() >= 0 && depositPrerevRatio.doubleValue() <= 1) {

					map.put("depositPrerevRatio", orgExpandResultDto.getDepositPrerevRatio());
				} else {
					return Rresult.failed(ResultCode.FAIL.getCode(), "息费折扣系数必须大于等于0且小于等于1");
				}
				BigDecimal depositAdequateRatio = new BigDecimal(orgExpandResultDto.getDepositAdequateRatio());
				if (depositAdequateRatio.doubleValue() >= 0 && depositAdequateRatio.doubleValue() <= 1) {

					map.put("depositAdequateRatio", orgExpandResultDto.getDepositAdequateRatio());
				} else {
					return Rresult.failed(ResultCode.FAIL.getCode(), "资金充足率必须大于等于0且小于等于1");
				}

				//记录历史信息
				map.put("changedLogInfo", changedLogInfo);
				String paramValue = JSON.toJSONString(map);
				updateWrapper.set("PARAM_VALUE", paramValue);
				boolean save = coreOrganExpandInfoService.update(null, updateWrapper);
				if (save) {
					log.info("修改资方信息及计费规则完成");
					return Rresult.ok();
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
			//资方基本信息保存成功
			QueryWrapper<CoreOrganInfo> coreOrganInfoQueryWrapper = new QueryWrapper<>();
			coreOrganInfoQueryWrapper.eq("CONTACT_PERSON_PHONE", orgExpandResultDto.getContactPersonPhone())
					.eq("CONTACT_PERSON", orgExpandResultDto.getContactPerson())
					.eq("name", coreOrganInfo.getName())
					.eq("UNIQUE_ID", coreOrganInfo.getUniqueId())
					.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
			CoreOrganInfo coreOrganInfo1 = coreOrganInfoService.getOne(coreOrganInfoQueryWrapper);
			//记录拓展信息和操作人
			WoopayUser woopayUser = SecurityUtils.getUser();
			Map map = new HashMap<String, String>();
			BigDecimal depositRatio = new BigDecimal(orgExpandResultDto.getDepositRatio());
			if (depositRatio.doubleValue() >= 0 && depositRatio.doubleValue() <= 1) {

				map.put("depositRatio", orgExpandResultDto.getDepositRatio());
			} else {
				return Rresult.failed(ResultCode.FAIL.getCode(), "保证金比例必须大于等于0且小于等于1");
			}

			BigDecimal minUsableAmt = new BigDecimal(orgExpandResultDto.getMinUsableAmt());
			if (minUsableAmt.doubleValue() > 0 && minUsableAmt.doubleValue() <= 99999999999999L) {

				map.put("minUsableAmt", orgExpandResultDto.getMinUsableAmt());
			} else {
				return Rresult.failed(ResultCode.FAIL.getCode(), "可用金额预警必须大于0且小于等于99999999999999");
			}

			BigDecimal interestRatio = new BigDecimal(orgExpandResultDto.getInterestRatio());
			if (interestRatio.doubleValue() >= 0 && interestRatio.doubleValue() <= 1) {

				map.put("interestRatio", orgExpandResultDto.getInterestRatio());
			} else {
				return Rresult.failed(ResultCode.FAIL.getCode(), "息费费率必须大于等于0且小于等于1");
			}

			BigDecimal depositPrerevRatio = new BigDecimal(orgExpandResultDto.getDepositPrerevRatio());
			if (depositPrerevRatio.doubleValue() >= 0 && depositPrerevRatio.doubleValue() <= 1) {

				map.put("depositPrerevRatio", orgExpandResultDto.getDepositPrerevRatio());
			} else {
				return Rresult.failed(ResultCode.FAIL.getCode(), "息费折扣系数必须大于等于0且小于等于1");
			}

			BigDecimal depositAdequateRatio = new BigDecimal(orgExpandResultDto.getDepositAdequateRatio());
			if (depositAdequateRatio.doubleValue() >= 0 && depositAdequateRatio.doubleValue() <= 1) {

				map.put("depositAdequateRatio", orgExpandResultDto.getDepositAdequateRatio());
			} else {
				return Rresult.failed(ResultCode.FAIL.getCode(), "资金充足率必须大于等于0且小于等于1");
			}

			//添加历史修改记录
			map.put("changedLogInfo", new ArrayList<Object>());

			//上线放开这一行
			map.put("operator", woopayUser.getUsername());
			String paramValue = JSON.toJSONString(map);
			//拿到organId
			CoreOrganExpandInfo coreOrganExpandInfo = new CoreOrganExpandInfo();
			coreOrganExpandInfo.setOrganId(coreOrganInfo1.getOrganId());
			coreOrganExpandInfo.setOrganExpandId(sequence.nextNo());
			//这个新增只适合于资方计费规则
			//上线放开这一行
			coreOrganExpandInfo.setParamName(CreditConstants.DEPOSITRULE);
			coreOrganExpandInfo.setParamValue(paramValue);
			coreOrganExpandInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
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

	public SingleResponse<EnterpriseInfoResp> getEntInfo(String uscc){
		try{
			EnterpriseInfoResp enterpriseInfoResp = new EnterpriseInfoResp();
			//查询企业工商户
			CoreOrganExpandInfo organExpInfoResp = coreOrganExpandInfoMapper.queryEntByUscc(uscc);
			if(null != organExpInfoResp){
				log.info("该统一社会信用代码属于企业商户{}",organExpInfoResp.getOrganId());
				CorporationInfo corporationInfo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpInfoResp.getParamValue()), CorporationInfo.class);
				enterpriseInfoResp.setEntName(corporationInfo.getCorporationName());
				enterpriseInfoResp.setUscc(uscc);
				enterpriseInfoResp.setUnitType(corporationInfo.getCorType());
				enterpriseInfoResp.setOpFrom(corporationInfo.getAllLicenceIssDate());
				enterpriseInfoResp.setOpTo(corporationInfo.getAllLicenceExpiryDate());
				enterpriseInfoResp.setOpLoc(corporationInfo.getCorAddress());
				enterpriseInfoResp.setIndustryCategory(corporationInfo.getIndustryBelongType());
				enterpriseInfoResp.setIndustry(corporationInfo.getIndustry());
				enterpriseInfoResp.setEntSize(corporationInfo.getScale());

				QueryWrapper organExpInfoQuery = new QueryWrapper();
				organExpInfoQuery.eq("organ_id",organExpInfoResp.getOrganId());
				organExpInfoQuery.eq("param_value", "LegalPerson");
				organExpInfoQuery.eq("deleted_flag",'0');
				CoreOrganExpandInfo organExpandInfos = coreOrganExpandInfoMapper.selectOne(organExpInfoQuery);
				if(null == organExpandInfos){
					return SingleResponse.buildFailure("QUERY_LEGAL_PERSON_INFO_FAIL","查询法人信息失败");
				}
				LegalPersonPo legalPersonPo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpandInfos.getParamValue()), LegalPersonPo.class);
				enterpriseInfoResp.setLegalPerson(legalPersonPo.getLegalPersonName());
				enterpriseInfoResp.setLegalStartDate(legalPersonPo.getLegalPersonIssDate());
				enterpriseInfoResp.setLegalEndDate(legalPersonPo.getLegalPersonExpiryDate());
				enterpriseInfoResp.setLegalIdType(legalPersonPo.getLegalCredentialType());
				enterpriseInfoResp.setLegalIdNo(legalPersonPo.getLegalCredentialNumber());
				enterpriseInfoResp.setLegalPhone(legalPersonPo.getLegalPersonContactNumber());

				QueryWrapper photoQuery = new QueryWrapper();
				photoQuery.eq("organ_id",organExpInfoResp.getOrganId());
				photoQuery.eq("param_value", "CorporationPhoto");
				photoQuery.eq("deleted_flag",'0');
				CoreOrganExpandInfo photoExpandInfo = coreOrganExpandInfoMapper.selectOne(photoQuery);
				if(null == organExpandInfos){
					return SingleResponse.buildFailure("QUERY_LEGAL_IMAGE_INFO_FAIL","查询影像信息失败");
				}
				PhotoCopyPo photoCopyPo = JSONUtil.toBean(JSONUtil.toJsonStr(photoExpandInfo.getParamValue()), PhotoCopyPo.class);
				enterpriseInfoResp.setLegalNationalImg(photoCopyPo.getIdCardTna().getUrl());
				enterpriseInfoResp.setLegalHeadImg(photoCopyPo.getIdCardFace().getUrl());
				enterpriseInfoResp.setBusinessLicense(photoCopyPo.getUnifiedSocialCreditImage().getUrl());
				return SingleResponse.buildSuccess(enterpriseInfoResp);
			}
			//查询个体工商户
			CoreOrganExpandInfo retailResp = coreOrganExpandInfoMapper.queryRetailByUscc(uscc);
			if(null != retailResp){
				log.info("该统一社会信用代码属于个体工商户{}",retailResp.getOrganId());
				RetailerBussPo retailerBussPo = JSONUtil.toBean(JSONUtil.toJsonStr(retailResp.getParamValue()), RetailerBussPo.class);
				enterpriseInfoResp.setEntName(retailerBussPo.getRetailerName());
				enterpriseInfoResp.setUscc(uscc);
				enterpriseInfoResp.setUnitType("01");
				enterpriseInfoResp.setOpFrom(retailerBussPo.getRetailerLicenseIssDate());
				enterpriseInfoResp.setOpTo(retailerBussPo.getRetailerLicenseExpiryDate());
				enterpriseInfoResp.setOpLoc(retailerBussPo.getRetailerAddress());
				enterpriseInfoResp.setIndustryCategory("");
				enterpriseInfoResp.setIndustry("");

				QueryWrapper organExpInfoQuery = new QueryWrapper();
				organExpInfoQuery.eq("organ_id",retailResp.getOrganId());
				organExpInfoQuery.eq("param_value", "RetailerCertInfo");
				organExpInfoQuery.eq("deleted_flag",'0');
				CoreOrganExpandInfo organExpandInfos = coreOrganExpandInfoMapper.selectOne(organExpInfoQuery);
				if(null == organExpandInfos){
					return SingleResponse.buildFailure("QUERY_RETAIL_PERSON_INFO_FAIL","查询经营者信息失败");
				}
				RetailerCertPo retailerCertPo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpandInfos.getParamValue()), RetailerCertPo.class);
				enterpriseInfoResp.setLegalPerson(retailerCertPo.getManagerName());
				enterpriseInfoResp.setLegalStartDate(retailerCertPo.getManagerIssDate());
				enterpriseInfoResp.setLegalEndDate(retailerCertPo.getManagerExpiryDate());
				enterpriseInfoResp.setLegalIdType(retailerCertPo.getManagerCredentialType());
				enterpriseInfoResp.setLegalIdNo(retailerCertPo.getManagerCredentialNumber());
				enterpriseInfoResp.setLegalPhone(retailerCertPo.getManagerContactNumber());

				QueryWrapper photoQuery = new QueryWrapper();
				photoQuery.eq("organ_id",retailResp.getOrganId());
				photoQuery.eq("param_value", "RetailerPhoto");
				photoQuery.eq("deleted_flag",'0');
				CoreOrganExpandInfo photoExpandInfo = coreOrganExpandInfoMapper.selectOne(photoQuery);
				if(null == organExpandInfos){
					return SingleResponse.buildFailure("QUERY_LEGAL_IMAGE_INFO_FAIL","查询影像信息失败");
				}
				PhotoCopyPo photoCopyPo = JSONUtil.toBean(JSONUtil.toJsonStr(photoExpandInfo.getParamValue()), PhotoCopyPo.class);
				enterpriseInfoResp.setLegalNationalImg(photoCopyPo.getRetailerIdCardTna().getUrl());
				enterpriseInfoResp.setLegalHeadImg(photoCopyPo.getRetailerIdCardFace().getUrl());
				enterpriseInfoResp.setBusinessLicense(photoCopyPo.getRetailerLicenseImg().getUrl());
				return SingleResponse.buildSuccess(enterpriseInfoResp);
			}
			return SingleResponse.buildSuccess(null);
		}catch (Exception e){
			log.info("根据统一社会信用代码查询企业信息异常{}",e);
			return SingleResponse.buildFailure("QUERY_BY_USCC_FAIL","根据统一社会信用代码查询企业信息异常");
		}
	}

	public SingleResponse<RelateInfoResp> getMerchantInfo(String uscc){
		try {
			RelateInfoResp relateInfoResp = new RelateInfoResp();
			String organId = "";
			//查询企业工商户
			CoreOrganExpandInfo organExpInfoResp = coreOrganExpandInfoMapper.queryEntByUscc(uscc);
			if(null != organExpInfoResp){
				log.info("该统一社会信用代码属于企业商户{}",organExpInfoResp.getOrganId());
				organId = organExpInfoResp.getOrganId();
			}
			//查询个体工商户
			CoreOrganExpandInfo retailResp = coreOrganExpandInfoMapper.queryRetailByUscc(uscc);
			if(null != retailResp) {
				log.info("该统一社会信用代码属于个体工商户{}", retailResp.getOrganId());
				organId = retailResp.getOrganId();
			}
			QueryWrapper qw = new QueryWrapper();
			qw.eq("organ_id",organId);
			qw.eq("deleted_flag",'0');
			CoreOrganInfo coreOrganInfo = coreOrganInfoService.getOne(qw);
			if(null == coreOrganInfo){
				log.info("未查询到关联机构");
				return SingleResponse.buildSuccess(null);
			}
			relateInfoResp.setId(coreOrganInfo.getOrganId());
			relateInfoResp.setName(coreOrganInfo.getName());
			return SingleResponse.buildSuccess(relateInfoResp);
		}catch (Exception e){
			log.info("根据统一社会信用代码查询关联商户信息异常{}",e);
			return SingleResponse.buildFailure("QUERY_BY_USCC_FAIL","根据统一社会信用代码查询关联商户信息异常");
		}
	}

	public SingleResponse<List<RelateInfoResp>> getStoreList(String account){
		try {
			List<RelateInfoResp> relateInfoRespList = new ArrayList<>();
			QueryWrapper qw = new QueryWrapper();
			qw.eq("organ_id",account);
			qw.eq("deleted_flag",'0');
			List<CoreStoreInfo> storeInfoList = coreStoreInfoService.list(qw);
			if(storeInfoList.isEmpty()){
				log.info("无关联门店信息");
				return SingleResponse.buildSuccess(null);
			}
			for(CoreStoreInfo storeInfo:storeInfoList){
				RelateInfoResp relateInfoResp = new RelateInfoResp();
				relateInfoResp.setId(storeInfo.getStoreId());
				relateInfoResp.setName(storeInfo.getStoreName());
				relateInfoRespList.add(relateInfoResp);
			}
			return SingleResponse.buildSuccess(relateInfoRespList);
		}catch (Exception e){
			log.info("根据统一社会信用代码查询关联门店信息异常{}",e);
			return SingleResponse.buildFailure("QUERY_BY_USCC_FAIL","根据统一社会信用代码查询关联门店信息异常");
		}
	}

}
