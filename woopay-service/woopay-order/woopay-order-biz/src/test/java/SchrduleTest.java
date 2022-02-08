import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.schedule.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName: SchrduleTest
 * @Deescription: 定时任务测试
 * @Author: guangw.dang
 * @Date: 2021/12/23 10:59
 * @Version: V1.0
 **/
@Slf4j
@Component
@SpringBootTest(classes = WoopayOrderApplication.class)
public class SchrduleTest {

	@Autowired
	private OrderCloseSchedule orderCloseSchedule;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private RefundSplitSchedule refundSplitSchedule;

	@Autowired
	private GallerySplitSchedule gallerySplitSchedule;

	@Autowired
	private GallerySplitQuerySchedule gallerySplitQuerySchedule;

	@Autowired
	private UpdateRepaymentPlanSchedule updateRepaymentPlanSchedule;

	@Autowired
	private QuerySchedule querySchedule;

	@Autowired
	private RefundAcctSchedule refundAcctSchedule;



	@Test
	public void orderCloseTest(){
		orderCloseSchedule.orderClose();
	}

//	public static void main(String[] args) {
//		String apiUrl = "http://localhost:8083/ord1/repay/acct";
//		HttpUtil.post(apiUrl, (String) null);
////		HttpRequest post = HttpUtil.createPost(apiUrl);
//	}

	@Test
	public void paySplitTest(){
		paySplitSchedule.splitAcctSchedule();
	}

	@Test
	public void refundSplitTest(){ refundSplitSchedule.refundSplitSchedule();
	}

	@Test
	public void gallerySplitTest(){ gallerySplitSchedule.gallerySplit();
	}

	@Test
	public void gallerySplitQueryTest(){ gallerySplitQuerySchedule.gallerySplitQuery();
	}

	@Test
	public void updateRepaymentPlan(){
		updateRepaymentPlanSchedule.updateRepaymentPlan();
	}

	@Test
	public void payResultQuery(){
		querySchedule.payResultQuery();
	}

	@Test
	public void invokeRefundAcct(){
		refundAcctSchedule.invokeRefundAcct();
	}


}
