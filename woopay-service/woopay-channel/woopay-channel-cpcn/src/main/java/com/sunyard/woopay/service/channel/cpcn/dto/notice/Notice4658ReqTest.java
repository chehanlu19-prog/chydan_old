//package com.sunyard.woopay.service.channel.cpcn.dto.notice;
//
//import lombok.Data;
//import org.w3c.dom.Document;
//import org.w3c.dom.Element;
//import payment.api.tx.TxBaseRequest;
//
//import javax.xml.parsers.DocumentBuilder;
//import javax.xml.parsers.DocumentBuilderFactory;
//
///**
// * @ClassName Notice4618ReqTest
// * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.reqtest
// * @Description: 充值/提现/结果通知测试
// * @Company: 杭州信雅达科技有限公司
// * @Author: guangw.dang
// * @Date: 2021/12/7 16:27
// * @Version: V1.0
// */
//@Data
//public class Notice4658ReqTest extends TxBaseRequest {
//
//	private String institutionID;
//	private String sourceTxSN;
//	private String sourceTxCode;
//	private String amount;
//	private String status;
//	private String userID;
//	private String paymentWay;
//	private String actualPaymentWay;
//	private String actualPaymentType;
//	private String responseTime;
//	private String responseCode;
//	private String responseMessage;
//	private String bindingTxSN;
//	private String withdrawalType;
//	private String remark;
//	private String cardType;
//	private String payerBankAccountNumber;
//	private String payerBankAccountName;
//	private String payeeBankAccountNumber;
//	private String payeeBankAccountName;
//
//	public Notice4658ReqTest() {
//		this.txCode = "4658";
//	}
//
//	@Override
//	public void process() throws Exception {
//		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
//		DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
//		Document document = documentBuilder.newDocument();
//		Element Request = document.createElement("Request");
//		Element Head = document.createElement("Head");
//		Element Body = document.createElement("Body");
//		Element TxCode = document.createElement("TxCode");
//		Element InstitutionID = document.createElement("InstitutionID");
//		Element SourceTxSN = document.createElement("SourceTxSN");
//		Element SourceTxCode = document.createElement("SourceTxCode");
//		Element UserID = document.createElement("UserID");
//		Element Status = document.createElement("Status");
//		Element Amount = document.createElement("Amount");
//
//
//
//		Element UserType = document.createElement("UserType");
//		Element ParentUserID = document.createElement("ParentUserID");
//		Element BindingStatus = document.createElement("BindingStatus");
//		Element BankAccountNumber = document.createElement("BankAccountNumber");
//		Element EAccountName = document.createElement("EAccountName");
//		Element EAccountNumber = document.createElement("EAccountNumber");
//		Element TransferChargeStatus = document.createElement("TransferChargeStatus");
//		Element BindingTxSN = document.createElement("BindingTxSN");
//		Element RejectImageType = document.createElement("RejectImageType");
//		Element ResponseCode = document.createElement("ResponseCode");
//		Element ResponseMessage = document.createElement("ResponseMessage");
//		document.appendChild(Request);
//		Request.setAttribute("version", "2.1");
//		Request.appendChild(Head);
//		Head.appendChild(TxCode);
//		TxCode.setTextContent(this.txCode);
//		Request.appendChild(Body);
//		Body.appendChild(InstitutionID);
//		InstitutionID.setTextContent(this.institutionID);
//		Body.appendChild(SourceTxSN);
//		SourceTxSN.setTextContent(this.sourceTxSN);
//		Body.appendChild(SourceTxCode);
//		SourceTxCode.setTextContent(this.sourceTxCode);
//		Body.appendChild(UserID);
//		UserID.setTextContent(this.userID);
//		Body.appendChild(UserType);
//		UserType.setTextContent(this.userType);
//		Body.appendChild(ParentUserID);
//		ParentUserID.setTextContent(this.parentUserID);
//		Body.appendChild(Status);
//		Status.setTextContent(this.status);
//		Body.appendChild(BindingStatus);
//		BindingStatus.setTextContent(this.bindingStatus);
//		Body.appendChild(BankAccountNumber);
//		BankAccountNumber.setTextContent(this.bankAccountNumber);
//		Body.appendChild(EAccountName);
//		EAccountName.setTextContent(this.eAccountName);
//		Body.appendChild(EAccountNumber);
//		EAccountNumber.setTextContent(this.eAccountNumber);
//		Body.appendChild(TransferChargeStatus);
//		TransferChargeStatus.setTextContent(this.transferChargeStatus);
//		Body.appendChild(BindingTxSN);
//		BindingTxSN.setTextContent(this.bindingTxSN);
//		Body.appendChild(RejectImageType);
//		RejectImageType.setTextContent(this.rejectImageType);
//		Body.appendChild(ResponseCode);
//		ResponseCode.setTextContent(this.responseCode);
//		Body.appendChild(ResponseMessage);
//		ResponseMessage.setTextContent(this.responseMessage);
//
//		this.postProcess(document, this.institutionID);
//	}
//}
