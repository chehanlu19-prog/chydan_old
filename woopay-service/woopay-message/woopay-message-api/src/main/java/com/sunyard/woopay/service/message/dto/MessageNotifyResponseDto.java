package com.sunyard.woopay.service.message.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/4/9 10:14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "消息通知应答DTO")
public class MessageNotifyResponseDto {

    /**
     * 消息受理结果
     */
    @ApiModelProperty(value = "消息受理结果, S-成功 F-失败")
    private String result;

    /**
     * 消息受理结果描述
     */
    @ApiModelProperty(value = "消息受理结果描述")
    private String resultMsg;

    /**
     * 任务编号
     */
    @ApiModelProperty(value = "任务编号")
    private String taskId;

    /**
     * 消息受理成功
     * @param taskId
     * @return
     */
    public static MessageNotifyResponseDto ok(String taskId) {
        return new MessageNotifyResponseDto("S", "发送消息中心成功", taskId);
    }


    /**
     * 消息受理失败
     * @return
     */
    public static MessageNotifyResponseDto failed() {
        return new MessageNotifyResponseDto("F", "发送消息中心失败", null);
    }
}
