package com.sunyard.woopay.service.recon.utils;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 20:28
 * @Description: 生成Excel文件
 */
public class ExcelUtil {


    public static void browserDownLoad(HttpServletResponse response,
                                       String fileName,
                                       String[] fieldName,
                                       List<String[]> dataList) throws IOException {
        //1. 创建XSSFWorkbook 文件
        XSSFWorkbook workbook = buildExcel(fieldName, dataList);

        //2. 将文件以流的方式设置到response中
        webBrowserDownload(response, fileName, workbook);
    }


    private static XSSFWorkbook buildExcel(String[] fieldName, List<String[]> dataList) {
        XSSFWorkbook workBook = new XSSFWorkbook();
        // 生成一个表格
        XSSFSheet sheet = workBook.createSheet();

        XSSFRow titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("序号");
        for(int i=0;i<fieldName.length;i++){
            titleRow.createCell(i+1).setCellValue(fieldName[i]);
        }

        //插入需导出的数据
        for(int i=0;i<dataList.size();i++){
            int seqNo = i+1;

            // 第一行是title, 每一行的第一个是序号
            XSSFRow row = sheet.createRow(i+1);
            row.createCell(0).setCellValue(i+1);

            for (int j=0; j<dataList.get(i).length; j++) {
                row.createCell(j+1).setCellValue(dataList.get(i)[j]);
            }
        }

        return workBook;
    }

    private static void webBrowserDownload(HttpServletResponse response, String fileName, XSSFWorkbook workbook) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment;filename="+ URLEncoder.encode(fileName, "utf-8"));
        OutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        outputStream.flush();
        outputStream.close();
    }

    private void buildLocalFile(String fileName,XSSFWorkbook workbook) throws Exception{
        FileOutputStream fos = new FileOutputStream(fileName);
        workbook.write(fos);
        fos.flush();
        fos.close();
    }
}
