package com.sunyard.woopay.test;

import cn.hutool.core.io.FileUtil;

import java.util.Base64;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/12 16:23
 */
public class Face {

    public static void main(String[] args) {
        // 将图片转为base64
        byte[] bytes = FileUtil.readBytes("F:\\data\\test.jpg");
        String value = Base64.getEncoder().encodeToString(bytes);
        System.out.println("value:" + value);
    }
}
