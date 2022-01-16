package com.sunyard.woopay.service.core.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipOutputStream;

import java.io.*;
import java.util.List;

import static cn.hutool.core.bean.BeanUtil.isEmpty;

@Slf4j
public class ZipUtils {

    public static void genZip(List<File> fileList, String zipName) throws Exception{
        if(fileList == null) {
            return;
        }
        if(isEmpty(zipName)) {
			throw new Exception("zip文件名异常");
        }
        ZipOutputStream zos = null;
        try {
            zos = new ZipOutputStream(new FileOutputStream(zipName));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        for(File file : fileList) {
            try {
                zos.putNextEntry(new ZipEntry(file.getName()));
                int len;
                // 定义缓冲区
                byte[] buf = new byte[1024];
                FileInputStream fis = new FileInputStream(file);
                while((len = fis.read(buf)) != -1) {
                    zos.write(buf,0, len);
                }
                fis.close();
                zos.closeEntry();
				file.delete();

            } catch (IOException e) {
                e.printStackTrace();
            }

        }

        if(zos != null) {
            try {
                zos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
}
