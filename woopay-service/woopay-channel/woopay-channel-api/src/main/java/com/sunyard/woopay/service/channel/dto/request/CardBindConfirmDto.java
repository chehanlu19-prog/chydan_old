package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CardBindConfirmDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 绑卡确认
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:36
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardBindConfirmDto {
    private String institutionID;
    private String txSN;
    private String verifyWay;
    private String sMSCode;
    private String cVN2;
    private String validDate;
    private String amount;
}
