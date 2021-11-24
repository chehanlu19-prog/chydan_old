package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.api.vo.SplitItem;

import java.util.ArrayList;

/**
 * @ClassName DelayAccountDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 延迟分账请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:15
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DelayAccountDto {

    private String institutionID;
    private String txSN;
    private String paymentTxSN;
    private String remainFundsProcess;
    private String noticeURL;
    private ArrayList<SplitItem> splitItemsList;
}
