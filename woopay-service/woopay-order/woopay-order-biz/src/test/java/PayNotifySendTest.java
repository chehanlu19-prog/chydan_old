import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.channel.dto.request.RefundDto;
import com.sunyard.woopay.service.channel.dto.request.SplitItem;
import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.manager.PayOrderMessage;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: NotifySendTest
 * @PackageName: PACKAGE_NAME
 * @Author: zhix.huang
 * @Date: 2021/12/21 11:24
 * @Version: V1.0
 **/
@Slf4j
@Component
@SpringBootTest(classes = WoopayOrderApplication.class)
public class PayNotifySendTest {

	@Autowired
	private PayOrderMessage payOrderMessage;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private OrderLogPayService orderLogPayService;

	@Autowired
	private OrderLogGalleryService orderLogGalleryService;

	@Test
	public void mchSendMessage(){
		String message = "支付成功结果通知";
		OrderLogPay orderLogPay = orderLogPayService.queryByOrderId("534112623084437504",null);
		String[] str = new String[]{"1","2","3"};
		log.info("log",str);
//		R r=payOrderMessage.sendToMessageNotify(orderLogPay);
//		if(r.getData() == null){
//			throw new RuntimeException("不支持该交易类型");
//		}
	}

	@Test
	public void testJson(){
		//根据订单号查原支付或还款的通道流水
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("order_type", OrderTypeEnum.PAY.getCode());
		queryWrapper.eq("order_id","524583895014834176");
		queryWrapper.eq("trx_status", GalleryOrderStatusEnum.PAY_SUCCESS.getCode());
		OrderLogGallery oriOrderLogGallery=orderLogGalleryService.getOne(queryWrapper);
		RefundDto refundDto = new RefundDto();
		//ArrayList splitItemsList = (ArrayList) JSONUtil.toList(JSONUtil.toJsonStr(oriOrderLogGallery.getRemark()), List.class);

		List<SplitItem> splitItemsList = JSON.parseArray(JSONUtil.toJsonStr(oriOrderLogGallery.getRemark()), SplitItem.class);

		log.error("splitItemsList:{}",splitItemsList);
		ArrayList<SplitItem> splitItems = new ArrayList<>();
		for (SplitItem splitItem : splitItemsList){
			SplitItem newSplitItem = new SplitItem();
			newSplitItem.setSplitTxSN(sequence.nextNo());
			newSplitItem.setSplitAmount(splitItem.getSplitAmount());
			newSplitItem.setSplitUserID(splitItem.getSplitUserID());
			splitItems.add(newSplitItem);
		}

		refundDto.setSplitItemsList(splitItems);
		log.info("refundDto==={}",refundDto);

	}






}
