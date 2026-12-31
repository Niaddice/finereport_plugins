package com.fr.plugin.daterange.designer;

import com.fr.plugin.daterange.widget.AntDateRangeAppearance;

import java.awt.BasicStroke;
import java.awt.Graphics2D;

/** Scale the icon paths and strokes together, as in the web control's SVG viewBox. */
public final class PreviewIcon {
    private PreviewIcon() {
    }

    public static void draw(Graphics2D graphics, String type, int x, int y, int size) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.translate(x, y);
            g.scale(size / 16.0, size / 16.0);
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (AntDateRangeAppearance.ICON_DOWN.equalsIgnoreCase(type)) {
                g.drawLine(4, 6, 8, 10);
                g.drawLine(8, 10, 12, 6);
            } else if (AntDateRangeAppearance.ICON_CLOCK.equalsIgnoreCase(type)) {
                g.drawOval(2, 2, 12, 12);
                g.drawLine(8, 5, 8, 8);
                g.drawLine(8, 8, 11, 10);
            } else {
                g.drawRoundRect(2, 3, 12, 11, 4, 4);
                g.drawLine(2, 7, 14, 7);
                g.drawLine(5, 2, 5, 4);
                g.drawLine(11, 2, 11, 4);
            }
        } finally {
            g.dispose();
        }
    }
}
