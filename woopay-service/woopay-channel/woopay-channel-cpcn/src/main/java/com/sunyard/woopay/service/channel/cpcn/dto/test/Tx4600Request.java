package com.sunyard.woopay.service.channel.cpcn.dto.test;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

import java.util.ArrayList;

/**
 * @ClassName Tx4600Request
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/19 10:41
 * @Version: V1.0
 */
@Data
public class Tx4600Request {

    @XStreamAlias("InstitutionID")
    private String InstitutionID;
    @XStreamAlias("TxSN")
    private String TxSN;
    @XStreamAlias("BusinessType")
    private String BusinessType;
    @XStreamAlias("UserType")
    private String UserType;
    @XStreamAlias("UserID")
    private String UserID;
    @XStreamAlias("ImageInfoList")
    private ArrayList<ImageInfo> ImageInfoList;

}
