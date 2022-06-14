package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.sunyard.woopay.common.core.dto.Validate;
import lombok.Data;

import java.io.Serializable;

/**
 * @author ：hwx
 * @date ：Created in 2022/5/31 18:17
 * @description：账簿内资金划转请求dto
 * @modified By：
 * @version: 1.0
 */
@Data
@ApiModel(value = "账簿内资金划转请求dto")
public class TransElecDto implements Serializable,Validate {
    @NotNull
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @NotNull
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @NotNull
    @ApiModelProperty(value="电子账簿类型")
    private String bookType;

    @NotNull
    @ApiModelProperty(value="划转类型 0-余额转冻结 1-冻结转余额")
    private String transType;

    @NotNull
    @ApiModelProperty(value="操作金额")
    private String transAmt;

    private String galleryId;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}
