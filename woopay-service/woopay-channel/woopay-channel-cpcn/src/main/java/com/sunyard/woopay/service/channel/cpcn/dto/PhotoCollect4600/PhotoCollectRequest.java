package com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName PhotoCollectRequest
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600
 * @Description: 影印件采集响应参数实体
 * @Author: guangw.dang
 * @Date: 2021/11/21 10:25
 * @Version: V1.0
 */
@Data
@XStreamAlias("Request")
public class PhotoCollectRequest extends BaseRequest {
    /**
     * 报文体
     */
    @XStreamAlias("Body")
    private PhotoCollectReqBody photoCollectReqBody;

    public PhotoCollectRequest(PhotoCollectReqBody photoCollectReqBody,String url){
        super("4600", url);
        this.photoCollectReqBody = photoCollectReqBody;
    }
}
