package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName BalanceFreezeOrUnfreezeDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 余额冻结/解冻请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:08
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BalanceFreezeOrUnfreezeDto {

    private String institutionID;
    private String userID;
    private String acceptanceConfirmType;
    private String operationType;
    private String txSN;
    private String freezeTxSN;
    private String sourceTxSN;
    private String amount;
    private String remark;
}
