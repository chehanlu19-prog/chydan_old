package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName openAccountResBody
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: 开户响应传参实体
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 15:06
 * @Version: V1.0
 */
@Data
public class openAccountResBody {

    @XStreamAlias("InstitutionID")
    private String institutionID;
    @XStreamAlias("TxSN")
    private String txSN;
    @XStreamAlias("UserID")
    private String userID;
    @XStreamAlias("Status")
    private String status;
    @XStreamAlias("BindingStatus")
    private String bindingStatus;
    @XStreamAlias("EAccountName")
    private String eAccountName;
    @XStreamAlias("EAccountNumbe")
    private String eAccountNumber;
    @XStreamAlias("ResponseCode")
    private String responseCode;
    @XStreamAlias("ResponseMessage")
    private String responseMessage;
}
