package com.sunyard.woopay.service.channel.cpcn.dto.response;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;
import payment.api.tx.foundationaccount.Tx4664Response;

/**
 * @ClassName Tx4663ResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Version: V1.0
 */
@Data
@XStreamAlias("Response")
public class Tx4664ResDto {

    @XStreamAlias("Head")
    private CommonResHead commonResHead;
    @XStreamAlias("Body")
    private Tx4664Response tx4664Response;
}
