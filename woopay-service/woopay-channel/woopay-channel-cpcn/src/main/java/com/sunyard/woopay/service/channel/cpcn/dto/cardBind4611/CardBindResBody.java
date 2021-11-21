package com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName CardBindResBody
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611
 * @Description: 绑卡响应参数实体
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 15:34
 * @Version: V1.0
 */
@Data
public class CardBindResBody {

    @XStreamAlias("DeadLine")
    private String deadLine;
    @XStreamAlias("BindingTxSN")
    private String bindingTxSN;
    @XStreamAlias("Status")
    private String status;
    @XStreamAlias("TransferChargeStatus")
    private String transferChargeStatus;
    @XStreamAlias("ResponseCode")
    private String responseCode;
    @XStreamAlias("ResponseMessage")
    private String responseMessage;
    @XStreamAlias("BankRedirctForm")
    private String bankRedirctForm;
}
