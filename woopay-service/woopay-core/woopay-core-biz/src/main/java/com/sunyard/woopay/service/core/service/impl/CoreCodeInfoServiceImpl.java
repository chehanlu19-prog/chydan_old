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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.StaticCodeFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.StaticCodeStatus;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreCodeBindInfo;
import com.sunyard.woopay.data.entity.CoreCodeInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.entity.SysFile;
import com.sunyard.woopay.data.mapper.CoreCodeInfoMapper;
import com.sunyard.woopay.data.po.StaticCodeFilePathQueryDto;
import com.sunyard.woopay.data.po.StoreStaticCodeDto;
import com.sunyard.woopay.service.core.service.CoreCodeBindInfoService;
import com.sunyard.woopay.service.core.service.CoreCodeInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import com.sunyard.woopay.service.core.service.SysFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateQrCode;
import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateStaticCode;

/**
 * 静态码信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:22
 */
@Service
@Slf4j
public class CoreCodeInfoServiceImpl extends ServiceImpl<CoreCodeInfoMapper, CoreCodeInfo> implements CoreCodeInfoService {


	@Autowired
	private OssService ossService;

	@Autowired
	private OssProperties ossProperties;

	@Autowired
	private SysFileService sysFileService;

	@Autowired
	private CoreCodeInfoMapper coreCodeInfoMapper;

	@Autowired
	private CoreStoreInfoService coreStoreInfoService;

	@Autowired
	private CoreCodeBindInfoService coreCodeBindInfoService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	/**
	 * 静态二维码链接
	 */
	@Value("${staticCode.url}")
	private String staticCodeUrl;

	/**
	 * 静态二维码本地服务器临时存放目录
	 */
	@Value("${staticCode.tempDir}")
	private String staticCodeTempDir;

	/**
	 * 根据条件查询所有静态二维码信息
	 * @param organId
	 * @param storeId
	 * @return
	 */
	@Override
	public List<StoreStaticCodeDto> queryAllStaticCodeInfoByCondition(String organId, String storeId) {
		List<StoreStaticCodeDto> coreCodeInfoList = coreCodeInfoMapper.querAllStaticCodeInfoByCondition(organId, storeId);
		return coreCodeInfoList;
	}

	@Override
	@Transactional
	public int saveStaticCodeInfo(CoreCodeInfo coreCodeInfo) {
		return baseMapper.insert(coreCodeInfo);
	}

	@Override
	public StaticCodeFilePathQueryDto queryStaticCodeFile(String storeId) {
		return coreCodeInfoMapper.queryStaticCodeFile(storeId);
	}

	@Transactional(rollbackFor = Exception.class)
	public void generateStaticCodePicAndSave(WoopayUser woopayUser, String temBgPicSavePath, CoreStoreInfo coreStoreInfo){

		// 1.新增数据记录到静态码数据表
		String codeId = sequence.nextNo();
		CoreCodeInfo coreCodeInfo = new CoreCodeInfo();
		// 静态码主键ID
		String staticCodePrimaryId = sequence.nextNo();
		coreCodeInfo.setId(staticCodePrimaryId);
		coreCodeInfo.setCodeId(codeId);

		coreCodeInfo.setStatus(StaticCodeStatus.OPEN.getCode());
		coreCodeInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
		coreCodeInfo.setCreatedTime(LocalDateTime.now());
		coreCodeInfo.setUpdatedTime(LocalDateTime.now());
		baseMapper.insert(coreCodeInfo);

		// 2.静态码绑定门店
		CoreCodeBindInfo coreCodeBindInfo = new CoreCodeBindInfo();
		coreCodeBindInfo.setCodeId(staticCodePrimaryId);
		coreCodeBindInfo.setStoreId(coreStoreInfo.getId());
		coreCodeBindInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
		LocalDateTime localDateTime = LocalDateTime.now();
		coreCodeBindInfo.setCreatedTime(localDateTime);
		coreCodeBindInfo.setUpdatedTime(localDateTime);
		coreCodeBindInfoService.getBaseMapper().insert(coreCodeBindInfo);

		// 3.静态码图片上传文件服务器
		staticCodeUrl = staticCodeUrl + "&code=" + codeId;
		// 3.1 生成二维码
		BufferedImage qrCode = generateQrCode(staticCodeUrl, 300, 300, 0);
		String staticFileName = coreStoreInfo.getStoreName() + LocalDateTime.now().format
				(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
		String staticCodeTempFilePath = staticCodeTempDir + File.separator + staticFileName;

		// 3.2 背景图片嵌入二维码
		generateStaticCode(qrCode, temBgPicSavePath, coreStoreInfo.getStoreName(), staticCodeTempFilePath);
		File tempFile = new File(staticCodeTempFilePath);
		boolean upload = ossService.upload(staticFileName, tempFile);
		if (!upload) {
			log.info("上传文件服务器失败！文件名: {}", staticFileName);
		} else {
			log.info("上传文件服务器成功！文件名：{}", staticFileName);
		}
		tempFile.delete();
		// 4.文件上传后落库
		SysFile sysFile = new SysFile();
		sysFile.setId(Long.valueOf(staticCodePrimaryId));
		sysFile.setFileName(staticFileName);
		sysFile.setBucketName(ossProperties.getBucketName());
		sysFile.setOriginal(staticFileName);
		sysFile.setType("png");
		sysFile.setFileSize(tempFile.length());
		sysFile.setCreateUser(woopayUser.getUsername());
		sysFile.setCreateTime(LocalDateTime.now());
		sysFile.setDelFlag(Integer.valueOf(DeletedFlagEnum.DEFAULT.getCode()));
		sysFileService.getBaseMapper().insert(sysFile);

		// 5.更新二维码信息，加入二维码链接和文件名
		coreCodeInfo.setCodeImg(staticFileName);
		coreCodeInfo.setCodeLink(staticFileName);
		baseMapper.updateById(coreCodeInfo);

		// 6.更新门店二维码生成状态
		coreStoreInfo.setStaticCodeFlag(StaticCodeFlagEnum.GENERATED.getFlag());
		coreStoreInfoService.getBaseMapper().updateById(coreStoreInfo);
	}
}
