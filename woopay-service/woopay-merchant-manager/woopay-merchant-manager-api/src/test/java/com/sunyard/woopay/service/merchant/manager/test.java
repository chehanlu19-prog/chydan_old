package com.sunyard.woopay.service.merchant.manager;


import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class test {
    @Test
    public void getFileList() throws IOException {
//		File dir = new File("D:\\项目\\贵州慧康智云企业支付平台\\电商项目\\trunk\\woopay\\woopay-service\\woopay-merchant-manager\\woopay-merchant-manager-api\\src\\main\\java\\com\\sunyard\\woopay\\service\\virtual\\account\\union\\dto\\transaction");
//		File dir = new File("D:\\项目\\贵州慧康智云企业支付平台\\电商项目\\trunk\\woopay\\woopay-service\\woopay-merchant-manager\\woopay-account-biz\\src\\main\\java\\com\\sunyard\\woopay\\service\\virtual\\account\\union\\service\\impl");
        File dir = new File("D:\\项目\\贵州慧康智云企业支付平台\\电商项目\\trunk\\woopay\\woopay-service\\woopay-merchant-manager\\woopay-account-biz\\src\\test\\java\\com\\sunyard\\woopay\\service\\virtual\\account\\union");
        File[] files = dir.listFiles();
        for (int i = 0; i < files.length; i++) {
            String fileName = files[i].getName();

            String strFileName = files[i].getAbsolutePath();
            System.out.println(strFileName);
            rewrite(strFileName);

        }
    }

    public void rewrite(String fileName) throws IOException {

        String content = FileUtils.readFileToString(new File(fileName));
        System.out.println("读取到文件-----------" + content);
        String exchange = exchange(content, " ");// ","分割符
        FileUtils.writeStringToFile(new File(fileName), exchange);
        System.out.println("写入到文件-----------" + exchange);
    }

    public static String exchange(String sourceStr, String spearator) {
        StringBuilder sb = new StringBuilder();
        if (sourceStr.indexOf(spearator) > 0) {
            String[] split = sourceStr.split(spearator);
            Arrays.stream(split).forEach(word -> {
                StringBuilder sb1 = parseStr(word);
                sb1.append(spearator);
                sb.append(sb1);
            });
        } else {
            StringBuilder sb1 = parseStr(sourceStr);
            sb1.append(spearator);
            sb.append(sb1);
        }
        return sb.substring(0, sb.lastIndexOf(spearator)).toString();
    }

    public static StringBuilder parseStr(String str) {
        if ("_".equals(str.charAt(0))) {
            str = str.substring(1);
        } else if ("_".equals(str.charAt(str.length() - 1))) {
            str = str.substring(0, str.length() - 1);
        }

        StringBuilder sb1 = new StringBuilder();
        String[] s = str.split("_");
        sb1.append(s[0]);
        for (int i = 1; i < s.length; i++) {
            char c = s[i].charAt(0);
            if (c >= 97) {
                c -= 32;
            }
            // 使用StringBuilder 是为了避免一个单词中出现相同字母的情况
            StringBuilder tmpsb = new StringBuilder(s[i]);
            tmpsb.replace(0, 1, String.valueOf(c));
//                    s[i] = s[i].replace(s[i].charAt(0),c);
            sb1.append(tmpsb);
        }

        return sb1;
    }

}
