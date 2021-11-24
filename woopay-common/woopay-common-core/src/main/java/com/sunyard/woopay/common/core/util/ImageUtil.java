package com.sunyard.woopay.common.core.util;

import sun.misc.BASE64Encoder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;

/**
 * @description: 图片Util
 * @author: jiaB.Jin
 * @create: 2021-11-24 15:02
 **/
public class ImageUtil {

    /**
     * 目录下的文件base64转码
     * @param fileName
     * @return
     */
    public static String getBase64StrOfImg(String fileName) {
        if (fileName == null) {
            return null;
        }
        try {
            FileInputStream stream = new FileInputStream(new File(fileName));
            ByteArrayOutputStream out = new ByteArrayOutputStream(1000);
            byte[] b = new byte[1000];
            for (int n; (n = stream.read(b)) != -1;) {
                out.write(b, 0, n);
            }
            stream.close();
            out.close();
            byte[] bytes = out.toByteArray();
            BASE64Encoder encoder = new BASE64Encoder();
            return encoder.encodeBuffer(bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
