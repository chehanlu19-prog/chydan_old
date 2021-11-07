package com.sunyard.woopay.exchange;

import com.sunyard.woopay.common.oss.service.OssService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Description 文件服务器测试
 * @Author : zhangxin
 * @Date : 2021/1/29 16:44
 * @Version : 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayExchangeApplication.class)
public class OssTest {

    @Autowired
    private OssService ossService;

    @Test
    public void uploadFile() {
        ossService.upload("测试文件", "1634564654654");
    }
}
