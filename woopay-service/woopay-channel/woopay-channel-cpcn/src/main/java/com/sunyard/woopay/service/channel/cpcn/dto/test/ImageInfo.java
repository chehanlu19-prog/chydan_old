package com.sunyard.woopay.service.channel.cpcn.dto.test;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

@Data
@XStreamAlias("ImageInfo")
public class ImageInfo {
    private String ImageType;
    private String ImageContent;
}