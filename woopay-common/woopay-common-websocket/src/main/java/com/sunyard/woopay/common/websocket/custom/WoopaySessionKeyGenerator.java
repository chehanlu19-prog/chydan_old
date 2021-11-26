package com.sunyard.woopay.common.websocket.custom;

import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.websocket.holder.SessionKeyGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketSession;

/**
 * @author woopay
 * @date 2021/10/4 websocket session 标识生成规则
 */
@Configuration
@RequiredArgsConstructor
public class WoopaySessionKeyGenerator implements SessionKeyGenerator {

	private final ServiceInstance instance;

	/**
	 * 获取当前session的唯一标识
	 * @param webSocketSession 当前session
	 * @return session唯一标识
	 */
	@Override
	public Object sessionKey(WebSocketSession webSocketSession) {

		Object obj = webSocketSession.getAttributes().get("USER_KEY_ATTR_NAME");

		if (obj instanceof WoopayUser) {
			WoopayUser user = (WoopayUser) obj;
			// IP:port:userId 作为唯一区分
			return String.format("%s:%s:%s", instance.getHost(), instance.getPort(), user.getId());
		}

		return null;
	}

}
