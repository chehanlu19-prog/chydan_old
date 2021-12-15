package com.sunyard.woopay.credit.service.sendFunder;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/15
 */
public interface FunderClient {

	<T extends FunderResponseContent> FunderResponse<T> funderExecute (FunderRequestContent<T> content) throws Exception;
}
