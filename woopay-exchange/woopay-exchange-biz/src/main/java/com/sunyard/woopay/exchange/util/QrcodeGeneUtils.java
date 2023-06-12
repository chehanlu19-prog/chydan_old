package com.sunyard.woopay.exchange.util;

import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

 /**
  * @Description  生成二维码
  *   @Author lvzhen
  *   @Date 2023/06/06 16:36:32
  *  @version 1.0
  */
public class QrcodeGeneUtils {

	 /**
	  * 画图案
	  * @param content
	  * @param wight
	  * @param height
	  * @param margin
	  * @return
	  */
    public static BufferedImage generateQrCode(String content, int wight, int height, int margin) {
        BufferedImage image = QrCodeUtil.generate(
                content, // 二维码内容
                QrConfig.create()
                        .setWidth(wight) // 二维码的宽
                        .setHeight(height) // 二维码的高
                        .setMargin(margin)); // 边距
        return image;
    }

	/**
	 *
	 * @param image 二维码图片
	 * @param backImage 背景图片地址
	 * @param text 静态码中的文字内容
	 * @param savePath 保存静态码路径
	 * @param distancey Y轴坐标
	 * @return
	 */
    public static BufferedImage generateStaticCode(BufferedImage image, String backImage, String text, String savePath,int distancey) {

        try {
            // 画背景图片
            BufferedImage backgroundImage = ImageIO.read(new File(backImage));
            // 背景图片宽度
            int bgWidth = backgroundImage.getWidth();
            // 二维码宽度
            int qrWidth = image.getWidth();
            // 二维码距离背景图片横坐标（X）的距离，居中显示
            int distanceX = (bgWidth - qrWidth) / 2;
            // 二维码距离背景图片纵坐标（Y）的距离
            int distanceY = distancey;//460;
            // 基于背景图片对象backgroundImage打开绘图
            Graphics2D rng = backgroundImage.createGraphics();
            rng.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP));
            rng.drawImage(image, distanceX, distanceY, null);

            //设置字体
            Font font = new Font("PingFang SC", Font.BOLD, 48);
            rng.setFont(font);
            rng.setColor(new Color(121, 199, 152));
            // 获取当前文字的对象
            FontMetrics metrics = rng.getFontMetrics(font);
            // 文字在图片中的坐标
            //当前文字对象到横坐标（X）的距离
            int startX = (bgWidth - metrics.stringWidth(text)) / 2;
            //当前文字对象到纵坐标（Y）的距离
            int startY = backgroundImage.getHeight() - 270;
            rng.drawString(text, startX, startY);

            // 处理绘图
            rng.dispose();
            image = backgroundImage;
            image.flush();
            // 将绘制好的图片写入当前路径中
//            ImageIO.write(image, "png", new File(savePath));
			return image;

        } catch (Exception e) {
            e.printStackTrace();
        }
        // 图片类型
        return image;
    }

}
