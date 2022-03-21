package com.sunyard.woopay.data.po;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author ：hwx
 * @date ：Created in 2022/3/7
 * @description：客户信息查询返回值dto
 * @modified By：
 * @version: 1.0
 */
@Data
@ApiModel(value = "客户信息查询返回值dto")
public class CustResultDto extends ApiRespContentDto implements Serializable {

    @ApiModelProperty(value = "客户Id")
    private String customerId;

    @ApiModelProperty(value = "客户授信状态")
    private String custCreditStatus;

    @ApiModelProperty(value = "授信失败错误码")
    private String creditErrorCode;

    @ApiModelProperty(value = "授信额度")
    private String defaultQuota;

    @ApiModelProperty(value="可用额度")
    private String usableQuota;
}
