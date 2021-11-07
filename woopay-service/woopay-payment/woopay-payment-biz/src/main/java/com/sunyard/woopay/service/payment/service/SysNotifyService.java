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

package com.sunyard.woopay.service.payment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.payment.entity.SysNotify;

/**
 * 
 *
 * @author pigx code generator
 * @date 2021-04-27 15:47:38
 */
public interface SysNotifyService extends IService<SysNotify> {
    Page<SysNotify> pageList(Page page,SysNotify sysNotify);

    Boolean saveInfo(SysNotify entity);

    Boolean updateInfo(SysNotify entity);

    Boolean findOne(String bizSysId,String notifyType);


}
