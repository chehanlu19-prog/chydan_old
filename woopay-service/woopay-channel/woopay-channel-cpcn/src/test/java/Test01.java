import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.controller.OpenAccountController;
import com.sunyard.woopay.service.channel.cpcn.manager.OpenAccountManage;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.dto.request.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

import java.util.ArrayList;
import java.util.Base64;

/**
 * @author Nemo
 * @description 通道测试
 * @createTime 2021/7/1 10:18
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class Test01 {

    @Autowired
    private WoopayConfig woopayConfig;

    @Autowired
    private TxnSendService txnSendService;

    @Autowired
    private OpenAccountController openAccountController;

    @Autowired
    private OpenAccountManage openAccountManage;

    @Test
    public void test4600() throws Exception {
        //4600-影硬件采集
        PhotoCopyCollectDto postReqBody = new PhotoCopyCollectDto();
        postReqBody.setTxSN(GUIDGenerator.genGUID());//202111211724180132744288257
        postReqBody.setBusinessType("10");
        postReqBody.setUserType("11");
        postReqBody.setUserID("001");
        ArrayList<ImageInfo> list = new ArrayList<>();
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setImageType("01");
        imageInfo.setImageType("10");
		String imageContent = new String(Base64.getEncoder().encode(FileUtil.readBytes("C:\\Users\\zhix.huang\\Pictures\\b1.png")));
		imageInfo.setImageContent(imageContent);
		list.add(imageInfo);
		postReqBody.setImageInfoList(list);
		log.info("请求参数{}", JSONUtil.toJsonStr(postReqBody));
		String response = HttpUtil.post("http://localhost:9090/cpcn/openaccount/photoCopyCollect", JSONUtil.toJsonStr(postReqBody));
		log.info("应答信息:{}", response);
    }

    @Test
    public void test4611() throws Exception {
        //4600-绑卡
		CardBindDto cardBindDto = new CardBindDto();
		cardBindDto.setBindingTxSN(GUIDGenerator.genGUID()); //202111221600406273980727369
		cardBindDto.setUserID("a001");
		cardBindDto.setAcceptanceConfirmType("1011111");
		cardBindDto.setBankCardType("10");
		cardBindDto.setOperationFlag("10");
		cardBindDto.setBindingWay("20");
		cardBindDto.setBankAccountType("12");
		cardBindDto.setBankAccountName("100");
		cardBindDto.setBankID("100");
		cardBindDto.setBankAccountNumber("6255861839201749110");
		cardBindDto.setBranchName("邮政银行");
		cardBindDto.setProvince("33");
		cardBindDto.setCity("330100");
		cardBindDto.setValidDate("2210");
		cardBindDto.setCVN2("110");
		cardBindDto.setTransferChargeFlag("1");
        //tx4611Request.setNoticeURL(noticeURL);
        //tx4611Request.setPageURL(pageURL);
		cardBindDto.setBankPhoneNumber("18362918308");
		cardBindDto.setCredentialType("0");
		cardBindDto.setCredentialNumber("620444199709071914");
		log.info("请求参数{}", JSONUtil.toJsonStr(cardBindDto));
		String response = HttpUtil.post("http://localhost:9090/cpcn/openaccount/cardBind", JSONUtil.toJsonStr(cardBindDto));
		log.info("应答信息:{}", response);
    }

    @Test
    public void test4613() throws Exception {
        //4613-绑卡确认
		CardBindConfirmDto cardBindConfirmDto = new CardBindConfirmDto();
		cardBindConfirmDto.setTxSN("202112021500337767230402201");
		cardBindConfirmDto.setVerifyWay("20");
        //tx4613Request.setSMSCode("134679");
		cardBindConfirmDto.setAmount("23");
//        tx4613Request.process();
		log.info("请求参数{}", JSONUtil.toJsonStr(cardBindConfirmDto));
		String response = HttpUtil.post("http://localhost:9090/cpcn/openaccount/cardBindConfirm", JSONUtil.toJsonStr(cardBindConfirmDto));
		log.info("应答信息:{}", response);

    }

    @Test
    public void test4616() throws Exception {
        //4613-开户/绑卡查询
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
		AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
		accountOrCardQueryDto.setSourceTxSN("202111221634370841604510802");
		accountOrCardQueryDto.setSourceTxCode("4611");
		accountOrCardQueryDto.setOperationFlag("10");
		accountOrCardQueryDto.setUserType("12");
		log.info("请求参数{}", JSONUtil.toJsonStr(accountOrCardQueryDto));
		String response = HttpUtil.post("http://localhost:9090/cpcn/openaccount/accountOrCardQuery", JSONUtil.toJsonStr(accountOrCardQueryDto));
		log.info("应答信息:{}", response);

    }

    @Test
    public void test4601() throws Exception {
        //4600-开户
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
		OpenAccountDto openAccountDto = new OpenAccountDto();
		openAccountDto.setTxSN(GUIDGenerator.genGUID());
		openAccountDto.setUserID("a001");
        //tx4601Request.setParentUserID("");
		openAccountDto.setUserType("12");
		openAccountDto.setAcceptanceConfirmType("1011111");
		openAccountDto.setAccountLevel("1");
		openAccountDto.setImageCollectionTxSN("202111221713130814205490616");
        //tx4601Request.setNoticeURL(noticeURL);
		openAccountDto.setBusinessType("20");

        //tx4601Request.setPhoneNumber("18362918308");
        //tx4601Request.setUserName("bb");
        //tx4601Request.setCredentialType("0");
        //tx4601Request.setCredentialNumber("620444199709071914");
        //tx4601Request.setIssDate("20190809");
        //tx4601Request.setExpiryDate("20991231");
        //tx4601Request.setIndAddress("浙江省杭州滨江区江南大道");
        //tx4601Request.setIndEmail("123@qq.com");
        //tx4601Request.setCredentialAddress("浙江省杭州滨江区江南大道");
        //tx4601Request.setOccupation("1A");

		openAccountDto.setCorporationName("aaaa");
		openAccountDto.setCorporationShort("aaaa");
		openAccountDto.setCategoryType("201");
		openAccountDto.setCorEmail("123@qq.com");
		openAccountDto.setCorAddress("浙江省杭州滨江区江南大道");
		openAccountDto.setProvince("33");
		openAccountDto.setCity("330100");
		openAccountDto.setDistrict("330108");
		openAccountDto.setIndustryBelongType("110");
		openAccountDto.setIndustry("C13");
		openAccountDto.setScale("03");
		openAccountDto.setBasicAcctNo("6255861839201749110");
		openAccountDto.setCorType("01");
		openAccountDto.setUnifiedSocialCreditCode("55500102MEA291732B");
		openAccountDto.setAllLicenceIssDate("20190809");
		openAccountDto.setAllLicenceExpiryDate("20991231");
		openAccountDto.setLegalPersonName("b001");
		openAccountDto.setLegalCredentialType("0");
		openAccountDto.setLegalCredentialNumber("62041119181014");
		openAccountDto.setLegalPersonIssDate("20190809");
		openAccountDto.setLegalPersonExpiryDate("20991231");
		openAccountDto.setLegalPersonContactNumber("18362918309");
		openAccountDto.setLegalPersonEmail("123@qq.com");

        //tx4601Request.setManagerName("bb");
        //tx4601Request.setManagerCredentialType("0");
        //tx4601Request.setManagerCredentialNumber("620444199709071914");
        //tx4601Request.setManagerIssDate("20190809");
        //tx4601Request.setManagerExpiryDate("20991231");
        //tx4601Request.setManagerContactNumber("18362918308");
        //tx4601Request.setManagerEmail("123@qq.com");
        //tx4601Request.setManagerCredentialAddress("浙江省杭州滨江区江南大道");
        //tx4601Request.setManagerOccupation("1A");
        //tx4601Request.setRetailerRegNumber("000001");
        //tx4601Request.setRetailerName("bb");
        //tx4601Request.setRetailerLicenseIssDate("20190809");
        //tx4601Request.setRetailerLicenseExpiryDate("20991231");
        //tx4601Request.setRetailerFormation("10");
        //tx4601Request.setRetailerAddress("http://www.taobao.com/?username=admin&amp;password=cfca");
        //tx4601Request.setRetailerProvince("33");
        //tx4601Request.setRetailerCity("330100");
        //tx4601Request.setRetailerDistrict("330108");
        //tx4601Request.setRetailerBusinessScope("retailerBusinessScope");

		openAccountDto.setBindingTxSN(GUIDGenerator.genGUID());
		openAccountDto.setBankID("100");
		openAccountDto.setBankAccountNumber("6255861839201750110");
		openAccountDto.setBankPhoneNumber("18362918310");
		openAccountDto.setBranchName("邮政银行");
		openAccountDto.setBankProvince("33");
		openAccountDto.setBankCity("330100");
		log.info("请求参数{}", JSONUtil.toJsonStr(openAccountDto));
		String response = HttpUtil.post("http://localhost:9090/cpcn/openaccount/openAccount", JSONUtil.toJsonStr(openAccountDto));
		log.info("应答信息:{}", response);

    }

    public static void main(String[] args) throws Exception {
        //4600-影硬件采集
        PhotoCopyCollectDto postReqBody = new PhotoCopyCollectDto();
        postReqBody.setTxSN(GUIDGenerator.genGUID());//202111211724180132744288257
        postReqBody.setBusinessType("10");
        postReqBody.setUserType("11");
        postReqBody.setUserID("001");
        ArrayList<ImageInfo> list = new ArrayList<>();
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setImageType("01");
        imageInfo.setImageType("10");
        String imageContent = new String(Base64.getEncoder().encode(FileUtil.readBytes("F:\\data\\test.jpg")));
        imageInfo.setImageContent(imageContent);
        list.add(imageInfo);
        postReqBody.setImageInfoList(list);
        log.info("请求参数{}", JSONUtil.toJsonStr(postReqBody));
        String response = HttpUtil.post("http://localhost:9090/photoCopyCollect", JSONUtil.toJsonStr(postReqBody));
        log.info("应答信息:{}", response);
    }
}
