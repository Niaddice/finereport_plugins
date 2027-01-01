package com.fr.plugin.daterange.designer.editor;

import com.fr.design.Exception.ValidationException;
import com.fr.design.editor.ValueEditorPane;
import com.fr.design.editor.ValueEditorPaneFactory;
import com.fr.design.editor.editor.DateEditor;
import com.fr.design.editor.editor.Editor;
import com.fr.design.editor.editor.FormulaEditor;
import com.fr.design.editor.editor.NoneEditor;
import com.fr.design.editor.editor.TextEditor;
import com.fr.design.i18n.Toolkit;
import com.fr.design.mainframe.widget.editors.AbstractPropertyEditor;
import com.fr.plugin.daterange.designer.ControlPreview;
import com.fr.plugin.daterange.designer.UploadedIcon;
import com.fr.plugin.daterange.widget.AntDateRangeAppearance;
import com.fr.plugin.daterange.widget.BorderShadow;
import com.fr.plugin.daterange.widget.AntDateRangeConfig;
import com.fr.plugin.daterange.widget.AntDateRangeWidget;
import com.fr.plugin.daterange.widget.CustomStylePresetStore;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Unified popup configuration dialog in FineReport 10.0 Designer
 * consolidating Date & Time, Parameter & Linkage, Quick Presets, and Appearance settings.
 */
public class WidgetConfigEditor extends AbstractPropertyEditor {

    private static final String[][] QUICK_RANGES = new String[][]{
            {"", "AntDateRange_Quick_None"},
            {"today", "AntDateRange_Quick_Today"},
            {"yesterday", "AntDateRange_Quick_Yesterday"},
            {"last7Days", "AntDateRange_Quick_Last7Days"},
            {"last30Days", "AntDateRange_Quick_Last30Days"},
            {"thisWeek", "AntDateRange_Quick_ThisWeek"},
            {"lastWeek", "AntDateRange_Quick_LastWeek"},
            {"thisMonth", "AntDateRange_Quick_ThisMonth"},
            {"lastMonth", "AntDateRange_Quick_LastMonth"},
            {"thisQuarter", "AntDateRange_Quick_ThisQuarter"},
            {"lastQuarter", "AntDateRange_Quick_LastQuarter"},
            {"thisYear", "AntDateRange_Quick_ThisYear"},
            {"ytd", "AntDateRange_Quick_Ytd"}
    };

    private static final String[] VALUE_TYPES = new String[]{
            AntDateRangeWidget.VALUE_TYPE_DATE,
            AntDateRangeWidget.VALUE_TYPE_TIME,
            AntDateRangeWidget.VALUE_TYPE_DATETIME
    };
    private static final String[] VALUE_TYPE_LABELS = new String[]{
            "\u65e5\u671f\u578b (YYYY-MM-DD)",
            "\u65f6\u95f4\u578b (HH:mm:ss)",
            "\u65e5\u671f+\u65f6\u95f4\u578b (YYYY-MM-DD HH:mm:ss)"
    };

    private static final String[] DATE_FORMAT_PRESETS = new String[]{
            "YYYY-MM-DD",
            "YYYY/MM/DD",
            "YYYY.MM.DD",
            "YYYYMMDD",
            "YYYY\u5e74MM\u6708DD\u65e5",
            "YYYY-MM",
            "YYYY/MM",
            "YYYY"
    };

    private static final String[] TIME_FORMAT_PRESETS = new String[]{
            "HH:mm:ss",
            "HH:mm",
            "HH",
            "HH\u65f6mm\u5206ss\u79d2",
            "HH\u65f6mm\u5206",
            "HH:mm:ss.SSS"
    };

    private static final String[] PARAM_MODES = new String[]{
            AntDateRangeWidget.PARAM_MODE_DUAL,
            AntDateRangeWidget.PARAM_MODE_SINGLE
    };
    private static final String[] PARAM_MODE_LABELS = new String[]{
            "\u53cc\u53c2\u6570\u6a21\u5f0f (\u63a8\u8350)",
            "\u5355\u53c2\u6570\u6a21\u5f0f"
    };

    private static final String[] BORDER_STYLES = new String[]{
            AntDateRangeAppearance.BORDER_SOLID,
            AntDateRangeAppearance.BORDER_DASHED,
            AntDateRangeAppearance.BORDER_DOTTED,
            AntDateRangeAppearance.BORDER_NONE
    };
    private static final String[] BORDER_STYLE_LABELS = new String[]{
            "\u5b9e\u7ebf (solid)",
            "\u865a\u7ebf (dashed)",
            "\u70b9\u7ebf (dotted)",
            "\u65e0\u8fb9\u6846 (none)"
    };

    private static final String[] FONT_WEIGHTS = new String[]{
            AntDateRangeAppearance.FONT_WEIGHT_NORMAL,
            AntDateRangeAppearance.FONT_WEIGHT_SEMIBOLD,
            AntDateRangeAppearance.FONT_WEIGHT_BOLD
    };
    private static final String[] FONT_WEIGHT_LABELS = new String[]{
            "\u5e38\u89c4 (400)",
            "\u534a\u7c97 (600)",
            "\u52a0\u7c97 (700)"
    };

    private static final String[] LEFT_ICON_TYPES = new String[]{
            AntDateRangeAppearance.LEFT_ICON_NONE,
            AntDateRangeAppearance.LEFT_ICON_CALENDAR,
            AntDateRangeAppearance.ICON_CUSTOM
    };
    private static final String[] LEFT_ICON_LABELS = {"无", "日历图标", "自定义"};

    private static final String[] ICON_TYPES = new String[]{
            AntDateRangeAppearance.ICON_CALENDAR,
            AntDateRangeAppearance.ICON_CLOCK,
            AntDateRangeAppearance.ICON_DOWN,
            AntDateRangeAppearance.ICON_NONE,
            AntDateRangeAppearance.ICON_CUSTOM
    };
    private static final String[] ICON_TYPE_LABELS = new String[]{
            "\u65e5\u5386\u56fe\u6807 (\u9ed8\u8ba4)",
            "\u65f6\u949f\u56fe\u6807",
            "\u4e0b\u62c9\u7bad\u5934",
            "\u9690\u85cf\u56fe\u6807",
            "\u81ea\u5b9a\u4e49 (URL/SVG/\u7b26\u53f7)"
    };

    private static final String[] SHADOWS = {
            AntDateRangeAppearance.POPUP_SHADOW_NONE, AntDateRangeAppearance.POPUP_SHADOW_LIGHT,
            AntDateRangeAppearance.POPUP_SHADOW_DEFAULT, AntDateRangeAppearance.POPUP_SHADOW_STRONG,
            BorderShadow.CUSTOM
    };
    private static final String[] SHADOW_LABELS = {"无阴影", "轻阴影", "默认柔和阴影", "强阴影", "自定义"};

    private static final String[] AVAILABLE_BOLD_MODES = new String[]{
            AntDateRangeAppearance.AVAILABLE_BOLD_AUTO,
            AntDateRangeAppearance.AVAILABLE_BOLD_ON,
            AntDateRangeAppearance.AVAILABLE_BOLD_OFF
    };
    private static final String[] AVAILABLE_BOLD_MODE_LABELS = new String[]{
            "\u81ea\u52a8\uff08\u767d\u540d\u5355\u65f6\u52a0\u7c97\uff09",
            "\u59cb\u7ec8\u52a0\u7c97",
            "\u4e0d\u52a0\u7c97"
    };

    private final JButton triggerButton;
    private AntDateRangeConfig currentValue = new AntDateRangeConfig();

    public WidgetConfigEditor() {
        this.triggerButton = new JButton();
        this.triggerButton.addActionListener(e -> openDialog());
        updateTriggerText();
    }

    private void openDialog() {
        AntDateRangeConfig draft = currentValue == null ? new AntDateRangeConfig() : currentValue.clone();
        AntDateRangeAppearance appDraft = draft.getAppearanceConfig();
        final boolean isSingleMode = AntDateRangeWidget.SELECTION_MODE_SINGLE.equals(draft.getSelectionMode());
        final String fixedSelectionMode = isSingleMode
                ? AntDateRangeWidget.SELECTION_MODE_SINGLE
                : AntDateRangeWidget.SELECTION_MODE_RANGE;

        JTabbedPane tabs = new JTabbedPane();
        Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        int dialogW = Math.max(660, Math.min(760, (int) (screen.width * 0.72)));
        int dialogH = Math.max(580, Math.min(720, (int) (screen.height * 0.80)));
        tabs.setPreferredSize(new Dimension(dialogW, dialogH));

        // ============================================================
        // Tab 1: 日期与基础
        // ============================================================
        JPanel dateTab = new JPanel();
        dateTab.setLayout(new BoxLayout(dateTab, BoxLayout.Y_AXIS));
        dateTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel basicSec = createSectionPanel("\u57fa\u7840\u4e0e\u6821\u9a8c");
        JTextField labelNameField = new JTextField(draft.getLabelName(), 16);
        JCheckBox allowBlankCheck = new JCheckBox("\u5141\u8bb8\u4e3a\u7a7a", draft.isAllowBlank());
        JCheckBox allowClearCheck = new JCheckBox("\u5141\u8bb8\u6e05\u7a7a", draft.isAllowClear());
        JCheckBox fitContainerCheck = new JCheckBox("\u81ea\u9002\u5e94\u5bb9\u5668\u5c3a\u5bf8", draft.isFitContainer());
        JTextField errorMsgField = new JTextField(draft.getErrorMessage(), 16);
        JTextField startPhField = new JTextField(draft.getStartPlaceholder(), 12);
        JTextField endPhField = new JTextField(draft.getEndPlaceholder(), 12);

        JPanel basicFlagsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        basicFlagsRow.add(allowBlankCheck);
        basicFlagsRow.add(allowClearCheck);
        basicFlagsRow.add(fitContainerCheck);

        JPanel phRow = null;
        if (!isSingleMode) {
            phRow = new JPanel(new GridLayout(1, 2, 8, 0));
            phRow.add(startPhField);
            phRow.add(endPhField);
        }

        addRow(basicSec, 0, "\u6807\u7b7e\u540d\u79f0:", labelNameField);
        addRow(basicSec, 1, "\u57fa\u7840\u9009\u9879:", basicFlagsRow);
        addRow(basicSec, 2, "\u4e3a\u7a7a\u63d0\u793a:", errorMsgField);
        if (isSingleMode) {
            addRow(basicSec, 3, "\u63d0\u793a\u6587\u5b57:", startPhField);
        } else {
            addRow(basicSec, 3, "\u8d77\u6b62\u63d0\u793a\u6587\u5b57:", phRow);
        }

        JPanel dateSec = createSectionPanel("\u65e5\u671f\u4e0e\u65f6\u95f4\uff08\u652f\u6301\u65e5\u671f/\u6587\u672c/\u5e06\u8f6f\u516c\u5f0f\uff09");
        JComboBox<String> valueTypeCombo = new JComboBox<>(VALUE_TYPE_LABELS);
        valueTypeCombo.setSelectedIndex(indexOf(VALUE_TYPES, draft.getValueTypeMode()));

        JComboBox<String> timeFormatCombo = new JComboBox<>(TIME_FORMAT_PRESETS);
        timeFormatCombo.setEditable(true);
        timeFormatCombo.setSelectedItem(draft.getTimeFormat());

        ValueEditorPane defaultStartPane = createDateTimeFormulaEditorPane();
        defaultStartPane.populate(draft.getDefaultStartDate());
        ValueEditorPane defaultEndPane = createDateTimeFormulaEditorPane();
        defaultEndPane.populate(draft.getDefaultEndDate());

        String[] quickLabels = new String[QUICK_RANGES.length];
        int quickSelected = 0;
        for (int i = 0; i < QUICK_RANGES.length; i++) {
            quickLabels[i] = Toolkit.i18nText(QUICK_RANGES[i][1]);
            if (QUICK_RANGES[i][0].equals(draft.getDefaultQuickRange())) {
                quickSelected = i;
            }
        }
        JComboBox<String> quickRangeCombo = new JComboBox<>(quickLabels);
        quickRangeCombo.setSelectedIndex(quickSelected);

        ValueEditorPane minDatePane = createDateTimeFormulaEditorPane();
        minDatePane.populate(draft.getMinDate());
        ValueEditorPane maxDatePane = createDateTimeFormulaEditorPane();
        maxDatePane.populate(draft.getMaxDate());
        ValueEditorPane allowedDatesPane = createAllowedDatesEditorPane();
        allowedDatesPane.populate(draft.getAllowedDates());
        JCheckBox allowedDatesFilterByYearCheck = new JCheckBox(
                Toolkit.i18nText("AntDateRange_Prop_AllowedDatesFilterByYear"),
                draft.isAllowedDatesFilterByDisplayYear()
        );

        JLabel allowedDatesHint = new JLabel(
                "<html>可填文本列表、区间或公式，如 =ds1.select(date) 或 =SQL(\"ds\",\"SELECT d FROM t WHERE y=\"+$displayYear,1)"
                        + "<br>勾选按年过滤后，切换年份会自动加载对应日期。</html>"
        );
        allowedDatesHint.setFont(allowedDatesHint.getFont().deriveFont(11f));
        allowedDatesHint.setForeground(new Color(0x8C, 0x8C, 0x8C));

        JComboBox<String> formatCombo = new JComboBox<>(DATE_FORMAT_PRESETS);
        formatCombo.setEditable(true);
        formatCombo.setSelectedItem(draft.getFormatText());

        addRow(dateSec, 0, "\u663e\u793a\u7c7b\u578b:", valueTypeCombo);
        addRow(dateSec, 1, "\u65f6\u95f4\u683c\u5f0f:", timeFormatCombo);
        addRow(dateSec, 2, "\u65e5\u671f\u683c\u5f0f:", formatCombo);
        int dateRow;
        if (isSingleMode) {
            addRow(dateSec, 3, "\u9ed8\u8ba4\u503c:", defaultStartPane);
            dateRow = 4;
        } else {
            addRow(dateSec, 3, "\u9ed8\u8ba4\u5f00\u59cb\u503c:", defaultStartPane);
            addRow(dateSec, 4, "\u9ed8\u8ba4\u7ed3\u675f\u503c:", defaultEndPane);
            addRow(dateSec, 5, "\u9ed8\u8ba4\u52a8\u6001\u8303\u56f4:", quickRangeCombo);
            dateRow = 6;
        }
        addRow(dateSec, dateRow, "\u6700\u5c0f\u53ef\u9009\u503c:", minDatePane);
        addRow(dateSec, dateRow + 1, "\u6700\u5927\u53ef\u9009\u503c:", maxDatePane);
        addRow(dateSec, dateRow + 2, "\u53ef\u9009\u65e5\u671f\u8303\u56f4:", allowedDatesPane);
        addRow(dateSec, dateRow + 3, "", allowedDatesFilterByYearCheck);
        addRow(dateSec, dateRow + 4, "", allowedDatesHint);

        dateTab.add(basicSec);
        dateTab.add(Box.createVerticalStrut(8));
        JPanel baseFonts = createSectionPanel("基础字号");
        JTextField fontSizeField = new JTextField(appDraft.getControlFontSize(), 9);
        JSpinner minFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getMinFontSize(), 1, Integer.MAX_VALUE, 1));
        JSpinner maxFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getMaxFontSize(), 1, Integer.MAX_VALUE, 1));
        JTextField popupFontSizeField = new JTextField(appDraft.getPopupFontSizeText(), 9);
        JSpinner popupMinFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getPopupMinFontSize(), 1, Integer.MAX_VALUE, 1));
        JSpinner popupMaxFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getPopupMaxFontSize(), 1, Integer.MAX_VALUE, 1));
        addBaseFontRow(baseFonts, 0, "控件字号", fontSizeField, minFontSize, maxFontSize);
        addBaseFontRow(baseFonts, 1, "面板字号", popupFontSizeField, popupMinFontSize, popupMaxFontSize);
        addHint(baseFonts, 2, "可填 14px、0.75vw 或 1.3vh。控件留空沿用模板字号，面板留空或填 1em 跟随控件。");
        addHint(baseFonts, 3, "范围仅限制 vw / vh 字号。设计器按 1920 × 1080 预览。");
        dateTab.add(baseFonts);
        dateTab.add(Box.createVerticalStrut(8));
        dateTab.add(dateSec);

        // ============================================================
        // Tab 2: 参数与联动
        // ============================================================
        JPanel paramTab = new JPanel();
        paramTab.setLayout(new BoxLayout(paramTab, BoxLayout.Y_AXIS));
        paramTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel paramSec = createSectionPanel("\u53c2\u6570\u4f20\u9012\u4e0e\u67e5\u8be2\u8054\u52a8");
        JComboBox<String> paramModeCombo = new JComboBox<>(PARAM_MODE_LABELS);
        paramModeCombo.setSelectedIndex(indexOf(PARAM_MODES, draft.getParamMode()));
        JTextField startParamField = new JTextField(draft.getStartParamName(), 16);
        JTextField endParamField = new JTextField(draft.getEndParamName(), 16);
        JTextField sepField = new JTextField(draft.getSeparator(), 8);
        JCheckBox autoQueryCheck = new JCheckBox("\u9009\u5b8c\u540e\u81ea\u52a8\u89e6\u53d1\u67e5\u8be2\uff08\u53c2\u6570\u9762\u677f\uff09", draft.isAutoQuery());

        Runnable toggleModeDependentFields = () -> {
            boolean isRange = !isSingleMode;
            String curType = VALUE_TYPES[Math.max(0, valueTypeCombo.getSelectedIndex())];
            boolean isTimeOnly = AntDateRangeWidget.VALUE_TYPE_TIME.equals(curType);
            boolean hasTime = !AntDateRangeWidget.VALUE_TYPE_DATE.equals(curType);

            timeFormatCombo.setEnabled(hasTime);
            formatCombo.setEnabled(!isTimeOnly);
            endPhField.setEnabled(isRange);
            defaultEndPane.setEnabled(isRange);
            quickRangeCombo.setEnabled(isRange && !isTimeOnly);
            allowedDatesPane.setEnabled(!isTimeOnly);
            allowedDatesFilterByYearCheck.setEnabled(!isTimeOnly);

            paramModeCombo.setEnabled(isRange);
            boolean isDualParam = isRange && paramModeCombo.getSelectedIndex() == 0;
            startParamField.setEnabled(isDualParam);
            endParamField.setEnabled(isDualParam);
            sepField.setEnabled(isRange && !isDualParam);
        };
        toggleModeDependentFields.run();
        valueTypeCombo.addActionListener(ev -> toggleModeDependentFields.run());
        paramModeCombo.addActionListener(ev -> toggleModeDependentFields.run());

        if (isSingleMode) {
            JLabel singleParamHint = new JLabel(Toolkit.i18nText("AntDateRange_SingleMode_ParamHint"));
            singleParamHint.setForeground(new Color(0x8C, 0x8C, 0x8C));
            addRow(paramSec, 0, "\u53c2\u6570\u8bf4\u660e:", singleParamHint);
            addRow(paramSec, 1, "\u81ea\u52a8\u67e5\u8be2:", autoQueryCheck);
        } else {
            addRow(paramSec, 0, "\u53c2\u6570\u8fd4\u56de\u6a21\u5f0f:", paramModeCombo);
            addRow(paramSec, 1, "\u5f00\u59cb\u65e5\u671f\u53c2\u6570\u540d:", startParamField);
            addRow(paramSec, 2, "\u7ed3\u675f\u65e5\u671f\u53c2\u6570\u540d:", endParamField);
            addRow(paramSec, 3, "\u5355\u53c2\u6570\u5206\u9694\u7b26:", sepField);
            addRow(paramSec, 4, "\u81ea\u52a8\u67e5\u8be2:", autoQueryCheck);
        }

        paramTab.add(paramSec);
        paramTab.add(Box.createVerticalGlue());

        // ============================================================
        // Tab 3: 快捷日期
        // ============================================================
        JPanel presetTab = new JPanel();
        presetTab.setLayout(new BoxLayout(presetTab, BoxLayout.Y_AXIS));
        presetTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel presetSec = createSectionPanel("\u5feb\u6377\u65e5\u671f\u9009\u9879");
        JCheckBox enablePresetsCheck = new JCheckBox("\u5728\u65e5\u5386\u5f39\u7a97\u5de6\u4fa7\u663e\u793a\u5feb\u6377\u65e5\u671f\u680f", draft.isEnablePresets());

        Set<String> selectedPresets = parsePresetSet(draft.getEnabledPresets());
        JPanel presetGrid = new JPanel(new GridLayout(0, 3, 10, 8));
        presetGrid.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        Map<String, JCheckBox> presetBoxes = new LinkedHashMap<>();
        for (int i = 1; i < QUICK_RANGES.length; i++) {
            String key = QUICK_RANGES[i][0];
            String label = Toolkit.i18nText(QUICK_RANGES[i][1]);
            JCheckBox cb = new JCheckBox(label, selectedPresets.contains(key));
            cb.setEnabled(draft.isEnablePresets());
            presetBoxes.put(key, cb);
            presetGrid.add(cb);
        }

        JButton selectAllBtn = new JButton("\u5168\u9009");
        JButton clearAllBtn = new JButton("\u5168\u4e0d\u9009");
        selectAllBtn.setEnabled(draft.isEnablePresets());
        clearAllBtn.setEnabled(draft.isEnablePresets());
        selectAllBtn.addActionListener(ev -> presetBoxes.values().forEach(cb -> cb.setSelected(true)));
        clearAllBtn.addActionListener(ev -> presetBoxes.values().forEach(cb -> cb.setSelected(false)));

        enablePresetsCheck.addActionListener(ev -> {
            boolean en = enablePresetsCheck.isSelected();
            presetBoxes.values().forEach(cb -> cb.setEnabled(en));
            selectAllBtn.setEnabled(en);
            clearAllBtn.setEnabled(en);
        });

        JPanel presetBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        presetBtnRow.add(selectAllBtn);
        presetBtnRow.add(clearAllBtn);

        addRow(presetSec, 0, "\u542f\u7528\u72b6\u6001:", enablePresetsCheck);
        addRow(presetSec, 1, "\u5feb\u6377\u64cd\u4f5c:", presetBtnRow);
        addRow(presetSec, 2, "\u5c55\u793a\u9879\u76ee:", presetGrid);

        presetTab.add(presetSec);
        presetTab.add(Box.createVerticalGlue());

        // ============================================================
        // Control and popup styles share one preset bar.
        // ============================================================
        final String[] activeStylePreset = new String[]{appDraft.getStylePreset()};
        final boolean[] applyingPreset = new boolean[]{false};

        JPanel fontPanel = createSectionPanel("字体样式");
        JTextField textColorField = new JTextField(appDraft.getTextColor(), 10);
        addPair(fontPanel, 0, "字体颜色", createColorPickerRow(textColorField), "", new JLabel("基础字号在「日期与基础」中设置"));
        addHint(fontPanel, 1, "字号、边距和间距默认使用 em。填 1.2 或 1.2em 表示 1.2 倍，留空使用默认值。");

        JPanel labelPanel = createSectionPanel("标签样式");
        JTextField labelFontSize = new JTextField(appDraft.getLabelFontSize(), 10);
        JCheckBox labelBold = new JCheckBox("是", appDraft.isLabelBold());
        JTextField labelColorField = new JTextField(appDraft.getLabelColor(), 10);
        JComboBox<String> labelPosition = new JComboBox<>(new String[]{"控件外部", "控件内部"});
        labelPosition.setSelectedIndex(AntDateRangeWidget.LABEL_POSITION_INSIDE.equals(draft.getLabelPosition()) ? 1 : 0);
        JTextField labelMargin = new JTextField(appDraft.getLabelMargin(), 12);
        addPair(labelPanel, 0, "标签字号 (em)", labelFontSize, "是否加粗", labelBold);
        addPair(labelPanel, 1, "标签颜色", createColorPickerRow(labelColorField), "标签位置", labelPosition);
        addPair(labelPanel, 2, "标签边距 (em)", labelMargin, "", new JLabel("margin，留空使用默认值"));
        addHint(labelPanel, 3, "标签字号和颜色留空时沿用控件设置。边距可填 1 至 4 个值，如 0 0.5 0 0。");

        JPanel borderPanel = createSectionPanel("\u8fb9\u6846\u8bbe\u7f6e");
        JComboBox<String> borderStyleCombo = new JComboBox<>(BORDER_STYLE_LABELS);
        borderStyleCombo.setSelectedIndex(indexOf(BORDER_STYLES, appDraft.getBorderStyle()));
        JTextField borderWidthField = new JTextField(appDraft.getBorderWidthText(), 10);
        JTextField borderRadiusField = new JTextField(appDraft.getBorderRadiusText(), 10);
        JTextField borderColorField = new JTextField(appDraft.getBorderColor(), 10);
        JTextField hoverBorderColorField = new JTextField(appDraft.getHoverBorderColor(), 10);
        JTextField focusBorderColorField = new JTextField(appDraft.getFocusBorderColor(), 10);

        JTextField controlPadding = new JTextField(appDraft.getControlPadding(), 10);
        ShadowFields controlShadow = new ShadowFields(appDraft.getControlShadowConfig());
        addPair(borderPanel, 0, "边框样式", borderStyleCombo, "边框阴影", controlShadow.mode);
        addPair(borderPanel, 1, "边框宽度 (em)", borderWidthField, "圆角 (em)", borderRadiusField);
        addPair(borderPanel, 2, "默认边框色", createColorPickerRow(borderColorField), "悬浮边框色", createColorPickerRow(hoverBorderColorField));
        addPair(borderPanel, 3, "聚焦边框色", createColorPickerRow(focusBorderColorField), "边距 (em)", controlPadding);
        addHint(borderPanel, 4, "边框宽度和圆角按控件字号计算，填 0 可取消。内边距可填 1 至 4 个非负值，如 0.15 0.75。");
        controlShadow.mount(borderPanel, 5);

        JPanel bgPanel = createSectionPanel("背景色");
        BackgroundField controlBg = new BackgroundField(bgPanel, 0, "背景色", appDraft.getBackgroundColor());

        JPanel dateTextPanel = createSectionPanel("日期文字");
        JTextField dateColor = new JTextField(appDraft.getDateColor(), 10);
        JComboBox<String> fontWeightCombo = new JComboBox<>(FONT_WEIGHT_LABELS);
        fontWeightCombo.setSelectedIndex(indexOf(FONT_WEIGHTS, appDraft.getFontWeight()));
        JTextField dateFontSize = new JTextField(appDraft.getDateFontSize(), 10);
        JTextField dateWidth = new JTextField(appDraft.getDateWidth(), 10);
        JTextField dateMargin = new JTextField(appDraft.getDateMargin(), 10);
        addPair(dateTextPanel, 0, "字体颜色", createColorPickerRow(dateColor), "是否加粗", fontWeightCombo);
        addPair(dateTextPanel, 1, "字体大小 (em)", dateFontSize, "", new JLabel("字号和颜色留空沿用控件设置"));
        addPair(dateTextPanel, 2, "宽度", dateWidth, "", new JLabel("留空或 auto 自适应，可填 90px、6rem、6em"));
        addPair(dateTextPanel, 3, "边距 (em)", dateMargin, "", new JLabel("margin，留空使用默认值"));

        JPanel iconPanel = createSectionPanel(isSingleMode ? "\u56fe\u6807\u8bbe\u7f6e" : "\u56fe\u6807\u4e0e\u4e2d\u95f4\u6587\u672c");
        JComboBox<String> leftIconTypeCombo = new JComboBox<>(LEFT_ICON_LABELS);
        leftIconTypeCombo.setSelectedIndex(indexOf(LEFT_ICON_TYPES, appDraft.getLeftIconType()));
        JTextField leftIconColorField = new JTextField(appDraft.getLeftIconColor(), 10);
        String[] leftIconCustom = {appDraft.getLeftIconCustom()};
        JButton upload = new JButton("上传…");
        upload.setToolTipText("上传 PNG 或 SVG，建议使用透明底单色图标");
        JPanel leftIconRow = new JPanel(new BorderLayout(4, 0));
        leftIconRow.add(leftIconTypeCombo, BorderLayout.CENTER);
        leftIconRow.add(upload, BorderLayout.EAST);

        JComboBox<String> iconTypeCombo = new JComboBox<>(ICON_TYPE_LABELS);
        iconTypeCombo.setSelectedIndex(indexOf(ICON_TYPES, appDraft.getRightIconType()));
        JTextField iconColorField = new JTextField(appDraft.getRightIconColor(), 10);
        JTextField iconCustomField = new JTextField(appDraft.getRightIconCustom(), 12);
        iconCustomField.setEnabled(AntDateRangeAppearance.ICON_CUSTOM.equals(appDraft.getRightIconType()));
        iconTypeCombo.addActionListener(ev -> {
            int idx = iconTypeCombo.getSelectedIndex();
            iconCustomField.setEnabled(idx >= 0 && AntDateRangeAppearance.ICON_CUSTOM.equals(ICON_TYPES[idx]));
        });
        JTextField sepTextField = new JTextField(appDraft.getSeparatorText(), 10);
        JTextField sepColorField = new JTextField(appDraft.getSeparatorColor(), 10);

        addPair(iconPanel, 0, "左侧图标", leftIconRow, "左侧图标色", createColorPickerRow(leftIconColorField));
        addPair(iconPanel, 1, "右侧图标", iconTypeCombo, "右侧图标色", createColorPickerRow(iconColorField));
        if (!isSingleMode) {
            addPair(iconPanel, 2, "中间文本", sepTextField, "中间文本色", createColorPickerRow(sepColorField));
        }
        addPair(iconPanel, 3, "自定义右图标", iconCustomField, "", new JLabel("可填图片地址或符号"));
        JTextField iconGap = new JTextField(appDraft.getIconGap(), 10);
        JTextField separatorGap = new JTextField(appDraft.getSeparatorGap(), 10);
        addPair(iconPanel, 4, "图标间距 (em)", iconGap, isSingleMode ? "" : "分隔间距 (em)",
                isSingleMode ? new JLabel() : separatorGap);
        addHint(iconPanel, 5, "左侧可上传 1 MB 以内的透明底 PNG 或 SVG，按单色显示。颜色留空沿用控件字体颜色。");

        JPanel popupFontSec = createSectionPanel("字体样式");
        JTextField popupTextField = new JTextField(appDraft.getPopupTextColor(), 10);
        addPair(popupFontSec, 0, "字体颜色", createColorPickerRow(popupTextField), "", new JLabel("基础字号在「日期与基础」中设置"));
        addHint(popupFontSec, 1, "字号、边距和间距默认使用 em。填 1.2 或 1.2em 表示 1.2 倍，留空使用默认值。");

        JPanel popupBorderSec = createSectionPanel("边框设置");
        JComboBox<String> popupBorderStyle = new JComboBox<>(BORDER_STYLE_LABELS);
        popupBorderStyle.setSelectedIndex(indexOf(BORDER_STYLES, appDraft.getPopupBorderStyle()));
        ShadowFields popupShadow = new ShadowFields(appDraft.getPopupShadowConfig());
        JTextField popupBorderWidthField = new JTextField(appDraft.getPopupBorderWidthText(), 10);
        JTextField popupBorderRadiusField = new JTextField(appDraft.getPopupBorderRadiusText(), 10);
        JTextField popupBorderColorField = new JTextField(appDraft.getPopupBorderColor(), 10);
        JTextField popupDividerField = new JTextField(appDraft.getPopupDividerColor(), 10);
        JTextField popupPadding = new JTextField(appDraft.getPopupPadding(), 10);
        addPair(popupBorderSec, 0, "边框样式", popupBorderStyle, "边框阴影", popupShadow.mode);
        addPair(popupBorderSec, 1, "边框宽度 (em)", popupBorderWidthField, "圆角 (em)", popupBorderRadiusField);
        addPair(popupBorderSec, 2, "边框颜色", createColorPickerRow(popupBorderColorField), "分割线颜色", createColorPickerRow(popupDividerField));
        addPair(popupBorderSec, 3, "边距 (em)", popupPadding, "", new JLabel("padding，留空使用默认值，如 0.25 0.5"));

        addHint(popupBorderSec, 4, "边框宽度和圆角按面板字号计算，填 0 可取消。日期圆角按日期字号计算。");
        popupShadow.mount(popupBorderSec, 5);

        JPanel popupBgSec = createSectionPanel("背景色");
        BackgroundField popupBg = new BackgroundField(popupBgSec, 0, "背景色", appDraft.getPopupBgColor());

        JPanel popupHeaderSec = createSectionPanel("年月标题");
        JTextField popupHeaderFont = new JTextField(appDraft.getPopupHeaderFontSize(), 10);
        JCheckBox popupHeaderBold = new JCheckBox("是", appDraft.isPopupHeaderBold());
        JTextField popupHeaderTextField = new JTextField(appDraft.getPopupHeaderTextColor(), 10);
        addPair(popupHeaderSec, 0, "字体大小 (em)", popupHeaderFont, "是否加粗", popupHeaderBold);
        addPair(popupHeaderSec, 1, "字体颜色", createColorPickerRow(popupHeaderTextField), "", new JLabel("字号和颜色留空沿用面板设置"));
        BackgroundField popupHeaderBg = new BackgroundField(popupHeaderSec, 2, "标题背景色", appDraft.getPopupHeaderBgColor());

        JPanel popupDateStateSec = createSectionPanel("日期文字");
        JTextField popupDateFont = new JTextField(appDraft.getPopupDateFontSize(), 10);
        JTextField popupAvailableTextField = new JTextField(appDraft.getPopupAvailableTextColor(), 10);
        JTextField popupDisabledTextField = new JTextField(appDraft.getPopupDisabledTextColor(), 10);
        JTextField popupMutedTextField = new JTextField(appDraft.getPopupMutedTextColor(), 10);
        JComboBox<String> popupAvailableBoldCombo = new JComboBox<>(AVAILABLE_BOLD_MODE_LABELS);
        popupAvailableBoldCombo.setSelectedIndex(indexOf(AVAILABLE_BOLD_MODES, appDraft.getPopupAvailableBold()));
        addPair(popupDateStateSec, 0, "可选文字色", createColorPickerRow(popupAvailableTextField), "是否加粗", popupAvailableBoldCombo);
        addPair(popupDateStateSec, 1, "字体大小 (em)", popupDateFont, "", new JLabel("字号和可选文字色留空沿用面板设置"));
        BackgroundField popupAvailableBg = new BackgroundField(popupDateStateSec, 2, "可选背景色", appDraft.getPopupAvailableBgColor());
        addPair(popupDateStateSec, 3, "不可选文字色", createColorPickerRow(popupDisabledTextField), "星期/非本月", createColorPickerRow(popupMutedTextField));
        JTextField popupDateGap = new JTextField(appDraft.getPopupDateGap(), 10);
        addPair(popupDateStateSec, 4, "行间距 (em)", popupDateGap, "", new JLabel("按日期字号计算，如 0.5"));
        addHint(popupDateStateSec, 5, "不可选文字色留空时，使用淡化的星期和非本月日期颜色。");

        JPanel popupSelSec = createSectionPanel("选中与高亮");
        JTextField popupSelectedBgField = new JTextField(appDraft.getPopupSelectedBgColor(), 10);
        JTextField popupSelectedTextField = new JTextField(appDraft.getPopupSelectedTextColor(), 10);
        JTextField popupInRangeBgField = new JTextField(appDraft.getPopupInRangeBgColor(), 10);
        JTextField popupHoverBgField = new JTextField(appDraft.getPopupHoverBgColor(), 10);
        JTextField popupTodayBorderField = new JTextField(appDraft.getPopupTodayBorderColor(), 10);
        JTextField popupCellRadiusField = new JTextField(appDraft.getPopupCellRadiusText(), 10);
        addPair(popupSelSec, 0, "选中背景色", createColorPickerRow(popupSelectedBgField), "选中文字色", createColorPickerRow(popupSelectedTextField));
        addPair(popupSelSec, 1, "悬浮背景色", createColorPickerRow(popupHoverBgField), "今日边框色", createColorPickerRow(popupTodayBorderField));
        addPair(popupSelSec, 2, "日期圆角 (em)", popupCellRadiusField, isSingleMode ? "" : "区间背景色",
                isSingleMode ? new JLabel() : createColorPickerRow(popupInRangeBgField));

        JPanel popupPresetSec = createSectionPanel("快捷日期栏");
        JTextField popupPresetFont = new JTextField(appDraft.getPopupPresetFontSize(), 10);
        JCheckBox popupPresetBold = new JCheckBox("是", appDraft.isPopupPresetBold());
        JTextField popupPresetTextField = new JTextField(appDraft.getPopupPresetTextColor(), 10);
        JTextField popupPresetActiveBgField = new JTextField(appDraft.getPopupPresetActiveBgColor(), 10);
        JTextField popupPresetActiveTextField = new JTextField(appDraft.getPopupPresetActiveTextColor(), 10);
        JSpinner popupPresetWidthSpinner = new JSpinner(new SpinnerNumberModel(appDraft.getPopupPresetWidth(), 80, 200, 4));
        addPair(popupPresetSec, 0, "字体大小 (em)", popupPresetFont, "是否加粗", popupPresetBold);
        addPair(popupPresetSec, 1, "字体颜色", createColorPickerRow(popupPresetTextField), "栏宽 (px)", popupPresetWidthSpinner);
        BackgroundField popupPresetBg = new BackgroundField(popupPresetSec, 2, "背景色", appDraft.getPopupPresetBgColor());
        addPair(popupPresetSec, 3, "高亮背景色", createColorPickerRow(popupPresetActiveBgField), "高亮文字色", createColorPickerRow(popupPresetActiveTextField));
        JTextField popupPresetGap = new JTextField(appDraft.getPopupPresetGap(), 10);
        addPair(popupPresetSec, 4, "选项间距 (em)", popupPresetGap, "", new JLabel("按快捷项字号计算，如 0.25"));
        addHint(popupPresetSec, 5, "字号和字体颜色留空沿用面板设置。悬浮和选中时使用高亮颜色。");

        // Single source of truth to read complete (control + popup) appearance from form fields
        java.util.function.Supplier<AntDateRangeAppearance> readAppearanceFromForm = () -> {
            AntDateRangeAppearance a = new AntDateRangeAppearance();
            a.setStylePreset(activeStylePreset[0]);
            a.setControlShadowConfig(controlShadow.value());
            a.setBorderStyle(BORDER_STYLES[Math.max(0, borderStyleCombo.getSelectedIndex())]);
            a.setBorderWidthText(borderWidthField.getText());
            a.setBorderRadiusText(borderRadiusField.getText());
            a.setBorderColor(borderColorField.getText());
            a.setHoverBorderColor(hoverBorderColorField.getText());
            a.setFocusBorderColor(focusBorderColorField.getText());
            a.setBackgroundColor(controlBg.value());
            a.setTextColor(textColorField.getText());
            a.setLabelColor(labelColorField.getText());
            a.setLabelBold(labelBold.isSelected());
            a.setLabelFontSize(labelFontSize.getText());
            a.setLabelMargin(labelMargin.getText());
            a.setIconGap(iconGap.getText());
            a.setSeparatorGap(separatorGap.getText());
            a.setControlPadding(controlPadding.getText());
            a.setDateColor(dateColor.getText());
            a.setDateFontSize(dateFontSize.getText());
            a.setDateWidth(dateWidth.getText());
            a.setDateMargin(dateMargin.getText());
            a.setFontWeight(FONT_WEIGHTS[Math.max(0, fontWeightCombo.getSelectedIndex())]);
            a.setControlFontSize(fontSizeField.getText());
            a.setFontSizeBounds((Integer) minFontSize.getValue(), (Integer) maxFontSize.getValue());
            a.setLeftIconType(LEFT_ICON_TYPES[Math.max(0, leftIconTypeCombo.getSelectedIndex())]);
            if (AntDateRangeAppearance.ICON_CUSTOM.equals(a.getLeftIconType())) {
                a.setLeftIconCustom(leftIconCustom[0]);
            }
            a.setLeftIconColor(leftIconColorField.getText());
            a.setRightIconType(ICON_TYPES[Math.max(0, iconTypeCombo.getSelectedIndex())]);
            a.setRightIconColor(iconColorField.getText());
            a.setRightIconCustom(iconCustomField.getText());
            a.setSeparatorText(sepTextField.getText());
            a.setSeparatorColor(sepColorField.getText());

            a.setPopupBgColor(popupBg.value());
            a.setPopupBorderStyle(BORDER_STYLES[Math.max(0, popupBorderStyle.getSelectedIndex())]);
            a.setPopupDateGap(popupDateGap.getText());
            a.setPopupPresetGap(popupPresetGap.getText());
            a.setPopupPadding(popupPadding.getText());
            a.setPopupHeaderFontSize(popupHeaderFont.getText());
            a.setPopupHeaderBold(popupHeaderBold.isSelected());
            a.setPopupDateFontSize(popupDateFont.getText());
            a.setPopupPresetFontSize(popupPresetFont.getText());
            a.setPopupPresetBold(popupPresetBold.isSelected());
            a.setPopupBorderColor(popupBorderColorField.getText());
            a.setPopupBorderWidthText(popupBorderWidthField.getText());
            a.setPopupBorderRadiusText(popupBorderRadiusField.getText());
            a.setPopupShadowConfig(popupShadow.value());
            a.setPopupHeaderBgColor(popupHeaderBg.value());
            a.setPopupHeaderTextColor(popupHeaderTextField.getText());
            a.setPopupTextColor(popupTextField.getText());
            a.setPopupMutedTextColor(popupMutedTextField.getText());
            a.setPopupAvailableTextColor(popupAvailableTextField.getText());
            a.setPopupAvailableBgColor(popupAvailableBg.value());
            a.setPopupDisabledTextColor(popupDisabledTextField.getText());
            a.setPopupAvailableBold(AVAILABLE_BOLD_MODES[Math.max(0, popupAvailableBoldCombo.getSelectedIndex())]);
            a.setPopupDividerColor(popupDividerField.getText());
            a.setPopupFontSizeText(popupFontSizeField.getText());
            a.setPopupFontSizeBounds((Integer) popupMinFontSize.getValue(), (Integer) popupMaxFontSize.getValue());
            a.setPopupSelectedBgColor(popupSelectedBgField.getText());
            a.setPopupSelectedTextColor(popupSelectedTextField.getText());
            a.setPopupInRangeBgColor(popupInRangeBgField.getText());
            a.setPopupHoverBgColor(popupHoverBgField.getText());
            a.setPopupTodayBorderColor(popupTodayBorderField.getText());
            a.setPopupCellRadiusText(popupCellRadiusField.getText());
            a.setPopupPresetBgColor(popupPresetBg.value());
            a.setPopupPresetTextColor(popupPresetTextField.getText());
            a.setPopupPresetActiveBgColor(popupPresetActiveBgField.getText());
            a.setPopupPresetActiveTextColor(popupPresetActiveTextField.getText());
            a.setPopupPresetWidth(((Number) popupPresetWidthSpinner.getValue()).intValue());
            if (isSingleMode) {
                preserveSingleModeAppearanceValues(a, appDraft);
            }
            return a;
        };

        // Shared control and popup presets
        JComboBox<PresetChoice> stylePresetCombo = new JComboBox<>();
        stylePresetCombo.setPreferredSize(new Dimension(175, 26));
        JButton savePresetBtn = new JButton("\u4fdd\u5b58\u4e3a\u9884\u8bbe...");
        JButton deletePresetBtn = new JButton("\u5220\u9664\u9884\u8bbe");
        JButton resetAllStyleBtn = new JButton("\u6062\u590d\u9ed8\u8ba4");

        Runnable updateDeleteBtnState = () -> {
            PresetChoice sel = (PresetChoice) stylePresetCombo.getSelectedItem();
            deletePresetBtn.setEnabled(sel != null && AntDateRangeAppearance.isUserPresetKey(sel.key));
        };

        java.util.function.Consumer<String> reloadPresetCombo = (targetKey) -> {
            boolean prevFlag = applyingPreset[0];
            applyingPreset[0] = true;
            try {
                DefaultComboBoxModel<PresetChoice> model = new DefaultComboBoxModel<>();
                model.addElement(new PresetChoice(AntDateRangeAppearance.PRESET_DEFAULT, Toolkit.i18nText("AntDateRange_StylePreset_Default")));
                model.addElement(new PresetChoice(AntDateRangeAppearance.PRESET_QUANFENG, Toolkit.i18nText("AntDateRange_StylePreset_Quanfeng")));
                model.addElement(new PresetChoice(AntDateRangeAppearance.PRESET_QUANFENG_GAOGUAN, Toolkit.i18nText("AntDateRange_StylePreset_QuanfengGaoguan")));
                model.addElement(new PresetChoice(AntDateRangeAppearance.PRESET_ZIGONGSI, Toolkit.i18nText("AntDateRange_StylePreset_Zigongsi")));
                model.addElement(new PresetChoice(AntDateRangeAppearance.PRESET_FEIYONGGUANLI, Toolkit.i18nText("AntDateRange_StylePreset_Feiyongguanli")));
                for (String userName : CustomStylePresetStore.listNames()) {
                    model.addElement(new PresetChoice(
                            AntDateRangeAppearance.toUserPresetKey(userName),
                            "[\u6211\u7684] " + userName
                    ));
                }
                model.addElement(new PresetChoice(AntDateRangeAppearance.PRESET_CUSTOM, Toolkit.i18nText("AntDateRange_StylePreset_Custom")));
                stylePresetCombo.setModel(model);

                int selectIdx = model.getSize() - 1;
                for (int i = 0; i < model.getSize(); i++) {
                    if (model.getElementAt(i).key.equalsIgnoreCase(targetKey)) {
                        selectIdx = i;
                        break;
                    }
                }
                stylePresetCombo.setSelectedIndex(selectIdx);
                updateDeleteBtnState.run();
            } finally {
                applyingPreset[0] = prevFlag;
            }
        };

        Runnable markAsCustomPreset = () -> {
            if (!applyingPreset[0] && !AntDateRangeAppearance.PRESET_CUSTOM.equals(activeStylePreset[0])) {
                activeStylePreset[0] = AntDateRangeAppearance.PRESET_CUSTOM;
                boolean prevFlag = applyingPreset[0];
                applyingPreset[0] = true;
                try {
                    for (int i = 0; i < stylePresetCombo.getItemCount(); i++) {
                        if (AntDateRangeAppearance.PRESET_CUSTOM.equals(stylePresetCombo.getItemAt(i).key)) {
                            stylePresetCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                    updateDeleteBtnState.run();
                } finally {
                    applyingPreset[0] = prevFlag;
                }
            }
        };

        // --- Live Previews ---
        LiveStylePreviewPanel livePreview = new LiveStylePreviewPanel();
        JPanel controlPreviewSection = new JPanel(new BorderLayout(0, 4));
        controlPreviewSection.setBorder(BorderFactory.createTitledBorder("\u63a7\u4ef6\u5916\u89c2\u5b9e\u65f6\u9884\u89c8"));

        JPanel stateBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        stateBar.add(new JLabel("\u9884\u89c8\u72b6\u6001:"));
        JRadioButton stateNormalBtn = new JRadioButton("\u9ed8\u8ba4", true);
        JRadioButton stateHoverBtn = new JRadioButton("\u60ac\u6d6e", false);
        JRadioButton stateFocusBtn = new JRadioButton("\u805a\u7126", false);
        ButtonGroup stateGroup = new ButtonGroup();
        stateGroup.add(stateNormalBtn);
        stateGroup.add(stateHoverBtn);
        stateGroup.add(stateFocusBtn);
        stateBar.add(stateNormalBtn);
        stateBar.add(stateHoverBtn);
        stateBar.add(stateFocusBtn);

        controlPreviewSection.add(stateBar, BorderLayout.NORTH);
        controlPreviewSection.add(livePreview, BorderLayout.CENTER);

        LivePopupPreviewPanel livePopupPreview = new LivePopupPreviewPanel();
        JPanel popupPreviewSection = new JPanel(new BorderLayout(0, 4));
        popupPreviewSection.setBorder(BorderFactory.createTitledBorder("\u5f39\u7a97\u6837\u5f0f\u5b9e\u65f6\u9884\u89c8"));

        java.util.function.Supplier<AntDateRangeAppearance> previewAppearance = () -> {
            AntDateRangeAppearance appearance = readAppearanceFromForm.get();
            if (appearance.getControlFontSize().isEmpty()) {
                appearance.setControlFontSize(draft.getTemplateFontSize() + "px");
            }
            return appearance;
        };
        Runnable refreshLivePreview = () -> {
            markAsCustomPreset.run();
            AntDateRangeAppearance previewApp = previewAppearance.get();
            int stateMode = stateFocusBtn.isSelected() ? 2 : (stateHoverBtn.isSelected() ? 1 : 0);
            String curSelMode = fixedSelectionMode;
            String curValType = VALUE_TYPES[Math.max(0, valueTypeCombo.getSelectedIndex())];
            String curLabelPos = labelPosition.getSelectedIndex() == 1
                    ? AntDateRangeWidget.LABEL_POSITION_INSIDE
                    : AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
            livePreview.updatePreview(
                    previewApp,
                    labelNameField.getText(),
                    curLabelPos,
                    curSelMode,
                    curValType,
                    stateMode
            );
        };

        Runnable refreshPopupPreview = () -> {
            markAsCustomPreset.run();
            AntDateRangeAppearance previewApp = previewAppearance.get();
            livePopupPreview.updatePreview(
                    previewApp,
                    !isSingleMode && enablePresetsCheck.isSelected(),
                    fixedSelectionMode
            );
        };

        Runnable refreshControlPreviewSilent = () -> {
            boolean prevFlag = applyingPreset[0];
            applyingPreset[0] = true;
            try {
                refreshLivePreview.run();
            } finally {
                applyingPreset[0] = prevFlag;
            }
        };

        Runnable refreshPopupPreviewSilent = () -> {
            boolean prevFlag = applyingPreset[0];
            applyingPreset[0] = true;
            try {
                refreshPopupPreview.run();
            } finally {
                applyingPreset[0] = prevFlag;
            }
        };

        // Helpers to populate form fields from an AntDateRangeAppearance object
        java.util.function.Consumer<AntDateRangeAppearance> applyControlStyleFields = (src) -> {
            controlShadow.set(src.getControlShadowConfig());
            borderStyleCombo.setSelectedIndex(indexOf(BORDER_STYLES, src.getBorderStyle()));
            borderWidthField.setText(src.getBorderWidthText());
            borderRadiusField.setText(src.getBorderRadiusText());
            borderColorField.setText(src.getBorderColor());
            hoverBorderColorField.setText(src.getHoverBorderColor());
            focusBorderColorField.setText(src.getFocusBorderColor());
            controlBg.set(src.getBackgroundColor());
            textColorField.setText(src.getTextColor());
            labelColorField.setText(src.getLabelColor());
            labelBold.setSelected(src.isLabelBold());
            if (!src.getPresetLabelPosition().isEmpty()) {
                labelPosition.setSelectedIndex(AntDateRangeWidget.LABEL_POSITION_INSIDE.equals(src.getPresetLabelPosition()) ? 1 : 0);
            }
            leftIconCustom[0] = src.getLeftIconCustom();
            labelFontSize.setText(src.getLabelFontSize());
            labelMargin.setText(src.getLabelMargin());
            iconGap.setText(src.getIconGap());
            separatorGap.setText(src.getSeparatorGap());
            controlPadding.setText(src.getControlPadding());
            dateColor.setText(src.getDateColor());
            dateFontSize.setText(src.getDateFontSize());
            dateWidth.setText(src.getDateWidth());
            dateMargin.setText(src.getDateMargin());
            fontWeightCombo.setSelectedIndex(indexOf(FONT_WEIGHTS, src.getFontWeight()));
            fontSizeField.setText(src.getControlFontSize());
            minFontSize.setValue(src.getMinFontSize());
            maxFontSize.setValue(src.getMaxFontSize());
            leftIconTypeCombo.setSelectedIndex(indexOf(LEFT_ICON_TYPES, src.getLeftIconType()));
            leftIconColorField.setText(src.getLeftIconColor());
            iconTypeCombo.setSelectedIndex(indexOf(ICON_TYPES, src.getRightIconType()));
            iconColorField.setText(src.getRightIconColor());
            iconCustomField.setText(src.getRightIconCustom());
            iconCustomField.setEnabled(AntDateRangeAppearance.ICON_CUSTOM.equals(src.getRightIconType()));
            sepTextField.setText(src.getSeparatorText());
            sepColorField.setText(src.getSeparatorColor());
            stateNormalBtn.setSelected(true);
            refreshLivePreview.run();
        };

        java.util.function.Consumer<AntDateRangeAppearance> applyPopupColors = src -> {
            popupBg.set(src.getPopupBgColor());
            popupBorderColorField.setText(src.getPopupBorderColor());
            popupHeaderBg.set(src.getPopupHeaderBgColor());
            popupHeaderTextField.setText(src.getPopupHeaderTextColor());
            popupTextField.setText(src.getPopupTextColor());
            popupMutedTextField.setText(src.getPopupMutedTextColor());
            popupAvailableTextField.setText(src.getPopupAvailableTextColor());
            popupAvailableBg.set(src.getPopupAvailableBgColor());
            popupDisabledTextField.setText(src.getPopupDisabledTextColor());
            popupDividerField.setText(src.getPopupDividerColor());
            popupSelectedBgField.setText(src.getPopupSelectedBgColor());
            popupSelectedTextField.setText(src.getPopupSelectedTextColor());
            popupInRangeBgField.setText(src.getPopupInRangeBgColor());
            popupHoverBgField.setText(src.getPopupHoverBgColor());
            popupTodayBorderField.setText(src.getPopupTodayBorderColor());
            popupPresetBg.set(src.getPopupPresetBgColor());
            popupPresetTextField.setText(src.getPopupPresetTextColor());
            popupPresetActiveBgField.setText(src.getPopupPresetActiveBgColor());
            popupPresetActiveTextField.setText(src.getPopupPresetActiveTextColor());
            refreshPopupPreview.run();
        };

        java.util.function.Consumer<AntDateRangeAppearance> applyPopupFields = src -> {
            popupBorderStyle.setSelectedIndex(indexOf(BORDER_STYLES, src.getPopupBorderStyle()));
            popupDateGap.setText(src.getPopupDateGap());
            popupPresetGap.setText(src.getPopupPresetGap());
            popupPadding.setText(src.getPopupPadding());
            popupHeaderFont.setText(src.getPopupHeaderFontSize());
            popupHeaderBold.setSelected(src.isPopupHeaderBold());
            popupDateFont.setText(src.getPopupDateFontSize());
            popupPresetFont.setText(src.getPopupPresetFontSize());
            popupPresetBold.setSelected(src.isPopupPresetBold());
            popupBorderWidthField.setText(src.getPopupBorderWidthText());
            popupBorderRadiusField.setText(src.getPopupBorderRadiusText());
            popupShadow.set(src.getPopupShadowConfig());
            popupAvailableBoldCombo.setSelectedIndex(indexOf(AVAILABLE_BOLD_MODES, src.getPopupAvailableBold()));
            popupFontSizeField.setText(src.getPopupFontSizeText());
            popupMinFontSize.setValue(src.getPopupMinFontSize());
            popupMaxFontSize.setValue(src.getPopupMaxFontSize());
            popupCellRadiusField.setText(src.getPopupCellRadiusText());
            popupPresetWidthSpinner.setValue(src.getPopupPresetWidth());
            applyPopupColors.accept(src);
        };

        java.util.function.Consumer<String> applyFullStylePreset = (presetKey) -> {
            if (AntDateRangeAppearance.PRESET_CUSTOM.equalsIgnoreCase(presetKey)) {
                activeStylePreset[0] = AntDateRangeAppearance.PRESET_CUSTOM;
                updateDeleteBtnState.run();
                return;
            }
            AntDateRangeAppearance preset = AntDateRangeAppearance.createPreset(presetKey);
            if (!AntDateRangeAppearance.isUserPresetKey(presetKey)) {
                preset.copyBaseFontsFrom(readAppearanceFromForm.get());
            }
            applyingPreset[0] = true;
            try {
                activeStylePreset[0] = preset.getStylePreset();
                applyControlStyleFields.accept(preset);
                applyPopupFields.accept(preset);
                reloadPresetCombo.accept(activeStylePreset[0]);
            } finally {
                applyingPreset[0] = false;
            }
        };

        stylePresetCombo.addActionListener(ev -> {
            if (applyingPreset[0]) return;
            PresetChoice sel = (PresetChoice) stylePresetCombo.getSelectedItem();
            if (sel != null) {
                applyFullStylePreset.accept(sel.key);
            }
        });

        java.util.function.BooleanSupplier validStyle = () -> {
            if (!controlShadow.validate(tabs, "控件阴影") || !popupShadow.validate(tabs, "面板阴影")) return false;
            AntDateRangeAppearance appearance = readAppearanceFromForm.get();
            if (!fontSizeField.getText().trim().isEmpty() && appearance.getControlFontSize().isEmpty()) {
                JOptionPane.showMessageDialog(tabs, "请输入正数和单位，例如 14px、0.75vw 或 1.3vh，也可留空。", "控件字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ((!labelFontSize.getText().trim().isEmpty() && appearance.getLabelFontSize().isEmpty())
                    || (!dateFontSize.getText().trim().isEmpty() && appearance.getDateFontSize().isEmpty())) {
                JOptionPane.showMessageDialog(tabs, "标签和日期字号请填正的 em 倍数，如 1.2，也可留空。", "字体大小", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            for (JTextField field : Arrays.asList(borderWidthField, borderRadiusField, popupBorderWidthField,
                    popupBorderRadiusField, popupCellRadiusField)) {
                if (!AntDateRangeAppearance.isValidBorderLength(field.getText())) {
                    JOptionPane.showMessageDialog(tabs, "请填非负的 em 倍数，如 0.125 或 0.5em，留空使用默认值。",
                            "边框宽度与圆角", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
            }
            if ((!labelMargin.getText().trim().isEmpty() && appearance.getLabelMargin().isEmpty())
                    || (!dateMargin.getText().trim().isEmpty() && appearance.getDateMargin().isEmpty())
                    || (!popupPadding.getText().trim().isEmpty() && appearance.getPopupPadding().isEmpty())
                    || (!controlPadding.getText().trim().isEmpty() && appearance.getControlPadding().isEmpty())) {
                JOptionPane.showMessageDialog(tabs, "边距请填 1 至 4 个 em 倍数，如 0 0.5。只有 margin 可用负值或 auto。", "边距", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ((!iconGap.getText().trim().isEmpty() && appearance.getIconGap().isEmpty())
                    || (!popupDateGap.getText().trim().isEmpty() && appearance.getPopupDateGap().isEmpty())
                    || (!isSingleMode && !separatorGap.getText().trim().isEmpty() && appearance.getSeparatorGap().isEmpty())
                    || (!isSingleMode && !popupPresetGap.getText().trim().isEmpty() && appearance.getPopupPresetGap().isEmpty())) {
                JOptionPane.showMessageDialog(tabs, "间距请填一个非负的 em 倍数，如 0.5，也可留空。", "间距", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (!dateWidth.getText().trim().isEmpty() && appearance.getDateWidth().isEmpty()) {
                JOptionPane.showMessageDialog(tabs, "请输入正数和单位 px、rem 或 em，或用 auto 或留空自适应。", "日期宽度", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (AntDateRangeAppearance.ICON_CUSTOM.equals(appearance.getLeftIconType()) && appearance.getLeftIconCustom().isEmpty()) {
                JOptionPane.showMessageDialog(tabs, "请上传 PNG 或 SVG 图标。", "左侧图标", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ((Integer) minFontSize.getValue() > (Integer) maxFontSize.getValue()) {
                JOptionPane.showMessageDialog(tabs, "最小字号不能大于最大字号。", "控件字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ((!popupHeaderFont.getText().trim().isEmpty() && appearance.getPopupHeaderFontSize().isEmpty())
                    || (!popupDateFont.getText().trim().isEmpty() && appearance.getPopupDateFontSize().isEmpty())
                    || (!isSingleMode && !popupPresetFont.getText().trim().isEmpty() && appearance.getPopupPresetFontSize().isEmpty())) {
                JOptionPane.showMessageDialog(tabs, "年月标题、日期和快捷栏字号请填正的 em 倍数，如 1.2，也可留空。", "面板字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (!popupFontSizeField.getText().trim().isEmpty()
                    && !appearance.getPopupFontSizeText().equalsIgnoreCase(popupFontSizeField.getText().trim())) {
                JOptionPane.showMessageDialog(tabs, "请输入 14px、0.75vw、1.3vh 或 1em 等带单位的正数，留空跟随控件。兼容 11 至 18 的整数。", "弹窗字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ((Integer) popupMinFontSize.getValue() > (Integer) popupMaxFontSize.getValue()) {
                JOptionPane.showMessageDialog(tabs, "最小字号不能大于最大字号。", "弹窗字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            return true;
        };
        savePresetBtn.addActionListener(ev -> {
            if (!validStyle.getAsBoolean()) return;
            String initialName = AntDateRangeAppearance.extractUserPresetName(activeStylePreset[0]);
            Object input = JOptionPane.showInputDialog(
                    tabs,
                    "\u8bf7\u8f93\u5165\u9884\u8bbe\u6837\u5f0f\u540d\u79f0\uff08\u5c06\u540c\u65f6\u4fdd\u5b58\u5f53\u524d\u63a7\u4ef6\u5916\u89c2\u4e0e\u5f39\u7a97\u6837\u5f0f\uff09:",
                    "\u4fdd\u5b58\u4e3a\u9884\u8bbe\u6837\u5f0f",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    null,
                    initialName
            );
            if (input == null) {
                return;
            }
            String presetName = String.valueOf(input).trim();
            if (presetName.isEmpty()) {
                JOptionPane.showMessageDialog(tabs, "\u9884\u8bbe\u540d\u79f0\u4e0d\u80fd\u4e3a\u7a7a\u3002", "\u63d0\u793a", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (CustomStylePresetStore.exists(presetName)) {
                int overwrite = JOptionPane.showConfirmDialog(
                        tabs,
                        "\u9884\u8bbe\u300c" + presetName + "\u300d\u5df2\u5b58\u5728\uff0c\u662f\u5426\u8986\u76d6\u66f4\u65b0\uff1f",
                        "\u786e\u8ba4\u8986\u76d6",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            AntDateRangeAppearance snapshot = readAppearanceFromForm.get();
            snapshot.setPresetLabelPosition(labelPosition.getSelectedIndex() == 1
                    ? AntDateRangeWidget.LABEL_POSITION_INSIDE : AntDateRangeWidget.LABEL_POSITION_OUTSIDE);
            if (CustomStylePresetStore.savePreset(presetName, snapshot)) {
                activeStylePreset[0] = AntDateRangeAppearance.toUserPresetKey(presetName);
                reloadPresetCombo.accept(activeStylePreset[0]);
                JOptionPane.showMessageDialog(
                        tabs,
                        "\u5df2\u4fdd\u5b58\u9884\u8bbe\u300c" + presetName + "\u300d\uff0c\u53ef\u5728\u9884\u8bbe\u4e0b\u62c9\u6846\u53ca\u53f3\u4fa7\u5c5e\u6027\u680f\u4e2d\u968f\u65f6\u590d\u7528\u3002",
                        "\u4fdd\u5b58\u6210\u529f",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(tabs, "\u4fdd\u5b58\u9884\u8bbe\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u672c\u5730\u76ee\u5f55\u5199\u5165\u6743\u9650\u3002", "\u9519\u8bef", JOptionPane.ERROR_MESSAGE);
            }
        });

        deletePresetBtn.addActionListener(ev -> {
            PresetChoice sel = (PresetChoice) stylePresetCombo.getSelectedItem();
            if (sel == null || !AntDateRangeAppearance.isUserPresetKey(sel.key)) {
                return;
            }
            String presetName = AntDateRangeAppearance.extractUserPresetName(sel.key);
            int confirm = JOptionPane.showConfirmDialog(
                    tabs,
                    "\u786e\u5b9a\u5220\u9664\u81ea\u5b9a\u4e49\u9884\u8bbe\u300c" + presetName + "\u300d\uff1f\uff08\u4e0d\u4f1a\u5f71\u54cd\u5df2\u4fdd\u5b58\u7684\u6a21\u677f\uff09",
                    "\u5220\u9664\u9884\u8bbe",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION && CustomStylePresetStore.deletePreset(presetName)) {
                activeStylePreset[0] = AntDateRangeAppearance.PRESET_CUSTOM;
                reloadPresetCombo.accept(activeStylePreset[0]);
            }
        });

        resetAllStyleBtn.addActionListener(ev -> applyFullStylePreset.accept(AntDateRangeAppearance.PRESET_DEFAULT));

        // Popup-only quick theme buttons (Dark Big Screen / Tech Blue)
        JPanel popupQuickBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        popupQuickBar.add(new JLabel("\u5f39\u7a97\u5feb\u6377\u914d\u8272:"));
        JButton lightPopupBtn = new JButton("\u9ed8\u8ba4\u4eae\u8272");
        JButton darkPopupBtn = new JButton("\u6df1\u8272\u5927\u5c4f");
        JButton techBluePopupBtn = new JButton("\u79d1\u6280\u84dd\u8c03");
        lightPopupBtn.addActionListener(ev -> applyPopupColors.accept(new AntDateRangeAppearance()));
        darkPopupBtn.addActionListener(ev -> {
            AntDateRangeAppearance dark = new AntDateRangeAppearance();
            dark.setPopupBgColor("#141B2D");
            dark.setPopupBorderColor("#2B3B59");
            dark.setPopupHeaderBgColor("#101727");
            dark.setPopupHeaderTextColor("#E6ECF8");
            dark.setPopupTextColor("#D8E2F3");
            dark.setPopupMutedTextColor("#7E8FA9");
            dark.setPopupDividerColor("#25344E");
            dark.setPopupSelectedBgColor("#1677FF");
            dark.setPopupSelectedTextColor("#FFFFFF");
            dark.setPopupInRangeBgColor("#1D3557");
            dark.setPopupHoverBgColor("#1E2C45");
            dark.setPopupTodayBorderColor("#4096FF");
            dark.setPopupPresetBgColor("#101727");
            dark.setPopupPresetTextColor("#C7D4EA");
            dark.setPopupPresetActiveBgColor("#1D3557");
            dark.setPopupPresetActiveTextColor("#69B1FF");
            applyPopupColors.accept(dark);
        });
        techBluePopupBtn.addActionListener(ev -> {
            AntDateRangeAppearance blue = new AntDateRangeAppearance();
            blue.setPopupBgColor("#F8FBFF");
            blue.setPopupBorderColor("#B5D4FF");
            blue.setPopupHeaderBgColor("#EEF5FF");
            blue.setPopupHeaderTextColor("#0F2C59");
            blue.setPopupTextColor("#1D3557");
            blue.setPopupMutedTextColor("#7C94B3");
            blue.setPopupDividerColor("#D6E6FF");
            blue.setPopupSelectedBgColor("#0958D9");
            blue.setPopupSelectedTextColor("#FFFFFF");
            blue.setPopupInRangeBgColor("#D6E8FF");
            blue.setPopupHoverBgColor("#EBF3FF");
            blue.setPopupTodayBorderColor("#0958D9");
            blue.setPopupPresetBgColor("#F0F6FF");
            blue.setPopupPresetTextColor("#1D3557");
            blue.setPopupPresetActiveBgColor("#D6E8FF");
            blue.setPopupPresetActiveTextColor("#0958D9");
            applyPopupColors.accept(blue);
        });
        popupQuickBar.add(lightPopupBtn);
        popupQuickBar.add(darkPopupBtn);
        popupQuickBar.add(techBluePopupBtn);
        popupPreviewSection.add(popupQuickBar, BorderLayout.NORTH);
        popupPreviewSection.add(livePopupPreview, BorderLayout.CENTER);

        // Wire live updates to all control & popup fields
        borderStyleCombo.addActionListener(ev -> refreshLivePreview.run());
        attachDocumentListener(borderWidthField, refreshLivePreview);
        attachDocumentListener(borderRadiusField, refreshLivePreview);
        controlBg.transparent.addActionListener(ev -> refreshLivePreview.run());
        fontWeightCombo.addActionListener(ev -> refreshLivePreview.run());
        Runnable refreshBaseFont = () -> {
            refreshControlPreviewSilent.run();
            refreshPopupPreviewSilent.run();
        };
        attachDocumentListener(fontSizeField, refreshBaseFont);
        minFontSize.addChangeListener(ev -> refreshBaseFont.run());
        maxFontSize.addChangeListener(ev -> refreshBaseFont.run());
        leftIconTypeCombo.addActionListener(ev -> refreshLivePreview.run());
        iconTypeCombo.addActionListener(ev -> refreshLivePreview.run());
        valueTypeCombo.addActionListener(ev -> refreshControlPreviewSilent.run());
        labelPosition.addActionListener(ev -> refreshLivePreview.run());
        labelBold.addActionListener(ev -> refreshLivePreview.run());
        for (JTextField field : Arrays.asList(iconGap, separatorGap, labelFontSize, labelMargin, controlPadding, dateColor, dateFontSize, dateWidth, dateMargin)) {
            attachDocumentListener(field, refreshLivePreview);
        }
        upload.addActionListener(ev -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("PNG / SVG", "png", "svg"));
            if (chooser.showOpenDialog(tabs) != JFileChooser.APPROVE_OPTION) return;
            try {
                leftIconCustom[0] = UploadedIcon.read(chooser.getSelectedFile());
                leftIconTypeCombo.setSelectedIndex(indexOf(LEFT_ICON_TYPES, AntDateRangeAppearance.ICON_CUSTOM));
                refreshLivePreview.run();
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(tabs, ex.getMessage(), "无法上传图标", JOptionPane.WARNING_MESSAGE);
            }
        });
        stateNormalBtn.addActionListener(ev -> refreshControlPreviewSilent.run());
        stateHoverBtn.addActionListener(ev -> refreshControlPreviewSilent.run());
        stateFocusBtn.addActionListener(ev -> refreshControlPreviewSilent.run());
        enablePresetsCheck.addActionListener(ev -> refreshPopupPreviewSilent.run());

        attachDocumentListener(borderColorField, refreshLivePreview);
        attachDocumentListener(hoverBorderColorField, refreshLivePreview);
        attachDocumentListener(focusBorderColorField, refreshLivePreview);
        attachDocumentListener(controlBg.field, refreshLivePreview);
        attachDocumentListener(textColorField, refreshLivePreview);
        attachDocumentListener(labelColorField, refreshLivePreview);
        attachDocumentListener(leftIconColorField, refreshLivePreview);
        attachDocumentListener(iconColorField, refreshLivePreview);
        attachDocumentListener(iconCustomField, refreshLivePreview);
        attachDocumentListener(sepTextField, refreshLivePreview);
        attachDocumentListener(sepColorField, refreshLivePreview);
        attachDocumentListener(labelNameField, refreshControlPreviewSilent);

        attachDocumentListener(popupBorderWidthField, refreshPopupPreview);
        attachDocumentListener(popupBorderRadiusField, refreshPopupPreview);
        controlShadow.onChange(refreshLivePreview);
        popupShadow.onChange(refreshPopupPreview);
        popupBorderStyle.addActionListener(ev -> refreshPopupPreview.run());
        popupHeaderBold.addActionListener(ev -> refreshPopupPreview.run());
        popupPresetBold.addActionListener(ev -> refreshPopupPreview.run());
        attachDocumentListener(popupFontSizeField, refreshPopupPreviewSilent);
        popupMinFontSize.addChangeListener(ev -> refreshPopupPreviewSilent.run());
        popupMaxFontSize.addChangeListener(ev -> refreshPopupPreviewSilent.run());
        attachDocumentListener(popupCellRadiusField, refreshPopupPreview);
        popupPresetWidthSpinner.addChangeListener(ev -> refreshPopupPreview.run());
        for (BackgroundField bg : Arrays.asList(popupBg, popupHeaderBg, popupAvailableBg, popupPresetBg)) {
            bg.transparent.addActionListener(ev -> refreshPopupPreview.run());
            attachDocumentListener(bg.field, refreshPopupPreview);
        }
        popupAvailableBoldCombo.addActionListener(ev -> refreshPopupPreview.run());

        for (JTextField field : Arrays.asList(popupDateGap, popupPresetGap, popupPadding, popupHeaderFont, popupDateFont, popupPresetFont,
                popupAvailableTextField, popupDisabledTextField, popupBorderColorField, popupHeaderTextField,
                popupTextField, popupMutedTextField, popupDividerField, popupSelectedBgField, popupSelectedTextField,
                popupInRangeBgField, popupHoverBgField, popupTodayBorderField, popupPresetTextField,
                popupPresetActiveBgField, popupPresetActiveTextField)) {
            attachDocumentListener(field, refreshPopupPreview);
        }

        // Initial populate of preset combo & both previews without flagging as custom
        reloadPresetCombo.accept(activeStylePreset[0]);
        refreshControlPreviewSilent.run();
        refreshPopupPreviewSilent.run();

        JPanel presetBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        presetBar.setBorder(BorderFactory.createTitledBorder("\u9884\u8bbe\u6837\u5f0f\uff08\u540c\u6b65\u63a7\u4ef6\u4e0e\u5f39\u7a97\uff09"));
        presetBar.add(new JLabel("\u9009\u62e9\u9884\u8bbe:"));
        presetBar.add(stylePresetCombo);
        presetBar.add(savePresetBtn);
        presetBar.add(deletePresetBtn);
        presetBar.add(resetAllStyleBtn);

        // Pin control preview at top; only the settings sections below scroll
        JPanel controlSettingsBody = new JPanel();
        controlSettingsBody.setLayout(new BoxLayout(controlSettingsBody, BoxLayout.Y_AXIS));
        for (JPanel section : Arrays.asList(fontPanel, labelPanel, borderPanel, bgPanel, dateTextPanel, iconPanel)) {
            controlSettingsBody.add(section);
            controlSettingsBody.add(Box.createVerticalStrut(6));
        }

        JPanel controlCard = new JPanel(new BorderLayout(0, 6));
        controlCard.add(controlPreviewSection, BorderLayout.NORTH);
        controlCard.add(wrapScroll(controlSettingsBody), BorderLayout.CENTER);

        // Pin popup preview at top; only the popup settings sections below scroll
        JPanel popupSettingsBody = new JPanel();
        popupSettingsBody.setLayout(new BoxLayout(popupSettingsBody, BoxLayout.Y_AXIS));
        for (JPanel section : Arrays.asList(popupFontSec, popupBorderSec, popupBgSec, popupHeaderSec,
                popupDateStateSec, popupSelSec, popupPresetSec)) {
            if (isSingleMode && section == popupPresetSec) continue;
            popupSettingsBody.add(section);
            popupSettingsBody.add(Box.createVerticalStrut(6));
        }

        JPanel popupCard = new JPanel(new BorderLayout(0, 6));
        popupCard.add(popupPreviewSection, BorderLayout.NORTH);
        popupCard.add(wrapScroll(popupSettingsBody), BorderLayout.CENTER);

        JPanel controlTab = new JPanel(new BorderLayout(0, 6));
        JPanel popupTab = new JPanel(new BorderLayout(0, 6));
        controlTab.add(controlCard, BorderLayout.CENTER);
        popupTab.add(popupCard, BorderLayout.CENTER);
        addMainTabs(tabs, dateTab, paramTab, presetTab, controlTab, popupTab, presetBar, isSingleMode);

        JOptionPane optionPane = new JOptionPane(
                tabs,
                JOptionPane.PLAIN_MESSAGE,
                JOptionPane.OK_CANCEL_OPTION
        );
        String dialogTitleKey = isSingleMode
                ? "AntDateRange_DialogTitle_Single"
                : "AntDateRange_DialogTitle_Range";
        JDialog dialog = optionPane.createDialog(triggerButton, Toolkit.i18nText(dialogTitleKey));
        dialog.setResizable(true);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(620, 540));
        dialog.setLocationRelativeTo(triggerButton);
        do {
            optionPane.setValue(JOptionPane.UNINITIALIZED_VALUE);
            dialog.setVisible(true);
        } while (Integer.valueOf(JOptionPane.OK_OPTION).equals(optionPane.getValue()) && !validStyle.getAsBoolean());
        dialog.dispose();

        Object selectedOption = optionPane.getValue();
        int res = (selectedOption instanceof Integer) ? ((Integer) selectedOption).intValue() : JOptionPane.CLOSED_OPTION;

        if (res == JOptionPane.OK_OPTION) {
            AntDateRangeConfig next = draft.clone();
            next.setLabelName(labelNameField.getText());
            next.setLabelPosition(labelPosition.getSelectedIndex() == 1
                    ? AntDateRangeWidget.LABEL_POSITION_INSIDE
                    : AntDateRangeWidget.LABEL_POSITION_OUTSIDE);
            next.setAllowBlank(allowBlankCheck.isSelected());
            next.setAllowClear(allowClearCheck.isSelected());
            next.setFitContainer(fitContainerCheck.isSelected());
            next.setErrorMessage(errorMsgField.getText());
            next.setStartPlaceholder(startPhField.getText());
            next.setEndPlaceholder(endPhField.getText());

            next.setSelectionMode(draft.getSelectionMode());
            int vtIdx = Math.max(0, valueTypeCombo.getSelectedIndex());
            next.setValueTypeMode(VALUE_TYPES[vtIdx]);
            next.setTimeFormat(getEditableComboText(timeFormatCombo, "HH:mm:ss"));
            next.setFormatText(getEditableComboText(formatCombo, "YYYY-MM-DD"));

            next.setDefaultStartDate(defaultStartPane.update());
            next.setDefaultEndDate(defaultEndPane.update());
            int qIdx = Math.max(0, quickRangeCombo.getSelectedIndex());
            next.setDefaultQuickRange(QUICK_RANGES[qIdx][0]);
            next.setMinDate(minDatePane.update());
            Object maxDate = maxDatePane.update();
            // The Designer's date picker supplies a day, even in datetime mode.
            if (maxDate instanceof java.util.Date && AntDateRangeWidget.VALUE_TYPE_DATETIME.equals(next.getValueTypeMode())) {
                maxDate = new java.sql.Date(((java.util.Date) maxDate).getTime());
            }
            next.setMaxDate(maxDate);
            next.setAllowedDates(allowedDatesPane.update());
            next.setAllowedDatesFilterByDisplayYear(allowedDatesFilterByYearCheck.isSelected());

            int pmIdx = Math.max(0, paramModeCombo.getSelectedIndex());
            next.setParamMode(PARAM_MODES[pmIdx]);
            next.setStartParamName(startParamField.getText());
            next.setEndParamName(endParamField.getText());
            next.setSeparator(sepField.getText());
            next.setAutoQuery(autoQueryCheck.isSelected());

            next.setEnablePresets(enablePresetsCheck.isSelected());
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, JCheckBox> entry : presetBoxes.entrySet()) {
                if (entry.getValue().isSelected()) {
                    if (sb.length() > 0) sb.append(',');
                    sb.append(entry.getKey());
                }
            }
            next.setEnabledPresets(sb.toString());

            if (isSingleMode) {
                preserveSingleModeConfigValues(next, draft);
            }

            next.setAppearanceConfig(readAppearanceFromForm.get());

            this.currentValue = next;
            updateTriggerText();
            firePropertyChanged();
        }
    }

    /**
     * Adds the main tabs shared by both selection modes. The quick-preset tab is only
     * available in dual-date range mode.
     */
    static void addMainTabs(
            JTabbedPane tabs,
            JPanel dateTab,
            JPanel paramTab,
            JPanel presetTab,
            JPanel controlTab,
            JPanel popupTab,
            JPanel presetBar,
            boolean singleMode
    ) {
        tabs.addTab("\u65e5\u671f\u4e0e\u57fa\u7840", wrapScroll(dateTab));
        tabs.addTab("\u53c2\u6570\u4e0e\u8054\u52a8", wrapScroll(paramTab));
        if (!singleMode) {
            tabs.addTab("\u5feb\u6377\u65e5\u671f", wrapScroll(presetTab));
        }
        controlTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        popupTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tabs.addTab("控件样式", controlTab);
        tabs.addTab("控件面板样式", popupTab);
        controlTab.add(presetBar, BorderLayout.NORTH);
        tabs.addChangeListener(ev -> {
            Component selected = tabs.getSelectedComponent();
            if ((selected == controlTab || selected == popupTab) && presetBar.getParent() != selected) {
                JPanel target = (JPanel) selected;
                target.add(presetBar, BorderLayout.NORTH);
                target.revalidate();
                target.repaint();
            }
        });
    }

    /**
     * In single-date mode the editor hides range-only fields; saving must retain their
     * original values from the current draft so switching back to range mode loses nothing.
     */
    static void preserveSingleModeConfigValues(AntDateRangeConfig next, AntDateRangeConfig draft) {
        if (next == null || draft == null) {
            return;
        }
        next.setSelectionMode(draft.getSelectionMode());
        next.setEndPlaceholder(draft.getEndPlaceholder());
        next.setDefaultEndDate(draft.getDefaultEndDate());
        next.setDefaultQuickRange(draft.getDefaultQuickRange());
        next.setParamMode(draft.getParamMode());
        next.setStartParamName(draft.getStartParamName());
        next.setEndParamName(draft.getEndParamName());
        next.setSeparator(draft.getSeparator());
        next.setEnablePresets(draft.isEnablePresets());
        next.setEnabledPresets(draft.getEnabledPresets());
    }

    /**
     * Retains hidden range-only popup appearance fields when saving in single-date mode.
     */
    static void preserveSingleModeAppearanceValues(
            AntDateRangeAppearance target,
            AntDateRangeAppearance source
    ) {
        if (target == null || source == null) {
            return;
        }
        target.setSeparatorGap(source.getSeparatorGap());
        target.setPopupPresetGap(source.getPopupPresetGap());
        target.setSeparatorText(source.getSeparatorText());
        target.setSeparatorColor(source.getSeparatorColor());
        target.setPopupInRangeBgColor(source.getPopupInRangeBgColor());
        target.setPopupPresetFontSize(source.getPopupPresetFontSize());
        target.setPopupPresetBold(source.isPopupPresetBold());
        target.setPopupPresetBgColor(source.getPopupPresetBgColor());
        target.setPopupPresetTextColor(source.getPopupPresetTextColor());
        target.setPopupPresetActiveBgColor(source.getPopupPresetActiveBgColor());
        target.setPopupPresetActiveTextColor(source.getPopupPresetActiveTextColor());
        target.setPopupPresetWidth(source.getPopupPresetWidth());
    }

    private static final class PresetChoice {
        final String key;
        final String label;

        PresetChoice(String key, String label) {
            this.key = key;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static String getEditableComboText(JComboBox<String> combo, String fallback) {
        Object editorVal = combo.isEditable() ? combo.getEditor().getItem() : combo.getSelectedItem();
        if (editorVal == null) {
            editorVal = combo.getSelectedItem();
        }
        String text = editorVal == null ? "" : String.valueOf(editorVal).trim();
        return text.isEmpty() ? fallback : text;
    }

    private static ValueEditorPane createDateTimeFormulaEditorPane() {
        TextEditor textEditor = new TextEditor();
        textEditor.setName("\u6587\u672c/\u65f6\u95f4");
        Editor<?>[] editors = new Editor<?>[]{
                new NoneEditor(null, Toolkit.i18nText("Fine-Design_Basic_None")),
                new DateEditor(true, Toolkit.i18nText("Fine-Design_Basic_Date")),
                textEditor,
                new FormulaEditor(Toolkit.i18nText("Fine-Design_Basic_Parameter_Formula"))
        };
        return ValueEditorPaneFactory.createValueEditorPane(editors);
    }

    private static ValueEditorPane createAllowedDatesEditorPane() {
        TextEditor textEditor = new TextEditor();
        textEditor.setName("\u65e5\u671f\u5217\u8868");
        Editor<?>[] editors = new Editor<?>[]{
                new NoneEditor(null, Toolkit.i18nText("Fine-Design_Basic_None")),
                new FormulaEditor(Toolkit.i18nText("Fine-Design_Basic_Parameter_Formula")),
                textEditor
        };
        return ValueEditorPaneFactory.createValueEditorPane(editors);
    }

    private static void attachDocumentListener(JTextField field, Runnable callback) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                callback.run();
            }
        });
    }

    /**
     * Real-time interactive style preview canvas rendered at the top of the Appearance tab.
     * Supports normal, hover (including real mouse hover), focus ring, and transparent checkerboard backdrop.
     */
    private static class LiveStylePreviewPanel extends JPanel {
        private AntDateRangeAppearance app = new AntDateRangeAppearance();
        private String labelName = "";
        private String labelPosition = AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
        private String selectionMode = AntDateRangeWidget.SELECTION_MODE_RANGE;
        private String valueType = AntDateRangeWidget.VALUE_TYPE_DATE;
        private int stateMode = 0; // 0=normal, 1=hover, 2=focus
        private boolean mouseHovered = false;
        private final ControlPreview preview = new ControlPreview();

        LiveStylePreviewPanel() {
            setPreferredSize(new Dimension(620, 68));
            setMinimumSize(new Dimension(360, 64));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            setOpaque(true);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    mouseHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mouseHovered = false;
                    repaint();
                }
            });
        }

        void updatePreview(
                AntDateRangeAppearance nextApp,
                String label,
                String labelPos,
                String selMode,
                String valType,
                int state
        ) {
            this.app = nextApp == null ? new AntDateRangeAppearance() : nextApp.clone();
            this.labelName = label == null ? "" : label.trim();
            this.labelPosition = AntDateRangeWidget.LABEL_POSITION_INSIDE.equalsIgnoreCase(labelPos)
                    ? AntDateRangeWidget.LABEL_POSITION_INSIDE
                    : AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
            this.selectionMode = selMode == null ? AntDateRangeWidget.SELECTION_MODE_RANGE : selMode;
            this.valueType = valType == null ? AntDateRangeWidget.VALUE_TYPE_DATE : valType;
            this.stateMode = state;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int pw = getWidth();
                int ph = getHeight();

                int tile = 8;
                Color parsedText = parseHexColor(app.getTextColor(), new Color(0x26, 0x26, 0x26));
                boolean darkBackdrop = "transparent".equalsIgnoreCase(app.getBackgroundColor())
                        && (0.299 * parsedText.getRed() + 0.587 * parsedText.getGreen() + 0.114 * parsedText.getBlue()) > 180;
                Color c1 = darkBackdrop ? new Color(0x16, 0x36, 0x6B) : new Color(0xF7, 0xF8, 0xFA);
                Color c2 = darkBackdrop ? new Color(0x1E, 0x43, 0x80) : new Color(0xEB, 0xEE, 0xF5);
                for (int y = 0; y < ph; y += tile) {
                    for (int x = 0; x < pw; x += tile) {
                        g2.setColor(((x / tile + y / tile) % 2 == 0) ? c1 : c2);
                        g2.fillRect(x, y, tile, tile);
                    }
                }

                boolean isSingle = AntDateRangeWidget.SELECTION_MODE_SINGLE.equals(selectionMode);
                boolean isTimeOnly = AntDateRangeWidget.VALUE_TYPE_TIME.equals(valueType);
                boolean isDateTime = AntDateRangeWidget.VALUE_TYPE_DATETIME.equals(valueType);
                String sampleStart;
                String sampleEnd;
                if (isTimeOnly) {
                    sampleStart = "09:00:00";
                    sampleEnd = "18:00:00";
                } else if (isDateTime) {
                    sampleStart = "2026-01-01 00:00:00";
                    sampleEnd = "2026-01-31 23:59:59";
                } else {
                    sampleStart = "2026-12-01";
                    sampleEnd = "2026-12-30";
                }

                int size = app.getPreviewFontSize(14);
                int labelWidth = g2.getFontMetrics(new Font(Font.SANS_SERIF, Font.PLAIN, app.getPreviewLabelSize(size)))
                        .stringWidth(labelName);
                int width = Math.min(pw - 24, (isSingle ? 220 : 340) + (isDateTime ? 100 : 0) + labelWidth);
                int height = Math.min(ph - 10, Math.max(34, Math.max(app.getPreviewDateSize(size), app.getPreviewLabelSize(size)) + 10));
                g2.translate((pw - width) / 2, (ph - height) / 2);
                preview.paint(g2, app, width, height, size, labelName, labelPosition,
                        sampleStart, isSingle ? null : sampleEnd, false, false, isTimeOnly, true,
                        stateMode == 2 ? 2 : (stateMode == 1 || mouseHovered ? 1 : 0));
            } finally {
                g2.dispose();
            }
        }
    }

    /**
     * Real-time interactive popup calendar preview rendered at the top of the Popup Style tab.
     */
    private static class LivePopupPreviewPanel extends JPanel {
        private AntDateRangeAppearance app = new AntDateRangeAppearance();
        private boolean showPresets = true;
        private String selectionMode = AntDateRangeWidget.SELECTION_MODE_RANGE;

        LivePopupPreviewPanel() {
            setPreferredSize(new Dimension(620, 184));
            setMinimumSize(new Dimension(360, 170));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            setOpaque(true);
        }

        void updatePreview(AntDateRangeAppearance nextApp, boolean presets, String selMode) {
            this.app = nextApp == null ? new AntDateRangeAppearance() : nextApp.clone();
            this.showPresets = presets;
            this.selectionMode = selMode == null ? AntDateRangeWidget.SELECTION_MODE_RANGE : selMode;
            repaint();
        }

        private Font previewFont(String size, boolean bold) {
            int px = Math.max(8, Math.min(17, Math.round(app.previewPopupSize(size) * 0.85f)));
            return new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, px);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int pw = getWidth();
                int ph = getHeight();

                int tile = 8;
                Color c1 = new Color(0xF4, 0xF6, 0xFA);
                Color c2 = new Color(0xE8, 0xEC, 0xF4);
                for (int y = 0; y < ph; y += tile) {
                    for (int x = 0; x < pw; x += tile) {
                        g2.setColor(((x / tile + y / tile) % 2 == 0) ? c1 : c2);
                        g2.fillRect(x, y, tile, tile);
                    }
                }

                boolean isRange = !AntDateRangeWidget.SELECTION_MODE_SINGLE.equals(selectionMode);
                boolean renderPresets = showPresets && isRange;
                int presetW = renderPresets ? Math.max(66, Math.min(104, (int) (app.getPopupPresetWidth() * 0.72))) : 0;
                int boxW = presetW + 216;
                Font baseFont = previewFont("", false);
                Font dateFont = previewFont(app.getPopupDateFontSize(), false);
                Font presetFont = previewFont(app.getPopupPresetFontSize(), app.isPopupPresetBold());
                int dateGap = Math.min(80, ControlPreview.gap(app.getPopupDateGap(), dateFont.getSize(), 8));
                int presetGap = Math.min(80, ControlPreview.gap(app.getPopupPresetGap(), presetFont.getSize(), 2));
                int cellH = Math.max(18, Math.round(dateFont.getSize() * 1.72f));
                int boxH = Math.max(156, 54 + 4 * cellH + 3 * dateGap);
                if (renderPresets) boxH = Math.max(boxH, 108 + 3 * presetGap);
                Insets padding = ControlPreview.spacing(app.getPopupPadding(), baseFont.getSize(), boxW, new Insets(0, 0, 0, 0));
                int rx = Math.max(0, Math.min(100, padding.left));
                int ry = Math.max(0, Math.min(100, padding.top));
                int outerW = boxW + rx + Math.max(0, Math.min(100, padding.right));
                int outerH = boxH + ry + Math.max(0, Math.min(100, padding.bottom));
                double scale = Math.min(1, Math.min((pw - 24.0) / outerW, (ph - 18.0) / outerH));
                if (scale <= 0) return;
                g2.translate((pw - outerW * scale) / 2, (ph - outerH * scale) / 2);
                g2.scale(scale, scale);
                int arc = AntDateRangeAppearance.borderPixels(app.getPopupBorderRadiusText(), baseFont.getSize()) * 2;
                int borderWidth = AntDateRangeAppearance.borderPixels(app.getPopupBorderWidthText(), baseFont.getSize());
                Shape outline = new java.awt.geom.RoundRectangle2D.Float(0, 0, outerW, outerH, arc, arc);
                Shape oldClip = g2.getClip();

                ControlPreview.drawShadow(g2, app.getPopupShadowConfig(), 0, 0, outerW, outerH, arc, baseFont.getSize(), false);

                Color bg = parseHexColor(app.getPopupBgColor(), Color.WHITE);
                Color border = parseHexColor(app.getPopupBorderColor(), new Color(0xF0, 0xF0, 0xF0));
                Color divider = parseHexColor(app.getPopupDividerColor(), new Color(0xF0, 0xF0, 0xF0));
                Color bodyText = parseHexColor(app.getPopupTextColor(), new Color(0x26, 0x26, 0x26));
                Color headerText = parseHexColor(app.getPopupHeaderTextColor(), bodyText);
                Color mutedText = parseHexColor(app.getPopupMutedTextColor(), new Color(0x8C, 0x8C, 0x8C));
                String availableTextRaw = app.getPopupAvailableTextColor();
                Color availableText = availableTextRaw == null || availableTextRaw.trim().isEmpty()
                        ? bodyText : parseHexColor(availableTextRaw, bodyText);
                String availableBgRaw = app.getPopupAvailableBgColor();
                Color availableBg = null;
                if (availableBgRaw != null && !availableBgRaw.trim().isEmpty()
                        && !"transparent".equalsIgnoreCase(availableBgRaw.trim())) {
                    availableBg = parseHexColor(availableBgRaw, null);
                }
                String disabledTextRaw = app.getPopupDisabledTextColor();
                boolean hasCustomDisabledText = disabledTextRaw != null && !disabledTextRaw.trim().isEmpty();
                Color disabledBase = hasCustomDisabledText
                        ? parseHexColor(disabledTextRaw, mutedText) : mutedText;
                int disabledAlpha = hasCustomDisabledText ? 255 : Math.round(0.42f * 255f);
                Color disabledText = new Color(
                        disabledBase.getRed(), disabledBase.getGreen(), disabledBase.getBlue(), disabledAlpha);
                boolean boldAvailable;
                if (AntDateRangeAppearance.AVAILABLE_BOLD_ON.equalsIgnoreCase(app.getPopupAvailableBold())) {
                    boldAvailable = true;
                } else if (AntDateRangeAppearance.AVAILABLE_BOLD_OFF.equalsIgnoreCase(app.getPopupAvailableBold())) {
                    boldAvailable = false;
                } else {
                    boldAvailable = AntDateRangeAppearance.PRESET_QUANFENG_GAOGUAN.equalsIgnoreCase(app.getStylePreset());
                }
                Color selBg = parseHexColor(app.getPopupSelectedBgColor(), new Color(0x16, 0x77, 0xFF));
                Color selText = parseHexColor(app.getPopupSelectedTextColor(), Color.WHITE);
                Color inRangeBg = parseHexColor(app.getPopupInRangeBgColor(), new Color(0xE6, 0xF4, 0xFF));
                Color hoverBg = parseHexColor(app.getPopupHoverBgColor(), new Color(0xF5, 0xF5, 0xF5));
                Color todayBorder = parseHexColor(app.getPopupTodayBorderColor(), new Color(0x16, 0x77, 0xFF));
                Color presetBg = parseHexColor(app.getPopupPresetBgColor(), Color.WHITE);
                Color presetText = parseHexColor(app.getPopupPresetTextColor(), bodyText);
                Color presetActiveBg = parseHexColor(app.getPopupPresetActiveBgColor(), new Color(0xE6, 0xF4, 0xFF));
                Color presetActiveText = parseHexColor(app.getPopupPresetActiveTextColor(), new Color(0x16, 0x77, 0xFF));

                g2.clip(outline);
                if (!"transparent".equalsIgnoreCase(app.getPopupBgColor())) {
                    g2.setColor(bg);
                    g2.fill(outline);
                }

                ControlPreview.drawShadow(g2, app.getPopupShadowConfig(), 0, 0, outerW, outerH, arc, baseFont.getSize(), true);
                Font boldFont = dateFont.deriveFont(Font.BOLD);

                // Left presets sidebar
                if (renderPresets) {
                    if (!"transparent".equalsIgnoreCase(app.getPopupPresetBgColor())) {
                        g2.setColor(presetBg);
                        g2.fillRect(rx, ry, presetW, boxH);
                    }
                    g2.setColor(divider);
                    g2.drawLine(rx + presetW, ry, rx + presetW, ry + boxH);

                    String[] items = new String[]{"\u4eca\u5929", "\u6700\u8fd17\u5929", "\u672c\u6708", "\u4e0a\u6708"};
                    g2.setFont(presetFont);
                    FontMetrics pfm = g2.getFontMetrics();
                    int itemArc = AntDateRangeAppearance.borderPixels(app.getPopupCellRadiusText(), presetFont.getSize()) * 2;
                    for (int i = 0; i < items.length; i++) {
                        int iy = ry + 10 + i * (22 + presetGap);
                        boolean active = (i == 1);
                        if (active) {
                            g2.setColor(presetActiveBg);
                            g2.fillRoundRect(rx + 6, iy, presetW - 12, 22, itemArc, itemArc);
                            g2.setColor(presetActiveText);
                        } else {
                            g2.setColor(presetText);
                        }
                        int ty = iy + (22 + pfm.getAscent() - pfm.getDescent()) / 2;
                        g2.drawString(items[i], rx + 12, ty);
                    }
                }

                // Calendar area
                int cx = rx + presetW;
                int cw = boxW - presetW;
                int headerH = 28;
                if (!"transparent".equalsIgnoreCase(app.getPopupHeaderBgColor())) {
                    g2.setColor(parseHexColor(app.getPopupHeaderBgColor(), bg));
                    g2.fillRect(cx, ry, cw, headerH);
                }
                g2.setColor(divider);
                g2.drawLine(cx, ry + headerH, cx + cw, ry + headerH);

                // Header controls & month title
                g2.setFont(previewFont(app.getPopupHeaderFontSize(), app.isPopupHeaderBold()));
                FontMetrics hfm = g2.getFontMetrics();
                int hBaseline = ry + (headerH + hfm.getAscent() - hfm.getDescent()) / 2;
                g2.setColor(mutedText);
                g2.drawString("\u00ab  \u2039", cx + 10, hBaseline);
                String navRight = "\u203a  \u00bb";
                g2.drawString(navRight, cx + cw - hfm.stringWidth(navRight) - 10, hBaseline);
                g2.setColor(headerText);
                String title = "2026\u5e74 12\u6708";
                g2.drawString(title, cx + (cw - hfm.stringWidth(title)) / 2, hBaseline);

                // Weekdays + sample 4 rows of dates
                String[] weeks = new String[]{"\u4e00", "\u4e8c", "\u4e09", "\u56db", "\u4e94", "\u516d", "\u65e5"};
                int padX = 10;
                int gridW = cw - padX * 2;
                int cellW = gridW / 7;
                int cellArc = Math.min(AntDateRangeAppearance.borderPixels(app.getPopupCellRadiusText(), dateFont.getSize()) * 2, cellH);

                g2.setFont(baseFont);
                FontMetrics fm = g2.getFontMetrics();
                int weekY = ry + headerH + 16;
                g2.setColor(mutedText);
                for (int col = 0; col < 7; col++) {
                    int tx = cx + padX + col * cellW + (cellW - fm.stringWidth(weeks[col])) / 2;
                    g2.drawString(weeks[col], tx, weekY);
                }

                // Sample days: row0=[30(muted), 1..6], row1=[7..13] (range 9..12 or single 10), row2=[14..20] (hover 16, today 18)
                int[][] days = new int[][]{
                        {30, 1, 2, 3, 4, 5, 6},
                        {7, 8, 9, 10, 11, 12, 13},
                        {14, 15, 16, 17, 18, 19, 20},
                        {21, 22, 23, 24, 25, 26, 27}
                };
                int gridTop = ry + headerH + 22;
                for (int r = 0; r < 4; r++) {
                    int cy = gridTop + r * (cellH + dateGap);
                    if (cy + cellH > ry + boxH - 2) break;
                    for (int col = 0; col < 7; col++) {
                        int d = days[r][col];
                        int dx = cx + padX + col * cellW;
                        boolean isMuted = (r == 0 && col == 0);
                        boolean isDisabled = (r == 2 && (col == 0 || col == 1)) || (r == 3 && col == 5);
                        boolean isSelected = isRange ? (r == 1 && (col == 2 || col == 5)) : (r == 1 && col == 3);
                        boolean isInRange = isRange && r == 1 && col > 2 && col < 5;
                        boolean isHover = (r == 2 && col == 2);
                        boolean isToday = (r == 2 && col == 4);

                        if (isRange && r == 1 && col >= 2 && col <= 5) {
                            g2.setColor(inRangeBg);
                            int bx = (col == 2) ? dx + cellW / 2 : dx;
                            int bw = (col == 2 || col == 5) ? cellW / 2 : cellW;
                            g2.fillRect(bx, cy + 1, bw, cellH - 2);
                        }

                        if (isSelected) {
                            g2.setColor(selBg);
                            g2.fillRoundRect(dx + 2, cy + 1, cellW - 4, cellH - 2, cellArc, cellArc);
                        } else if (isHover) {
                            g2.setColor(hoverBg);
                            g2.fillRoundRect(dx + 2, cy + 1, cellW - 4, cellH - 2, cellArc, cellArc);
                        } else if (availableBg != null && !isDisabled && !isMuted && !isInRange) {
                            g2.setColor(availableBg);
                            g2.fillRoundRect(dx + 2, cy + 1, cellW - 4, cellH - 2, cellArc, cellArc);
                        }

                        if (isToday) {
                            g2.setColor(todayBorder);
                            g2.drawRoundRect(dx + 2, cy + 1, cellW - 5, cellH - 3, cellArc, cellArc);
                        }

                        g2.setFont(boldAvailable && !isDisabled && !isMuted ? boldFont : dateFont);
                        FontMetrics cellFm = g2.getFontMetrics();
                        Color cellColor;
                        if (isSelected) {
                            cellColor = selText;
                        } else if (isDisabled) {
                            cellColor = disabledText;
                        } else if (isMuted) {
                            cellColor = mutedText;
                        } else {
                            cellColor = availableText;
                        }
                        g2.setColor(cellColor);
                        String ds = String.valueOf(d);
                        int tx = dx + (cellW - cellFm.stringWidth(ds)) / 2;
                        int ty = cy + (cellH + cellFm.getAscent() - cellFm.getDescent()) / 2;
                        g2.drawString(ds, tx, ty);
                    }
                }

                g2.setClip(oldClip);

                // Container border
                if (borderWidth > 0 && !AntDateRangeAppearance.BORDER_NONE.equals(app.getPopupBorderStyle())) {
                    Stroke oldStroke = g2.getStroke();
                    g2.setStroke(ControlPreview.borderStroke(app.getPopupBorderStyle(), borderWidth));
                    g2.setColor(border);
                    g2.draw(outline);
                    g2.setStroke(oldStroke);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    private static JScrollPane wrapScroll(JPanel panel) {
        JScrollPane sp = new JScrollPane(panel);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private static JPanel createSectionPanel(String title) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        return p;
    }

    private static void addBaseFontRow(JPanel panel, int row, String label, JTextField field,
                                       JSpinner min, JSpinner max) {
        ((JSpinner.DefaultEditor) min.getEditor()).getTextField().setColumns(3);
        ((JSpinner.DefaultEditor) max.getEditor()).getTextField().setColumns(3);
        JPanel bounds = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        bounds.add(min);
        bounds.add(new JLabel("至"));
        bounds.add(max);
        bounds.add(new JLabel("px"));
        addPair(panel, row, label, field, "vw / vh 范围", bounds);
    }

    private static void addHint(JPanel panel, int row, String hint) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.gridwidth = 4;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(2, 6, 5, 6);
        JLabel text = new JLabel(hint);
        text.setFont(text.getFont().deriveFont(12f));
        panel.add(text, c);
    }

    private static void addPair(JPanel panel, int row, String first, Component a, String second, Component b) {
        GridBagLayout layout = (GridBagLayout) panel.getLayout();
        layout.columnWidths = new int[]{104, 202, 92, 202};
        addField(panel, row, 0, first, a);
        if (second.isEmpty()) {
            GridBagConstraints hint = new GridBagConstraints();
            hint.gridx = 2;
            hint.gridy = row;
            hint.gridwidth = 2;
            hint.anchor = GridBagConstraints.WEST;
            hint.insets = new Insets(4, 6, 4, 6);
            b.setFont(b.getFont().deriveFont(12f));
            panel.add(b, hint);
        } else {
            addField(panel, row, 2, second, b);
        }
    }

    private static void addRow(JPanel panel, int row, String label, Component comp) {
        addField(panel, row, 0, label, comp);
    }

    private static void addField(JPanel panel, int row, int col, String label, Component comp) {
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = col;
        lc.gridy = row;
        lc.anchor = GridBagConstraints.WEST;
        lc.insets = new Insets(4, 6, 4, 8);
        panel.add(new JLabel(label), lc);

        GridBagConstraints cc = new GridBagConstraints();
        cc.gridx = col + 1;
        cc.gridy = row;
        cc.weightx = 1.0;
        cc.fill = GridBagConstraints.HORIZONTAL;
        cc.insets = new Insets(4, 0, 4, 6);
        panel.add(comp, cc);
    }

    private static final class ShadowFields {
        final JComboBox<String> mode = new JComboBox<>(SHADOW_LABELS);
        final JTextField color = new JTextField(9);
        final JSpinner opacity = new JSpinner(new SpinnerNumberModel(18, 0, 100, 1));
        final JTextField x = new JTextField(8);
        final JTextField y = new JTextField(8);
        final JTextField blur = new JTextField(8);
        final JTextField spread = new JTextField(8);
        final JCheckBox inset = new JCheckBox("是");

        ShadowFields(BorderShadow initial) {
            set(initial);
        }

        private boolean custom() {
            return BorderShadow.CUSTOM.equals(SHADOWS[mode.getSelectedIndex()]);
        }

        void mount(JPanel section, int row) {
            JPanel details = new JPanel(new GridBagLayout());
            addPair(details, 0, "阴影颜色", createColorPickerRow(color), "不透明度 (%)", opacity);
            addPair(details, 1, "水平偏移 (em)", x, "垂直偏移 (em)", y);
            addPair(details, 2, "模糊半径 (em)", blur, "扩展半径 (em)", spread);
            addPair(details, 3, "内阴影", inset, "", new JLabel("偏移和扩展可为负数，模糊半径不能为负。"));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row;
            c.gridwidth = 4;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            section.add(details, c);
            details.setVisible(custom());
            mode.addActionListener(e -> {
                details.setVisible(custom());
                section.revalidate();
                section.repaint();
            });
        }

        void set(BorderShadow shadow) {
            mode.setSelectedIndex(indexOf(SHADOWS, shadow.mode));
            color.setText(shadow.color);
            opacity.setValue(shadow.opacity);
            x.setText(shadow.offsetX);
            y.setText(shadow.offsetY);
            blur.setText(shadow.blur);
            spread.setText(shadow.spread);
            inset.setSelected(shadow.inset);
        }

        BorderShadow value() {
            return new BorderShadow(SHADOWS[mode.getSelectedIndex()], color.getText(), (Integer) opacity.getValue(),
                    x.getText(), y.getText(), blur.getText(), spread.getText(), inset.isSelected());
        }

        void onChange(Runnable refresh) {
            mode.addActionListener(e -> refresh.run());
            for (JTextField field : Arrays.asList(color, x, y, blur, spread)) attachDocumentListener(field, refresh);
            opacity.addChangeListener(e -> refresh.run());
            inset.addActionListener(e -> refresh.run());
        }

        boolean validate(Component parent, String title) {
            if (!custom()) return true;
            if (!BorderShadow.validColor(color.getText())) {
                JOptionPane.showMessageDialog(parent, "请选择阴影颜色或输入六位十六进制颜色，如 #1677FF。", title, JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (!BorderShadow.validLength(x.getText(), true) || !BorderShadow.validLength(y.getText(), true)
                    || !BorderShadow.validLength(blur.getText(), false) || !BorderShadow.validLength(spread.getText(), true)) {
                JOptionPane.showMessageDialog(parent, "请填 em 倍数，如 0.25 或 0.5em。模糊半径不能为负，留空使用默认值。", title, JOptionPane.WARNING_MESSAGE);
                return false;
            }
            return true;
        }
    }

    private static final class BackgroundField {
        final JTextField field = new JTextField(10);
        final JCheckBox transparent = new JCheckBox("是");

        BackgroundField(JPanel section, int row, String label, String color) {
            set(color);
            transparent.addItemListener(e -> field.setEnabled(!transparent.isSelected()));
            addPair(section, row, label, createColorPickerRow(field), "是否透明", transparent);
        }

        void set(String color) {
            transparent.setSelected("transparent".equalsIgnoreCase(color));
            field.setEnabled(!transparent.isSelected());
            field.setText(transparent.isSelected() ? "#FFFFFF" : color);
        }

        String value() {
            return transparent.isSelected() ? "transparent" : field.getText();
        }
    }

    private static JPanel createColorPickerRow(JTextField field) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        JButton pickBtn = new JButton("\u9009\u8272");
        pickBtn.setPreferredSize(new Dimension(60, 24));
        pickBtn.setEnabled(field.isEnabled());
        field.addPropertyChangeListener("enabled", e -> pickBtn.setEnabled(field.isEnabled()));
        pickBtn.addActionListener(e -> {
            Color initial = parseHexColor(field.getText(), Color.WHITE);
            Color chosen = JColorChooser.showDialog(row, "\u9009\u62e9\u989c\u8272", initial);
            if (chosen != null) {
                field.setText(String.format("#%02X%02X%02X", chosen.getRed(), chosen.getGreen(), chosen.getBlue()));
            }
        });
        row.add(field, BorderLayout.CENTER);
        row.add(pickBtn, BorderLayout.EAST);
        return row;
    }

    private static Color parseHexColor(String hex, Color fallback) {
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

    private static Set<String> parsePresetSet(String raw) {
        Set<String> set = new HashSet<>();
        if (raw != null && !raw.trim().isEmpty()) {
            for (String part : Arrays.asList(raw.split(","))) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    set.add(trimmed);
                }
            }
        }
        return set;
    }

    private static int indexOf(String[] arr, String val) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].equalsIgnoreCase(val)) {
                return i;
            }
        }
        return 0;
    }

    private void updateTriggerText() {
        triggerButton.setText(currentValue == null ? "\u6253\u5f00\u914d\u7f6e..." : currentValue.toString());
    }

    @Override
    public Object getValue() {
        return currentValue == null ? new AntDateRangeConfig() : currentValue.clone();
    }

    @Override
    public void setValue(Object value) {
        if (value instanceof AntDateRangeConfig) {
            this.currentValue = ((AntDateRangeConfig) value).clone();
        } else {
            this.currentValue = new AntDateRangeConfig();
        }
        updateTriggerText();
    }

    @Override
    public Component getCustomEditor() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(triggerButton, BorderLayout.CENTER);
        return wrapper;
    }

    @Override
    public void validateValue() throws ValidationException {
        // Validated gracefully at runtime
    }

    @Override
    public boolean refreshInTime() {
        return true;
    }
}
