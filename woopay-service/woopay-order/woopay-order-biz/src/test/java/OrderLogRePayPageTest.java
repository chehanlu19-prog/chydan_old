import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogRePayReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogRePayRespDto;
import com.sunyard.woopay.service.order.service.OrderLogRePayService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName: OrderLogRePayPageTest
 * @Deescription: 还款订单流水表查询
 * @Author: guangw.dang
 * @Date: 2022/1/6 14:45
 * @Version: V1.0
 **/
@Slf4j
@Component
@SpringBootTest(classes = WoopayOrderApplication.class)
public class OrderLogRePayPageTest {

	@Autowired
	private OrderLogRePayService orderLogRePayService;

	@Test
	public void getOrderLogRePayPage(){
		Page page = new Page();
		page.setCurrent(1);
		page.setSize(20);
		QueryOrderLogRePayReqDto queryOrderLogRePayReqDto = new QueryOrderLogRePayReqDto();
		QueryOrderLogRePayRespDto queryOrderLogRePayRespDto = orderLogRePayService.queryOrderLogRePayPage(page, queryOrderLogRePayReqDto);
		System.out.println(JSONUtil.toJsonStr(queryOrderLogRePayRespDto));
	}
}
