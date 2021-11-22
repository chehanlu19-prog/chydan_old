package com.sunyard.woopay.service.channel.cpcn.dto.cardBind4613;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName CardBindConfReqBody
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.cardBind4613
 * @Description: 绑卡确认请求参数实体
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/22 9:23
 * @Version: V1.0
 */
@Data
public class CardBindConfReqBody {

    @XStreamAlias("InstitutionID")
    private String institutionID;
    @XStreamAlias("TxSN")
    private String txSN;
    @XStreamAlias("VerifyWay")
    private String verifyWay;
    @XStreamAlias("SMSCode")
    private String sMSCode;
    @XStreamAlias("CVN2")
    private String cVN2;
    @XStreamAlias("ValidDate")
    private String validDate;
    @XStreamAlias("Amount")
    private String amount;
}
