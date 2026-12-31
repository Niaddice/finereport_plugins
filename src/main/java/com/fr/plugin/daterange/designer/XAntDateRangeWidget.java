package com.fr.plugin.daterange.designer;

import com.fr.design.designer.creator.CRPropertyDescriptor;
import com.fr.design.designer.creator.XFieldEditor;
import com.fr.design.designer.creator.XLayoutContainer;
import com.fr.design.designer.creator.XWScaleLayout;
import com.fr.design.i18n.Toolkit;
import com.fr.plugin.daterange.designer.editor.LabelPositionEditor;
import com.fr.plugin.daterange.designer.editor.SelectionModeEditor;
import com.fr.plugin.daterange.designer.editor.StylePresetEditor;
import com.fr.plugin.daterange.designer.editor.WidgetConfigEditor;
import com.fr.plugin.daterange.widget.AntDateRangeAppearance;
import com.fr.plugin.daterange.widget.AntDateRangeWidget;
import com.fr.stable.ArrayUtils;
import com.fr.stable.core.PropertyChangeAdapter;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.beans.IntrospectionException;

/**
 * FineReport 10.0 Designer creator & live canvas preview for AntDateRangeWidget.
 * Consolidates all plugin-specific configuration into a single tabbed popup editor,
 * while rendering the widget's real border, background, label, separator, and icon
 * directly on the Designer canvas (selected or unselected).
 */
public class XAntDateRangeWidget extends XFieldEditor {

    private static final Dimension DEFAULT_DIMENSION = new Dimension(320, 32);

    private PreviewPanel previewPanel;

    public XAntDateRangeWidget(AntDateRangeWidget widget, Dimension initSize) {
        super(widget, initSize);
        setOpaque(false);
    }

    @Override
    public Dimension initEditorSize() {
        return new Dimension(DEFAULT_DIMENSION);
    }

    @Override
    public String createDefaultName() {
        return "dateRange";
    }

    @Override
    public boolean canEnterIntoParaPane() {
        return true;
    }

    @Override
    public boolean canEnterIntoAdaptPane() {
        return true;
    }

    @Override
    public boolean canEnterIntoAbsolutePane() {
        return true;
    }

    @Override
    public boolean shouldScaleCreator() {
        return true;
    }

    @Override
    protected XLayoutContainer getCreatorWrapper(String widgetName) {
        return new XWScaleLayout();
    }

    @Override
    protected void addToWrapper(XLayoutContainer wrapper, int width, int height) {
        this.setSize(width, height);
        wrapper.add(this);
    }

    @Override
    protected String getIconName() {
        // The component tree resolves icons through FineReport's own class loader.
        return "date_16.png";
    }

    @Override
    protected JComponent initEditor() {
        // IMPORTANT: XCreator.<init> mounts `this.editor` (not the return value) into BorderLayout.CENTER.
        // Assigning `this.editor` ensures PreviewPanel always paints even when unselected!
        if (this.editor == null) {
            previewPanel = new PreviewPanel();
            this.editor = previewPanel;
        }
        return this.editor;
    }

    @Override
    protected void initXCreatorProperties() {
        super.initXCreatorProperties();
        if (previewPanel != null) {
            previewPanel.revalidate();
            previewPanel.repaint();
        }
        revalidate();
        repaint();
    }

    @Override
    public CRPropertyDescriptor[] supportedDescriptor() throws IntrospectionException {
        CRPropertyDescriptor[] base = super.supportedDescriptor();
        Class<?> clazz = this.data.getClass();

        PropertyChangeAdapter repaintListener = new PropertyChangeAdapter() {
            @Override
            public void propertyChange() {
                initXCreatorProperties();
            }
        };

        // Keep designer canvas in sync when native properties change
        if (base != null) {
            for (CRPropertyDescriptor descriptor : base) {
                String name = descriptor.getName();
                if ("labelName".equals(name) || "fontSize".equals(name) || "enabled".equals(name) || "visible".equals(name)) {
                    descriptor.setPropertyChangeListener(repaintListener);
                }
            }
        }

        // Expose selectionMode and labelPosition directly above the unified popup configuration entry
        CRPropertyDescriptor[] extra = new CRPropertyDescriptor[]{
                new CRPropertyDescriptor("selectionMode", clazz)
                        .setI18NName(Toolkit.i18nText("AntDateRange_Prop_SelectionMode"))
                        .setEditorClass(SelectionModeEditor.class)
                        .putKeyValue("category", "Advanced")
                        .setPropertyChangeListener(repaintListener),
                new CRPropertyDescriptor("labelPosition", clazz)
                        .setI18NName(Toolkit.i18nText("AntDateRange_Prop_LabelPosition"))
                        .setEditorClass(LabelPositionEditor.class)
                        .putKeyValue("category", "Advanced")
                        .setPropertyChangeListener(repaintListener),
                new CRPropertyDescriptor("stylePreset", clazz)
                        .setI18NName(Toolkit.i18nText("AntDateRange_Prop_StylePreset"))
                        .setEditorClass(StylePresetEditor.class)
                        .putKeyValue("category", "Advanced")
                        .setPropertyChangeListener(repaintListener),
                new CRPropertyDescriptor("widgetConfig", clazz)
                        .setI18NName(Toolkit.i18nText("AntDateRange_Prop_WidgetConfig"))
                        .setEditorClass(WidgetConfigEditor.class)
                        .putKeyValue("category", "Advanced")
                        .setPropertyChangeListener(repaintListener)
        };

        return (CRPropertyDescriptor[]) ArrayUtils.addAll(base, extra);
    }

    /**
     * Live Ant Design styled preview component rendered on the FineReport Designer canvas
     * whether selected or unselected.
     */
    private class PreviewPanel extends JPanel {
        private final Color bgColor = Color.WHITE;
        private final Color disabledBg = new Color(0xF5, 0xF5, 0xF5);
        private final Color borderColor = new Color(0xD9, 0xD9, 0xD9);
        private final Color placeholderColor = new Color(0xBF, 0xBF, 0xBF);
        private final Color valueColor = new Color(0x26, 0x26, 0x26);
        private final Color labelColor = new Color(0x26, 0x26, 0x26);
        private final Color insideLabelColor = new Color(0x59, 0x59, 0x59);
        private final Color arrowColor = new Color(0x8C, 0x8C, 0x8C);
        private final Color iconColor = new Color(0x8C, 0x8C, 0x8C);

        PreviewPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                AntDateRangeWidget widget = (AntDateRangeWidget) toData();
                int w = getWidth();
                int h = getHeight();
                if (w <= 2 || h <= 2) {
                    return;
                }

                AntDateRangeAppearance app = widget.getAppearanceConfig();
                int fontSize = app.getPreviewFontSize(widget.getFontSize() > 0 ? widget.getFontSize() : Math.max(10, Math.min(14, h - 10)));
                int valueFontStyle = (AntDateRangeAppearance.FONT_WEIGHT_BOLD.equalsIgnoreCase(app.getFontWeight())
                        || AntDateRangeAppearance.FONT_WEIGHT_SEMIBOLD.equalsIgnoreCase(app.getFontWeight()))
                        ? Font.BOLD
                        : Font.PLAIN;
                Font labelFont = new Font(Font.SANS_SERIF, Font.PLAIN, fontSize);
                Font valueFont = new Font(Font.SANS_SERIF, valueFontStyle, fontSize);
                g2.setFont(labelFont);
                FontMetrics fm = g2.getFontMetrics();
                int baseline = (h + fm.getAscent() - fm.getDescent()) / 2;

                Color configuredLabelColor = parseColor(app.getLabelColor(), labelColor);
                Color configuredTextColor = parseColor(app.getTextColor(), valueColor);
                Color effectivePlaceholderColor = isLightColor(configuredTextColor)
                        ? new Color(configuredTextColor.getRed(), configuredTextColor.getGreen(), configuredTextColor.getBlue(), 185)
                        : placeholderColor;

                int boxX = 0;
                String labelText = widget.getLabelName();
                String trimmedLabel = labelText == null ? "" : labelText.trim();
                boolean hasLabel = !trimmedLabel.isEmpty();
                boolean labelInside = hasLabel
                        && AntDateRangeWidget.LABEL_POSITION_INSIDE.equals(widget.getLabelPosition());

                if (hasLabel && !labelInside) {
                    int labelWidth = fm.stringWidth(trimmedLabel);
                    int maxLabelWidth = Math.max(24, w / 2);
                    int usedLabelWidth = Math.min(labelWidth, maxLabelWidth);
                    g2.setColor(widget.isEnabled() ? configuredLabelColor : placeholderColor);
                    java.awt.Shape oldClip = g2.getClip();
                    g2.clipRect(0, 0, usedLabelWidth + 4, h);
                    g2.drawString(trimmedLabel, 2, baseline);
                    g2.setClip(oldClip);
                    boxX = usedLabelWidth + 10;
                }

                boolean hasBorder = !AntDateRangeAppearance.BORDER_NONE.equalsIgnoreCase(app.getBorderStyle())
                        && app.getBorderWidth() > 0;
                int inset = hasBorder ? Math.max(1, (app.getBorderWidth() + 1) / 2) : 0;

                int rx = boxX + inset;
                int ry = inset;
                int rw = Math.max(36, w - rx - inset - 1);
                int rh = Math.max(12, h - ry - inset - 1);
                int arc = Math.min(app.getBorderRadius() * 2, Math.max(0, rh));

                if (!"transparent".equalsIgnoreCase(app.getBackgroundColor())) {
                    g2.setColor(widget.isEnabled() ? parseColor(app.getBackgroundColor(), bgColor) : disabledBg);
                    g2.fillRoundRect(rx, ry, rw, rh, arc, arc);
                }

                if (hasBorder) {
                    Stroke oldStroke = g2.getStroke();
                    float bw = Math.max(1f, app.getBorderWidth());
                    if (AntDateRangeAppearance.BORDER_DASHED.equalsIgnoreCase(app.getBorderStyle())) {
                        g2.setStroke(new BasicStroke(bw, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 3f}, 0f));
                    } else if (AntDateRangeAppearance.BORDER_DOTTED.equalsIgnoreCase(app.getBorderStyle())) {
                        g2.setStroke(new BasicStroke(bw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER, 10f, new float[]{1.5f, 3f}, 0f));
                    } else {
                        g2.setStroke(new BasicStroke(bw));
                    }
                    g2.setColor(parseColor(app.getBorderColor(), borderColor));
                    g2.drawRoundRect(rx, ry, rw, rh, arc, arc);
                    g2.setStroke(oldStroke);
                }

                String rawStart = widget.getDefaultStartDateRaw();
                String rawEnd = widget.getDefaultEndDateRaw();
                boolean isSingle = AntDateRangeWidget.SELECTION_MODE_SINGLE.equals(widget.getSelectionMode());
                String vType = widget.getValueTypeMode();
                boolean isTimeOnly = AntDateRangeWidget.VALUE_TYPE_TIME.equals(vType);
                boolean isDateTime = AntDateRangeWidget.VALUE_TYPE_DATETIME.equals(vType) || widget.isShowTime();

                boolean hasDefaultDates = isSingle ? !rawStart.isEmpty() : (!rawStart.isEmpty() || !rawEnd.isEmpty());
                String fallbackStartPh = isTimeOnly
                        ? (isSingle ? "\u9009\u62e9\u65f6\u95f4" : "\u5f00\u59cb\u65f6\u95f4")
                        : (isSingle ? "\u9009\u62e9\u65e5\u671f" : "\u5f00\u59cb\u65e5\u671f");
                String fallbackEndPh = isTimeOnly ? "\u7ed3\u675f\u65f6\u95f4" : "\u7ed3\u675f\u65e5\u671f";

                String leftText = !rawStart.isEmpty()
                        ? rawStart
                        : (widget.getStartPlaceholder().isEmpty() ? fallbackStartPh : widget.getStartPlaceholder());
                String rightText = !rawEnd.isEmpty()
                        ? rawEnd
                        : (widget.getEndPlaceholder().isEmpty() ? fallbackEndPh : widget.getEndPlaceholder());

                boolean showIcon = !AntDateRangeAppearance.ICON_NONE.equalsIgnoreCase(app.getRightIconType());
                boolean showLeftIcon = AntDateRangeAppearance.LEFT_ICON_CALENDAR.equalsIgnoreCase(app.getLeftIconType());
                int iconY = (h - fontSize) / 2;
                int iconArea = showIcon ? fontSize + 12 : 8;
                int leftX = rx + 10;

                if (labelInside) {
                    int labelWidth = fm.stringWidth(trimmedLabel);
                    int maxInsideLabelWidth = Math.max(24, (rw - iconArea - 16) / 2);
                    int usedLabelWidth = Math.min(labelWidth, maxInsideLabelWidth);
                    Color inLabelColor = "#262626".equalsIgnoreCase(app.getLabelColor()) ? insideLabelColor : configuredLabelColor;
                    g2.setColor(widget.isEnabled() ? inLabelColor : placeholderColor);
                    java.awt.Shape oldClip = g2.getClip();
                    g2.clipRect(leftX, ry, usedLabelWidth, rh);
                    g2.drawString(trimmedLabel, leftX, baseline);
                    g2.setClip(oldClip);
                    leftX += usedLabelWidth + 8;
                }

                if (showLeftIcon) {
                    g2.setColor(parseColor(app.getLeftIconColor(), iconColor));
                    PreviewIcon.draw(g2, AntDateRangeAppearance.ICON_CALENDAR, leftX, iconY, fontSize);
                    leftX += fontSize + 7;
                }

                int availableRight = rx + rw - iconArea;
                java.awt.Shape textClip = g2.getClip();
                g2.clipRect(leftX, ry, Math.max(0, availableRight - leftX), rh);
                g2.setFont(valueFont);
                if (isSingle) {
                    g2.setColor(hasDefaultDates ? configuredTextColor : effectivePlaceholderColor);
                    if (leftX < availableRight) {
                        g2.drawString(leftText, leftX, baseline);
                    }
                } else {
                    String sepText = app.getSeparatorText() == null ? "\u2192" : app.getSeparatorText();
                    int sepW = Math.max(10, fm.stringWidth(sepText));
                    int contentW = Math.max(40, availableRight - leftX - 6);
                    int midX = leftX + (contentW - sepW) / 2;
                    int rightX = midX + sepW + 6;

                    g2.setColor(hasDefaultDates ? configuredTextColor : effectivePlaceholderColor);
                    if (leftX < availableRight) {
                        g2.drawString(leftText, leftX, baseline);
                    }

                    g2.setFont(labelFont);
                    g2.setColor(parseColor(app.getSeparatorColor(), arrowColor));
                    if (midX < availableRight) {
                        g2.drawString(sepText, midX, baseline);
                    }

                    g2.setFont(valueFont);
                    g2.setColor(hasDefaultDates ? configuredTextColor : effectivePlaceholderColor);
                    if (rightX < availableRight) {
                        g2.drawString(rightText, rightX, baseline);
                    }
                }
                g2.setClip(textClip);

                if (showIcon) {
                    int ix = rx + rw - fontSize - 8;
                    if (ix > leftX) {
                        g2.setColor(parseColor(app.getRightIconColor(), iconColor));
                        String type = app.getRightIconType();
                        if ((isTimeOnly || isDateTime) && AntDateRangeAppearance.ICON_CALENDAR.equalsIgnoreCase(type)) {
                            type = AntDateRangeAppearance.ICON_CLOCK;
                        }
                        PreviewIcon.draw(g2, type, ix, iconY, fontSize);
                    }
                }
            } finally {
                g2.dispose();
            }
        }

        private boolean isLightColor(Color c) {
            if (c == null) return false;
            return (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) > 180;
        }

        private Color parseColor(String hex, Color fallback) {
            if (hex == null) return fallback;
            String s = hex.trim();
            if (s.startsWith("#") && s.length() == 7) {
                try {
                    return new Color(Integer.parseInt(s.substring(1), 16));
                } catch (NumberFormatException ignored) {
                    return fallback;
                }
            }
            return fallback;
        }
    }
}
