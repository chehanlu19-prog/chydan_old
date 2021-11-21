package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName BankAccount
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 14:53
 * @Version: V1.0
 */
@Data
public class BankAccount {

    @XStreamAlias("BindingTxSN")
    private String bindingTxSN;
    @XStreamAlias("BankID")
    private String bankID;
    @XStreamAlias("BankAccountNumber")
    private String bankAccountNumber;
    @XStreamAlias("BankPhoneNumber")
    private String bankPhoneNumber;
    @XStreamAlias("CNAPSCode")
    private String cNAPSCode;
    @XStreamAlias("BranchName")
    private String branchName;
    @XStreamAlias("BankProvince")
    private String bankProvince;
    @XStreamAlias("BankCity")
    private String bankCity;
}
