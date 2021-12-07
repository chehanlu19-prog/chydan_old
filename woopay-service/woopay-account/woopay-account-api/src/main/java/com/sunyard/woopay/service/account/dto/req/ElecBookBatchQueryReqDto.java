package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 电子账簿查询
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账簿查询请求DTO")
public class ElecBookBatchQueryReqDto implements Serializable,Validate {

    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @ApiModelProperty(value="电子账簿类型：01-收款账簿，02-退款备付金账簿，03-营销账簿，04-服务费账簿，05-资金账簿")
    private String bookType;

    @Override
    public void validateParam() {
        // TODO 参数校验

    }
}