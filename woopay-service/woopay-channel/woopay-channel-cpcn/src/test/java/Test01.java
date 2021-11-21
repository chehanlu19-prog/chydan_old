import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.agQrPayRef2831.ObjectRequest;
import com.sunyard.woopay.service.channel.cpcn.dto.test.ImageInfo;
import com.sunyard.woopay.service.channel.cpcn.dto.test.Tx4600Request;
import com.sunyard.woopay.service.channel.cpcn.service.SendService;
import com.sunyard.woopay.service.channel.cpcn.service.SignService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import payment.api.util.GUIDGenerator;

import java.util.ArrayList;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 10:18
 */
@Slf4j
@Component
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class Test01 {

    @Autowired
    private SignService signService;

    @Autowired
    private SendService sendService;

    @Test
    public void test1() throws Exception {
        //4600-影硬件采集
        String url = "https://test.cpcn.com.cn/Gateway4File/InterfaceII";
        Tx4600Request tx4600Request = new Tx4600Request();
        tx4600Request.setInstitutionID("007441");
        tx4600Request.setTxSN(GUIDGenerator.genGUID());
        tx4600Request.setBusinessType("10");
        tx4600Request.setUserType("11");
        tx4600Request.setUserID("001");
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setImageType("10");
        imageInfo.setImageContent("01");
        ArrayList<ImageInfo> imageInfoList =  new ArrayList<>();
        imageInfoList.add(imageInfo);
        tx4600Request.setImageInfoList(imageInfoList);
        log.info("请求参数{}", JSONUtil.toJsonStr(tx4600Request));
        ObjectRequest objectRequest = new ObjectRequest(tx4600Request,url);
        String result = sendService.execute(objectRequest);
        log.info("应答信息:{}", result);
    }

}
