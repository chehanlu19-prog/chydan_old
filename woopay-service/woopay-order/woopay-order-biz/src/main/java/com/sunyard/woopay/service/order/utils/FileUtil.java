package com.sunyard.woopay.service.order.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Description:文件相关工具类
 * User: li.xiang
 * Date:2022/3/10 15:38
 */
@Slf4j
@Component
public class FileUtil {

	/**
	 * 保存文件
	 * @param filePath
	 * @param fileName
	 * @param fis
	 */
	public boolean saveFileByStream(String filePath, String fileName, InputStream fis) {
		FileOutputStream fos = null;
		try {
			byte[] temp = new byte[1024];
			int b;
			fos = new FileOutputStream(new File(filePath+fileName));
			while ((b = fis.read(temp)) != -1) {
				fos.write(temp, 0, b);
				fos.flush();
			}


			return true;
		}catch (Exception e){
			
			log.info("解压合同文件异常："+e);
			return false;
		}finally {
			if (fis != null){
				try {
					fis.close();
				} catch (IOException e) {

				}finally {
					if (fos != null){
						try {
							fos.close();
						} catch (IOException e) {
							log.error("关流异常，{}",e.getMessage());
						}
					}
				}
			}
		}
	}

	/**
	 * 解压文件
	 * @param zipFilePath
	 * @param outPutFilePath
	 * @return
	 */
	public List<String> upZip(String zipFilePath, String outPutFilePath)  {
		ZipInputStream zis = null;
		BufferedOutputStream bos = null;
		try {
			File zipFile = new File(zipFilePath);
			if (!zipFile.exists()) {
				return null;
			}
			List<String> fileList = new ArrayList<String>();
			 zis = new ZipInputStream(new FileInputStream(zipFilePath), Charset.forName("UTF-8"));
			ZipEntry entry = null;
			File file = null;


			while ((entry = zis.getNextEntry()) != null && !entry.isDirectory()) {
				file = new File(outPutFilePath, entry.getName());
				if (!file.exists()) {
					(new File(file.getParent())).mkdirs();
				}
				bos = new BufferedOutputStream(new FileOutputStream(file));
				int n;
				byte[] bytes = new byte[1024];
				while ((n = zis.read(bytes)) != -1) {
					bos.write(bytes, 0, n);
				}
				bos.flush();
				fileList.add(file.getAbsolutePath());
			}

			return fileList;

		}catch (Exception e){
			
			log.info("解压合同文件异常："+e);
			return null;
		}finally {
			if (bos != null){
				try {
					bos.close();
				} catch (IOException e) {
					log.error("关流异常，{}",e.getMessage());
				}finally {
					if (zis != null){
						try {
							zis.close();
						} catch (IOException e) {
							log.error("关流异常，{}",e.getMessage());
						}
					}
				}
			}
		}
	}


}
