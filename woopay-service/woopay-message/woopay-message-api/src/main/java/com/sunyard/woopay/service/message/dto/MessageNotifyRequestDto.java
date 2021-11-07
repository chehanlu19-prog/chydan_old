package com.sunyard.woopay.service.message.dto;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.constant.enums.ParamException;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/4/9 10:14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "消息通知请求DTO")
public class MessageNotifyRequestDto implements Serializable, Validate {

    /**
     * 事件编号
     */
    @ApiModelProperty(value = "事件编号")
    private String eventId;

    /**
     * 系统编号
     */
    @ApiModelProperty(value = "系统编号")
    private String systemId;


    /**
     * 目标地址
     */
    @ApiModelProperty(value = "目标地址, 事件路由类型为静态地址时可为空")
    private String destination;

    /**
     * 消息内容
     */
    @ApiModelProperty(value = "消息内容, 限定为JSON格式")
    private String content;

    @Override
    public void validateParam() {
        if (StringUtils.isEmpty(eventId)) {
            throw new MessageNotifyException(ParamException.LACK_EVENT_ID);
        }
        if (StringUtils.isEmpty(systemId)) {
            throw new MessageNotifyException(ParamException.LACK_SYSTEM_ID);
        }
        if (StringUtils.isEmpty(content)) {
            throw new MessageNotifyException(ParamException.LACK_MESSAGE_CONTENT);
        }
    }
}
