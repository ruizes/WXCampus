package com.wxcampus.util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * 图片辅助处理类。提供图片写入与压缩的方法。
 */
public class ToDealImage {

	public static boolean writeImageToFile(Image image, String filepath) {
		int end_index = filepath.lastIndexOf(".") + 1;
		if (end_index == 0)
			return false;
		String end_name = filepath.substring(end_index, filepath.length());
		try {
			BufferedImage buff_image = null;
			if (end_name.equals("png")) {
				buff_image = new BufferedImage(image.getWidth(null),
						image.getHeight(null), BufferedImage.TYPE_INT_ARGB);
			} else {
				buff_image = new BufferedImage(image.getWidth(null),
						image.getHeight(null), BufferedImage.TYPE_INT_RGB);
			}
			Graphics2D g2 = (Graphics2D) buff_image.getGraphics();
			g2.drawImage(image, 0, 0, null);
			ImageIO.write(buff_image, end_name, new File(filepath));
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}

	public static boolean zipTo200(String oldPath, String newPath) {
		int edge = 200;
		ImageIcon image_icon = new ImageIcon(oldPath);
		Image image = ZipImage(image_icon.getImage(), edge, edge);
		return writeImageToFile(image, newPath);
	}

	public static Image ZipImage(Image image_input, int rect_width,
			int rect_hight) {
		ImageIcon image = new ImageIcon(image_input);
		if (image.getIconWidth() > rect_width) {
			int image_hight = (int) (image.getIconHeight() * ((double) rect_width / image
					.getIconWidth()));
			image.setImage(image.getImage().getScaledInstance(rect_width,
					image_hight, Image.SCALE_DEFAULT));
		}
		if (image.getIconHeight() > rect_hight) {
			int image_hight = (int) (image.getIconWidth() * ((double) rect_hight / image
					.getIconHeight()));
			image.setImage(image.getImage().getScaledInstance(image_hight,
					rect_hight, Image.SCALE_DEFAULT));
		}
		return image.getImage();
	}

}
