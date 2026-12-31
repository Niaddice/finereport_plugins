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
import com.fr.plugin.daterange.designer.PreviewIcon;
import com.fr.plugin.daterange.widget.AntDateRangeAppearance;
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
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Unified 4-tab popup configuration dialog in FineReport 10.0 Designer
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
            AntDateRangeAppearance.LEFT_ICON_CALENDAR
    };
    private static final String[] LEFT_ICON_LABELS = new String[]{
            "\u65e0 (\u9ed8\u8ba4)",
            "\u65e5\u5386\u56fe\u6807"
    };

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

    private static final String[] POPUP_SHADOWS = new String[]{
            AntDateRangeAppearance.POPUP_SHADOW_DEFAULT,
            AntDateRangeAppearance.POPUP_SHADOW_LIGHT,
            AntDateRangeAppearance.POPUP_SHADOW_STRONG,
            AntDateRangeAppearance.POPUP_SHADOW_NONE
    };
    private static final String[] POPUP_SHADOW_LABELS = new String[]{
            "\u9ed8\u8ba4\u67d4\u548c\u9634\u5f71 (default)",
            "\u8f7b\u9634\u5f71 (light)",
            "\u5f3a\u9634\u5f71 (strong)",
            "\u65e0\u9634\u5f71 (none)"
    };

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
        boolean initLabelInside = AntDateRangeWidget.LABEL_POSITION_INSIDE.equals(draft.getLabelPosition());
        JRadioButton labelOutsideRadio = new JRadioButton("\u63a7\u4ef6\u5916\u90e8 (\u9ed8\u8ba4)", !initLabelInside);
        JRadioButton labelInsideRadio = new JRadioButton("\u63a7\u4ef6\u6837\u5f0f\u5185\u90e8", initLabelInside);
        ButtonGroup labelPosGroup = new ButtonGroup();
        labelPosGroup.add(labelOutsideRadio);
        labelPosGroup.add(labelInsideRadio);

        JPanel labelPosRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        labelPosRow.add(labelOutsideRadio);
        labelPosRow.add(labelInsideRadio);

        Runnable syncLabelPositionEnabled = () -> {
            boolean hasLabelText = labelNameField.getText() != null && !labelNameField.getText().trim().isEmpty();
            labelOutsideRadio.setEnabled(hasLabelText);
            labelInsideRadio.setEnabled(hasLabelText);
            String tip = hasLabelText ? null : "\u586b\u5199\u6807\u7b7e\u540d\u79f0\u540e\u53ef\u9009\u62e9\u6807\u7b7e\u4f4d\u7f6e";
            labelOutsideRadio.setToolTipText(tip);
            labelInsideRadio.setToolTipText(tip);
        };
        syncLabelPositionEnabled.run();
        attachDocumentListener(labelNameField, syncLabelPositionEnabled);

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
        addRow(basicSec, 1, "\u6807\u7b7e\u4f4d\u7f6e:", labelPosRow);
        addRow(basicSec, 2, "\u57fa\u7840\u9009\u9879:", basicFlagsRow);
        addRow(basicSec, 3, "\u4e3a\u7a7a\u63d0\u793a:", errorMsgField);
        if (isSingleMode) {
            addRow(basicSec, 4, "\u63d0\u793a\u6587\u5b57:", startPhField);
        } else {
            addRow(basicSec, 4, "\u8d77\u6b62\u63d0\u793a\u6587\u5b57:", phRow);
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
                "\u652f\u6301\u516c\u5f0f\uff08\u5982 =ds1.select(date)\u3001=SQL(\"ds\",\"SELECT d FROM t WHERE y=\"+$displayYear,1)\uff09\u6216\u6587\u672c\u5217\u8868/\u533a\u95f4\uff1b\u52fe\u9009\u6309\u5e74\u8fc7\u6ee4\u540e\u7ffb\u5e74\u81ea\u52a8\u52a0\u8f7d"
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
        // Tab 4: 样式设置（统一包含：预设管理 + 控件外观 + 弹窗样式）
        // ============================================================
        JPanel unifiedStyleTab = new JPanel(new BorderLayout(0, 6));
        unifiedStyleTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        final String[] activeStylePreset = new String[]{appDraft.getStylePreset()};
        final boolean[] applyingPreset = new boolean[]{false};

        // --- Control Appearance Fields ---
        JPanel borderPanel = createSectionPanel("\u8fb9\u6846\u8bbe\u7f6e");
        JComboBox<String> borderStyleCombo = new JComboBox<>(BORDER_STYLE_LABELS);
        borderStyleCombo.setSelectedIndex(indexOf(BORDER_STYLES, appDraft.getBorderStyle()));
        JSpinner borderWidthSpinner = new JSpinner(new SpinnerNumberModel(appDraft.getBorderWidth(), 0, 10, 1));
        JSpinner borderRadiusSpinner = new JSpinner(new SpinnerNumberModel(appDraft.getBorderRadius(), 0, 32, 1));
        JTextField borderColorField = new JTextField(appDraft.getBorderColor(), 10);
        JTextField hoverBorderColorField = new JTextField(appDraft.getHoverBorderColor(), 10);
        JTextField focusBorderColorField = new JTextField(appDraft.getFocusBorderColor(), 10);

        addRow(borderPanel, 0, "\u8fb9\u6846\u6837\u5f0f:", borderStyleCombo);
        addRow(borderPanel, 1, "\u8fb9\u6846\u5bbd\u5ea6(px):", borderWidthSpinner);
        addRow(borderPanel, 2, "\u5706\u89d2(px):", borderRadiusSpinner);
        addRow(borderPanel, 3, "\u9ed8\u8ba4\u8fb9\u6846\u8272:", createColorPickerRow(borderColorField));
        addRow(borderPanel, 4, "\u60ac\u6d6e\u8fb9\u6846\u8272:", createColorPickerRow(hoverBorderColorField));
        addRow(borderPanel, 5, "\u805a\u7126\u8fb9\u6846\u8272:", createColorPickerRow(focusBorderColorField));

        JPanel bgPanel = createSectionPanel("\u80cc\u666f\u4e0e\u6587\u5b57");
        boolean isTransparent = "transparent".equalsIgnoreCase(appDraft.getBackgroundColor());
        JTextField bgColorField = new JTextField(isTransparent ? "#FFFFFF" : appDraft.getBackgroundColor(), 10);
        JCheckBox transparentCheck = new JCheckBox("\u900f\u660e\u80cc\u666f (transparent)", isTransparent);
        bgColorField.setEnabled(!isTransparent);
        transparentCheck.addActionListener(ev -> bgColorField.setEnabled(!transparentCheck.isSelected()));
        JTextField textColorField = new JTextField(appDraft.getTextColor(), 10);
        JTextField labelColorField = new JTextField(appDraft.getLabelColor(), 10);
        JComboBox<String> fontWeightCombo = new JComboBox<>(FONT_WEIGHT_LABELS);
        fontWeightCombo.setSelectedIndex(indexOf(FONT_WEIGHTS, appDraft.getFontWeight()));
        JTextField fontSizeField = new JTextField(appDraft.getControlFontSize(), 9);
        JSpinner minFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getMinFontSize(), 1, Integer.MAX_VALUE, 1));
        JSpinner maxFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getMaxFontSize(), 1, Integer.MAX_VALUE, 1));

        addRow(bgPanel, 0, "\u80cc\u666f\u989c\u8272:", createColorPickerRow(bgColorField));
        addRow(bgPanel, 1, "", transparentCheck);
        addRow(bgPanel, 2, "\u65e5\u671f\u6587\u5b57\u8272:", createColorPickerRow(textColorField));
        addRow(bgPanel, 3, "\u6807\u7b7e\u6587\u5b57\u8272:", createColorPickerRow(labelColorField));
        addRow(bgPanel, 4, "\u65e5\u671f\u5b57\u91cd:", fontWeightCombo);
        addFontRows(bgPanel, 5, "控件字号:", fontSizeField, "留空沿用原生字号", minFontSize, maxFontSize);

        JPanel iconPanel = createSectionPanel(isSingleMode ? "\u56fe\u6807\u8bbe\u7f6e" : "\u56fe\u6807\u4e0e\u4e2d\u95f4\u6587\u672c");
        JComboBox<String> leftIconTypeCombo = new JComboBox<>(LEFT_ICON_LABELS);
        leftIconTypeCombo.setSelectedIndex(indexOf(LEFT_ICON_TYPES, appDraft.getLeftIconType()));
        JTextField leftIconColorField = new JTextField(appDraft.getLeftIconColor(), 10);
        leftIconColorField.setEnabled(AntDateRangeAppearance.LEFT_ICON_CALENDAR.equals(appDraft.getLeftIconType()));
        leftIconTypeCombo.addActionListener(ev -> {
            int idx = leftIconTypeCombo.getSelectedIndex();
            leftIconColorField.setEnabled(idx >= 0 && AntDateRangeAppearance.LEFT_ICON_CALENDAR.equals(LEFT_ICON_TYPES[idx]));
        });

        JComboBox<String> iconTypeCombo = new JComboBox<>(ICON_TYPE_LABELS);
        iconTypeCombo.setSelectedIndex(indexOf(ICON_TYPES, appDraft.getRightIconType()));
        JTextField iconColorField = new JTextField(appDraft.getRightIconColor(), 10);
        JTextField iconCustomField = new JTextField(appDraft.getRightIconCustom(), 16);
        iconCustomField.setEnabled(AntDateRangeAppearance.ICON_CUSTOM.equals(appDraft.getRightIconType()));
        iconTypeCombo.addActionListener(ev -> {
            int idx = iconTypeCombo.getSelectedIndex();
            iconCustomField.setEnabled(idx >= 0 && AntDateRangeAppearance.ICON_CUSTOM.equals(ICON_TYPES[idx]));
        });
        JTextField sepTextField = new JTextField(appDraft.getSeparatorText(), 10);
        JTextField sepColorField = new JTextField(appDraft.getSeparatorColor(), 10);

        addRow(iconPanel, 0, "\u5de6\u4fa7\u56fe\u6807:", leftIconTypeCombo);
        addRow(iconPanel, 1, "\u5de6\u4fa7\u56fe\u6807\u8272:", createColorPickerRow(leftIconColorField));
        addRow(iconPanel, 2, "\u53f3\u4fa7\u56fe\u6807:", iconTypeCombo);
        addRow(iconPanel, 3, "\u53f3\u4fa7\u56fe\u6807\u8272:", createColorPickerRow(iconColorField));
        addRow(iconPanel, 4, "\u81ea\u5b9a\u4e49\u56fe\u6807:", iconCustomField);
        if (!isSingleMode) {
            addRow(iconPanel, 5, "\u4e2d\u95f4\u6587\u672c:", sepTextField);
            addRow(iconPanel, 6, "\u4e2d\u95f4\u6587\u672c\u8272:", createColorPickerRow(sepColorField));
        }

        // --- Popup Appearance Fields ---
        JPanel popupContainerSec = createSectionPanel("\u5f39\u7a97\u5bb9\u5668");
        JTextField popupBgField = new JTextField(appDraft.getPopupBgColor(), 10);
        JTextField popupBorderColorField = new JTextField(appDraft.getPopupBorderColor(), 10);
        JSpinner popupBorderWidthSpinner = new JSpinner(new SpinnerNumberModel(appDraft.getPopupBorderWidth(), 0, 6, 1));
        JSpinner popupRadiusSpinner = new JSpinner(new SpinnerNumberModel(appDraft.getPopupBorderRadius(), 0, 24, 1));
        JComboBox<String> popupShadowCombo = new JComboBox<>(POPUP_SHADOW_LABELS);
        popupShadowCombo.setSelectedIndex(indexOf(POPUP_SHADOWS, appDraft.getPopupShadow()));

        addRow(popupContainerSec, 0, "\u5f39\u7a97\u80cc\u666f\u8272:", createColorPickerRow(popupBgField));
        addRow(popupContainerSec, 1, "\u5f39\u7a97\u8fb9\u6846\u8272:", createColorPickerRow(popupBorderColorField));
        addRow(popupContainerSec, 2, "\u8fb9\u6846\u5bbd\u5ea6(px):", popupBorderWidthSpinner);
        addRow(popupContainerSec, 3, "\u5f39\u7a97\u5706\u89d2(px):", popupRadiusSpinner);
        addRow(popupContainerSec, 4, "\u5f39\u7a97\u9634\u5f71:", popupShadowCombo);

        JPanel popupTextSec = createSectionPanel("\u5934\u90e8\u4e0e\u6587\u5b57");
        boolean isPopupHeaderTransparent = "transparent".equalsIgnoreCase(appDraft.getPopupHeaderBgColor());
        JTextField popupHeaderBgField = new JTextField(isPopupHeaderTransparent ? "#FAFAFA" : appDraft.getPopupHeaderBgColor(), 10);
        JCheckBox popupHeaderTransparentCheck = new JCheckBox("\u5934\u90e8\u900f\u660e\u80cc\u666f (transparent)", isPopupHeaderTransparent);
        popupHeaderBgField.setEnabled(!isPopupHeaderTransparent);
        popupHeaderTransparentCheck.addActionListener(ev -> popupHeaderBgField.setEnabled(!popupHeaderTransparentCheck.isSelected()));
        JTextField popupHeaderTextField = new JTextField(appDraft.getPopupHeaderTextColor(), 10);
        JTextField popupTextField = new JTextField(appDraft.getPopupTextColor(), 10);
        JTextField popupMutedTextField = new JTextField(appDraft.getPopupMutedTextColor(), 10);
        JTextField popupDividerField = new JTextField(appDraft.getPopupDividerColor(), 10);
        JTextField popupFontSizeField = new JTextField(appDraft.getPopupFontSizeText(), 9);
        JSpinner popupMinFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getPopupMinFontSize(), 1, Integer.MAX_VALUE, 1));
        JSpinner popupMaxFontSize = new JSpinner(new SpinnerNumberModel(appDraft.getPopupMaxFontSize(), 1, Integer.MAX_VALUE, 1));

        addRow(popupTextSec, 0, "\u5934\u90e8\u80cc\u666f\u8272:", createColorPickerRow(popupHeaderBgField));
        addRow(popupTextSec, 1, "", popupHeaderTransparentCheck);
        addRow(popupTextSec, 2, "\u5934\u90e8\u6587\u5b57\u8272:", createColorPickerRow(popupHeaderTextField));
        addRow(popupTextSec, 3, "\u65e5\u671f\u6587\u5b57\u8272:", createColorPickerRow(popupTextField));
        addRow(popupTextSec, 4, "\u661f\u671f/\u975e\u672c\u6708\u8272:", createColorPickerRow(popupMutedTextField));
        addRow(popupTextSec, 5, "\u5206\u5272\u7ebf\u989c\u8272:", createColorPickerRow(popupDividerField));
        addFontRows(popupTextSec, 6, "弹窗字号:", popupFontSizeField, "纯数字 11–18 随弹窗缩放", popupMinFontSize, popupMaxFontSize);

        JPanel popupDateStateSec = createSectionPanel("\u53ef\u9009\u4e0e\u4e0d\u53ef\u9009\u65e5\u671f");
        boolean availableTextFollow = appDraft.getPopupAvailableTextColor() == null
                || appDraft.getPopupAvailableTextColor().trim().isEmpty();
        JTextField popupAvailableTextField = new JTextField(availableTextFollow ? "" : appDraft.getPopupAvailableTextColor(), 10);
        JCheckBox popupAvailableTextFollowCheck = new JCheckBox("\u8ddf\u968f\u65e5\u671f\u6587\u5b57\u8272", availableTextFollow);
        popupAvailableTextField.setEnabled(!availableTextFollow);

        boolean availableBgTransparent = "transparent".equalsIgnoreCase(appDraft.getPopupAvailableBgColor());
        JTextField popupAvailableBgField = new JTextField(
                availableBgTransparent ? "#FFFFFF" : appDraft.getPopupAvailableBgColor(), 10);
        JCheckBox popupAvailableBgTransparentCheck = new JCheckBox(
                "\u900f\u660e\u80cc\u666f (transparent)", availableBgTransparent);
        popupAvailableBgField.setEnabled(!availableBgTransparent);

        boolean disabledTextDefault = appDraft.getPopupDisabledTextColor() == null
                || appDraft.getPopupDisabledTextColor().trim().isEmpty();
        JTextField popupDisabledTextField = new JTextField(
                disabledTextDefault ? "" : appDraft.getPopupDisabledTextColor(), 10);
        JCheckBox popupDisabledTextDefaultCheck = new JCheckBox("\u9ed8\u8ba4\u6de1\u5316", disabledTextDefault);
        popupDisabledTextField.setEnabled(!disabledTextDefault);

        JComboBox<String> popupAvailableBoldCombo = new JComboBox<>(AVAILABLE_BOLD_MODE_LABELS);
        popupAvailableBoldCombo.setSelectedIndex(indexOf(AVAILABLE_BOLD_MODES, appDraft.getPopupAvailableBold()));

        addRow(popupDateStateSec, 0, "\u53ef\u9009\u65e5\u671f\u6587\u5b57\u8272:", createColorPickerRow(popupAvailableTextField));
        addRow(popupDateStateSec, 1, "", popupAvailableTextFollowCheck);
        addRow(popupDateStateSec, 2, "\u53ef\u9009\u65e5\u671f\u80cc\u666f\u8272:", createColorPickerRow(popupAvailableBgField));
        addRow(popupDateStateSec, 3, "", popupAvailableBgTransparentCheck);
        addRow(popupDateStateSec, 4, "\u4e0d\u53ef\u9009\u65e5\u671f\u6587\u5b57\u8272:", createColorPickerRow(popupDisabledTextField));
        addRow(popupDateStateSec, 5, "", popupDisabledTextDefaultCheck);
        addRow(popupDateStateSec, 6, "\u53ef\u9009\u65e5\u671f\u52a0\u7c97:", popupAvailableBoldCombo);

        JPanel popupSelSec = createSectionPanel("\u9009\u4e2d\u4e0e\u9ad8\u4eae\u6001");
        JTextField popupSelectedBgField = new JTextField(appDraft.getPopupSelectedBgColor(), 10);
        JTextField popupSelectedTextField = new JTextField(appDraft.getPopupSelectedTextColor(), 10);
        JTextField popupInRangeBgField = new JTextField(appDraft.getPopupInRangeBgColor(), 10);
        JTextField popupHoverBgField = new JTextField(appDraft.getPopupHoverBgColor(), 10);
        JTextField popupTodayBorderField = new JTextField(appDraft.getPopupTodayBorderColor(), 10);
        JSpinner popupCellRadiusSpinner = new JSpinner(new SpinnerNumberModel(appDraft.getPopupCellRadius(), 0, 16, 1));

        int popupSelRow = 0;
        addRow(popupSelSec, popupSelRow++, "\u9009\u4e2d\u80cc\u666f\u8272:", createColorPickerRow(popupSelectedBgField));
        addRow(popupSelSec, popupSelRow++, "\u9009\u4e2d\u6587\u5b57\u8272:", createColorPickerRow(popupSelectedTextField));
        if (!isSingleMode) {
            addRow(popupSelSec, popupSelRow++, "\u533a\u95f4\u80cc\u666f\u8272:", createColorPickerRow(popupInRangeBgField));
        }
        addRow(popupSelSec, popupSelRow++, "\u60ac\u6d6e\u80cc\u666f\u8272:", createColorPickerRow(popupHoverBgField));
        addRow(popupSelSec, popupSelRow++, "\u4eca\u65e5\u8fb9\u6846\u8272:", createColorPickerRow(popupTodayBorderField));
        addRow(popupSelSec, popupSelRow++, "\u5355\u5143\u683c\u5706\u89d2(px):", popupCellRadiusSpinner);

        JPanel popupPresetSec = createSectionPanel("\u5de6\u4fa7\u5feb\u6377\u9009\u9879\u680f");
        JTextField popupPresetBgField = new JTextField(appDraft.getPopupPresetBgColor(), 10);
        JTextField popupPresetTextField = new JTextField(appDraft.getPopupPresetTextColor(), 10);
        JTextField popupPresetActiveBgField = new JTextField(appDraft.getPopupPresetActiveBgColor(), 10);
        JTextField popupPresetActiveTextField = new JTextField(appDraft.getPopupPresetActiveTextColor(), 10);
        JSpinner popupPresetWidthSpinner = new JSpinner(new SpinnerNumberModel(appDraft.getPopupPresetWidth(), 80, 200, 4));

        addRow(popupPresetSec, 0, "\u5feb\u6377\u680f\u80cc\u666f\u8272:", createColorPickerRow(popupPresetBgField));
        addRow(popupPresetSec, 1, "\u5feb\u6377\u9879\u6587\u5b57\u8272:", createColorPickerRow(popupPresetTextField));
        addRow(popupPresetSec, 2, "\u60ac\u6d6e/\u9009\u4e2d\u80cc\u666f:", createColorPickerRow(popupPresetActiveBgField));
        addRow(popupPresetSec, 3, "\u60ac\u6d6e/\u9009\u4e2d\u6587\u5b57:", createColorPickerRow(popupPresetActiveTextField));
        addRow(popupPresetSec, 4, "\u5feb\u6377\u680f\u5bbd\u5ea6(px):", popupPresetWidthSpinner);

        // Single source of truth to read complete (control + popup) appearance from form fields
        java.util.function.Supplier<AntDateRangeAppearance> readAppearanceFromForm = () -> {
            AntDateRangeAppearance a = new AntDateRangeAppearance();
            a.setStylePreset(activeStylePreset[0]);
            a.setBorderStyle(BORDER_STYLES[Math.max(0, borderStyleCombo.getSelectedIndex())]);
            a.setBorderWidth(((Number) borderWidthSpinner.getValue()).intValue());
            a.setBorderRadius(((Number) borderRadiusSpinner.getValue()).intValue());
            a.setBorderColor(borderColorField.getText());
            a.setHoverBorderColor(hoverBorderColorField.getText());
            a.setFocusBorderColor(focusBorderColorField.getText());
            a.setBackgroundColor(transparentCheck.isSelected() ? "transparent" : bgColorField.getText());
            a.setTextColor(textColorField.getText());
            a.setLabelColor(labelColorField.getText());
            a.setFontWeight(FONT_WEIGHTS[Math.max(0, fontWeightCombo.getSelectedIndex())]);
            a.setControlFontSize(fontSizeField.getText());
            a.setFontSizeBounds((Integer) minFontSize.getValue(), (Integer) maxFontSize.getValue());
            a.setLeftIconType(LEFT_ICON_TYPES[Math.max(0, leftIconTypeCombo.getSelectedIndex())]);
            a.setLeftIconColor(leftIconColorField.getText());
            a.setRightIconType(ICON_TYPES[Math.max(0, iconTypeCombo.getSelectedIndex())]);
            a.setRightIconColor(iconColorField.getText());
            a.setRightIconCustom(iconCustomField.getText());
            a.setSeparatorText(sepTextField.getText());
            a.setSeparatorColor(sepColorField.getText());

            a.setPopupBgColor(popupBgField.getText());
            a.setPopupBorderColor(popupBorderColorField.getText());
            a.setPopupBorderWidth(((Number) popupBorderWidthSpinner.getValue()).intValue());
            a.setPopupBorderRadius(((Number) popupRadiusSpinner.getValue()).intValue());
            a.setPopupShadow(POPUP_SHADOWS[Math.max(0, popupShadowCombo.getSelectedIndex())]);
            a.setPopupHeaderBgColor(popupHeaderTransparentCheck.isSelected() ? "transparent" : popupHeaderBgField.getText());
            a.setPopupHeaderTextColor(popupHeaderTextField.getText());
            a.setPopupTextColor(popupTextField.getText());
            a.setPopupMutedTextColor(popupMutedTextField.getText());
            a.setPopupAvailableTextColor(popupAvailableTextFollowCheck.isSelected()
                    ? "" : popupAvailableTextField.getText());
            a.setPopupAvailableBgColor(popupAvailableBgTransparentCheck.isSelected()
                    ? "transparent" : popupAvailableBgField.getText());
            a.setPopupDisabledTextColor(popupDisabledTextDefaultCheck.isSelected()
                    ? "" : popupDisabledTextField.getText());
            a.setPopupAvailableBold(AVAILABLE_BOLD_MODES[Math.max(0, popupAvailableBoldCombo.getSelectedIndex())]);
            a.setPopupDividerColor(popupDividerField.getText());
            a.setPopupFontSizeText(popupFontSizeField.getText());
            a.setPopupFontSizeBounds((Integer) popupMinFontSize.getValue(), (Integer) popupMaxFontSize.getValue());
            a.setPopupSelectedBgColor(popupSelectedBgField.getText());
            a.setPopupSelectedTextColor(popupSelectedTextField.getText());
            a.setPopupInRangeBgColor(popupInRangeBgField.getText());
            a.setPopupHoverBgColor(popupHoverBgField.getText());
            a.setPopupTodayBorderColor(popupTodayBorderField.getText());
            a.setPopupCellRadius(((Number) popupCellRadiusSpinner.getValue()).intValue());
            a.setPopupPresetBgColor(popupPresetBgField.getText());
            a.setPopupPresetTextColor(popupPresetTextField.getText());
            a.setPopupPresetActiveBgColor(popupPresetActiveBgField.getText());
            a.setPopupPresetActiveTextColor(popupPresetActiveTextField.getText());
            a.setPopupPresetWidth(((Number) popupPresetWidthSpinner.getValue()).intValue());
            if (isSingleMode) {
                preserveSingleModeAppearanceValues(a, appDraft);
            }
            return a;
        };

        // --- Unified Preset Management Bar (Pinned at top of Tab 4) ---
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

        Runnable refreshLivePreview = () -> {
            markAsCustomPreset.run();
            AntDateRangeAppearance previewApp = readAppearanceFromForm.get();
            int stateMode = stateFocusBtn.isSelected() ? 2 : (stateHoverBtn.isSelected() ? 1 : 0);
            String curSelMode = fixedSelectionMode;
            String curValType = VALUE_TYPES[Math.max(0, valueTypeCombo.getSelectedIndex())];
            String curLabelPos = labelInsideRadio.isSelected()
                    ? AntDateRangeWidget.LABEL_POSITION_INSIDE
                    : AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
            livePreview.updatePreview(
                    previewApp,
                    labelNameField.getText(),
                    curLabelPos,
                    startPhField.getText(),
                    endPhField.getText(),
                    curSelMode,
                    curValType,
                    stateMode
            );
        };

        Runnable refreshPopupPreview = () -> {
            markAsCustomPreset.run();
            AntDateRangeAppearance previewApp = readAppearanceFromForm.get();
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
            borderStyleCombo.setSelectedIndex(indexOf(BORDER_STYLES, src.getBorderStyle()));
            borderWidthSpinner.setValue(src.getBorderWidth());
            borderRadiusSpinner.setValue(src.getBorderRadius());
            borderColorField.setText(src.getBorderColor());
            hoverBorderColorField.setText(src.getHoverBorderColor());
            focusBorderColorField.setText(src.getFocusBorderColor());
            boolean bgTrans = "transparent".equalsIgnoreCase(src.getBackgroundColor());
            transparentCheck.setSelected(bgTrans);
            bgColorField.setEnabled(!bgTrans);
            bgColorField.setText(bgTrans ? "#FFFFFF" : src.getBackgroundColor());
            textColorField.setText(src.getTextColor());
            labelColorField.setText(src.getLabelColor());
            fontWeightCombo.setSelectedIndex(indexOf(FONT_WEIGHTS, src.getFontWeight()));
            fontSizeField.setText(src.getControlFontSize());
            minFontSize.setValue(src.getMinFontSize());
            maxFontSize.setValue(src.getMaxFontSize());
            leftIconTypeCombo.setSelectedIndex(indexOf(LEFT_ICON_TYPES, src.getLeftIconType()));
            leftIconColorField.setText(src.getLeftIconColor());
            leftIconColorField.setEnabled(AntDateRangeAppearance.LEFT_ICON_CALENDAR.equals(src.getLeftIconType()));
            iconTypeCombo.setSelectedIndex(indexOf(ICON_TYPES, src.getRightIconType()));
            iconColorField.setText(src.getRightIconColor());
            iconCustomField.setText(src.getRightIconCustom());
            iconCustomField.setEnabled(AntDateRangeAppearance.ICON_CUSTOM.equals(src.getRightIconType()));
            sepTextField.setText(src.getSeparatorText());
            sepColorField.setText(src.getSeparatorColor());
            stateNormalBtn.setSelected(true);
            refreshLivePreview.run();
        };

        java.util.function.Consumer<AntDateRangeAppearance> applyPopupFields = (src) -> {
            popupBgField.setText(src.getPopupBgColor());
            popupBorderColorField.setText(src.getPopupBorderColor());
            popupBorderWidthSpinner.setValue(src.getPopupBorderWidth());
            popupRadiusSpinner.setValue(src.getPopupBorderRadius());
            popupShadowCombo.setSelectedIndex(indexOf(POPUP_SHADOWS, src.getPopupShadow()));
            boolean hdrTrans = "transparent".equalsIgnoreCase(src.getPopupHeaderBgColor());
            popupHeaderTransparentCheck.setSelected(hdrTrans);
            popupHeaderBgField.setEnabled(!hdrTrans);
            popupHeaderBgField.setText(hdrTrans ? "#FAFAFA" : src.getPopupHeaderBgColor());
            popupHeaderTextField.setText(src.getPopupHeaderTextColor());
            popupTextField.setText(src.getPopupTextColor());
            popupMutedTextField.setText(src.getPopupMutedTextColor());
            boolean srcAvailableTextFollow = src.getPopupAvailableTextColor() == null
                    || src.getPopupAvailableTextColor().trim().isEmpty();
            popupAvailableTextFollowCheck.setSelected(srcAvailableTextFollow);
            popupAvailableTextField.setEnabled(!srcAvailableTextFollow);
            popupAvailableTextField.setText(srcAvailableTextFollow ? "" : src.getPopupAvailableTextColor());
            boolean srcAvailableBgTransparent = "transparent".equalsIgnoreCase(src.getPopupAvailableBgColor());
            popupAvailableBgTransparentCheck.setSelected(srcAvailableBgTransparent);
            popupAvailableBgField.setEnabled(!srcAvailableBgTransparent);
            popupAvailableBgField.setText(srcAvailableBgTransparent ? "#FFFFFF" : src.getPopupAvailableBgColor());
            boolean srcDisabledTextDefault = src.getPopupDisabledTextColor() == null
                    || src.getPopupDisabledTextColor().trim().isEmpty();
            popupDisabledTextDefaultCheck.setSelected(srcDisabledTextDefault);
            popupDisabledTextField.setEnabled(!srcDisabledTextDefault);
            popupDisabledTextField.setText(srcDisabledTextDefault ? "" : src.getPopupDisabledTextColor());
            popupAvailableBoldCombo.setSelectedIndex(
                    indexOf(AVAILABLE_BOLD_MODES, src.getPopupAvailableBold()));
            popupDividerField.setText(src.getPopupDividerColor());
            popupFontSizeField.setText(src.getPopupFontSizeText());
            popupMinFontSize.setValue(src.getPopupMinFontSize());
            popupMaxFontSize.setValue(src.getPopupMaxFontSize());
            popupSelectedBgField.setText(src.getPopupSelectedBgColor());
            popupSelectedTextField.setText(src.getPopupSelectedTextColor());
            popupInRangeBgField.setText(src.getPopupInRangeBgColor());
            popupHoverBgField.setText(src.getPopupHoverBgColor());
            popupTodayBorderField.setText(src.getPopupTodayBorderColor());
            popupCellRadiusSpinner.setValue(src.getPopupCellRadius());
            popupPresetBgField.setText(src.getPopupPresetBgColor());
            popupPresetTextField.setText(src.getPopupPresetTextColor());
            popupPresetActiveBgField.setText(src.getPopupPresetActiveBgColor());
            popupPresetActiveTextField.setText(src.getPopupPresetActiveTextColor());
            popupPresetWidthSpinner.setValue(src.getPopupPresetWidth());
            refreshPopupPreview.run();
        };

        java.util.function.Consumer<String> applyFullStylePreset = (presetKey) -> {
            if (AntDateRangeAppearance.PRESET_CUSTOM.equalsIgnoreCase(presetKey)) {
                activeStylePreset[0] = AntDateRangeAppearance.PRESET_CUSTOM;
                updateDeleteBtnState.run();
                return;
            }
            AntDateRangeAppearance preset = AntDateRangeAppearance.createPreset(presetKey);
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

        java.util.function.BooleanSupplier validFont = () -> {
            AntDateRangeAppearance appearance = readAppearanceFromForm.get();
            if (!fontSizeField.getText().trim().isEmpty() && appearance.getControlFontSize().isEmpty()) {
                JOptionPane.showMessageDialog(unifiedStyleTab, "请输入正数和单位，例如 14px、0.75vw 或 1.3vh，也可留空。", "控件字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ((Integer) minFontSize.getValue() > (Integer) maxFontSize.getValue()) {
                JOptionPane.showMessageDialog(unifiedStyleTab, "最小字号不能大于最大字号。", "控件字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (!appearance.getPopupFontSizeText().equalsIgnoreCase(popupFontSizeField.getText().trim())) {
                JOptionPane.showMessageDialog(unifiedStyleTab, "请输入 14px、0.75vw、1.3vh 等带单位的正数，或 11 至 18 的整数。", "弹窗字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ((Integer) popupMinFontSize.getValue() > (Integer) popupMaxFontSize.getValue()) {
                JOptionPane.showMessageDialog(unifiedStyleTab, "最小字号不能大于最大字号。", "弹窗字号", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            return true;
        };
        savePresetBtn.addActionListener(ev -> {
            if (!validFont.getAsBoolean()) return;
            String initialName = AntDateRangeAppearance.extractUserPresetName(activeStylePreset[0]);
            Object input = JOptionPane.showInputDialog(
                    unifiedStyleTab,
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
                JOptionPane.showMessageDialog(unifiedStyleTab, "\u9884\u8bbe\u540d\u79f0\u4e0d\u80fd\u4e3a\u7a7a\u3002", "\u63d0\u793a", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (CustomStylePresetStore.exists(presetName)) {
                int overwrite = JOptionPane.showConfirmDialog(
                        unifiedStyleTab,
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
            if (CustomStylePresetStore.savePreset(presetName, snapshot)) {
                activeStylePreset[0] = AntDateRangeAppearance.toUserPresetKey(presetName);
                reloadPresetCombo.accept(activeStylePreset[0]);
                JOptionPane.showMessageDialog(
                        unifiedStyleTab,
                        "\u5df2\u4fdd\u5b58\u9884\u8bbe\u300c" + presetName + "\u300d\uff0c\u53ef\u5728\u9884\u8bbe\u4e0b\u62c9\u6846\u53ca\u53f3\u4fa7\u5c5e\u6027\u680f\u4e2d\u968f\u65f6\u590d\u7528\u3002",
                        "\u4fdd\u5b58\u6210\u529f",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(unifiedStyleTab, "\u4fdd\u5b58\u9884\u8bbe\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u672c\u5730\u76ee\u5f55\u5199\u5165\u6743\u9650\u3002", "\u9519\u8bef", JOptionPane.ERROR_MESSAGE);
            }
        });

        deletePresetBtn.addActionListener(ev -> {
            PresetChoice sel = (PresetChoice) stylePresetCombo.getSelectedItem();
            if (sel == null || !AntDateRangeAppearance.isUserPresetKey(sel.key)) {
                return;
            }
            String presetName = AntDateRangeAppearance.extractUserPresetName(sel.key);
            int confirm = JOptionPane.showConfirmDialog(
                    unifiedStyleTab,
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
        lightPopupBtn.addActionListener(ev -> applyPopupFields.accept(new AntDateRangeAppearance()));
        darkPopupBtn.addActionListener(ev -> {
            AntDateRangeAppearance dark = new AntDateRangeAppearance();
            dark.setPopupBgColor("#141B2D");
            dark.setPopupBorderColor("#2B3B59");
            dark.setPopupBorderWidth(1);
            dark.setPopupBorderRadius(8);
            dark.setPopupShadow(AntDateRangeAppearance.POPUP_SHADOW_STRONG);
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
            applyPopupFields.accept(dark);
        });
        techBluePopupBtn.addActionListener(ev -> {
            AntDateRangeAppearance blue = new AntDateRangeAppearance();
            blue.setPopupBgColor("#F8FBFF");
            blue.setPopupBorderColor("#B5D4FF");
            blue.setPopupBorderWidth(1);
            blue.setPopupBorderRadius(10);
            blue.setPopupShadow(AntDateRangeAppearance.POPUP_SHADOW_DEFAULT);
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
            blue.setPopupCellRadius(6);
            blue.setPopupPresetBgColor("#F0F6FF");
            blue.setPopupPresetTextColor("#1D3557");
            blue.setPopupPresetActiveBgColor("#D6E8FF");
            blue.setPopupPresetActiveTextColor("#0958D9");
            applyPopupFields.accept(blue);
        });
        popupQuickBar.add(lightPopupBtn);
        popupQuickBar.add(darkPopupBtn);
        popupQuickBar.add(techBluePopupBtn);
        popupPreviewSection.add(popupQuickBar, BorderLayout.NORTH);
        popupPreviewSection.add(livePopupPreview, BorderLayout.CENTER);

        // Wire live updates to all control & popup fields
        borderStyleCombo.addActionListener(ev -> refreshLivePreview.run());
        borderWidthSpinner.addChangeListener(ev -> refreshLivePreview.run());
        borderRadiusSpinner.addChangeListener(ev -> refreshLivePreview.run());
        transparentCheck.addActionListener(ev -> refreshLivePreview.run());
        fontWeightCombo.addActionListener(ev -> refreshLivePreview.run());
        attachDocumentListener(fontSizeField, refreshLivePreview);
        minFontSize.addChangeListener(ev -> refreshLivePreview.run());
        maxFontSize.addChangeListener(ev -> refreshLivePreview.run());
        leftIconTypeCombo.addActionListener(ev -> refreshLivePreview.run());
        iconTypeCombo.addActionListener(ev -> refreshLivePreview.run());
        valueTypeCombo.addActionListener(ev -> refreshControlPreviewSilent.run());
        labelOutsideRadio.addActionListener(ev -> refreshControlPreviewSilent.run());
        labelInsideRadio.addActionListener(ev -> refreshControlPreviewSilent.run());
        stateNormalBtn.addActionListener(ev -> refreshControlPreviewSilent.run());
        stateHoverBtn.addActionListener(ev -> refreshControlPreviewSilent.run());
        stateFocusBtn.addActionListener(ev -> refreshControlPreviewSilent.run());
        enablePresetsCheck.addActionListener(ev -> refreshPopupPreviewSilent.run());

        attachDocumentListener(borderColorField, refreshLivePreview);
        attachDocumentListener(hoverBorderColorField, refreshLivePreview);
        attachDocumentListener(focusBorderColorField, refreshLivePreview);
        attachDocumentListener(bgColorField, refreshLivePreview);
        attachDocumentListener(textColorField, refreshLivePreview);
        attachDocumentListener(labelColorField, refreshLivePreview);
        attachDocumentListener(leftIconColorField, refreshLivePreview);
        attachDocumentListener(iconColorField, refreshLivePreview);
        attachDocumentListener(iconCustomField, refreshLivePreview);
        attachDocumentListener(sepTextField, refreshLivePreview);
        attachDocumentListener(sepColorField, refreshLivePreview);
        attachDocumentListener(labelNameField, refreshControlPreviewSilent);
        attachDocumentListener(startPhField, refreshControlPreviewSilent);
        attachDocumentListener(endPhField, refreshControlPreviewSilent);

        popupBorderWidthSpinner.addChangeListener(ev -> refreshPopupPreview.run());
        popupRadiusSpinner.addChangeListener(ev -> refreshPopupPreview.run());
        popupShadowCombo.addActionListener(ev -> refreshPopupPreview.run());
        popupHeaderTransparentCheck.addActionListener(ev -> refreshPopupPreview.run());
        attachDocumentListener(popupFontSizeField, refreshPopupPreview);
        popupMinFontSize.addChangeListener(ev -> refreshPopupPreview.run());
        popupMaxFontSize.addChangeListener(ev -> refreshPopupPreview.run());
        popupCellRadiusSpinner.addChangeListener(ev -> refreshPopupPreview.run());
        popupPresetWidthSpinner.addChangeListener(ev -> refreshPopupPreview.run());
        popupAvailableTextFollowCheck.addActionListener(ev -> {
            boolean follow = popupAvailableTextFollowCheck.isSelected();
            popupAvailableTextField.setEnabled(!follow);
            if (follow) {
                popupAvailableTextField.setText("");
            }
            refreshPopupPreview.run();
        });
        popupAvailableBgTransparentCheck.addActionListener(ev -> {
            popupAvailableBgField.setEnabled(!popupAvailableBgTransparentCheck.isSelected());
            refreshPopupPreview.run();
        });
        popupDisabledTextDefaultCheck.addActionListener(ev -> {
            boolean useDefault = popupDisabledTextDefaultCheck.isSelected();
            popupDisabledTextField.setEnabled(!useDefault);
            if (useDefault) {
                popupDisabledTextField.setText("");
            }
            refreshPopupPreview.run();
        });
        popupAvailableBoldCombo.addActionListener(ev -> refreshPopupPreview.run());

        attachDocumentListener(popupAvailableTextField, refreshPopupPreview);
        attachDocumentListener(popupAvailableBgField, refreshPopupPreview);
        attachDocumentListener(popupDisabledTextField, refreshPopupPreview);
        attachDocumentListener(popupBgField, refreshPopupPreview);
        attachDocumentListener(popupBorderColorField, refreshPopupPreview);
        attachDocumentListener(popupHeaderBgField, refreshPopupPreview);
        attachDocumentListener(popupHeaderTextField, refreshPopupPreview);
        attachDocumentListener(popupTextField, refreshPopupPreview);
        attachDocumentListener(popupMutedTextField, refreshPopupPreview);
        attachDocumentListener(popupDividerField, refreshPopupPreview);
        attachDocumentListener(popupSelectedBgField, refreshPopupPreview);
        attachDocumentListener(popupSelectedTextField, refreshPopupPreview);
        attachDocumentListener(popupInRangeBgField, refreshPopupPreview);
        attachDocumentListener(popupHoverBgField, refreshPopupPreview);
        attachDocumentListener(popupTodayBorderField, refreshPopupPreview);
        attachDocumentListener(popupPresetBgField, refreshPopupPreview);
        attachDocumentListener(popupPresetTextField, refreshPopupPreview);
        attachDocumentListener(popupPresetActiveBgField, refreshPopupPreview);
        attachDocumentListener(popupPresetActiveTextField, refreshPopupPreview);

        // Initial populate of preset combo & both previews without flagging as custom
        reloadPresetCombo.accept(activeStylePreset[0]);
        refreshControlPreviewSilent.run();
        refreshPopupPreviewSilent.run();

        // Assemble unified Tab 4 header (preset bar + sub-view toggle) & CardLayout body
        JPanel styleHeader = new JPanel();
        styleHeader.setLayout(new BoxLayout(styleHeader, BoxLayout.Y_AXIS));

        JPanel presetBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        presetBar.setBorder(BorderFactory.createTitledBorder("\u9884\u8bbe\u6837\u5f0f\uff08\u540c\u6b65\u63a7\u4ef6\u4e0e\u5f39\u7a97\uff09"));
        presetBar.add(new JLabel("\u9009\u62e9\u9884\u8bbe:"));
        presetBar.add(stylePresetCombo);
        presetBar.add(savePresetBtn);
        presetBar.add(deletePresetBtn);
        presetBar.add(resetAllStyleBtn);

        CardLayout styleCardLayout = new CardLayout();
        JPanel styleCards = new JPanel(styleCardLayout);

        // Pin control preview at top; only the settings sections below scroll
        JPanel controlSettingsBody = new JPanel();
        controlSettingsBody.setLayout(new BoxLayout(controlSettingsBody, BoxLayout.Y_AXIS));
        controlSettingsBody.add(borderPanel);
        controlSettingsBody.add(Box.createVerticalStrut(6));
        controlSettingsBody.add(bgPanel);
        controlSettingsBody.add(Box.createVerticalStrut(6));
        controlSettingsBody.add(iconPanel);

        JPanel controlCard = new JPanel(new BorderLayout(0, 6));
        controlCard.add(controlPreviewSection, BorderLayout.NORTH);
        controlCard.add(wrapScroll(controlSettingsBody), BorderLayout.CENTER);

        // Pin popup preview at top; only the popup settings sections below scroll
        JPanel popupSettingsBody = new JPanel();
        popupSettingsBody.setLayout(new BoxLayout(popupSettingsBody, BoxLayout.Y_AXIS));
        popupSettingsBody.add(popupContainerSec);
        popupSettingsBody.add(Box.createVerticalStrut(6));
        popupSettingsBody.add(popupTextSec);
        popupSettingsBody.add(Box.createVerticalStrut(6));
        popupSettingsBody.add(popupDateStateSec);
        popupSettingsBody.add(Box.createVerticalStrut(6));
        popupSettingsBody.add(popupSelSec);
        if (!isSingleMode) {
            popupSettingsBody.add(Box.createVerticalStrut(6));
            popupSettingsBody.add(popupPresetSec);
        }

        JPanel popupCard = new JPanel(new BorderLayout(0, 6));
        popupCard.add(popupPreviewSection, BorderLayout.NORTH);
        popupCard.add(wrapScroll(popupSettingsBody), BorderLayout.CENTER);

        styleCards.add(controlCard, "CONTROL");
        styleCards.add(popupCard, "POPUP");

        JPanel viewSwitchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JToggleButton showControlBtn = new JToggleButton("\u63a7\u4ef6\u5916\u89c2", true);
        JToggleButton showPopupBtn = new JToggleButton("\u5f39\u7a97\u6837\u5f0f", false);
        ButtonGroup viewSwitchGroup = new ButtonGroup();
        viewSwitchGroup.add(showControlBtn);
        viewSwitchGroup.add(showPopupBtn);
        showControlBtn.addActionListener(ev -> styleCardLayout.show(styleCards, "CONTROL"));
        showPopupBtn.addActionListener(ev -> styleCardLayout.show(styleCards, "POPUP"));
        viewSwitchBar.add(new JLabel("\u8bbe\u7f6e\u533a\u57df:"));
        viewSwitchBar.add(showControlBtn);
        viewSwitchBar.add(showPopupBtn);

        styleHeader.add(presetBar);
        styleHeader.add(Box.createVerticalStrut(2));
        styleHeader.add(viewSwitchBar);

        unifiedStyleTab.add(styleHeader, BorderLayout.NORTH);
        unifiedStyleTab.add(styleCards, BorderLayout.CENTER);

        addMainTabs(tabs, dateTab, paramTab, presetTab, unifiedStyleTab, isSingleMode);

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
        } while (Integer.valueOf(JOptionPane.OK_OPTION).equals(optionPane.getValue()) && !validFont.getAsBoolean());
        dialog.dispose();

        Object selectedOption = optionPane.getValue();
        int res = (selectedOption instanceof Integer) ? ((Integer) selectedOption).intValue() : JOptionPane.CLOSED_OPTION;

        if (res == JOptionPane.OK_OPTION) {
            AntDateRangeConfig next = new AntDateRangeConfig();
            next.setLabelName(labelNameField.getText());
            next.setLabelPosition(labelInsideRadio.isSelected()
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
            next.setMaxDate(maxDatePane.update());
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
            JPanel styleTab,
            boolean singleMode
    ) {
        tabs.addTab("\u65e5\u671f\u4e0e\u57fa\u7840", wrapScroll(dateTab));
        tabs.addTab("\u53c2\u6570\u4e0e\u8054\u52a8", wrapScroll(paramTab));
        if (!singleMode) {
            tabs.addTab("\u5feb\u6377\u65e5\u671f", wrapScroll(presetTab));
        }
        tabs.addTab("\u6837\u5f0f\u8bbe\u7f6e", styleTab);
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
        target.setSeparatorText(source.getSeparatorText());
        target.setSeparatorColor(source.getSeparatorColor());
        target.setPopupInRangeBgColor(source.getPopupInRangeBgColor());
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
        private String startPlaceholder = "\u5f00\u59cb\u65e5\u671f";
        private String endPlaceholder = "\u7ed3\u675f\u65e5\u671f";
        private String selectionMode = AntDateRangeWidget.SELECTION_MODE_RANGE;
        private String valueType = AntDateRangeWidget.VALUE_TYPE_DATE;
        private int stateMode = 0; // 0=normal, 1=hover, 2=focus
        private boolean mouseHovered = false;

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
                String startPh,
                String endPh,
                String selMode,
                String valType,
                int state
        ) {
            this.app = nextApp == null ? new AntDateRangeAppearance() : nextApp.clone();
            this.labelName = label == null ? "" : label.trim();
            this.labelPosition = AntDateRangeWidget.LABEL_POSITION_INSIDE.equalsIgnoreCase(labelPos)
                    ? AntDateRangeWidget.LABEL_POSITION_INSIDE
                    : AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
            this.startPlaceholder = startPh == null ? "" : startPh;
            this.endPlaceholder = endPh == null ? "" : endPh;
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

                int valueFontStyle = (AntDateRangeAppearance.FONT_WEIGHT_BOLD.equalsIgnoreCase(app.getFontWeight())
                        || AntDateRangeAppearance.FONT_WEIGHT_SEMIBOLD.equalsIgnoreCase(app.getFontWeight()))
                        ? Font.BOLD
                        : Font.PLAIN;
                int fontSize = app.getPreviewFontSize(13);
                Font labelFont = new Font(Font.SANS_SERIF, Font.PLAIN, fontSize);
                Font valueFont = new Font(Font.SANS_SERIF, valueFontStyle, fontSize);
                g2.setFont(labelFont);
                FontMetrics fm = g2.getFontMetrics();

                boolean isSingle = AntDateRangeWidget.SELECTION_MODE_SINGLE.equals(selectionMode);
                boolean isTimeOnly = AntDateRangeWidget.VALUE_TYPE_TIME.equals(valueType);
                boolean isDateTime = AntDateRangeWidget.VALUE_TYPE_DATETIME.equals(valueType);

                int compH = 34;
                int compY = (ph - compH) / 2;
                int baseline = compY + (compH + fm.getAscent() - fm.getDescent()) / 2;

                boolean hasLabel = !labelName.isEmpty();
                boolean labelInside = hasLabel && AntDateRangeWidget.LABEL_POSITION_INSIDE.equals(labelPosition);

                int outsideLabelW = (hasLabel && !labelInside) ? Math.min(110, fm.stringWidth(labelName) + 10) : 0;
                int insideLabelW = labelInside ? Math.min(110, fm.stringWidth(labelName) + 8) : 0;
                int maxBoxW = (isSingle ? (isDateTime ? 240 : 200) : (isDateTime ? 420 : 340)) + insideLabelW;
                int boxW = Math.min(maxBoxW, Math.max(160, pw - outsideLabelW - 24));
                int totalW = outsideLabelW + boxW;
                int startX = Math.max(12, (pw - totalW) / 2);

                Color lblColor = parseHexColor(app.getLabelColor(), new Color(0x26, 0x26, 0x26));
                if (hasLabel && !labelInside) {
                    g2.setColor(lblColor);
                    g2.drawString(labelName, startX, baseline);
                }

                int rx = startX + outsideLabelW;
                int ry = compY;
                int arc = Math.min(app.getBorderRadius() * 2, compH);

                int effectiveState = stateMode == 2 ? 2 : ((stateMode == 1 || mouseHovered) ? 1 : 0);
                boolean hasBorder = !AntDateRangeAppearance.BORDER_NONE.equalsIgnoreCase(app.getBorderStyle())
                        && app.getBorderWidth() > 0;

                if (effectiveState == 2 && hasBorder) {
                    Color focusColor = parseHexColor(app.getFocusBorderColor(), new Color(0x16, 0x77, 0xFF));
                    g2.setColor(new Color(focusColor.getRed(), focusColor.getGreen(), focusColor.getBlue(), 40));
                    Stroke old = g2.getStroke();
                    g2.setStroke(new BasicStroke(Math.max(3f, app.getBorderWidth() + 3f)));
                    g2.drawRoundRect(rx - 1, ry - 1, boxW + 2, compH + 2, arc + 2, arc + 2);
                    g2.setStroke(old);
                }

                if (!"transparent".equalsIgnoreCase(app.getBackgroundColor())) {
                    g2.setColor(parseHexColor(app.getBackgroundColor(), Color.WHITE));
                    g2.fillRoundRect(rx, ry, boxW, compH, arc, arc);
                }

                if (hasBorder) {
                    Stroke old = g2.getStroke();
                    float bw = Math.max(1f, app.getBorderWidth());
                    if (AntDateRangeAppearance.BORDER_DASHED.equalsIgnoreCase(app.getBorderStyle())) {
                        g2.setStroke(new BasicStroke(bw, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 3f}, 0f));
                    } else if (AntDateRangeAppearance.BORDER_DOTTED.equalsIgnoreCase(app.getBorderStyle())) {
                        g2.setStroke(new BasicStroke(bw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER, 10f, new float[]{1.5f, 3f}, 0f));
                    } else {
                        g2.setStroke(new BasicStroke(bw));
                    }
                    Color activeBorder;
                    if (effectiveState == 2) {
                        activeBorder = parseHexColor(app.getFocusBorderColor(), new Color(0x16, 0x77, 0xFF));
                    } else if (effectiveState == 1) {
                        activeBorder = parseHexColor(app.getHoverBorderColor(), new Color(0x40, 0x96, 0xFF));
                    } else {
                        activeBorder = parseHexColor(app.getBorderColor(), new Color(0xD9, 0xD9, 0xD9));
                    }
                    g2.setColor(activeBorder);
                    g2.drawRoundRect(rx, ry, boxW, compH, arc, arc);
                    g2.setStroke(old);
                }

                boolean showIcon = !AntDateRangeAppearance.ICON_NONE.equalsIgnoreCase(app.getRightIconType());
                boolean showLeftIcon = AntDateRangeAppearance.LEFT_ICON_CALENDAR.equalsIgnoreCase(app.getLeftIconType());
                int iconY = ry + (compH - fontSize) / 2;
                int iconArea = showIcon ? fontSize + 13 : 10;
                int leftX = rx + 10;

                if (labelInside) {
                    Color inLbl = "#262626".equalsIgnoreCase(app.getLabelColor()) ? new Color(0x59, 0x59, 0x59) : lblColor;
                    g2.setColor(inLbl);
                    java.awt.Shape oldClip = g2.getClip();
                    g2.clipRect(leftX, ry, Math.max(0, insideLabelW - 4), compH);
                    g2.drawString(labelName, leftX, baseline);
                    g2.setClip(oldClip);
                    leftX += insideLabelW;
                }

                if (showLeftIcon) {
                    g2.setColor(parseHexColor(app.getLeftIconColor(), new Color(0x8C, 0x8C, 0x8C)));
                    PreviewIcon.draw(g2, AntDateRangeAppearance.ICON_CALENDAR, leftX, iconY, fontSize);
                    leftX += fontSize + 7;
                }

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

                Color textColor = parsedText;
                int availableRight = rx + boxW - iconArea;
                java.awt.Shape textClip = g2.getClip();
                g2.clipRect(leftX, ry, Math.max(0, availableRight - leftX), compH);
                if (isSingle) {
                    g2.setFont(valueFont);
                    g2.setColor(textColor);
                    if (leftX < availableRight) {
                        g2.drawString(sampleStart, leftX, baseline);
                    }
                } else {
                    String sepText = app.getSeparatorText() == null ? "\u2192" : app.getSeparatorText();
                    int sepW = Math.max(10, fm.stringWidth(sepText));
                    int contentW = Math.max(60, availableRight - leftX - 6);
                    int midX = leftX + (contentW - sepW) / 2;
                    int rightX = midX + sepW + 6;

                    g2.setFont(valueFont);
                    g2.setColor(textColor);
                    if (leftX < availableRight) {
                        g2.drawString(sampleStart, leftX, baseline);
                    }

                    g2.setFont(labelFont);
                    g2.setColor(parseHexColor(app.getSeparatorColor(), new Color(0x8C, 0x8C, 0x8C)));
                    if (midX < availableRight) {
                        g2.drawString(sepText, midX, baseline);
                    }

                    g2.setFont(valueFont);
                    g2.setColor(textColor);
                    if (rightX < availableRight) {
                        g2.drawString(sampleEnd, rightX, baseline);
                    }
                }
                g2.setClip(textClip);

                if (showIcon) {
                    int ix = rx + boxW - fontSize - 9;
                    g2.setColor(parseHexColor(app.getRightIconColor(), new Color(0x8C, 0x8C, 0x8C)));
                    if (AntDateRangeAppearance.ICON_CUSTOM.equalsIgnoreCase(app.getRightIconType())
                            && app.getRightIconCustom() != null && !app.getRightIconCustom().isEmpty()) {
                        String custom = app.getRightIconCustom().trim();
                        String glyph = (custom.startsWith("http") || custom.startsWith("data:") || custom.startsWith("/"))
                                ? "IMG"
                                : custom.substring(0, Math.min(3, custom.length()));
                        g2.drawString(glyph, ix - 2, baseline);
                    } else {
                        String type = app.getRightIconType();
                        if (isTimeOnly && AntDateRangeAppearance.ICON_CALENDAR.equalsIgnoreCase(type)) {
                            type = AntDateRangeAppearance.ICON_CLOCK;
                        }
                        PreviewIcon.draw(g2, type, ix, iconY, fontSize);
                    }
                }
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
                int calW = 216;
                int boxW = Math.min(pw - 24, presetW + calW);
                int boxH = Math.min(ph - 18, 156);
                int rx = Math.max(12, (pw - boxW) / 2);
                int ry = Math.max(8, (ph - boxH) / 2);
                int arc = Math.min(app.getPopupBorderRadius() * 2, Math.min(boxW, boxH));

                // Shadow preview
                if (!AntDateRangeAppearance.POPUP_SHADOW_NONE.equalsIgnoreCase(app.getPopupShadow())) {
                    int layers = AntDateRangeAppearance.POPUP_SHADOW_STRONG.equalsIgnoreCase(app.getPopupShadow()) ? 6
                            : (AntDateRangeAppearance.POPUP_SHADOW_LIGHT.equalsIgnoreCase(app.getPopupShadow()) ? 2 : 4);
                    int baseAlpha = AntDateRangeAppearance.POPUP_SHADOW_STRONG.equalsIgnoreCase(app.getPopupShadow()) ? 26 : 16;
                    for (int i = layers; i >= 1; i--) {
                        g2.setColor(new Color(0, 0, 0, Math.max(4, baseAlpha / i)));
                        g2.fillRoundRect(rx - i / 2, ry + i, boxW + i, boxH + i / 2, arc + i, arc + i);
                    }
                }

                Color bg = parseHexColor(app.getPopupBgColor(), Color.WHITE);
                Color border = parseHexColor(app.getPopupBorderColor(), new Color(0xF0, 0xF0, 0xF0));
                Color divider = parseHexColor(app.getPopupDividerColor(), new Color(0xF0, 0xF0, 0xF0));
                Color headerText = parseHexColor(app.getPopupHeaderTextColor(), new Color(0x26, 0x26, 0x26));
                Color bodyText = parseHexColor(app.getPopupTextColor(), new Color(0x26, 0x26, 0x26));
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
                Color presetText = parseHexColor(app.getPopupPresetTextColor(), new Color(0x26, 0x26, 0x26));
                Color presetActiveBg = parseHexColor(app.getPopupPresetActiveBgColor(), new Color(0xE6, 0xF4, 0xFF));
                Color presetActiveText = parseHexColor(app.getPopupPresetActiveTextColor(), new Color(0x16, 0x77, 0xFF));

                java.awt.geom.RoundRectangle2D clipShape = new java.awt.geom.RoundRectangle2D.Float(rx, ry, boxW, boxH, arc, arc);
                java.awt.Shape oldClip = g2.getClip();
                g2.setClip(clipShape);

                // Container background
                g2.setColor(bg);
                g2.fillRect(rx, ry, boxW, boxH);

                int fontSize = Math.max(10, Math.min(13, app.getPopupFontSize() - 2));
                Font baseFont = new Font(Font.SANS_SERIF, Font.PLAIN, fontSize);
                Font boldFont = new Font(Font.SANS_SERIF, Font.BOLD, fontSize);

                // Left presets sidebar
                if (renderPresets) {
                    g2.setColor(presetBg);
                    g2.fillRect(rx, ry, presetW, boxH);
                    g2.setColor(divider);
                    g2.drawLine(rx + presetW, ry, rx + presetW, ry + boxH);

                    String[] items = new String[]{"\u4eca\u5929", "\u6700\u8fd17\u5929", "\u672c\u6708", "\u4e0a\u6708"};
                    g2.setFont(baseFont);
                    FontMetrics pfm = g2.getFontMetrics();
                    for (int i = 0; i < items.length; i++) {
                        int iy = ry + 10 + i * 26;
                        boolean active = (i == 1);
                        if (active) {
                            g2.setColor(presetActiveBg);
                            g2.fillRoundRect(rx + 6, iy, presetW - 12, 22, 6, 6);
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
                g2.setFont(boldFont);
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
                int cellH = 22;
                int cellArc = Math.min(app.getPopupCellRadius() * 2, cellH);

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
                    int cy = gridTop + r * (cellH + 3);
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

                        g2.setFont(boldAvailable && !isDisabled && !isMuted ? boldFont : baseFont);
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
                if (app.getPopupBorderWidth() > 0) {
                    Stroke oldStroke = g2.getStroke();
                    g2.setStroke(new BasicStroke(Math.max(1f, app.getPopupBorderWidth())));
                    g2.setColor(border);
                    g2.drawRoundRect(rx, ry, boxW, boxH, arc, arc);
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

    private static void addFontRows(JPanel panel, int row, String label, JTextField field, String hint,
                                    JSpinner min, JSpinner max) {
        JPanel sizeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        sizeRow.add(field);
        sizeRow.add(new JLabel("14px / 0.75vw / 1.3vh，" + hint));
        addRow(panel, row, label, sizeRow);

        ((JSpinner.DefaultEditor) min.getEditor()).getTextField().setColumns(3);
        ((JSpinner.DefaultEditor) max.getEditor()).getTextField().setColumns(3);
        JPanel boundsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        boundsRow.add(min);
        boundsRow.add(new JLabel("至"));
        boundsRow.add(max);
        boundsRow.add(new JLabel("px，预览按 1920 × 1080 计算"));
        addRow(panel, row + 1, "vw / vh 字号范围:", boundsRow);
    }

    private static void addRow(JPanel panel, int row, String label, Component comp) {
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0;
        lc.gridy = row;
        lc.anchor = GridBagConstraints.WEST;
        lc.insets = new Insets(4, 6, 4, 8);
        panel.add(new JLabel(label), lc);

        GridBagConstraints cc = new GridBagConstraints();
        cc.gridx = 1;
        cc.gridy = row;
        cc.weightx = 1.0;
        cc.fill = GridBagConstraints.HORIZONTAL;
        cc.insets = new Insets(4, 0, 4, 6);
        panel.add(comp, cc);
    }

    private static JPanel createColorPickerRow(JTextField field) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        JButton pickBtn = new JButton("\u9009\u8272");
        pickBtn.setPreferredSize(new Dimension(60, 24));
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
