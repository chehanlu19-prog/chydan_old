package com.sunyard.woopay.service.channel.cpcn.dto;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 19:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommonResHead {
    /**
     * 交易编码
     */
    @XStreamAlias("Code")
    private String code;

	/**
	 * 响应消息
	 */
	@XStreamAlias("Message")
	private String message;
}
