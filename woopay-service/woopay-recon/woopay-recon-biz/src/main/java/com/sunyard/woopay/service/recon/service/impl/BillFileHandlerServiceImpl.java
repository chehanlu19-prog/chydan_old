package com.sunyard.woopay.service.recon.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.GateBankEnum;
import com.sunyard.woopay.common.core.constant.enums.GateChnTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.FileUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.RefOrdLog;
import com.sunyard.woopay.service.recon.dto.BillCreateRequestDto;
import com.sunyard.woopay.service.recon.entity.BoaFileRecord;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.BillFileHandlerService;
import com.sunyard.woopay.service.recon.service.BoaFileRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 20:28
 * @Description: 对账文件生成
 */
@Slf4j
@Service
public class BillFileHandlerServiceImpl implements BillFileHandlerService {

    @Autowired
    private OssService ossService;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Value("${billFilePutPath}")
    private String billFilePutPath;

    @Value("${billFileZipPath}")
    private String billFileZipPath;

    @Value("${billFileBucketName}")
    private String billFileBucketName;

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired
    private BoaFileRecordService boaFileRecordService;

    /**
     * 创建生成对账文件
     * @param bizSysInfo
     * @param billCreateRequestDto
     */
    @Async
    @Override
    public void createBillFile(BizSysInfo bizSysInfo, BillCreateRequestDto billCreateRequestDto) {
        try {
            String bizSysId = bizSysInfo.getBizSysId();
            String boaDate = billCreateRequestDto.getBoaDate();
            // 获取对账日业务系统下产生交易的所有收款商户
            R result = woopayOrderFeign.queryMerchant(bizSysId, boaDate, SecurityConstants.FROM_IN);
            log.info("查询收款商户，应答数据：{}", JSONObject.toJSON(result));
            if(result.getCode()==1 || null==result.getData()){
                throw new RuntimeException("查询收款商户失败");
            }

            // 删除文件存放目录
            log.info("预清空删除对账单文件存放临时目录：{}", billFilePutPath);
            FileUtils.deleteDir(billFilePutPath);
            String fileTempPath = new StringBuffer(billFilePutPath).toString();
            // 创建商户对账单文件生成存放目录
            File fileFolder = new File(fileTempPath);
            if (!fileFolder.exists()) {
                fileFolder.mkdir();
            }
            log.info("开始进行对账文件生成，按商户维度");
            List<String> merchants = JSON.parseArray(JSON.toJSONString(result.getData()), String.class);
            for(int i=0; i<merchants.size(); i++){
                String merchantId = merchants.get(i);
                // 获取组建对账单文件内容
                List<List<String>> exportData = builBillFileData(bizSysId, merchantId, boaDate);
                log.info("创建生成对账文件，商户号：{}，对账日期：{}", merchantId, boaDate);
                String fileName = bizSysId + "_" + merchantId + "_" + boaDate + "_业务明细.csv";
                File file = createCSVFile(exportData, fileTempPath, fileName, boaDate, merchantId);

                log.info("上传对账文件到文件服务器，记录对账文件生成记录");
                uploadFileSystem(file, fileName);
                updateOrSaveBillFileRecord(fileName, bizSysId, boaDate, merchantId);
            }

            // 判断商户对账单文件生成存放目录下，是否有生成文件，如果有就压缩到业务系统文件夹中
            if(fileFolder.isDirectory()){
                String[] filelist = fileFolder.list();
                if (filelist.length > 0) {
                    log.info("统一压缩商户对账单文件，到业务系统文件夹下进行打包处理");
                    FileUtils.deleteDir(billFileZipPath);
                    // 创建压缩所有商户对账单文件存放目录
                    File zipfileFolder = new File(billFileZipPath);
                    if (!zipfileFolder.exists()) {
                        zipfileFolder.mkdir();
                    }
                    String fileName = bizSysId + "_" + boaDate + ".zip";
                    File destFile = new File(billFileZipPath + File.separator + fileName);
                    FileUtils.tar(fileFolder, destFile);

                    log.info("上传对账文件到文件服务器，记录对账文件生成记录");
                    uploadFileSystem(destFile, fileName);
                    updateOrSaveBillFileRecord(fileName, bizSysId, boaDate, "/");
                }
            }

        } catch (Exception e) {
            log.error("对账单文件创建生成失败：", e);
        }
    }

    /**
     * 更新新增对账文件生成记录
     * @param fileName
     * @param bizSysId
     * @param boaDate
     * @param merchantId
     */
    private void updateOrSaveBillFileRecord(String fileName, String bizSysId, String boaDate, String merchantId) {
        BoaFileRecord boaFileRecord = boaFileRecordService.getOne(
                Wrappers.<BoaFileRecord>lambdaQuery()
                        .eq(BoaFileRecord::getBizSysId, bizSysId)
						.eq(BoaFileRecord::getBizUserId, merchantId)
                        .eq(BoaFileRecord::getBoaDate, boaDate));
        if(null != boaFileRecord){
            // 更新
            boaFileRecord.setBucketName(billFileBucketName);
            boaFileRecord.setFileName(fileName);
            LocalDateTime currentTime = LocalDateTime.now();
            boaFileRecord.setUpdateTime(currentTime);
            boaFileRecordService.updateById(boaFileRecord);
        } else {
            // 新增
            boaFileRecord = new BoaFileRecord();
            boaFileRecord.setId(sequence.nextNo());
            boaFileRecord.setBizSysId(bizSysId);
            boaFileRecord.setBizUserId(merchantId);
            boaFileRecord.setBoaDate(boaDate);
            boaFileRecord.setBucketName(billFileBucketName);
            boaFileRecord.setFileName(fileName);
            LocalDateTime currentTime = LocalDateTime.now();
            boaFileRecord.setCreateTime(currentTime);
            boaFileRecord.setUpdateTime(currentTime);
            boaFileRecordService.save(boaFileRecord);
        }
    }

    /**
     * 上传对账生成文件，至文件服务器
     * @param billFile
     */
    private void uploadFileSystem(File billFile, String fileName) {

        log.info("开始上传对账文件[{}]，至文件服务器》bucketName[{}]", fileName, billFileBucketName);
        boolean result = ossService.upload(billFileBucketName, fileName, billFile);
        if(! result){
            throw new BoaException(BizException.UPLOAD_FILE_SERVICE_FAIL);
        }
    }

    /**
     * 获取对账文件内容
     * @param bizSysId
     * @param boaDate
     * @param merchantId
     * @return
     */
    private List<List<String>> builBillFileData(String bizSysId, String merchantId, String boaDate) {
        List<List<String>> exportData = new ArrayList<>();
        // 支付订单
        handlerMchPayOrdLogs(bizSysId, merchantId, boaDate, exportData);
        // 退款订单
        handlerRefundOrdLogs(bizSysId, merchantId, boaDate, exportData);
        return exportData;
    }


    /**
     * 处理商户支付订单
     * @param bizSysId
     * @param merchantId
     * @param boaDate
     * @param list
     * @return
     */
    public List<List<String>> handlerMchPayOrdLogs(String bizSysId, String merchantId, String boaDate, List<List<String>> list) {
        R result = woopayOrderFeign.countPayOrder(bizSysId, merchantId, boaDate, SecurityConstants.FROM_IN);
        if(result.getCode() == 1 || null == result.getData()){
            log.error("获取平台支付对账订单总记录失败");
            throw new BoaException(BizException.PLAT_BILLDATA_ACHIEVE_FAIL);
        }
        int count = Integer.valueOf(result.getData().toString());
        // 批量处理商户订单数据
        for(int i=0; i<count; i+=500){
            R respPayOrder = woopayOrderFeign.pageQueryPayOrder(500, i, bizSysId, merchantId, boaDate, SecurityConstants.FROM_IN);
            if(respPayOrder.getCode() == 1 && respPayOrder.getData() == null){
                log.error("获取平台支付对账订单数据失败：{}", JSONObject.toJSON(respPayOrder));
                throw new RuntimeException("获取平台支付对账订单数据失败");
            }
            // 返回结果成功，并且有返回数据
            JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respPayOrder.getData()));
            jsonArray.stream().forEach(obj -> {
                // 解析数据
                String jsonObject = JSON.toJSONString(obj);
                MchOrdLog mchOrdLog= JSONObject.parseObject(jsonObject, MchOrdLog.class);
                // "交易时间,业务系统,商户号,商户订单号,订单金额（元）,交易类型,交易状态,交易渠道,交易方式,平台交易号"
                List<String> mchOrdLogList = new ArrayList<>();
                /*DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                String localTime = df.format(mchOrdLog.getCrtTime());*/
                mchOrdLogList.add(DateUtils.date2Str(mchOrdLog.getCrtTime()));
                mchOrdLogList.add(mchOrdLog.getBizSysId());
                mchOrdLogList.add(mchOrdLog.getMerchantId());
                mchOrdLogList.add(mchOrdLog.getMchOrdId());
                mchOrdLogList.add(mchOrdLog.getOrdAmt().toString());
                mchOrdLogList.add("支付");
                /*mchOrdLogList.add(TradeStatusEnum.get(mchOrdLog.getTxnStatus()).getMsg());
                mchOrdLogList.add(GateChnTypeEnum.get(mchOrdLog.getGateChnId()).getMsg());
                mchOrdLogList.add(GateBankEnum.get(mchOrdLog.getGateBankId()).getMsg());*/
                if(null == TradeStatusEnum.get(mchOrdLog.getTxnStatus())){
                    mchOrdLogList.add(mchOrdLog.getTxnStatus());
                } else {
                    mchOrdLogList.add(TradeStatusEnum.get(mchOrdLog.getTxnStatus()).getMsg());
                }
                if(null == GateChnTypeEnum.get(mchOrdLog.getGateChnId())){
                    mchOrdLogList.add(mchOrdLog.getGateChnId());
                } else {
                    mchOrdLogList.add(GateChnTypeEnum.get(mchOrdLog.getGateChnId()).getMsg());
                }
                if(null == GateBankEnum.get(mchOrdLog.getGateBankId())){
                    mchOrdLogList.add(mchOrdLog.getGateBankId());
                } else {
                    mchOrdLogList.add(GateBankEnum.get(mchOrdLog.getGateBankId()).getMsg());
                }
                mchOrdLogList.add(mchOrdLog.getId());
                list.add(mchOrdLogList);
            });
        }
        return list;
    }

    /**
     * 处理商户支付订单
     * @param bizSysId
     * @param merchantId
     * @param boaDate
     * @param list
     * @return
     */
    public List<List<String>> handlerRefundOrdLogs(String bizSysId, String merchantId, String boaDate, List<List<String>> list) {

        R result = woopayOrderFeign.countRefundOrder(bizSysId, merchantId, boaDate, SecurityConstants.FROM_IN);
        if(result.getCode() == 1 || null == result.getData()){
            log.error("获取平台退款对账订单总记录失败");
            throw new BoaException(BizException.PLAT_BILLDATA_ACHIEVE_FAIL);
        }
        int count = Integer.valueOf(result.getData().toString());
        // 批量处理商户订单数据
        for(int i=0; i<count; i+=500){
            R respPayOrder = woopayOrderFeign.pageQueryRefundOrder(500, i, bizSysId, merchantId, boaDate, SecurityConstants.FROM_IN);
            if(respPayOrder.getCode() == 1 && respPayOrder.getData() == null){
                log.error("获取平台退款对账订单数据失败：{}", JSONObject.toJSON(respPayOrder));
                throw new RuntimeException("获取平台退款对账订单数据失败");
            }
            // 返回结果成功，并且有返回数据
            JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respPayOrder.getData()));
            jsonArray.stream().forEach(obj -> {
                // 解析数据
                String jsonObject = JSON.toJSONString(obj);
                RefOrdLog refOrdLog = JSONObject.parseObject(jsonObject, RefOrdLog.class);
                // "交易时间,业务系统,商户号,商户订单号,订单金额（元）,交易类型,交易状态,交易渠道,交易方式,平台交易号"
                List<String> refOrdLogList = new ArrayList<>();
                DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                String localTime = df.format(refOrdLog.getCrtTime());
                refOrdLogList.add(localTime);
                refOrdLogList.add(refOrdLog.getBizSysId());
                refOrdLogList.add(refOrdLog.getBizUsrId());
                refOrdLogList.add(refOrdLog.getReqRefOrdId());
                refOrdLogList.add(refOrdLog.getRefAmt().toString());
                refOrdLogList.add("退款");
                if(null == TradeStatusEnum.get(refOrdLog.getTxnStatus())){
                    refOrdLogList.add(refOrdLog.getTxnStatus());
                } else {
                    refOrdLogList.add(TradeStatusEnum.get(refOrdLog.getTxnStatus()).getMsg());
                }
                if(null == GateChnTypeEnum.get(refOrdLog.getGateChnId())){
                    refOrdLogList.add(refOrdLog.getGateChnId());
                } else {
                    refOrdLogList.add(GateChnTypeEnum.get(refOrdLog.getGateChnId()).getMsg());
                }
                if(null == GateBankEnum.get(refOrdLog.getGateBankId())){
                    refOrdLogList.add(refOrdLog.getGateBankId());
                } else {
                    refOrdLogList.add(GateBankEnum.get(refOrdLog.getGateBankId()).getMsg());
                }
                refOrdLogList.add(refOrdLog.getId());
                list.add(refOrdLogList);
            });
        }
        return list;
    }

    /**
     * 创建对账单文件
     * @param exportData
     * @param outPutPath
     * @param fileName
     * @param transDate
     * @return
     */
    public static File createCSVFile(List<List<String>> exportData, String outPutPath, String fileName, String transDate, String merchantId) {
        File csvFile = null;
        BufferedWriter csvFileOutputStream = null;
        try {
//            outPutPath = outPutPath+ File.separator + merchantId;
            csvFile = new File(outPutPath);
            File parent = csvFile.getParentFile();
            if (parent != null && !parent.exists()) {
                csvFile.mkdirs();
            }
            //定义文件名格式并创建
            csvFile = File.createTempFile(fileName, ".csv", csvFile);
            System.out.println("csvFile：" + csvFile);
            // UTF-8使正确读取分隔符","
            csvFileOutputStream = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(
                    csvFile), "UTF-8"), 1024);
            // 标题说明
            csvFileOutputStream.write("#支付对账系统交易业务明细");
            csvFileOutputStream.newLine();
            // 交易日期范围
            csvFileOutputStream.write("#起始日期:["+transDate+"] 终止日期:["+transDate+"]");
            csvFileOutputStream.newLine();
            csvFileOutputStream.write("#----------------------------------------------业务明细列表---------------------------------------------");
            csvFileOutputStream.newLine();
            csvFileOutputStream.write("交易时间,业务系统,商户号,商户订单号,订单金额（元）,交易类型,交易状态,交易渠道,交易方式,平台交易号");
            csvFileOutputStream.newLine();
            // 写入文件内容
            for(int i=0; i<exportData.size(); i++){
                List<String> row = exportData.get(i);
                for(int j=0; j<row.size(); j++){
                    String cell = row.get(j);
                    csvFileOutputStream.write( "`"+cell);
                    if(j != (row.size()-1)){
                        csvFileOutputStream.write(",");
                    }
                }
                csvFileOutputStream.newLine();
            }
            csvFileOutputStream.write("#---------------------------------------------业务明细列表结束------------------------------------------");
            csvFileOutputStream.flush();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                csvFileOutputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return csvFile;
    }

    /*public static void main(String[] args) {
//        CsvUtils test = new CsvUtils();
//        test.deleteDirectory("E:\\xiazai");
        List<List<String>> list = new ArrayList<>();
        List<String> strs = new ArrayList<>();
        strs.add("20210721");
        strs.add("0001");
        strs.add("20210001");
        strs.add("2021072100000012");
        strs.add("0.5");
        strs.add("支付");
        strs.add("成功");
        strs.add("中金支付宝");
        strs.add("APP");
        strs.add("EPAY2021072100000012");
        list.add(strs);

        List<String> strs1 = new ArrayList<>();
        strs1.add("20210721");
        strs1.add("0001");
        strs1.add("20210001");
        strs1.add("2021072100000012");
        strs1.add("0.5");
        strs1.add("退款");
        strs1.add("成功");
        strs1.add("中金支付宝");
        strs1.add("APP");
        strs1.add("EPAY2021072100000012");
        list.add(strs1);
        File file =  createCSVFile(list,"D:\\sunyard","asert","20181102");
//        System.out.println(file.getPath());
        FileUtils.tar(new File("D:\\test"), new File("D:\\sunyardzip.zip"));

    }*/
}
