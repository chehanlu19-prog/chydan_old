package com.sunyard.woopay.service.recon;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.service.recon.dto.BillCreateRequestDto;
import com.sunyard.woopay.service.recon.dto.BillCreateResponseDto;
import com.sunyard.woopay.service.recon.manager.BillCreateManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * Created by Administrator on 2021/7/23 0023.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayReconApplication.class)
public class BillFileTest {

    @Autowired
    private BillCreateManager billCreateManager;

    @Test
    public void createBillFile(){

        BillCreateRequestDto billCreateRequestDto = new BillCreateRequestDto();
        billCreateRequestDto.setBoaDate("20210716");
        BillCreateResponseDto responseDto = billCreateManager.boaBillCreateHandler(billCreateRequestDto);
        System.out.println(JSONObject.toJSON(responseDto));
    }
}
