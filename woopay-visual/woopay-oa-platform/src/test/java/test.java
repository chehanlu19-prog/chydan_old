import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.act.entity.LeaveBill;
import com.sunyard.woopay.common.core.constant.enums.TaskStatusEnum;
import com.sunyard.woopay.common.core.util.HttpTools;
import org.junit.Test;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/5/8 9:23
 */
//@RunWith(SpringJUnit4ClassRunner.class)
//@SpringBootTest(classes = WoopayActivitiApplication.class)
public class test {

	@Test
	public void creatTest(){
		LeaveBill leaveBill = new LeaveBill();
			leaveBill.setUsername("hongfuds");
			leaveBill.setDays(33);
			leaveBill.setContent("请假");
			leaveBill.setState(TaskStatusEnum.UNSUBMIT.getStatus());
			leaveBill.setTenantId(1);
		String respMsg = intoPost("creat",leaveBill);
		System.out.println("返回消息:" + respMsg);
	}

	@Test
	public void submitTest(){
		String leaveId = "15";
		String respMsg = intoPost("submit",leaveId);
		System.out.println("返回消息:" + respMsg);
	}

	private String intoPost(String url,Object params) {
		String apiUrl = "http://localhost:5005/retask/"+url;
		String respMsg = HttpTools.doPost(apiUrl, JSON.toJSONString(params));
		return respMsg;
	}
}
