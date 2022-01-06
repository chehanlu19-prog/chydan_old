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
 * @Description: 商户进件状态变更通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/7 16:27
 * @Version: V1.0
 */
@Data
public class Notice2736ReqTest extends TxBaseRequest {

	private String status;
	private String authStatus;
	private String responseCode;
	private String responseMessage;
	private String responseTime;
	private String institutionID;
	private String applyNo;
	private String userID;
	private String merchantID;

	public Notice2736ReqTest() {
		this.txCode = "2736";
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
		Element Status = document.createElement("Status");
		Element AuthStatus = document.createElement("AuthStatus");
		Element ResponseCode = document.createElement("ResponseCode");
		Element ResponseMessage = document.createElement("ResponseMessage");
		Element ResponseTime = document.createElement("ResponseTime");
		Element ApplyNo = document.createElement("ApplyNo");
		Element UserID = document.createElement("UserID");
		Element MerchantID = document.createElement("MerchantID");
		document.appendChild(Request);
		Request.setAttribute("version", "2.1");
		Request.appendChild(Head);
		Head.appendChild(TxCode);
		TxCode.setTextContent(this.txCode);
		Request.appendChild(Body);
		Body.appendChild(InstitutionID);
		InstitutionID.setTextContent(this.institutionID);
		Body.appendChild(AuthStatus);
		AuthStatus.setTextContent(this.authStatus);
		Body.appendChild(ApplyNo);
		ApplyNo.setTextContent(this.applyNo);
		Body.appendChild(UserID);
		UserID.setTextContent(this.userID);
		Body.appendChild(Status);
		Status.setTextContent(this.status);
		Body.appendChild(MerchantID);
		MerchantID.setTextContent(this.merchantID);
		Body.appendChild(ResponseTime);
		ResponseTime.setTextContent(this.responseTime);
		Body.appendChild(ResponseCode);
		ResponseCode.setTextContent(this.responseCode);
		Body.appendChild(ResponseMessage);
		ResponseMessage.setTextContent(this.responseMessage);

		this.postProcess(document, this.institutionID);
	}
}
