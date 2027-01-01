package com.fr.plugin.daterange.widget;

import com.fr.base.BaseFormula;
import com.fr.general.ComparatorUtils;

import java.io.Serializable;

/**
 * Snapshot carrier used by FineReport Designer's unified tabbed configuration dialog
 * to edit all AntDateRangeWidget settings atomically.
 */
public class AntDateRangeConfig implements Serializable, Cloneable {

    // Preview only. The native font remains a property of the FineReport widget.
    private int templateFontSize = 14;

    public int getTemplateFontSize() {
        return templateFontSize;
    }

    private String labelName = "";
    private String labelPosition = AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
    private boolean allowBlank = true;
    private String errorMessage = "";
    private boolean allowClear = true;

    private String selectionMode = AntDateRangeWidget.SELECTION_MODE_RANGE;
    private String valueType = AntDateRangeWidget.VALUE_TYPE_DATE;
    private Object defaultStartDate = null;
    private Object defaultEndDate = null;
    private String defaultQuickRange = "";
    private Object minDate = null;
    private Object maxDate = null;
    private Object allowedDates = null;
    private boolean allowedDatesFilterByDisplayYear = false;
    private String formatText = "YYYY-MM-DD";
    private boolean showTime = false;
    private String timeFormat = "HH:mm:ss";
    private String startPlaceholder = "\u5f00\u59cb\u65e5\u671f";
    private String endPlaceholder = "\u7ed3\u675f\u65e5\u671f";
    private boolean fitContainer = true;

    private String paramMode = AntDateRangeWidget.PARAM_MODE_DUAL;
    private String startParamName = "startDate";
    private String endParamName = "endDate";
    private String separator = ",";
    private boolean autoQuery = false;

    private boolean enablePresets = true;
    private String enabledPresets = AntDateRangeWidget.DEFAULT_ENABLED_PRESETS;

    private AntDateRangeAppearance appearanceConfig = new AntDateRangeAppearance();

    public AntDateRangeConfig() {
    }

    public static AntDateRangeConfig fromWidget(AntDateRangeWidget w) {
        AntDateRangeConfig cfg = new AntDateRangeConfig();
        if (w.getFontSize() > 0) cfg.templateFontSize = w.getFontSize();
        cfg.labelName = w.getLabelName() == null ? "" : w.getLabelName();
        cfg.labelPosition = w.getLabelPosition();
        cfg.allowBlank = w.isAllowBlank();
        cfg.errorMessage = w.getErrorMessage() == null ? "" : w.getErrorMessage();
        cfg.allowClear = w.isAllowClear();

        cfg.selectionMode = w.getSelectionMode();
        cfg.valueType = w.getValueTypeMode();
        cfg.defaultStartDate = cloneDateOrFormula(w.getDefaultStartDate());
        cfg.defaultEndDate = cloneDateOrFormula(w.getDefaultEndDate());
        cfg.defaultQuickRange = w.getDefaultQuickRange();
        cfg.minDate = cloneDateOrFormula(w.getMinDate());
        cfg.maxDate = cloneDateOrFormula(w.getMaxDate());
        cfg.allowedDates = cloneDateOrFormula(w.getAllowedDates());
        cfg.allowedDatesFilterByDisplayYear = w.isAllowedDatesFilterByDisplayYear();
        cfg.formatText = w.getFormatText();
        cfg.showTime = w.isShowTime();
        cfg.timeFormat = w.getTimeFormat();
        cfg.startPlaceholder = w.getStartPlaceholder();
        cfg.endPlaceholder = w.getEndPlaceholder();
        cfg.fitContainer = w.isFitContainer();

        cfg.paramMode = w.getParamMode();
        cfg.startParamName = w.getStartParamName();
        cfg.endParamName = w.getEndParamName();
        cfg.separator = w.getSeparator();
        cfg.autoQuery = w.isAutoQuery();

        cfg.enablePresets = w.isEnablePresets();
        cfg.enabledPresets = w.getEnabledPresets();

        cfg.appearanceConfig = w.getAppearanceConfig().clone();
        return cfg;
    }

    public void applyToWidget(AntDateRangeWidget w) {
        w.setLabelName(this.labelName == null ? "" : this.labelName);
        w.setLabelPosition(this.labelPosition);
        w.setAllowBlank(this.allowBlank);
        w.setErrorMessage(this.errorMessage == null ? "" : this.errorMessage);
        w.setAllowClear(this.allowClear);

        w.setSelectionMode(this.selectionMode);
        w.setValueTypeMode(this.valueType);
        w.setFormatText(this.formatText);
        w.setTimeFormat(this.timeFormat);
        w.setDefaultStartDate(this.defaultStartDate);
        w.setDefaultEndDate(this.defaultEndDate);
        w.setDefaultQuickRange(this.defaultQuickRange);
        w.setMinDate(this.minDate);
        w.setMaxDate(this.maxDate);
        w.setAllowedDates(this.allowedDates);
        w.setAllowedDatesFilterByDisplayYear(this.allowedDatesFilterByDisplayYear);
        w.setStartPlaceholder(this.startPlaceholder);
        w.setEndPlaceholder(this.endPlaceholder);
        w.setFitContainer(this.fitContainer);

        w.setParamMode(this.paramMode);
        w.setStartParamName(this.startParamName);
        w.setEndParamName(this.endParamName);
        w.setSeparator(this.separator);
        w.setAutoQuery(this.autoQuery);

        w.setEnablePresets(this.enablePresets);
        w.setEnabledPresets(this.enabledPresets);

        w.setAppearanceConfig(this.appearanceConfig == null ? new AntDateRangeAppearance() : this.appearanceConfig.clone());
    }

    private static Object cloneDateOrFormula(Object val) {
        if (val instanceof BaseFormula) {
            try {
                return ((BaseFormula) val).clone();
            } catch (CloneNotSupportedException ignored) {
                return val;
            }
        }
        if (val instanceof java.util.Date) {
            return new java.util.Date(((java.util.Date) val).getTime());
        }
        return val;
    }

    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName == null ? "" : labelName;
    }

    public String getLabelPosition() {
        return labelPosition;
    }

    public void setLabelPosition(String labelPosition) {
        this.labelPosition = AntDateRangeWidget.LABEL_POSITION_INSIDE.equalsIgnoreCase(labelPosition)
                ? AntDateRangeWidget.LABEL_POSITION_INSIDE
                : AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
    }

    public boolean isAllowBlank() {
        return allowBlank;
    }

    public void setAllowBlank(boolean allowBlank) {
        this.allowBlank = allowBlank;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage == null ? "" : errorMessage;
    }

    public boolean isAllowClear() {
        return allowClear;
    }

    public void setAllowClear(boolean allowClear) {
        this.allowClear = allowClear;
    }

    public Object getDefaultStartDate() {
        return defaultStartDate;
    }

    public void setDefaultStartDate(Object defaultStartDate) {
        this.defaultStartDate = defaultStartDate;
    }

    public Object getDefaultEndDate() {
        return defaultEndDate;
    }

    public void setDefaultEndDate(Object defaultEndDate) {
        this.defaultEndDate = defaultEndDate;
    }

    public String getDefaultQuickRange() {
        return defaultQuickRange;
    }

    public void setDefaultQuickRange(String defaultQuickRange) {
        this.defaultQuickRange = defaultQuickRange == null ? "" : defaultQuickRange;
    }

    public Object getMinDate() {
        return minDate;
    }

    public void setMinDate(Object minDate) {
        this.minDate = minDate;
    }

    public Object getMaxDate() {
        return maxDate;
    }

    public void setMaxDate(Object maxDate) {
        this.maxDate = maxDate;
    }

    public Object getAllowedDates() {
        return allowedDates;
    }

    public void setAllowedDates(Object allowedDates) {
        this.allowedDates = allowedDates;
    }

    public boolean isAllowedDatesFilterByDisplayYear() {
        return allowedDatesFilterByDisplayYear;
    }

    public void setAllowedDatesFilterByDisplayYear(boolean allowedDatesFilterByDisplayYear) {
        this.allowedDatesFilterByDisplayYear = allowedDatesFilterByDisplayYear;
    }

    public String getFormatText() {
        return formatText;
    }

    public void setFormatText(String formatText) {
        this.formatText = formatText == null || formatText.trim().isEmpty() ? "YYYY-MM-DD" : formatText.trim();
    }

    public String getSelectionMode() {
        return selectionMode;
    }

    public void setSelectionMode(String selectionMode) {
        this.selectionMode = AntDateRangeWidget.SELECTION_MODE_SINGLE.equalsIgnoreCase(selectionMode)
                ? AntDateRangeWidget.SELECTION_MODE_SINGLE
                : AntDateRangeWidget.SELECTION_MODE_RANGE;
    }

    public String getValueTypeMode() {
        return valueType;
    }

    public void setValueTypeMode(String valueType) {
        if (AntDateRangeWidget.VALUE_TYPE_TIME.equalsIgnoreCase(valueType)) {
            this.valueType = AntDateRangeWidget.VALUE_TYPE_TIME;
            this.showTime = false;
        } else if (AntDateRangeWidget.VALUE_TYPE_DATETIME.equalsIgnoreCase(valueType)) {
            this.valueType = AntDateRangeWidget.VALUE_TYPE_DATETIME;
            this.showTime = true;
        } else {
            this.valueType = AntDateRangeWidget.VALUE_TYPE_DATE;
            this.showTime = false;
        }
    }

    public boolean isShowTime() {
        return AntDateRangeWidget.VALUE_TYPE_DATETIME.equals(this.valueType) || showTime;
    }

    public void setShowTime(boolean showTime) {
        this.showTime = showTime;
        if (showTime && AntDateRangeWidget.VALUE_TYPE_DATE.equals(this.valueType)) {
            this.valueType = AntDateRangeWidget.VALUE_TYPE_DATETIME;
        } else if (!showTime && AntDateRangeWidget.VALUE_TYPE_DATETIME.equals(this.valueType)) {
            this.valueType = AntDateRangeWidget.VALUE_TYPE_DATE;
        }
    }

    public String getTimeFormat() {
        return timeFormat;
    }

    public void setTimeFormat(String timeFormat) {
        this.timeFormat = timeFormat == null || timeFormat.trim().isEmpty() ? "HH:mm:ss" : timeFormat.trim();
    }

    public String getStartPlaceholder() {
        return startPlaceholder;
    }

    public void setStartPlaceholder(String startPlaceholder) {
        this.startPlaceholder = startPlaceholder == null ? "" : startPlaceholder;
    }

    public String getEndPlaceholder() {
        return endPlaceholder;
    }

    public void setEndPlaceholder(String endPlaceholder) {
        this.endPlaceholder = endPlaceholder == null ? "" : endPlaceholder;
    }

    public boolean isFitContainer() {
        return fitContainer;
    }

    public void setFitContainer(boolean fitContainer) {
        this.fitContainer = fitContainer;
    }

    public String getParamMode() {
        return paramMode;
    }

    public void setParamMode(String paramMode) {
        this.paramMode = AntDateRangeWidget.PARAM_MODE_SINGLE.equalsIgnoreCase(paramMode)
                ? AntDateRangeWidget.PARAM_MODE_SINGLE
                : AntDateRangeWidget.PARAM_MODE_DUAL;
    }

    public String getStartParamName() {
        return startParamName;
    }

    public void setStartParamName(String startParamName) {
        this.startParamName = startParamName == null ? "" : startParamName.trim();
    }

    public String getEndParamName() {
        return endParamName;
    }

    public void setEndParamName(String endParamName) {
        this.endParamName = endParamName == null ? "" : endParamName.trim();
    }

    public String getSeparator() {
        return separator;
    }

    public void setSeparator(String separator) {
        this.separator = separator == null || separator.isEmpty() ? "," : separator;
    }

    public boolean isAutoQuery() {
        return autoQuery;
    }

    public void setAutoQuery(boolean autoQuery) {
        this.autoQuery = autoQuery;
    }

    public boolean isEnablePresets() {
        return enablePresets;
    }

    public void setEnablePresets(boolean enablePresets) {
        this.enablePresets = enablePresets;
    }

    public String getEnabledPresets() {
        return enabledPresets;
    }

    public void setEnabledPresets(String enabledPresets) {
        this.enabledPresets = enabledPresets == null ? "" : enabledPresets.trim();
    }

    public AntDateRangeAppearance getAppearanceConfig() {
        if (appearanceConfig == null) {
            appearanceConfig = new AntDateRangeAppearance();
        }
        return appearanceConfig;
    }

    public void setAppearanceConfig(AntDateRangeAppearance appearanceConfig) {
        this.appearanceConfig = appearanceConfig == null ? new AntDateRangeAppearance() : appearanceConfig.clone();
    }

    @Override
    public AntDateRangeConfig clone() {
        AntDateRangeConfig copy = new AntDateRangeConfig();
        copy.templateFontSize = this.templateFontSize;
        copy.labelName = this.labelName;
        copy.labelPosition = this.labelPosition;
        copy.allowBlank = this.allowBlank;
        copy.errorMessage = this.errorMessage;
        copy.allowClear = this.allowClear;
        copy.selectionMode = this.selectionMode;
        copy.valueType = this.valueType;
        copy.defaultStartDate = cloneDateOrFormula(this.defaultStartDate);
        copy.defaultEndDate = cloneDateOrFormula(this.defaultEndDate);
        copy.defaultQuickRange = this.defaultQuickRange;
        copy.minDate = cloneDateOrFormula(this.minDate);
        copy.maxDate = cloneDateOrFormula(this.maxDate);
        copy.allowedDates = cloneDateOrFormula(this.allowedDates);
        copy.allowedDatesFilterByDisplayYear = this.allowedDatesFilterByDisplayYear;
        copy.formatText = this.formatText;
        copy.showTime = this.showTime;
        copy.timeFormat = this.timeFormat;
        copy.startPlaceholder = this.startPlaceholder;
        copy.endPlaceholder = this.endPlaceholder;
        copy.fitContainer = this.fitContainer;
        copy.paramMode = this.paramMode;
        copy.startParamName = this.startParamName;
        copy.endParamName = this.endParamName;
        copy.separator = this.separator;
        copy.autoQuery = this.autoQuery;
        copy.enablePresets = this.enablePresets;
        copy.enabledPresets = this.enabledPresets;
        copy.appearanceConfig = this.appearanceConfig == null ? new AntDateRangeAppearance() : this.appearanceConfig.clone();
        return copy;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof AntDateRangeConfig)) return false;
        AntDateRangeConfig o = (AntDateRangeConfig) obj;
        return this.allowBlank == o.allowBlank
                && this.allowClear == o.allowClear
                && this.allowedDatesFilterByDisplayYear == o.allowedDatesFilterByDisplayYear
                && this.showTime == o.showTime
                && this.fitContainer == o.fitContainer
                && this.autoQuery == o.autoQuery
                && this.enablePresets == o.enablePresets
                && ComparatorUtils.equals(this.labelName, o.labelName)
                && ComparatorUtils.equals(this.labelPosition, o.labelPosition)
                && ComparatorUtils.equals(this.errorMessage, o.errorMessage)
                && ComparatorUtils.equals(this.selectionMode, o.selectionMode)
                && ComparatorUtils.equals(this.valueType, o.valueType)
                && ComparatorUtils.equals(this.defaultStartDate, o.defaultStartDate)
                && ComparatorUtils.equals(this.defaultEndDate, o.defaultEndDate)
                && ComparatorUtils.equals(this.defaultQuickRange, o.defaultQuickRange)
                && ComparatorUtils.equals(this.minDate, o.minDate)
                && ComparatorUtils.equals(this.maxDate, o.maxDate)
                && ComparatorUtils.equals(this.allowedDates, o.allowedDates)
                && ComparatorUtils.equals(this.formatText, o.formatText)
                && ComparatorUtils.equals(this.timeFormat, o.timeFormat)
                && ComparatorUtils.equals(this.startPlaceholder, o.startPlaceholder)
                && ComparatorUtils.equals(this.endPlaceholder, o.endPlaceholder)
                && ComparatorUtils.equals(this.paramMode, o.paramMode)
                && ComparatorUtils.equals(this.startParamName, o.startParamName)
                && ComparatorUtils.equals(this.endParamName, o.endParamName)
                && ComparatorUtils.equals(this.separator, o.separator)
                && ComparatorUtils.equals(this.enabledPresets, o.enabledPresets)
                && ComparatorUtils.equals(this.getAppearanceConfig(), o.getAppearanceConfig());
    }

    @Override
    public String toString() {
        String selDesc = AntDateRangeWidget.SELECTION_MODE_SINGLE.equals(selectionMode) ? "\u5355\u9009" : "\u8303\u56f4";
        String typeDesc;
        if (AntDateRangeWidget.VALUE_TYPE_TIME.equals(valueType)) {
            typeDesc = "\u65f6\u95f4(" + timeFormat + ")";
        } else if (AntDateRangeWidget.VALUE_TYPE_DATETIME.equals(valueType)) {
            typeDesc = "\u65e5\u671f+\u65f6\u95f4";
        } else {
            typeDesc = "\u65e5\u671f(" + formatText + ")";
        }
        return selDesc + " | " + typeDesc;
    }
}
