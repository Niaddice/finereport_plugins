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
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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
                if ("fontSize".equals(name)) {
                    descriptor.setWriteMethod(null);
                } else if ("labelName".equals(name) || "enabled".equals(name) || "visible".equals(name)) {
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
        private final ControlPreview preview = new ControlPreview();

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
                String rawStart = widget.getDefaultStartDateRaw();
                String rawEnd = widget.getDefaultEndDateRaw();
                boolean isSingle = AntDateRangeWidget.SELECTION_MODE_SINGLE.equals(widget.getSelectionMode());
                String vType = widget.getValueTypeMode();
                boolean isTimeOnly = AntDateRangeWidget.VALUE_TYPE_TIME.equals(vType);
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

                String label = widget.getLabelName();
                preview.paint(g2, app, w, h, fontSize, label == null ? "" : label.trim(), widget.getLabelPosition(),
                        leftText, isSingle ? null : rightText, rawStart.isEmpty(), rawEnd.isEmpty(),
                        isTimeOnly, widget.isEnabled(), 0);
            } finally {
                g2.dispose();
            }
        }
    }
}
