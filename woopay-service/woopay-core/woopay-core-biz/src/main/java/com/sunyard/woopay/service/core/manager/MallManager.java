package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.CoreStoreInfoReqDto;
import com.kuye.chydan.service.core.dto.resp.EnterpriseInfoResp;
import com.kuye.chydan.service.core.dto.resp.RelateInfoResp;
import com.sunyard.woopay.admin.api.dto.SysDeptDto;
import com.sunyard.woopay.admin.api.entity.SysDept;
import com.sunyard.woopay.admin.api.feign.RemoteDeptService;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.StaticCodeFlagEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.mapper.CoreOrganExpandInfoMapper;
import com.sunyard.woopay.data.mapper.CoreStoreInfoMapper;
import com.sunyard.woopay.service.core.dto.req.CorporationInfo;
import com.sunyard.woopay.service.core.entity.LegalPersonPo;
import com.sunyard.woopay.service.core.entity.PhotoCopyPo;
import com.sunyard.woopay.service.core.entity.RetailerBussPo;
import com.sunyard.woopay.service.core.entity.RetailerCertPo;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @description:商城关联
 * @author: ali.lv
 * @create: 2022/11/20 11:03
 **/
@Service
@Slf4j
public class MallManager {

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreStoreInfoService coreStoreInfoService;

	@Autowired(required = false)
	private RemoteDeptService remoteDeptService;

	@Autowired
	private CoreOrganExpandInfoMapper coreOrganExpandInfoMapper;

	@Autowired
	private CoreStoreInfoMapper coreStoreInfoMapper;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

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
				organExpInfoQuery.eq("param_name", "LegalPerson");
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
				photoQuery.eq("param_name", "CorporationPhoto");
				photoQuery.eq("deleted_flag",'0');
				CoreOrganExpandInfo photoExpandInfo = coreOrganExpandInfoMapper.selectOne(photoQuery);
				if(null == photoExpandInfo){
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
				enterpriseInfoResp.setUnitType("02");
				enterpriseInfoResp.setOpFrom(retailerBussPo.getRetailerLicenseIssDate());
				enterpriseInfoResp.setOpTo(retailerBussPo.getRetailerLicenseExpiryDate());
				enterpriseInfoResp.setOpLoc(retailerBussPo.getRetailerAddress());
				enterpriseInfoResp.setIndustryCategory("");
				enterpriseInfoResp.setIndustry("");

				QueryWrapper organExpInfoQuery = new QueryWrapper();
				organExpInfoQuery.eq("organ_id",retailResp.getOrganId());
				organExpInfoQuery.eq("param_name", "RetailerCertInfo");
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
				photoQuery.eq("param_name", "RetailerPhoto");
				photoQuery.eq("deleted_flag",'0');
				CoreOrganExpandInfo photoExpandInfo = coreOrganExpandInfoMapper.selectOne(photoQuery);
				if(null == photoExpandInfo){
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

	public SingleResponse<RelateInfoResp> storeAdd(CoreStoreInfoReqDto coreStoreInfoReqDto){
		try {
			RelateInfoResp relateInfoResp = new RelateInfoResp();

			QueryWrapper<CoreOrganInfo> queryWrapperOrgan=new QueryWrapper<>();
			queryWrapperOrgan.eq("organ_id",coreStoreInfoReqDto.getOrganId());
			queryWrapperOrgan.eq("deleted_flag","0");
			queryWrapperOrgan.eq("status","00");
			CoreOrganInfo coreOrganInfo=coreOrganInfoService.getOne(queryWrapperOrgan);
			if(coreOrganInfo==null){
				return SingleResponse.buildFailure("ACCOUNT_NOT_EXIST","新增失败！商户异常，请检查商户");
			}

			log.info("查询所属部门");
			String dept = "";
			SysDeptDto sysDeptDto=new SysDeptDto();
			sysDeptDto.setOrganId(coreStoreInfoReqDto.getOrganId());
			sysDeptDto.setDeptType("01");
			sysDeptDto.setDelFlag(DeletedFlagEnum.DEFAULT.getCode());
			SysDept result=remoteDeptService.queryDept(sysDeptDto, SecurityConstants.FROM_IN).getData();
			if (result == null){
				log.info("新增部门");
				SysDeptDto saveSysDept = new SysDeptDto();
				saveSysDept.setDeptType("01");
				saveSysDept.setName("线下部门");
				saveSysDept.setDelFlag(DeletedFlagEnum.DEFAULT.getCode());
				saveSysDept.setParentId(0);
				saveSysDept.setOrganId(coreStoreInfoReqDto.getOrganId());
				saveSysDept.setOrganName(coreOrganInfo.getName());
				saveSysDept.setOrganType(coreOrganInfo.getType());
				R<SysDept> sysDeptR = remoteDeptService.addDept(saveSysDept,SecurityConstants.FROM_IN);
				if(sysDeptR.isFail()){
					return SingleResponse.buildFailure("ADD_DEPT_FAIL","新增部门失败");
				}
				SysDept queryDept = sysDeptR.getData();
				log.info("查询部门信息出参{}",queryDept);
				dept = String.valueOf(queryDept.getDeptId());
			}else{
				dept = String.valueOf(result.getDeptId());
			}
			String storeId = null;
			QueryWrapper<CoreStoreInfo> qW=new QueryWrapper<>();
			qW.eq(StringUtils.isNotEmpty(coreStoreInfoReqDto.getOrganId()),"organ_id",coreStoreInfoReqDto.getOrganId());
			qW.eq("deleted_flag",DeletedFlagEnum.DEFAULT.getCode());
			Integer i = coreStoreInfoService.count(qW);
			if(0 == i){
				storeId = "0001";
			}else{
				Integer id = coreStoreInfoMapper.getMaxStoreId(coreStoreInfoReqDto.getOrganId());
				AtomicInteger atomicInteger = new AtomicInteger(id);
				int lb = atomicInteger.incrementAndGet();
				storeId = String.format("%04d",lb);
			}
			//去重复，一个商户下门店编号不允许重复
			if (coreStoreInfoService.countStore(storeId,coreStoreInfoReqDto.getOrganId(),null,null)){
				return SingleResponse.buildFailure("STORE_ID_REPEAT","新增失败！门店编号【"+storeId+"】"+"商户门店已创建！");
			}
			if(StringUtils.isContainSpecialCharCpcn(coreStoreInfoReqDto.getStoreName())){
				return SingleResponse.buildFailure("STORE_NAME_ILLEAGEL","新增失败！门店名【"+coreStoreInfoReqDto.getStoreName()+"】"+"存在非法字符！");
			}
			CoreStoreInfo coreStoreInfo = new CoreStoreInfo();

			coreStoreInfo.setStoreId(storeId);
			coreStoreInfo.setId(sequence.nextNo());
			coreStoreInfo.setDeptId(dept);
			coreStoreInfo.setOrganId(coreStoreInfoReqDto.getOrganId());
			coreStoreInfo.setStoreName(coreStoreInfoReqDto.getStoreName());
			coreStoreInfo.setStorePhone(coreStoreInfoReqDto.getContactPersonPhone());
			coreStoreInfo.setContactPerson(coreStoreInfoReqDto.getContactPerson());
			coreStoreInfo.setContactPersonPhone(coreStoreInfoReqDto.getContactPersonPhone());
			coreStoreInfo.setCreatedTime(LocalDateTime.now());
			coreStoreInfo.setUpdatedTime(LocalDateTime.now());
			coreStoreInfo.setDeletedFlag("0");
			coreStoreInfo.setStaticCodeFlag(StaticCodeFlagEnum.NOT_GENERATE.getFlag());
			coreStoreInfo.setStatus("00");
			if (!coreStoreInfoService.save(coreStoreInfo)){
				return SingleResponse.buildFailure("CREATE_STORE_FAIL","门店创建失败！");
			}
			relateInfoResp.setId(storeId);
			relateInfoResp.setName(coreStoreInfoReqDto.getStoreName());
			return SingleResponse.buildSuccess(relateInfoResp);
		} catch (Exception e) {
			log.info("根据关联收款账号新增门店异常{}",e);
			return SingleResponse.buildFailure("QUERY_BY_USCC_FAIL","根据关联收款账号新增门店异常");
		}
	}
}
