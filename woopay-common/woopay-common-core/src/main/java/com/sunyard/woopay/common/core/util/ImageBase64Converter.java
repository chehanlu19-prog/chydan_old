package com.sunyard.woopay.common.core.util;

import cn.hutool.core.io.FileUtil;
import sun.misc.BASE64Decoder;

import java.io.*;
import java.util.Base64;

/**
 * @author daoq.c
 * @description 图片文件与Base64互转
 * @createTime 2021/11/25 10:10
 */
public class ImageBase64Converter {

    /**
     * 图片文件内容转换成Base64字符串
     *
     * @param inputStream
     * @return
     */
    public static String convertFileToBase64(InputStream inputStream) {
        byte[] data = null;
        // 读取图片字节数组
        try {
//            InputStream in = new FileInputStream(imgPath);
            data = FileUtils.readInputStream(inputStream);
//            inputStream.read(data);
//            inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 对字节数组进行Base64编码，得到Base64编码的字符串
        return new String(Base64.getEncoder().encode(data));
    }

    /**
     * 将base64字符串，生成文件
     *
     * @param fileBase64String
     * @param filePath
     * @param fileName
     * @return
     */
    public static File convertBase64ToFile(String fileBase64String, String filePath, String fileName) {
        BufferedOutputStream bos = null;
        FileOutputStream fos = null;
        File file = null;
        try {
            File dir = new File(filePath);
            if (!dir.exists() && dir.isDirectory()) {//判断文件目录是否存在
                dir.mkdirs();
            }
            BASE64Decoder decoder = new BASE64Decoder();
            byte[] bfile = decoder.decodeBuffer(fileBase64String);

            file = new File(filePath + File.separator + fileName);
            fos = new FileOutputStream(file);
            bos = new BufferedOutputStream(fos);
            bos.write(bfile);
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (bos != null) {
                try {
                    bos.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        convertBase64ToFile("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", "D:\\data", "abc.jpg");
    }
}
