package com.sunyard.woopay.act.controller;

import com.sunyard.woopay.act.dto.RecheckBillDto;
import com.sunyard.woopay.act.dto.RefundOrdDto;
import com.sunyard.woopay.act.service.RecheckBillService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.xss.core.XssCleanIgnore;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/baseHandle")
public class BaseHandleController {
    @Autowired
    private RecheckBillService recheckBillService;

    /**
     * 订单退款申请--走工作流审批（创建）
     * @param reqDto
     * @return
     */
//    @Inner
    @PostMapping( value = "refundOrdOA" )
    @XssCleanIgnore
    @SysLog("发起订单退款一个流程，等待经办复核")
//    @PreAuthorize("@pms.hasPermission('ordRefoundReview')" )
    public R orderTaskCreate(@RequestBody RefundOrdDto refundOrdDto) {
//        RecheckBill recheckBill=new RecheckBill();
//        recheckBill.setUsername(SecurityUtils.getUser().getUsername());
//        reqDto.getBizContent();

        return  R.ok(recheckBillService.taskCreate(refundOrdDto));
    }

    @PostMapping("/rechekTaskSubmit")
    @XssCleanIgnore
    @SysLog("退款订单经办复核")
    public R submitTask(@RequestBody RecheckBillDto recheckBillDto) {
        return R.ok(recheckBillService.recheckTaskSubmit(recheckBillDto));
    }


    @GetMapping("/checkTask/{mchOrdId}" )
    @XssCleanIgnore
    public R checkTask(@PathVariable("mchOrdId" ) String mchOrdId) {
        return  R.ok(recheckBillService.checkTask(mchOrdId));
    }

}
