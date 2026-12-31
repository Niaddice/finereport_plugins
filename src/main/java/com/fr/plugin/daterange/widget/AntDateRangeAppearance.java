package com.fr.plugin.daterange.widget;

import com.fr.general.ComparatorUtils;
import com.fr.json.JSONException;
import com.fr.json.JSONObject;
import com.fr.stable.StringUtils;
import com.fr.stable.xml.XMLPrintWriter;
import com.fr.stable.xml.XMLableReader;

import java.io.Serializable;

/**
 * Value object holding customizable visual appearance for AntDateRangeWidget:
 * border, background, right icon, and middle separator text.
 */
public class AntDateRangeAppearance implements Serializable, Cloneable {

    public static final String XML_TAG = "AntDateRangeAppearance";

    public static final String PRESET_DEFAULT = "default";
    public static final String PRESET_QUANFENG = "quanfeng";
    public static final String PRESET_QUANFENG_GAOGUAN = "quanfeng_gaoguan";
    public static final String PRESET_ZIGONGSI = "zigongsi_1";
    public static final String PRESET_FEIYONGGUANLI = "feiyongguanli";
    public static final String PRESET_CUSTOM = "custom";
    public static final String USER_PRESET_PREFIX = "user:";

    public static final String BORDER_SOLID = "solid";
    public static final String BORDER_DASHED = "dashed";
    public static final String BORDER_DOTTED = "dotted";
    public static final String BORDER_NONE = "none";

    public static final String FONT_WEIGHT_NORMAL = "normal";
    public static final String FONT_WEIGHT_SEMIBOLD = "semibold";
    public static final String FONT_WEIGHT_BOLD = "bold";

    public static final String LEFT_ICON_NONE = "none";
    public static final String LEFT_ICON_CALENDAR = "calendar";

    public static final String ICON_CALENDAR = "calendar";
    public static final String ICON_CLOCK = "clock";
    public static final String ICON_DOWN = "down";
    public static final String ICON_NONE = "none";
    public static final String ICON_CUSTOM = "custom";

    public static final String POPUP_SHADOW_DEFAULT = "default";
    public static final String POPUP_SHADOW_LIGHT = "light";
    public static final String POPUP_SHADOW_STRONG = "strong";
    public static final String POPUP_SHADOW_NONE = "none";

    public static final String AVAILABLE_BOLD_AUTO = "auto";
    public static final String AVAILABLE_BOLD_ON = "on";
    public static final String AVAILABLE_BOLD_OFF = "off";

    private String stylePreset = PRESET_DEFAULT;

    private String borderStyle = BORDER_SOLID;
    private int borderWidth = 1;
    private String borderColor = "#D9D9D9";
    private String hoverBorderColor = "#4096FF";
    private String focusBorderColor = "#1677FF";
    private int borderRadius = 6;

    private String backgroundColor = "#FFFFFF";
    private String textColor = "#262626";
    private String labelColor = "#262626";
    private String fontWeight = FONT_WEIGHT_NORMAL;
    private String controlFontSize = "";
    private int minFontSize = 12;
    private int maxFontSize = 24;

    private String leftIconType = LEFT_ICON_NONE;
    private String leftIconColor = "#8C8C8C";

    private String rightIconType = ICON_CALENDAR;
    private String rightIconColor = "#8C8C8C";
    private String rightIconCustom = "";

    private String separatorText = "\u2192";
    private String separatorColor = "#8C8C8C";

    // Popup / calendar dropdown appearance
    private String popupBgColor = "#FFFFFF";
    private String popupBorderColor = "#F0F0F0";
    private int popupBorderWidth = 1;
    private int popupBorderRadius = 8;
    private String popupShadow = POPUP_SHADOW_DEFAULT;

    private String popupHeaderBgColor = "transparent";
    private String popupHeaderTextColor = "#262626";
    private String popupTextColor = "#262626";
    private String popupMutedTextColor = "#8C8C8C";
    private String popupAvailableTextColor = "";
    private String popupAvailableBgColor = "transparent";
    private String popupDisabledTextColor = "";
    private String popupAvailableBold = AVAILABLE_BOLD_AUTO;
    private String popupDividerColor = "#F0F0F0";
    private String popupFontSize = "14";
    private int popupMinFontSize = 12;
    private int popupMaxFontSize = 24;

    private String popupSelectedBgColor = "#1677FF";
    private String popupSelectedTextColor = "#FFFFFF";
    private String popupInRangeBgColor = "#E6F4FF";
    private String popupHoverBgColor = "#F5F5F5";
    private String popupTodayBorderColor = "#1677FF";
    private int popupCellRadius = 4;

    private String popupPresetBgColor = "#FFFFFF";
    private String popupPresetTextColor = "#262626";
    private String popupPresetActiveBgColor = "#E6F4FF";
    private String popupPresetActiveTextColor = "#1677FF";
    private int popupPresetWidth = 112;

    public AntDateRangeAppearance() {
    }

    /**
     * Builds a complete control + popup appearance configuration matching the named built-in theme preset
     * (derived from theme-widget/date: quanfeng, quanfeng_gaoguan, zigongsi_1, feiyongguanli).
     */
    public static AntDateRangeAppearance createPreset(String presetKey) {
        AntDateRangeAppearance app = new AntDateRangeAppearance();
        if (PRESET_QUANFENG.equalsIgnoreCase(presetKey) || PRESET_QUANFENG_GAOGUAN.equalsIgnoreCase(presetKey)) {
            boolean isGaoguan = PRESET_QUANFENG_GAOGUAN.equalsIgnoreCase(presetKey);
            app.setStylePreset(isGaoguan ? PRESET_QUANFENG_GAOGUAN : PRESET_QUANFENG);
            app.setBorderStyle(BORDER_NONE);
            app.setBorderWidth(0);
            app.setBorderColor("#D9E1F0");
            app.setHoverBorderColor("#2567E7");
            app.setFocusBorderColor("#2567E7");
            app.setBorderRadius(4);
            app.setBackgroundColor("transparent");
            app.setTextColor("#FFFFFF");
            app.setLabelColor("#FFFFFF");
            app.setFontWeight(FONT_WEIGHT_NORMAL);
            app.setLeftIconType(LEFT_ICON_CALENDAR);
            app.setLeftIconColor("#FFFFFF");
            app.setRightIconType(ICON_DOWN);
            app.setRightIconColor("#FFFFFF");
            app.setRightIconCustom("");
            app.setSeparatorText("\u2013");
            app.setSeparatorColor("#FFFFFF");

            app.setPopupBgColor("#FFFFFF");
            app.setPopupBorderColor("#D9E4FA");
            app.setPopupBorderWidth(1);
            app.setPopupBorderRadius(12);
            app.setPopupShadow(POPUP_SHADOW_STRONG);
            app.setPopupHeaderBgColor("transparent");
            app.setPopupHeaderTextColor("#102C64");
            app.setPopupTextColor(isGaoguan ? "#081C42" : "#102C64");
            app.setPopupMutedTextColor("#807BAB");
            app.setPopupAvailableBold(isGaoguan ? AVAILABLE_BOLD_ON : AVAILABLE_BOLD_AUTO);
            app.setPopupDividerColor("#EDF1F8");
            app.setPopupFontSize(14);
            app.setPopupSelectedBgColor("#2567E7");
            app.setPopupSelectedTextColor("#FFFFFF");
            app.setPopupInRangeBgColor("#EAF1FF");
            app.setPopupHoverBgColor("#EAF1FF");
            app.setPopupTodayBorderColor("#2567E7");
            app.setPopupCellRadius(7);
            app.setPopupPresetBgColor("#F7FAFF");
            app.setPopupPresetTextColor("#102C64");
            app.setPopupPresetActiveBgColor("#EAF1FF");
            app.setPopupPresetActiveTextColor("#2567E7");
            app.setPopupPresetWidth(112);
            return app;
        }
        if (PRESET_ZIGONGSI.equalsIgnoreCase(presetKey)) {
            app.setStylePreset(PRESET_ZIGONGSI);
            app.setBorderStyle(BORDER_NONE);
            app.setBorderWidth(0);
            app.setBorderColor("#D9E1F0");
            app.setHoverBorderColor("#1360D5");
            app.setFocusBorderColor("#1360D5");
            app.setBorderRadius(5);
            app.setBackgroundColor("#E7EAF1");
            app.setTextColor("#083880");
            app.setLabelColor("#1C4390");
            app.setFontWeight(FONT_WEIGHT_BOLD);
            app.setLeftIconType(LEFT_ICON_NONE);
            app.setLeftIconColor("#083880");
            app.setRightIconType(ICON_CALENDAR);
            app.setRightIconColor("#083880");
            app.setRightIconCustom("");
            app.setSeparatorText("\u2013");
            app.setSeparatorColor("#1C4390");

            app.setPopupBgColor("#FFFFFF");
            app.setPopupBorderColor("#D9E4F7");
            app.setPopupBorderWidth(1);
            app.setPopupBorderRadius(12);
            app.setPopupShadow(POPUP_SHADOW_STRONG);
            app.setPopupHeaderBgColor("transparent");
            app.setPopupHeaderTextColor("#102C64");
            app.setPopupTextColor("#102C64");
            app.setPopupMutedTextColor("#7989A8");
            app.setPopupDividerColor("#EDF1F8");
            app.setPopupFontSize(14);
            app.setPopupSelectedBgColor("#1360D5");
            app.setPopupSelectedTextColor("#FFFFFF");
            app.setPopupInRangeBgColor("#EAF1FF");
            app.setPopupHoverBgColor("#EAF1FF");
            app.setPopupTodayBorderColor("#1360D5");
            app.setPopupCellRadius(7);
            app.setPopupPresetBgColor("#F6F8FC");
            app.setPopupPresetTextColor("#102C64");
            app.setPopupPresetActiveBgColor("#EAF1FF");
            app.setPopupPresetActiveTextColor("#1360D5");
            app.setPopupPresetWidth(112);
            return app;
        }
        if (PRESET_FEIYONGGUANLI.equalsIgnoreCase(presetKey)) {
            app.setStylePreset(PRESET_FEIYONGGUANLI);
            app.setBorderStyle(BORDER_SOLID);
            app.setBorderWidth(1);
            app.setBorderColor("#DFE1E6");
            app.setHoverBorderColor("#C5C9D2");
            app.setFocusBorderColor("#7484A3");
            app.setBorderRadius(10);
            app.setBackgroundColor("#FFFFFF");
            app.setTextColor("#41444C");
            app.setLabelColor("#555964");
            app.setFontWeight(FONT_WEIGHT_SEMIBOLD);
            app.setLeftIconType(LEFT_ICON_CALENDAR);
            app.setLeftIconColor("#818692");
            app.setRightIconType(ICON_DOWN);
            app.setRightIconColor("#8E939D");
            app.setRightIconCustom("");
            app.setSeparatorText("\u2013");
            app.setSeparatorColor("#555964");

            app.setPopupBgColor("#FFFFFF");
            app.setPopupBorderColor("#E3E5EA");
            app.setPopupBorderWidth(1);
            app.setPopupBorderRadius(12);
            app.setPopupShadow(POPUP_SHADOW_DEFAULT);
            app.setPopupHeaderBgColor("transparent");
            app.setPopupHeaderTextColor("#41444C");
            app.setPopupTextColor("#41444C");
            app.setPopupMutedTextColor("#A0A5AF");
            app.setPopupDividerColor("#EEF0F3");
            app.setPopupFontSize(14);
            app.setPopupSelectedBgColor("#7484A3");
            app.setPopupSelectedTextColor("#FFFFFF");
            app.setPopupInRangeBgColor("#F0F3F8");
            app.setPopupHoverBgColor("#F0F3F8");
            app.setPopupTodayBorderColor("#C1C9D7");
            app.setPopupCellRadius(7);
            app.setPopupPresetBgColor("#FAFBFD");
            app.setPopupPresetTextColor("#41444C");
            app.setPopupPresetActiveBgColor("#F0F3F8");
            app.setPopupPresetActiveTextColor("#7484A3");
            app.setPopupPresetWidth(112);
            return app;
        }
        if (isUserPresetKey(presetKey)) {
            AntDateRangeAppearance saved = CustomStylePresetStore.findPresetByKey(presetKey);
            if (saved != null) {
                saved.setStylePreset(presetKey.trim());
                return saved;
            }
        }
        app.setStylePreset(PRESET_DEFAULT);
        return app;
    }

    public static boolean isUserPresetKey(String key) {
        return key != null && key.trim().startsWith(USER_PRESET_PREFIX)
                && key.trim().length() > USER_PRESET_PREFIX.length();
    }

    public static String toUserPresetKey(String displayName) {
        String name = displayName == null ? "" : displayName.trim();
        return name.isEmpty() ? PRESET_CUSTOM : (USER_PRESET_PREFIX + name);
    }

    public static String extractUserPresetName(String key) {
        if (!isUserPresetKey(key)) {
            return "";
        }
        return key.trim().substring(USER_PRESET_PREFIX.length()).trim();
    }

    public String getStylePreset() {
        return stylePreset == null ? PRESET_DEFAULT : stylePreset;
    }

    public void setStylePreset(String stylePreset) {
        if (stylePreset == null || stylePreset.trim().isEmpty()) {
            this.stylePreset = PRESET_DEFAULT;
        } else if (PRESET_QUANFENG.equalsIgnoreCase(stylePreset.trim())) {
            this.stylePreset = PRESET_QUANFENG;
        } else if (PRESET_QUANFENG_GAOGUAN.equalsIgnoreCase(stylePreset.trim())) {
            this.stylePreset = PRESET_QUANFENG_GAOGUAN;
        } else if (PRESET_ZIGONGSI.equalsIgnoreCase(stylePreset.trim())) {
            this.stylePreset = PRESET_ZIGONGSI;
        } else if (PRESET_FEIYONGGUANLI.equalsIgnoreCase(stylePreset.trim())) {
            this.stylePreset = PRESET_FEIYONGGUANLI;
        } else if (PRESET_CUSTOM.equalsIgnoreCase(stylePreset.trim())) {
            this.stylePreset = PRESET_CUSTOM;
        } else if (isUserPresetKey(stylePreset)) {
            this.stylePreset = stylePreset.trim();
        } else {
            this.stylePreset = PRESET_DEFAULT;
        }
    }

    public String getBorderStyle() {
        return borderStyle;
    }

    public void setBorderStyle(String borderStyle) {
        if (BORDER_DASHED.equalsIgnoreCase(borderStyle)) {
            this.borderStyle = BORDER_DASHED;
        } else if (BORDER_DOTTED.equalsIgnoreCase(borderStyle)) {
            this.borderStyle = BORDER_DOTTED;
        } else if (BORDER_NONE.equalsIgnoreCase(borderStyle)) {
            this.borderStyle = BORDER_NONE;
        } else {
            this.borderStyle = BORDER_SOLID;
        }
    }

    public int getBorderWidth() {
        return borderWidth;
    }

    public void setBorderWidth(int borderWidth) {
        this.borderWidth = Math.max(0, Math.min(10, borderWidth));
    }

    public String getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(String borderColor) {
        this.borderColor = StringUtils.isBlank(borderColor) ? "#D9D9D9" : borderColor.trim();
    }

    public String getHoverBorderColor() {
        return hoverBorderColor;
    }

    public void setHoverBorderColor(String hoverBorderColor) {
        this.hoverBorderColor = StringUtils.isBlank(hoverBorderColor) ? "#4096FF" : hoverBorderColor.trim();
    }

    public String getFocusBorderColor() {
        return focusBorderColor;
    }

    public void setFocusBorderColor(String focusBorderColor) {
        this.focusBorderColor = StringUtils.isBlank(focusBorderColor) ? "#1677FF" : focusBorderColor.trim();
    }

    public int getBorderRadius() {
        return borderRadius;
    }

    public void setBorderRadius(int borderRadius) {
        this.borderRadius = Math.max(0, Math.min(32, borderRadius));
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = StringUtils.isBlank(backgroundColor) ? "#FFFFFF" : backgroundColor.trim();
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = StringUtils.isBlank(textColor) ? "#262626" : textColor.trim();
    }

    public String getLabelColor() {
        return labelColor;
    }

    public void setLabelColor(String labelColor) {
        this.labelColor = StringUtils.isBlank(labelColor) ? "#262626" : labelColor.trim();
    }

    public String getFontWeight() {
        return fontWeight;
    }

    public void setFontWeight(String fontWeight) {
        if (FONT_WEIGHT_BOLD.equalsIgnoreCase(fontWeight) || "700".equals(fontWeight)) {
            this.fontWeight = FONT_WEIGHT_BOLD;
        } else if (FONT_WEIGHT_SEMIBOLD.equalsIgnoreCase(fontWeight) || "600".equals(fontWeight)) {
            this.fontWeight = FONT_WEIGHT_SEMIBOLD;
        } else {
            this.fontWeight = FONT_WEIGHT_NORMAL;
        }
    }

    public String getControlFontSize() {
        return controlFontSize;
    }

    public void setControlFontSize(String size) {
        controlFontSize = normalizeFontSize(size);
    }

    private static String normalizeFontSize(String size) {
        String value = size == null ? "" : size.trim().toLowerCase(java.util.Locale.ROOT);
        if (value.matches("\\d*\\.?\\d+(px|vw|vh)")) {
            double number = Double.parseDouble(value.substring(0, value.length() - 2));
            if (Double.isFinite(number) && number > 0) {
                return value;
            }
        }
        return "";
    }

    public int getMinFontSize() {
        return minFontSize;
    }

    public int getMaxFontSize() {
        return maxFontSize;
    }

    public void setFontSizeBounds(int min, int max) {
        minFontSize = min > 0 ? min : 12;
        maxFontSize = Math.max(minFontSize, max > 0 ? max : 24);
    }

    // Swing previews use a 1920 x 1080 reference viewport.
    public int getPreviewFontSize(int nativeSize) {
        if (controlFontSize.isEmpty()) return nativeSize;
        return previewFontSize(controlFontSize, minFontSize, maxFontSize);
    }

    private static int previewFontSize(String value, int min, int max) {
        double size = Double.parseDouble(value.substring(0, value.length() - 2));
        if (!value.endsWith("px")) {
            size *= value.endsWith("vw") ? 19.2 : 10.8;
            size = Math.max(min, Math.min(max, size));
        }
        return Math.max(1, (int) Math.round(size));
    }

    public String getLeftIconType() {
        return leftIconType;
    }

    public void setLeftIconType(String leftIconType) {
        if (LEFT_ICON_CALENDAR.equalsIgnoreCase(leftIconType)) {
            this.leftIconType = LEFT_ICON_CALENDAR;
        } else {
            this.leftIconType = LEFT_ICON_NONE;
        }
    }

    public String getLeftIconColor() {
        return leftIconColor;
    }

    public void setLeftIconColor(String leftIconColor) {
        this.leftIconColor = StringUtils.isBlank(leftIconColor) ? "#8C8C8C" : leftIconColor.trim();
    }

    public String getRightIconType() {
        return rightIconType;
    }

    public void setRightIconType(String rightIconType) {
        if (ICON_CLOCK.equalsIgnoreCase(rightIconType)) {
            this.rightIconType = ICON_CLOCK;
        } else if (ICON_DOWN.equalsIgnoreCase(rightIconType)) {
            this.rightIconType = ICON_DOWN;
        } else if (ICON_NONE.equalsIgnoreCase(rightIconType)) {
            this.rightIconType = ICON_NONE;
        } else if (ICON_CUSTOM.equalsIgnoreCase(rightIconType)) {
            this.rightIconType = ICON_CUSTOM;
        } else {
            this.rightIconType = ICON_CALENDAR;
        }
    }

    public String getRightIconColor() {
        return rightIconColor;
    }

    public void setRightIconColor(String rightIconColor) {
        this.rightIconColor = StringUtils.isBlank(rightIconColor) ? "#8C8C8C" : rightIconColor.trim();
    }

    public String getRightIconCustom() {
        return rightIconCustom;
    }

    public void setRightIconCustom(String rightIconCustom) {
        this.rightIconCustom = rightIconCustom == null ? "" : rightIconCustom.trim();
    }

    public String getSeparatorText() {
        return separatorText;
    }

    public void setSeparatorText(String separatorText) {
        this.separatorText = separatorText == null ? "\u2192" : separatorText;
    }

    public String getSeparatorColor() {
        return separatorColor;
    }

    public void setSeparatorColor(String separatorColor) {
        this.separatorColor = StringUtils.isBlank(separatorColor) ? "#8C8C8C" : separatorColor.trim();
    }

    // --- Popup appearance getters & setters ---

    public String getPopupBgColor() {
        return popupBgColor;
    }

    public void setPopupBgColor(String popupBgColor) {
        this.popupBgColor = StringUtils.isBlank(popupBgColor) ? "#FFFFFF" : popupBgColor.trim();
    }

    public String getPopupBorderColor() {
        return popupBorderColor;
    }

    public void setPopupBorderColor(String popupBorderColor) {
        this.popupBorderColor = StringUtils.isBlank(popupBorderColor) ? "#F0F0F0" : popupBorderColor.trim();
    }

    public int getPopupBorderWidth() {
        return popupBorderWidth;
    }

    public void setPopupBorderWidth(int popupBorderWidth) {
        this.popupBorderWidth = Math.max(0, Math.min(6, popupBorderWidth));
    }

    public int getPopupBorderRadius() {
        return popupBorderRadius;
    }

    public void setPopupBorderRadius(int popupBorderRadius) {
        this.popupBorderRadius = Math.max(0, Math.min(24, popupBorderRadius));
    }

    public String getPopupShadow() {
        return popupShadow;
    }

    public void setPopupShadow(String popupShadow) {
        if (POPUP_SHADOW_LIGHT.equalsIgnoreCase(popupShadow)) {
            this.popupShadow = POPUP_SHADOW_LIGHT;
        } else if (POPUP_SHADOW_STRONG.equalsIgnoreCase(popupShadow)) {
            this.popupShadow = POPUP_SHADOW_STRONG;
        } else if (POPUP_SHADOW_NONE.equalsIgnoreCase(popupShadow)) {
            this.popupShadow = POPUP_SHADOW_NONE;
        } else {
            this.popupShadow = POPUP_SHADOW_DEFAULT;
        }
    }

    public String getPopupHeaderBgColor() {
        return popupHeaderBgColor;
    }

    public void setPopupHeaderBgColor(String popupHeaderBgColor) {
        this.popupHeaderBgColor = StringUtils.isBlank(popupHeaderBgColor) ? "transparent" : popupHeaderBgColor.trim();
    }

    public String getPopupHeaderTextColor() {
        return popupHeaderTextColor;
    }

    public void setPopupHeaderTextColor(String popupHeaderTextColor) {
        this.popupHeaderTextColor = StringUtils.isBlank(popupHeaderTextColor) ? "#262626" : popupHeaderTextColor.trim();
    }

    public String getPopupTextColor() {
        return popupTextColor;
    }

    public void setPopupTextColor(String popupTextColor) {
        this.popupTextColor = StringUtils.isBlank(popupTextColor) ? "#262626" : popupTextColor.trim();
    }

    public String getPopupMutedTextColor() {
        return popupMutedTextColor;
    }

    public void setPopupMutedTextColor(String popupMutedTextColor) {
        this.popupMutedTextColor = StringUtils.isBlank(popupMutedTextColor) ? "#8C8C8C" : popupMutedTextColor.trim();
    }

    public String getPopupAvailableTextColor() {
        return popupAvailableTextColor;
    }

    public void setPopupAvailableTextColor(String popupAvailableTextColor) {
        this.popupAvailableTextColor = StringUtils.isBlank(popupAvailableTextColor)
                ? "" : popupAvailableTextColor.trim();
    }

    public String getPopupAvailableBgColor() {
        return popupAvailableBgColor;
    }

    public void setPopupAvailableBgColor(String popupAvailableBgColor) {
        this.popupAvailableBgColor = StringUtils.isBlank(popupAvailableBgColor)
                ? "transparent" : popupAvailableBgColor.trim();
    }

    public String getPopupDisabledTextColor() {
        return popupDisabledTextColor;
    }

    public void setPopupDisabledTextColor(String popupDisabledTextColor) {
        this.popupDisabledTextColor = StringUtils.isBlank(popupDisabledTextColor)
                ? "" : popupDisabledTextColor.trim();
    }

    public String getPopupAvailableBold() {
        return popupAvailableBold;
    }

    public void setPopupAvailableBold(String popupAvailableBold) {
        String value = popupAvailableBold == null ? "" : popupAvailableBold.trim();
        if (AVAILABLE_BOLD_ON.equalsIgnoreCase(value)) {
            this.popupAvailableBold = AVAILABLE_BOLD_ON;
        } else if (AVAILABLE_BOLD_OFF.equalsIgnoreCase(value)) {
            this.popupAvailableBold = AVAILABLE_BOLD_OFF;
        } else {
            this.popupAvailableBold = AVAILABLE_BOLD_AUTO;
        }
    }

    public String getPopupDividerColor() {
        return popupDividerColor;
    }

    public void setPopupDividerColor(String popupDividerColor) {
        this.popupDividerColor = StringUtils.isBlank(popupDividerColor) ? "#F0F0F0" : popupDividerColor.trim();
    }

    public int getPopupFontSize() {
        return popupFontSize.matches("\\d+") ? Integer.parseInt(popupFontSize)
                : previewFontSize(popupFontSize, popupMinFontSize, popupMaxFontSize);
    }

    public void setPopupFontSize(int popupFontSize) {
        this.popupFontSize = String.valueOf(Math.max(11, Math.min(18, popupFontSize)));
    }

    public String getPopupFontSizeText() {
        return popupFontSize;
    }

    public void setPopupFontSizeText(String text) {
        String value = text == null ? "" : text.trim();
        // Unitless 11–18 values retain the original whole-panel scaling.
        popupFontSize = value.matches("1[1-8]") ? value : normalizeFontSize(value);
        if (popupFontSize.isEmpty()) popupFontSize = "14";
    }

    public int getPopupMinFontSize() {
        return popupMinFontSize;
    }

    public int getPopupMaxFontSize() {
        return popupMaxFontSize;
    }

    public void setPopupFontSizeBounds(int min, int max) {
        popupMinFontSize = min > 0 ? min : 12;
        popupMaxFontSize = Math.max(popupMinFontSize, max > 0 ? max : 24);
    }

    public String getPopupSelectedBgColor() {
        return popupSelectedBgColor;
    }

    public void setPopupSelectedBgColor(String popupSelectedBgColor) {
        this.popupSelectedBgColor = StringUtils.isBlank(popupSelectedBgColor) ? "#1677FF" : popupSelectedBgColor.trim();
    }

    public String getPopupSelectedTextColor() {
        return popupSelectedTextColor;
    }

    public void setPopupSelectedTextColor(String popupSelectedTextColor) {
        this.popupSelectedTextColor = StringUtils.isBlank(popupSelectedTextColor) ? "#FFFFFF" : popupSelectedTextColor.trim();
    }

    public String getPopupInRangeBgColor() {
        return popupInRangeBgColor;
    }

    public void setPopupInRangeBgColor(String popupInRangeBgColor) {
        this.popupInRangeBgColor = StringUtils.isBlank(popupInRangeBgColor) ? "#E6F4FF" : popupInRangeBgColor.trim();
    }

    public String getPopupHoverBgColor() {
        return popupHoverBgColor;
    }

    public void setPopupHoverBgColor(String popupHoverBgColor) {
        this.popupHoverBgColor = StringUtils.isBlank(popupHoverBgColor) ? "#F5F5F5" : popupHoverBgColor.trim();
    }

    public String getPopupTodayBorderColor() {
        return popupTodayBorderColor;
    }

    public void setPopupTodayBorderColor(String popupTodayBorderColor) {
        this.popupTodayBorderColor = StringUtils.isBlank(popupTodayBorderColor) ? "#1677FF" : popupTodayBorderColor.trim();
    }

    public int getPopupCellRadius() {
        return popupCellRadius;
    }

    public void setPopupCellRadius(int popupCellRadius) {
        this.popupCellRadius = Math.max(0, Math.min(16, popupCellRadius));
    }

    public String getPopupPresetBgColor() {
        return popupPresetBgColor;
    }

    public void setPopupPresetBgColor(String popupPresetBgColor) {
        this.popupPresetBgColor = StringUtils.isBlank(popupPresetBgColor) ? "#FFFFFF" : popupPresetBgColor.trim();
    }

    public String getPopupPresetTextColor() {
        return popupPresetTextColor;
    }

    public void setPopupPresetTextColor(String popupPresetTextColor) {
        this.popupPresetTextColor = StringUtils.isBlank(popupPresetTextColor) ? "#262626" : popupPresetTextColor.trim();
    }

    public String getPopupPresetActiveBgColor() {
        return popupPresetActiveBgColor;
    }

    public void setPopupPresetActiveBgColor(String popupPresetActiveBgColor) {
        this.popupPresetActiveBgColor = StringUtils.isBlank(popupPresetActiveBgColor) ? "#E6F4FF" : popupPresetActiveBgColor.trim();
    }

    public String getPopupPresetActiveTextColor() {
        return popupPresetActiveTextColor;
    }

    public void setPopupPresetActiveTextColor(String popupPresetActiveTextColor) {
        this.popupPresetActiveTextColor = StringUtils.isBlank(popupPresetActiveTextColor) ? "#1677FF" : popupPresetActiveTextColor.trim();
    }

    public int getPopupPresetWidth() {
        return popupPresetWidth;
    }

    public void setPopupPresetWidth(int popupPresetWidth) {
        this.popupPresetWidth = Math.max(80, Math.min(200, popupPresetWidth));
    }

    public JSONObject toJSON() throws JSONException {
        JSONObject jo = new JSONObject();
        jo.put("stylePreset", getStylePreset());
        jo.put("borderStyle", borderStyle);
        jo.put("borderWidth", borderWidth);
        jo.put("borderColor", borderColor);
        jo.put("hoverBorderColor", hoverBorderColor);
        jo.put("focusBorderColor", focusBorderColor);
        jo.put("borderRadius", borderRadius);
        jo.put("backgroundColor", backgroundColor);
        jo.put("textColor", textColor);
        jo.put("labelColor", labelColor);
        jo.put("fontWeight", fontWeight);
        jo.put("controlFontSize", controlFontSize);
        jo.put("minFontSize", minFontSize);
        jo.put("maxFontSize", maxFontSize);
        jo.put("leftIconType", leftIconType);
        jo.put("leftIconColor", leftIconColor);
        jo.put("rightIconType", rightIconType);
        jo.put("rightIconColor", rightIconColor);
        jo.put("rightIconCustom", rightIconCustom);
        jo.put("separatorText", separatorText);
        jo.put("separatorColor", separatorColor);

        jo.put("popupBgColor", popupBgColor);
        jo.put("popupBorderColor", popupBorderColor);
        jo.put("popupBorderWidth", popupBorderWidth);
        jo.put("popupBorderRadius", popupBorderRadius);
        jo.put("popupShadow", popupShadow);
        jo.put("popupHeaderBgColor", popupHeaderBgColor);
        jo.put("popupHeaderTextColor", popupHeaderTextColor);
        jo.put("popupTextColor", popupTextColor);
        jo.put("popupMutedTextColor", popupMutedTextColor);
        jo.put("popupAvailableTextColor", popupAvailableTextColor);
        jo.put("popupAvailableBgColor", popupAvailableBgColor);
        jo.put("popupDisabledTextColor", popupDisabledTextColor);
        jo.put("popupAvailableBold", popupAvailableBold);
        jo.put("popupDividerColor", popupDividerColor);
        jo.put("popupFontSize", popupFontSize.matches("\\d+") ? Integer.valueOf(popupFontSize) : popupFontSize);
        jo.put("popupMinFontSize", popupMinFontSize);
        jo.put("popupMaxFontSize", popupMaxFontSize);
        jo.put("popupSelectedBgColor", popupSelectedBgColor);
        jo.put("popupSelectedTextColor", popupSelectedTextColor);
        jo.put("popupInRangeBgColor", popupInRangeBgColor);
        jo.put("popupHoverBgColor", popupHoverBgColor);
        jo.put("popupTodayBorderColor", popupTodayBorderColor);
        jo.put("popupCellRadius", popupCellRadius);
        jo.put("popupPresetBgColor", popupPresetBgColor);
        jo.put("popupPresetTextColor", popupPresetTextColor);
        jo.put("popupPresetActiveBgColor", popupPresetActiveBgColor);
        jo.put("popupPresetActiveTextColor", popupPresetActiveTextColor);
        jo.put("popupPresetWidth", popupPresetWidth);
        return jo;
    }

    public static AntDateRangeAppearance fromJSON(JSONObject jo) {
        AntDateRangeAppearance app = new AntDateRangeAppearance();
        if (jo == null) {
            return app;
        }
        app.setStylePreset(jo.optString("stylePreset", PRESET_DEFAULT));
        app.setBorderStyle(jo.optString("borderStyle", BORDER_SOLID));
        app.setBorderWidth(jo.optInt("borderWidth", 1));
        app.setBorderColor(jo.optString("borderColor", "#D9D9D9"));
        app.setHoverBorderColor(jo.optString("hoverBorderColor", "#4096FF"));
        app.setFocusBorderColor(jo.optString("focusBorderColor", "#1677FF"));
        app.setBorderRadius(jo.optInt("borderRadius", 6));
        app.setBackgroundColor(jo.optString("backgroundColor", "#FFFFFF"));
        app.setTextColor(jo.optString("textColor", "#262626"));
        app.setLabelColor(jo.optString("labelColor", "#262626"));
        app.setFontWeight(jo.optString("fontWeight", FONT_WEIGHT_NORMAL));
        app.setControlFontSize(jo.optString("controlFontSize", ""));
        app.setFontSizeBounds(jo.optInt("minFontSize", 12), jo.optInt("maxFontSize", 24));
        app.setLeftIconType(jo.optString("leftIconType", LEFT_ICON_NONE));
        app.setLeftIconColor(jo.optString("leftIconColor", "#8C8C8C"));
        app.setRightIconType(jo.optString("rightIconType", ICON_CALENDAR));
        app.setRightIconColor(jo.optString("rightIconColor", "#8C8C8C"));
        app.setRightIconCustom(jo.optString("rightIconCustom", ""));
        app.setSeparatorText(jo.optString("separatorText", "\u2192"));
        app.setSeparatorColor(jo.optString("separatorColor", "#8C8C8C"));

        app.setPopupBgColor(jo.optString("popupBgColor", "#FFFFFF"));
        app.setPopupBorderColor(jo.optString("popupBorderColor", "#F0F0F0"));
        app.setPopupBorderWidth(jo.optInt("popupBorderWidth", 1));
        app.setPopupBorderRadius(jo.optInt("popupBorderRadius", 8));
        app.setPopupShadow(jo.optString("popupShadow", POPUP_SHADOW_DEFAULT));
        app.setPopupHeaderBgColor(jo.optString("popupHeaderBgColor", "transparent"));
        app.setPopupHeaderTextColor(jo.optString("popupHeaderTextColor", "#262626"));
        app.setPopupTextColor(jo.optString("popupTextColor", "#262626"));
        app.setPopupMutedTextColor(jo.optString("popupMutedTextColor", "#8C8C8C"));
        app.setPopupAvailableTextColor(jo.optString("popupAvailableTextColor", ""));
        app.setPopupAvailableBgColor(jo.optString("popupAvailableBgColor", "transparent"));
        app.setPopupDisabledTextColor(jo.optString("popupDisabledTextColor", ""));
        app.setPopupAvailableBold(jo.optString("popupAvailableBold", AVAILABLE_BOLD_AUTO));
        app.setPopupDividerColor(jo.optString("popupDividerColor", "#F0F0F0"));
        app.setPopupFontSizeText(jo.optString("popupFontSize", "14"));
        app.setPopupFontSizeBounds(jo.optInt("popupMinFontSize", 12), jo.optInt("popupMaxFontSize", 24));
        app.setPopupSelectedBgColor(jo.optString("popupSelectedBgColor", "#1677FF"));
        app.setPopupSelectedTextColor(jo.optString("popupSelectedTextColor", "#FFFFFF"));
        app.setPopupInRangeBgColor(jo.optString("popupInRangeBgColor", "#E6F4FF"));
        app.setPopupHoverBgColor(jo.optString("popupHoverBgColor", "#F5F5F5"));
        app.setPopupTodayBorderColor(jo.optString("popupTodayBorderColor", "#1677FF"));
        app.setPopupCellRadius(jo.optInt("popupCellRadius", 4));
        app.setPopupPresetBgColor(jo.optString("popupPresetBgColor", "#FFFFFF"));
        app.setPopupPresetTextColor(jo.optString("popupPresetTextColor", "#262626"));
        app.setPopupPresetActiveBgColor(jo.optString("popupPresetActiveBgColor", "#E6F4FF"));
        app.setPopupPresetActiveTextColor(jo.optString("popupPresetActiveTextColor", "#1677FF"));
        app.setPopupPresetWidth(jo.optInt("popupPresetWidth", 112));
        return app;
    }

    public void writeXML(XMLPrintWriter writer) {
        writer.startTAG(XML_TAG)
                .attr("stylePreset", getStylePreset())
                .attr("borderStyle", borderStyle)
                .attr("borderWidth", borderWidth)
                .attr("borderColor", borderColor)
                .attr("hoverBorderColor", hoverBorderColor)
                .attr("focusBorderColor", focusBorderColor)
                .attr("borderRadius", borderRadius)
                .attr("backgroundColor", backgroundColor)
                .attr("textColor", textColor)
                .attr("labelColor", labelColor)
                .attr("fontWeight", fontWeight)
                .attr("controlFontSize", controlFontSize)
                .attr("minFontSize", minFontSize)
                .attr("maxFontSize", maxFontSize)
                .attr("leftIconType", leftIconType)
                .attr("leftIconColor", leftIconColor)
                .attr("rightIconType", rightIconType)
                .attr("rightIconColor", rightIconColor)
                .attr("rightIconCustom", rightIconCustom == null ? "" : rightIconCustom)
                .attr("separatorText", separatorText == null ? "\u2192" : separatorText)
                .attr("separatorColor", separatorColor)
                .attr("popupBgColor", popupBgColor)
                .attr("popupBorderColor", popupBorderColor)
                .attr("popupBorderWidth", popupBorderWidth)
                .attr("popupBorderRadius", popupBorderRadius)
                .attr("popupShadow", popupShadow)
                .attr("popupHeaderBgColor", popupHeaderBgColor)
                .attr("popupHeaderTextColor", popupHeaderTextColor)
                .attr("popupTextColor", popupTextColor)
                .attr("popupMutedTextColor", popupMutedTextColor)
                .attr("popupAvailableTextColor", popupAvailableTextColor == null ? "" : popupAvailableTextColor)
                .attr("popupAvailableBgColor", popupAvailableBgColor == null ? "transparent" : popupAvailableBgColor)
                .attr("popupDisabledTextColor", popupDisabledTextColor == null ? "" : popupDisabledTextColor)
                .attr("popupAvailableBold", popupAvailableBold == null ? AVAILABLE_BOLD_AUTO : popupAvailableBold)
                .attr("popupDividerColor", popupDividerColor)
                .attr("popupFontSize", popupFontSize)
                .attr("popupMinFontSize", popupMinFontSize)
                .attr("popupMaxFontSize", popupMaxFontSize)
                .attr("popupSelectedBgColor", popupSelectedBgColor)
                .attr("popupSelectedTextColor", popupSelectedTextColor)
                .attr("popupInRangeBgColor", popupInRangeBgColor)
                .attr("popupHoverBgColor", popupHoverBgColor)
                .attr("popupTodayBorderColor", popupTodayBorderColor)
                .attr("popupCellRadius", popupCellRadius)
                .attr("popupPresetBgColor", popupPresetBgColor)
                .attr("popupPresetTextColor", popupPresetTextColor)
                .attr("popupPresetActiveBgColor", popupPresetActiveBgColor)
                .attr("popupPresetActiveTextColor", popupPresetActiveTextColor)
                .attr("popupPresetWidth", popupPresetWidth)
                .end();
    }

    public void readXML(XMLableReader reader) {
        this.setStylePreset(reader.getAttrAsString("stylePreset", PRESET_DEFAULT));
        this.setBorderStyle(reader.getAttrAsString("borderStyle", BORDER_SOLID));
        this.setBorderWidth(reader.getAttrAsInt("borderWidth", 1));
        this.setBorderColor(reader.getAttrAsString("borderColor", "#D9D9D9"));
        this.setHoverBorderColor(reader.getAttrAsString("hoverBorderColor", "#4096FF"));
        this.setFocusBorderColor(reader.getAttrAsString("focusBorderColor", "#1677FF"));
        this.setBorderRadius(reader.getAttrAsInt("borderRadius", 6));
        this.setBackgroundColor(reader.getAttrAsString("backgroundColor", "#FFFFFF"));
        this.setTextColor(reader.getAttrAsString("textColor", "#262626"));
        this.setLabelColor(reader.getAttrAsString("labelColor", "#262626"));
        this.setFontWeight(reader.getAttrAsString("fontWeight", FONT_WEIGHT_NORMAL));
        this.setControlFontSize(reader.getAttrAsString("controlFontSize", ""));
        this.setFontSizeBounds(reader.getAttrAsInt("minFontSize", 12), reader.getAttrAsInt("maxFontSize", 24));
        this.setLeftIconType(reader.getAttrAsString("leftIconType", LEFT_ICON_NONE));
        this.setLeftIconColor(reader.getAttrAsString("leftIconColor", "#8C8C8C"));
        this.setRightIconType(reader.getAttrAsString("rightIconType", ICON_CALENDAR));
        this.setRightIconColor(reader.getAttrAsString("rightIconColor", "#8C8C8C"));
        this.setRightIconCustom(reader.getAttrAsString("rightIconCustom", ""));
        this.setSeparatorText(reader.getAttrAsString("separatorText", "\u2192"));
        this.setSeparatorColor(reader.getAttrAsString("separatorColor", "#8C8C8C"));

        this.setPopupBgColor(reader.getAttrAsString("popupBgColor", "#FFFFFF"));
        this.setPopupBorderColor(reader.getAttrAsString("popupBorderColor", "#F0F0F0"));
        this.setPopupBorderWidth(reader.getAttrAsInt("popupBorderWidth", 1));
        this.setPopupBorderRadius(reader.getAttrAsInt("popupBorderRadius", 8));
        this.setPopupShadow(reader.getAttrAsString("popupShadow", POPUP_SHADOW_DEFAULT));
        this.setPopupHeaderBgColor(reader.getAttrAsString("popupHeaderBgColor", "transparent"));
        this.setPopupHeaderTextColor(reader.getAttrAsString("popupHeaderTextColor", "#262626"));
        this.setPopupTextColor(reader.getAttrAsString("popupTextColor", "#262626"));
        this.setPopupMutedTextColor(reader.getAttrAsString("popupMutedTextColor", "#8C8C8C"));
        this.setPopupAvailableTextColor(reader.getAttrAsString("popupAvailableTextColor", ""));
        this.setPopupAvailableBgColor(reader.getAttrAsString("popupAvailableBgColor", "transparent"));
        this.setPopupDisabledTextColor(reader.getAttrAsString("popupDisabledTextColor", ""));
        this.setPopupAvailableBold(reader.getAttrAsString("popupAvailableBold", AVAILABLE_BOLD_AUTO));
        this.setPopupDividerColor(reader.getAttrAsString("popupDividerColor", "#F0F0F0"));
        this.setPopupFontSizeText(reader.getAttrAsString("popupFontSize", "14"));
        this.setPopupFontSizeBounds(reader.getAttrAsInt("popupMinFontSize", 12), reader.getAttrAsInt("popupMaxFontSize", 24));
        this.setPopupSelectedBgColor(reader.getAttrAsString("popupSelectedBgColor", "#1677FF"));
        this.setPopupSelectedTextColor(reader.getAttrAsString("popupSelectedTextColor", "#FFFFFF"));
        this.setPopupInRangeBgColor(reader.getAttrAsString("popupInRangeBgColor", "#E6F4FF"));
        this.setPopupHoverBgColor(reader.getAttrAsString("popupHoverBgColor", "#F5F5F5"));
        this.setPopupTodayBorderColor(reader.getAttrAsString("popupTodayBorderColor", "#1677FF"));
        this.setPopupCellRadius(reader.getAttrAsInt("popupCellRadius", 4));
        this.setPopupPresetBgColor(reader.getAttrAsString("popupPresetBgColor", "#FFFFFF"));
        this.setPopupPresetTextColor(reader.getAttrAsString("popupPresetTextColor", "#262626"));
        this.setPopupPresetActiveBgColor(reader.getAttrAsString("popupPresetActiveBgColor", "#E6F4FF"));
        this.setPopupPresetActiveTextColor(reader.getAttrAsString("popupPresetActiveTextColor", "#1677FF"));
        this.setPopupPresetWidth(reader.getAttrAsInt("popupPresetWidth", 112));
    }

    @Override
    public AntDateRangeAppearance clone() {
        AntDateRangeAppearance copy = new AntDateRangeAppearance();
        copy.stylePreset = this.stylePreset;
        copy.borderStyle = this.borderStyle;
        copy.borderWidth = this.borderWidth;
        copy.borderColor = this.borderColor;
        copy.hoverBorderColor = this.hoverBorderColor;
        copy.focusBorderColor = this.focusBorderColor;
        copy.borderRadius = this.borderRadius;
        copy.backgroundColor = this.backgroundColor;
        copy.textColor = this.textColor;
        copy.labelColor = this.labelColor;
        copy.fontWeight = this.fontWeight;
        copy.controlFontSize = this.controlFontSize;
        copy.minFontSize = this.minFontSize;
        copy.maxFontSize = this.maxFontSize;
        copy.leftIconType = this.leftIconType;
        copy.leftIconColor = this.leftIconColor;
        copy.rightIconType = this.rightIconType;
        copy.rightIconColor = this.rightIconColor;
        copy.rightIconCustom = this.rightIconCustom;
        copy.separatorText = this.separatorText;
        copy.separatorColor = this.separatorColor;

        copy.popupBgColor = this.popupBgColor;
        copy.popupBorderColor = this.popupBorderColor;
        copy.popupBorderWidth = this.popupBorderWidth;
        copy.popupBorderRadius = this.popupBorderRadius;
        copy.popupShadow = this.popupShadow;
        copy.popupHeaderBgColor = this.popupHeaderBgColor;
        copy.popupHeaderTextColor = this.popupHeaderTextColor;
        copy.popupTextColor = this.popupTextColor;
        copy.popupMutedTextColor = this.popupMutedTextColor;
        copy.popupAvailableTextColor = this.popupAvailableTextColor;
        copy.popupAvailableBgColor = this.popupAvailableBgColor;
        copy.popupDisabledTextColor = this.popupDisabledTextColor;
        copy.popupAvailableBold = this.popupAvailableBold;
        copy.popupDividerColor = this.popupDividerColor;
        copy.popupFontSize = this.popupFontSize;
        copy.popupMinFontSize = this.popupMinFontSize;
        copy.popupMaxFontSize = this.popupMaxFontSize;
        copy.popupSelectedBgColor = this.popupSelectedBgColor;
        copy.popupSelectedTextColor = this.popupSelectedTextColor;
        copy.popupInRangeBgColor = this.popupInRangeBgColor;
        copy.popupHoverBgColor = this.popupHoverBgColor;
        copy.popupTodayBorderColor = this.popupTodayBorderColor;
        copy.popupCellRadius = this.popupCellRadius;
        copy.popupPresetBgColor = this.popupPresetBgColor;
        copy.popupPresetTextColor = this.popupPresetTextColor;
        copy.popupPresetActiveBgColor = this.popupPresetActiveBgColor;
        copy.popupPresetActiveTextColor = this.popupPresetActiveTextColor;
        copy.popupPresetWidth = this.popupPresetWidth;
        return copy;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AntDateRangeAppearance)) {
            return false;
        }
        AntDateRangeAppearance o = (AntDateRangeAppearance) obj;
        return this.borderWidth == o.borderWidth
                && this.borderRadius == o.borderRadius
                && this.popupBorderWidth == o.popupBorderWidth
                && this.popupBorderRadius == o.popupBorderRadius
                && ComparatorUtils.equals(this.popupFontSize, o.popupFontSize)
                && this.popupMinFontSize == o.popupMinFontSize
                && this.popupMaxFontSize == o.popupMaxFontSize
                && this.popupCellRadius == o.popupCellRadius
                && this.popupPresetWidth == o.popupPresetWidth
                && ComparatorUtils.equals(this.stylePreset, o.stylePreset)
                && ComparatorUtils.equals(this.borderStyle, o.borderStyle)
                && ComparatorUtils.equals(this.borderColor, o.borderColor)
                && ComparatorUtils.equals(this.hoverBorderColor, o.hoverBorderColor)
                && ComparatorUtils.equals(this.focusBorderColor, o.focusBorderColor)
                && ComparatorUtils.equals(this.backgroundColor, o.backgroundColor)
                && ComparatorUtils.equals(this.textColor, o.textColor)
                && ComparatorUtils.equals(this.labelColor, o.labelColor)
                && ComparatorUtils.equals(this.fontWeight, o.fontWeight)
                && ComparatorUtils.equals(this.controlFontSize, o.controlFontSize)
                && this.minFontSize == o.minFontSize
                && this.maxFontSize == o.maxFontSize
                && ComparatorUtils.equals(this.leftIconType, o.leftIconType)
                && ComparatorUtils.equals(this.leftIconColor, o.leftIconColor)
                && ComparatorUtils.equals(this.rightIconType, o.rightIconType)
                && ComparatorUtils.equals(this.rightIconColor, o.rightIconColor)
                && ComparatorUtils.equals(this.rightIconCustom, o.rightIconCustom)
                && ComparatorUtils.equals(this.separatorText, o.separatorText)
                && ComparatorUtils.equals(this.separatorColor, o.separatorColor)
                && ComparatorUtils.equals(this.popupBgColor, o.popupBgColor)
                && ComparatorUtils.equals(this.popupBorderColor, o.popupBorderColor)
                && ComparatorUtils.equals(this.popupShadow, o.popupShadow)
                && ComparatorUtils.equals(this.popupHeaderBgColor, o.popupHeaderBgColor)
                && ComparatorUtils.equals(this.popupHeaderTextColor, o.popupHeaderTextColor)
                && ComparatorUtils.equals(this.popupTextColor, o.popupTextColor)
                && ComparatorUtils.equals(this.popupMutedTextColor, o.popupMutedTextColor)
                && ComparatorUtils.equals(this.popupAvailableTextColor, o.popupAvailableTextColor)
                && ComparatorUtils.equals(this.popupAvailableBgColor, o.popupAvailableBgColor)
                && ComparatorUtils.equals(this.popupDisabledTextColor, o.popupDisabledTextColor)
                && ComparatorUtils.equals(this.popupAvailableBold, o.popupAvailableBold)
                && ComparatorUtils.equals(this.popupDividerColor, o.popupDividerColor)
                && ComparatorUtils.equals(this.popupSelectedBgColor, o.popupSelectedBgColor)
                && ComparatorUtils.equals(this.popupSelectedTextColor, o.popupSelectedTextColor)
                && ComparatorUtils.equals(this.popupInRangeBgColor, o.popupInRangeBgColor)
                && ComparatorUtils.equals(this.popupHoverBgColor, o.popupHoverBgColor)
                && ComparatorUtils.equals(this.popupTodayBorderColor, o.popupTodayBorderColor)
                && ComparatorUtils.equals(this.popupPresetBgColor, o.popupPresetBgColor)
                && ComparatorUtils.equals(this.popupPresetTextColor, o.popupPresetTextColor)
                && ComparatorUtils.equals(this.popupPresetActiveBgColor, o.popupPresetActiveBgColor)
                && ComparatorUtils.equals(this.popupPresetActiveTextColor, o.popupPresetActiveTextColor);
    }

    @Override
    public String toString() {
        String borderDesc = BORDER_NONE.equals(borderStyle) || borderWidth == 0
                ? "\u65e0\u8fb9\u6846"
                : borderWidth + "px " + borderColor;
        String sepDesc = StringUtils.isEmpty(separatorText) ? "\u65e0" : separatorText;
        return borderDesc + " | " + backgroundColor + " | " + sepDesc;
    }
}
