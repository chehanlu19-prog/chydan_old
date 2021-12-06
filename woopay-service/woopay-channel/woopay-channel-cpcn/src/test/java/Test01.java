import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.controller.OpenAccountController;
import com.sunyard.woopay.service.channel.cpcn.manager.OpenAccountManage;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.dto.request.ImageInfo;
import com.sunyard.woopay.service.channel.dto.request.PhotoCopyCollectDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

import java.util.ArrayList;
import java.util.Base64;

/**
 * @author Nemo
 * @description TODO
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

    /*@Test
    public void test4600() throws Exception {
        //4600-影硬件采集
        String url = "https://test.cpcn.com.cn/Gateway4File/InterfaceII";
        PhotoCopyCollectDto postReqBody = new PhotoCopyCollectDto();
        postReqBody.setInstitutionID("007441");
        postReqBody.setTxSN(GUIDGenerator.genGUID());//202111211724180132744288257
        postReqBody.setBusinessType("10");
        postReqBody.setUserType("11");
        postReqBody.setUserID("001");
        ArrayList<ImageInfo> list = new ArrayList<>();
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
        list.add(imageInfo);
        postReqBody.setImageInfoList(list);
        log.info("请求参数{}", JSONUtil.toJsonStr(postReqBody));
        R r = openAccountController.photoCopyCollect(postReqBody);
        //R photoCopyCollect = openAccountManage.photoCopyCollect(postReqBody);
//		String result = sendService.execute(postReqBody);
        log.info("应答信息:{}", JSONUtil.toJsonStr(r));
    }

    @Test
    public void test46001() throws Exception {
        //4600-影硬件采集
        String url = "https://test.cpcn.com.cn/Gateway4File/InterfaceII";
        Tx4600Request postReqBody = new Tx4600Request();
        postReqBody.setInstitutionID("007441");
        postReqBody.setTxSN(GUIDGenerator.genGUID());//202111211724180132744288257
        postReqBody.setBusinessType("10");
        postReqBody.setUserType("11");
        postReqBody.setUserID("001");
        //ArrayList<payment.api.vo.ImageInfo> list = new ArrayList<>();
        //payment.api.vo.ImageInfo imageInfo = new payment.api.vo.ImageInfo();
        //imageInfo.setImageType("01");
        //imageInfo.setImageType("10");
        //InputStream in = null;
        //byte[] data = null;
        //try {
        //	in = new FileInputStream("C:\\Users\\zhix.huang\\Pictures\\b1.png");  //路径
        //	data = new byte[in.available()];
        //	in.read(data);
        //	in.close();
        //} catch (IOException e) {
        //	e.printStackTrace();
        //}
        //// 对字节数组Base64编码
        //BASE64Encoder encoder = new BASE64Encoder();
        //String str = encoder.encode(data).trim().replaceAll("\n", "").replaceAll("\r", "");
        //imageInfo.setImageContent(str);
        //list.add(imageInfo);
        //postReqBody.setImageInfoList(list);
        log.info("请求参数{}", JSONUtil.toJsonStr(postReqBody));
        postReqBody.process();
        System.out.println(woopayConfig.getInterface4File());
        //String execute = txnSendService.execute(woopayConfig.getInterface4File(), postReqBody);
        String execute = txnSendService.execute(url, postReqBody);
        log.info("应答信息:{}", JSONUtil.toJsonStr(execute));
    }


    @Test
    public void test4611() throws Exception {
        //4600-绑卡
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        Tx4611Request tx4611Request = new Tx4611Request();
        tx4611Request.setInstitutionID("007441");
        tx4611Request.setBindingTxSN(GUIDGenerator.genGUID()); //202111221600406273980727369
        tx4611Request.setUserID("a001");
        tx4611Request.setAcceptanceConfirmType("1011111");
        tx4611Request.setBankCardType("10");
        tx4611Request.setOperationFlag("10");
        tx4611Request.setBindingWay("20");
        tx4611Request.setBankAccountType("12");
        tx4611Request.setBankAccountName("100");
        tx4611Request.setBankID("100");
        tx4611Request.setBankAccountNumber("6255861839201749110");
        tx4611Request.setBranchName("邮政银行");
        tx4611Request.setProvince("33");
        tx4611Request.setCity("330100");
        tx4611Request.setValidDate("2210");
        tx4611Request.setCVN2("110");
        tx4611Request.setTransferChargeFlag("1");
        //tx4611Request.setNoticeURL(noticeURL);
        //tx4611Request.setPageURL(pageURL);
        tx4611Request.setBankPhoneNumber("18362918308");
        tx4611Request.setCredentialType("0");
        tx4611Request.setCredentialNumber("620444199709071914");
        tx4611Request.process();
        String result = txnSendService.execute(url, tx4611Request);
    }

    @Test
    public void test4613() throws Exception {
        //4613-绑卡确认
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        Tx4613Request tx4613Request = new Tx4613Request();
        tx4613Request.setInstitutionID("007441");
        tx4613Request.setTxSN("202112021500337767230402201");
        tx4613Request.setVerifyWay("20");
        //tx4613Request.setSMSCode("134679");
        tx4613Request.setAmount("23");
//        tx4613Request.process();
        String result = txnSendService.execute(url, tx4613Request);

    }

    @Test
    public void test4616() throws Exception {
        //4613-开户/绑卡查询
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        Tx4616Request tx4616Request = new Tx4616Request();
        tx4616Request.setInstitutionID("007441");
        tx4616Request.setSourceTxSN("202111221634370841604510802");
        tx4616Request.setSourceTxCode("4611");
        tx4616Request.setOperationFlag("10");
        tx4616Request.setUserType("12");
        tx4616Request.process();
        String result = txnSendService.execute(url, tx4616Request);

    }

    @Test
    public void test4601() throws Exception {
        //4600-开户
        String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
        Tx4601Request tx4601Request = new Tx4601Request();
        tx4601Request.setInstitutionID("007441");
        tx4601Request.setTxSN(GUIDGenerator.genGUID());
        tx4601Request.setUserID("a001");
        //tx4601Request.setParentUserID("");
        tx4601Request.setUserType("12");
        tx4601Request.setAcceptanceConfirmType("1011111");
        tx4601Request.setAccountLevel("1");
        tx4601Request.setImageCollectionTxSN("202111221713130814205490616");
        //tx4601Request.setNoticeURL(noticeURL);
        tx4601Request.setBusinessType("20");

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

        tx4601Request.setCorporationName("aaaa");
        tx4601Request.setCorporationShort("aaaa");
        tx4601Request.setCategoryType("201");
        tx4601Request.setCorEmail("123@qq.com");
        tx4601Request.setCorAddress("浙江省杭州滨江区江南大道");
        tx4601Request.setProvince("33");
        tx4601Request.setCity("330100");
        tx4601Request.setDistrict("330108");
        tx4601Request.setIndustryBelongType("110");
        tx4601Request.setIndustry("C13");
        tx4601Request.setScale("03");
        tx4601Request.setBasicAcctNo("6255861839201749110");
        tx4601Request.setAuthCapital("1000000");
        tx4601Request.setBusinessScope("businessScope");
        tx4601Request.setCorType("01");
        tx4601Request.setUnifiedSocialCreditCode("55500102MEA291732B");
        tx4601Request.setAllLicenceIssDate("20190809");
        tx4601Request.setAllLicenceExpiryDate("20991231");
        tx4601Request.setLegalPersonName("b001");
        tx4601Request.setLegalCredentialType("0");
        tx4601Request.setLegalCredentialNumber("62041119181014");
        tx4601Request.setLegalPersonIssDate("20190809");
        tx4601Request.setLegalPersonExpiryDate("20991231");
        tx4601Request.setLegalPersonContactNumber("18362918309");
        tx4601Request.setLegalPersonEmail("123@qq.com");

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

        tx4601Request.setBindingTxSN(GUIDGenerator.genGUID());
        tx4601Request.setBankID("100");
        tx4601Request.setBankAccountNumber("6255861839201750110");
        tx4601Request.setBankPhoneNumber("18362918310");
        tx4601Request.setBranchName("邮政银行");
        tx4601Request.setBankProvince("33");
        tx4601Request.setBankCity("330100");

        tx4601Request.process();
        String result = txnSendService.execute(url, tx4601Request);

    }

    public void setUp() {
        //创建request和response的Mock
        //request = new MockHttpServletRequest();
        //request.setCharacterEncoding("UTF-8");
        //response = new MockHttpServletResponse();
    }

    //@Test
    //public void test0001() throws Exception {
    //
    //    request.addParameter("InstitutionID","007441");
    //    request.addParameter("SourceTxSN","202111221749079635058090649");
    //    request.addParameter("SourceTxCode","4611");
    //    request.addParameter("OperationFlag","10");
    //    request.addParameter("UserType","12");
    //    ResponseDto<Tx4616Response> tx4616RequestResponseDto = openAccountManage.accountOrCardQuery(request);
    //}*/

    public static void main(String[] args) throws Exception {
        //4600-影硬件采集
        PhotoCopyCollectDto postReqBody = new PhotoCopyCollectDto();
        postReqBody.setInstitutionID("007441");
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
