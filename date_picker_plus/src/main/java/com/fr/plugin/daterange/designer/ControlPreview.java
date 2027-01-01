package com.fr.plugin.daterange.designer;

import com.fr.plugin.daterange.widget.AntDateRangeAppearance;
import com.fr.plugin.daterange.widget.AntDateRangeWidget;
import com.fr.plugin.daterange.widget.BorderShadow;

import java.awt.BasicStroke;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Shape;
import java.awt.Stroke;

/** Shared by the style dialog and the Designer canvas. */
public final class ControlPreview {
    private final UploadedIcon upload = new UploadedIcon();

    private static Color color(String value, Color fallback) {
        if (value == null || !value.matches("#[0-9a-fA-F]{6}")) return fallback;
        return Color.decode(value);
    }

    // The Designer reference viewport is 1920 x 1080, with a 16px root font.
    private static int pixels(String value, int em, int width) {
        if (value.isEmpty() || "auto".equals(value)) return 0;
        String number = value.replaceFirst("[a-z%]+$", "");
        String unit = value.substring(number.length());
        double scale = "rem".equals(unit) ? 16 : "em".equals(unit) ? em
                : "vw".equals(unit) ? 19.2 : "vh".equals(unit) ? 10.8
                : "%".equals(unit) ? width / 100.0 : 1;
        return (int) Math.round(Double.parseDouble(number) * scale);
    }

    public static int gap(String value, int em, int defaultAt14) {
        return value.isEmpty() ? Math.round(defaultAt14 * em / 14f) : pixels(value, em, 0);
    }

    public static Insets spacing(String value, int em, int width, Insets fallback) {
        if (value.isEmpty()) return fallback;
        String[] parts = value.split(" ");
        int top = pixels(parts[0], em, width);
        int right = parts.length > 1 ? pixels(parts[1], em, width) : top;
        int bottom = parts.length > 2 ? pixels(parts[2], em, width) : top;
        int left = parts.length > 3 ? pixels(parts[3], em, width) : right;
        return new Insets(top, left, bottom, right);
    }

    public static Stroke borderStroke(String style, int width) {
        if ("dashed".equals(style)) {
            return new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 3f}, 0f);
        }
        if ("dotted".equals(style)) {
            return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER, 10f, new float[]{1.5f, 3f}, 0f);
        }
        return new BasicStroke(width);
    }

    private static void text(Graphics2D g, String value, Font font, Color color, int x, int y, int width) {
        if (width <= 0 || value.isEmpty()) return;
        g.setColor(color);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        Shape clip = g.getClip();
        g.clipRect(x, y - fm.getHeight(), width, 2 * fm.getHeight());
        g.drawString(value, x, y + (fm.getAscent() - fm.getDescent()) / 2);
        g.setClip(clip);
    }

    public void paint(Graphics2D g, AntDateRangeAppearance app, int width, int height, int size,
                      String label, String position, String start, String end,
                      boolean startPlaceholder, boolean endPlaceholder, boolean time, boolean enabled, int state) {
        boolean range = end != null;
        boolean inside = AntDateRangeWidget.LABEL_POSITION_INSIDE.equals(position);
        Font base = new Font(Font.SANS_SERIF, Font.PLAIN, size);
        Font labelFont = new Font(Font.SANS_SERIF, app.isLabelBold() ? Font.BOLD : Font.PLAIN, app.getPreviewLabelSize(size));
        Font dateFont = new Font(Font.SANS_SERIF, AntDateRangeAppearance.FONT_WEIGHT_NORMAL.equals(app.getFontWeight())
                ? Font.PLAIN : Font.BOLD, app.getPreviewDateSize(size));
        Color control = color(app.getTextColor(), new Color(0x262626));
        Color labelColor = enabled ? color(app.getLabelColor(), control) : Color.LIGHT_GRAY;
        Color date = color(app.getDateColor(), control);
        Color placeholder = new Color(date.getRed(), date.getGreen(), date.getBlue(), 115);
        Insets lm = spacing(app.getLabelMargin(), labelFont.getSize(), width, new Insets(0, 0, 0, gap("", labelFont.getSize(), 8)));
        int labelWidth = Math.min(width / 2, g.getFontMetrics(labelFont).stringWidth(label));
        int labelSpace = label.isEmpty() ? 0 : lm.left + labelWidth + lm.right;
        int labelOffset = (lm.top - lm.bottom) / 2;
        if (!inside) text(g, label, labelFont, labelColor, lm.left, height / 2 + labelOffset, labelWidth);

        int boxX = inside ? 0 : labelSpace;
        int boxWidth = width - boxX;
        int border = "none".equals(app.getBorderStyle()) ? 0 : AntDateRangeAppearance.borderPixels(app.getBorderWidthText(), size);
        drawBox(g, app, boxX, boxWidth, height, border, size, enabled, state);
        g.clipRect(boxX, 0, boxWidth, height);
        int defaultPad = gap("", size, 11);
        Insets padding = spacing(app.getControlPadding(), size, boxWidth, new Insets(0, defaultPad, 0, defaultPad));
        int x = boxX + border + padding.left;
        int right = width - border - padding.right;
        int y = (height + padding.top - padding.bottom) / 2;
        if (inside) {
            text(g, label, labelFont, labelColor, x + lm.left, y + labelOffset, labelWidth);
            x += labelSpace;
        }
        int iconY = y - size / 2;
        if (!"none".equals(app.getLeftIconType())) {
            g.setColor(color(app.getLeftIconColor(), control));
            if ("custom".equals(app.getLeftIconType())) {
                upload.draw(g, app.getLeftIconCustom(), x, iconY, size);
            } else {
                PreviewIcon.draw(g, app.getLeftIconType(), x, iconY, size);
            }
            x += size + gap(app.getIconGap(), size, 8);
        }
        String icon = app.getRightIconType();
        if (!"none".equals(icon)) {
            Color tint = color(app.getRightIconColor(), control);
            right -= size;
            if ("custom".equals(icon) && !app.getRightIconCustom().isEmpty()) {
                String custom = app.getRightIconCustom();
                String glyph = custom.startsWith("http") || custom.startsWith("data:") || custom.startsWith("/") ? "▧" : custom;
                text(g, glyph, base, tint, right, y, size);
            } else {
                g.setColor(tint);
                PreviewIcon.draw(g, time && "calendar".equals(icon) ? "clock" : icon, right, iconY, size);
            }
            right -= gap(app.getIconGap(), size, 4);
        }

        Insets dm = spacing(app.getDateMargin(), dateFont.getSize(), right - x, new Insets(0, 0, 0, 0));
        int dateY = y + (dm.top - dm.bottom) / 2;
        Font sepFont = base.deriveFont(size * 13f / 14f);
        int sepGap = gap(app.getSeparatorGap(), size, 8);
        int sepWidth = range ? g.getFontMetrics(sepFont).stringWidth(app.getSeparatorText()) + 2 * sepGap : 0;
        int available = right - x - sepWidth - (dm.left + dm.right) * (range ? 2 : 1);
        int fixed = pixels(app.getDateWidth(), dateFont.getSize(), width);
        FontMetrics fm = g.getFontMetrics(dateFont);
        int first = fixed > 0 ? fixed : fm.stringWidth(start) + 2;
        int second = range ? (fixed > 0 ? fixed : fm.stringWidth(end) + 2) : 0;
        if (first + second > available) {
            first = Math.max(0, (int) (available * (double) first / (first + second)));
            second = Math.max(0, available - first);
        }
        x += dm.left;
        text(g, start, dateFont, startPlaceholder ? placeholder : date, x, dateY, first);
        if (range) {
            x += first + dm.right;
            text(g, app.getSeparatorText(), sepFont, color(app.getSeparatorColor(), control), x + sepGap, y, sepWidth - 2 * sepGap);
            text(g, end, dateFont, endPlaceholder ? placeholder : date, x + sepWidth + dm.left, dateY, second);
        }
    }

    public static void drawShadow(Graphics2D g, BorderShadow shadow, int x, int y, int w, int h,
                                  int arc, int em, boolean inset) {
        if (w <= 0 || h <= 0 || "none".equals(shadow.mode)) return;
        boolean custom = BorderShadow.CUSTOM.equals(shadow.mode);
        if (inset != (custom && shadow.inset)) return;
        if (custom) {
            paintShadow(g, x, y, w, h, arc, inset, color(shadow.color, Color.BLACK), shadow.opacity,
                    pixels(shadow.offsetX, em, 0), pixels(shadow.offsetY, em, 0),
                    pixels(shadow.blur, em, 0), pixels(shadow.spread, em, 0));
        } else if ("light".equals(shadow.mode)) {
            paintShadow(g, x, y, w, h, arc, false, Color.BLACK, 10, 0, 2, 8, 0);
        } else if ("strong".equals(shadow.mode)) {
            paintShadow(g, x, y, w, h, arc, false, Color.BLACK, 22, 0, 12, 32, 0);
            paintShadow(g, x, y, w, h, arc, false, Color.BLACK, 14, 0, 4, 12, 0);
        } else {
            paintShadow(g, x, y, w, h, arc, false, Color.BLACK, 8, 0, 6, 16, 0);
            paintShadow(g, x, y, w, h, arc, false, Color.BLACK, 12, 0, 3, 6, -4);
            paintShadow(g, x, y, w, h, arc, false, Color.BLACK, 5, 0, 9, 28, 8);
        }
    }

    // Approximate the CSS blur with concentric bands, clipped even when the background is transparent.
    private static void paintShadow(Graphics2D g, int x, int y, int w, int h, int arc, boolean inset,
                                    Color color, int opacity, int dx, int dy, int blur, int spread) {
        if (opacity == 0) return;
        Graphics2D layer = (Graphics2D) g.create();
        try {
            Area box = new Area(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
            double pad = Math.min(2048, Math.abs((double) dx) + Math.abs((double) dy) + Math.max(0, spread) + blur + 1);
            Area bounds = new Area(new Rectangle2D.Double(x - pad, y - pad, w + 2 * pad, h + 2 * pad));
            if (inset) layer.clip(box);
            else {
                bounds.subtract(box);
                layer.clip(bounds);
            }
            int steps = Math.min(24, Math.max(1, blur));
            Area previous = new Area();
            for (int i = 0; i < steps; i++) {
                double t = (i + 0.5) / steps;
                double grow = (inset ? -1 : 1) * (spread + (2 * t - 1) * blur);
                double diameter = Math.max(0, arc + 2 * grow);
                Area shape = new Area(new RoundRectangle2D.Double(x + (double) dx - grow, y + (double) dy - grow,
                        w + 2 * grow, h + 2 * grow, diameter, diameter));
                Area band = inset ? new Area(box) : new Area(shape);
                if (inset) band.subtract(shape);
                Area next = new Area(band);
                band.subtract(previous);
                previous = next;
                double fade = i == 0 ? 1 : 1 - t * t * (3 - 2 * t);
                int alpha = (int) Math.round(255 * opacity / 100.0 * fade);
                layer.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
                layer.fill(band);
            }
        } finally {
            layer.dispose();
        }
    }

    private static void drawBox(Graphics2D g, AntDateRangeAppearance app, int x, int w, int h,
                                int border, int size, boolean enabled, int state) {
        int inset = (border + 1) / 2;
        int arc = Math.min(AntDateRangeAppearance.borderPixels(app.getBorderRadiusText(), size) * 2, h);
        int y = inset;
        x += inset;
        w -= 2 * inset + 1;
        h -= 2 * inset + 1;
        Stroke old = g.getStroke();
        Color line = state == 2 ? color(app.getFocusBorderColor(), new Color(0x1677FF))
                : state == 1 ? color(app.getHoverBorderColor(), new Color(0x4096FF))
                : color(app.getBorderColor(), new Color(0xD9D9D9));
        drawShadow(g, app.getControlShadowConfig(), x, y, w, h, arc, size, false);
        if (state == 2 && border > 0) {
            g.setColor(new Color(line.getRed(), line.getGreen(), line.getBlue(), 40));
            g.setStroke(new BasicStroke(border + 4f));
            g.drawRoundRect(x, y, w, h, arc, arc);
        }
        if (!"transparent".equalsIgnoreCase(app.getBackgroundColor())) {
            g.setColor(enabled ? color(app.getBackgroundColor(), Color.WHITE) : new Color(0xF5F5F5));
            g.fillRoundRect(x, y, w, h, arc, arc);
        }
        drawShadow(g, app.getControlShadowConfig(), x, y, w, h, arc, size, true);
        if (border > 0) {
            g.setStroke(borderStroke(app.getBorderStyle(), border));
            g.setColor(line);
            g.drawRoundRect(x, y, w, h, arc, arc);
        }
        g.setStroke(old);
    }
}
