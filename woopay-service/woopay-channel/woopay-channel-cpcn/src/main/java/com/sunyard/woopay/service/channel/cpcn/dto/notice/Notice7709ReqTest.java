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
 * @Description: 壹企付用户签约成功后台通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/7 16:27
 * @Version: V1.0
 */
@Data
public class Notice7709ReqTest extends TxBaseRequest {

	private String institutionID;
	private String applyNo;
	private String status;
	private String signTime;
	private String phoneNumber;

	public Notice7709ReqTest() {
		this.txCode = "7709";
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
		Element ApplyNo = document.createElement("ApplyNo");
		Element Status = document.createElement("Status");
		Element SignTime = document.createElement("SignTime");
		Element PhoneNumber = document.createElement("PhoneNumber");

		document.appendChild(Request);
		Request.setAttribute("version", "2.1");
		Request.appendChild(Head);
		Head.appendChild(TxCode);
		TxCode.setTextContent(this.txCode);
		Request.appendChild(Body);
		Body.appendChild(InstitutionID);
		InstitutionID.setTextContent(this.institutionID);
		Body.appendChild(ApplyNo);
		ApplyNo.setTextContent(this.applyNo);
		Body.appendChild(SignTime);
		SignTime.setTextContent(this.signTime);
		Body.appendChild(PhoneNumber);
		PhoneNumber.setTextContent(this.phoneNumber);
		Body.appendChild(Status);
		Status.setTextContent(this.status);

		this.postProcess(document, this.institutionID);
	}
}
