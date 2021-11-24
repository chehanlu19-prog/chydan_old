package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName QuickPaymentConfDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 捷支付确认（短信验证）请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:07
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuickPaymentConfDto {

    private String institutionID;
    private String txSN;
    private String cVN2;
    private String validateDate;
    private String smsValidationCode;
}
