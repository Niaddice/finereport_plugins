package com.fr.plugin.daterange.widget;

import com.fr.base.BaseFormula;
import com.fr.base.BaseScriptUtils;
import com.fr.base.ParameterMapNameSpace;
import com.fr.config.DayOfWeek;
import com.fr.config.ServerPreferenceConfig;
import com.fr.config.dao.DaoContext;
import com.fr.form.FormUtils;
import com.fr.form.data.DataBinding;
import com.fr.form.ui.DataControl;
import com.fr.form.ui.FieldEditor;
import com.fr.form.ui.WidgetValue;
import com.fr.form.ui.concept.data.ValueInitializer;
import com.fr.general.ComparatorUtils;
import com.fr.json.JSONArray;
import com.fr.json.JSONException;
import com.fr.json.JSONObject;
import com.fr.script.Calculator;
import com.fr.stable.ArrayProvider;
import com.fr.stable.StringUtils;
import com.fr.stable.core.NodeVisitor;
import com.fr.stable.script.CalculatorProvider;
import com.fr.stable.script.NameSpace;
import com.fr.stable.web.Repository;
import com.fr.stable.web.SessionProvider;
import com.fr.stable.xml.XMLPrintWriter;
import com.fr.stable.xml.XMLableReader;
import com.fr.web.core.TemplateSessionIDInfo;

import javax.servlet.http.HttpServletRequest;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * FineReport 10.0 Date Range Picker widget model backed by Ant Design Vue RangePicker.
 * Supports FineReport formulas (BaseFormula) or fixed dates for default start/end and min/max dates,
 * and forwards labelName so Web preview renders an inline component label when configured.
 */
public class AntDateRangeWidget extends FieldEditor implements DataControl {

    public static final String XTYPE = "antdaterangepicker";

    public static final String SELECTION_MODE_RANGE = "range";
    public static final String SELECTION_MODE_SINGLE = "single";

    public static final String VALUE_TYPE_DATE = "date";
    public static final String VALUE_TYPE_TIME = "time";
    public static final String VALUE_TYPE_DATETIME = "datetime";

    public static final String PARAM_MODE_DUAL = "dual";
    public static final String PARAM_MODE_SINGLE = "single";

    public static final String LABEL_POSITION_OUTSIDE = "outside";
    public static final String LABEL_POSITION_INSIDE = "inside";

    public static final String EVENT_SELECTING = "selecting";
    public static final String EVENT_CLEAR = "clear";
    public static final String EVENT_OPEN = "open";
    public static final String EVENT_CLOSE = "close";

    public static final String DEFAULT_ENABLED_PRESETS =
            "today,yesterday,last7Days,last30Days,thisWeek,lastWeek,thisMonth,lastMonth,thisQuarter,lastQuarter,thisYear,ytd";

    public static final String DISPLAY_YEAR_VAR = "displayYear";

    private static final String XML_NODE_ATTR = "AntDateRangeAttr";
    private static final String ISO_DATE_PATTERN = "yyyy-MM-dd";
    private static final String[] DATE_ONLY_PATTERNS = {
            ISO_DATE_PATTERN, "yyyy/MM/dd", "yyyy.MM.dd", "yyyy年MM月dd日", "yyyyMMdd", "MM/dd/yyyy"
    };
    private static final String EMPTY_WHITELIST = "[]";
    private static final int MAX_ALLOWED_RANGE_EXPANSION_DAYS = 3660;

    private boolean allowClear = true;
    private String defaultStartDate = "";
    private BaseFormula defaultStartDateFormula = null;
    private String defaultEndDate = "";
    private BaseFormula defaultEndDateFormula = null;
    private String defaultQuickRange = "";
    private String minDate = "";
    private BaseFormula minDateFormula = null;
    private String maxDate = "";
    private BaseFormula maxDateFormula = null;
    private String allowedDates = "";
    private BaseFormula allowedDatesFormula = null;
    private boolean allowedDatesFilterByDisplayYear = false;
    private String selectionMode = SELECTION_MODE_RANGE;
    private String valueType = VALUE_TYPE_DATE;
    private String formatText = "YYYY-MM-DD";
    private boolean showTime = false;
    private String timeFormat = "HH:mm:ss";

    private String paramMode = PARAM_MODE_DUAL;
    private String startParamName = "startDate";
    private String endParamName = "endDate";
    private String separator = ",";
    private boolean autoQuery = false;

    private boolean enablePresets = true;
    private String enabledPresets = DEFAULT_ENABLED_PRESETS;

    private String startPlaceholder = "\u5f00\u59cb\u65e5\u671f";
    private String endPlaceholder = "\u7ed3\u675f\u65e5\u671f";
    private String labelPosition = LABEL_POSITION_OUTSIDE;
    private boolean fitContainer = true;
    private AntDateRangeAppearance appearanceConfig = new AntDateRangeAppearance();
    private ValueInitializer widgetValue = new WidgetValue();

    public AntDateRangeWidget() {
        super();
        this.fontSize = 14;
    }

    @Override
    public String getXType() {
        return XTYPE;
    }

    @Override
    public int[] getValueType() {
        return new int[]{TYPE_STRING, TYPE_FORMULA};
    }

    @Override
    public ValueInitializer getWidgetValue() {
        if (!hasConfiguredDefault()) {
            return widgetValue;
        }
        return new DynamicDefaultWidgetValue();
    }

    @Override
    public void setWidgetValue(ValueInitializer widgetValue) {
        this.widgetValue = widgetValue == null ? new WidgetValue() : widgetValue;
    }

    private boolean hasConfiguredDefault() {
        if (!VALUE_TYPE_TIME.equals(valueType) && StringUtils.isNotBlank(defaultQuickRange)) {
            return true;
        }
        if (StringUtils.isNotBlank(defaultStartDate)
                || (defaultStartDateFormula != null && !defaultStartDateFormula.isEmpty())) {
            return true;
        }
        if (!SELECTION_MODE_SINGLE.equals(selectionMode)
                && (StringUtils.isNotBlank(defaultEndDate)
                || (defaultEndDateFormula != null && !defaultEndDateFormula.isEmpty()))) {
            return true;
        }
        return false;
    }

    private boolean hasFormulaDefault() {
        return (defaultStartDateFormula != null && !defaultStartDateFormula.isEmpty())
                || (!SELECTION_MODE_SINGLE.equals(selectionMode)
                && defaultEndDateFormula != null && !defaultEndDateFormula.isEmpty())
                || (minDateFormula != null && !minDateFormula.isEmpty())
                || (maxDateFormula != null && !maxDateFormula.isEmpty())
                || (allowedDatesFormula != null && !allowedDatesFormula.isEmpty());
    }

    /**
     * Bridges AntDateRangeWidget's default date / dynamic quick range / formula configuration
     * into FineReport's DataControl.getWidgetValue() lifecycle (used by Form.getWidgetDefaultValueMap
     * and FormSessionIDInfor.putBodyParams on initial page load and refresh).
     */
    private final class DynamicDefaultWidgetValue extends WidgetValue {
        @Override
        public Object getValue() {
            if (hasFormulaDefault()) {
                return DataBinding.empty;
            }
            String defVal = getDataBindDefaultValue(null);
            return StringUtils.isEmpty(defVal) ? null : defVal;
        }

        @Override
        public Object executeResult(CalculatorProvider calculator) {
            String defVal = getDataBindDefaultValue(calculator);
            return StringUtils.isEmpty(defVal) ? null : defVal;
        }

        @Override
        public String getDisplayValue() {
            String defVal = getDataBindDefaultValue(null);
            return defVal == null ? "" : defVal;
        }
    }

    @Override
    public void createValueResult(CalculatorProvider calculator, JSONObject jo) {
        if (jo == null) {
            return;
        }
        try {
            Calculator calc = calculator instanceof Calculator ? (Calculator) calculator : null;
            String defVal = getDataBindDefaultValue(calc);
            String wName = getWidgetName();
            if (StringUtils.isNotEmpty(wName)) {
                jo.put(wName.toUpperCase(), defVal == null ? "" : defVal);
            }
            if (!SELECTION_MODE_SINGLE.equals(selectionMode) && PARAM_MODE_DUAL.equals(paramMode)) {
                String[] pair = resolveEffectiveDefaultPair(calc);
                if (pair != null) {
                    String sp = StringUtils.isBlank(startParamName) ? "startDate" : startParamName.trim();
                    String ep = StringUtils.isBlank(endParamName) ? "endDate" : endParamName.trim();
                    if (StringUtils.isNotEmpty(sp)) {
                        jo.put(sp.toUpperCase(), pair[0]);
                    }
                    if (StringUtils.isNotEmpty(ep)) {
                        jo.put(ep.toUpperCase(), pair[1]);
                    }
                }
            }
        } catch (JSONException ignored) {
            // Keep resilient
        }
    }

    @Override
    public String getDataBindDefaultValue(CalculatorProvider calculator) {
        Calculator calc = calculator instanceof Calculator ? (Calculator) calculator : null;
        if (SELECTION_MODE_SINGLE.equals(selectionMode)) {
            return resolveEffectiveDefaultSingle(calc);
        }
        String[] pair = resolveEffectiveDefaultPair(calc);
        if (pair != null && StringUtils.isNotEmpty(pair[0]) && StringUtils.isNotEmpty(pair[1])) {
            String sep = StringUtils.isEmpty(separator) ? "," : separator;
            return pair[0] + sep + pair[1];
        }
        return "";
    }

    @Override
    public String[] supportedEvents() {
        return new String[]{
                AFTERINIT,
                EVENT_SELECTING,
                AFTEREDIT,
                CHANGE,
                EVENT_CLEAR,
                EVENT_OPEN,
                EVENT_CLOSE,
                STOPEDIT
        };
    }

    @Override
    public String[] dependence(CalculatorProvider calculator) {
        Set<String> deps = new LinkedHashSet<>();
        String[] superDeps = super.dependence(calculator);
        if (superDeps != null) {
            Collections.addAll(deps, superDeps);
        }
        collectFormulaDeps(deps, defaultStartDateFormula, calculator);
        collectFormulaDeps(deps, defaultEndDateFormula, calculator);
        collectFormulaDeps(deps, minDateFormula, calculator);
        collectFormulaDeps(deps, maxDateFormula, calculator);
        collectFormulaDeps(deps, allowedDatesFormula, calculator);
        if (allowedDatesFilterByDisplayYear) {
            Iterator<String> it = deps.iterator();
            while (it.hasNext()) {
                String dep = it.next();
                if (dep != null && (DISPLAY_YEAR_VAR.equalsIgnoreCase(dep)
                        || ("$" + DISPLAY_YEAR_VAR).equalsIgnoreCase(dep))) {
                    it.remove();
                }
            }
        }
        return deps.toArray(new String[0]);
    }

    private void collectFormulaDeps(Set<String> deps, BaseFormula formula, CalculatorProvider calculator) {
        if (formula == null || formula.isEmpty()) {
            return;
        }
        try {
            String[] formDeps = FormUtils.getDependence(formula, calculator);
            if (formDeps != null) {
                Collections.addAll(deps, formDeps);
            }
            String[] scriptDeps = BaseScriptUtils.getDependenceByFormula(formula.getPureContent());
            if (scriptDeps != null) {
                Collections.addAll(deps, scriptDeps);
            }
            String[] formulaDeps = formula.dependence(calculator);
            if (formulaDeps != null) {
                Collections.addAll(deps, formulaDeps);
            }
        } catch (Exception ignored) {
            // Keep resilient if formula syntax is incomplete during design-time editing
        }
    }

    public boolean isAllowClear() {
        return allowClear;
    }

    public void setAllowClear(boolean allowClear) {
        this.allowClear = allowClear;
    }

    // --- Default Start Date (supports Date, BaseFormula, or String) ---

    public Object getDefaultStartDate() {
        return toEditorValue(defaultStartDate, defaultStartDateFormula);
    }

    public void setDefaultStartDate(Object value) {
        ParsedDateOrFormula parsed = parseDateOrFormula(value);
        this.defaultStartDate = parsed.literal;
        this.defaultStartDateFormula = parsed.formula;
    }

    public String getDefaultStartDateRaw() {
        return toRawString(defaultStartDate, defaultStartDateFormula);
    }

    // --- Default End Date (supports Date, BaseFormula, or String) ---

    public Object getDefaultEndDate() {
        return toEditorValue(defaultEndDate, defaultEndDateFormula);
    }

    public void setDefaultEndDate(Object value) {
        ParsedDateOrFormula parsed = parseDateOrFormula(value);
        this.defaultEndDate = parsed.literal;
        this.defaultEndDateFormula = parsed.formula;
    }

    public String getDefaultEndDateRaw() {
        return toRawString(defaultEndDate, defaultEndDateFormula);
    }

    // --- Default Quick Range ---

    public String getDefaultQuickRange() {
        return defaultQuickRange;
    }

    public void setDefaultQuickRange(String defaultQuickRange) {
        this.defaultQuickRange = defaultQuickRange == null ? "" : defaultQuickRange.trim();
    }

    // --- Min Date (supports Date, BaseFormula, or String) ---

    public Object getMinDate() {
        return toEditorValue(minDate, minDateFormula);
    }

    public void setMinDate(Object value) {
        ParsedDateOrFormula parsed = parseDateOrFormula(value);
        this.minDate = parsed.literal;
        this.minDateFormula = parsed.formula;
    }

    public String getMinDateRaw() {
        return toRawString(minDate, minDateFormula);
    }

    // --- Max Date (supports Date, BaseFormula, or String) ---

    public Object getMaxDate() {
        // Preserve the distinction between an explicit midnight and a date-only upper bound.
        if (maxDateFormula == null && isShowTime() && StringUtils.isNotBlank(maxDate)) {
            return maxDate;
        }
        return toEditorValue(maxDate, maxDateFormula);
    }

    public void setMaxDate(Object value) {
        if (value instanceof java.sql.Date) {
            value = formatJavaDate((Date) value, ISO_DATE_PATTERN);
        }
        ParsedDateOrFormula parsed = parseDateOrFormula(value);
        this.maxDate = parsed.literal;
        this.maxDateFormula = parsed.formula;
    }

    public String getMaxDateRaw() {
        return toRawString(maxDate, maxDateFormula);
    }

    // --- Allowed Dates Whitelist (supports BaseFormula returning array/dataset/string, or literal date list/ranges) ---

    public Object getAllowedDates() {
        if (allowedDatesFormula != null && !allowedDatesFormula.isEmpty()) {
            return allowedDatesFormula;
        }
        return StringUtils.isBlank(allowedDates) ? null : allowedDates;
    }

    public void setAllowedDates(Object value) {
        ParsedDateOrFormula parsed = parseAllowedDatesOrFormula(value);
        this.allowedDates = parsed.literal;
        this.allowedDatesFormula = parsed.formula;
    }

    public String getAllowedDatesRaw() {
        return toRawString(allowedDates, allowedDatesFormula);
    }

    public boolean hasAllowedDatesConfigured() {
        return (allowedDatesFormula != null && !allowedDatesFormula.isEmpty())
                || StringUtils.isNotBlank(allowedDates);
    }

    public boolean isAllowedDatesFilterByDisplayYear() {
        return allowedDatesFilterByDisplayYear;
    }

    public void setAllowedDatesFilterByDisplayYear(boolean allowedDatesFilterByDisplayYear) {
        this.allowedDatesFilterByDisplayYear = allowedDatesFilterByDisplayYear;
    }

    public String getSelectionMode() {
        return selectionMode;
    }

    public void setSelectionMode(String selectionMode) {
        if (SELECTION_MODE_SINGLE.equalsIgnoreCase(selectionMode)) {
            this.selectionMode = SELECTION_MODE_SINGLE;
        } else {
            this.selectionMode = SELECTION_MODE_RANGE;
        }
    }

    public String getValueTypeMode() {
        return valueType;
    }

    public void setValueTypeMode(String valueType) {
        if (VALUE_TYPE_TIME.equalsIgnoreCase(valueType)) {
            this.valueType = VALUE_TYPE_TIME;
            this.showTime = false;
        } else if (VALUE_TYPE_DATETIME.equalsIgnoreCase(valueType)) {
            this.valueType = VALUE_TYPE_DATETIME;
            this.showTime = true;
        } else {
            this.valueType = VALUE_TYPE_DATE;
            this.showTime = false;
        }
    }

    public String getFormatText() {
        return formatText;
    }

    public void setFormatText(String formatText) {
        this.formatText = StringUtils.isBlank(formatText) ? "YYYY-MM-DD" : formatText.trim();
    }

    public boolean isShowTime() {
        return VALUE_TYPE_DATETIME.equals(valueType) || showTime;
    }

    public void setShowTime(boolean showTime) {
        this.showTime = showTime;
        if (showTime && VALUE_TYPE_DATE.equals(this.valueType)) {
            this.valueType = VALUE_TYPE_DATETIME;
        } else if (!showTime && VALUE_TYPE_DATETIME.equals(this.valueType)) {
            this.valueType = VALUE_TYPE_DATE;
        }
    }

    public String getTimeFormat() {
        return timeFormat;
    }

    public void setTimeFormat(String timeFormat) {
        this.timeFormat = StringUtils.isBlank(timeFormat) ? "HH:mm:ss" : timeFormat.trim();
    }

    /**
     * Resolves effective Day.js display & value format for date, time, or datetime valueType.
     */
    public String getEffectiveFormatText() {
        String base = StringUtils.isBlank(formatText) ? "YYYY-MM-DD" : formatText.trim();
        String tf = StringUtils.isBlank(timeFormat) ? "HH:mm:ss" : timeFormat.trim();

        if (VALUE_TYPE_TIME.equals(valueType)) {
            boolean hasDateTokens = base.contains("Y") || base.contains("y") || base.contains("D") || base.contains("d");
            boolean hasTimeTokens = base.contains("H") || base.contains("h") || base.contains("m") || base.contains("s");
            return (!hasDateTokens && hasTimeTokens) ? base : tf;
        }
        if (VALUE_TYPE_DATETIME.equals(valueType) || showTime) {
            if (base.contains("H") || base.contains("h") || base.contains("m") || base.contains("s")) {
                return base;
            }
            return base + " " + tf;
        }
        return base;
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

    /**
     * Quick preset selector exposed directly in Designer's property sheet.
     * Choosing any named built-in theme preset applies its full control + popup appearance.
     */
    public String getStylePreset() {
        return getAppearanceConfig().getStylePreset();
    }

    public void setStylePreset(String stylePreset) {
        if (AntDateRangeAppearance.PRESET_CUSTOM.equalsIgnoreCase(stylePreset)) {
            getAppearanceConfig().setStylePreset(AntDateRangeAppearance.PRESET_CUSTOM);
            return;
        }
        if (AntDateRangeAppearance.isUserPresetKey(stylePreset)) {
            AntDateRangeAppearance saved = CustomStylePresetStore.findPresetByKey(stylePreset);
            if (saved != null) {
                if (!saved.getPresetLabelPosition().isEmpty()) {
                    setLabelPosition(saved.getPresetLabelPosition());
                    saved.setPresetLabelPosition("");
                }
                this.appearanceConfig = saved;
            } else {
                // Keep existing saved appearance intact when preset is missing on another machine
                getAppearanceConfig().setStylePreset(stylePreset.trim());
            }
            return;
        }
        AntDateRangeAppearance preset = AntDateRangeAppearance.createPreset(stylePreset);
        preset.copyBaseFontsFrom(getAppearanceConfig());
        this.appearanceConfig = preset;
    }

    /**
     * Unified configuration snapshot getter/setter used by the Designer's tabbed popup dialog.
     */
    public AntDateRangeConfig getWidgetConfig() {
        return AntDateRangeConfig.fromWidget(this);
    }

    public void setWidgetConfig(AntDateRangeConfig config) {
        if (config != null) {
            config.applyToWidget(this);
        }
    }

    public String getParamMode() {
        return paramMode;
    }

    public void setParamMode(String paramMode) {
        if (PARAM_MODE_SINGLE.equalsIgnoreCase(paramMode)) {
            this.paramMode = PARAM_MODE_SINGLE;
        } else {
            this.paramMode = PARAM_MODE_DUAL;
        }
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
        this.separator = StringUtils.isEmpty(separator) ? "," : separator;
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

    public String getLabelPosition() {
        return labelPosition;
    }

    public void setLabelPosition(String labelPosition) {
        if (LABEL_POSITION_INSIDE.equalsIgnoreCase(labelPosition)) {
            this.labelPosition = LABEL_POSITION_INSIDE;
        } else {
            this.labelPosition = LABEL_POSITION_OUTSIDE;
        }
    }

    public boolean isFitContainer() {
        return fitContainer;
    }

    public void setFitContainer(boolean fitContainer) {
        this.fitContainer = fitContainer;
    }

    // --- Formula & Date Helper Methods ---

    private static final class ParsedDateOrFormula {
        final String literal;
        final BaseFormula formula;

        ParsedDateOrFormula(String literal, BaseFormula formula) {
            this.literal = literal;
            this.formula = formula;
        }
    }

    private ParsedDateOrFormula parseDateOrFormula(Object value) {
        if (value == null) {
            return new ParsedDateOrFormula("", null);
        }
        if (value instanceof BaseFormula) {
            BaseFormula fm = (BaseFormula) value;
            if (fm.isEmpty()) {
                return new ParsedDateOrFormula("", null);
            }
            return new ParsedDateOrFormula("", fm);
        }
        if (value instanceof Date) {
            return new ParsedDateOrFormula(formatJavaDate((Date) value, toJavaDatePattern(getEffectiveFormatText())), null);
        }
        if (value instanceof Calendar) {
            return new ParsedDateOrFormula(formatJavaDate(((Calendar) value).getTime(), toJavaDatePattern(getEffectiveFormatText())), null);
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return new ParsedDateOrFormula("", null);
        }
        if (text.startsWith("=")) {
            BaseFormula fm = BaseFormula.createFormulaBuilder().build(text);
            return new ParsedDateOrFormula("", fm);
        }
        return new ParsedDateOrFormula(text, null);
    }

    private ParsedDateOrFormula parseAllowedDatesOrFormula(Object value) {
        if (value == null) {
            return new ParsedDateOrFormula("", null);
        }
        if (value instanceof BaseFormula) {
            BaseFormula fm = (BaseFormula) value;
            if (fm.isEmpty()) {
                return new ParsedDateOrFormula("", null);
            }
            return new ParsedDateOrFormula("", fm);
        }
        if (value instanceof Date) {
            return new ParsedDateOrFormula(formatJavaDate((Date) value, ISO_DATE_PATTERN), null);
        }
        if (value instanceof Calendar) {
            return new ParsedDateOrFormula(formatJavaDate(((Calendar) value).getTime(), ISO_DATE_PATTERN), null);
        }
        if (value instanceof ArrayProvider<?> || value instanceof Object[] || value instanceof Collection<?>) {
            Set<String> normalized = new LinkedHashSet<>();
            collectAllowedDateValue(value, normalized, toJavaDatePattern(getEffectiveFormatText()));
            if (normalized.isEmpty()) {
                return new ParsedDateOrFormula(EMPTY_WHITELIST, null);
            }
            StringBuilder sb = new StringBuilder();
            for (String item : normalized) {
                if (sb.length() > 0) sb.append(',');
                sb.append(item);
            }
            return new ParsedDateOrFormula(sb.toString(), null);
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return new ParsedDateOrFormula("", null);
        }
        if (text.startsWith("=")) {
            BaseFormula fm = BaseFormula.createFormulaBuilder().build(text);
            return new ParsedDateOrFormula("", fm);
        }
        return new ParsedDateOrFormula(text, null);
    }

    private Object toEditorValue(String literal, BaseFormula formula) {
        if (formula != null && !formula.isEmpty()) {
            return formula;
        }
        if (StringUtils.isBlank(literal)) {
            return null;
        }
        // Use the effective date/datetime/time format so datetime values keep
        // their hour/minute/second components through config round-trips.
        Date parsed = tryParseJavaDate(literal, toJavaDatePattern(getEffectiveFormatText()));
        return parsed != null ? parsed : literal;
    }

    private String toRawString(String literal, BaseFormula formula) {
        if (formula != null && !formula.isEmpty()) {
            String content = formula.getContent();
            if (content == null) {
                return "";
            }
            String trimmed = content.trim();
            return trimmed.startsWith("=") ? trimmed : "=" + trimmed;
        }
        return literal == null ? "" : literal;
    }

    private static String toJavaDatePattern(String dayjsFormat) {
        if (StringUtils.isBlank(dayjsFormat)) {
            return ISO_DATE_PATTERN;
        }
        StringBuilder out = new StringBuilder();
        int i = 0;
        int len = dayjsFormat.length();
        while (i < len) {
            char c = dayjsFormat.charAt(i);
            int run = 1;
            while (i + run < len && dayjsFormat.charAt(i + run) == c) {
                run++;
            }
            if (c == 'Y') {
                out.append(run >= 4 ? "yyyy" : "yy");
                i += run;
            } else if (c == 'D') {
                out.append(run >= 2 ? "dd" : "d");
                i += run;
            } else if (c == 'A') {
                out.append('a');
                i += run;
            } else {
                out.append(dayjsFormat, i, i + run);
                i += run;
            }
        }
        return out.toString();
    }

    private static String formatJavaDate(Date date, String pattern) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            sdf.setLenient(false);
            return sdf.format(date);
        } catch (IllegalArgumentException e) {
            return new SimpleDateFormat(ISO_DATE_PATTERN).format(date);
        }
    }

    private static Date tryParseJavaDateExact(String text, String pattern) {
        if (StringUtils.isBlank(text) || StringUtils.isBlank(pattern)) {
            return null;
        }
        String source = text.trim();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            sdf.setLenient(false);
            ParsePosition pos = new ParsePosition(0);
            Date parsed = sdf.parse(source, pos);
            if (parsed != null && pos.getErrorIndex() < 0 && pos.getIndex() == source.length()) {
                return parsed;
            }
        } catch (IllegalArgumentException ignored) {
            // Invalid pattern or value
        }
        return null;
    }

    private static Date tryParseJavaDate(String text, String pattern) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        String source = text.trim();
        String[] candidates = new String[]{
                pattern,
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy/MM/dd HH:mm:ss"
        };
        for (String p : candidates) {
            Date parsed = tryParseJavaDateExact(source, p);
            if (parsed != null) {
                return parsed;
            }
        }
        return parseStandardDateOnly(source);
    }

    private static Date parseStandardDateOnly(String text) {
        for (String pattern : DATE_ONLY_PATTERNS) {
            Date parsed = tryParseJavaDateExact(text, pattern);
            if (parsed != null) return parsed;
        }
        return null;
    }

    /**
     * Resolves configured allowedDates (from FineReport formula or literal date list/ranges)
     * into canonical yyyy-MM-dd strings. Returns null when no allowedDates restriction is configured.
     * When {@link #allowedDatesFilterByDisplayYear} is enabled, evaluates for the widget's initial display year(s).
     */
    public Set<String> resolveAllowedDates(Calculator calculator) {
        if (!hasAllowedDatesConfigured() || VALUE_TYPE_TIME.equals(valueType)) {
            return null;
        }
        if (allowedDatesFilterByDisplayYear) {
            Set<Integer> years = resolveInitialDisplayYears(calculator);
            Set<String> merged = new LinkedHashSet<>();
            for (Integer year : years) {
                Set<String> yearDates = resolveAllowedDatesForYear(calculator, year);
                if (yearDates != null) {
                    merged.addAll(yearDates);
                }
            }
            return merged;
        }
        return resolveAllowedDatesForYear(calculator, null);
    }

    /**
     * Evaluates configured allowedDates for a specific display year (or all years when {@code displayYear == null}).
     * When {@code displayYear} is non-null, injects {@code $displayYear} into the calculator namespace during
     * formula evaluation and filters the normalized output dates to that year.
     */
    public Set<String> resolveAllowedDatesForYear(Calculator calculator, Integer displayYear) {
        if (!hasAllowedDatesConfigured() || VALUE_TYPE_TIME.equals(valueType)) {
            return null;
        }
        String javaPattern = toJavaDatePattern(getEffectiveFormatText());
        Set<String> raw = new LinkedHashSet<>();

        NameSpace yearNs = null;
        if (displayYear != null && calculator != null) {
            Map<String, Object> yearMap = new HashMap<>();
            yearMap.put(DISPLAY_YEAR_VAR, displayYear);
            yearNs = ParameterMapNameSpace.create(yearMap);
            calculator.pushNameSpace(yearNs);
        }

        try {
            if (allowedDatesFormula != null && !allowedDatesFormula.isEmpty()) {
                if (calculator != null) {
                    try {
                        Object val = calculator.evalValue(allowedDatesFormula);
                        collectAllowedDateValue(val, raw, javaPattern, displayYear);
                    } catch (Exception ignored) {
                        // Formula evaluation failure leaves empty whitelist rather than crashing render
                    }
                }
            } else {
                String trimmed = allowedDates == null ? "" : allowedDates.trim();
                if (trimmed.isEmpty()) {
                    return null;
                }
                if (EMPTY_WHITELIST.equals(trimmed)) {
                    return raw;
                }
                if (trimmed.startsWith("=")) {
                    if (calculator != null) {
                        try {
                            Object val = calculator.evalValue(trimmed.substring(1));
                            collectAllowedDateValue(val, raw, javaPattern, displayYear);
                        } catch (Exception ignored) {
                            // Keep resilient
                        }
                    }
                } else {
                    collectAllowedDateValue(trimmed, raw, javaPattern, displayYear);
                }
            }
        } finally {
            if (yearNs != null && calculator != null) {
                calculator.removeNameSpace(yearNs);
            }
        }

        if (displayYear == null) {
            return raw;
        }
        String yearPrefix = String.format("%04d-", displayYear.intValue());
        Set<String> filtered = new LinkedHashSet<>();
        for (String day : raw) {
            if (day != null && day.startsWith(yearPrefix)) {
                filtered.add(day);
            }
        }
        return filtered;
    }

    /**
     * Determines the initial calendar display year(s) for server-side evaluation when year filtering is active.
     * Does not call resolveAllowedDates to avoid recursion.
     */
    public Set<Integer> resolveInitialDisplayYears(Calculator calculator) {
        Set<Integer> years = new TreeSet<>();
        String javaPattern = toJavaDatePattern(getEffectiveFormatText());
        boolean isRange = !SELECTION_MODE_SINGLE.equals(selectionMode);

        if (!VALUE_TYPE_TIME.equals(valueType) && StringUtils.isNotBlank(defaultQuickRange)) {
            String[] quick = computeQuickRange(
                    defaultQuickRange.trim(), javaPattern, isShowTime(), resolveServerFirstDayOfWeek());
            if (quick != null) {
                addParsedYear(quick[0], javaPattern, isRange, years);
                if (isRange) {
                    addParsedYear(quick[1], javaPattern, false, years);
                }
            }
        }

        // A rejected quick range can fall back to defaults in a different year.
        String start = resolveDateValue(calculator, defaultStartDate, defaultStartDateFormula);
        addParsedYear(start, javaPattern, isRange, years);
        if (isRange) {
            String end = resolveDateValue(calculator, defaultEndDate, defaultEndDateFormula);
            addParsedYear(end, javaPattern, false, years);
        }

        if (years.isEmpty()) {
            Calendar now = Calendar.getInstance();
            int curYear = now.get(Calendar.YEAR);
            years.add(curYear);
            if (isRange && now.get(Calendar.MONTH) == Calendar.DECEMBER) {
                years.add(curYear + 1);
            }
        }
        return years;
    }

    private static void addParsedYear(String text, String javaPattern, boolean includeNextYearIfDec, Set<Integer> out) {
        if (StringUtils.isBlank(text)) {
            return;
        }
        Date parsed = tryParseJavaDate(text.trim(), javaPattern);
        if (parsed == null) {
            return;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsed);
        int year = cal.get(Calendar.YEAR);
        out.add(year);
        if (includeNextYearIfDec && cal.get(Calendar.MONTH) == Calendar.DECEMBER) {
            out.add(year + 1);
        }
    }

    private void collectAllowedDateValue(Object val, Set<String> out, String javaPattern) {
        collectAllowedDateValue(val, out, javaPattern, null);
    }

    private void collectAllowedDateValue(Object val, Set<String> out, String javaPattern, Integer filterYear) {
        if (val == null) {
            return;
        }
        if (val instanceof ArrayProvider<?>) {
            Object[] items = ((ArrayProvider<?>) val).asObjects();
            if (items != null) {
                for (Object item : items) {
                    collectAllowedDateValue(item, out, javaPattern, filterYear);
                }
            }
            return;
        }
        if (val instanceof Object[]) {
            for (Object item : (Object[]) val) {
                collectAllowedDateValue(item, out, javaPattern, filterYear);
            }
            return;
        }
        if (val instanceof Collection<?>) {
            for (Object item : (Collection<?>) val) {
                collectAllowedDateValue(item, out, javaPattern, filterYear);
            }
            return;
        }
        if (val instanceof Date) {
            out.add(formatJavaDate((Date) val, ISO_DATE_PATTERN));
            return;
        }
        if (val instanceof Calendar) {
            out.add(formatJavaDate(((Calendar) val).getTime(), ISO_DATE_PATTERN));
            return;
        }
        if (val instanceof Number) {
            String digits = String.valueOf(((Number) val).longValue());
            Date parsed = tryParseJavaDate(digits, "yyyyMMdd");
            if (parsed != null) {
                out.add(formatJavaDate(parsed, ISO_DATE_PATTERN));
            }
            return;
        }
        String text = String.valueOf(val).trim();
        if (text.isEmpty()) {
            return;
        }
        String[] tokens = text.split("[,，;；\\r\\n]+");
        for (String rawToken : tokens) {
            String token = rawToken == null ? "" : rawToken.trim();
            if (token.isEmpty()) {
                continue;
            }
            if (tryExpandDateRangeToken(token, out, javaPattern, filterYear)) {
                continue;
            }
            Date parsed = tryParseJavaDate(token, javaPattern);
            if (parsed != null) {
                out.add(formatJavaDate(parsed, ISO_DATE_PATTERN));
            }
        }
    }

    private boolean tryExpandDateRangeToken(String token, Set<String> out, String javaPattern, Integer filterYear) {
        String[] parts = null;
        if (token.contains("~")) {
            parts = token.split("~", -1);
        } else if (token.contains("..")) {
            parts = token.split("\\.\\.", -1);
        } else if (token.contains("\u81f3")) {
            parts = token.split("\u81f3", -1);
        }
        if (parts == null || parts.length != 2) {
            return false;
        }
        Date start = tryParseJavaDate(parts[0].trim(), javaPattern);
        Date end = tryParseJavaDate(parts[1].trim(), javaPattern);
        if (start == null || end == null) {
            return false;
        }
        Calendar cur = Calendar.getInstance();
        cur.setTime(start);
        cur.set(Calendar.HOUR_OF_DAY, 0);
        cur.set(Calendar.MINUTE, 0);
        cur.set(Calendar.SECOND, 0);
        cur.set(Calendar.MILLISECOND, 0);

        Calendar endCal = Calendar.getInstance();
        endCal.setTime(end);
        endCal.set(Calendar.HOUR_OF_DAY, 0);
        endCal.set(Calendar.MINUTE, 0);
        endCal.set(Calendar.SECOND, 0);
        endCal.set(Calendar.MILLISECOND, 0);

        if (filterYear != null) {
            Calendar yearStart = Calendar.getInstance();
            yearStart.set(filterYear.intValue(), Calendar.JANUARY, 1, 0, 0, 0);
            yearStart.set(Calendar.MILLISECOND, 0);
            Calendar yearEnd = Calendar.getInstance();
            yearEnd.set(filterYear.intValue(), Calendar.DECEMBER, 31, 0, 0, 0);
            yearEnd.set(Calendar.MILLISECOND, 0);
            if (cur.before(yearStart)) {
                cur = yearStart;
            }
            if (endCal.after(yearEnd)) {
                endCal = yearEnd;
            }
        }

        if (cur.after(endCal)) {
            return true;
        }
        int steps = 0;
        while (!cur.after(endCal) && steps <= MAX_ALLOWED_RANGE_EXPANSION_DAYS) {
            out.add(formatJavaDate(cur.getTime(), ISO_DATE_PATTERN));
            cur.add(Calendar.DAY_OF_MONTH, 1);
            steps++;
        }
        return true;
    }

    private Date parseDateOnly(String text) {
        if (StringUtils.isBlank(text)) return null;
        String pattern = toJavaDatePattern(getFormatText());
        if (!pattern.matches(".*[Hhms].*")) {
            Date parsed = tryParseJavaDateExact(text, pattern);
            if (parsed != null) return parsed;
        }
        return parseStandardDateOnly(text);
    }

    private static void setEndOfDay(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
    }

    private static String formatEndOfDay(Date day, String pattern) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(day);
        setEndOfDay(calendar);
        return formatJavaDate(calendar.getTime(), pattern);
    }

    private String resolveMaxDate(Calculator calculator) {
        return resolveDateValue(calculator, maxDate, maxDateFormula, isShowTime());
    }

    private String resolveDateValue(Calculator calculator, String literal, BaseFormula formula) {
        return resolveDateValue(calculator, literal, formula, false);
    }

    private String resolveDateValue(Calculator calculator, String literal, BaseFormula formula, boolean endOfDay) {
        String javaPattern = toJavaDatePattern(getEffectiveFormatText());
        if (formula != null && !formula.isEmpty()) {
            if (calculator == null) {
                return "";
            }
            try {
                Object val = calculator.evalValue(formula);
                return convertEvaluatedDateToString(val, javaPattern, endOfDay);
            } catch (Exception ignored) {
                return "";
            }
        }
        if (StringUtils.isBlank(literal)) {
            return "";
        }
        String trimmed = literal.trim();
        if (calculator != null && trimmed.startsWith("=")) {
            try {
                Object val = calculator.evalValue(trimmed.substring(1));
                return convertEvaluatedDateToString(val, javaPattern, endOfDay);
            } catch (Exception ignored) {
                return "";
            }
        }
        return VALUE_TYPE_TIME.equals(valueType) ? trimmed
                : convertEvaluatedDateToString(trimmed, javaPattern, endOfDay);
    }

    /**
     * Resolves the effective default single value (quick range first when applicable, then fixed/formula defaultStartDate).
     */
    public String resolveEffectiveDefaultSingle(Calculator calculator) {
        String javaPattern = toJavaDatePattern(getEffectiveFormatText());
        String minStr = resolveDateValue(calculator, minDate, minDateFormula);
        String maxStr = resolveMaxDate(calculator);
        Set<String> allowed = resolveAllowedDates(calculator);

        if (!VALUE_TYPE_TIME.equals(valueType) && StringUtils.isNotBlank(defaultQuickRange)) {
            String[] quick = computeQuickRange(
                    defaultQuickRange.trim(), javaPattern, isShowTime(), resolveServerFirstDayOfWeek());
            if (quick != null && isWithinBounds(quick[0], quick[0], minStr, maxStr, allowed, javaPattern)) {
                return quick[0];
            }
        }

        String start = resolveDateValue(calculator, defaultStartDate, defaultStartDateFormula);
        if (StringUtils.isNotEmpty(start) && isWithinBounds(start, start, minStr, maxStr, allowed, javaPattern)) {
            return start;
        }
        return "";
    }

    /**
     * Resolves the effective default [start, end] pair (quick range first when applicable, then fixed/formula defaults).
     */
    public String[] resolveEffectiveDefaultPair(Calculator calculator) {
        String javaPattern = toJavaDatePattern(getEffectiveFormatText());
        String minStr = resolveDateValue(calculator, minDate, minDateFormula);
        String maxStr = resolveMaxDate(calculator);
        Set<String> allowed = resolveAllowedDates(calculator);

        if (!VALUE_TYPE_TIME.equals(valueType) && StringUtils.isNotBlank(defaultQuickRange)) {
            String[] quick = computeQuickRange(
                    defaultQuickRange.trim(), javaPattern, isShowTime(), resolveServerFirstDayOfWeek());
            if (quick != null && isWithinBounds(quick[0], quick[1], minStr, maxStr, allowed, javaPattern)) {
                return quick;
            }
        }

        String start = resolveDateValue(calculator, defaultStartDate, defaultStartDateFormula);
        String end = resolveDateValue(calculator, defaultEndDate, defaultEndDateFormula);
        if (StringUtils.isNotEmpty(start) && StringUtils.isNotEmpty(end)
                && isWithinBounds(start, end, minStr, maxStr, allowed, javaPattern)) {
            return new String[]{start, end};
        }
        return null;
    }

    private boolean isWithinBounds(
            String startStr,
            String endStr,
            String minStr,
            String maxStr,
            Set<String> allowed,
            String javaPattern
    ) {
        boolean timeOnly = VALUE_TYPE_TIME.equals(valueType);
        Date start = tryParseJavaDate(startStr, javaPattern);
        Date end = tryParseJavaDate(endStr, javaPattern);
        if (start == null || end == null) {
            return false;
        }
        if (start.after(end)) {
            return false;
        }
        if (StringUtils.isNotBlank(minStr)) {
            Date min = tryParseJavaDate(minStr, javaPattern);
            if (min != null && start.before(min)) {
                return false;
            }
        }
        if (StringUtils.isNotBlank(maxStr)) {
            Date max = tryParseJavaDate(maxStr, javaPattern);
            if (max != null) {
                if (!timeOnly && !isShowTime()) {
                    Calendar maxCal = Calendar.getInstance();
                    maxCal.setTime(max);
                    setEndOfDay(maxCal);
                    max = maxCal.getTime();
                }
                if (end.after(max)) {
                    return false;
                }
            }
        }
        if (!timeOnly && allowed != null) {
            String startDay = formatJavaDate(start, ISO_DATE_PATTERN);
            String endDay = formatJavaDate(end, ISO_DATE_PATTERN);
            if (!allowed.contains(startDay) || !allowed.contains(endDay)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Reads FineReport's global "Week starts on" preference (decision platform 系统管理 -> 常规).
     * Returns 0 for Sunday and 1 for Monday. Falls back to 1 (legacy plugin behavior) when the
     * preference cannot be read, e.g. before the FineReport configuration container starts.
     */
    protected int resolveServerFirstDayOfWeek() {
        DayOfWeek preference = readServerFirstDayOfWeekPreference();
        if (preference == DayOfWeek.SUNDAY) {
            return 0;
        }
        if (preference == DayOfWeek.MONDAY) {
            return 1;
        }
        return 1;
    }

    /**
     * Hook isolating the FineReport runtime preference lookup so tests can substitute values.
     */
    protected DayOfWeek readServerFirstDayOfWeekPreference() {
        try {
            // Fail fast when running outside a started FineReport configuration container.
            DaoContext.getEntityDao();
            ServerPreferenceConfig config = ServerPreferenceConfig.getInstance();
            return config == null ? null : config.getFirstDayOfWeek();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String[] computeQuickRange(
            String key,
            String javaPattern,
            boolean showTime,
            int firstDayOfWeek
    ) {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar start = (Calendar) today.clone();
        Calendar end = (Calendar) today.clone();

        if ("today".equals(key)) {
            // start = end = today
        } else if ("yesterday".equals(key)) {
            start.add(Calendar.DAY_OF_MONTH, -1);
            end = (Calendar) start.clone();
        } else if ("last7Days".equals(key)) {
            start.add(Calendar.DAY_OF_MONTH, -6);
        } else if ("last30Days".equals(key)) {
            start.add(Calendar.DAY_OF_MONTH, -29);
        } else if ("thisWeek".equals(key)) {
            int firstCalendarDay = firstDayOfWeek == 0 ? Calendar.SUNDAY : Calendar.MONDAY;
            int dow = start.get(Calendar.DAY_OF_WEEK);
            int offset = (dow - firstCalendarDay + 7) % 7;
            start.add(Calendar.DAY_OF_MONTH, -offset);
            end = (Calendar) start.clone();
            end.add(Calendar.DAY_OF_MONTH, 6);
        } else if ("lastWeek".equals(key)) {
            int firstCalendarDay = firstDayOfWeek == 0 ? Calendar.SUNDAY : Calendar.MONDAY;
            int dow = start.get(Calendar.DAY_OF_WEEK);
            int offset = (dow - firstCalendarDay + 7) % 7;
            start.add(Calendar.DAY_OF_MONTH, -offset - 7);
            end = (Calendar) start.clone();
            end.add(Calendar.DAY_OF_MONTH, 6);
        } else if ("thisMonth".equals(key)) {
            start.set(Calendar.DAY_OF_MONTH, 1);
            end = (Calendar) start.clone();
            end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if ("lastMonth".equals(key)) {
            start.set(Calendar.DAY_OF_MONTH, 1);
            start.add(Calendar.MONTH, -1);
            end = (Calendar) start.clone();
            end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if ("thisQuarter".equals(key)) {
            int qStartMonth = (start.get(Calendar.MONTH) / 3) * 3;
            start.set(Calendar.MONTH, qStartMonth);
            start.set(Calendar.DAY_OF_MONTH, 1);
            end = (Calendar) start.clone();
            end.add(Calendar.MONTH, 2);
            end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if ("lastQuarter".equals(key)) {
            int qStartMonth = (start.get(Calendar.MONTH) / 3) * 3;
            start.set(Calendar.MONTH, qStartMonth);
            start.set(Calendar.DAY_OF_MONTH, 1);
            start.add(Calendar.MONTH, -3);
            end = (Calendar) start.clone();
            end.add(Calendar.MONTH, 2);
            end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if ("thisYear".equals(key)) {
            start.set(Calendar.MONTH, Calendar.JANUARY);
            start.set(Calendar.DAY_OF_MONTH, 1);
            end.set(Calendar.MONTH, Calendar.DECEMBER);
            end.set(Calendar.DAY_OF_MONTH, 31);
        } else if ("ytd".equals(key)) {
            start.set(Calendar.MONTH, Calendar.JANUARY);
            start.set(Calendar.DAY_OF_MONTH, 1);
        } else {
            return null;
        }

        if (showTime) {
            setEndOfDay(end);
        }
        return new String[]{
                formatJavaDate(start.getTime(), javaPattern),
                formatJavaDate(end.getTime(), javaPattern)
        };
    }

    private String convertEvaluatedDateToString(Object val, String javaPattern, boolean endOfDay) {
        if (val == null) {
            return "";
        }
        if (endOfDay && val instanceof java.sql.Date) {
            return formatEndOfDay((Date) val, javaPattern);
        }
        if (val instanceof Date) {
            return formatJavaDate((Date) val, javaPattern);
        }
        if (val instanceof Calendar) {
            return formatJavaDate(((Calendar) val).getTime(), javaPattern);
        }
        String s = String.valueOf(val).trim();
        if (s.isEmpty()) {
            return "";
        }
        if (endOfDay) {
            Date day = parseDateOnly(s);
            if (day != null) return formatEndOfDay(day, javaPattern);
        }
        // If formula returned a date string in another standard pattern, normalize to configured format
        Date parsed = tryParseJavaDate(s, javaPattern);
        if (parsed != null) {
            return formatJavaDate(parsed, javaPattern);
        }
        return s;
    }

    private String resolveLabelText(Calculator calculator, String rawLabel) {
        if (StringUtils.isBlank(rawLabel)) {
            return "";
        }
        String trimmed = rawLabel.trim();
        if (calculator != null && trimmed.startsWith("=")) {
            try {
                Object val = calculator.evalValue(trimmed.substring(1));
                return val == null ? "" : String.valueOf(val);
            } catch (Exception ignored) {
                return trimmed;
            }
        }
        return trimmed;
    }

    @Override
    public JSONArray createJSONData(SessionProvider session, Calculator calculator, HttpServletRequest req) throws Exception {
        return createAllowedDatesJSONData(session, calculator, req);
    }

    @Override
    public JSONArray createJSONData(TemplateSessionIDInfo session, Calculator calculator, HttpServletRequest req) throws Exception {
        return createAllowedDatesJSONData(session, calculator, req);
    }

    /**
     * Handles FineReport's native widgetUrl data callback (op=fr_dialog/widget getdata) so the frontend
     * can fetch allowedDates on demand when the user switches calendar years.
     */
    private JSONArray createAllowedDatesJSONData(SessionProvider session, Calculator calculator, HttpServletRequest req) {
        JSONArray result = JSONArray.create();
        if (!hasAllowedDatesConfigured() || VALUE_TYPE_TIME.equals(valueType)) {
            return result;
        }

        List<NameSpace> pushed = new ArrayList<>();
        try {
            if (calculator != null) {
                if (session != null) {
                    try {
                        Map<String, Object> origParams = session.getOriginalParameterMap();
                        if (origParams != null && !origParams.isEmpty()) {
                            NameSpace origNs = ParameterMapNameSpace.create(origParams);
                            calculator.pushNameSpace(origNs);
                            pushed.add(origNs);
                        }
                    } catch (Exception ignored) {
                        // Session may not expose original parameter map in all contexts
                    }
                }
                if (req != null) {
                    String rawParams = req.getParameter("__parameters__");
                    if (StringUtils.isNotBlank(rawParams)) {
                        try {
                            JSONObject paramJson = new JSONObject(rawParams);
                            Map<String, Object> reqParamMap = new HashMap<>();
                            Iterator<?> keys = paramJson.keys();
                            while (keys.hasNext()) {
                                Object k = keys.next();
                                if (k != null) {
                                    String keyStr = String.valueOf(k);
                                    Object val = paramJson.opt(keyStr);
                                    if (val != null && !JSONObject.NULL.equals(val)) {
                                        reqParamMap.put(keyStr, val);
                                    }
                                }
                            }
                            if (!reqParamMap.isEmpty()) {
                                NameSpace reqNs = ParameterMapNameSpace.create(reqParamMap);
                                calculator.pushNameSpace(reqNs);
                                pushed.add(reqNs);
                            }
                        } catch (Exception ignored) {
                            // Ignore malformed __parameters__ JSON
                        }
                    }
                }
            }

            Set<Integer> requestedYears = parseRequestedYears(req);
            Set<String> resolved = new LinkedHashSet<>();
            if (!requestedYears.isEmpty()) {
                for (Integer y : requestedYears) {
                    Set<String> yearDates = resolveAllowedDatesForYear(calculator, y);
                    if (yearDates != null) {
                        resolved.addAll(yearDates);
                    }
                }
            } else {
                Set<String> all = resolveAllowedDates(calculator);
                if (all != null) {
                    resolved.addAll(all);
                }
            }
            for (String day : resolved) {
                result.add(day);
            }
            return result;
        } finally {
            if (calculator != null) {
                for (int i = pushed.size() - 1; i >= 0; i--) {
                    calculator.removeNameSpace(pushed.get(i));
                }
            }
        }
    }

    private static Set<Integer> parseRequestedYears(HttpServletRequest req) {
        Set<Integer> years = new TreeSet<>();
        if (req == null) {
            return years;
        }
        addYearTokens(req.getParameter(DISPLAY_YEAR_VAR), years);
        addYearTokens(req.getParameter("displayYears"), years);
        return years;
    }

    private static void addYearTokens(String raw, Set<Integer> out) {
        if (StringUtils.isBlank(raw)) {
            return;
        }
        for (String token : raw.split("[,;\\s]+")) {
            String t = token == null ? "" : token.trim();
            if (t.isEmpty()) {
                continue;
            }
            try {
                int y = Integer.parseInt(t);
                if (y >= 1 && y <= 9999) {
                    out.add(y);
                }
            } catch (NumberFormatException ignored) {
                // Ignore invalid year token
            }
        }
    }

    @Override
    public JSONObject createJSONConfig(Repository repo, Calculator c, NodeVisitor nodeVisitor) throws JSONException {
        JSONObject jo = super.createJSONConfig(repo, c, nodeVisitor);
        jo.put("allowClear", allowClear);
        jo.put("defaultStartDate", resolveDateValue(c, defaultStartDate, defaultStartDateFormula));
        jo.put("defaultEndDate", resolveDateValue(c, defaultEndDate, defaultEndDateFormula));
        jo.put("defaultQuickRange", defaultQuickRange);
        jo.put("minDate", resolveDateValue(c, minDate, minDateFormula));
        jo.put("maxDate", resolveMaxDate(c));
        jo.put("firstDayOfWeek", resolveServerFirstDayOfWeek());
        jo.put("allowedDatesFilterByDisplayYear", allowedDatesFilterByDisplayYear);
        if (hasAllowedDatesConfigured() && !VALUE_TYPE_TIME.equals(valueType)) {
            if (allowedDatesFilterByDisplayYear) {
                Set<Integer> initialYears = resolveInitialDisplayYears(c);
                Set<String> resolvedAllowed = new LinkedHashSet<>();
                JSONArray loadedYearsArr = JSONArray.create();
                for (Integer y : initialYears) {
                    loadedYearsArr.add(y.intValue());
                    Set<String> yearDates = resolveAllowedDatesForYear(c, y);
                    if (yearDates != null) {
                        resolvedAllowed.addAll(yearDates);
                    }
                }
                JSONArray allowedArr = JSONArray.create();
                for (String day : resolvedAllowed) {
                    allowedArr.add(day);
                }
                jo.put("allowedDates", allowedArr);
                jo.put("allowedDatesLoadedYears", loadedYearsArr);
            } else {
                Set<String> resolvedAllowed = resolveAllowedDates(c);
                if (resolvedAllowed != null) {
                    JSONArray allowedArr = JSONArray.create();
                    for (String day : resolvedAllowed) {
                        allowedArr.add(day);
                    }
                    jo.put("allowedDates", allowedArr);
                }
            }
        }
        jo.put("selectionMode", SELECTION_MODE_SINGLE.equals(selectionMode) ? SELECTION_MODE_SINGLE : SELECTION_MODE_RANGE);
        jo.put("valueType", valueType == null ? VALUE_TYPE_DATE : valueType);
        jo.put("format", getEffectiveFormatText());
        jo.put("showTime", isShowTime());
        jo.put("timeFormat", StringUtils.isBlank(timeFormat) ? "HH:mm:ss" : timeFormat);
        jo.put("appearance", getAppearanceConfig().toJSON());

        jo.put("paramMode", PARAM_MODE_SINGLE.equals(paramMode) ? PARAM_MODE_SINGLE : PARAM_MODE_DUAL);
        jo.put("startParamName", StringUtils.isBlank(startParamName) ? "startDate" : startParamName);
        jo.put("endParamName", StringUtils.isBlank(endParamName) ? "endDate" : endParamName);
        jo.put("separator", StringUtils.isEmpty(separator) ? "," : separator);
        jo.put("autoQuery", autoQuery);

        jo.put("enablePresets", enablePresets);
        jo.put("enabledPresets", enabledPresets);

        jo.put("startPlaceholder", startPlaceholder);
        jo.put("endPlaceholder", endPlaceholder);
        jo.put("labelPosition", LABEL_POSITION_INSIDE.equals(labelPosition) ? LABEL_POSITION_INSIDE : LABEL_POSITION_OUTSIDE);
        jo.put("fitContainer", fitContainer);
        jo.put("needSubmit", true);

        String resolvedDefault = getDataBindDefaultValue(c);
        if (StringUtils.isNotEmpty(resolvedDefault) && StringUtils.isEmpty(jo.optString("value"))) {
            jo.put("value", resolvedDefault);
        }

        String resolvedLabel = resolveLabelText(c, getLabelName());
        if (StringUtils.isNotEmpty(resolvedLabel)) {
            jo.put("labelName", resolvedLabel);
        }
        return jo;
    }

    @Override
    public void readXML(XMLableReader reader) {
        // FieldEditor omits its default size (12) from XML. Only new widgets default to 14.
        if (reader.isAttr()) {
            this.fontSize = DEFAULT_FONT_SIZE;
        }
        super.readXML(reader);
        if (reader.isChildNode()) {
            String tag = reader.getTagName();
            if (XML_NODE_ATTR.equals(tag)) {
                this.allowClear = reader.getAttrAsBoolean("allowClear", true);
                this.setSelectionMode(reader.getAttrAsString("selectionMode", SELECTION_MODE_RANGE));
                boolean xmlShowTime = reader.getAttrAsBoolean("showTime", false);
                String xmlValueType = reader.getAttrAsString("valueType", "");
                if (StringUtils.isNotBlank(xmlValueType)) {
                    this.setValueTypeMode(xmlValueType);
                } else {
                    this.setValueTypeMode(xmlShowTime ? VALUE_TYPE_DATETIME : VALUE_TYPE_DATE);
                }
                this.timeFormat = reader.getAttrAsString("timeFormat", "HH:mm:ss");
                this.formatText = reader.getAttrAsString("formatText", "YYYY-MM-DD");
                this.setDefaultStartDate(reader.getAttrAsString("defaultStartDate", ""));
                this.setDefaultEndDate(reader.getAttrAsString("defaultEndDate", ""));
                this.defaultQuickRange = reader.getAttrAsString("defaultQuickRange", "");
                this.setMinDate(reader.getAttrAsString("minDate", ""));
                this.setMaxDate(reader.getAttrAsString("maxDate", ""));
                this.setAllowedDates(reader.getAttrAsString("allowedDates", ""));
                this.allowedDatesFilterByDisplayYear = reader.getAttrAsBoolean("allowedDatesFilterByDisplayYear", false);
                this.setParamMode(reader.getAttrAsString("paramMode", PARAM_MODE_DUAL));
                this.startParamName = reader.getAttrAsString("startParamName", "startDate");
                this.endParamName = reader.getAttrAsString("endParamName", "endDate");
                this.separator = reader.getAttrAsString("separator", ",");
                this.autoQuery = reader.getAttrAsBoolean("autoQuery", false);
                this.enablePresets = reader.getAttrAsBoolean("enablePresets", true);
                this.enabledPresets = reader.getAttrAsString("enabledPresets", DEFAULT_ENABLED_PRESETS);
                this.startPlaceholder = reader.getAttrAsString("startPlaceholder", "\u5f00\u59cb\u65e5\u671f");
                this.endPlaceholder = reader.getAttrAsString("endPlaceholder", "\u7ed3\u675f\u65e5\u671f");
                this.setLabelPosition(reader.getAttrAsString("labelPosition", LABEL_POSITION_OUTSIDE));
                this.fitContainer = reader.getAttrAsBoolean("fitContainer", true);
            } else if (AntDateRangeAppearance.XML_TAG.equals(tag)) {
                getAppearanceConfig().readXML(reader);
            }
        }
    }

    @Override
    public void writeXML(XMLPrintWriter writer) {
        super.writeXML(writer);
        writer.startTAG(XML_NODE_ATTR)
                .attr("allowClear", allowClear)
                .attr("selectionMode", selectionMode == null ? SELECTION_MODE_RANGE : selectionMode)
                .attr("valueType", valueType == null ? VALUE_TYPE_DATE : valueType)
                .attr("showTime", isShowTime())
                .attr("timeFormat", timeFormat == null ? "HH:mm:ss" : timeFormat)
                .attr("defaultStartDate", getDefaultStartDateRaw())
                .attr("defaultEndDate", getDefaultEndDateRaw())
                .attr("defaultQuickRange", defaultQuickRange == null ? "" : defaultQuickRange)
                .attr("minDate", getMinDateRaw())
                .attr("maxDate", getMaxDateRaw())
                .attr("allowedDates", getAllowedDatesRaw())
                .attr("allowedDatesFilterByDisplayYear", allowedDatesFilterByDisplayYear)
                .attr("formatText", formatText == null ? "YYYY-MM-DD" : formatText)
                .attr("paramMode", paramMode == null ? PARAM_MODE_DUAL : paramMode)
                .attr("startParamName", startParamName == null ? "startDate" : startParamName)
                .attr("endParamName", endParamName == null ? "endDate" : endParamName)
                .attr("separator", separator == null ? "," : separator)
                .attr("autoQuery", autoQuery)
                .attr("enablePresets", enablePresets)
                .attr("enabledPresets", enabledPresets == null ? "" : enabledPresets)
                .attr("startPlaceholder", startPlaceholder == null ? "" : startPlaceholder)
                .attr("endPlaceholder", endPlaceholder == null ? "" : endPlaceholder)
                .attr("labelPosition", labelPosition == null ? LABEL_POSITION_OUTSIDE : labelPosition)
                .attr("fitContainer", fitContainer)
                .end();
        getAppearanceConfig().writeXML(writer);
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        AntDateRangeWidget cloned = (AntDateRangeWidget) super.clone();
        cloned.allowClear = this.allowClear;
        cloned.defaultStartDate = this.defaultStartDate;
        cloned.defaultStartDateFormula = this.defaultStartDateFormula == null ? null : this.defaultStartDateFormula.clone();
        cloned.defaultEndDate = this.defaultEndDate;
        cloned.defaultEndDateFormula = this.defaultEndDateFormula == null ? null : this.defaultEndDateFormula.clone();
        cloned.defaultQuickRange = this.defaultQuickRange;
        cloned.minDate = this.minDate;
        cloned.minDateFormula = this.minDateFormula == null ? null : this.minDateFormula.clone();
        cloned.maxDate = this.maxDate;
        cloned.maxDateFormula = this.maxDateFormula == null ? null : this.maxDateFormula.clone();
        cloned.allowedDates = this.allowedDates;
        cloned.allowedDatesFormula = this.allowedDatesFormula == null ? null : this.allowedDatesFormula.clone();
        cloned.allowedDatesFilterByDisplayYear = this.allowedDatesFilterByDisplayYear;
        cloned.selectionMode = this.selectionMode;
        cloned.valueType = this.valueType;
        cloned.formatText = this.formatText;
        cloned.showTime = this.showTime;
        cloned.timeFormat = this.timeFormat;
        cloned.paramMode = this.paramMode;
        cloned.startParamName = this.startParamName;
        cloned.endParamName = this.endParamName;
        cloned.separator = this.separator;
        cloned.autoQuery = this.autoQuery;
        cloned.enablePresets = this.enablePresets;
        cloned.enabledPresets = this.enabledPresets;
        cloned.startPlaceholder = this.startPlaceholder;
        cloned.endPlaceholder = this.endPlaceholder;
        cloned.labelPosition = this.labelPosition;
        cloned.fitContainer = this.fitContainer;
        cloned.appearanceConfig = this.appearanceConfig == null ? new AntDateRangeAppearance() : this.appearanceConfig.clone();
        return cloned;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AntDateRangeWidget)) {
            return false;
        }
        AntDateRangeWidget other = (AntDateRangeWidget) obj;
        return super.equals(obj)
                && this.allowClear == other.allowClear
                && this.allowedDatesFilterByDisplayYear == other.allowedDatesFilterByDisplayYear
                && this.showTime == other.showTime
                && this.autoQuery == other.autoQuery
                && this.enablePresets == other.enablePresets
                && this.fitContainer == other.fitContainer
                && ComparatorUtils.equals(this.getDefaultStartDateRaw(), other.getDefaultStartDateRaw())
                && ComparatorUtils.equals(this.getDefaultEndDateRaw(), other.getDefaultEndDateRaw())
                && ComparatorUtils.equals(this.defaultQuickRange, other.defaultQuickRange)
                && ComparatorUtils.equals(this.getMinDateRaw(), other.getMinDateRaw())
                && ComparatorUtils.equals(this.getMaxDateRaw(), other.getMaxDateRaw())
                && ComparatorUtils.equals(this.getAllowedDatesRaw(), other.getAllowedDatesRaw())
                && ComparatorUtils.equals(this.selectionMode, other.selectionMode)
                && ComparatorUtils.equals(this.valueType, other.valueType)
                && ComparatorUtils.equals(this.formatText, other.formatText)
                && ComparatorUtils.equals(this.timeFormat, other.timeFormat)
                && ComparatorUtils.equals(this.paramMode, other.paramMode)
                && ComparatorUtils.equals(this.startParamName, other.startParamName)
                && ComparatorUtils.equals(this.endParamName, other.endParamName)
                && ComparatorUtils.equals(this.separator, other.separator)
                && ComparatorUtils.equals(this.enabledPresets, other.enabledPresets)
                && ComparatorUtils.equals(this.startPlaceholder, other.startPlaceholder)
                && ComparatorUtils.equals(this.endPlaceholder, other.endPlaceholder)
                && ComparatorUtils.equals(this.labelPosition, other.labelPosition)
                && ComparatorUtils.equals(this.getAppearanceConfig(), other.getAppearanceConfig());
    }
}
