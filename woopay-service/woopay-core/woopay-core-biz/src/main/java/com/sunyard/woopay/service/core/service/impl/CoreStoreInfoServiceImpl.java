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

import cn.hutool.core.collection.CollUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.metadata.BaseRowModel;
import com.alibaba.excel.write.builder.ExcelWriterSheetBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.excel.vo.ErrorMessage;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreCodeBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.mapper.CoreCodeBindInfoMapper;
import com.sunyard.woopay.data.mapper.CoreCodeInfoMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.CoreStoreInfoMapper;
import com.sunyard.woopay.service.core.entity.StoreExcelErrorVo;
import com.sunyard.woopay.service.core.entity.StoreExcelVo;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

import static com.sunyard.woopay.common.core.util.DateUtils.getDateTime;

/**
 * 门店信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@Service
@Slf4j
public class CoreStoreInfoServiceImpl extends ServiceImpl<CoreStoreInfoMapper, CoreStoreInfo> implements CoreStoreInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CoreCodeBindInfoMapper coreCodeBindInfoMapper;

	@Autowired
	private  CoreCodeInfoMapper coreCodeInfoMapper;

	@Autowired
	private  CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private OssService ossService;

	@Override
	public Page<CoreStoreInfo> pageInfo(Page page,CoreStoreInfo coreStoreInfo) {
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq(coreStoreInfo.getOrganId()!=null,"organ_id",coreStoreInfo.getOrganId()).
				eq(coreStoreInfo.getStoreId()!=null,"store_id",coreStoreInfo.getStoreId()).
				likeLeft(coreStoreInfo.getStoreName()!=null,"store_name",coreStoreInfo.getStoreName()).orderByAsc("id");
		queryWrapper.eq("DELETED_FLAG","0");
		return baseMapper.selectPage(page,queryWrapper);
	}

	@Override
	public R<String> saveInfo(CoreStoreInfo coreStoreInfo) {
		//首先判断商户是否正常
		QueryWrapper<CoreOrganInfo> queryWrapperOrgan=new QueryWrapper<>();
		queryWrapperOrgan.eq("organ_id",coreStoreInfo.getOrganId());
		queryWrapperOrgan.eq("deleted_flag","0");
		queryWrapperOrgan.eq("status","00");
		CoreOrganInfo coreOrganInfo=coreOrganInfoMapper.selectOne(queryWrapperOrgan);
		if(coreOrganInfo==null){
			return R.failed("新增失败！商户异常，请检查商户");
		}
		//去重复，一个商户下门店编号不允许重复
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq("organ_id",coreStoreInfo.getOrganId());
		queryWrapper.eq("store_id",coreStoreInfo.getStoreId());
		CoreStoreInfo result=baseMapper.selectOne(queryWrapper);
		if (result!=null){
			return R.failed("新增失败！编号【{"+coreStoreInfo.getStoreId()+"}】商户门店已创建！",coreStoreInfo.getStoreId());
		}
		coreStoreInfo.setStoreId(sequence.nextNo());
		coreStoreInfo.setCreatedTime(LocalDateTime.now());
		coreStoreInfo.setUpdatedTime(LocalDateTime.now());
		coreStoreInfo.setDeletedFlag("0");
		coreStoreInfo.setStatus("00");
		if (!this.save(coreStoreInfo)){
			return R.failed("门店创建失败！");
		}
		return R.ok("门店创建成功！");
	}

	@Override
	public R<String> updateInfo(CoreStoreInfo coreStoreInfo) {
		//去重复，一个商户下门店编号不允许重复
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq("organ_id",coreStoreInfo.getOrganId());
		queryWrapper.eq("store_id",coreStoreInfo.getStoreId());
		CoreStoreInfo result=baseMapper.selectOne(queryWrapper);
		if (result!=null&&!result.getId().equals(coreStoreInfo.getId())){
			return R.failed("修改失败！编号【{"+coreStoreInfo.getStoreId()+"}】商户门店已创建！");
		}
		coreStoreInfo.setUpdatedTime(LocalDateTime.now());
		if (!this.updateById(coreStoreInfo)){
			return R.failed("门店信息修改失败！");
		}
		return R.ok("门店信息修改成功！");
	}

	@Override
	public R<String> deleteInfo(String id) {
		CoreStoreInfo coreStoreInfo=this.getById(id);
		coreStoreInfo.setDeletedFlag("1");
		if (!this.updateById(coreStoreInfo)){
			R.failed("门店信息删除失败！");
		}
		//2、查找静态码绑定记录、静态码数据，同步删除。（伪删除）
		log.info("查找静态码绑定记录、静态码数据，同步删除。（伪删除）");
		QueryWrapper<CoreCodeBindInfo> queryWrapperBind=new QueryWrapper<>();
		queryWrapperBind.eq("DELETED_FLAG", "0");
		queryWrapperBind.eq("STORE_ID",coreStoreInfo.getStoreId());
		CoreCodeBindInfo resultBind=coreCodeBindInfoMapper.selectOne(queryWrapperBind);
		coreCodeBindInfoMapper.updateDel(resultBind);
		coreCodeInfoMapper.updateDel(resultBind.getCodeId());
		return R.ok("门店信息删除成功！");
	}

	@Override
	@Async
	public R importStore(List<StoreExcelVo> storeVOList, BindingResult bindingResult) {
		WoopayUser woopayUser= SecurityUtils.getUser();
		QueryWrapper<CoreOrganInfo> queryWrapperOrgan=new QueryWrapper<>();
		queryWrapperOrgan.eq("organ_id",woopayUser.getOrganId());
		queryWrapperOrgan.eq("deleted_flag","0");
		queryWrapperOrgan.eq("status","00");
		CoreOrganInfo coreOrganInfo=coreOrganInfoMapper.selectOne(queryWrapperOrgan);
		if(coreOrganInfo==null){
			return R.failed("新增失败！商户异常，请检查商户");
		}
		// 通用校验获取失败的数据
		List<ErrorMessage> errorMessageList = (List<ErrorMessage>) bindingResult.getTarget();

		// 个性化校验逻辑
		List<StoreExcelErrorVo> storeFailList=new ArrayList<>();

		// 执行数据插入操作 组装 UserDto
		for (int i = 0; i < storeVOList.size(); i++) {
			StoreExcelVo excel = storeVOList.get(i);
			Set<String> errorMsg = new HashSet<>();
			// 校验门店是否已存在
			QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
			queryWrapper.eq("organ_id",woopayUser.getOrganId());
			queryWrapper.eq("store_id",excel.getStoreId());
			CoreStoreInfo result=baseMapper.selectOne(queryWrapper);
			if (result!=null){
				errorMsg.add(String.format("门店编号已存在"));
			}
			// 数据合法情况
			if (CollUtil.isEmpty(errorMsg)) {
				CoreStoreInfo coreStoreInfo= BeanUtils.copyProperties(excel,CoreStoreInfo.class);
				saveInfo(coreStoreInfo);
			}
			else {
				// 数据不合法情况
				errorMessageList.add(new ErrorMessage((long) (i + 2), errorMsg));
				StoreExcelErrorVo storeExcelErrorVo=BeanUtils.copyProperties(excel,StoreExcelErrorVo.class);
				storeExcelErrorVo.setFailReason(errorMsg);
			}

		}
//
		if (CollUtil.isNotEmpty(errorMessageList)) {
//			return R.failed(errorMessageList);
			makeExcelFail(storeFailList);
		}
		return R.ok();
	}

	@Override
	public R importStoreBatch(MultipartFile file) {
		return null;
	}

//	public static List<Object> readExcel(MultipartFile excel, BaseRowModel rowModel, int sheetNo) throws IOException {
//		return readExcel(excel, rowModel, sheetNo, CommonConstant.DEFAULT_VALUE_ONE);
//	}
//
//	public static List<Object> readExcel(MultipartFile excel, BaseRowModel rowModel, int sheetNo, int headLineNum) throws IOException {
//		ExcelListener excelListener = new ExcelListener();
//		ExcelReader reader = getReader(excel, excelListener);
//		if (reader == null) {
//			return null;
//		}
//		reader.read(new Sheet(sheetNo, headLineNum, rowModel.getClass()));
//		return excelListener.getDatas();
//	}


	public void makeExcelFail(List<StoreExcelErrorVo> storeExcelErrorVos){
		try {
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			log.info("导入失败的门店条数: " + storeExcelErrorVos.size() + "条。");
			String filename="导入失败的门店"+getDateTime();
			//registerWriteHandler(com.example.utils.easyexcel.EasyExcel.formatExcel()).registerWriteHandler(new com.example.utils.easyexcel.EasyExcel.ExcelWidthStyleStrategy()).build();

			ExcelWriterSheetBuilder excelWriter = EasyExcel.write(os, StoreExcelErrorVo.class).sheet("门店失败记录");
			excelWriter.doWrite(storeExcelErrorVos);
			// 必须要finish才会写入，不finish只会创建empty的文件
			byte[] content = os.toByteArray();
			InputStream is = new ByteArrayInputStream(content);
			ossService.upload(filename,is);

		}finally {

		}

	}
}
