import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(contextId = "woopay-calc-biz",value = SecurityConstants.FROM_IN)
public interface FeginClientService {

    @RequestMapping("/getSecretKeyByBizSysId")
    R getByBizSysId(@RequestParam(value = "bizSysId")String bizSysId);
}
