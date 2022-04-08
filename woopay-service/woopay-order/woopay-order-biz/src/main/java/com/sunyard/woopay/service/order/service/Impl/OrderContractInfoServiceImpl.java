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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.data.mapper.OrderContractInfoMapper;
import com.sunyard.woopay.service.order.dto.OrderContractDto;
import com.sunyard.woopay.service.order.dto.req.OrderContractFileDto;
import com.sunyard.woopay.service.order.dto.resp.ContractRespDto;
import com.sunyard.woopay.service.order.enums.ContractStatusEnum;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractDownladTypeEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractStatusEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import com.sunyard.woopay.service.order.utils.ZipUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 合同订单表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@Service
@Slf4j
public class OrderContractInfoServiceImpl extends ServiceImpl<OrderContractInfoMapper, OrderContractInfo> implements OrderContractInfoService {


    private static final String TS = "分期付款合同书";
    private static final String AP = "应收账款债权转让申请书及保理商核准单";

    /**
     * 合同本地服务器临时存放目录
     */
    @Value("${contract.tempDir}")
    private String contractTempDir;

    @Autowired
    private OssService ossService;

    @Autowired
    private OssProperties ossProperties;


    @Override
    public Rresult downloadByContract(Long id, HttpServletResponse response) {
        log.info("单个文件下载----------------------开始");
        ContractRespDto contractDto = new ContractRespDto();
        WoopayUser woopayUser = SecurityUtils.getUser();
        OrderContractInfo orderContractInfo = baseMapper.selectById(id);
        if (StringUtils.isEmpty(orderContractInfo.getApContractFileName()) && StringUtils.isEmpty(orderContractInfo.getTsContractFileName())) {
            log.error("合同文件不存在或未生成，下载失败！");
            contractDto.setResult(BizDealError.SYS_FILE_ISEMPTY.getCode());
            contractDto.setResultMsg(BizDealError.SYS_FILE_ISEMPTY.getMsg());
            return Rresult.ok(contractDto);
        }
//        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDD));
        String orderId=woopayUser.getOrganType().equals("F")?orderContractInfo.getOrderId():orderContractInfo.getOutOrderId();
        String zipFileName1 = contractTempDir + File.separator + woopayUser.getOrganName() + "_" + orderId + ".zip";
        String zipFileName = contractZipFile(orderContractInfo, woopayUser.getOrganName(), contractTempDir, zipFileName1);
        if ("false".equals(zipFileName)) {
            contractDto.setResult(BizDealError.SYS_FILE_ISEMPTY.getCode());
            contractDto.setResultMsg(BizDealError.SYS_FILE_ISEMPTY.getMsg());
            return Rresult.ok(contractDto);
        }
        InputStream fis = null;
        // 1.生成ZIP文件
        File file = new File(zipFileName);
        // 2.返回压缩包流文件
        try {
            fis = new BufferedInputStream(new FileInputStream(file));
            byte[] buffer = new byte[fis.available()];
            fis.read(buffer);

            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
            response.setHeader("Content-Length", "" + file.length());
            response.setContentType("application/octet-stream");

            OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
            oStream.write(buffer);
            oStream.flush();
            oStream.close();
            fis.close();

            boolean delete = file.delete();
            log.info("删除文件-------{},{}", file.getName(), delete);
            return null;
        } catch (FileNotFoundException e) {
			e.printStackTrace();
            contractDto.setResult(BizDealError.SYS_FILE_ISEMPTY.getCode());
            contractDto.setResultMsg(BizDealError.SYS_FILE_ISEMPTY.getMsg());
            return Rresult.ok(contractDto);
//			throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
        } catch (IOException e) {
            e.printStackTrace();
            contractDto.setResult(BizDealError.SYS_FILE_ISEMPTY.getCode());
            contractDto.setResultMsg(BizDealError.SYS_FILE_ISEMPTY.getMsg());
            return Rresult.ok(contractDto);
//			throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public Rresult<ContractRespDto> downloadByContracts(String ids, HttpServletResponse response) {
        ContractRespDto contractDto = new ContractRespDto();
        WoopayUser woopayUser = SecurityUtils.getUser();
        String[] idss = ids.split(",");
        QueryWrapper<OrderContractInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", idss);
        List<OrderContractInfo> orderContractInfoList = baseMapper.selectList(queryWrapper);
        ArrayList<File> temFileList = new ArrayList<>();
        for (OrderContractInfo orderContractInfo : orderContractInfoList) {
            if (StringUtils.isEmpty(orderContractInfo.getApContractFileName()) && StringUtils.isEmpty(orderContractInfo.getTsContractFileName())) {
                continue;
            }
            String orderId=woopayUser.getOrganType().equals("F")?orderContractInfo.getOrderId():orderContractInfo.getOutOrderId();
            String zipFileName1 = contractTempDir + File.separator + woopayUser.getOrganName() + "_" + orderId + ".zip";
            String tempZip = contractZipFile(orderContractInfo, woopayUser.getOrganName(), contractTempDir,zipFileName1);
            if ("false".equals(tempZip)) {
                continue;
            }
            File zipFile = new File(tempZip);
            temFileList.add(zipFile);
        }
        if (temFileList.size() < 1) {
            contractDto.setResult(BizDealError.SYS_FILE_ISEMPTY.getCode());
            contractDto.setResultMsg(BizDealError.SYS_FILE_ISEMPTY.getMsg());
            return Rresult.ok(contractDto);
        }
        // 2.打包zip文件
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDD));
        String zipFileName = contractTempDir + File.separator + woopayUser.getOrganName() + "_" + dateStr + ".zip";
//        String zipFileName = contractTempDir + File.separator + woopayUser.getOrganName() + ".zip";
        try {
            ZipUtils.genZip(temFileList, zipFileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 1.生成ZIP文件
        InputStream fis = null;
        File file = new File(zipFileName);
        try {
            fis = new BufferedInputStream(new FileInputStream(file));
            byte[] buffer = new byte[fis.available()];
            fis.read(buffer);

            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
            response.setHeader("Content-Length", "" + file.length());
            response.setContentType("application/octet-stream");

            OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
            oStream.write(buffer);
            oStream.flush();
            oStream.close();
            fis.close();

            boolean delete = file.delete();
            log.info("删除文件-------{},{}", file.getName(), delete);
            return null;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            log.error(e.getMessage());
//			throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
            contractDto.setResult(BizDealError.SYS_FILE_ISEMPTY.getCode());
            contractDto.setResultMsg(BizDealError.SYS_FILE_ISEMPTY.getMsg());
            return Rresult.ok(contractDto);
        } catch (IOException e) {
            e.printStackTrace();
            log.error(e.getMessage());
//			throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
            contractDto.setResult(BizDealError.SYS_FILE_ISEMPTY.getCode());
            contractDto.setResultMsg(BizDealError.SYS_FILE_ISEMPTY.getMsg());
            return Rresult.ok(contractDto);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

    }

    @Override
    public Page<OrderContractInfo> pageList(Page page, OrderContractDto orderContractDto) {
        QueryWrapper<OrderContractInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(orderContractDto.getFunderId() != null, "funder_id", orderContractDto.getFunderId())
                .eq(orderContractDto.getMerchantId() != null, "merchant_id", orderContractDto.getMerchantId())
                .eq(orderContractDto.getOrderId() != null, "order_id", orderContractDto.getOrderId())
                .eq(orderContractDto.getOutOrderId() != null, "out_order_id", orderContractDto.getOutOrderId()).orderByDesc("id");
//        if(s)
        if (orderContractDto.getStartTime() != null && orderContractDto.getStartTime().size() == 2) {
            if (StringUtils.isNotEmpty(orderContractDto.getStartTime().get(0)) && orderContractDto.getStartTime().get(0).length() >= 10) {
                String afterDate = orderContractDto.getStartTime().get(0).substring(0, 10);
                queryWrapper.ge("DATE_FORMAT(created_time,'%Y-%m-%d')", afterDate);
            }
            if (StringUtils.isNotEmpty(orderContractDto.getStartTime().get(1)) && orderContractDto.getStartTime().get(1).length() >= 10) {
                String beforeDate = orderContractDto.getStartTime().get(1).substring(0, 10);
                queryWrapper.le("DATE_FORMAT(created_time,'%Y-%m-%d')", beforeDate);
            }
        }

        return baseMapper.selectPage(page, queryWrapper);
    }

    /**
     * 生成ZIP压缩文件
     *
     * @param temFolder 临时保存文件夹
     */
    private String contractZipFile(OrderContractInfo orderContractInfo, String organName, String temFolder, String zipFileName) {
        // 1.从文件服务器下载所有需要的文件到临时目录
//		String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24));
//		String zipFileName = temFolder + File.separator + orderContractInfo.getOutOrderId() + "_" + organName + ".zip";

        ArrayList<File> temFileList = new ArrayList<>();

        if (StringUtils.isNotEmpty(orderContractInfo.getTsContractFileName())) {
            File tempFile = ossService.download(orderContractInfo.getTsContractFileName(), temFolder);
//            ossService.download(orderContractInfo.getTsBucketName(), orderContractInfo.getTsContractFileName(), temFolder);
            temFileList.add(tempFile);
        }
        if (StringUtils.isNotEmpty(orderContractInfo.getApContractFileName())) {
            File tempFile = ossService.download(orderContractInfo.getApContractFileName(), temFolder);
//            ossService.download(orderContractInfo.getApBucketName(), orderContractInfo.getApContractFileName(), temFolder);
            temFileList.add(tempFile);
        }
        if (temFileList.size() < 1) {
            return "false";
        }
        // 2.打包zip文件
        try {
            ZipUtils.genZip(temFileList, zipFileName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return zipFileName;
    }

    @Override
    public void updateStatus(Long id, String contractInfoId, String type, String cName) {

        String signDate = DateUtils.getDateTime(DateUtils.FORMAT_YYYYMMDD);

		LambdaUpdateWrapper<OrderContractInfo> wrapper = Wrappers.lambdaUpdate();
		wrapper.set(OrderContractInfo::getCustomerName, cName);
		if (ContractTypeEnums.TS.getCode().equals(type)) {
			wrapper.set(OrderContractInfo::getTsContractName, TS + "-" + contractInfoId + "-" + signDate);
			wrapper.set(OrderContractInfo::getTsContractStatus, ContractStatusEnums.CT_DONE.getCode());
			wrapper.set(OrderContractInfo::getTsValidDate, LocalDateTime.now());
		} else {
			wrapper.set(OrderContractInfo::getApContractName, AP + "-" + contractInfoId + "-" + signDate);
			wrapper.set(OrderContractInfo::getApContractStatus, ContractStatusEnums.CT_DONE.getCode());
			wrapper.set(OrderContractInfo::getApValidDate, LocalDateTime.now());
		}

		wrapper.eq(OrderContractInfo::getId, id);
		this.update(wrapper);
	}

	@Override
	public boolean updateContractId(Long id, String contractId, String type) {

		LambdaUpdateWrapper<OrderContractInfo> wrapper = Wrappers.lambdaUpdate();
		if (ContractTypeEnums.TS.getCode().equals(type)) {
			wrapper.set(OrderContractInfo::getTsContractId, contractId);
		} else {
			wrapper.set(OrderContractInfo::getApContractId, contractId);
		}
		wrapper.eq(OrderContractInfo::getId, id);
		return this.update(wrapper);

	}

    /**
     * 根据合同id查询合同名称
     *
     * @param contractId   合同id
     * @param contractType 合同类型
     * @return
     */
    @Override
    public OrderContractInfo queryContractInfoByContractId(String contractId, String contractType) {
        QueryWrapper<OrderContractInfo> wrapper = new QueryWrapper<>();
        if (ContractTypeEnums.TS.getCode().equalsIgnoreCase(contractType)) {
            wrapper.eq("ts_contract_id", contractId);
        } else if (ContractTypeEnums.AP.getCode().equalsIgnoreCase(contractType)) {
            wrapper.eq("ap_contract_id", contractId);
        }
        OrderContractInfo contractInfo = this.getOne(wrapper);
        return contractInfo;
    }

    @Override
    public int updateDownloadStatus(OrderContractInfo orderContractInfo) {

        int i = baseMapper.updateById(orderContractInfo);
        return i;
    }

	@Override
	public boolean updateDownloadStatusByContractId(OrderContractFileDto orderContractFileDto) {
		UpdateWrapper<OrderContractInfo> wrapper = new UpdateWrapper<>();

		if (ContractTypeEnums.TS.getCode().equalsIgnoreCase(orderContractFileDto.getContractType())){
			//TS 分期合同
			if (ContractDownladTypeEnums.DOWN_FAIL.getCode().equals(orderContractFileDto.getDownloadType())){
				//下载失败，修改错误描述
				wrapper.set("ts_download_err_desc",orderContractFileDto.getDownloadErrDesc())
						.set("ts_download_type",ContractDownladTypeEnums.DOWN_FAIL.getCode());
			}else {
				//下载成功 桶名，文件名，下载类型
				wrapper.set("ts_bucket_name",orderContractFileDto.getBucketName())
						.set("ts_contract_file_name",orderContractFileDto.getContractFileName())
						.set("ts_download_type",orderContractFileDto.getDownloadType());
			}
			wrapper.eq("ts_contract_id",orderContractFileDto.getContractId());
		}else {
			//AP
			if (ContractDownladTypeEnums.DOWN_FAIL.getCode().equals(orderContractFileDto.getDownloadType())){
				wrapper.set("ap_download_err_desc",orderContractFileDto.getDownloadErrDesc())
						.set("ap_download_type",ContractDownladTypeEnums.DOWN_FAIL.getCode());
			}else {
				//下载成功 桶名，文件名，下载类型
				wrapper.set("ap_bucket_name",orderContractFileDto.getBucketName())
						.set("ap_contract_file_name",orderContractFileDto.getContractFileName())
						.set("ap_download_type",orderContractFileDto.getDownloadType());
			}
			wrapper.eq("ap_contract_id",orderContractFileDto.getContractId());
		}

		return this.update(null,wrapper);
	}

	/**
     * 用户合同列表分页查询
     *
     * @param page
     * @param customerId 用户号
     * @return
     */
    @Override
    public Page<OrderContractInfo> pageInfo(Page page, String customerId) {

// eq相等   ne、neq不相等，   gt大于， lt小于 gte、ge大于等于   lte、le 小于等于
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("customer_id", customerId);
        queryWrapper.eq("ts_contract_status", ContractStatusEnum.DOWNLOADED_CONTRACT.getCode());
        queryWrapper.orderByDesc("created_time");
        queryWrapper.orderByAsc("id");
        return baseMapper.selectPage(page, queryWrapper);
    }

	@Override
	public List<OrderContractInfo> queryContractInfoByCustOrder(String orderId, String customerId) {
		QueryWrapper<OrderContractInfo> wrapper = new QueryWrapper<>();
		wrapper.eq(com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(orderId),"orderId",orderId)
				.eq(com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(customerId),"customer_id",customerId)
				.orderByDesc("id");
		return  baseMapper.selectList(wrapper);

	}


	private LocalDateTime strToDate(String date) {
        return LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
