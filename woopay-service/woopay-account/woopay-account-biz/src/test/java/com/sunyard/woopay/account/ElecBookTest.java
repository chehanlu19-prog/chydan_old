package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookCreateReqDto;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Administrator on 2021/12/3 0003.
 */
public class ElecBookTest {

    /*public static void main( String[] args ) {
        String apiUrl = "http://127.0.0.1:9002/acctinfoelecbook/query/bookNo";
        Map < String, String > request = new HashMap <>( );
        request.put("bookNo", "1111");

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );



    }*/

    /*public static void main(String[] args) {
        String apiUrl = "http://127.0.0.1:9002/acctinfoelecbook/query";
        ElecBookBatchQueryReqDto request = new ElecBookBatchQueryReqDto();
        request.setBlngSrcId("20000");
        request.setBlngSrcTp("M");
        request.setGalleryId("517796156869181440");

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );

    }
*/

    public static void main(String[] args) {
        String apiUrl = "http://127.0.0.1:9002/acctinfoelecbook/create";
        ElecBookCreateReqDto request = new ElecBookCreateReqDto();
        request.setAcctNo("20210001");
        request.setBookName("飒飒水");
        request.setBookType("05");

        System.out.println( "请求信息:" + JSON.toJSONString( request ) );
        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
        System.out.println( "返回消息:" + respMsg );

    }

}
