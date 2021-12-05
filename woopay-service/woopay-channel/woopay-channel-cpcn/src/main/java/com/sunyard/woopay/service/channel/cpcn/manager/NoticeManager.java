package com.sunyard.woopay.service.channel.cpcn.manager;

import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName NoticeManager
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.manager
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/5 9:41
 * @Version: V1.0
 */
@Service
@Slf4j
public class NoticeManager {

	@Autowired
	private TxnSendService txnSendService;

	@Autowired
	private WoopayConfig woopayConfig;
}
