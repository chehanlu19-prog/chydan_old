package com.sunyard.woopay.service.channel.cpcn.dto.test;

import com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600.ImageInfo;
import com.sunyard.woopay.service.channel.cpcn.dto.TxBaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;

/**
 * @ClassName Tx4600Request
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/19 10:41
 * @Version: V1.0
 */
@Data
public class Tx4600Request extends TxBaseRequest {

    @XStreamAlias("InstitutionID")
    private String institutionID;

    @XStreamAlias("TxSN")
    private String txSN;

    @XStreamAlias("BusinessType")
    private String businessType;

    @XStreamAlias("UserType")
    private String userType;

    @XStreamAlias("UserID")
    private String userID;

    @XStreamAlias("ImageInfoList")
    private ArrayList<ImageInfo> imageInfoList;

    public Tx4600Request() {
        this.txCode = "4600";
    }

    @Override
    public void process() throws Exception {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        Document document = documentBuilder.newDocument();
        Element Request = document.createElement("Request");
        Element Head = document.createElement("Head");
        Element TxCode = document.createElement("TxCode");
        Element Body = document.createElement("Body");
        Element InstitutionID = document.createElement("InstitutionID");
        Element TxSN = document.createElement("TxSN");
        Element BusinessType = document.createElement("BusinessType");
        Element UserType = document.createElement("UserType");
        Element UserID = document.createElement("UserID");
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
        Body.appendChild(BusinessType);
        BusinessType.setTextContent(this.businessType);
        Body.appendChild(UserType);
        UserType.setTextContent(this.userType);
        Body.appendChild(UserID);
        UserID.setTextContent(this.userID);
        if (this.imageInfoList != null && this.imageInfoList.size() > 0) {
            for(int i = 0; i < this.imageInfoList.size(); ++i) {
                ImageInfo imageInfos = this.imageInfoList.get(i);
                Element ImageInfo = document.createElement("ImageInfo");
                Element ImageType = document.createElement("ImageType");
                Element ImageContent = document.createElement("ImageContent");
                Body.appendChild(ImageInfo);
                ImageInfo.appendChild(ImageType);
                ImageInfo.appendChild(ImageContent);
                ImageType.setTextContent(imageInfos.getImageType());
                ImageContent.setTextContent(imageInfos.getImageContent());
            }
        }

        this.postProcess(document, this.institutionID);
    }
}
