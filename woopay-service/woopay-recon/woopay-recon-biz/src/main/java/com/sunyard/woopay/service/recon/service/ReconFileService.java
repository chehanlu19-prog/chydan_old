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

package com.sunyard.woopay.service.recon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.ReconFile;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;

/**
 * 对账文件表
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
public interface ReconFileService extends IService<ReconFile> {

    /**
     * 读取文件
     * @param bucket 桶名称
     * @param fileName 文件名称
     * @param response 输出流
     */
    void getFile(String bucket, String fileName, HttpServletResponse response);

    /**
     * 保存对账文件记录
     * @param coreOrganInfo
     * @param galleryId
     * @param reconDate
     * @param fileName
     * @param bucketName
     */
    void saveOrUpdateReconLog(CoreOrganInfo coreOrganInfo, String galleryId, String reconDate, String trxScences, String fileName, String bucketName);


	/**
	 * 获取文件外链
	 * @param bucketName bucket名称
	 * @param objectName 文件名称
	 * @param expires 过期时间
	 * @param calender 时间单位 例如：Calendar.SECOND 秒
	 * @return url
	 */
    String getFileUrl(String bucketName, String objectName, Integer expires,Integer calender);

}
