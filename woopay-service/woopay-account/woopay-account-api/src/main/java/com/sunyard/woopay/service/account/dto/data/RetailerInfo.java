package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 个体工商信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "个体工商信息")
public class RetailerInfo {

    @ApiModelProperty(value = "个体工商注册号码")
    private String retailerRegNumber;
    @ApiModelProperty(value = "个体工商字号")
    private String retailerName;
    @ApiModelProperty(value = "个体工商照扫描件")
    private String copy;
    @ApiModelProperty(value = "个体工商执照发证日")
    private String retailerLicenseIssDate;
    @ApiModelProperty(value = "个体工商执照到期日")
    private String retailerLicenseExpiryDate;
    @ApiModelProperty(value = "组成形式，10=个人经营，20=家庭经营")
    private String retailerFormation;
    /**
     * 注：银行存管模式必填；常驻信息包括（国家、省、市、县、详细地址 ）
     * 若填写地址为网址时，需将以下指定字符做转换，转换规则如下：
     * &(逻辑与) &amp;	<(小于) &lt;	>(大于) &gt;
     * "(双引号) &quot;	'(单引号) &apos;
     * 例如：
     * http://www.taobao.com?username=admin&password=cfca
     * 需转换成
     * http://www.taobao.com?username=admin&amp;password=cfca
     */
    @ApiModelProperty(value = "经营地址")
    private String retailerAddress;
    @ApiModelProperty(value = "省份")
    private String retailerProvince;
    @ApiModelProperty(value = "城市")
    private String retailerCity;
    @ApiModelProperty(value = "区/县")
    private String retailerDistrict;
    @ApiModelProperty(value = "经营范围")
    private String retailerBusinessScope;
}
