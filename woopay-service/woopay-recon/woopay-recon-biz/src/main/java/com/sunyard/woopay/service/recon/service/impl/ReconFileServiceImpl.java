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
package com.sunyard.woopay.service.recon.service.impl;

import cn.hutool.core.io.IoUtil;
import com.amazonaws.services.s3.model.S3Object;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.ReconFileEnum;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.ReconFile;
import com.sunyard.woopay.data.mapper.ReconFileMapper;
import com.sunyard.woopay.service.recon.service.ReconFileService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;

/**
 * 对账文件表
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
@Slf4j
@Service
@AllArgsConstructor
public class ReconFileServiceImpl extends ServiceImpl<ReconFileMapper, ReconFile> implements ReconFileService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    private final OssProperties ossProperties;

    private final OssTemplate minioTemplate;

    /**
     * 读取文件
     * @param bucket
     * @param fileName
     * @param response
     */
    @Override
    public void getFile(String bucket, String fileName, HttpServletResponse response) {
        try (S3Object s3Object = minioTemplate.getObject(bucket, fileName)) {
            response.setContentType("application/octet-stream; charset=UTF-8");
            IoUtil.copy(s3Object.getObjectContent(), response.getOutputStream());
        }
        catch (Exception e) {
            log.error("文件读取异常: {}", e.getLocalizedMessage());
        }
    }

    /**
     * 保存对账文件记录
     * @param coreOrganInfo
     * @param galleryId
     * @param reconDate
     * @param fileName
     * @param bucketName
     */
    @Override
    public void saveOrUpdateReconLog(CoreOrganInfo coreOrganInfo, String galleryId, String reconDate, String trxScences, String fileName, String bucketName) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("RECON_DATE", reconDate);
        queryWrapper.eq("BLNG_SRC_ID", coreOrganInfo.getOrganId());
        queryWrapper.eq("BLNG_SRC_TP", coreOrganInfo.getType());
        queryWrapper.eq("GALLERY_ID", galleryId);
        queryWrapper.eq("DELETED_FLAG", "0");
        ReconFile reconFile = baseMapper.selectOne(queryWrapper);
        if(null != reconFile){
            reconFile.setDeletedFlag("1");
            baseMapper.updateById(reconFile);
        }
        reconFile = new ReconFile();
        reconFile.setId(sequence.nextNo());
        reconFile.setBlngSrcId(coreOrganInfo.getOrganId());
        reconFile.setBlngSrcName(coreOrganInfo.getName());
        reconFile.setBlngSrcTp(coreOrganInfo.getType());
        reconFile.setGalleryId(galleryId);
        reconFile.setFileName(fileName);
        reconFile.setBucketName(bucketName);
        reconFile.setReconDate(reconDate);
        reconFile.setTrxScences(trxScences);
        reconFile.setDeletedFlag("0");
        reconFile.setCreatedTime(LocalDateTime.now());
        reconFile.setUpdatedTime(LocalDateTime.now());
        baseMapper.insert(reconFile);
    }


	/**
	 * 获取文件外链
	 * @param bucketName bucket名称
	 * @param objectName 文件名称
	 * @param expires 过期时间
	 * @param calender 时间单位 例如：Calendar.SECOND 秒
	 * @return url
	 */
	@Override
	public String getFileUrl(String bucketName, String objectName, Integer expires, Integer calender) {
		return minioTemplate.getFileURL(bucketName,objectName,expires,calender);
	}
}
