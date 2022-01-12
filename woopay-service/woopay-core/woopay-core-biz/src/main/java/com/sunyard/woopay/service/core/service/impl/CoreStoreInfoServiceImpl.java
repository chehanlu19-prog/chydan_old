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
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.builder.ExcelWriterSheetBuilder;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.excel.vo.ErrorMessage;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreBizFile;
import com.sunyard.woopay.data.entity.CoreCodeBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.mapper.*;
import com.sunyard.woopay.data.po.StoreExcelVo;
import com.sunyard.woopay.service.core.entity.StoreExcelErrorVo;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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
@AllArgsConstructor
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
	private CoreBizFileMapper coreBizFileMapper;

	@Autowired
	private OssService ossService;

	public final OssProperties ossProperties;

	public final OssTemplate minioTemplate;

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
	public R importStore(List<StoreExcelVo> storeVOList, BindingResult bindingResult, WoopayUser woopayUser, MultipartFile file) {
		int count=storeVOList.size();
		int succCount=0;
		int failCount=0;

		log.info("======================门店信息批量导入开始====================》");
		log.info("操作员信息：【{}】",woopayUser);
		QueryWrapper<CoreOrganInfo> queryWrapperOrgan=new QueryWrapper<>();
		queryWrapperOrgan.eq("organ_id",woopayUser.getOrganId());
		queryWrapperOrgan.eq("deleted_flag","0");
		queryWrapperOrgan.eq("status","00");
		CoreOrganInfo coreOrganInfo=coreOrganInfoMapper.selectOne(queryWrapperOrgan);
		log.info("校验操作员所属商户是否正常：【{}】",coreOrganInfo);
		if(coreOrganInfo==null){
			log.info("商户异常，请联系管理员！");
			return R.failed("商户异常，请联系管理员！");
		}
		//记录文件日志
		CoreBizFile coreBizFile=new CoreBizFile();
		String fileId=sequence.nextNo();
		coreBizFile.setId(fileId);
		coreBizFile.setBucketName(ossProperties.getBucketName());
		coreBizFile.setBizDate(DateUtils.getDate());
		coreBizFile.setBizType("01");
		coreBizFile.setDeletedFlag("0");
		coreBizFile.set
		try {
			minioTemplate.putObject(ossProperties.getBucketName(), file.getName(), file.getInputStream());
		} catch (Exception e) {
			e.printStackTrace();
		}


		// 通用校验获取失败的数据
		List<ErrorMessage> errorMessageList = (List<ErrorMessage>) bindingResult.getTarget();
		List<StringBuffer> failMessageList=new ArrayList<>();

		// 个性化校验逻辑
		List<StoreExcelErrorVo> storeFailList=new ArrayList<>();
		if(storeVOList.size()<=0){

		}
		log.info("执行数据校验========");
		// 执行数据插入操作
		for (int i = 0; i < storeVOList.size(); i++) {
			StoreExcelVo excel = storeVOList.get(i);
			StringBuffer errorMsg =new StringBuffer();
			//校验非空
			if(StringUtils.isEmpty(excel.getStoreId())){
				errorMsg.append("门店编号不能为空");
			}else {
				// 校验门店是否已存在
				QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
				queryWrapper.eq("organ_id",woopayUser.getOrganId());
				queryWrapper.eq("store_id",excel.getStoreId());
				CoreStoreInfo result=baseMapper.selectOne(queryWrapper);
				if (result!=null){
					errorMsg.append("门店编号已存在");
				}
			}
			if(StringUtils.isEmpty(excel.getStoreName())){
				errorMsg.append("门店名称不能为空");
			}
			if(StringUtils.isEmpty(excel.getDeptId())){
				errorMsg.append("部门编号不能为空");
			}
			if(StringUtils.isEmpty(excel.getContactPerson())){
				errorMsg.append("门店联系人不能为空");
			}
			if(StringUtils.isEmpty(excel.getContactPersonPhone())){
				errorMsg.append("门店联系人手机号不能为空");
			}

			// 数据合法情况
			if (StringUtils.isEmpty(errorMsg.toString())) {
//				CoreStoreInfo coreStoreInfo= new CoreStoreInfo();
//				coreStoreInfo=BeanUtils.copyProperties(excel,CoreStoreInfo.class);
				excel.setStoreId(sequence.nextNo());
				excel.setCreatedTime(LocalDateTime.now());
				excel.setUpdatedTime(LocalDateTime.now());
				excel.setDeletedFlag("0");
				excel.setStatus("00");
			}
			else {
				// 数据不合法情况
				failMessageList.add(errorMsg);
				StoreExcelErrorVo storeExcelErrorVo=new StoreExcelErrorVo();
				storeExcelErrorVo=BeanUtils.copyProperties(excel,StoreExcelErrorVo.class);
				storeExcelErrorVo.setFailReason(errorMsg.toString());
				storeFailList.add(storeExcelErrorVo);
				//将错误数据从storeVOList中删除
				storeVOList.remove(i);
			}

		}
		//记录成功的条数进行入库
		if(storeVOList.size()>0){
			batchSave(storeVOList);
		}
//
		if (CollUtil.isNotEmpty(failMessageList)) {
//			return R.failed(errorMessageList);
			makeExcelFail(storeFailList);
		}
		log.info("======================门店信息批量导入结束====================》，");
		return R.ok();
	}


	public void makeExcelFail(List<StoreExcelErrorVo> storeExcelErrorVos){
		try {
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			log.info("导入失败的门店条数: " + storeExcelErrorVos.size() + "条。");
			String filename="导入失败的门店"+getDateTime()+".xlxs";
			ExcelWriterSheetBuilder excelWriter = EasyExcel.write(os, StoreExcelErrorVo.class).sheet("门店失败记录");
			excelWriter.doWrite(storeExcelErrorVos);
			byte[] content = os.toByteArray();
			InputStream is = new ByteArrayInputStream(content);
			//上传至oss文件服务器
			ossService.upload(filename,is);

		}finally {

		}

	}

	/**
	 *
	 * @param storeExcelVos
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public boolean batchSave(List<StoreExcelVo> storeExcelVos){
		baseMapper.insertBatch(storeExcelVos);
		return true;
	}

	private boolean saveFileLog(CoreBizFile coreBizFile){
		return SqlHelper.retBool(coreBizFileMapper.insert(coreBizFile));
	}

}
