package com.sunyard.woopay.service.channel.cpcn.dto.response;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;
import payment.api.tx.foundationaccount.Tx4616Response;

/**
 * @ClassName Tx4600ResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.response
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/22 20:26
 * @Version: V1.0
 */
@Data
@XStreamAlias("Response")
public class Tx4616ResDto {

    @XStreamAlias("Head")
    private CommonResHead commonResHead;
    @XStreamAlias("Body")
    private Tx4616Response tx4616Response;
}
