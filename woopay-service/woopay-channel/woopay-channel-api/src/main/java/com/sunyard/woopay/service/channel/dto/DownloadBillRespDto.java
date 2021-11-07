package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 对账单下载响应DTO
 * @Author caodaoqiang
 * @Date 2019/3/15 14:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DownloadBillRespDto {

	private String fileId;
}
