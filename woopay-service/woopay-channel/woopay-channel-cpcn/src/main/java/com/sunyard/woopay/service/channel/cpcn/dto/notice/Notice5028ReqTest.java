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
 * @Description: 退款结果通知测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/7 16:27
 * @Version: V1.0
 */
@Data
public class Notice5028ReqTest extends TxBaseRequest {

	private String institutionID;
	private String txSN;
	private String orderNo;
	private String amount;
	private String cancelAmount;
	private String refundTraceNo;
	private String supplementRegion;
	private String returnPayeeUserFee;
	private String status;
	private String responseTime;
	private String responseCode;
	private String responseMessage;

	public Notice5028ReqTest() {
		this.txCode = "5028";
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
		Element TxSN = document.createElement("TxSN");
		Element OrderNo = document.createElement("OrderNo");
		Element Amount = document.createElement("Amount");
		Element CancelAmount = document.createElement("CancelAmount");
		Element RefundTraceNo = document.createElement("RefundTraceNo");
		Element SupplementRegion = document.createElement("SupplementRegion");
		Element ReturnPayeeUserFee = document.createElement("ReturnPayeeUserFee");
		Element Status = document.createElement("Status");
		Element ResponseTime = document.createElement("ResponseTime");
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
		Body.appendChild(TxSN);
		TxSN.setTextContent(this.txSN);
		Body.appendChild(OrderNo);
		OrderNo.setTextContent(this.orderNo);
		Body.appendChild(CancelAmount);
		CancelAmount.setTextContent(this.cancelAmount);
		Body.appendChild(Status);
		Status.setTextContent(this.status);
		Body.appendChild(Amount);
		Amount.setTextContent(this.amount);
		Body.appendChild(RefundTraceNo);
		RefundTraceNo.setTextContent(this.refundTraceNo);
		Body.appendChild(SupplementRegion);
		SupplementRegion.setTextContent(this.supplementRegion);
		Body.appendChild(ReturnPayeeUserFee);
		ReturnPayeeUserFee.setTextContent(this.returnPayeeUserFee);
		Body.appendChild(ResponseTime);
		ResponseTime.setTextContent(this.responseTime);
		Body.appendChild(ResponseCode);
		ResponseCode.setTextContent(this.responseCode);
		Body.appendChild(ResponseMessage);
		ResponseMessage.setTextContent(this.responseMessage);

		this.postProcess(document, this.institutionID);
	}
}
