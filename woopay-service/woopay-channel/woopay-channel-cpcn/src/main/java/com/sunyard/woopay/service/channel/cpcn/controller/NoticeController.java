package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.service.channel.cpcn.manager.NoticeManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName NaticeController
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.controller
 * @Description: 结果通知接口
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/5 9:40
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping
public class NoticeController {

	@Autowired
	private NoticeManager noticeManager;

	//@Inner(value = false)
	//@RequestMapping("/photoCopyCollectNotice")
	//public R photoCopyCollectNotice(String request) {
	//	try {
	//		return noticeManager.photoCopyCollectNotice(request);
	//	}catch (Exception e) {
	//		log.info("系统异常", e);
	//		return R.failed(e.getMessage());
	//	}
	//}

}
