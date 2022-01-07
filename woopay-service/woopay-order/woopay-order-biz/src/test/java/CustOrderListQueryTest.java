import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.dto.req.QueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryRespDto;
import com.sunyard.woopay.service.order.manager.PayOrderManager;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName: CustOrderListQueryTest
 * @Deescription: TODO
 * @Author: guangw.dang
 * @Date: 2022/1/6 16:32
 * @Version: V1.0
 **/
@Slf4j
@Component
@SpringBootTest(classes = WoopayOrderApplication.class)
public class CustOrderListQueryTest {

	@Autowired
	private PayOrderManager payOrderManager;

	@Test
	public void getOrderLogRePayPage(){
		QueryReqDto queryReqDto = new QueryReqDto();
		queryReqDto.setQueryType("4");
		queryReqDto.setCustomerId("12123");
		R r = payOrderManager.custOrderListQuery(queryReqDto);
		QueryRespDto queryRespDto = (QueryRespDto) r.getData();
		System.out.println(JSONUtil.toJsonStr(queryRespDto));
	}
}
