import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import payment.api.tx.payroll.Tx4600Request;
import payment.api.util.GUIDGenerator;
import payment.api.vo.ImageInfo;

import java.util.ArrayList;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/11/21 17:57
 */
@Slf4j
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class Tx4600Test {

    @Autowired
    private TxnSendService txnSendService;

    @Test
    public void tx4600() throws Exception {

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
        ArrayList<ImageInfo> imageInfoList = new ArrayList<>();
        imageInfoList.add(imageInfo);
        tx4600Request.setImageInfoList(imageInfoList);
        String responseMsg = txnSendService.execute(url, tx4600Request);
    }
}
