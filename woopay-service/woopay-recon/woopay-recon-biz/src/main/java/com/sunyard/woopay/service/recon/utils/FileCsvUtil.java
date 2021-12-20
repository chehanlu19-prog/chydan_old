package com.sunyard.woopay.service.recon.utils;

import java.io.*;
import java.util.List;

/**
 * 对账单文件
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
public class FileCsvUtil {

    /**
     * csv格式
     * @param exportData
     * @param outPutPath
     * @param fileName
     * @param titles
     * @param transDate
     * @param organtId
     * @return
     */
    public static File createCsvFile(List<List<String>> exportData, String outPutPath, String fileName, String titles, String transDate, String organtId) {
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
            csvFileOutputStream.write("业务明细");
            csvFileOutputStream.newLine();
            // 商户号
            csvFileOutputStream.write("#机构编号:["+organtId+"]");
            csvFileOutputStream.newLine();
            // 交易日期范围
            csvFileOutputStream.write("#起始日期:["+transDate+"] 终止日期:["+transDate+"]");
            csvFileOutputStream.newLine();
            csvFileOutputStream.write("#----------------------------------------------业务明细列表---------------------------------------------");
            csvFileOutputStream.newLine();
//            csvFileOutputStream.write("交易日期,交易时间,商户号,商户订单号,平台订单号,订单标题,总金额（元）,平台手续费（元）,通道手续费（元）,实收金额（元）,交易类型,交易状态,业务渠道,业务场景,业务类型");
            csvFileOutputStream.write(titles);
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
}
