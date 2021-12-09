package com.sunyard.woopay.common.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/14 0014 11:20
 * @Description: 队列消息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "统一队列消息对象")
public class MessageDto implements Serializable {

    @ApiModelProperty(value = "消息ID")
    private String messageId;

    @ApiModelProperty(value = "消息类型")
    private String messageType;

    @ApiModelProperty(value = "消息内容（JSON字符串）")
    private String messageData;

    @ApiModelProperty(value = "通知次数")
    private int notifyCount;

    @ApiModelProperty(value = "创建时间")
    private String createTime;
}
