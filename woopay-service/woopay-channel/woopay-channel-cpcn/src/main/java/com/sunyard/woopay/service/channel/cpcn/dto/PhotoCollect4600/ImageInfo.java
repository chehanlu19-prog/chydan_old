package com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

@Data
public class ImageInfo {

    /**
     * 影印件类别：
     * 10=身份证人像面
     * 11=身份证国徽面
     * 12=活体照片
     * 13=经办人身份证正面
     * 14=经办人身份证反面
     * 20=统一社会信用代码证
     * 21=基本户开户证明
     * 30=个体工商营业执照
     * 40=用信凭证(新增)
     * 50=港澳居民来往内地通行证正面
     * 51=港澳居民来往内地通行证反面
     * 55=台湾居民来往大陆通行证正面
     * 56=台湾居民来往大陆通行证反面
     * 60=外国护照正面
     * 61=外国护照反面
     */
    @XStreamAlias("ImageType")
    private String imageType;

    /**
     * 影印件,图片 JPG 格式，大小不超过 500KB，图片二进制数据转BASE64 编码
     */
    @XStreamAlias("ImageContent")
    private String imageContent;

}