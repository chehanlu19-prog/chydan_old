package com.sunyard.woopay.service.message.dto;

import com.sunyard.woopay.service.message.entity.UserInfo;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 邮件接收人实体类
 * @date 2022-03-01 15:24:14
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "邮件接收人实体类")
public class EmailUserDto implements Serializable {

	/**
	 * 收件人
	 */
	private List<UserInfo> senderList;

	/**
	 * 抄送人
	 */
	private List<UserInfo> ccList;
}
