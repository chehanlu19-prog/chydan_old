package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.api.vo.SplitItem;

import java.util.ArrayList;

/**
 * @ClassName RefundDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 退款请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:12
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefundDto {

    private String institutionID;
    private String txSN;
    private String paymentTxSN;
    private String sourceTxTime;
    private String refundWay;
    private String amount;
    private String cancelAmount;
    private String noticeURL;
    private String remark;
    private String orderNo;
    private ArrayList<SplitItem> splitItemsList;
}
