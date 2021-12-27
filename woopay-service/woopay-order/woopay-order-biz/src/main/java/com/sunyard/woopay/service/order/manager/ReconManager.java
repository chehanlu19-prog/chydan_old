package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.service.order.service.Impl.ReconServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/22 16:12
 */
@Service
public class ReconManager {
    @Autowired
    private ReconServiceImpl reconService;

    public Boolean actualRecon(String reconDate) {
        return reconService.actualRecon(reconDate);
    }
}
