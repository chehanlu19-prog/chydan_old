package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.dto.req.CapitalLogCreateReqDto;
import com.kuye.chydan.service.order.dto.req.GalleryLogUpdateReqDto;
import com.kuye.chydan.service.order.dto.resp.GalleryCreateRespDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.core.service.CapitalLogGalleryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @Auther: hwx
 */
@Slf4j
@Service
@AllArgsConstructor
public class CapitalLogManager {



	@Autowired
	private CapitalLogGalleryService capitalLogGalleryService;

    /**
     * 登记订单支付通道流水表
     * 1.登记订单支付通道流水表
     * 2.返回结果
     *
     * @param reqDto
     * @return
     */
	public R<GalleryCreateRespDto> galleryCreate(CapitalLogCreateReqDto reqDto) {
        try {
            reqDto.validateParam();
            //登记订单支付通道流水表
            CapitalLogGallery orderLogGallery = new CapitalLogGallery();
            BeanUtils.copyProperties(reqDto, orderLogGallery);

			capitalLogGalleryService.saveInfo(orderLogGallery);
            //返回结果
            GalleryCreateRespDto respDto = new GalleryCreateRespDto();
            respDto.setGalleryOrderId(orderLogGallery.getTradeNo());
            respDto.setOrderId(orderLogGallery.getTradeNo());
            return R.ok(respDto);
        } catch (Exception e) {
            log.error("登记订单支付通道流水表失败！", e);
			return R.failed( e.getMessage());
        }
    }

    public R galleryLogUpdate(CapitalLogGallery orderLogGallery) {
        orderLogGallery.setUpdatedTime(LocalDateTime.now());
        if (!capitalLogGalleryService.updateById(orderLogGallery)) {
            R.failed("更新通道流水表信息失败！");
        }
        return R.ok();
    }

}
