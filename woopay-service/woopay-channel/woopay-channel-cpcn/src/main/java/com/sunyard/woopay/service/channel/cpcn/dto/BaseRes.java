package com.sunyard.woopay.service.channel.cpcn.dto;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 19:15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseRes {
    /**
     * 统一报文头
     */
    @XStreamAlias("Head")
    private CommonResHead commonResHead;

    /**
     * 版本
     */
    @XStreamAsAttribute
    private String version;
}
