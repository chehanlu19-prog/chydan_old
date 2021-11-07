package com.sunyard.woopay.service.channel.cpcn.dto;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 16:53
 */
public class Tx1112Request2 extends TxBaseRequest {
    private String institutionID;
    private String paymentNo;
    private long amount;
    private String payerID;
    private String payerName;
    private String splitType;
    private String settlementFlag;
    private String usage;
    private String remark;
    private String note;
    private String notificationURL;

    public Tx1112Request2() {
        this.txCode = "1112";
    }

    @Override
    public void process() throws Exception {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        Document document = documentBuilder.newDocument();
        Element Request = document.createElement("Request");
        Element Head = document.createElement("Head");
        Element Body = document.createElement("Body");
        Element TxCode = document.createElement("TxCode");
        Element InstitutionID = document.createElement("InstitutionID");
        Element PaymentNo = document.createElement("PaymentNo");
        Element Amount = document.createElement("Amount");
        Element PayerID = document.createElement("PayerID");
        Element PayerName = document.createElement("PayerName");
        Element SplitType = document.createElement("SplitType");
        Element SettlementFlag = document.createElement("SettlementFlag");
        Element Usage = document.createElement("Usage");
        Element Remark = document.createElement("Remark");
        Element Note = document.createElement("Note");
        Element NotificationURL = document.createElement("NotificationURL");
        Request.setAttribute("version", "2.1");
        document.appendChild(Request);
        Request.appendChild(Head);
        Request.appendChild(Body);
        Head.appendChild(TxCode);
        TxCode.setTextContent(this.txCode);
        Body.appendChild(InstitutionID);
        InstitutionID.setTextContent(this.institutionID);
        Body.appendChild(PaymentNo);
        PaymentNo.setTextContent(this.paymentNo);
        Body.appendChild(Amount);
        Amount.setTextContent(String.valueOf(this.amount));
        if (this.payerID != null) {
            Body.appendChild(PayerID);
            PayerID.setTextContent(this.payerID);
        }

        if (this.payerName != null) {
            Body.appendChild(PayerName);
            PayerName.setTextContent(this.payerName);
        }

        if (this.splitType != null) {
            Body.appendChild(SplitType);
            SplitType.setTextContent(this.splitType);
        }

        if (this.settlementFlag != null) {
            Body.appendChild(SettlementFlag);
            SettlementFlag.setTextContent(this.settlementFlag);
        }

        if (this.usage != null) {
            Body.appendChild(Usage);
            Usage.setTextContent(this.usage);
        }

        Body.appendChild(Remark);
        Remark.setTextContent(this.remark);
        Body.appendChild(Note);
        Note.setTextContent(this.note);
        Body.appendChild(NotificationURL);
        NotificationURL.setTextContent(this.notificationURL);
        this.postProcess(document, this.institutionID);
    }

    public String getInstitutionID() {
        return this.institutionID;
    }

    public void setInstitutionID(String institutionID) {
        this.institutionID = institutionID;
    }

    public String getPaymentNo() {
        return this.paymentNo;
    }

    public void setPaymentNo(String paymentNo) {
        this.paymentNo = paymentNo;
    }

    public long getAmount() {
        return this.amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getNote() {
        return this.note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getNotificationURL() {
        return this.notificationURL;
    }

    public void setNotificationURL(String notificationURL) {
        this.notificationURL = notificationURL;
    }

    public String getPayerName() {
        return this.payerName;
    }

    public void setPayerName(String payerName) {
        this.payerName = payerName;
    }

    public String getSplitType() {
        return this.splitType;
    }

    public void setSplitType(String splitType) {
        this.splitType = splitType;
    }

    public String getSettlementFlag() {
        return this.settlementFlag;
    }

    public void setSettlementFlag(String settlementFlag) {
        this.settlementFlag = settlementFlag;
    }

    public String getUsage() {
        return this.usage;
    }

    public void setUsage(String usage) {
        this.usage = usage;
    }

    public String getPayerID() {
        return this.payerID;
    }

    public void setPayerID(String payerID) {
        this.payerID = payerID;
    }
}

