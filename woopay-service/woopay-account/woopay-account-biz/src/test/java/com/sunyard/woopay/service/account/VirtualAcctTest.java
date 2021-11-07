package com.sunyard.woopay.service.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeConfirmIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeReceiptIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundQueryIssueReqDto;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:48
 * @Description: TODO
 */
public class VirtualAcctTest {

    /**
     * 担保下单交易
     */
    @Test
    public void guaranteePayment() {

        //本地测试环境
        String apiUrl = "http://127.0.0.1:6067/guarantee/receipt/combinedCreate";

        GuaranteeReceiptIssueReqDto reqDto = new GuaranteeReceiptIssueReqDto();
        reqDto.setReqAcctId("req2021050600005");
        reqDto.setBizSysId("0001");
        reqDto.setBizUsrId("799999199999");
        reqDto.setAppType("05");
        reqDto.setBackSeqId("202105060000001");

        reqDto.setGateBankId("ALIPAY_APP");
        reqDto.setGateChnId("ALIPAY");

        String times = OffsetDateTime.now().toString();
        reqDto.setBackSeqTime(times);
        reqDto.setSrcTransId("M20210506000000005");
        reqDto.setSrcTransDate("20210506");
        reqDto.setTotalAmount(new BigDecimal("1000"));
        reqDto.setFeeAmount(new BigDecimal("20"));
        reqDto.setActualAmount(new BigDecimal("980"));


        List<GuaranteePaymentParam> lists = new ArrayList<GuaranteePaymentParam>();
        GuaranteePaymentParam detail = new GuaranteePaymentParam();
        detail.setAmount(new BigDecimal("1000"));
        detail.setFeeAmount(new BigDecimal("20"));
        detail.setActualAmount(new BigDecimal("980"));
        detail.setBizUsrId("100861234561111");
        detail.setBackSeqId("202105060000001");
        detail.setBackSeqTime(times);
        detail.setGateBankId("ALIPAY_APP");
        detail.setSrcMchTransId("SUB2021050600005");

        Extra extra = new Extra();
        List<ProductInfo> productInfos = new ArrayList<>();
        ProductInfo productInfo = new ProductInfo();
        productInfo.setProductName("555555");
        productInfo.setProductCount("1");
        productInfo.setOrderNo("456646464646666");
        productInfo.setOrderAmount(BigDecimal.TEN);
        productInfos.add(productInfo);
        extra.setProductInfos(productInfos);
        detail.setExtra(extra);

        lists.add(detail);

        reqDto.setGuaranteePaymentParams(lists);

        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
        System.out.println( "返回消息:" + respMsg );
        JSONObject respJson = JSON.parseObject( respMsg );
        // 判断返回码
        if ( !"10000".equals( respJson.get( "code" ) ) ) {
            // 查看错误原因
            return;
        }
    }

    /**
     * 担保确认
     */
    @Test
    public void guaranteeConfirm() {

        //本地测试环境
        String apiUrl = "http://localhost:6067/guarantee/confirm";

        GuaranteeConfirmIssueReqDto reqDto = new GuaranteeConfirmIssueReqDto();
        reqDto.setBizSysId("0001");
        reqDto.setBizUsrId("799999199999");
        reqDto.setReqConfirmId("REQ20210421000001");
        reqDto.setConfirmOrderId("SUB2021042100001");


        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
        System.out.println( "返回消息:" + respMsg );
        JSONObject respJson = JSON.parseObject( respMsg );
        // 判断返回码
        if ( !"10000".equals( respJson.get( "code" ) ) ) {
            // 查看错误原因
            return;
        }
    }

    @Test
    public void refund() {

        //本地测试环境
        String apiUrl = "http://localhost:6067/refund/create";

        RefundIssueReqDto reqDto = new RefundIssueReqDto();
        reqDto.setBizSysId("0001");
        reqDto.setBizUsrId("799999199999");
        reqDto.setReqRefundId("REF202104140000010");
        reqDto.setSrcTransId("P20210414000000006");
        reqDto.setSrcMchTransId("SUB2021041400006");
        reqDto.setAmount(new BigDecimal("1000"));


        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
        System.out.println( "返回消息:" + respMsg );
        JSONObject respJson = JSON.parseObject( respMsg );
        // 判断返回码
        if ( !"10000".equals( respJson.get( "code" ) ) ) {
            // 查看错误原因
            return;
        }
    }

    @Test
    public void refundQuery() {

        //本地测试环境
        String apiUrl = "http://localhost:6067/refund/query";

        RefundQueryIssueReqDto reqDto = new RefundQueryIssueReqDto();
        reqDto.setBizSysId("0001");
        reqDto.setReqRefundId("75641087238078465");
        reqDto.setSrcTransId("20210715092426");
        reqDto.setSrcMchTransId("merge_A20210715092426");

        String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
        System.out.println( "返回消息:" + respMsg );
        JSONObject respJson = JSON.parseObject( respMsg );
        // 判断返回码
        if ( !"10000".equals( respJson.get( "code" ) ) ) {
            // 查看错误原因
            return;
        }
    }
}
