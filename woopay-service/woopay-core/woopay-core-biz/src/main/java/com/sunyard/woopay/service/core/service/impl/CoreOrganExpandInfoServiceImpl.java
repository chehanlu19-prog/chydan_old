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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.mapper.CoreAcqGalleryInfoMapper;
import com.sunyard.woopay.data.mapper.CoreOrganExpandInfoMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.service.core.dto.BindConfirmDto;
import com.sunyard.woopay.service.core.dto.data.*;
import com.sunyard.woopay.service.core.dto.req.*;
import com.sunyard.woopay.service.core.dto.resp.*;
import com.sunyard.woopay.service.core.entity.*;
import com.sunyard.woopay.service.core.manager.OpenApplyManager;
import com.sunyard.woopay.service.core.manager.OpenBindCardManager;
import com.sunyard.woopay.service.core.manager.OpenImageFileManager;
import com.sunyard.woopay.service.core.manager.OpenRetryImageFileManager;
import com.sunyard.woopay.service.core.service.AcctLogApplyService;
import com.sunyard.woopay.service.core.service.CoreOpenBankCodeService;
import com.sunyard.woopay.service.core.service.CoreOrganExpandInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * 机构扩展信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:43
 */
@Slf4j
@Service
@AllArgsConstructor
public class CoreOrganExpandInfoServiceImpl extends ServiceImpl<CoreOrganExpandInfoMapper, CoreOrganExpandInfo> implements CoreOrganExpandInfoService {
    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

//    @Autowired(required = false)
//    private AccountServiceFeign accountServiceFeign;

    @Autowired
    private OpenRetryImageFileManager openRetryImageFileManager;

    @Autowired
    private CoreOrganInfoMapper coreOrganInfoMapper;

    @Autowired
    private CoreAcqGalleryInfoMapper coreAcqGalleryInfoMapper;

    @Autowired
    private CoreOpenBankCodeService coreOpenBankCodeService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    @Autowired
    private OpenApplyManager openApplyManager;

    @Autowired
    private OpenBindCardManager openBindCardManager;

    @Autowired
    private OpenImageFileManager openImageFileManager;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public R saveInfo(CoreOrganExpandInfo coreOrganExpandInfo) {

//        coreOrganExpandInfo.setOrganExpandId(sequence.nextNo());
//        coreOrganExpandInfo.setCreatedTime(LocalDateTime.now());
//        coreOrganExpandInfo.setUpdatedTime(LocalDateTime.now());
//        coreOrganExpandInfo.setDeletedFlag("Y");
        String json = JSONUtil.toJsonStr(coreOrganExpandInfo.getParamValue());
        Map<String, Object> paramValue = JSONUtil.toBean(json, Map.class);
        log.info("开户信息：{}", json);
        Set<Map.Entry<String, Object>> entries = paramValue.entrySet();
//		Boolean flag = true;

        for (Map.Entry<String, Object> entry : entries) {
            QueryWrapper queryWrapper1 = new QueryWrapper();
            queryWrapper1.eq(coreOrganExpandInfo.getOrganId() != null, "organ_id", coreOrganExpandInfo.getOrganId());
            queryWrapper1.eq("PARAM_NAME", entry.getKey());
            CoreOrganExpandInfo exist = baseMapper.selectOne(queryWrapper1);
            if (exist == null) {
                CoreOrganExpandInfo info = new CoreOrganExpandInfo();
                info.setOrganExpandId(sequence.nextNo());
                info.setCreatedTime(LocalDateTime.now());
                info.setUpdatedTime(LocalDateTime.now());
                info.setDeletedFlag(ParamResolver.getStr("DELETE_FLAG"));
                info.setOrganId(coreOrganExpandInfo.getOrganId());
                info.setParamName(entry.getKey());
                info.setParamValue(entry.getValue());
                if (!SqlHelper.retBool(baseMapper.insert(info))) {
                    return R.failed("开户信息维护失败");
                }
            } else {
                exist.setUpdatedTime(LocalDateTime.now());
                exist.setParamName(entry.getKey());
                exist.setParamValue(entry.getValue());
                //update语句
                if (!SqlHelper.retBool(baseMapper.updateById(exist))) {
                    return R.failed("开户信息维护失败");
                }
            }
        }

		/*QueryWrapper queryWrapper1=new QueryWrapper();
        queryWrapper1.eq(coreOrganExpandInfo.getOrganId()!=null,"organ_id",coreOrganExpandInfo.getOrganId());
		if(baseMapper.selectList(queryWrapper1).size()==0){
			//机构扩展表没有维护开户所需数据做新增
			for (Map.Entry<String, Object> entry : entries) {
				CoreOrganExpandInfo info = new CoreOrganExpandInfo();
				info.setOrganExpandId(sequence.nextNo());
				info.setCreatedTime(LocalDateTime.now());
				info.setUpdatedTime(LocalDateTime.now());
				info.setDeletedFlag(ParamResolver.getStr("DELETE_FLAG"));
				info.setOrganId(coreOrganExpandInfo.getOrganId());
				info.setParamName(entry.getKey());
				info.setParamValue(entry.getValue());
				if (!SqlHelper.retBool(baseMapper.insert(info))) {
					return R.failed("开户信息维护失败");
				}
			}
		}else{
			for (Map.Entry<String, Object> entry : entries) {
				CoreOrganExpandInfo info = new CoreOrganExpandInfo();
//            info.setOrganExpandId(sequence.nextNo());
//            info.setCreatedTime(LocalDateTime.now());
				info.setUpdatedTime(LocalDateTime.now());
//            info.setDeletedFlag("Y");
//            info.setOrganId(coreOrganExpandInfo.getOrganId());
				info.setParamName(entry.getKey());
				info.setParamValue(entry.getValue());
				//update语句
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("organ_id", coreOrganExpandInfo.getOrganId());
				queryWrapper.eq("param_name", entry.getKey());

				if (!SqlHelper.retBool(baseMapper.update(info, queryWrapper))) {
					return R.failed("开户信息维护失败");
				}
			}
		}*/
        return R.ok(null, "开户信息维护成功");

    }


    @Override
    public Map<String, Object> getOpenWindowData(String organId) {
        Map<String, Object> map = new HashMap<>();
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(organId != null, "organ_id", organId);
        map.put("base", baseMapper.selectList(queryWrapper));

        CoreOrganInfo coreOrganInfo = coreOrganInfoMapper.selectById(organId);
        QueryWrapper queryWrapper1 = new QueryWrapper();
        queryWrapper1.last("limit 1");
        queryWrapper1.orderByAsc("GALLERY_ID");
        CoreAcqGalleryInfo coreAcqGalleryInfo = coreAcqGalleryInfoMapper.selectOne(queryWrapper1);

        ApplyLogQueryReqDto reqDto = new ApplyLogQueryReqDto();
        reqDto.setBlngSrcId(organId);
        reqDto.setBlngSrcTp(coreOrganInfo.getType());
        reqDto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
        List<ApplyLogQueryRespDto> result = acctLogApplyService.batchQuery(reqDto);
        map.put("apply", result);
        return map;
    }

    //影印件上传
    @Override
    public R uploadImage(CoreOrganExpandInfo coreOrganExpandInfo, String isRetryUpload) {
        CoreOrganExpandInfo info = new CoreOrganExpandInfo();

        CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
        coreOrganInfo = coreOrganInfoMapper.selectById(coreOrganExpandInfo.getOrganId());

        if (null == coreOrganInfo) {
            return R.failed("未查询到商户记录！");
        }
        String paramName = null;
        //影印件信息
        if (coreOrganInfo.getUserType().equals("00")) {
            //企业
            paramName = ParamResolver.getStr("CORPORATION_PHOTO");
        } else {
            //个体工商户
            paramName = ParamResolver.getStr("RETAILER_PHOTO");
        }
        try {
            info = this.find(coreOrganExpandInfo.getOrganId(), paramName);
            log.info("影印件采集信息,{}", JSONUtil.toJsonStr(info));
            String jsonString = JSONUtil.toJsonStr(info.getParamValue());
            PhotoCopyPo photoCopyPo = JSONUtil.toBean(jsonString, PhotoCopyPo.class);

            ImageFileCollectReqDto dto = buildImageDto(photoCopyPo, coreOrganInfo);
//            dto.setIsRetry(isRetryUpload);

            R r = null;
            if(StringUtils.equals("00", isRetryUpload)){
//                r = accountServiceFeign.retryImageFileCollect(dto);
                r=openRetryImageFileManager.retryImageFileCollectHandler(dto);
                log.info("补发影印件采集，调用账户中心，回执：{}", JSONUtil.toJsonStr(dto));
            } else {
//                r = accountServiceFeign.imageFileCollect(dto);
                r = openImageFileManager.imageFileCollectHandler(dto);
                log.info("影印件采集，调用账户中心，回执：{}", JSONUtil.toJsonStr(dto));
            }

            if (r.isFail()) {
                log.error("影印件采集失败，原因：{}", JSONUtil.toJsonStr(r));
                return R.failed(r.getMsg());
            } else {
                ImageFileCollectRespDto respDto = ConvertUtils.convertData(r.getData(), ImageFileCollectRespDto.class);
                if (StringUtils.equals(respDto.getResult(), "S") || StringUtils.equals(respDto.getResult(), "A")) {
                    coreOrganInfo.setAcctStatus(AcctOpenProcessEnum.IMAGE_COLLECT.getCode());
                    coreOrganInfoMapper.updateById(coreOrganInfo);
//					this.baseMapper.update(coreOrganExpandInfo,queryWrapper);
                    return R.ok("影印件采集成功！");
                } else {
                    return R.failed(respDto.getResultMsg());
                }
            }
        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }

    }

    //绑卡
    @Override
    public R bindBankCard(CoreOrganExpandInfo coreOrganExpandInfo) {
        CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
        coreOrganInfo = coreOrganInfoMapper.selectById(coreOrganExpandInfo.getOrganId());
        if (null == coreOrganInfo) {
            return R.failed("未查询到商户记录！");
        }
        try {
            BindBankCardReqDto dto = buildBankCard(coreOrganExpandInfo, coreOrganInfo);
            log.info("绑卡提交数据组装完成========================");
            R r = openBindCardManager.bindBankCardHandler(dto);
//            R r = accountServiceFeign.bindBankCard(dto);
            log.info("绑卡提交，调用账户中心，回执：{}", JSONUtil.toJsonStr(dto));
            if (r.isFail()) {
                log.error("绑卡提交失败，原因：{}", JSONUtil.toJsonStr(dto));
                return R.failed(r.getMsg());
            } else {
                BindBankCardRespDto respDto = ConvertUtils.convertData(r.getData(), BindBankCardRespDto.class);
//				UserSignApplyRespDto respDto = ConvertUtils.convertData(r.getData(), UserSignApplyRespDto.class);
                if (StringUtils.equals(respDto.getResult(), "S") || StringUtils.equals(respDto.getResult(), "A")) {
                    coreOrganInfo.setAcctStatus(AcctOpenProcessEnum.BIND_CARD.getCode());
                    coreOrganInfoMapper.updateById(coreOrganInfo);

//					this.baseMapper.update(coreOrganExpandInfo,queryWrapper);
                    return R.ok("绑卡提交成功！");
                } else {
                    return R.failed(respDto.getResultMsg());
                }
            }
        } catch (Exception e) {
            log.error("绑卡处理，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    //绑卡确认
    @Override
    public R bindCardConfirm(BindConfirmDto bindConfirmDto) {
        try {
            //查询机构信息
            CoreOrganInfo coreOrganInfo = coreOrganInfoMapper.selectById(bindConfirmDto.getOrganId());
            if (coreOrganInfo == null) {
                return R.failed("该商户不存在");
            }
            BindBankCardConfirmReqDto bindBankCardConfirmReqDto = buildConfirmBank(coreOrganInfo, bindConfirmDto);
//            R r = accountServiceFeign.bindBankCardConfirm(bindBankCardConfirmReqDto);
            R r=openBindCardManager.bindBankCardConfirmHandler(bindBankCardConfirmReqDto);
            log.info("绑卡确认请求，调用账户中心，回执：{}", JSONUtil.toJsonStr(bindBankCardConfirmReqDto));

            if (r.isFail()) {
                log.error("绑卡确认败，原因：{}", JSONUtil.toJsonStr(bindBankCardConfirmReqDto));
                return R.failed(r.getMsg());
            } else {
                BindBankCardConfirmRespDto respDto = ConvertUtils.convertData(r.getData(), BindBankCardConfirmRespDto.class);
//				UserSignApplyRespDto respDto = ConvertUtils.convertData(r.getData(), UserSignApplyRespDto.class);
                if (StringUtils.equals(respDto.getResult(), "S")) {
                    coreOrganInfo.setAcctStatus(AcctOpenProcessEnum.BIND_CARD_CONFIRM.getCode());
                    coreOrganInfoMapper.updateById(coreOrganInfo);
                    return R.ok("绑卡确认成功！");
                } else {
                    return R.failed(respDto.getResultMsg());
                }
            }
        } catch (Exception e) {
            log.error("绑卡处理，处理异常失败！！异常信息{}", e.getMessage());
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 开户申请
     *
     * @param coreOrganExpandInfo
     * @return
     */
    @Override
    public R openAccountApply(CoreOrganExpandInfo coreOrganExpandInfo) {
        try {
            CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
            coreOrganInfo = coreOrganInfoMapper.selectById(coreOrganExpandInfo.getOrganId());
            OpenAccountReqDto dto = buildOpenAccount(coreOrganInfo);
            if (null == coreOrganInfo) {
                return R.failed("未查询到商户记录！");
            }
//            R r = accountServiceFeign.openApply(dto);
            R r=openApplyManager.openAccountHandler(dto);
            log.info("开户申请请求，调用账户中心，回执：{}", JSONUtil.toJsonStr(dto));
            if (r.isFail()) {
                log.error("开户申请失败，原因：{}", JSONUtil.toJsonStr(dto));
                return R.failed(r.getMsg());
            } else {

                OpenAccountRespDto respDto = ConvertUtils.convertData(r.getData(), OpenAccountRespDto.class);
                if (StringUtils.equals(respDto.getResult(), "S") || StringUtils.equals(respDto.getResult(), "P")) {
                    coreOrganInfo.setAcctStatus(AcctOpenProcessEnum.OPEN_APPLY.getCode());
                    coreOrganInfoMapper.updateById(coreOrganInfo);
                    return R.ok("开户申请成功！");
                } else {
                    return R.failed(respDto.getResultMsg());
                }
            }
        } catch (Exception e) {
            log.error("开户申请，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    @Override
    public CoreOrganExpandInfo find(String organId, String paramName) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("organ_id", organId);
        queryWrapper.eq("param_name", paramName);
        return this.getOne(queryWrapper);
    }

	@Override
	public CoreOrganExpandInfo findOneNotDel(String organId, String paramName) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("organ_id", organId);
		queryWrapper.eq("param_name", paramName);
		queryWrapper.eq("deleted_flag","0");
		CoreOrganExpandInfo one = this.baseMapper.selectOne(queryWrapper);

		return one;
	}


	//影印件上传-组装数据
    public ImageFileCollectReqDto buildImageDto(PhotoCopyPo photoCopyPo, CoreOrganInfo coreOrganInfo) {
        log.info("开始组装影印件上传数据========================");
        //组装影印上传数据
        ImageFileCollectReqDto dto = new ImageFileCollectReqDto();
        BusinessInfo businessInfo = new BusinessInfo();

        RetailerInfo retailerInfo = new RetailerInfo();


        if (coreOrganInfo.getUserType().equals(ParamResolver.getStr("ENTERPRISE"))) {//企业
            //法人身份信息
            LegalPersonInfo legalPersonInfo = new LegalPersonInfo();
            //身份证人像
            PhotoCopyInfo idCardFace = photoCopyPo.getIdCardFace();
            legalPersonInfo.setCopy(idCardFace.getFileName());
            //身份证国徽
            PhotoCopyInfo idCardTna = photoCopyPo.getIdCardTna();
            legalPersonInfo.setNational(idCardTna.getFileName());

			// 获取法人信息
			CoreOrganExpandInfo legal = this.find(coreOrganInfo.getOrganId(), "LegalPerson");
			LegalPersonPo legalPersonPo = JSONUtil.toBean(JSONUtil.toJsonStr(legal.getParamValue()), LegalPersonPo.class);
            legalPersonInfo.setType(legalPersonPo.getLegalCredentialType());

            //开户证明
            PhotoCopyInfo approvalImage = photoCopyPo.getApprovalImage();
            dto.setOpenProveImageFileCopy(approvalImage.getFileName());
            //统一社会代码证
            PhotoCopyInfo unifiedSocialCreditImage = photoCopyPo.getUnifiedSocialCreditImage();
            businessInfo.setCopy(unifiedSocialCreditImage.getFileName());
            //经办人身份证
            QueryWrapper qwConsignee = new QueryWrapper();
            qwConsignee.eq("param_name", "ConsigneePhoto");
            qwConsignee.eq("organ_id", coreOrganInfo.getOrganId());
            CoreOrganExpandInfo ConsigneePhoto = this.getOne(qwConsignee);
            if (null != ConsigneePhoto) {
                String jsonString = JSONUtil.toJsonStr(ConsigneePhoto.getParamValue());
                PhotoCopyPo consigneePhoto = JSONUtil.toBean(jsonString, PhotoCopyPo.class);
                ConsigneePersonInfo consigneePersonInfo = new ConsigneePersonInfo();
                consigneePersonInfo.setCopy(consigneePhoto.getConsigneeFace().getFileName());
                consigneePersonInfo.setNational(consigneePhoto.getConsigneeTna().getFileName());
                dto.setConsigneePersonInfo(consigneePersonInfo);
            }
            dto.setBusinessInfo(businessInfo);
            dto.setLegalPersonInfo(legalPersonInfo);
        } else { //个人
            //经营者身份信息
            OperatorInfo operatorInfo = new OperatorInfo();

            // 查询经营者信息
			CoreOrganExpandInfo var1 = this.find(coreOrganInfo.getOrganId(), "RetailerCertInfo");
			RetailerCertPo retailerCertPo = JSONUtil.toBean(JSONUtil.toJsonStr(var1.getParamValue()), RetailerCertPo.class);
			// 设置经营者证件类型
			operatorInfo.setCredentialType(retailerCertPo.getManagerCredentialType());

			//身份证人像
            PhotoCopyInfo retaidCardFace = photoCopyPo.getRetailerIdCardFace();
            operatorInfo.setCopy(retaidCardFace.getFileName());
            //身份证国徽
            PhotoCopyInfo retaIdCardTna = photoCopyPo.getRetailerIdCardTna();
            operatorInfo.setNational(retaIdCardTna.getFileName());
            //营业执照
            PhotoCopyInfo retailerLicenseImg = photoCopyPo.getRetailerLicenseImg();
            retailerInfo.setCopy(retailerLicenseImg.getFileName());
            dto.setRetailerInfo(retailerInfo);
            dto.setOperatorInfo(operatorInfo);
        }


        dto.setAcctType(coreOrganInfo.getUserType());
        //获取通道信息
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.last("limit 1");
        queryWrapper.orderByAsc("GALLERY_ID");
        CoreAcqGalleryInfo coreAcqGalleryInfo = coreAcqGalleryInfoMapper.selectOne(queryWrapper);
        log.info("获取默认通道信息========================{}", JSONUtil.toJsonStr(coreAcqGalleryInfo));
        dto.setBlngSrcId(coreOrganInfo.getOrganId());
        dto.setBlngSrcTp(coreOrganInfo.getType());
        dto.setBlngSrcName(coreOrganInfo.getName());
        dto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
        log.info("影印件上传数据组装完成========================");
        return dto;
    }


    //绑卡----组装数据
    public BindBankCardReqDto buildBankCard(CoreOrganExpandInfo coreOrganExpandInfo, CoreOrganInfo coreOrganInfo) {
        BindBankCardReqDto dto = new BindBankCardReqDto();
        log.info("获取默认通道信息========================");
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.last("limit 1");
        queryWrapper.orderByAsc("GALLERY_ID");
        CoreAcqGalleryInfo coreAcqGalleryInfo = coreAcqGalleryInfoMapper.selectOne(queryWrapper);
        log.info("默认通道信息，{}", JSONUtil.toJsonStr(coreAcqGalleryInfo));

        CoreOrganExpandInfo info = new CoreOrganExpandInfo();
        QueryWrapper queryWrapperBank = new QueryWrapper();
        queryWrapperBank.eq("organ_id", coreOrganExpandInfo.getOrganId());
        queryWrapperBank.eq("param_name", ParamResolver.getStr("BANK_ACCOUNT"));
        CoreOrganExpandInfo bank = this.baseMapper.selectOne(queryWrapperBank);
        BankCardPo bankCardPo = JSONUtil.toBean(JSONUtil.toJsonStr(bank.getParamValue()), BankCardPo.class);
        log.info("银行卡信息，{}", JSONUtil.toJsonStr(bankCardPo));

        //查询身份信息 企业/个体
        QueryWrapper queryWrapperIDCard = new QueryWrapper();
        if (coreOrganInfo.getUserType().equals(ParamResolver.getStr("ENTERPRISE"))) {//企业
            queryWrapperIDCard.eq("organ_id", coreOrganInfo.getOrganId());
            queryWrapperIDCard.eq("param_name", "LegalPerson");
            CoreOrganExpandInfo info1 = this.baseMapper.selectOne(queryWrapperIDCard);
            log.info("证件信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(info1.getParamValue())));
            LegalPersonPo legalPersonPo = JSONUtil.toBean(JSONUtil.toJsonStr(info1.getParamValue()), LegalPersonPo.class);
            dto.setCredentialType(legalPersonPo.getLegalCredentialType());
            dto.setCredentialNumber(legalPersonPo.getLegalCredentialNumber());
        } else { //个体

            queryWrapperIDCard.eq("organ_id", coreOrganInfo.getOrganId());
            queryWrapperIDCard.eq("param_name", "RetailerCertInfo");
            CoreOrganExpandInfo info2 = this.baseMapper.selectOne(queryWrapperIDCard);
            log.info("证件信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(info2.getParamValue())));
            RetailerCertPo retailerCertPo = JSONUtil.toBean(JSONUtil.toJsonStr(info2.getParamValue()), RetailerCertPo.class);

            dto.setCredentialType(retailerCertPo.getManagerCredentialType());
            dto.setCredentialNumber(retailerCertPo.getManagerCredentialNumber());
        }
        dto.setBlngSrcId(coreOrganInfo.getOrganId());
        dto.setBlngSrcTp(coreOrganInfo.getType());
        dto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
        dto.setBlngSrcName(coreOrganInfo.getName());

        dto.setAcctType(coreOrganInfo.getUserType());

        //银行账户信息
        BindBankCardInfo bindBankCardInfo = new BindBankCardInfo();

        bindBankCardInfo.setBankCode(bankCardPo.getBankID());
        bindBankCardInfo.setBankName(bankCardPo.getBankName());
        bindBankCardInfo.setBankPhoneNumber(bankCardPo.getBankPhoneNumber());
        bindBankCardInfo.setBankBranchName(bankCardPo.getBranchName());
//		bindBankCardInfo.setBankBranchCode(bankCardPo.getCnapsCode());
        bindBankCardInfo.setBankAcctNo(bankCardPo.getBankAccountNumber());
        bindBankCardInfo.setCity(bankCardPo.getBankCity());
        bindBankCardInfo.setProvince(bankCardPo.getBankProvince());
        bindBankCardInfo.setName(bankCardPo.getBankAccountName());
        dto.setBindBankCardInfo(bindBankCardInfo);
//		dto.setOperationFlag(bankCardPo.getOperationFlag());
        log.info("绑卡提交数据组装完成========================");
        return dto;
    }

    /**
     * 绑卡确认-----数据组装
     *
     * @param coreOrganInfo
     * @param bindConfirmDto
     * @return
     */
    public BindBankCardConfirmReqDto buildConfirmBank(CoreOrganInfo coreOrganInfo, BindConfirmDto
            bindConfirmDto) {
        log.info("绑卡确认========================数据组装开始");
        BindBankCardConfirmReqDto dto = new BindBankCardConfirmReqDto();

        dto.setBlngSrcTp(coreOrganInfo.getType());
        dto.setBlngSrcId(coreOrganInfo.getOrganId());
        dto.setBlngSrcName(coreOrganInfo.getName());
        dto.setAcctType(coreOrganInfo.getUserType());
        // 判断绑卡用户类型
        if (StringUtils.equals(coreOrganInfo.getUserType(), "00")) {
            // 小额打款
            dto.setVerifyAmount(bindConfirmDto.getAmount());
        } else if (StringUtils.equals(coreOrganInfo.getUserType(), "01")) {
            // 短信验证
            dto.setSmsCode(bindConfirmDto.getSMSCode());
        }

        log.info("获取默认通道信息========================");
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.last("limit 1");
        queryWrapper.orderByAsc("GALLERY_ID");
        CoreAcqGalleryInfo coreAcqGalleryInfo = coreAcqGalleryInfoMapper.selectOne(queryWrapper);
        log.info("默认通道信息，{}", JSONUtil.toJsonStr(coreAcqGalleryInfo));
        dto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
        log.info("绑卡确认========================数据组装完成");
        return dto;
    }


    public OpenAccountReqDto buildOpenAccount(CoreOrganInfo coreOrganInfo) {
        log.info("开户申请========================数据组装开始");
        OpenAccountReqDto dto = new OpenAccountReqDto();
        log.info("获取默认通道信息========================");
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.last("limit 1");
        queryWrapper.orderByAsc("GALLERY_ID");
        CoreAcqGalleryInfo coreAcqGalleryInfo = coreAcqGalleryInfoMapper.selectOne(queryWrapper);
        log.info("默认通道信息，{}", JSONUtil.toJsonStr(coreAcqGalleryInfo));
        dto.setBlngSrcId(coreOrganInfo.getOrganId());
        dto.setBlngSrcTp(coreOrganInfo.getType());
        dto.setBlngSrcName(coreOrganInfo.getName());
        dto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
        dto.setReqApplyId(sequence.nextNo());
        if (StringUtils.equals(coreOrganInfo.getUserType(), "00")) {
            // 企业开户
            dto.setAcctType(coreOrganInfo.getUserType());
            // 企业信息域 CorporationInfo
            QueryWrapper corporationQW = new QueryWrapper<>();
            corporationQW.eq("organ_id", coreOrganInfo.getOrganId());
            corporationQW.eq("param_name", "CorporationInfo");
            CoreOrganExpandInfo infoCorporation = this.baseMapper.selectOne(corporationQW);
            log.info("企业信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(infoCorporation.getParamValue())));
            CorporationInfo corporationInfo = JSONUtil.toBean(JSONUtil.toJsonStr(infoCorporation.getParamValue()), CorporationInfo.class);
            dto.setCorporationInfo(corporationInfo);
            // 营业执照信息域 BusinessInfo
            BusinessInfo businessInfo = new BusinessInfo();
            CorporationPo corporationPo = JSONUtil.toBean(JSONUtil.toJsonStr(infoCorporation.getParamValue()), CorporationPo.class);
            businessInfo.setNumber(coreOrganInfo.getUniqueId());
//			businessInfo.setIssDate(corporationPo.getAllLicenceIssDate());
            businessInfo.setExpiryDate(corporationPo.getAllLicenceExpiryDate());
            // 法人信息域 LegalPersonInfo
            QueryWrapper corporationLP = new QueryWrapper<>();
            corporationLP.eq("organ_id", coreOrganInfo.getOrganId());
            corporationLP.eq("param_name", "LegalPerson");
            CoreOrganExpandInfo infoLegalPerson = this.baseMapper.selectOne(corporationLP);
            LegalPersonPo legalPersonPo = JSONUtil.toBean(JSONUtil.toJsonStr(infoLegalPerson.getParamValue()), LegalPersonPo.class);
            log.info("法人信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(legalPersonPo)));
            LegalPersonInfo legalPersonInfo = new LegalPersonInfo();
            legalPersonInfo.setName(legalPersonPo.getLegalPersonName());
            legalPersonInfo.setNumber(legalPersonPo.getLegalCredentialNumber());
            legalPersonInfo.setType(legalPersonPo.getLegalCredentialType());
            legalPersonInfo.setIssDate(legalPersonPo.getLegalPersonIssDate());
            legalPersonInfo.setExpiryDate(legalPersonPo.getLegalPersonExpiryDate());
            legalPersonInfo.setContactNumber(legalPersonPo.getLegalPersonContactNumber());
            legalPersonInfo.setEmail(legalPersonPo.getLegalPersonEmail());
            //经办人信息域 ConsigneePersonInfo
            QueryWrapper corporationConsP = new QueryWrapper<>();
            corporationConsP.eq("organ_id", coreOrganInfo.getOrganId());
            corporationConsP.eq("param_name", "Consignee");
            CoreOrganExpandInfo infoConsignee = this.baseMapper.selectOne(corporationConsP);
            if (null != infoConsignee) {
                ConsigneePo consigneePo = JSONUtil.toBean(JSONUtil.toJsonStr(infoConsignee.getParamValue()), ConsigneePo.class);
                log.info("经办人信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(consigneePo)));
                ConsigneePersonInfo consigneePersonInfo = new ConsigneePersonInfo();
                consigneePersonInfo.setName(consigneePo.getConsigneeName());
                consigneePersonInfo.setType(consigneePo.getConsigneeCredentialType());
                consigneePersonInfo.setNumber(consigneePo.getConsigneeCredentialNumber());
                consigneePersonInfo.setIssDate(consigneePo.getConsigneeIssDate());
                consigneePersonInfo.setExpiryDate(consigneePo.getConsigneeExpiryDate());
                consigneePersonInfo.setContactNumber(consigneePo.getConsigneeContactNumber());
                dto.setConsigneePersonInfo(consigneePersonInfo);
            }

            dto.setBusinessInfo(businessInfo);
            dto.setLegalPersonInfo(legalPersonInfo);


        } else {
            // 个体工商户开户
            dto.setAcctType(coreOrganInfo.getUserType());
            // 经营者信息域 OperatorInfo
            QueryWrapper corporationRetailer = new QueryWrapper<>();
            corporationRetailer.eq("organ_id", coreOrganInfo.getOrganId());
            corporationRetailer.eq("param_name", "RetailerCertInfo");
            CoreOrganExpandInfo infoRetailerInfo = this.baseMapper.selectOne(corporationRetailer);
            RetailerCertPo retailerCertPo = JSONUtil.toBean(JSONUtil.toJsonStr(infoRetailerInfo.getParamValue()), RetailerCertPo.class);
            log.info("个体经营者信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(infoRetailerInfo)));
            OperatorInfo operatorInfo = new OperatorInfo();
            operatorInfo.setName(retailerCertPo.getManagerName());
            operatorInfo.setContactNumber(retailerCertPo.getManagerContactNumber());
            operatorInfo.setCredentialAddress(retailerCertPo.getManagerCredentialAddress());
            operatorInfo.setCredentialNumber(retailerCertPo.getManagerCredentialNumber());
            operatorInfo.setCredentialType(retailerCertPo.getManagerCredentialType());
            operatorInfo.setEmail(retailerCertPo.getManagerEmail());
            operatorInfo.setExpiryDate(retailerCertPo.getManagerExpiryDate());
            operatorInfo.setIssDate(retailerCertPo.getManagerIssDate());
            operatorInfo.setOccupation(retailerCertPo.getManagerOccupation());
            // 个体工商信息域 RetailerInfo
            QueryWrapper corporationBus = new QueryWrapper<>();
            corporationBus.eq("organ_id", coreOrganInfo.getOrganId());
            corporationBus.eq("param_name", "RetailerBussInfo");
            CoreOrganExpandInfo infoBus = this.baseMapper.selectOne(corporationBus);
            RetailerBussPo retailerBussPo = JSONUtil.toBean(JSONUtil.toJsonStr(infoBus.getParamValue()), RetailerBussPo.class);
            log.info("个体工商信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(retailerBussPo)));
            RetailerInfo retailerInfo = new RetailerInfo();
            retailerInfo.setRetailerRegNumber(retailerBussPo.getRetailerRegNumber());
            retailerInfo.setRetailerName(retailerBussPo.getRetailerName());
            retailerInfo.setRetailerLicenseIssDate(retailerBussPo.getRetailerLicenseIssDate());
            retailerInfo.setRetailerLicenseExpiryDate(retailerBussPo.getRetailerLicenseExpiryDate());
            retailerInfo.setRetailerAddress(retailerBussPo.getRetailerAddress());
            retailerInfo.setRetailerProvince(retailerBussPo.getRetailerProvince());
            retailerInfo.setRetailerDistrict(retailerBussPo.getRetailerDistrict());
            retailerInfo.setRetailerBusinessScope(retailerBussPo.getRetailerBusinessScope());

            dto.setRetailerInfo(retailerInfo);
            dto.setOperatorInfo(operatorInfo);

        }
        log.info("开户申请========================数据组装完成");
        return dto;
    }


}