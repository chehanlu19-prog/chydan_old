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
import com.sunyard.woopay.data.entity.CapitalLogGallery;

/**
 * 提现充值通道流水表
 *
 * @author hwx
 * @date 2022-08-31 14:08:21
 */
public interface CapitalLogGalleryService extends IService<CapitalLogGallery> {

	boolean saveInfo(CapitalLogGallery capitalLogGallery);

	boolean updateByOrderInfo(CapitalLogGallery capitalLogGallery);

	boolean updateGalleryStatus(CapitalLogGallery capitalLogGallery, String trxStatus);

}
