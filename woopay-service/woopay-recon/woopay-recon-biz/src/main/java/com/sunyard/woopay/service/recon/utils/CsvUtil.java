package com.sunyard.woopay.service.recon.utils;

import java.io.*;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 20:28
 * @Description: 生成CSV文件
 */
public class CsvUtil {

	/**
	 * CSV文件生成方法
	 * @param head 文件头
	 * @param dataList 数据列表
	 * @param outPutPath 文件输出路径
	 * @param filename 文件名
	 * @return
	 */
	public static File createCSVFile(List<String> head, List<List<String>> dataList, String outPutPath, String filename) {

		File csvFile = null;
		BufferedWriter csvWtriter = null;
		try {
			csvFile = new File(outPutPath + File.separator + filename + ".csv");
			File parent = csvFile.getParentFile();
			if (parent != null && !parent.exists()) {
				parent.mkdirs();
			}
			csvFile.createNewFile();
			// GB2312使正确读取分隔符","
			csvWtriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(
					csvFile), "GB2312"), 1024);
			// 写入文件头部
			writeHeadRow(head, csvWtriter);
			// 写入文件内容
			for (List<String> row : dataList) {
				writeBodyRow(row, csvWtriter);
			}
			csvWtriter.flush();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				csvWtriter.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return csvFile;
	}

	/**
	 * 写一行数据方法
	 * @param row
	 * @param csvWriter
	 * @throws IOException
	 */
	private static void writeHeadRow(List<String> row, BufferedWriter csvWriter) throws IOException {
		// 写入文件头部（可定义文件头样式，当前版本不支持）
		for(int j=0;j<row.size();j++){
			String cell=row.get(j);
			csvWriter.write(cell);
			if(j!=(row.size()-1)){
				csvWriter.write(",");
			}
		}
		csvWriter.newLine();
	}

	/**
	 * 写一行数据方法
	 * @param row
	 * @param csvWriter
	 * @throws IOException
	 */
	private static void writeBodyRow(List<String> row, BufferedWriter csvWriter) throws IOException {
		for(int i=0;i<row.size();i++){
			String cell=row.get(i);
			StringBuffer sb = new StringBuffer();
			String rowStr = sb.append("`").append(cell).toString();
			csvWriter.write(rowStr);
			if(i!=(row.size()-1)){
				csvWriter.write(",");
			}
		}
		csvWriter.newLine();
	}

}
