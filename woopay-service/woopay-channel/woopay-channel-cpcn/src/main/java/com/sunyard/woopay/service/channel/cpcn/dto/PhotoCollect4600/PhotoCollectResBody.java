package com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600;

import com.thoughtworks.xstream.annotations.XStreamAlias;

/**
 * @ClassName PhotoCollectResBody
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600
 * @Description: 影印件采集响应参数实体
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 10:39
 * @Version: V1.0
 */
public class PhotoCollectResBody {

    /**
     * 交易流水号
     */
    @XStreamAlias("TxSN")
    private String txSN;

    /**
     * 交易状态：
     * 20=采集成功
     * 30=采集失败
     */
    @XStreamAlias("Status")
    private String status;

    /**
     * 响应代码，Status=30 时必填
     */
    @XStreamAlias("ResponseCode")
    private String responseCode;

    /**
     * 响应消息，Status=30 时必填
     */
    @XStreamAlias("ResponseMessage")
    private String responseMessage;
}
