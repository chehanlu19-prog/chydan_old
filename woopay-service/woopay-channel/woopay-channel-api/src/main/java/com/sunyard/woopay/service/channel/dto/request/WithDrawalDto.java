package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName WithDrawalDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 提现请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:03
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WithDrawalDto {

    private String institutionID;
    private String txSN;
    private String userID;
    private String acceptanceConfirmType;
    private String bindingTxSN;
    private String amount;
    private String arrivalType;
    private String noticeURL;
    private String remark;
}
