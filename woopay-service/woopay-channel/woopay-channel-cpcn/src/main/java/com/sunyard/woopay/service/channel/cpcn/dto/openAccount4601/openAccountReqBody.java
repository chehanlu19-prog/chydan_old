package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName openAccountReqBody
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: 开户请求传参实体
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 11:11
 * @Version: V1.0
 */
@Data
public class openAccountReqBody {

    @XStreamAlias("InstitutionID")
    private String institutionID;
    @XStreamAlias("TxSN")
    private String txSN;
    @XStreamAlias("UserID")
    private String userID;
    @XStreamAlias("ParentUserID")
    private String parentUserID;
    @XStreamAlias("UserType")
    private String userType;
    @XStreamAlias("AcceptanceConfirmType")
    private String acceptanceConfirmType;
    @XStreamAlias("AccountLevel")
    private String accountLevel;
    @XStreamAlias("ImageCollectionTxSN")
    private String imageCollectionTxSN;
    @XStreamAlias("NoticeURL")
    private String noticeURL;
    @XStreamAlias("BusinessType")
    private String businessType;

    @XStreamAlias("Individual")
    private Individual individual;

    @XStreamAlias("Corporation")
    private Corporation corporation;

    @XStreamAlias("Retailer")
    private Retailer retailer;

    @XStreamAlias("BankAccount")
    private BankAccount bankAccount;


}
