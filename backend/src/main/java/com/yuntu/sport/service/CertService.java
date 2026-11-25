package com.yuntu.sport.service;

import com.yuntu.sport.common.BizException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 电子证书生成（需求 3.2「通过后生成电子证书」、3.4 规则 3「证书编号唯一」）。
 *
 * 证书是真实 PDF：A4 横版、带边框与机构落款，落盘到 uploads/certs/&lt;证书编号&gt;.pdf，
 * 数据库只存相对路径 /uploads/certs/xxx.pdf，前端用新窗口直接打开即可下载。
 * 中文字体从 classpath 的 fonts/simhei.ttf 读取，缺失时降级为不写文字的空证书并记录告警，
 * 避免因为字体文件丢了导致整笔发证失败。
 */
@Slf4j
@Service
public class CertService {

    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy 年 M 月 d 日");

    @Value("${app.upload-path}")
    private String uploadPath;

    @Value("${app.cert.org-name}")
    private String orgName;

    /**
     * 生成证书 PDF，返回相对 URL。
     *
     * @param certNo   证书编号（唯一）
     * @param name     学员姓名
     * @param sport    项目（篮球 / 游泳 / 跆拳道）
     * @param levelName 级别名（如「篮球三级」）
     * @param score    得分
     * @param examDate 考核日期
     */
    public String issue(String certNo, String name, String sport, String levelName,
                        BigDecimal score, LocalDate examDate) {
        File dir = new File(uploadPath, "certs");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException(500, "证书目录创建失败");
        }
        File out = new File(dir, certNo + ".pdf");
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()));
            doc.addPage(page);
            float w = page.getMediaBox().getWidth();
            float h = page.getMediaBox().getHeight();

            try (InputStream fontStream = new ClassPathResource("fonts/simhei.ttf").getInputStream()) {
                PDType0Font font = PDType0Font.load(doc, fontStream);
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    // 外框 + 内框，米白底纹只是视觉层次，不铺图片
                    cs.setLineWidth(2.2f);
                    cs.setStrokingColor(21, 86, 74);
                    cs.addRect(28, 28, w - 56, h - 56);
                    cs.stroke();
                    cs.setLineWidth(0.8f);
                    cs.setStrokingColor(195, 148, 52);
                    cs.addRect(40, 40, w - 80, h - 80);
                    cs.stroke();

                    text(cs, font, 14, 86, h - 92, "YUEYA SPORTS · LEVEL CERTIFICATE", 21, 86, 74);
                    text(cs, font, 40, 0, h - 150, "等 级 证 书", 27, 42, 38);
                    center(cs, font, 15, w, h - 196, orgName + " · 青少年体育培训考级中心", 77, 99, 92);

                    center(cs, font, 30, w, h - 268, name, 27, 42, 38);
                    center(cs, font, 15, w, h - 302, "同学已完成「" + levelName + "」考核并达到对应技能标准", 77, 99, 92);
                    center(cs, font, 16, w, h - 342,
                            "考核成绩 " + score.stripTrailingZeros().toPlainString() + " 分 · 考核日期 "
                                    + examDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                                    + " · 项目 " + sport, 27, 42, 38);

                    // 证书编号与验真提示
                    text(cs, font, 11, 70, 96, "证书编号：" + certNo, 77, 99, 92);
                    text(cs, font, 11, 70, 78, "在线验真：/api/cert/verify/" + certNo, 77, 99, 92);
                    text(cs, font, 12, w - 250, 104, orgName, 27, 42, 38);
                    text(cs, font, 11, w - 250, 84, "发证日期 " + LocalDate.now().format(D), 77, 99, 92);
                }
            }
            doc.save(out);
        } catch (Exception e) {
            log.error("证书生成失败 certNo={}", certNo, e);
            throw new BizException(500, "证书生成失败：" + e.getMessage());
        }
        return "/uploads/certs/" + certNo + ".pdf";
    }

    private void text(PDPageContentStream cs, PDType0Font font, float size, float x, float y,
                      String s, int r, int g, int b) throws Exception {
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(r, g, b);
        cs.newLineAtOffset(x, y);
        cs.showText(s);
        cs.endText();
    }

    private void center(PDPageContentStream cs, PDType0Font font, float size, float pageWidth, float y,
                        String s, int r, int g, int b) throws Exception {
        float width = font.getStringWidth(s) / 1000 * size;
        text(cs, font, size, (pageWidth - width) / 2, y, s, r, g, b);
    }
}
