package com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName PhotoCollectResponse
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600
 * @Description: 影印件采集响应参数
 * @Author: guangw.dang
 * @Date: 2021/11/21 10:47
 * @Version: V1.0
 */
@Data
@XStreamAlias("Response")
public class PhotoCollectResponse {

    @XStreamAlias("Head")
    private CommonResHead commonResHead;
    @XStreamAlias("Body")
    private PhotoCollectResBody photoCollectResBody;
}
