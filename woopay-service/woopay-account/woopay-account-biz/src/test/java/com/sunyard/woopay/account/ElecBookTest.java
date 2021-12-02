package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.service.account.dto.data.BindBankCardInfo;
import com.sunyard.woopay.service.account.dto.data.BusinessInfo;
import com.sunyard.woopay.service.account.dto.data.ContactPersonInfo;
import com.sunyard.woopay.service.account.dto.data.LegalPersonInfo;
import com.sunyard.woopay.service.account.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ImageFileCollectReqDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

public class ElecBookTest {

	public static void main(String[] args) {
		String apiUrl = "http://127.0.0.1:9002/acctinfoelecbook/query";

		ElecBookQueryReqDto request = new ElecBookQueryReqDto();
		request.setBlngSrcId("111111");
		request.setBlngSrcTp("1");
		request.setGalleryId("1111");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}

}
