package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.service.account.dto.data.BusinessInfo;
import com.sunyard.woopay.service.account.dto.data.ContactPersonInfo;
import com.sunyard.woopay.service.account.dto.data.LegalPersonInfo;
import com.sunyard.woopay.service.account.dto.req.BookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookCreateReqDto;
import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Administrator on 2021/12/3 0003.
 */
@SpringBootTest
public class ElecBookTest {


    @Test
    public void batchQueryBookNo() {
        String apiUrl = "http://127.0.0.1:9002/elec/book/query/batch";
        BookBatchQueryReqDto request = new BookBatchQueryReqDto();
        List<BookBatchQueryReqDto.ElecBookReqDto> elecBookReqDtos = new ArrayList<>();

        BookBatchQueryReqDto.ElecBookReqDto elecBookReqDto = new BookBatchQueryReqDto.ElecBookReqDto();
        elecBookReqDto.setBlngSrcId("122823593850568704");
        elecBookReqDto.setBlngSrcTp("P");
        elecBookReqDto.setGalleryId("517796156869181440");
        elecBookReqDtos.add(elecBookReqDto);

        BookBatchQueryReqDto.ElecBookReqDto elecBookReqDto1 = new BookBatchQueryReqDto.ElecBookReqDto();
        elecBookReqDto1.setBlngSrcId("20000");
        elecBookReqDto1.setBlngSrcTp("M");
        elecBookReqDto1.setGalleryId("517796156869181440");
        elecBookReqDtos.add(elecBookReqDto1);

        request.setElecBookReqDtos(elecBookReqDtos);

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );



    }


    @Test
    public void queryBookNo() {
        String apiUrl = "http://127.0.0.1:9002/elec/book/query";
        ElecBookBatchQueryReqDto request = new ElecBookBatchQueryReqDto();

        request.setBlngSrcId("521717730756263936");
        request.setBlngSrcTp("M");
        request.setBookType("04");
//        request.setGalleryId("617796156869181440");

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );



    }

    @Test
    public void queryBatchBook() {
        String apiUrl = "http://127.0.0.1:9002/acctinfoelecbook/query";
        ElecBookBatchQueryReqDto request = new ElecBookBatchQueryReqDto();
        request.setBlngSrcId("20000");
        request.setBlngSrcTp("M");
        request.setGalleryId("517796156869181440");

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );

    }

    @Test
    public void createBook() {
        String apiUrl = "http://127.0.0.1:9002/acctinfoelecbook/create";
        ElecBookCreateReqDto request = new ElecBookCreateReqDto();
        request.setAcctNo("20210001");
        request.setBookName("飒飒水");
        request.setBookType("05");

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );

    }

    @Test
    public void accountApply() {
        String apiUrl = "http://127.0.0.1:9002/open/account/apply";
        OpenAccountReqDto request = new OpenAccountReqDto();
        request.setBlngSrcId("20000");
        request.setBlngSrcTp("M");
        request.setGalleryId("517796156869181440");
        request.setAcctType("01");

        BusinessInfo businessInfo = new BusinessInfo();
        businessInfo.setCopy("100861");
        request.setBusinessInfo(businessInfo);

        ContactPersonInfo contactPersonInfo = new ContactPersonInfo();
        contactPersonInfo.setCopy("100861");
        contactPersonInfo.setNational("100861");

        LegalPersonInfo legalPersonInfo = new LegalPersonInfo();
        legalPersonInfo.setCopy("100861");
        legalPersonInfo.setNational("100861");
        request.setLegalPersonInfo(legalPersonInfo);

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );

    }

}
