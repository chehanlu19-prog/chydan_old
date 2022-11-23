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

package com.sunyard.woopay.service.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.service.core.dto.req.BindConfirmDto;

import java.util.Map;

/**
 * 机构扩展信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:43
 */
public interface CoreOrganExpandInfoService extends IService<CoreOrganExpandInfo> {

    /**
     * 新增
     *
     * @param coreOrganExpandInfo
     * @return
     */
    R saveInfo(CoreOrganExpandInfo coreOrganExpandInfo);

    /**
     * 获取开户弹窗数据
     *
     * @param organId
     * @return
     */
    Map<String, Object> getOpenWindowData(String organId);

    /**
     * 影印件采集
     *
     * @param coreOrganExpandInfo
     * @return
     */
    R uploadImage(CoreOrganExpandInfo coreOrganExpandInfo, String isRetryUpload);

    /**
     * 绑卡
     *
     * @param coreOrganExpandInfo
     * @return
     */
    R bindBankCard(CoreOrganExpandInfo coreOrganExpandInfo);


    /**
     * 绑卡确认
     *
     * @param bindConfirmDto
     * @return
     */
    R bindCardConfirm(BindConfirmDto bindConfirmDto);

    /**
     * 开户申请
     *
     * @return
     */
    R openAccountApply(CoreOrganExpandInfo coreOrganExpandInfo);

    CoreOrganExpandInfo find(String organId, String paramName);

	/**
	 * 扩展表根据条件和逻辑未删除查询
	 * @param organId
	 * @param paramName
	 * @return
	 */
	CoreOrganExpandInfo findOneNotDel(String organId, String paramName);


}
