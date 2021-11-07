package com.sunyard.woopay.credit.dto.open;

import lombok.Data;

import java.io.File;
import java.util.Map;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class MediaImagesReq {
	private File file;
	private Map<String,String> meta;
}
