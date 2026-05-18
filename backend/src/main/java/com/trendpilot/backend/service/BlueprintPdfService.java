package com.trendpilot.backend.service;

import com.trendpilot.backend.entity.FurniturePlanEntity;
import com.trendpilot.backend.entity.SavedFurnitureDesignEntity;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

@Service
public class BlueprintPdfService {

    public byte[] furniturePlanPdf(FurniturePlanEntity plan) throws IOException {
        StringBuilder body = new StringBuilder();
        body.append("Trend / demand\n").append(plan.getTrendReason()).append("\n\n");
        body.append("Materials\n").append(plan.getMaterialRequirement()).append("\n\n");
        body.append("Blueprint steps\n").append(plan.getBlueprint()).append("\n\n");
        body.append("Costs (Rs)\n");
        body.append("Material: ").append(plan.getMaterialCost()).append("\n");
        body.append("Labor: ").append(plan.getLaborCost()).append("\n");
        body.append("Making cost: ").append(plan.getMakingCost()).append("\n");
        body.append("Suggested selling price: ").append(plan.getSuggestedSellingPrice()).append("\n");
        body.append("Expected profit: ").append(plan.getExpectedProfit()).append("\n\n");
        body.append("Traditional aesthetic\n").append(plan.getTraditionalAestheticNotes());
        return renderPdf("Hasta-Shilpa — " + plan.getTitle(), body.toString());
    }

    public byte[] savedDesignPdf(SavedFurnitureDesignEntity saved) throws IOException {
        StringBuilder body = new StringBuilder();
        body.append("Context\n").append(saved.getTrendReason()).append("\n\n");
        body.append("Materials\n").append(saved.getMaterialRequirement()).append("\n\n");
        body.append("Blueprint\n").append(saved.getBlueprint()).append("\n\n");
        body.append("Costs (Rs)\n");
        body.append("Material: ").append(saved.getMaterialCost()).append("\n");
        body.append("Making cost: ").append(saved.getMakingCost()).append("\n");
        body.append("Suggested selling price: ").append(saved.getSuggestedSellingPrice()).append("\n");
        body.append("Expected profit: ").append(saved.getExpectedProfit()).append("\n\n");
        body.append("Notes\n").append(saved.getTraditionalAestheticNotes());
        return renderPdf("Saved design — " + saved.getTitle(), body.toString());
    }

    private byte[] renderPdf(String title, String fullText) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(title);
        lines.add("");
        for (String paragraph : fullText.split("\n")) {
            if (paragraph.isBlank()) {
                lines.add("");
                continue;
            }
            lines.addAll(wrapLines(paragraph, 92));
        }

        try (PDDocument doc = new PDDocument()) {
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            float margin = 48;
            float yTop = PDRectangle.A4.getHeight() - margin;
            float leading = 13f;

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);
            float y = yTop;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (y < margin + 24) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    y = yTop;
                }
                boolean isTitleLine = i == 0;
                cs.beginText();
                cs.setFont(isTitleLine ? bold : regular, isTitleLine ? 14 : 11);
                cs.newLineAtOffset(margin, y);
                cs.showText(sanitizePdf(line));
                cs.endText();
                y -= isTitleLine ? 20 : (line.isEmpty() ? 8 : leading);
            }
            cs.close();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    private static String sanitizePdf(String line) {
        StringBuilder b = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (c >= 32 && c <= 126) {
                b.append(c);
            } else if (Character.isWhitespace(c)) {
                b.append(' ');
            } else {
                b.append('?');
            }
        }
        String out = b.toString().trim();
        return out.length() > 118 ? out.substring(0, 117) + "…" : out;
    }

    private static List<String> wrapLines(String text, int width) {
        List<String> lines = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String w : words) {
            if (current.length() + w.length() + 1 > width) {
                if (!current.isEmpty()) {
                    lines.add(current.toString());
                    current = new StringBuilder();
                }
                if (w.length() > width) {
                    int start = 0;
                    while (start < w.length()) {
                        int end = Math.min(start + width, w.length());
                        lines.add(w.substring(start, end));
                        start = end;
                    }
                } else {
                    current.append(w);
                }
            } else {
                if (!current.isEmpty()) {
                    current.append(' ');
                }
                current.append(w);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }
}
