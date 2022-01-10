package com.sunyard.woopay.data.po;

import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/17 10:59
 */
@Data
public class ElecBookPo extends AcctInfoElecBook {

    /**
     * 账户名称
     */
    @ApiModelProperty(value = "账户名称")
    private String acctName;

    /**
     * 外部通道用户号
     */
    @ApiModelProperty(value = "外部通道用户号")
    private String outUserId;

    /**
     * 所属源类型
     */
    @ApiModelProperty(value = "所属源类型")
    private String blngSrcTp;

    /**
     * 所属源编号
     */
    @ApiModelProperty(value = "所属源编号")
    private String blngSrcId;

    /**
     * 通道编号
     */
    @ApiModelProperty(value = "通道编号")
    private String galleryId;
}
