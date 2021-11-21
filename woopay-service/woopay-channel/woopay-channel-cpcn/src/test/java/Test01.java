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
        imageInfo.setImageType("01");
        imageInfo.setImageInfo("01");
        imageInfo.setImageContent("01");
        ArrayList<ImageInfo> imageInfoList =  new ArrayList<>();
        imageInfoList.add(imageInfo);
        tx4600Request.setImageInfoList(imageInfoList);
        log.info("请求参数{}", JSONUtil.toJsonStr(tx4600Request));
        ObjectRequest objectRequest = new ObjectRequest(tx4600Request,url);
        String result = sendService.execute(objectRequest);

        //String plainMessage = XmlUtils.toXml(tx4600Request);
        //log.info("组装的原始xml报文：{}",plainMessage);
        //// 生成发送报文
        //InteractionDto interactionDto = signService.sign(plainMessage);
        //log.info("生成的发送中金的报文：{}",JSONUtil.toJsonStr(interactionDto));
        //// 请求中金接口
        //String response = HttpUtil.post(url, MapUtils.toMap(interactionDto));
        //// 处理返回数据
        //String data[] = response.split(",");
        //if (ArrayUtil.isEmpty(data)) {
        //    throw new RuntimeException("通道返回数据格式异常");
        //}
        //log.info("======================收到中金系统返回数据:{}", response);
        //String respMessage = data[0];
        //String respSignaure = data[1];
        //String message = signService.decode(respMessage);
        //log.info("返回报文：{}", message);
        //boolean verifyResult = signService.verify(respMessage, respSignaure);
        //if (!verifyResult) {
        //    throw new RuntimeException("返回数据未通过签名验证");
        //}
    }

}
