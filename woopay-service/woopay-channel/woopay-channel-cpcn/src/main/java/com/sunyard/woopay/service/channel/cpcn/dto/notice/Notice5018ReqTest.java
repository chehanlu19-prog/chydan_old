package com.sunyard.woopay.service.channel.cpcn.dto.notice;

import lombok.Data;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import payment.api.tx.TxBaseRequest;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * @ClassName Notice4618ReqTest
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.reqtest
 * @Description: 充值/提现/结果通知测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/7 16:27
 * @Version: V1.0
 */
@Data
public class Notice5018ReqTest extends TxBaseRequest {

	private String institutionID;
	private String orderNo;
	private String txSN;
	private String amount;
	private String availableSplitAmount;
	private String status;
	private String paymentWay;
	private String payeeUserFee;
	private String payerUserFee;
	private String qRPaymentType;
	private String qRPaymentWay;
	private String orderType;
	private String payeeName;
	private String payeeAccountNumber;
	private String actualPayType;
	private String applyCodeNO;
	private String bankTraceNo;
	private String traceNo;
	private String bankID;
	private String payerAccountName;
	private String payerAccountNumber;
	private String payerBranchName;
	private String payerProvince;
	private String payerCity;
	private String installmentBankID;
	private String installmentPeriods;
	private String expireTime;
	private String payerID;
	private String subOpenID;
	private String actualCardType;
	private String udID;
	private String creditPayURL;
	private String payAmount;
	private String supplementRegion;
	private String responseTime;
	private String responseCode;
	private String responseMessage;

	public Notice5018ReqTest() {
		this.txCode = "5018";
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
		Element OrderNo = document.createElement("OrderNo");
		Element TxSN = document.createElement("TxSN");
		Element Amount = document.createElement("Amount");
		Element Status = document.createElement("Status");
		Element AvailableSplitAmount = document.createElement("AvailableSplitAmount");
		Element PaymentWay = document.createElement("PaymentWay");
		Element PayeeUserFee = document.createElement("PayeeUserFee");
		Element PayerUserFee = document.createElement("PayerUserFee");
		Element QRPaymentType = document.createElement("QRPaymentType");
		Element QRPaymentWay = document.createElement("QRPaymentWay");
		Element OrderType = document.createElement("OrderType");
		Element PayeeName = document.createElement("PayeeName");
		Element PayeeAccountNumber = document.createElement("PayeeAccountNumber");
		Element ActualPayType = document.createElement("ActualPayType");
		Element ApplyCodeNO = document.createElement("ApplyCodeNO");
		Element BankTraceNo = document.createElement("BankTraceNo");
		Element TraceNo = document.createElement("TraceNo");
		Element ResponseCode = document.createElement("ResponseCode");
		Element ResponseMessage = document.createElement("ResponseMessage");
		document.appendChild(Request);
		Request.setAttribute("version", "2.1");
		Request.appendChild(Head);
		Head.appendChild(TxCode);
		TxCode.setTextContent(this.txCode);
		Request.appendChild(Body);
		Body.appendChild(InstitutionID);
		InstitutionID.setTextContent(this.institutionID);
		Body.appendChild(OrderNo);
		OrderNo.setTextContent(this.orderNo);
		Body.appendChild(TxSN);
		TxSN.setTextContent(this.txSN);
		Body.appendChild(AvailableSplitAmount);
		AvailableSplitAmount.setTextContent(this.availableSplitAmount);
		Body.appendChild(Status);
		Status.setTextContent(this.status);
		Body.appendChild(Amount);
		Amount.setTextContent(this.amount);
		Body.appendChild(PaymentWay);
		PaymentWay.setTextContent(this.paymentWay);
		Body.appendChild(PayeeUserFee);
		PayeeUserFee.setTextContent(this.payeeUserFee);
		Body.appendChild(PayerUserFee);
		PayerUserFee.setTextContent(this.payerUserFee);
		Body.appendChild(QRPaymentType);
		QRPaymentType.setTextContent(this.qRPaymentType);
		Body.appendChild(QRPaymentWay);
		QRPaymentWay.setTextContent(this.qRPaymentWay);
		Body.appendChild(OrderType);
		OrderType.setTextContent(this.orderType);
		Body.appendChild(PayeeName);
		PayeeName.setTextContent(this.payeeName);
		Body.appendChild(PayeeAccountNumber);
		PayeeAccountNumber.setTextContent(this.payeeAccountNumber);
		Body.appendChild(ActualPayType);
		ActualPayType.setTextContent(this.actualPayType);
		Body.appendChild(ApplyCodeNO);
		ApplyCodeNO.setTextContent(this.applyCodeNO);
		Body.appendChild(BankTraceNo);
		BankTraceNo.setTextContent(this.bankTraceNo);
		Body.appendChild(TraceNo);
		TraceNo.setTextContent(this.traceNo);
		Body.appendChild(ResponseCode);
		ResponseCode.setTextContent(this.responseCode);
		Body.appendChild(ResponseMessage);
		ResponseMessage.setTextContent(this.responseMessage);

		this.postProcess(document, this.institutionID);
	}
}
