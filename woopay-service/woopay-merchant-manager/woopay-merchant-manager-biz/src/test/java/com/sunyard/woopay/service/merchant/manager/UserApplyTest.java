package com.sunyard.woopay.service.merchant.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyQueryProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.CommonApplyService;
import com.sunyard.woopay.service.merchant.manager.service.CusApplicationService;
import com.sunyard.woopay.service.merchant.manager.service.MchApplicationService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * Created by Administrator on 2021/6/11 0011.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayMerchantApplication.class)
public class UserApplyTest {

    @Autowired
    private CusApplicationService cusApplicationService;

    @Autowired
    private CommonApplyService commonApplyService;

    @Test
    public void smsCode(){
        CusSmsCodeProvideReqDto reqDto = new CusSmsCodeProvideReqDto();
        reqDto.setMobileNumber("17316904060");
        ResponseDto responseDto = cusApplicationService.cusApplySmsCode(reqDto);
        System.out.println(JSONObject.toJSON(responseDto));
    }

    /*@Test
    private void upload(){
        UploadImgProvideReqDto reqDto = new UploadImgProvideReqDto();
        File file = new File("");
        reqDto.setFileData();
        reqDto.setFileName("");
        ResponseDto responseDto = commonApplyService.mediaImages(reqDto);
        System.out.println(JSONObject.toJSON(responseDto));
    }*/

    /*@Test
    private void personUserApply(){
        CusApplyProvideReqDto cusApplyProvideReqDto = new CusApplyProvideReqDto();
        cusApplyProvideReqDto.setApplyId("req0000000000001");

        IdCardInfo idCardInfo = new IdCardInfo();
        idCardInfo.setCopy();
        idCardInfo.setName();
        idCardInfo.setNational();
        idCardInfo.setNumber();
        idCardInfo.setValidTime();
        cusApplyProvideReqDto.setIdCardInfo(idCardInfo);

        SettleAcctInfo settleAcctInfo = new SettleAcctInfo();
        settleAcctInfo.setBankAcctNo();
        settleAcctInfo.setBankAddressCode();
        settleAcctInfo.setType();
        settleAcctInfo.setBankCode();
        settleAcctInfo.setBankBranchCode();
        cusApplyProvideReqDto.setSettleAcctInfo();

        cusApplyProvideReqDto.setMetadata();
        cusApplyProvideReqDto.setPassword();
        cusApplyProvideReqDto.setSmsCode();
        cusApplyProvideReqDto.setMobileNumber();

        ResponseDto responseDto = cusApplicationService.cusApplications(cusApplyProvideReqDto);
    }*/

    @Autowired
    private MchApplicationService mchApplicationService;

    @Test
    public void query(){
        MchApplyQueryProvideReqDto reqDto = new MchApplyQueryProvideReqDto();
        reqDto.setApplyId("65861560500748288");
        reqDto.setBackApplyId("6204237929681655828");

        /*reqDto.setApplyId("65916482558623744");
        reqDto.setBackApplyId("6204238783982604343");*/

        ResponseDto responseDto = mchApplicationService.mchApplicationsSysQuery(reqDto);
        System.out.println(JSONObject.toJSON(responseDto));
    }
}
