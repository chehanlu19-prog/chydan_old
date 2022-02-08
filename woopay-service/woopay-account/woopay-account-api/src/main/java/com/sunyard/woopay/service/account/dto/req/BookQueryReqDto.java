package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 电子账簿查询
 * @author daoq.c
 * @date 2022-01-10 14:41:04
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "电子账簿查询请求DTO")
public class BookQueryReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @NotNull
    @ApiModelProperty(value="电子账簿类型：01-收款账簿，02-退款备付金账簿，03-营销账簿，04-服务费账簿，05-资金账簿")
    private String bookType;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}