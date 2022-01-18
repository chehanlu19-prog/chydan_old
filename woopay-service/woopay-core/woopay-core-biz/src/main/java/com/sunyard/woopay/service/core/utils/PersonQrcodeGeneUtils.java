package com.sunyard.woopay.service.core.utils;

import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PersonQrcodeGeneUtils {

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
	 * @param bgPath 背景图片路径
	 * @param text 静态码中的文字内容
	 * @param savePath 保存静态码路径
	 * @return
	 */
    public static boolean generateStaticCode(BufferedImage image, String bgPath, String text, String savePath) {

        try {
            // 画背景图片
            BufferedImage backgroundImage = ImageIO.read(new File(bgPath));
            // 背景图片宽度
            int bgWidth = backgroundImage.getWidth();
            // 二维码宽度
            int qrWidth = image.getWidth();
            // 二维码距离背景图片横坐标（X）的距离，居中显示
            int distanceX = (bgWidth - qrWidth) / 2;
            // 二维码距离背景图片纵坐标（Y）的距离
            int distanceY = 575;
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
            ImageIO.write(image, "png", new File(savePath));

        } catch (IOException e) {
            e.printStackTrace();
        }
        // 图片类型
        return true;
    }


    public static void combTwo(BufferedImage pic1, BufferedImage pic2,String desPath,boolean isHorizontal) {
        int w1 = pic1.getWidth();
        int h1 = pic1.getHeight();

        int w2 = pic2.getWidth();
        int h2 = pic2.getHeight();

        int[] picArrayOne = new int[w1 * h1];
        picArrayOne = pic1.getRGB(0, 0, w1, h1, picArrayOne, 0, w1);
        int[] picArrayTwo = new int[w2 * h2];
        picArrayTwo = pic2.getRGB(0, 0, w2, h2, picArrayTwo, 0, w2);

        // 生成新的图片
		BufferedImage desImag = null;
		if (isHorizontal) {
			desImag = new BufferedImage(w1 + w2, h1, BufferedImage.TYPE_INT_RGB);
			desImag.setRGB(0, 0, w1, h1, picArrayOne, 0, w1);
			desImag.setRGB(w1, 0, w2, h2, picArrayTwo, 0, w2);
		} else {
			// 垂直合并
			desImag = new BufferedImage(w1, h1 + h2, BufferedImage.TYPE_INT_RGB);
			desImag.setRGB(0, 0, w1, h1, picArrayOne, 0, w1);
			desImag.setRGB(0, h1, w2, h2, picArrayTwo, 0, w2);
		}
        try {
            ImageIO.write(desImag, "jpg", new File(desPath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
