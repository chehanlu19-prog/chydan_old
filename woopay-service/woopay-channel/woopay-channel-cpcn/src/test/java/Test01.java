import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600.ImageInfo;
import com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600.PhotoCollectReqBody;
import com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600.PhotoCollectRequest;
import com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611.CardBindReqBody;
import com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611.CardBindRequest;
import com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601.Corporation;
import com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601.ShareholderPart;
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
    public void test4600() throws Exception {
        //4600-影硬件采集
        String url = "https://test.cpcn.com.cn/Gateway4File/InterfaceII";
        PhotoCollectReqBody postReqBody = new PhotoCollectReqBody();
        postReqBody.setInstitutionID("007441");
        postReqBody.setTxSN(GUIDGenerator.genGUID());
        postReqBody.setBusinessType("10");
        postReqBody.setUserType("11");
        postReqBody.setUserID("001");
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setImageType("01");
        imageInfo.setImageContent("01");
        ArrayList<ImageInfo> imageInfoList =  new ArrayList<>();
        imageInfoList.add(imageInfo);
        postReqBody.setImageInfoList(imageInfoList);
        log.info("请求参数{}", JSONUtil.toJsonStr(postReqBody));
        PhotoCollectRequest photoCollectRequest = new PhotoCollectRequest(postReqBody,url);
        String result = sendService.execute(photoCollectRequest);

    }

    @Test
    public void test4601() throws Exception {
        //4600-影硬件采集
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        openAccountReqBody openAccountReqBody = new openAccountReqBody();
        openAccountReqBody.setInstitutionID("007441");
        openAccountReqBody.setTxSN(GUIDGenerator.genGUID());
        openAccountReqBody.setBusinessType("10");
        openAccountReqBody.setUserType("11");
        openAccountReqBody.setUserID("001");
        Corporation corporation = new Corporation();
        corporation.setConsigneeName("aaa");
        ShareholderPart shareholderPart = new ShareholderPart();
        shareholderPart.setShareholderName("aaa");
        shareholderPart.setShCredentialNumber("11111");
        ArrayList<ShareholderPart> shareholderPartArrayList =  new ArrayList<>();
        shareholderPartArrayList.add(shareholderPart);
        corporation.setShareholderPartsList(shareholderPartArrayList);
        openAccountReqBody.setCorporation(corporation);
        log.info("请求参数{}", JSONUtil.toJsonStr(openAccountReqBody));
        openAccountRequest openAccountRequest = new openAccountRequest(openAccountReqBody,url);
        String result = sendService.execute(openAccountRequest);

    }

    @Test
    public void test4611() throws Exception {
        //4600-影硬件采集
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        CardBindReqBody cardBindReqBody = new CardBindReqBody();
        cardBindReqBody.setInstitutionID("007441");
        cardBindReqBody.setBindingTxSN(GUIDGenerator.genGUID());
        cardBindReqBody.setUserID("001");
        log.info("请求参数{}", JSONUtil.toJsonStr(cardBindReqBody));
        CardBindRequest cardBindRequest = new CardBindRequest(cardBindReqBody,url);
        String result = sendService.execute(cardBindRequest);

    }

}
