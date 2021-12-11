package com.sunyard.woopay.service.channel.cpcn.dto.notice;

import lombok.Data;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import payment.api.tx.TxBaseRequest;
import payment.api.vo.AuthTypeItem;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;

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
public class Notice4608ReqTest extends TxBaseRequest {

	private String institutionID;
	private String userID;
	private ArrayList<AuthTypeItem> authInfoList;

	public Notice4608ReqTest() {
		this.txCode = "4608";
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
		Element UserID = document.createElement("UserID");
		document.appendChild(Request);
		Request.setAttribute("version", "2.1");
		Request.appendChild(Head);
		Head.appendChild(TxCode);
		TxCode.setTextContent(this.txCode);
		Request.appendChild(Body);
		Body.appendChild(InstitutionID);
		InstitutionID.setTextContent(this.institutionID);
		Body.appendChild(UserID);
		UserID.setTextContent(this.userID);
		if (this.authInfoList != null && this.authInfoList.size() > 0) {
			for(int i = 0; i < this.authInfoList.size(); ++i) {
				AuthTypeItem authTypeItem = (AuthTypeItem)this.authInfoList.get(i);
				Element Item = document.createElement("Item");
				Element AuthType = document.createElement("AuthType");
				Element AuthFlag = document.createElement("AuthFlag");
				Element AuthInfo = document.createElement("AuthInfo");
				Item.appendChild(AuthType);
				Item.appendChild(AuthFlag);
				Item.appendChild(AuthInfo);
				AuthType.setTextContent(authTypeItem.getAuthType());
				AuthFlag.setTextContent(authTypeItem.getAuthFlag());
				AuthInfo.setTextContent(authTypeItem.getAuthInfo());
			}
		}

		this.postProcess(document, this.institutionID);
	}
}
