package com.sw.blog.controller.common;

import com.sw.blog.common.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.security.SecureRandom;
import java.util.Random;

/**
 * 清晰易辨认的静态 PNG 验证码。
 *
 * 设计原则：字符始终是大号粗体无衬线、深色高对比，不遮挡、不扭曲；
 * 只在字符下层铺低对比的波浪/圆点纹理，保留验证码质感但不牺牲可读性；
 * 去掉 0/O/1/I 等易混淆字符；柔和渐变圆角卡片做底，2 倍分辨率保证高清。
 */
@Controller
public class CaptchaController {

    /** 剔除 0/O/1/I 等易混淆字符，保留的字符在粗体下形态区分明显 */
    private static final char[] CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final int CODE_LENGTH = 4;
    private static final int WIDTH = 132;
    private static final int HEIGHT = 46;
    /** 2 倍绘制，前端按 132x46 显示即为高清 */
    private static final int SCALE = 2;
    private static final Random RANDOM = new SecureRandom();

    /** 字符与纹理取色统一来自 Material Design 3 baseline light scheme */
    private static final Color[] INK = {
            new Color(0x21005D), // on-primary-container
            new Color(0x6750A4), // primary
            new Color(0x49454F), // on-surface-variant
            new Color(0x625B71)  // secondary
    };

    @GetMapping("/common/captcha")
    public void captcha(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("image/png");

        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARS[RANDOM.nextInt(CHARS.length)]);
        }

        BufferedImage image = new BufferedImage(WIDTH * SCALE, HEIGHT * SCALE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.scale(SCALE, SCALE);

        // 柔和渐变卡片 + 细边框，干净不抢文字
        g.setPaint(new GradientPaint(0, 0, new Color(0xFDF7FF), 0, HEIGHT, new Color(0xF3EDF7)));
        g.fillRoundRect(0, 0, WIDTH, HEIGHT, 12, 12);
        g.setColor(new Color(0xCAC4D0)); // outline-variant
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(1, 1, WIDTH - 2, HEIGHT - 2, 12, 12);

        // 低对比背景纹理：两条淡波浪 + 一条浅斜线 + 若干淡点，全部位于字符下层
        g.setStroke(new BasicStroke(1.1f));
        for (int k = 0; k < 2; k++) {
            int baseY = 11 + k * 21 + RANDOM.nextInt(4);
            double phase = RANDOM.nextDouble() * Math.PI * 2;
            Path2D.Float wave = new Path2D.Float();
            for (int x = 0; x <= WIDTH; x += 3) {
                double y = baseY + 2.6 * Math.sin(x / 15.0 + phase);
                if (x == 0) {
                    wave.moveTo(x, y);
                } else {
                    wave.lineTo(x, y);
                }
            }
            g.setColor(k == 0 ? new Color(0xE7E0EC) : new Color(0xECE6F0)); // surface-variant / container-high
            g.draw(wave);
        }
        g.setColor(new Color(0xECE6F0));
        g.drawLine(0, 8 + RANDOM.nextInt(HEIGHT - 16), WIDTH, 8 + RANDOM.nextInt(HEIGHT - 16));
        g.setColor(new Color(0xE8DEF8)); // secondary-container
        for (int i = 0; i < 12; i++) {
            int r = 1 + RANDOM.nextInt(2);
            g.fillOval(4 + RANDOM.nextInt(WIDTH - 8), 4 + RANDOM.nextInt(HEIGHT - 8), r, r);
        }

        // 字符：深色粗体、轻微倾斜(±6°)与基线起伏(±2px)，仍保持一眼可读
        Font font = new Font("Arial", Font.BOLD, 26);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int step = (WIDTH - 24) / CODE_LENGTH;
        int baseBaseline = HEIGHT / 2 + (fm.getAscent() - fm.getDescent()) / 2;
        for (int i = 0; i < CODE_LENGTH; i++) {
            String ch = String.valueOf(code.charAt(i));
            int chWidth = fm.stringWidth(ch);
            int x = 12 + i * step + (step - chWidth) / 2 + (RANDOM.nextInt(5) - 2);
            int baseline = baseBaseline + (RANDOM.nextInt(5) - 2);
            AffineTransform original = g.getTransform();
            g.rotate(Math.toRadians(RANDOM.nextInt(13) - 6), x + chWidth / 2.0, HEIGHT / 2.0);
            g.setColor(INK[i % INK.length]);
            g.drawString(ch, x, baseline);
            g.setTransform(original);
        }
        g.dispose();

        // 存原始大写字符串；校验侧统一忽略大小写并去除首尾空格
        request.getSession().setAttribute(Constants.VERIFY_CODE_KEY, code.toString());
        ImageIO.write(image, "png", response.getOutputStream());
        response.flushBuffer();
    }
}
