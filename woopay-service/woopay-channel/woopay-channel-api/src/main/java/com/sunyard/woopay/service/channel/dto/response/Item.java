package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName Item
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 16:16
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户账户明细，出现 0-n 次")
public class Item {

    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "交易类型")
    private String txType;
    @ApiModelProperty(value = "账户交易时间")
    private String txTime;
    /**
     * 收支标识：
     * 10=收
     * 20=支
     * 30=冻结
     * 40=冲正
     * 50=在途结转
     * 60=解冻
     */
    @ApiModelProperty(value = "收支标识")
    private String operation;
    @ApiModelProperty(value = "发生额 单位：元")
    private long amount;
    @ApiModelProperty(value = "期末在途余额 单位：元")
    private String receivable;
    @ApiModelProperty(value = "冻结余额 单位：元")
    private String frozen;
    @ApiModelProperty(value = "期末可用余额 单位：元")
    private String balance;
    @ApiModelProperty(value = "备注")
    private String remark;
}
