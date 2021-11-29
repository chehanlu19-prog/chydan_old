package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName MerchantIntoPieceDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 商户进件请求实体类
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:33
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商户进件请求实体类")
public class MerchantIntoPieceDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "申请流水号")
    private String applyNo;
    @ApiModelProperty(value = "壹企付产品填写开户时上送的用户 ID")
    private String userID;
    @ApiModelProperty(value = "银行账户绑定流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "支付方式，10=微信，20=支付宝，40=银联")
    private String payWay;
    @ApiModelProperty(value = "行业类别")
    private String category;
    @ApiModelProperty(value = "客服电话（壹企付企业用户必传）")
    private String servicePhone;
    @ApiModelProperty(value = "平台名称")
    private String platformName;
    private ArrayList<AttachInfo> attachInfoList;
}
