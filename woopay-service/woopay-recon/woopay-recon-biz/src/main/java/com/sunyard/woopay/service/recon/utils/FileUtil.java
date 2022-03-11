package com.sunyard.woopay.service.recon.utils;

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
	public boolean saveFileByStream(String filePath, String fileName, InputStream fis){
		FileOutputStream fos = null;
		try {
			byte[] temp = new byte[1024];
			int b;
			fos = new FileOutputStream(new File(filePath+fileName));
			while ((b = fis.read(temp)) != -1) {
				fos.write(temp, 0, b);
				fos.flush();
			}
			fis.close();
			fos.close();
			return true;
		}catch (Exception e){
			e.printStackTrace();
			log.info("解压中金通道对账文件异常："+e);
			return false;
		}
	}

	/**
	 * 解压文件
	 * @param zipFilePath
	 * @param outPutFilePath
	 * @return
	 */
	public List<String> upZip(String zipFilePath, String outPutFilePath) {
		try {
			File zipFile = new File(zipFilePath);
			if (!zipFile.exists()) {
				return null;
			}
			List<String> fileList = new ArrayList<String>();
			ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFilePath), Charset.forName("UTF-8"));
			ZipEntry entry = null;
			File file = null;
			BufferedOutputStream bos = null;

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
			if (zis != null) {
				zis.close();
			}
			if (bos != null) {
				bos.close();
			}
			return fileList;

		}catch (Exception e){
			e.printStackTrace();
			log.info("解压中金通道对账文件异常："+e);
			return null;
		}
	}


}
