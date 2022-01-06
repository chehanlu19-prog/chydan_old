package com.sunyard.woopay.service.recon.service;

import com.sunyard.woopay.data.entity.CoreOrganInfo;

/**
 * 对账
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
public interface ReconService {

    /**
     * 对账文件
     * @param coreOrganInfo
     * @param reconDate
     */
    void execute(CoreOrganInfo coreOrganInfo, String galleryId, String reconDate);
}
