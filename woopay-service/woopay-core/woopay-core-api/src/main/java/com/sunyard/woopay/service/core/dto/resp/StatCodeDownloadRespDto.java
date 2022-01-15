package com.sunyard.woopay.service.core.dto.resp;

import lombok.Data;

import java.io.OutputStream;

@Data
public class StatCodeDownloadRespDto {

	private OutputStream outputStream;
}
