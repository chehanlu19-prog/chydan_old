import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600.ImageInfo;
import com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600.PhotoCollectReqBody;
import com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600.PhotoCollectRequest;
import com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611.CardBindReqBody;
import com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611.CardBindRequest;
import com.sunyard.woopay.service.channel.cpcn.dto.cardBind4613.CardBindConfReqBody;
import com.sunyard.woopay.service.channel.cpcn.dto.cardBind4613.CardBindConfRequest;
import com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601.Individual;
import com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601.Retailer;
import com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601.openAccountReqBody;
import com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601.openAccountRequest;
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
import sun.misc.BASE64Encoder;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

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
    public void test4600() throws Exception {
        //4600-影硬件采集
        String url = "https://test.cpcn.com.cn/Gateway4File/InterfaceII";
        PhotoCollectReqBody postReqBody = new PhotoCollectReqBody();
        postReqBody.setInstitutionID("007441");
        postReqBody.setTxSN(GUIDGenerator.genGUID());//202111211724180132744288257
        postReqBody.setBusinessType("10");
        postReqBody.setUserType("11");
        postReqBody.setUserID("001");
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setImageType("01");
        imageInfo.setImageType("10");

        InputStream in = null;
        byte[] data = null;
        try {
            in = new FileInputStream("C:\\Users\\zhix.huang\\Pictures\\aa.png");  //路径
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 对字节数组Base64编码
        BASE64Encoder encoder = new BASE64Encoder();
        String str = encoder.encode(data).trim().replaceAll("\n", "").replaceAll("\r", "");

        imageInfo.setImageContent(str);
        postReqBody.setImageInfoList(imageInfo);
        log.info("请求参数{}", JSONUtil.toJsonStr(postReqBody));
        PhotoCollectRequest photoCollectRequest = new PhotoCollectRequest(postReqBody,url);
        String result = sendService.execute(photoCollectRequest);
        log.info("应答信息:{}", result);
    }


    @Test
    public void test4611() throws Exception {
        //4600-绑卡
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        CardBindReqBody cardBindReqBody = new CardBindReqBody();
        cardBindReqBody.setInstitutionID("007441");
        cardBindReqBody.setBindingTxSN(GUIDGenerator.genGUID()); //202111221018544625460140819
        cardBindReqBody.setUserID("001");
        cardBindReqBody.setAcceptanceConfirmType("1011111");
        cardBindReqBody.setBankCardType("10");
        cardBindReqBody.setOperationFlag("10");
        cardBindReqBody.setBindingWay("10");
        cardBindReqBody.setBankAccountType("11");
        cardBindReqBody.setBankAccountName("邮政");
        cardBindReqBody.setBankAccountNumber("6255861839201749174");
        cardBindReqBody.setBankPhoneNumber("18362918308");
        cardBindReqBody.setCredentialType("0");
        cardBindReqBody.setCredentialNumber("620444199709071914");
        cardBindReqBody.setBranchName("邮政银行");
        log.info("请求参数{}", JSONUtil.toJsonStr(cardBindReqBody));
        CardBindRequest cardBindRequest = new CardBindRequest(cardBindReqBody,url);
        String result = sendService.execute(cardBindRequest);

    }

    @Test
    public void test4613() throws Exception {
        //4613-绑卡确认
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        CardBindConfReqBody cardBindConfReqBody = new CardBindConfReqBody();
        cardBindConfReqBody.setInstitutionID("007441");
        cardBindConfReqBody.setTxSN("202111221018544625460140819");
        cardBindConfReqBody.setVerifyWay("10");
        cardBindConfReqBody.setSMSCode("134679");
        log.info("请求参数{}", JSONUtil.toJsonStr(cardBindConfReqBody));
        CardBindConfRequest cardBindConfRequest = new CardBindConfRequest(cardBindConfReqBody,url);
        String result = sendService.execute(cardBindConfRequest);

    }

    @Test
    public void test4601() throws Exception {
        //4600-开户
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        openAccountReqBody openAccountReqBody = new openAccountReqBody();
        openAccountReqBody.setInstitutionID("007441");
        openAccountReqBody.setTxSN(GUIDGenerator.genGUID());
        openAccountReqBody.setUserID("001");
        openAccountReqBody.setImageCollectionTxSN("202111221018544625460140819");
        openAccountReqBody.setBusinessType("10");
        openAccountReqBody.setUserType("11");
        openAccountReqBody.setAcceptanceConfirmType("1011111");
        openAccountReqBody.setAccountLevel("1");
        Individual individual = new Individual();
        individual.setPhoneNumber("18362918308");
        individual.setUserName("张三");
        individual.setCredentialType("0");
        individual.setCredentialNumber("620444199709071914");
        individual.setIndEmail("123@qq.com");
        individual.setIndAddress("浙江省杭州市锦江区江南大道");
        Retailer retailer = new Retailer();
        retailer.setManagerName("张三");
        retailer.setManagerCredentialNumber("620444199709071914");
        retailer.setManagerCredentialType("0");
        retailer.setManagerIssDate("20190809");
        retailer.setManagerExpiryDate("20991231");
        retailer.setManagerContactNumber("18362918308");
        retailer.setRetailerRegNumber("000001");
        retailer.setRetailerName("张三");
        retailer.setRetailerFormation("10");
        openAccountReqBody.setIndividual(individual);
        openAccountReqBody.setRetailer(retailer);
        log.info("请求参数{}", JSONUtil.toJsonStr(openAccountReqBody));
        openAccountRequest openAccountRequest = new openAccountRequest(openAccountReqBody,url);
        String result = sendService.execute(openAccountRequest);

    }



}
