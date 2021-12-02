package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.oss.service.OssService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashMap;
import java.util.Map;

@ExtendWith(SpringExtension.class)
@SpringBootTest
public class OssTest {

    @Test
    public void test() {
        /*File file = new File("D:\\微信图片_20211028151837.png");
        boolean result = ossService.upload("test123456", file);*/

        String apiUrl = "http://127.0.0.1:9002/open/test";
        Map<String, String> request = new HashMap<>();
        request.put("filePath", "D:\\微信图片_20211028151837.png");
        request.put("fileName", "CAODQ");
        String respMsg = HttpTools.doPost( apiUrl ,  JSON.toJSONString(request) );
        System.out.println("result:" + respMsg);
    }

    public static void main(String[] args) {
        String apiUrl = "http://127.0.0.1:9002/open/test";
        Map<String, String> request = new HashMap<>();
        request.put("filePath", "D:\\微信图片_20211028151837.png");
        request.put("fileName", "CAODQ");
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println("result:" + respMsg);
    }
}
