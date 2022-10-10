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

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.builder.ExcelWriterSheetBuilder;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.sunyard.woopay.admin.api.dto.SysDeptDto;
import com.sunyard.woopay.admin.api.entity.SysDept;
import com.sunyard.woopay.admin.api.feign.RemoteDeptService;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.StaticCodeFlagEnum;
import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.excel.vo.ErrorMessage;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreBizFile;
import com.sunyard.woopay.data.entity.CoreCodeBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.mapper.CoreCodeBindInfoMapper;
import com.sunyard.woopay.data.mapper.CoreCodeInfoMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.CoreStoreInfoMapper;
import com.sunyard.woopay.data.po.StoreExcelVo;
import com.sunyard.woopay.service.core.entity.StoreExcelErrorVo;
import com.sunyard.woopay.service.core.entity.StoreExcelSuccVo;
import com.sunyard.woopay.service.core.service.CoreBizFileService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import com.sunyard.woopay.service.core.threadexcel.StoreImportVerifyHandler;
import com.sunyard.woopay.service.core.threadexcel.StoreInputPo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;


import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.rmi.RemoteException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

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

	@Autowired(required = false)
	private CoreCodeBindInfoMapper coreCodeBindInfoMapper;

	@Autowired(required = false)
	private  CoreCodeInfoMapper coreCodeInfoMapper;

	@Autowired(required = false)
	private  CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreBizFileService coreBizFileService;

	@Autowired
	private OssService ossService;

	public final OssProperties ossProperties;

	public final OssTemplate minioTemplate;

	@Autowired(required = false)
	private RemoteDeptService remoteDeptService;

	@Override
	public Page<CoreStoreInfo> pageInfo(Page page,CoreStoreInfo coreStoreInfo) {
		WoopayUser woopayUser=SecurityUtils.getUser();
		QueryWrapper<CoreOrganInfo> queryWrapperOrgan=new QueryWrapper<>();
		queryWrapperOrgan.eq("organ_id",woopayUser.getOrganId());
		queryWrapperOrgan.eq("deleted_flag","0");
		queryWrapperOrgan.eq("status","00");
		CoreOrganInfo coreOrganInfo=coreOrganInfoMapper.selectOne(queryWrapperOrgan);
		if(coreOrganInfo==null){
			throw new RuntimeException("登录账号所属商户异常！请联系管理员");
		}
		if(!woopayUser.getOrganType().equals(BlngSrcTpEnum.PLATFORM.getCode())){
			coreStoreInfo.setOrganId(woopayUser.getOrganId());
		}
		return baseMapper.selectListPage(page,coreStoreInfo);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<String> saveInfo(CoreStoreInfo coreStoreInfo) {
		//首先判断商户是否正常
		WoopayUser woopayUser= SecurityUtils.getUser();
		QueryWrapper<CoreOrganInfo> queryWrapperOrgan=new QueryWrapper<>();
		queryWrapperOrgan.eq("organ_id",woopayUser.getOrganId());
		queryWrapperOrgan.eq("deleted_flag","0");
		queryWrapperOrgan.eq("status","00");
		CoreOrganInfo coreOrganInfo=coreOrganInfoMapper.selectOne(queryWrapperOrgan);
		if(coreOrganInfo==null){
			return R.failed("新增失败！商户异常，请检查商户");
		}
		//去重复，一个商户下门店编号不允许重复

		if (countStore(coreStoreInfo.getStoreId(),woopayUser.getOrganId(),null,null)){
			return R.failed("新增失败！门店编号【"+coreStoreInfo.getStoreId()+"】"+"商户门店已创建！");
		}
		if (countStore(null,woopayUser.getOrganId(),coreStoreInfo.getStoreName(),null)){
			return R.failed("新增失败！门店名【"+coreStoreInfo.getStoreName()+"】"+"商户门店已创建！");
		}
		if(StringUtils.isContainSpecialCharCpcn(coreStoreInfo.getStoreName())){
			return R.failed("新增失败！门店名【"+coreStoreInfo.getStoreName()+"】"+"存在非法字符！");
		}
//		coreStoreInfo.setStoreId(sequence.nextNo());
		coreStoreInfo.setId(sequence.nextNo());
		coreStoreInfo.setOrganId(woopayUser.getOrganId());
		coreStoreInfo.setCreatedTime(LocalDateTime.now());
		coreStoreInfo.setUpdatedTime(LocalDateTime.now());
		coreStoreInfo.setDeletedFlag("0");
		coreStoreInfo.setStaticCodeFlag(StaticCodeFlagEnum.NOT_GENERATE.getFlag());
		coreStoreInfo.setStatus("00");
		if (!this.save(coreStoreInfo)){
			return R.failed("门店创建失败！");
		}
		return R.ok("门店创建成功！");
	}

	@Override
	public R<String> updateInfo(CoreStoreInfo coreStoreInfo) {
		WoopayUser woopayUser= SecurityUtils.getUser();
		//去重复，一个商户下门店编号不允许重复
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq("organ_id",coreStoreInfo.getOrganId());
		queryWrapper.eq("store_id",coreStoreInfo.getStoreId());
		queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
		CoreStoreInfo result=getCoreStore(coreStoreInfo.getStoreId(),woopayUser.getOrganId(),null);
		if (result!=null&&!result.getId().equals(coreStoreInfo.getId())){
			return R.failed("修改失败！编号【"+coreStoreInfo.getStoreId()+"】"+"门店已创建！");
		}
		if (countStore(null,woopayUser.getOrganId(),coreStoreInfo.getStoreName(),coreStoreInfo.getId())){
			return R.failed("修改失败！门店名【"+coreStoreInfo.getStoreName()+"】"+"商户门店已创建！");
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
		queryWrapperBind.eq("STORE_ID",coreStoreInfo.getId());
		CoreCodeBindInfo resultBind=coreCodeBindInfoMapper.selectOne(queryWrapperBind);
		if(resultBind!=null){
			coreCodeBindInfoMapper.updateDel(resultBind);
			coreCodeInfoMapper.updateDel(resultBind.getCodeId());
		}
//		coreCodeBindInfoMapper.updateDel(resultBind);
//		coreCodeInfoMapper.updateDel(resultBind.getCodeId());
		return R.ok("门店信息删除成功！");
	}

	@Override
	public CoreStoreInfo getCoreStore(String storeId,String organId,String storeName) {
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq(StringUtils.isNotEmpty(storeId),"store_id",storeId).
				eq(StringUtils.isNotEmpty(organId),"organ_id",organId).
				eq(StringUtils.isNotEmpty(storeName),"store_name",storeName);
		queryWrapper.eq("deleted_flag",DeletedFlagEnum.DEFAULT.getCode());
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public R importStore(List<StoreExcelVo> storeVOList, BindingResult bindingResult, WoopayUser woopayUser, MultipartFile file) {
		int count=storeVOList.size();
		int succCount=0;
		int failCount=0;
		String filename=getDateTime()+".xlsx";
		Map<String,String > resultMap=new HashMap<>();
		log.info("======================门店信息批量导入开始====================》");
		log.info("操作员信息：【{}】",woopayUser);
		QueryWrapper<CoreOrganInfo> queryWrapperOrgan=new QueryWrapper<>();
		queryWrapperOrgan.eq("organ_id",woopayUser.getOrganId());
		queryWrapperOrgan.eq("deleted_flag","0");
		queryWrapperOrgan.eq("status","00");
		CoreOrganInfo coreOrganInfo=coreOrganInfoMapper.selectOne(queryWrapperOrgan);
		log.info("校验操作员所属商户是否正常：【{}】",JSONUtil.toJsonStr(coreOrganInfo));
		if(coreOrganInfo==null){
			log.info("商户异常，请联系管理员！");
			return R.failed("商户异常，请联系管理员！");
		}
		ByteArrayOutputStream os;

		//记录文件日志
		CoreBizFile coreBizFile=new CoreBizFile();
		String fileId=sequence.nextNo();
		coreBizFile.setId(fileId);
		coreBizFile.setBucketName(ossProperties.getBucketName());
		coreBizFile.setBizDate(DateUtils.getDate());
		coreBizFile.setBizFile(file.getOriginalFilename());
		coreBizFile.setBizType("01");
		coreBizFile.setDeletedFlag("0");
		coreBizFile.setStatus("0");
		coreBizFile.setTotalCnt(String.valueOf(count));
		coreBizFile.setOrganId(woopayUser.getOrganId());
		coreBizFile.setCreatedTime(LocalDateTime.now());
		coreBizFile.setUpdatedTime(LocalDateTime.now());
		coreBizFile.setResultFile(filename);
		coreBizFile.setHandleCnt(String.valueOf(succCount));
		coreBizFileService.save(coreBizFile);
		log.info("导入文件记录做入库：【{}】", JSONUtil.toJsonStr(coreBizFile));
		try {
			Boolean resultUpload=makeExcelUpload(storeVOList,file.getOriginalFilename());
			if(!resultUpload){
				log.info("导入失败！导入文件名{},错误信息{}",file.getOriginalFilename(),"OSS文件服务器异常");
				coreBizFile.setStatus("2");
				coreBizFileService.updateInfo(coreBizFile);
			}
			log.info("上传导入文件到oss文件服务器：【{}】", file.getOriginalFilename());

			// 通用校验获取失败的数据
			List<ErrorMessage> errorMessageList = (List<ErrorMessage>) bindingResult.getTarget();
			List<StringBuffer> failMessageList=new ArrayList<>();

			// 个性化校验逻辑
			List<StoreExcelErrorVo> storeFailList=new ArrayList<>();
			List<StoreExcelVo> storeSuccList=new ArrayList<>();
			if(storeVOList.size()<=0){

			}
			log.info("执行数据校验========");
			// 执行数据插入操作
			for (int i = 0; i < storeVOList.size(); i++) {
				StoreExcelVo excel = storeVOList.get(i);
				StringBuffer errorMsg =new StringBuffer();
//				Set<String> errorMsgResult = new HashSet<>();
				//校验非空
				if(StringUtils.isEmpty(excel.getDeptId())){
					errorMsg.append("部门编号不能为空！");
//					errorMsgResult.add(String.format("%s 部门编号不能为空"));
				}else {
					// TODO 导入的部门编号/部门名称 暂定为部门编号
					SysDeptDto sysDeptDto=new SysDeptDto();
					sysDeptDto.setOrganId(woopayUser.getOrganId());
					sysDeptDto.setDeptId(Integer.valueOf(excel.getDeptId()));
					//sysDeptDto.setName(Integer.valueOf(excel.getDeptName()));
					SysDept result=remoteDeptService.queryDept(sysDeptDto,SecurityConstants.FROM_IN).getData();
					if (result==null){
						errorMsg.append("部门信息有误，请核对部门编号！");
						continue;
					}
					//TODO 如果导入文件是根据部门名称来的 通过查到的部门信息
					//excel.setDeptId(String.valueOf(result.getDeptId()));
					log.info("部门信息：{}",result);

				}
				if(StringUtils.isEmpty(excel.getStoreId())){
					errorMsg.append("门店编号不能为空");
//					errorMsgResult.add(String.format("%s 门店编号不能为空"));
				}else {
					// 校验门店是否已存在
					QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
					queryWrapper.eq("organ_id",woopayUser.getOrganId());
					queryWrapper.eq("store_id",excel.getStoreId());
					queryWrapper.eq("deleted_flag",DeletedFlagEnum.DEFAULT.getCode());
					CoreStoreInfo resultStore=baseMapper.selectOne(queryWrapper);
					if (resultStore!=null){
						errorMsg.append("门店编号已存在");
//						errorMsgResult.add(String.format("%s 门店编号已存在",excel.getStoreId()));
					}
				}
				if(StringUtils.isEmpty(excel.getStoreName())){
					errorMsg.append("门店名称不能为空");
//					errorMsgResult.add(String.format("%s 门店名称不能为空"));
				}else if(StringUtils.isContainSpecialCharCpcn(excel.getStoreName())){
					errorMsg.append("门店名称存在非法字符");
				}else {
					if (getCoreStore(null,woopayUser.getOrganId(),excel.getStoreName())!=null){
						errorMsg.append(excel.getStoreName()+"门店名重复！");
					}
				}

				if(StringUtils.isEmpty(excel.getContactPerson())){
					errorMsg.append("门店联系人不能为空！");
//					errorMsgResult.add(String.format("%s 门店联系人不能为空"));
				}
				if(StringUtils.isEmpty(excel.getContactPersonPhone())){
					errorMsg.append("门店联系人手机号不能为空！");
//					errorMsgResult.add(String.format("%s 门店联系人手机号不能为空"));
				}else {
					if(!Pattern.compile("^[1]\\d{10}$").matcher(excel.getContactPersonPhone()).matches()){
						errorMsg.append("门店联系手机号格式不正确！");
					}
				}

				// 数据合法情况
				if (StringUtils.isEmpty(errorMsg.toString())) {
//				CoreStoreInfo coreStoreInfo= new CoreStoreInfo();
//				coreStoreInfo=BeanUtils.copyProperties(excel,CoreStoreInfo.class);
					excel.setId(sequence.nextNo());
					excel.setOrganId(woopayUser.getOrganId());
					excel.setCreatedTime(LocalDateTime.now());
					excel.setUpdatedTime(LocalDateTime.now());
					excel.setDeletedFlag("0");
					excel.setStatus("00");
					storeSuccList.add(excel);
				}
				else {
					// 数据不合法情况
//					errorMessageList.add(new ErrorMessage((long) (i + 2), errorMsgResult));
					failMessageList.add(errorMsg);
					StoreExcelErrorVo storeExcelErrorVo=new StoreExcelErrorVo();
					storeExcelErrorVo=BeanUtils.copyProperties(excel,StoreExcelErrorVo.class);
					storeExcelErrorVo.setErrorMsg(errorMsg.toString());
					storeFailList.add(storeExcelErrorVo);
				}

			}
			//记录成功的条数进行入库
			log.info("记录成功的条数进行入库");
			if(storeSuccList.size()>0){
				succCount=storeSuccList.size();
				//导入失败
				coreBizFile.setHandleCnt(String.valueOf(succCount));
				if(batchSave(storeSuccList)){
					coreBizFile.setStatus("1");
					coreBizFileService.updateById(coreBizFile);
				}else{
					log.info("导入失败！错误信息");
					coreBizFile.setStatus("2");
					coreBizFileService.updateById(coreBizFile);
					return R.failed("导入失败！系统异常，请联系管理员或稍后再试！");
				}
			}
//
			if (CollUtil.isNotEmpty(failMessageList)) {
//			return R.failed(errorMessageList);
				os=makeExcelFail(storeFailList,filename);
			}else {
				os=makeExcelSucc(count,succCount,filename);
			}
			log.info("生成的结果文件上传到oss服务器");
			byte[] content = os.toByteArray();
			InputStream is = new ByteArrayInputStream(content);
			Boolean result=ossService.upload(filename,is);
			if(!result){
				log.info("导入失败！导入文件名{},错误信息{}",filename,"OSS文件服务器异常");
				coreBizFile.setStatus("2");
				coreBizFileService.updateInfo(coreBizFile);
				return R.failed("导入失败！系统异常，请联系管理员或稍后再试！");
			}
			//更新导入记录状态为-成功
			coreBizFile.setStatus("1");
			coreBizFileService.updateInfo(coreBizFile);

			log.info("======================门店信息批量导入结束====================》，");
			resultMap.put("filename",filename);
			resultMap.put("bucket",ossProperties.getBucketName());
			return R.ok(resultMap);
		}catch (Exception e){
			log.info("导入失败！错误信息{}",e.getMessage());
			coreBizFile.setStatus("2");
			coreBizFileService.updateInfo(coreBizFile);
//			throw new BizException("1","导入失败！请稍后再试");
			return R.failed("导入失败！系统异常，请联系管理员或稍后再试！");
		}
	}


	public ByteArrayOutputStream makeExcelFail(List<StoreExcelErrorVo> storeExcelErrorVos,String filename){
		log.info("上传导入结果文件到oss服务器");
//		String filename=getDateTime()+".xlsx";
		try {
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			log.info("导入失败的门店条数: " + storeExcelErrorVos.size() + "条。");

			ExcelWriterSheetBuilder excelWriter = EasyExcel.write(os, StoreExcelErrorVo.class).sheet("门店失败记录");
			excelWriter.doWrite(storeExcelErrorVos);
			return os;
		}catch (Exception e){
			throw new BizException("1","文件上传文件服务器失败！");
		}
	}

	public Boolean makeExcelUpload(List<StoreExcelVo> storeVOList,String fileName){
		try {
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			log.info("需要导入的门店条数: " + storeVOList.size() + "条。");

			ExcelWriterSheetBuilder excelWriter = EasyExcel.write(os, StoreExcelVo.class).sheet("门店失败记录");
			excelWriter.doWrite(storeVOList);
			byte[] content = os.toByteArray();
			InputStream is = new ByteArrayInputStream(content);
			//上传至oss文件服务器
			Boolean result=ossService.upload(fileName,is);
			return result;
		}catch (Exception e){
			throw new BizException("1","文件上传文件服务器失败！");
		}
	}

	public ByteArrayOutputStream makeExcelSucc(int count, int succCount, String filename){
		log.info("生产导入成功结果文件");
		StoreExcelSuccVo storeExcelSuccVo=new StoreExcelSuccVo();
		List<StoreExcelSuccVo> list=new ArrayList<>();
		storeExcelSuccVo.setTitleNum(String.valueOf(count));
		storeExcelSuccVo.setSuccNum(String.valueOf(succCount));
		storeExcelSuccVo.setFaillNum(String.valueOf(count-succCount));
		list.add(storeExcelSuccVo);
		try {
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			ExcelWriterSheetBuilder excelWriter = EasyExcel.write(os, StoreExcelSuccVo.class).sheet("门店导入结果记录");
			excelWriter.doWrite(list);
//			byte[] content = os.toByteArray();
//			InputStream is = new ByteArrayInputStream(content);
			//上传至oss文件服务器
//			Boolean result=ossService.upload(filename,is);
			return os;
		}catch (Exception e){
			throw new BizException("1","生产导入成功结果文件失败！");
		}
	}

	/**
	 *
	 * @param storeExcelVos
	 * @return
	 */
	public boolean batchSave(List<StoreExcelVo> storeExcelVos){
//		baseMapper.insertBatch(storeExcelVos);
		log.info("正确入库的门店条数：{}条",storeExcelVos.size());
		return SqlHelper.retBool(baseMapper.insertBatch(storeExcelVos));
	}


	/**
	 *
	 * @param storeExcelVos
	 * @return
	 */
	public boolean insertBatchSave(List<CoreStoreInfo> storeExcelVos){
//		baseMapper.insertBatch(storeExcelVos);
		log.info("正确入库的门店条数：{}条",storeExcelVos.size());
		return SqlHelper.retBool(baseMapper.insertBatchSomeColumn(storeExcelVos));
	}

	@Override
	public List<CoreStoreInfo> queryStoreInfoListByOrganId(String organId) {
		QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("ORGAN_ID", organId);
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<CoreStoreInfo> queryStoreInfoListByDeptId(String deptId) {
		QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("DEPT_ID", deptId);
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public Boolean countStore(String storeId, String organId, String storeName,String id) {
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq(StringUtils.isNotEmpty(storeId),"store_id",storeId).
				eq(StringUtils.isNotEmpty(organId),"organ_id",organId).
				eq(StringUtils.isNotEmpty(storeName),"store_name",storeName)
						.ne(StringUtils.isNotEmpty(id),"id",id);
		queryWrapper.eq("deleted_flag",DeletedFlagEnum.DEFAULT.getCode());
		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}

	@Resource
	private StoreImportVerifyHandler storeImportVerifyHandler;

	@Override
	public R importStorePoi(MultipartFile file) {
		WoopayUser woopayUser=SecurityUtils.getUser();
		log.info("======================门店信息批量导入开始====================》");
		log.info("操作员信息：【{}】",woopayUser);
		String filename="结果文件"+getDateTime()+".xlsx";
		int succCount=0;
		ByteArrayOutputStream os=null;
		CoreOrganInfo coreOrganInfo=new CoreOrganInfo();
		coreOrganInfo.setOrganId(woopayUser.getOrganId());
		coreOrganInfo.setType(woopayUser.getOrganType());
		coreOrganInfo=coreOrganInfoService.queryOrgInfo(coreOrganInfo);
		log.info("校验操作员所属商户是否正常：【{}】",JSONUtil.toJsonStr(coreOrganInfo));
		if(coreOrganInfo==null){
			log.info("商户异常，请联系管理员！");
			return R.failed("商户异常，请联系管理员！");
		}
		CoreBizFile coreBizFile=new CoreBizFile();
		//上传导入文件至oss服务器
		try {
			log.info("导入的文件【{}】进行初筛",file.getOriginalFilename());
			ExcelImportResult<StoreInputPo> excelImportResult=excelVerify(file);
			List<StoreInputPo> failResults=excelImportResult.getFailList();
			List<StoreInputPo> succResults=excelImportResult.getList();
			int countSum=failResults.size()+succResults.size();

			if((failResults.size()==0&&succResults.size()==0)){
				return  R.failed("导入失败！导入文件门店数据不能为空");
			}
			//记录文件日志

			String fileId=sequence.nextNo();
			coreBizFile.setId(fileId);
			coreBizFile.setBucketName(ossProperties.getBucketName());
			coreBizFile.setBizDate(DateUtils.getDate());
			coreBizFile.setBizFile(file.getOriginalFilename());
			coreBizFile.setBizType("01");
			coreBizFile.setDeletedFlag("0");
			coreBizFile.setStatus("0");
			coreBizFile.setTotalCnt(String.valueOf(countSum));
			coreBizFile.setOrganId(woopayUser.getOrganId());
			coreBizFile.setCreatedTime(LocalDateTime.now());
			coreBizFile.setUpdatedTime(LocalDateTime.now());
			coreBizFile.setResultFile(filename);
			coreBizFile.setHandleCnt("0");
			coreBizFileService.save(coreBizFile);
			log.info("上传导入文件到oss文件服务器：【{}】", file.getOriginalFilename());
			boolean imResult=ossService.upload(file.getOriginalFilename(),file.getInputStream());
			if(!imResult){
				log.info("导入失败！导入文件名{},错误信息{}",file.getOriginalFilename(),"OSS文件服务器异常");
				coreBizFile.setStatus("2");
				coreBizFileService.updateInfo(coreBizFile);
				return  R.failed("OSS文件服务器异常");
			}
			log.info("执行数据校验与数据库比对========");


			List<StoreInputPo>  verifyResults=new ArrayList<>();
			//总数
			// 执行数据插入操作
			for (int i = 0; i < succResults.size(); i++) {
				StoreInputPo excel = succResults.get(i);
				StringBuffer errorMsg =new StringBuffer();

				// TODO 导入的部门编号/部门名称 暂定为部门编号
				SysDeptDto sysDeptDto=new SysDeptDto();
				sysDeptDto.setOrganId(woopayUser.getOrganId());
				sysDeptDto.setDeptId(Integer.valueOf(excel.getDeptId()));
				//sysDeptDto.setName(Integer.valueOf(excel.getDeptName()));
				SysDept result=remoteDeptService.queryDept(sysDeptDto,SecurityConstants.FROM_IN).getData();
				if (result==null){
					errorMsg.append("部门信息有误，请核对部门编号！");
//					continue;
				}
				//TODO 如果导入文件是根据部门名称来的 通过查到的部门信息
				//excel.setDeptId(String.valueOf(result.getDeptId()));
				log.info("部门信息：{}",result);



				// 校验门店是否已存在
				QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
				queryWrapper.eq("organ_id",woopayUser.getOrganId());
				queryWrapper.eq("store_id",excel.getStoreId());
				queryWrapper.eq("deleted_flag",DeletedFlagEnum.DEFAULT.getCode());
				CoreStoreInfo resultStore=baseMapper.selectOne(queryWrapper);
				if (resultStore!=null){
					errorMsg.append("门店编号已存在");
//						errorMsgResult.add(String.format("%s 门店编号已存在",excel.getStoreId()));
				}


				if (getCoreStore(null,"523578740114980864",excel.getStoreName())!=null){
					errorMsg.append(excel.getStoreName()+"门店名重复！");
				}


//				if(StringUtils.isEmpty(excel.getContactPerson())){
//					errorMsg.append("门店联系人不能为空！");
////					errorMsgResult.add(String.format("%s 门店联系人不能为空"));
//				}
//				if(StringUtils.isEmpty(excel.getContactPersonPhone())){
//					errorMsg.append("门店联系人手机号不能为空！");
////					errorMsgResult.add(String.format("%s 门店联系人手机号不能为空"));
//				}else {
//					if(!Pattern.compile("^[1]\\d{10}$").matcher(excel.getContactPersonPhone()).matches()){
//						errorMsg.append("门店联系手机号格式不正确！");
//					}
//				}

				// 数据合法情况
				if (StringUtils.isEmpty(errorMsg.toString())) {
					excel.setId(sequence.nextNo());
					excel.setOrganId(woopayUser.getOrganId());
					excel.setDeletedFlag("0");
					excel.setStatus("00");
					verifyResults.add(excel);
				}
				else {
					// 数据不合法情况
					StoreExcelErrorVo storeExcelErrorVo=new StoreExcelErrorVo();
					excel.setErrorMsg(errorMsg.toString());
					failResults.add(excel);
				}

			}
			log.info("记录成功的条数进行入库,条数:{}条",verifyResults.size());
			if(verifyResults.size()>0){
				succCount=verifyResults.size();
				//导入失败
				coreBizFile.setHandleCnt(String.valueOf(succCount));
				//lambda表达式转换list
				List<StoreExcelVo> storeSuccList= new ArrayList<>();
				verifyResults.stream()
						.filter(elt -> elt != null)
						.forEach(elt -> {
							StoreExcelVo storeExcelVo=BeanUtils.copyProperties(elt,StoreExcelVo.class);
							storeExcelVo.setCreatedTime(LocalDateTime.now());
							storeExcelVo.setUpdatedTime(LocalDateTime.now());
							storeSuccList.add(storeExcelVo);
						});

				if(batchSave(storeSuccList)){
					coreBizFile.setStatus("1");
					coreBizFileService.updateById(coreBizFile);
				}else{
					log.info("导入失败！错误信息");
					coreBizFile.setStatus("2");
					coreBizFileService.updateById(coreBizFile);
					return R.failed("导入失败！系统异常，请联系管理员或稍后再试！");
				}
			}
//
			if (CollUtil.isNotEmpty(failResults)) {
//			return R.failed(errorMessageList);
				List<StoreExcelErrorVo> storeFailList= new ArrayList<>();
				failResults.stream()
						.filter(elt -> elt != null)
						.forEach(elt -> {
							StoreExcelErrorVo storeExcelErrorVo=ConvertUtils.convertData(elt,StoreExcelErrorVo.class);
							storeExcelErrorVo.setCreatedTime(LocalDateTime.now());
							storeExcelErrorVo.setUpdatedTime(LocalDateTime.now());
							storeFailList.add((storeExcelErrorVo));
						});
				os=makeExcelFail(storeFailList,filename);
			}else {
				os=makeExcelSucc(countSum,succCount,filename);
			}
			log.info("生成的结果文件上传到oss服务器");
			byte[] content = os.toByteArray();
			InputStream is = new ByteArrayInputStream(content);
			Boolean result=ossService.upload(filename,is);
			if(!result){
				log.info("导入失败！导入文件名{},错误信息{}",filename,"OSS文件服务器异常");
				coreBizFile.setStatus("2");
				coreBizFileService.updateInfo(coreBizFile);
				return R.failed("导入失败！系统异常，请联系管理员或稍后再试！");
			}
			//更新导入记录状态为-成功
			coreBizFile.setStatus("1");
			coreBizFileService.updateInfo(coreBizFile);

			log.info("======================门店信息批量导入结束====================》，");
			Map<String,String> resultMap=new HashMap<>();
			resultMap.put("filename",filename);
			resultMap.put("bucket",ossProperties.getBucketName());
			return R.ok(resultMap,"需要导入门店总数："+countSum+"条,导入成功数："+succCount+"条！请查看结果文件");
		} catch (IOException e) {
			e.printStackTrace();
			log.info("导入失败！错误信息{}",e.getMessage());
			coreBizFile.setStatus("2");
			coreBizFileService.updateInfo(coreBizFile);
			return R.failed("导入失败！系统异常，请联系管理员或稍后再试！");
		}

	}

	/**
	 * excel文件初筛
	 * @param file
	 * @return
	 */
	public ExcelImportResult<StoreInputPo> excelVerify(MultipartFile file){
		ExcelImportResult<StoreInputPo> result = null;
		try {
			ImportParams params = new ImportParams();
			// 开启Excel校验
			params.setNeedVerify(true);
			params.setVerifyHandler(storeImportVerifyHandler);
			result = ExcelImportUtil.importExcelMore(file.getInputStream(),
					StoreInputPo.class, params);
		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			// 清除threadLocal 防止内存泄漏
			ThreadLocal<List<StoreInputPo>> threadLocal = storeImportVerifyHandler.getThreadLocal();
			if (threadLocal != null) {
				threadLocal.remove();
			}
		}

//		log.info("是否校验失败: " + result.isVerifyFail());
		log.info("校验失败的集合条数:{}",result.getFailList().size());
		log.info("校验通过的集合条数:{}",result.getList().size());

		// 合并结果集
		List<StoreInputPo> resultList = new ArrayList<>();
		resultList.addAll(result.getFailList());
		resultList.addAll(result.getList());
		for (StoreInputPo inputEntity : resultList) {
			StringJoiner joiner = new StringJoiner(",");
			joiner.add(inputEntity.getErrorMsg());
			inputEntity.setErrorMsg(joiner.toString());
		}

		return result;
	}
}
