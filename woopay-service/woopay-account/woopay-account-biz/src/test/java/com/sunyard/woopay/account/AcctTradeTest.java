package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.service.account.dto.data.BindBankCardInfo;
import com.sunyard.woopay.service.account.dto.data.BusinessInfo;
import com.sunyard.woopay.service.account.dto.data.ContactPersonInfo;
import com.sunyard.woopay.service.account.dto.data.LegalPersonInfo;
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.account.dto.req.ImageFileCollectReqDto;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class AcctTradeTest {

	@Test
	public void tradeAcct() {
		String apiUrl = "http://127.0.0.1:9002/acct/trade/record";
		AmtTradeAcctReqDto request = new AmtTradeAcctReqDto();
//		request.setAcctNo("20210002");
//		request.setBookNo("100002");
		request.setAcctAmt("15");
//		request.setAcctAmtType("01");
		request.setBlngSrcId("523578740114980864");
		request.setBlngSrcTp("M");
		request.setGalleryId("517796156869181440");
		request.setBookType("01");

//		request.setAcctType("01");
		request.setOrderId("20211219123626");
		request.setTrxScenes("02");
//		request.setRemark("测试测试");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}


	@Test
	public void splitAcct() {
		String apiUrl = "http://127.0.0.1:9002/acct/trade/split";
		AmtSplitAcctReqDto request = new AmtSplitAcctReqDto();

		List<AmtSplitAcctReqDto.SplitInfo> splitInfos = new ArrayList<>();
		AmtSplitAcctReqDto.SplitInfo splitInfo1 = new AmtSplitAcctReqDto.SplitInfo();
		splitInfo1.setPayBookNo("529072083259359232");
		splitInfo1.setRecvBookNo("523913523286245376");
		splitInfo1.setSplitAmount("10");
		splitInfo1.setSplitId("A" + DateUtils.getDateTime());
		splitInfo1.setTrxScenes("05");
		splitInfo1.setDescription("测试支付分账");
		splitInfos.add(splitInfo1);

		AmtSplitAcctReqDto.SplitInfo splitInfo2 = new AmtSplitAcctReqDto.SplitInfo();
		splitInfo2.setPayBookNo("529072083259359232");
		splitInfo2.setRecvBookNo("523913523286245376");
		splitInfo2.setSplitAmount("25");
		splitInfo2.setSplitId("B" + DateUtils.getDateTime());
		splitInfo2.setTrxScenes("05");
		splitInfo2.setDescription("测试2");
		splitInfos.add(splitInfo2);

		request.setSplitInfos(splitInfos);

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
