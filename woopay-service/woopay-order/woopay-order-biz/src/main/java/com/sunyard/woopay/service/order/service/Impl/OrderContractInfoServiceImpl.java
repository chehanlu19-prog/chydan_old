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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.data.mapper.OrderContractInfoMapper;
import com.sunyard.woopay.service.order.dto.OrderContractDto;
import com.sunyard.woopay.service.order.dto.resp.ContractRespDto;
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
    private static final String AP = "应收账款债券转让申请书及保理商核准单";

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
    public void updateStatus(String contractId, String type) {

        String signDate = DateUtils.getDateTime();
        LambdaQueryWrapper<OrderContractInfo> wrapper = Wrappers.lambdaQuery();
        if (ContractTypeEnums.TS.getCode().equals(type)) {
            wrapper.eq(OrderContractInfo::getTsContractId, contractId);
        } else {
            wrapper.eq(OrderContractInfo::getApContractId, contractId);
        }
        wrapper.last(" limit 1");
        OrderContractInfo info = this.getOne(wrapper);
        if (info != null) {
            if (ContractTypeEnums.TS.getCode().equals(type)) {
                info.setTsContractName(TS + "-" + contractId + signDate);
                info.setTsContractStatus(ContractStatusEnums.CT_DONE.getCode());
                info.setTsValidDate(strToDate(signDate));
            } else {
                info.setApContractId(AP + "-" + contractId + signDate);
                info.setApContractStatus(ContractStatusEnums.CT_DONE.getCode());
                info.setApValidDate(strToDate(signDate));
            }
        }
    }

    @Override
    public void downloadByContract(Long id, HttpServletResponse response) {
        ContractRespDto contractDto=new ContractRespDto();
        WoopayUser woopayUser= SecurityUtils.getUser();
        OrderContractInfo orderContractInfo = baseMapper.selectById(id);
        if(StringUtils.isEmpty(orderContractInfo.getApContractFileName())||StringUtils.isEmpty(orderContractInfo.getTsContractFileName())){
            throw new BizException(BizDealError.SYS_FILE_ISEMPTY.getCode(),BizDealError.SYS_FILE_ISEMPTY.getMsg());
        }
        String zipFileName=contractZipFile(orderContractInfo,woopayUser.getOrganName(),contractTempDir);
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

            OutputStream oStream =new BufferedOutputStream(response.getOutputStream()) ;
            oStream.write(buffer);
            oStream.flush();
            oStream.close();
            fis.close();

            boolean delete = file.delete();
            log.info("删除文件-------{},{}", file.getName(), delete);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(),BizDealError.ALL_SYS_ERROR.getMsg());
        } catch (IOException e) {
            e.printStackTrace();
            throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(),BizDealError.ALL_SYS_ERROR.getMsg());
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
    public void downloadByContracts(String ids,HttpServletResponse response) {
        WoopayUser woopayUser= SecurityUtils.getUser();
        String[] idss=ids.split(",");
        QueryWrapper<OrderContractInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.in("id",idss);
        List<OrderContractInfo> orderContractInfoList=baseMapper.selectList(queryWrapper);
        ArrayList<File> temFileList = new ArrayList<>();
        for(OrderContractInfo orderContractInfo:orderContractInfoList){
            String tempZip=contractZipFile(orderContractInfo,woopayUser.getOrganName(),contractTempDir);
            File zipFile=new File(tempZip);
            temFileList.add(zipFile);
        }
        // 2.打包zip文件
        String zipFileName = contractTempDir + File.separator  + woopayUser.getOrganName() + ".zip";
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

            OutputStream oStream =new BufferedOutputStream(response.getOutputStream()) ;
            oStream.write(buffer);
            oStream.flush();
            oStream.close();
            fis.close();

            boolean delete = file.delete();
            log.info("删除文件-------{},{}", file.getName(), delete);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(),BizDealError.ALL_SYS_ERROR.getMsg());
        } catch (IOException e) {
            e.printStackTrace();
            throw new BizException(BizDealError.ALL_SYS_ERROR.getCode(),BizDealError.ALL_SYS_ERROR.getMsg());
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
        QueryWrapper<OrderContractInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq(orderContractDto.getFunderId()!=null,"funder_id",orderContractDto.getFunderId())
                .eq(orderContractDto.getMerchantId()!=null,"merchant_id",orderContractDto.getMerchantId())
                .eq(orderContractDto.getOrderId()!=null,"order_id",orderContractDto.getOrderId())
                .eq(orderContractDto.getOutOrderId()!=null,"out_order_id",orderContractDto.getOutOrderId()).orderByDesc("id");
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

        return baseMapper.selectPage(page,queryWrapper);
    }

    private LocalDateTime strToDate(String date) {
        return LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 生成ZIP压缩文件
     *
     * @param temFolder 临时保存文件夹
     */
    private String contractZipFile(OrderContractInfo orderContractInfo, String organName, String temFolder) {
        // 1.从文件服务器下载所有需要的文件到临时目录
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24));
        String zipFileName = temFolder + File.separator + timeStr + organName + ".zip";

        ArrayList<File> temFileList = new ArrayList<>();

        if (StringUtils.isNotEmpty(orderContractInfo.getTsBucketName()) && StringUtils.isNotEmpty(orderContractInfo.getTsContractFileName())) {
            File tempFile = ossService.download(orderContractInfo.getTsContractFileName(), temFolder);
//            ossService.download(orderContractInfo.getTsBucketName(), orderContractInfo.getTsContractFileName(), temFolder);
            temFileList.add(tempFile);
        }
        if (StringUtils.isNotEmpty(orderContractInfo.getApBucketName()) && StringUtils.isNotEmpty(orderContractInfo.getApContractFileName())) {
            File tempFile = ossService.download(orderContractInfo.getApContractFileName(), temFolder);
//            ossService.download(orderContractInfo.getApBucketName(), orderContractInfo.getApContractFileName(), temFolder);
            temFileList.add(tempFile);
        }
        // 2.打包zip文件
        try {
            ZipUtils.genZip(temFileList, zipFileName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return zipFileName;
    }
}
