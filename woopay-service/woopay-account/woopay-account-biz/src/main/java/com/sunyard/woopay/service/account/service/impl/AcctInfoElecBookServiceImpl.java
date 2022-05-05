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
package com.sunyard.woopay.service.account.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Service
public class AcctInfoElecBookServiceImpl extends ServiceImpl<AcctInfoElecBookMapper, AcctInfoElecBook> implements AcctInfoElecBookService {

    @Autowired
    private AcctInfoElecBookMapper acctInfoElecBookMapper;

    @Override
    public List<AcctInfoElecBook> findAll(String acctNo, String bookType) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("acct_no", acctNo);
        if (StringUtils.isNotEmpty(bookType)) {
            queryWrapper.eq("book_type", bookType);
        }
        return super.list(queryWrapper);
    }

    @Override
    public Boolean insert(AcctInfoElecBook acctInfoElecBook) {
        acctInfoElecBook.setTotalAmt(BigDecimal.ZERO);
        acctInfoElecBook.setFreezeAmt(BigDecimal.ZERO);
        acctInfoElecBook.setUsableAmt(BigDecimal.ZERO);
        acctInfoElecBook.setStatus("00");
        acctInfoElecBook.setCurrency("CNY");
		acctInfoElecBook.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        LocalDateTime currentTime = LocalDateTime.now();
        acctInfoElecBook.setCreatedTime(currentTime);
        acctInfoElecBook.setUpdatedTime(currentTime);
        return super.save(acctInfoElecBook);
    }

    @Override
    public ElecBookPo queryElecBook(String acctNo, String bookType) {
        return acctInfoElecBookMapper.queryElecBook(acctNo, bookType);
    }

	@Override
	public R deleteInfo(String bookNo) {
		AcctInfoElecBook acctInfoElecBook=new AcctInfoElecBook();
		acctInfoElecBook=baseMapper.selectById(bookNo);

		if(acctInfoElecBook.getTotalAmt().compareTo(BigDecimal.ZERO)==1||
				acctInfoElecBook.getUsableAmt().compareTo(BigDecimal.ZERO)==1||
				acctInfoElecBook.getFreezeAmt().compareTo(BigDecimal.ZERO)==1||
				acctInfoElecBook.getPendAmt().compareTo(BigDecimal.ZERO)==1){
			return R.failed("删除失败!账簿内有余额");
		}
		acctInfoElecBook.setBookNo(bookNo);
		acctInfoElecBook.setDeletedFlag("1");
		if(SqlHelper.retBool(baseMapper.updateById(acctInfoElecBook))){
			return R.ok(true);
		}else{
			return R.failed("删除失败");
		}

	}

	@Override
	public R updateinfo(AcctInfoElecBook acctInfoElecBook) {
		acctInfoElecBook.setUpdatedTime(LocalDateTime.now());
		if(SqlHelper.retBool(baseMapper.updateById(acctInfoElecBook))){
			return R.ok(true);
		}else{
			return R.failed(false,"修改失败");
		}

	}

	@Override
	@Transactional
	public Boolean quotaChangeByElecFreeze(String bookNo, BigDecimal changeAmount) {
		return SqlHelper.retBool(baseMapper.quotaChangeByElecFreeze(bookNo,changeAmount));
	}

	@Override
	@Transactional
	public Boolean releaseAmount(String bookNo, BigDecimal changeAmount) {
		return SqlHelper.retBool(baseMapper.releaseChangeByElecFreeze(bookNo,changeAmount));
	}

	@Override
	public AcctInfoElecBook findOne(String bookNo) {
    	QueryWrapper queryWrapper = new QueryWrapper();
    	queryWrapper.eq("book_no", bookNo);
		return super.getOne(queryWrapper);
	}

	@Override
	public CollectionPo countRefundAmt(String acctNo) {
		return baseMapper.countRefundAmt(acctNo);
	}
}
