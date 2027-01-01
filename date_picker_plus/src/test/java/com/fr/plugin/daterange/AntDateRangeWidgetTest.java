package com.fr.plugin.daterange;

import com.fr.base.BaseFormula;
import com.fr.config.DayOfWeek;
import com.fr.design.designer.creator.CRPropertyDescriptor;
import com.fr.design.designer.creator.XCreatorUtils;
import com.fr.general.FArray;
import com.fr.json.JSONArray;
import com.fr.json.JSONObject;
import com.fr.plugin.daterange.designer.XAntDateRangeWidget;
import com.fr.plugin.daterange.designer.UploadedIcon;
import com.fr.plugin.daterange.designer.editor.WidgetConfigEditor;
import com.fr.plugin.daterange.provider.AntDateRangeFormProvider;
import com.fr.plugin.daterange.provider.AntDateRangeParameterProvider;
import com.fr.plugin.daterange.resource.AntDateRangeCssHandler;
import com.fr.plugin.daterange.resource.AntDateRangeJsHandler;
import com.fr.plugin.daterange.resource.AntDateRangeLocaleFinder;
import com.fr.plugin.daterange.widget.AntDateRangeAppearance;
import com.fr.plugin.daterange.widget.AntDateRangeConfig;
import com.fr.plugin.daterange.widget.AntDateRangeWidget;
import com.fr.plugin.daterange.widget.BorderShadow;
import com.fr.plugin.daterange.widget.CustomStylePresetStore;
import com.fr.script.Calculator;
import com.fr.stable.core.NodeVisitor;
import com.fr.stable.web.BrowserProvider;
import com.fr.stable.web.Device;
import com.fr.stable.web.Repository;
import com.fr.stable.web.SessionProvider;
import com.fr.stable.script.AbstractNameSpace;
import com.fr.stable.script.CalculatorProvider;
import com.fr.stable.script.Function;
import com.fr.stable.script.Node;
import com.fr.web.Browser;
import com.fr.web.core.TemplateSessionIDInfo;
import com.fr.stable.xml.XMLPrintWriter;
import com.fr.stable.xml.XMLableReader;

import javax.servlet.http.HttpServletRequest;
import java.io.StringWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Self-contained Java verification suite for FineReport 10.0 AntDateRangePicker plugin.
 */
public class AntDateRangeWidgetTest {

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Assertion failed: " + msg);
        }
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " - expected: <" + expected + "> but was: <" + actual + ">");
        }
    }

    public static void main(String[] args) throws Exception {
        testXmlRoundTripAndClone();
        testControlStyle();
        testShadows();
        testEmStyles();
        testBorderLengths();
        testDateTimeUpperBound();
        testWhitelistFallback();
        testJsonConfigSerialization();
        testUnifiedConfigAndDesignerPreview();
        testDisplayYearXmlConfigAndClone();
        testDisplayYearFormulaEvaluationAndCleanup();
        testDisplayYearRangeClippingAndFiltering();
        testDisplayYearDependenceFiltering();
        testDisplayYearCreateJSONConfig();
        testDisplayYearCreateJSONData();
        testFirstDayOfWeekConfigAndQuickRange();
        testAvailableDisabledDateAppearanceConfig();
        testSingleModeDialogVisibilityAndConfigPreservation();
        testProvidersAndResources();
        System.out.println("ALL JAVA PLUGIN VERIFICATION TESTS PASSED.");
    }

    private static void testDateTimeUpperBound() throws Exception {
        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("timeBound");
        w.setValueTypeMode(AntDateRangeWidget.VALUE_TYPE_DATETIME);
        w.setTimeFormat("HH:mm:ss.SSS");
        w.setDefaultStartDate("2026-12-31 09:30:00.123");
        w.setDefaultEndDate("2026-12-31 23:59:59.999");
        Calculator calc = Calculator.createCalculator();
        Repository repo = createMockRepository();
        for (Object bound : new Object[]{"2026-12-31", "2026/12/31", java.sql.Date.valueOf("2026-12-31")}) {
            w.setMaxDate(bound);
            assertEquals("2026-12-31 23:59:59.999", w.createJSONConfig(repo, calc, new NodeVisitor()).getString("maxDate"),
                    "date-only upper bound includes the last millisecond");
            assertTrue(w.resolveEffectiveDefaultPair(calc) != null, "last millisecond is selectable");
        }
        w.setMaxDate("2026-12-31 00:00:00.000");
        assertEquals("2026-12-31 00:00:00.000", w.getWidgetConfig().getMaxDate(), "explicit midnight survives editor");
        assertEquals("2026-12-31 00:00:00.000", w.createJSONConfig(repo, calc, new NodeVisitor()).getString("maxDate"),
                "explicit midnight is not expanded");
        assertTrue(w.resolveEffectiveDefaultPair(calc) == null, "late default exceeds explicit midnight");
        w.setMaxDate(null);
        w.setDefaultQuickRange("today");
        assertTrue(w.resolveEffectiveDefaultPair(calc)[1].endsWith("23:59:59.999"), "quick range millisecond precision");
    }

    private static void testWhitelistFallback() throws Exception {
        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("fallback");
        w.setAllowedDatesFilterByDisplayYear(true);
        w.setDefaultQuickRange("today");
        w.setDefaultStartDate("2001-12-30");
        w.setDefaultEndDate("2002-01-02");
        w.setAllowedDates(Arrays.asList("2001-12-30", "2002-01-02"));
        Calculator calc = Calculator.createCalculator();
        Set<Integer> years = w.resolveInitialDisplayYears(calc);
        assertTrue(years.containsAll(Arrays.asList(2001, 2002, java.util.Calendar.getInstance().get(java.util.Calendar.YEAR))),
                "include fallback years even when a quick range exists");
        assertTrue(Arrays.equals(new String[]{"2001-12-30", "2002-01-02"}, w.resolveEffectiveDefaultPair(calc)),
                "disallowed quick range falls back to allowed cross-year defaults");
        w.setAllowedDates(new String[0]);
        assertEquals("[]", w.getAllowedDatesRaw(), "empty collection stays configured");
        assertEquals(0, w.createJSONConfig(createMockRepository(), calc, new NodeVisitor()).getJSONArray("allowedDates").length(),
                "empty whitelist means no date is selectable");
        assertTrue(w.resolveEffectiveDefaultPair(calc) == null, "empty whitelist rejects all defaults");
        w.setAllowedDates(null);
        assertTrue(w.resolveAllowedDates(calc) == null, "unset whitelist removes restrictions");
    }

    private static void testShadows() throws Exception {
        JSONObject legacy = new JSONObject();
        legacy.put("popupShadow", "strong");
        AntDateRangeAppearance style = AntDateRangeAppearance.fromJSON(legacy);
        assertEquals("none", style.getControlShadow(), "no change to old control");
        assertEquals("strong", style.getPopupShadow(), "retain old popup shadow");
        style.setControlShadowConfig(new BorderShadow("custom", "invalid", 112, "-0.25", "4px", "-1", "-.5em", true));
        BorderShadow custom = style.getControlShadowConfig();
        assertEquals("#000000", custom.color, "safe shadow color");
        assertEquals(100, custom.opacity, "clamp opacity");
        assertEquals("-0.25em", custom.offsetX, "negative offset");
        assertEquals("0.25em", custom.offsetY, "reject px");
        assertEquals("0.75em", custom.blur, "non-negative blur");
        assertEquals("-.5em", custom.spread, "negative spread");
        style.setControlShadow("light");
        style.setControlShadow("custom");
        assertEquals(custom, style.getControlShadowConfig(), "remember custom values");
        style.setPopupShadow("invalid");
        assertEquals("default", style.getPopupShadow(), "popup fallback");
    }

    private static void testEmStyles() throws Exception {
        AntDateRangeWidget widget = new AntDateRangeWidget();
        widget.setFontSize(17);
        assertEquals(17, widget.getWidgetConfig().clone().getTemplateFontSize(), "native base for dialog");
        AntDateRangeAppearance style = widget.getAppearanceConfig();
        style.setControlShadowConfig(new BorderShadow("custom", "#123456", 0, "-0.25", "0.5", "0", "-0.125", true));
        style.setPopupShadowConfig(new BorderShadow("custom", "#1677FF", 35, "0", "0.25em", "1.2", "0.125", false));
        assertEquals("-0.25em", style.toJSON().getString("controlShadowOffsetX"), "control shadow JSON");
        assertEquals(35, style.toJSON().getInt("popupShadowOpacity"), "popup shadow JSON");
        style.setControlFontSize("2vw");
        style.setFontSizeBounds(12, 16);
        style.setLabelFontSize(" 1.25 ");
        style.setDateFontSize("0.875EM");
        style.setLabelMargin("0 0.5 0 -0.25");
        style.setControlPadding("0.25 1em");
        style.setIconGap("0.5");
        style.setSeparatorGap("0.25em");
        style.setPopupHeaderFontSize("1.25em");
        style.setPopupDateFontSize("0.875");
        style.setPopupPresetFontSize("1.125");
        style.setPopupDateGap("0.5");
        style.setPopupPresetGap("0.25em");
        style.setPopupPadding("0 1");
        style.setBorderWidthText(" 0.125 ");
        style.setBorderRadiusText("0.5EM");
        style.setPopupBorderWidthText("0.1em");
        style.setPopupBorderRadiusText("0.75");
        style.setPopupCellRadiusText("0.25");
        assertEquals(16, style.getPopupFontSize(), "default panel follows bounded control");
        assertEquals(20, style.getPreviewLabelSize(16), "label em after clamp");
        assertEquals(14, style.getPreviewDateSize(16), "date em");
        assertEquals("0 0.5em 0 -0.25em", style.getLabelMargin(), "bare em margin");
        assertEquals("0.25em 1em", style.getControlPadding(), "bare em padding");
        assertEquals("0 1em", style.getPopupPadding(), "bare popup padding");
        assertEquals(20, style.previewPopupSize(style.getPopupHeaderFontSize()), "popup header em");
        style.setPopupFontSizeText("1.25em");
        assertEquals(20, style.getPopupFontSize(), "relative panel base");
        assertEquals(25, style.previewPopupSize(style.getPopupHeaderFontSize()), "nested em");
        assertEquals("0.125em", style.getBorderWidthText(), "bare border size is em");
        assertEquals(2, style.getBorderWidth(), "border uses bounded control font");
        assertEquals(8, style.getBorderRadius(), "radius uses bounded control font");
        assertEquals(2, style.getPopupBorderWidth(), "panel border follows panel size");
        assertEquals(15, style.getPopupBorderRadius(), "panel radius follows panel size");
        assertEquals(5, style.getPopupCellRadius(), "cell radius follows date size");
        assertEquals(style, style.clone(), "clone retains relative lengths");
        assertEquals(style, AntDateRangeAppearance.fromJSON(style.toJSON()), "em custom preset");
        StringWriter sw = new StringWriter();
        XMLPrintWriter writer = XMLPrintWriter.create(sw);
        writer.startTAG("Widget");
        widget.writeXML(writer);
        writer.end();
        writer.flush();
        XMLableReader reader = XMLableReader.createXMLableReader(sw.toString());
        AntDateRangeWidget loaded = new AntDateRangeWidget();
        reader.readXMLObject(loaded);
        reader.close();
        assertEquals(style, loaded.getAppearanceConfig(), "em XML round trip");
        loaded.setStylePreset("quanfeng");
        assertEquals(20, loaded.getAppearanceConfig().getPopupFontSize(), "theme retains base fonts and bounds");
        style.setLabelFontSize("0em");
        style.setDateFontSize("-1");
        style.setIconGap("-0.5");
        style.setSeparatorGap("1 2");
        style.setPopupPadding("-1");
        style.setPopupDateGap("0");
        assertEquals("", style.getLabelFontSize(), "reject zero em font");
        assertEquals("", style.getDateFontSize(), "reject negative em font");
        assertEquals("", style.getIconGap(), "reject negative gap");
        assertEquals("", style.getSeparatorGap(), "gap has one value");
        assertEquals("", style.getPopupPadding(), "reject negative unitless padding");
        assertEquals("0", style.getPopupDateGap(), "accept zero gap");
    }

    private static void testBorderLengths() throws Exception {
        AntDateRangeAppearance style = new AntDateRangeAppearance();
        style.setBorderWidthText("0");
        style.setPopupCellRadiusText("0em");
        assertEquals(0, style.getBorderWidth(), "zero border");
        assertEquals(0, style.getPopupCellRadius(), "square dates");
        assertEquals("0em", style.toJSON().get("borderWidth"), "zero retains em unit");
        style.setBorderWidthText("");
        assertEquals(1, style.getBorderWidth(), "blank restores default width");
        assertTrue(!AntDateRangeAppearance.isValidBorderLength("-1em"), "negative border");
        assertTrue(!AntDateRangeAppearance.isValidBorderLength("1 2"), "multiple border lengths");
        assertTrue(!AntDateRangeAppearance.isValidBorderLength("2rem"), "invalid unit");

        // 1.0.5 XML and preset JSON stored integer px values under the same keys.
        String legacy = "<Widget><AntDateRangeAppearance borderWidth='2' borderRadius='8' "
                + "popupBorderWidth='3' popupBorderRadius='12' popupCellRadius='5'/></Widget>";
        XMLableReader reader = XMLableReader.createXMLableReader(legacy);
        AntDateRangeWidget widget = new AntDateRangeWidget();
        reader.readXMLObject(widget);
        reader.close();
        AntDateRangeAppearance original = widget.getAppearanceConfig();
        original.setControlFontSize("24px");
        original.setPopupFontSizeText("20px");
        assertEquals("2px", original.getBorderWidthText(), "legacy control border");
        assertEquals("8px", original.getBorderRadiusText(), "legacy control radius");
        assertEquals("3px", original.getPopupBorderWidthText(), "legacy panel border");
        assertEquals("12px", original.getPopupBorderRadiusText(), "legacy panel radius");
        assertEquals("5px", original.getPopupCellRadiusText(), "legacy date radius");
        assertEquals(2, original.toJSON().get("borderWidth"), "legacy numeric API");
        assertEquals(original, AntDateRangeAppearance.fromJSON(original.toJSON()), "legacy preset round-trip");
        original.setBorderWidthText("1");
        assertEquals(24, original.getBorderWidth(), "new bare one means one em");
        assertEquals("1em", original.toJSON().get("borderWidth"), "unit preserved on save");
    }

    private static void testControlStyle() throws Exception {
        AntDateRangeAppearance style = new AntDateRangeAppearance();
        style.setLabelColor("  ");
        style.setLabelFontSize("1.5vw");
        style.setLabelBold(true);
        style.setLabelMargin(" 0  0.5em 0 -2px ");
        style.setControlPadding("2px 1rem");
        style.setDateFontSize("17px");
        style.setDateColor("#284375");
        style.setDateWidth("6.25EM");
        style.setDateMargin("0 auto 1px");
        style.setLeftIconType("custom");
        style.setLeftIconColor("");
        style.setRightIconColor("");
        style.setSeparatorColor("");
        java.nio.file.Path svg = java.nio.file.Files.createTempFile("date-icon", ".svg");
        java.nio.file.Path png = java.nio.file.Files.createTempFile("date-icon", ".png");
        try {
            String xml = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'><circle cx='8' cy='8' r='7'/></svg>";
            java.nio.file.Files.write(svg, xml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            style.setLeftIconCustom(UploadedIcon.read(svg.toFile()));
            assertTrue(style.getLeftIconCustom().startsWith("data:image/svg+xml;base64,"), "embedded SVG");
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = img.createGraphics();
            g.setColor(java.awt.Color.BLUE);
            new UploadedIcon().draw(g, style.getLeftIconCustom(), 0, 0, 16);
            g.dispose();
            assertEquals(java.awt.Color.BLUE.getRGB(), img.getRGB(8, 8), "SVG preview uses icon color");
            javax.imageio.ImageIO.write(img, "png", png.toFile());
            assertTrue(UploadedIcon.read(png.toFile()).startsWith("data:image/png;base64,"), "embedded PNG");
        } finally {
            java.nio.file.Files.deleteIfExists(svg);
            java.nio.file.Files.deleteIfExists(png);
        }
        assertEquals("0 0.5em 0 -2px", style.getLabelMargin(), "margin shorthand");
        assertEquals("6.25em", style.getDateWidth(), "em width");
        assertEquals(24, style.getPreviewLabelSize(14), "label shares vw bounds");
        assertEquals(17, style.getPreviewDateSize(14), "independent date size");
        assertEquals(style, AntDateRangeAppearance.fromJSON(style.toJSON()), "style preset round trip");
        AntDateRangeWidget widget = new AntDateRangeWidget();
        widget.setAppearanceConfig(style);
        StringWriter sw = new StringWriter();
        XMLPrintWriter writer = XMLPrintWriter.create(sw);
        writer.startTAG("Widget");
        widget.writeXML(writer);
        writer.end();
        writer.flush();
        XMLableReader reader = XMLableReader.createXMLableReader(sw.toString());
        AntDateRangeWidget loaded = new AntDateRangeWidget();
        reader.readXMLObject(loaded);
        reader.close();
        assertEquals(style, loaded.getAppearanceConfig(), "custom styles and blank colors survive XML");
        style.setControlPadding("-1px");
        style.setDateMargin("1px 2px 3px 4px 5px");
        style.setDateWidth("5vw");
        assertEquals("", style.getControlPadding(), "no negative padding");
        assertEquals("", style.getDateMargin(), "no fifth margin value");
        assertEquals("", style.getDateWidth(), "width accepts only px, rem, em or auto");
        assertEquals("2px 1rem", loaded.getAppearanceConfig().getControlPadding(), "independent clone");
    }

    private static void testXmlRoundTripAndClone() throws Exception {
        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("orderDateRange");
        w.setFontSize(12);
        w.setAllowBlank(false);
        w.setAllowClear(false);
        w.setDefaultStartDate("2026-01-01");
        w.setDefaultEndDate("2026-01-31");
        w.setDefaultQuickRange("thisMonth");
        w.setMinDate("2025-01-01");
        w.setMaxDate("2026-12-31");
        w.setAllowedDates("2026-01-01,2026-01-05~2026-01-07");
        w.setFormatText("YYYY-MM-DD");
        w.setParamMode("dual");
        w.setStartParamName("beginDt");
        w.setEndParamName("endDt");
        w.setSeparator("~");
        w.setAutoQuery(true);
        w.setEnablePresets(true);
        w.setEnabledPresets("today,last7Days,thisMonth");
        w.setStartPlaceholder("起始日期");
        w.setEndPlaceholder("截止日期");
        w.setLabelPosition(AntDateRangeWidget.LABEL_POSITION_INSIDE);
        w.setFitContainer(false);
        w.setShowTime(true);
        w.setTimeFormat("HH:mm:ss");

        AntDateRangeAppearance app = new AntDateRangeAppearance();
        app.setBorderStyle(AntDateRangeAppearance.BORDER_DASHED);
        app.setBorderWidth(2);
        app.setBorderColor("#1677FF");
        app.setHoverBorderColor("#4096FF");
        app.setFocusBorderColor("#0958D9");
        app.setBorderRadius(8);
        app.setBackgroundColor("#F0F5FF");
        app.setStylePreset(AntDateRangeAppearance.PRESET_CUSTOM);
        app.setTextColor("#083880");
        app.setLabelColor("#1C4390");
        app.setFontWeight(AntDateRangeAppearance.FONT_WEIGHT_BOLD);
        app.setControlFontSize("0.75vw");
        app.setFontSizeBounds(10, 28);
        app.setLeftIconType(AntDateRangeAppearance.LEFT_ICON_CALENDAR);
        app.setLeftIconColor("#083880");
        app.setRightIconType(AntDateRangeAppearance.ICON_CLOCK);
        app.setRightIconColor("#1677FF");
        app.setSeparatorText("至");
        app.setSeparatorColor("#595959");
        app.setPopupBgColor("#141B2D");
        app.setPopupBorderColor("#2B3B59");
        app.setPopupBorderWidth(2);
        app.setPopupBorderRadius(10);
        app.setPopupShadow(AntDateRangeAppearance.POPUP_SHADOW_STRONG);
        app.setPopupHeaderBgColor("#101727");
        app.setPopupHeaderTextColor("#E6ECF8");
        app.setPopupTextColor("#D8E2F3");
        app.setPopupMutedTextColor("#7E8FA9");
        app.setPopupDividerColor("#25344E");
        app.setPopupFontSize(13);
        app.setPopupSelectedBgColor("#0958D9");
        app.setPopupSelectedTextColor("#FFFFFF");
        app.setPopupInRangeBgColor("#1D3557");
        app.setPopupHoverBgColor("#1E2C45");
        app.setPopupTodayBorderColor("#4096FF");
        app.setPopupCellRadius(6);
        app.setPopupPresetBgColor("#101727");
        app.setPopupPresetTextColor("#C7D4EA");
        app.setPopupPresetActiveBgColor("#1D3557");
        app.setPopupPresetActiveTextColor("#69B1FF");
        app.setPopupPresetWidth(128);
        w.setAppearanceConfig(app);

        // Clone & equals check (supports designer copy/paste independence)
        AntDateRangeWidget copy = (AntDateRangeWidget) w.clone();
        assertTrue(w.equals(copy), "Cloned widget must equal original");
        copy.setStartParamName("otherStart");
        assertTrue(!w.equals(copy), "Mutating cloned widget must not mutate original");

        // XML write -> read round trip
        StringWriter sw = new StringWriter();
        XMLPrintWriter writer = XMLPrintWriter.create(sw);
        writer.startTAG("Widget");
        w.writeXML(writer);
        writer.end();
        writer.flush();

        String xml = sw.toString();
        AntDateRangeWidget restored = new AntDateRangeWidget();
        XMLableReader reader = XMLableReader.createXMLableReader(xml);
        reader.readXMLObject(restored);
        reader.close();

        assertEquals(w.getWidgetName(), restored.getWidgetName(), "widgetName round-trip");
        assertEquals(12, restored.getFontSize(), "FineReport default font size round-trip");
        assertEquals(w.isAllowBlank(), restored.isAllowBlank(), "allowBlank round-trip");
        assertEquals(w.isAllowClear(), restored.isAllowClear(), "allowClear round-trip");
        assertEquals(w.getDefaultStartDateRaw(), restored.getDefaultStartDateRaw(), "defaultStartDate round-trip");
        assertEquals(w.getDefaultEndDateRaw(), restored.getDefaultEndDateRaw(), "defaultEndDate round-trip");
        assertEquals(w.getDefaultQuickRange(), restored.getDefaultQuickRange(), "defaultQuickRange round-trip");
        assertEquals(w.getMinDateRaw(), restored.getMinDateRaw(), "minDate round-trip");
        assertEquals(w.getMaxDateRaw(), restored.getMaxDateRaw(), "maxDate round-trip");
        assertEquals("2026-01-01,2026-01-05~2026-01-07", restored.getAllowedDatesRaw(), "allowedDates round-trip");
        assertEquals(w.getParamMode(), restored.getParamMode(), "paramMode round-trip");
        assertEquals(w.getStartParamName(), restored.getStartParamName(), "startParamName round-trip");
        assertEquals(w.getEndParamName(), restored.getEndParamName(), "endParamName round-trip");
        assertEquals(w.getSeparator(), restored.getSeparator(), "separator round-trip");
        assertEquals(w.isAutoQuery(), restored.isAutoQuery(), "autoQuery round-trip");
        assertEquals(w.getEnabledPresets(), restored.getEnabledPresets(), "enabledPresets round-trip");
        assertEquals(w.getStartPlaceholder(), restored.getStartPlaceholder(), "startPlaceholder round-trip");
        assertEquals(w.getEndPlaceholder(), restored.getEndPlaceholder(), "endPlaceholder round-trip");
        assertEquals(AntDateRangeWidget.LABEL_POSITION_INSIDE, restored.getLabelPosition(), "labelPosition round-trip");
        assertEquals(w.isFitContainer(), restored.isFitContainer(), "fitContainer round-trip");
        assertEquals(true, restored.isShowTime(), "showTime round-trip");
        assertEquals("HH:mm:ss", restored.getTimeFormat(), "timeFormat round-trip");
        assertEquals("YYYY-MM-DD HH:mm:ss", restored.getEffectiveFormatText(), "effectiveFormatText with showTime");
        assertEquals(w.getAppearanceConfig(), restored.getAppearanceConfig(), "appearanceConfig round-trip");
        assertEquals("0.75vw", restored.getAppearanceConfig().getControlFontSize(), "viewport font round-trip");
        assertEquals(10, restored.getAppearanceConfig().getMinFontSize(), "min font round-trip");
        assertEquals(28, restored.getAppearanceConfig().getMaxFontSize(), "max font round-trip");
        assertEquals(14, restored.getAppearanceConfig().getPreviewFontSize(12), "1920px preview");
        assertEquals(13, restored.getAppearanceConfig().getPopupFontSize(), "legacy numeric popup size");
        assertEquals(13, restored.getAppearanceConfig().toJSON().get("popupFontSize"), "legacy popup JSON stays numeric");
        assertEquals("至", restored.getAppearanceConfig().getSeparatorText(), "separatorText round-trip");
        assertEquals(AntDateRangeAppearance.PRESET_CUSTOM, restored.getAppearanceConfig().getStylePreset(), "stylePreset round-trip");
        assertEquals("#083880", restored.getAppearanceConfig().getTextColor(), "textColor round-trip");
        assertEquals("#1C4390", restored.getAppearanceConfig().getLabelColor(), "labelColor round-trip");
        assertEquals(AntDateRangeAppearance.FONT_WEIGHT_BOLD, restored.getAppearanceConfig().getFontWeight(), "fontWeight round-trip");
        assertEquals(AntDateRangeAppearance.LEFT_ICON_CALENDAR, restored.getAppearanceConfig().getLeftIconType(), "leftIconType round-trip");
        assertEquals("#083880", restored.getAppearanceConfig().getLeftIconColor(), "leftIconColor round-trip");
        assertEquals(AntDateRangeAppearance.ICON_CLOCK, restored.getAppearanceConfig().getRightIconType(), "rightIconType round-trip");
        assertEquals("#141B2D", restored.getAppearanceConfig().getPopupBgColor(), "popupBgColor round-trip");
        assertEquals(AntDateRangeAppearance.POPUP_SHADOW_STRONG, restored.getAppearanceConfig().getPopupShadow(), "popupShadow round-trip");
        assertEquals("#0958D9", restored.getAppearanceConfig().getPopupSelectedBgColor(), "popupSelectedBgColor round-trip");
        assertEquals(128, restored.getAppearanceConfig().getPopupPresetWidth(), "popupPresetWidth round-trip");
        // Verify FineReport BaseFormula round-trip for defaultStartDate/EndDate and minDate/maxDate
        AntDateRangeWidget fw = new AntDateRangeWidget();
        fw.setWidgetName("formulaDateRange");
        fw.getAppearanceConfig().setPopupFontSizeText(" 1.5VH ");
        fw.getAppearanceConfig().setPopupFontSizeBounds(13, 19);
        AntDateRangeAppearance panel = fw.getAppearanceConfig();
        panel.setPopupBorderStyle("DASHED");
        panel.setPopupPadding(" 2px   1EM  0  4px ");
        panel.setPopupBgColor("transparent");
        panel.setPopupTextColor("#112233");
        panel.setPopupHeaderBold(false);
        panel.setPopupHeaderFontSize("2VW");
        panel.setPopupDateFontSize("15px");
        panel.setPopupPresetFontSize("1vh");
        panel.setPopupPresetBold(true);
        fw.setLabelName("统计周期：");
        fw.setDefaultStartDate(BaseFormula.createFormulaBuilder().build("=DATE(2026, 1, 10)"));
        fw.setDefaultEndDate(BaseFormula.createFormulaBuilder().build("=DATE(2026, 1, 20)"));
        fw.setMinDate(BaseFormula.createFormulaBuilder().build("=DATE(2026, 1, 1)"));
        fw.setMaxDate(BaseFormula.createFormulaBuilder().build("=DATE(2026, 12, 31)"));
        fw.setAllowedDates(BaseFormula.createFormulaBuilder().build("=ARRAY(\"2026-01-10\",\"2026-01-20\")"));

        assertTrue(fw.getDefaultStartDate() instanceof BaseFormula, "defaultStartDate returns BaseFormula");
        assertTrue(fw.getDefaultEndDate() instanceof BaseFormula, "defaultEndDate returns BaseFormula");
        assertTrue(fw.getMinDate() instanceof BaseFormula, "minDate returns BaseFormula");
        assertTrue(fw.getMaxDate() instanceof BaseFormula, "maxDate returns BaseFormula");
        assertTrue(fw.getAllowedDates() instanceof BaseFormula, "allowedDates returns BaseFormula");

        StringWriter fsw = new StringWriter();
        XMLPrintWriter fwriter = XMLPrintWriter.create(fsw);
        fwriter.startTAG("Widget");
        fw.writeXML(fwriter);
        fwriter.end();
        fwriter.flush();

        AntDateRangeWidget fRestored = new AntDateRangeWidget();
        XMLableReader freader = XMLableReader.createXMLableReader(fsw.toString());
        freader.readXMLObject(fRestored);
        freader.close();

        assertTrue(fRestored.getDefaultStartDate() instanceof BaseFormula, "restored defaultStartDate is BaseFormula");
        assertTrue(fRestored.getMinDate() instanceof BaseFormula, "restored minDate is BaseFormula");
        assertTrue(fRestored.getAllowedDates() instanceof BaseFormula, "restored allowedDates is BaseFormula");
        assertEquals("统计周期：", fRestored.getLabelName(), "labelName round-trip");
        assertEquals(14, fRestored.getFontSize(), "plugin default font size round-trip");
        assertEquals("1.5vh", fRestored.getAppearanceConfig().getPopupFontSizeText(), "popup font XML");
        assertEquals(13, fRestored.getAppearanceConfig().getPopupMinFontSize(), "popup minimum XML");
        assertEquals(19, fRestored.getAppearanceConfig().getPopupMaxFontSize(), "popup maximum XML");
        assertEquals(16, fRestored.getAppearanceConfig().getPopupFontSize(), "1080px popup preview");
        AntDateRangeAppearance saved = fRestored.getAppearanceConfig();
        assertEquals("dashed", saved.getPopupBorderStyle(), "panel border XML");
        assertEquals("2px 1em 0 4px", saved.getPopupPadding(), "panel padding XML");
        assertEquals("transparent", saved.getPopupBgColor(), "panel transparent XML");
        assertEquals("", saved.getPopupHeaderTextColor(), "header color follows panel after XML");
        assertEquals("", saved.getPopupPresetTextColor(), "preset color follows panel after XML");
        assertTrue(!saved.isPopupHeaderBold() && saved.isPopupPresetBold(), "section weights XML");
        assertEquals(19, saved.previewPopupSize(saved.getPopupHeaderFontSize()), "header maximum");
        assertEquals(15, saved.previewPopupSize(saved.getPopupDateFontSize()), "calendar fixed size");
        assertEquals(13, saved.previewPopupSize(saved.getPopupPresetFontSize()), "sidebar minimum");
        assertEquals(16, saved.previewPopupSize(""), "inherit popup size");
        assertTrue(panel.equals(saved) && panel.equals(AntDateRangeAppearance.fromJSON(panel.toJSON())), "panel XML and JSON round-trip");
        assertTrue(panel.equals(panel.clone()), "clone popup settings");
        saved.setPopupPadding("1px -1px");
        assertEquals("", saved.getPopupPadding(), "invalid popup padding");
        assertTrue(!panel.equals(saved), "compare popup settings");
    }

    private static void testJsonConfigSerialization() throws Exception {
        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("dateRange");
        w.setFontSize(18);
        w.getAppearanceConfig().setControlFontSize(" 1.3VH ");
        w.getAppearanceConfig().setPopupFontSizeText("0.75vw");
        w.setLabelName("订单日期：");
        w.setLabelPosition(AntDateRangeWidget.LABEL_POSITION_INSIDE);
        w.setStartParamName("startDate");
        w.setEndParamName("endDate");
        w.setAutoQuery(true);
        w.setDefaultQuickRange("last7Days");
        w.setDefaultStartDate(BaseFormula.createFormulaBuilder().build("=$pStart"));
        w.setDefaultEndDate(BaseFormula.createFormulaBuilder().build("=$pEnd"));
        w.setMinDate(BaseFormula.createFormulaBuilder().build("=\"2026-01-\" + \"01\""));
        w.setMaxDate(BaseFormula.createFormulaBuilder().build("=\"2026-12-\" + \"31\""));

        Calculator calc = Calculator.createCalculator();
        java.util.Calendar calStart = java.util.Calendar.getInstance();
        calStart.set(2026, java.util.Calendar.MARCH, 5, 0, 0, 0);
        java.util.Calendar calEnd = java.util.Calendar.getInstance();
        calEnd.set(2026, java.util.Calendar.MARCH, 25, 0, 0, 0);
        java.util.Map<String, Object> paramMap = new java.util.HashMap<>();
        paramMap.put("pStart", calStart.getTime());
        paramMap.put("pEnd", calEnd.getTime());
        calc.pushNameSpace(com.fr.base.ParameterMapNameSpace.create(paramMap));

        String[] deps = w.dependence(calc);
        String depsJoined = Arrays.toString(deps).toLowerCase();
        assertTrue(depsJoined.contains("pstart"), "formula dependence includes pStart, got: " + Arrays.toString(deps));
        assertTrue(depsJoined.contains("pend"), "formula dependence includes pEnd, got: " + Arrays.toString(deps));

        Repository mockRepo = (Repository) Proxy.newProxyInstance(
                Repository.class.getClassLoader(),
                new Class<?>[]{Repository.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        Class<?> ret = method.getReturnType();
                        if (ret == boolean.class) return false;
                        if (ret == int.class) return 0;
                        if (ret == long.class) return 0L;
                        if (ret == String.class) return "";
                        if (ret == Browser.class || ret == BrowserProvider.class) return new Browser();
                        if (ret == Device.class) return Device.PC;
                        return null;
                    }
                }
        );
        JSONObject jo = w.createJSONConfig(mockRepo, calc, new NodeVisitor());
        assertEquals("antdaterangepicker", jo.getString("type"), "xtype");
        assertEquals("DATERANGE", jo.getString("widgetName"), "widgetName");
        assertEquals(18, jo.getInt("fontSize"), "designer font size in browser config");
        assertEquals("1.3vh", jo.getJSONObject("appearance").getString("controlFontSize"), "viewport font in browser config");
        assertEquals(12, jo.getJSONObject("appearance").getInt("minFontSize"), "default min font");
        assertEquals(24, jo.getJSONObject("appearance").getInt("maxFontSize"), "default max font");
        assertEquals("0.75vw", jo.getJSONObject("appearance").getString("popupFontSize"), "popup browser font");
        assertEquals(12, jo.getJSONObject("appearance").getInt("popupMinFontSize"), "default popup minimum");
        assertEquals(24, jo.getJSONObject("appearance").getInt("popupMaxFontSize"), "default popup maximum");
        assertEquals("订单日期：", jo.getString("labelName"), "labelName");
        assertEquals("inside", jo.getString("labelPosition"), "labelPosition");
        assertEquals("2026-03-05", jo.getString("defaultStartDate"), "evaluated formula defaultStartDate");
        assertEquals("2026-03-25", jo.getString("defaultEndDate"), "evaluated formula defaultEndDate");
        assertEquals("2026-01-01", jo.getString("minDate"), "evaluated formula minDate");
        assertEquals("2026-12-31", jo.getString("maxDate"), "evaluated formula maxDate");
        assertEquals("dual", jo.getString("paramMode"), "paramMode");
        assertEquals("startDate", jo.getString("startParamName"), "startParamName");
        assertEquals("endDate", jo.getString("endParamName"), "endParamName");
        assertEquals(true, jo.getBoolean("autoQuery"), "autoQuery");
        assertEquals(true, jo.getBoolean("needSubmit"), "needSubmit");
        assertEquals("last7Days", jo.getString("defaultQuickRange"), "defaultQuickRange");
        assertTrue(jo.has("value") && jo.getString("value").contains(","), "JSON includes resolved default value");
        assertEquals(false, jo.getBoolean("showTime"), "showTime default false");
        assertTrue(jo.has("appearance"), "JSON contains appearance object");
        assertEquals("\u2192", jo.getJSONObject("appearance").getString("separatorText"), "default separatorText");
        assertEquals("#FFFFFF", jo.getJSONObject("appearance").getString("popupBgColor"), "default popupBgColor");
        assertEquals("default", jo.getJSONObject("appearance").getString("popupShadow"), "default popupShadow");
        assertEquals(112, jo.getJSONObject("appearance").getInt("popupPresetWidth"), "default popupPresetWidth");

        // Verify DataControl.getWidgetValue() & createValueResult() expose default values on initial server load
        AntDateRangeWidget fixedW = new AntDateRangeWidget();
        fixedW.setWidgetName("fixedRange");
        fixedW.setParamMode(AntDateRangeWidget.PARAM_MODE_DUAL);
        fixedW.setStartParamName("beginDate");
        fixedW.setEndParamName("finishDate");
        fixedW.setDefaultStartDate("2026-04-01");
        fixedW.setDefaultEndDate("2026-04-30");
        assertEquals("2026-04-01,2026-04-30", fixedW.getWidgetValue().getValue(), "getWidgetValue exposes fixed default");
        assertEquals("2026-04-01,2026-04-30", fixedW.getWidgetValue().executeResult(calc), "executeResult exposes fixed default");

        JSONObject vr = new JSONObject();
        fixedW.createValueResult(calc, vr);
        assertEquals("2026-04-01,2026-04-30", vr.getString("FIXEDRANGE"), "createValueResult sets widgetName key");
        assertEquals("2026-04-01", vr.getString("BEGINDATE"), "createValueResult sets startParamName key");
        assertEquals("2026-04-30", vr.getString("FINISHDATE"), "createValueResult sets endParamName key");

        // Verify dynamic defaultQuickRange resolves on Java server side too
        AntDateRangeWidget quickW = new AntDateRangeWidget();
        quickW.setWidgetName("quickRange");
        quickW.setDefaultQuickRange("thisMonth");
        String quickDef = quickW.getDataBindDefaultValue(null);
        assertTrue(quickDef.contains(",") && quickDef.length() == 21, "quickRange thisMonth resolves on server: " + quickDef);
        assertEquals(quickDef, quickW.getWidgetValue().getValue(), "getWidgetValue exposes dynamic quick range");

        // Verify formula default uses DataBinding bridge in getWidgetValue() so Form.dealWithPara evaluates with Calculator
        AntDateRangeWidget formulaW = new AntDateRangeWidget();
        formulaW.setWidgetName("formulaRange");
        formulaW.setDefaultStartDate(BaseFormula.createFormulaBuilder().build("=$pStart"));
        formulaW.setDefaultEndDate(BaseFormula.createFormulaBuilder().build("=$pEnd"));
        assertTrue(formulaW.getWidgetValue().getValue() instanceof com.fr.form.data.DataBinding,
                "formula default returns DataBinding bridge so Form.dealWithPara calls getDataBindDefaultValue(calc)");
        assertEquals("2026-03-05,2026-03-25", formulaW.getWidgetValue().executeResult(calc),
                "formula default executeResult evaluates via Calculator");

        // Verify allowedDates formula evaluation (FArray from dataset/parameter, range expansion, dependence, JSONArray)
        java.util.Calendar calAllowed = java.util.Calendar.getInstance();
        calAllowed.set(2026, java.util.Calendar.MAY, 15, 0, 0, 0);
        FArray<Object> fArrayParam = new FArray<>(new Object[]{"2026-05-01", "2026/05/03~2026/05/05", calAllowed.getTime(), 20260520});
        java.util.Map<String, Object> allowedParamMap = new java.util.HashMap<>();
        allowedParamMap.put("pAllowed", fArrayParam);
        allowedParamMap.put("pEmptyAllowed", new FArray<>(new Object[0]));
        calc.pushNameSpace(com.fr.base.ParameterMapNameSpace.create(allowedParamMap));

        AntDateRangeWidget allowedW = new AntDateRangeWidget();
        allowedW.setWidgetName("allowedRange");
        allowedW.setDefaultStartDate("2026-05-01");
        allowedW.setDefaultEndDate("2026-05-15");
        allowedW.setAllowedDates(BaseFormula.createFormulaBuilder().build("=$pAllowed"));

        String[] allowedDeps = allowedW.dependence(calc);
        assertTrue(Arrays.toString(allowedDeps).toLowerCase().contains("pallowed"),
                "allowedDates formula dependence includes pAllowed, got: " + Arrays.toString(allowedDeps));

        JSONObject allowedJo = allowedW.createJSONConfig(mockRepo, calc, new NodeVisitor());
        assertTrue(allowedJo.has("allowedDates"), "JSON contains allowedDates array when configured");
        JSONArray allowedArr = allowedJo.getJSONArray("allowedDates");
        assertEquals(6, allowedArr.length(), "expanded FArray allowedDates count");
        assertEquals("2026-05-01", allowedArr.getString(0), "allowedDates[0]");
        assertEquals("2026-05-03", allowedArr.getString(1), "allowedDates[1]");
        assertEquals("2026-05-04", allowedArr.getString(2), "allowedDates[2]");
        assertEquals("2026-05-05", allowedArr.getString(3), "allowedDates[3]");
        assertEquals("2026-05-15", allowedArr.getString(4), "allowedDates[4]");
        assertEquals("2026-05-20", allowedArr.getString(5), "allowedDates[5]");
        assertEquals("2026-05-01,2026-05-15", allowedJo.getString("value"), "default within allowedDates kept");

        // Default outside allowedDates must be rejected
        allowedW.setDefaultEndDate("2026-05-16");
        assertEquals("", allowedW.getDataBindDefaultValue(calc), "default outside allowedDates rejected");

        // Configured formula returning empty FArray must still emit empty allowedDates [] (all dates disabled)
        AntDateRangeWidget emptyAllowedW = new AntDateRangeWidget();
        emptyAllowedW.setWidgetName("emptyAllowed");
        emptyAllowedW.setAllowedDates(BaseFormula.createFormulaBuilder().build("=$pEmptyAllowed"));
        JSONObject emptyAllowedJo = emptyAllowedW.createJSONConfig(mockRepo, calc, new NodeVisitor());
        assertTrue(emptyAllowedJo.has("allowedDates"), "empty formula result still emits allowedDates key");
        assertEquals(0, emptyAllowedJo.getJSONArray("allowedDates").length(), "empty formula result emits []");

        // Unconfigured allowedDates must NOT emit allowedDates key
        assertTrue(!jo.has("allowedDates"), "unconfigured widget omits allowedDates key");

        String[] events = w.supportedEvents();
        assertTrue(Arrays.asList(events).contains("afterinit"), "contains afterinit");
        assertTrue(Arrays.asList(events).contains("selecting"), "contains selecting");
        assertTrue(Arrays.asList(events).contains("afteredit"), "contains afteredit");
        assertTrue(Arrays.asList(events).contains("change"), "contains change");
        assertTrue(Arrays.asList(events).contains("clear"), "contains clear");
        assertTrue(Arrays.asList(events).contains("open"), "contains open");
        assertTrue(Arrays.asList(events).contains("close"), "contains close");
    }

    private static void testUnifiedConfigAndDesignerPreview() throws Exception {
        AntDateRangeWidget w = new AntDateRangeWidget();
        AntDateRangeConfig cfg = w.getWidgetConfig();
        cfg.setLabelName("业务日期：");
        cfg.setLabelPosition(AntDateRangeWidget.LABEL_POSITION_INSIDE);
        cfg.setAllowBlank(false);
        cfg.setErrorMessage("日期必填");
        cfg.setShowTime(true);
        cfg.setTimeFormat("HH:mm");
        cfg.setSelectionMode(AntDateRangeWidget.SELECTION_MODE_SINGLE);
        cfg.setValueTypeMode(AntDateRangeWidget.VALUE_TYPE_TIME);
        cfg.setParamMode(AntDateRangeWidget.PARAM_MODE_SINGLE);
        cfg.setSeparator("~");
        cfg.setEnabledPresets("today,last7Days");
        cfg.setDefaultStartDate(BaseFormula.createFormulaBuilder().build("=TODAY()"));
        cfg.setAllowedDates(BaseFormula.createFormulaBuilder().build("=ARRAY(\"2026-01-01\",\"2026-01-05\")"));
        AntDateRangeAppearance app = cfg.getAppearanceConfig();
        app.setBorderColor("#1677FF");
        app.setSeparatorText("至");
        cfg.setAppearanceConfig(app);

        w.setWidgetConfig(cfg);
        assertEquals("业务日期：", w.getLabelName(), "unified config syncs labelName");
        assertEquals(AntDateRangeWidget.LABEL_POSITION_INSIDE, w.getLabelPosition(), "unified config syncs labelPosition");
        assertEquals(false, w.isAllowBlank(), "unified config syncs allowBlank");
        assertEquals("日期必填", w.getErrorMessage(), "unified config syncs errorMessage");
        assertEquals(AntDateRangeWidget.SELECTION_MODE_SINGLE, w.getSelectionMode(), "unified config syncs selectionMode");
        assertEquals(AntDateRangeWidget.VALUE_TYPE_TIME, w.getValueTypeMode(), "unified config syncs valueType");
        assertEquals("HH:mm", w.getEffectiveFormatText(), "effectiveFormatText in time mode uses timeFormat");
        assertEquals("HH:mm", w.getTimeFormat(), "unified config syncs timeFormat");
        assertEquals("single", w.getParamMode(), "unified config syncs paramMode");
        assertEquals("~", w.getSeparator(), "unified config syncs separator");
        assertEquals("today,last7Days", w.getEnabledPresets(), "unified config syncs enabledPresets");
        assertTrue(w.getDefaultStartDate() instanceof BaseFormula, "unified config syncs formula");
        assertTrue(w.getAllowedDates() instanceof BaseFormula, "unified config syncs allowedDates formula");
        assertEquals("至", w.getAppearanceConfig().getSeparatorText(), "unified config syncs appearance");

        // Regression test: XAntDateRangeWidget must mount its editor PreviewPanel so unselected canvas renders borders!
        XAntDateRangeWidget creator = new XAntDateRangeWidget(w, new java.awt.Dimension(320, 32));
        javax.swing.Icon treeIcon = XCreatorUtils.getCreatorIcon(creator);
        assertTrue(treeIcon != null && treeIcon.getIconWidth() == 16 && treeIcon.getIconHeight() == 16,
                "Designer component tree must load a 16x16 icon");
        assertEquals("/com/fr/web/images/form/resources/date_16.png", creator.getIconPath(),
                "Component tree must use the built-in calendar even when plugin resources are unavailable");
        creator.doLayout();
        assertTrue(creator.getComponentCount() >= 1, "Designer XCreator must mount PreviewPanel child component");
        assertTrue(creator.getComponent(0).getWidth() == 320 && creator.getComponent(0).getHeight() == 32,
                "PreviewPanel must fill Designer widget bounds");

        // Paint unselected creator into an offscreen image and verify pixels are actually drawn
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(320, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = img.createGraphics();
        creator.paint(g2);
        g2.dispose();
        int nonZeroPixels = 0;
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 320; x++) {
                if ((img.getRGB(x, y) >>> 24) > 0) {
                    nonZeroPixels++;
                }
            }
        }
        assertTrue(nonZeroPixels > 1000, "Unselected Designer widget must paint visible border and background, painted px=" + nonZeroPixels);

        // Verify FineReport PropertyDescriptor introspection finds selectionMode and widgetConfig cleanly
        CRPropertyDescriptor selDesc = new CRPropertyDescriptor("selectionMode", AntDateRangeWidget.class);
        assertEquals("getSelectionMode", selDesc.getReadMethod().getName(), "selectionMode read method");
        assertEquals("setSelectionMode", selDesc.getWriteMethod().getName(), "selectionMode write method");

        CRPropertyDescriptor labelPosDesc = new CRPropertyDescriptor("labelPosition", AntDateRangeWidget.class);
        assertEquals("getLabelPosition", labelPosDesc.getReadMethod().getName(), "labelPosition read method");
        assertEquals("setLabelPosition", labelPosDesc.getWriteMethod().getName(), "labelPosition write method");

        CRPropertyDescriptor presetDesc = new CRPropertyDescriptor("stylePreset", AntDateRangeWidget.class);
        assertEquals("getStylePreset", presetDesc.getReadMethod().getName(), "stylePreset read method");
        assertEquals("setStylePreset", presetDesc.getWriteMethod().getName(), "stylePreset write method");

        // Verify built-in theme-widget presets (quanfeng, quanfeng_gaoguan, zigongsi_1, feiyongguanli)
        AntDateRangeWidget presetW = new AntDateRangeWidget();
        presetW.setStylePreset(AntDateRangeAppearance.PRESET_QUANFENG);
        assertEquals("transparent", presetW.getAppearanceConfig().getBackgroundColor(), "quanfeng bg");
        assertEquals("#FFFFFF", presetW.getAppearanceConfig().getTextColor(), "quanfeng textColor");
        assertEquals(AntDateRangeAppearance.LEFT_ICON_CALENDAR, presetW.getAppearanceConfig().getLeftIconType(), "quanfeng leftIcon");
        assertEquals(AntDateRangeAppearance.ICON_DOWN, presetW.getAppearanceConfig().getRightIconType(), "quanfeng rightIcon");
        assertEquals("#2567E7", presetW.getAppearanceConfig().getPopupSelectedBgColor(), "quanfeng popup primary");

        presetW.setStylePreset(AntDateRangeAppearance.PRESET_QUANFENG_GAOGUAN);
        assertEquals("#081C42", presetW.getAppearanceConfig().getPopupTextColor(), "quanfeng_gaoguan popup text");

        presetW.setStylePreset(AntDateRangeAppearance.PRESET_ZIGONGSI);
        assertEquals("#E7EAF1", presetW.getAppearanceConfig().getBackgroundColor(), "zigongsi bg");
        assertEquals("#083880", presetW.getAppearanceConfig().getTextColor(), "zigongsi textColor");
        assertEquals(AntDateRangeAppearance.FONT_WEIGHT_BOLD, presetW.getAppearanceConfig().getFontWeight(), "zigongsi bold");
        assertEquals("#1360D5", presetW.getAppearanceConfig().getPopupSelectedBgColor(), "zigongsi popup primary");

        presetW.setStylePreset(AntDateRangeAppearance.PRESET_FEIYONGGUANLI);
        assertEquals("#FFFFFF", presetW.getAppearanceConfig().getBackgroundColor(), "feiyongguanli bg");
        assertEquals("#DFE1E6", presetW.getAppearanceConfig().getBorderColor(), "feiyongguanli border");
        assertEquals(10, presetW.getAppearanceConfig().getBorderRadius(), "feiyongguanli radius");
        assertEquals("#41444C", presetW.getAppearanceConfig().getTextColor(), "feiyongguanli textColor");
        assertEquals(AntDateRangeAppearance.FONT_WEIGHT_SEMIBOLD, presetW.getAppearanceConfig().getFontWeight(), "feiyongguanli semibold");
        assertEquals("#7484A3", presetW.getAppearanceConfig().getPopupSelectedBgColor(), "feiyongguanli popup primary");

        CRPropertyDescriptor unifiedDesc = new CRPropertyDescriptor("widgetConfig", AntDateRangeWidget.class);
        assertEquals("getWidgetConfig", unifiedDesc.getReadMethod().getName(), "widgetConfig read method");
        assertEquals("setWidgetConfig", unifiedDesc.getWriteMethod().getName(), "widgetConfig write method");

        // Verify CustomStylePresetStore save / reload / overwrite / apply / delete using an isolated temp file
        java.io.File tempPresetFile = java.io.File.createTempFile("ant-daterange-presets-", ".json");
        tempPresetFile.delete();
        String prevSysProp = System.getProperty(CustomStylePresetStore.SYS_PROP_FILE);
        System.setProperty(CustomStylePresetStore.SYS_PROP_FILE, tempPresetFile.getAbsolutePath());
        try {
            AntDateRangeAppearance customStyle = AntDateRangeAppearance.createPreset(AntDateRangeAppearance.PRESET_FEIYONGGUANLI);
            customStyle.setBorderColor("#2F54EB");
            customStyle.setPresetLabelPosition(AntDateRangeWidget.LABEL_POSITION_INSIDE);
            customStyle.setDateMargin("0 2px");
            customStyle.setLabelBold(true);
            customStyle.setPopupSelectedBgColor("#2F54EB");
            customStyle.setTextColor("#1D39C4");
            customStyle.setControlFontSize("2vh");
            customStyle.setFontSizeBounds(11, 19);
            customStyle.setPopupFontSizeText("2vw");
            customStyle.setPopupFontSizeBounds(14, 21);

            assertTrue(CustomStylePresetStore.savePreset("财务主题", customStyle), "save custom preset");
            assertTrue(CustomStylePresetStore.exists("财务主题"), "custom preset exists");
            assertEquals(1, CustomStylePresetStore.listNames().size(), "custom preset count");
            assertEquals("财务主题", CustomStylePresetStore.listNames().get(0), "custom preset name");

            // Apply saved custom preset to another widget via setStylePreset("user:财务主题")
            AntDateRangeWidget loadedW = new AntDateRangeWidget();
            loadedW.setStylePreset(AntDateRangeAppearance.toUserPresetKey("财务主题"));
            assertEquals("user:财务主题", loadedW.getStylePreset(), "applied custom preset key");
            assertEquals("inside", loadedW.getLabelPosition(), "custom preset label position");
            assertTrue(loadedW.getAppearanceConfig().isLabelBold(), "custom preset label bold");
            assertEquals("0 2px", loadedW.getAppearanceConfig().getDateMargin(), "custom preset date margin");
            assertEquals("#2F54EB", loadedW.getAppearanceConfig().getBorderColor(), "applied custom borderColor");
            assertEquals("#2F54EB", loadedW.getAppearanceConfig().getPopupSelectedBgColor(), "applied custom popupSelectedBgColor");
            assertEquals("#1D39C4", loadedW.getAppearanceConfig().getTextColor(), "applied custom textColor");
            assertEquals("2vh", loadedW.getAppearanceConfig().getControlFontSize(), "preset viewport font");
            assertEquals(19, loadedW.getAppearanceConfig().getPreviewFontSize(14), "preset upper bound");
            assertEquals("2vw", loadedW.getAppearanceConfig().getPopupFontSizeText(), "preset popup font");
            assertEquals(21, loadedW.getAppearanceConfig().getPopupFontSize(), "independent popup upper bound");
            loadedW.getAppearanceConfig().setPopupFontSizeText("12px");
            assertEquals(12, loadedW.getAppearanceConfig().getPopupFontSize(), "fixed popup size ignores bounds");
            loadedW.getAppearanceConfig().setControlFontSize("30px");
            assertEquals(30, loadedW.getAppearanceConfig().getPreviewFontSize(14), "px ignores bounds");
            loadedW.getAppearanceConfig().setControlFontSize("-1vw");
            assertEquals(14, loadedW.getAppearanceConfig().getPreviewFontSize(14), "invalid font uses native size");

            // Overwrite existing preset
            customStyle.setBorderRadius(14);
            assertTrue(CustomStylePresetStore.savePreset("财务主题", customStyle), "overwrite custom preset");
            assertEquals(14, CustomStylePresetStore.findPreset("财务主题").getBorderRadius(), "overwritten radius");

            // StylePresetEditor item builder loads built-in + user presets dynamically
            com.fr.design.designer.properties.items.Item[] editorItems =
                    com.fr.plugin.daterange.designer.editor.StylePresetEditor.buildItems(
                            AntDateRangeAppearance.toUserPresetKey("财务主题"));
            boolean foundUserItem = false;
            for (com.fr.design.designer.properties.items.Item it : editorItems) {
                if ("user:财务主题".equals(it.getValue())) {
                    foundUserItem = true;
                    break;
                }
            }
            assertTrue(foundUserItem, "StylePresetEditor.buildItems includes saved user preset");

            // Delete preset
            assertTrue(CustomStylePresetStore.deletePreset("财务主题"), "delete custom preset");
            assertTrue(!CustomStylePresetStore.exists("财务主题"), "deleted preset no longer exists");

            // Missing user preset on another machine must keep existing saved appearance intact
            loadedW.setStylePreset("user:不存在的预设");
            assertEquals("#2F54EB", loadedW.getAppearanceConfig().getBorderColor(), "missing preset keeps existing appearance");
        } finally {
            if (prevSysProp == null) {
                System.clearProperty(CustomStylePresetStore.SYS_PROP_FILE);
            } else {
                System.setProperty(CustomStylePresetStore.SYS_PROP_FILE, prevSysProp);
            }
            tempPresetFile.delete();
        }
    }

    // -------------------------------------------------------------------------
    // Display-year filtering / dynamic loading tests
    // -------------------------------------------------------------------------

    private static void testDisplayYearXmlConfigAndClone() throws Exception {
        AntDateRangeWidget def = new AntDateRangeWidget();
        def.setWidgetName("defaultDisplayYearFlag");
        assertEquals(false, def.isAllowedDatesFilterByDisplayYear(), "filter-by-year default false");

        AntDateRangeWidget defClone = (AntDateRangeWidget) def.clone();
        assertTrue(def.equals(defClone), "default display-year flag clone equals");
        defClone.setAllowedDatesFilterByDisplayYear(true);
        assertTrue(!def.equals(defClone), "display-year flag participates in equals");

        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("displayYearXml");
        w.setAllowedDatesFilterByDisplayYear(true);
        w.setDefaultStartDate("2025-06-01");
        w.setDefaultEndDate("2025-06-30");
        w.setAllowedDates("2025-06-01,2025-06-05");

        StringWriter sw = new StringWriter();
        XMLPrintWriter writer = XMLPrintWriter.create(sw);
        writer.startTAG("Widget");
        w.writeXML(writer);
        writer.end();
        writer.flush();

        AntDateRangeWidget restored = new AntDateRangeWidget();
        XMLableReader reader = XMLableReader.createXMLableReader(sw.toString());
        reader.readXMLObject(restored);
        reader.close();
        assertTrue(restored.isAllowedDatesFilterByDisplayYear(), "display-year flag true XML round-trip");

        StringWriter dsw = new StringWriter();
        XMLPrintWriter dwriter = XMLPrintWriter.create(dsw);
        dwriter.startTAG("Widget");
        def.writeXML(dwriter);
        dwriter.end();
        dwriter.flush();
        AntDateRangeWidget defRestored = new AntDateRangeWidget();
        XMLableReader dreader = XMLableReader.createXMLableReader(dsw.toString());
        dreader.readXMLObject(defRestored);
        dreader.close();
        assertEquals(false, defRestored.isAllowedDatesFilterByDisplayYear(), "display-year flag false XML round-trip");

        AntDateRangeConfig cfg = w.getWidgetConfig();
        assertTrue(cfg.isAllowedDatesFilterByDisplayYear(), "config.fromWidget copies display-year flag");
        AntDateRangeConfig cfgClone = cfg.clone();
        assertEquals(cfg, cfgClone, "config clone equals with display-year flag");
        cfgClone.setAllowedDatesFilterByDisplayYear(false);
        assertTrue(!cfg.equals(cfgClone), "config equals detects display-year flag change");
        cfg.setAllowedDatesFilterByDisplayYear(false);
        w.setWidgetConfig(cfg);
        assertEquals(false, w.isAllowedDatesFilterByDisplayYear(), "config.applyToWidget copies display-year flag");
    }

    private static void testDisplayYearFormulaEvaluationAndCleanup() {
        Calculator calc = Calculator.createCalculator();
        installTestFunctions(calc);

        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("displayYearEval");
        w.setAllowedDatesFilterByDisplayYear(true);
        w.setAllowedDates(BaseFormula.createFormulaBuilder().build(
                "=IF($displayYear==2025, ARRAY(\"2025-02-10\",\"2025-02-20\"), ARRAY(\"2026-05-01\"))"));

        int nsBefore = calc.getNameSpaceList().size();
        Set<String> y2025 = w.resolveAllowedDatesForYear(calc, 2025);
        assertEquals(2, y2025.size(), "2025 formula result count");
        assertTrue(y2025.contains("2025-02-10") && y2025.contains("2025-02-20"),
                "2025 formula returns 2025 dates, got: " + y2025);
        assertEquals(nsBefore, calc.getNameSpaceList().size(), "displayYear namespace cleaned after 2025 eval");

        Set<String> y2026 = w.resolveAllowedDatesForYear(calc, 2026);
        assertEquals(1, y2026.size(), "2026 formula result count");
        assertTrue(y2026.contains("2026-05-01"), "2026 formula returns 2026 date, got: " + y2026);
        assertEquals(nsBefore, calc.getNameSpaceList().size(), "displayYear namespace cleaned after 2026 eval");

        // The injected namespace must not leak into later evaluations without an explicit year.
        Set<String> noYear = w.resolveAllowedDatesForYear(calc, null);
        assertTrue(noYear == null || !noYear.contains("2025-02-10"),
                "displayYear namespace must not leak, got: " + noYear);
        assertEquals(nsBefore, calc.getNameSpaceList().size(), "namespace still clean after null-year eval");

        // Variable name lookup is case-insensitive in FineReport parameters.
        AntDateRangeWidget upper = new AntDateRangeWidget();
        upper.setWidgetName("displayYearUpper");
        upper.setAllowedDatesFilterByDisplayYear(true);
        upper.setAllowedDates(BaseFormula.createFormulaBuilder().build("=$DISPLAYYEAR + \"-03-15\""));
        Set<String> upperDates = upper.resolveAllowedDatesForYear(calc, 2025);
        assertEquals(1, upperDates.size(), "uppercase $DISPLAYYEAR resolves");
        assertTrue(upperDates.contains("2025-03-15"), "uppercase variable produces date, got: " + upperDates);
    }

    private static void testDisplayYearRangeClippingAndFiltering() {
        Calculator calc = Calculator.createCalculator();
        installTestFunctions(calc);

        AntDateRangeWidget rangeW = new AntDateRangeWidget();
        rangeW.setWidgetName("displayYearRange");
        rangeW.setAllowedDatesFilterByDisplayYear(true);
        rangeW.setAllowedDates("2024-12-30~2026-01-03");

        Set<String> clipped = rangeW.resolveAllowedDatesForYear(calc, 2025);
        assertEquals(365, clipped.size(), "cross-year literal range clipped to 2025 (365 days)");
        assertTrue(clipped.contains("2025-01-01") && clipped.contains("2025-12-31"),
                "clipped range covers full 2025");
        assertTrue(!clipped.contains("2024-12-31") && !clipped.contains("2026-01-01"),
                "clipped range excludes adjacent years");

        Set<String> all = rangeW.resolveAllowedDatesForYear(calc, null);
        assertEquals(370, all.size(), "unfiltered cross-year range expands all 370 days");

        AntDateRangeWidget formulaW = new AntDateRangeWidget();
        formulaW.setWidgetName("displayYearMultiFormula");
        formulaW.setAllowedDatesFilterByDisplayYear(true);
        formulaW.setAllowedDates(BaseFormula.createFormulaBuilder().build(
                "=ARRAY(\"2024-12-31\",\"2025-01-01\",\"2025-12-31\",\"2026-01-01\")"));
        Set<String> formula2025 = formulaW.resolveAllowedDatesForYear(calc, 2025);
        assertEquals(2, formula2025.size(), "multi-year formula filtered to 2025");
        assertTrue(formula2025.contains("2025-01-01") && formula2025.contains("2025-12-31"),
                "formula filtered dates are 2025 only, got: " + formula2025);
    }

    private static void testDisplayYearDependenceFiltering() {
        Calculator calc = Calculator.createCalculator();
        String formula = "=IF($displayYear==2025 && $pCompany==\"ACME\", ARRAY(\"2025-02-10\"), ARRAY(\"2026-05-01\"))";

        AntDateRangeWidget off = new AntDateRangeWidget();
        off.setWidgetName("dependOff");
        off.setAllowedDatesFilterByDisplayYear(false);
        off.setAllowedDates(BaseFormula.createFormulaBuilder().build(formula));
        String offDeps = Arrays.toString(off.dependence(calc)).toLowerCase();
        assertTrue(offDeps.contains("displayyear"),
                "filter disabled keeps displayYear dependency, got: " + offDeps);
        assertTrue(offDeps.contains("pcompany"),
                "filter disabled keeps pCompany dependency, got: " + offDeps);

        AntDateRangeWidget on = new AntDateRangeWidget();
        on.setWidgetName("dependOn");
        on.setAllowedDatesFilterByDisplayYear(true);
        on.setAllowedDates(BaseFormula.createFormulaBuilder().build(formula));
        String onDeps = Arrays.toString(on.dependence(calc)).toLowerCase();
        assertTrue(onDeps.contains("pcompany"),
                "filter enabled keeps real $pCompany dependency, got: " + onDeps);
        assertTrue(!onDeps.contains("displayyear"),
                "filter enabled strips $displayYear dependency, got: " + onDeps);
    }

    private static void testDisplayYearCreateJSONConfig() throws Exception {
        Calculator calc = Calculator.createCalculator();
        installTestFunctions(calc);
        Repository repo = createMockRepository();

        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("displayYearConfig");
        w.setAllowedDatesFilterByDisplayYear(true);
        w.setDefaultStartDate("2025-06-01");
        w.setDefaultEndDate("2025-06-30");
        w.setAllowedDates(BaseFormula.createFormulaBuilder().build(
                "=IF($displayYear==2025, ARRAY(\"2024-12-31\",\"2025-02-10\",\"2025-02-20\"), ARRAY(\"1999-01-01\"))"));

        JSONObject jo = w.createJSONConfig(repo, calc, new NodeVisitor());
        assertTrue(jo.has("allowedDatesFilterByDisplayYear"), "JSON always outputs filter flag");
        assertTrue(jo.getBoolean("allowedDatesFilterByDisplayYear"), "JSON filter flag true");
        JSONArray loadedYears = jo.getJSONArray("allowedDatesLoadedYears");
        assertTrue(loadedYears != null && loadedYears.length() == 1, "initial loaded years should contain one year");
        assertEquals(Integer.valueOf(2025), loadedYears.getNumberOfInteger(0), "initial loaded year 2025");
        JSONArray allowed = jo.getJSONArray("allowedDates");
        assertEquals(2, allowed.length(), "JSON allowedDates filtered to initial year only");
        assertEquals("2025-02-10", allowed.getString(0), "allowedDates[0]");
        assertEquals("2025-02-20", allowed.getString(1), "allowedDates[1]");

        // December start triggers loading of both the start year and the adjacent January year.
        AntDateRangeWidget cross = new AntDateRangeWidget();
        cross.setWidgetName("displayYearCross");
        cross.setAllowedDatesFilterByDisplayYear(true);
        cross.setDefaultStartDate("2025-12-15");
        cross.setDefaultEndDate("2026-01-20");
        cross.setAllowedDates("2024-03-03,2025-12-25,2026-01-05");
        JSONObject crossJo = cross.createJSONConfig(repo, calc, new NodeVisitor());
        JSONArray crossYears = crossJo.getJSONArray("allowedDatesLoadedYears");
        assertEquals(2, crossYears.length(), "cross-year initial loaded years count");
        assertEquals(Integer.valueOf(2025), crossYears.getNumberOfInteger(0), "cross-year loaded 2025");
        assertEquals(Integer.valueOf(2026), crossYears.getNumberOfInteger(1), "cross-year loaded 2026");
        JSONArray crossAllowed = crossJo.getJSONArray("allowedDates");
        assertEquals(2, crossAllowed.length(), "cross-year allowedDates excludes 2024");
        assertEquals("2025-12-25", crossAllowed.getString(0), "cross-year allowed[0]");
        assertEquals("2026-01-05", crossAllowed.getString(1), "cross-year allowed[1]");

        // Legacy/default off: full list is emitted and no loadedYears array.
        AntDateRangeWidget legacy = new AntDateRangeWidget();
        legacy.setWidgetName("displayYearLegacy");
        legacy.setAllowedDates("2024-03-03,2025-01-01");
        JSONObject legacyJo = legacy.createJSONConfig(repo, calc, new NodeVisitor());
        assertEquals(false, legacyJo.getBoolean("allowedDatesFilterByDisplayYear"), "legacy filter flag false");
        assertTrue(!legacyJo.has("allowedDatesLoadedYears"), "legacy does not emit loadedYears");
        assertEquals(2, legacyJo.getJSONArray("allowedDates").length(), "legacy keeps full allowedDates");
    }

    private static void testDisplayYearCreateJSONData() throws Exception {
        Calculator calc = Calculator.createCalculator();
        installTestFunctions(calc);

        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("displayYearCallback");
        w.setAllowedDatesFilterByDisplayYear(true);
        w.setDefaultStartDate("2025-06-01");
        w.setDefaultEndDate("2025-06-30");
        w.setAllowedDates(BaseFormula.createFormulaBuilder().build(
                "=IF($displayYear==2025 && $pCompany==\"ACME\" && $pSession==\"S\", ARRAY(\"2025-01-02\",\"2025-01-03\"), ARRAY(\"2026-05-01\"))"));

        Map<String, Object> sessionMap = new HashMap<>();
        sessionMap.put("pSession", "S");
        sessionMap.put("pCompany", "SESSION_OTHER");
        SessionProvider session = createMockSession(sessionMap);

        Map<String, String> params2025 = new HashMap<>();
        params2025.put("displayYear", "2025");
        params2025.put("__parameters__", "{\"pCompany\":\"ACME\"}");
        int nsBefore = calc.getNameSpaceList().size();
        JSONArray res2025 = w.createJSONData(session, calc, createMockRequest(params2025));
        assertEquals(2, res2025.length(), "displayYear=2025 callback length");
        assertEquals("2025-01-02", res2025.getString(0), "callback 2025 date[0]");
        assertEquals("2025-01-03", res2025.getString(1), "callback 2025 date[1]");
        assertEquals(nsBefore, calc.getNameSpaceList().size(), "callback namespaces cleaned after 2025");

        Map<String, String> paramsMulti = new HashMap<>();
        paramsMulti.put("displayYears", "2025,2026,2025");
        paramsMulti.put("__parameters__", "{\"pCompany\":\"ACME\"}");
        JSONArray resMulti = w.createJSONData(session, calc, createMockRequest(paramsMulti));
        assertEquals(3, resMulti.length(), "displayYears=2025,2026 merged result length");
        assertEquals("2025-01-02", resMulti.getString(0), "merged[0]");
        assertEquals("2025-01-03", resMulti.getString(1), "merged[1]");
        assertEquals("2026-05-01", resMulti.getString(2), "merged[2]");
        assertEquals(nsBefore, calc.getNameSpaceList().size(), "callback namespaces cleaned after multi-year");

        // TemplateSessionIDInfo overload works independently (null session -> request params only).
        AntDateRangeWidget w2 = new AntDateRangeWidget();
        w2.setWidgetName("displayYearTemplateCallback");
        w2.setAllowedDatesFilterByDisplayYear(true);
        w2.setAllowedDates(BaseFormula.createFormulaBuilder().build(
                "=IF($displayYear==2026, ARRAY(\"2026-08-08\"), ARRAY(\"2025-08-08\"))"));
        Map<String, String> paramsTemplate = new HashMap<>();
        paramsTemplate.put("displayYear", "2026");
        JSONArray resTemplate = w2.createJSONData((TemplateSessionIDInfo) null, calc, createMockRequest(paramsTemplate));
        assertEquals(1, resTemplate.length(), "TemplateSessionIDInfo callback length");
        assertEquals("2026-08-08", resTemplate.getString(0), "TemplateSessionIDInfo callback date");
        assertEquals(nsBefore, calc.getNameSpaceList().size(), "callback namespaces cleaned after template overload");

        // Invalid/missing year tokens fall back to current initial-year resolution without crashing.
        AntDateRangeWidget w3 = new AntDateRangeWidget();
        w3.setWidgetName("displayYearFallback");
        w3.setAllowedDatesFilterByDisplayYear(true);
        w3.setDefaultStartDate("2025-06-01");
        w3.setDefaultEndDate("2025-06-30");
        w3.setAllowedDates("2025-04-04,2026-04-04");
        JSONArray resFallback = w3.createJSONData(session, calc, createMockRequest(new HashMap<String, String>()));
        assertEquals(1, resFallback.length(), "missing year targets resolve initial year");
        assertEquals("2025-04-04", resFallback.getString(0), "fallback date belongs to initial year");
    }

    private static void installTestFunctions(Calculator calc) {
        calc.pushNameSpace(new AbstractNameSpace() {
            @Override
            public Function getMethod(Object name, final CalculatorProvider provider) {
                final String fnName = String.valueOf(name);
                if (!"IF".equalsIgnoreCase(fnName) && !"ARRAY".equalsIgnoreCase(fnName)) {
                    return null;
                }
                return (Function) Proxy.newProxyInstance(
                        Function.class.getClassLoader(),
                        new Class<?>[]{Function.class},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                                String methodName = method.getName();
                                if ("evalExpression".equals(methodName)) {
                                    Node[] nodes = (Node[]) args[0];
                                    if ("ARRAY".equalsIgnoreCase(fnName)) {
                                        Object[] values = new Object[nodes.length];
                                        for (int i = 0; i < nodes.length; i++) {
                                            values[i] = nodes[i].eval(provider);
                                        }
                                        return new FArray(values);
                                    }
                                    Object cond = nodes[0].eval(provider);
                                    boolean truth;
                                    if (cond instanceof Boolean) {
                                        truth = ((Boolean) cond).booleanValue();
                                    } else if (cond instanceof Number) {
                                        truth = ((Number) cond).doubleValue() != 0;
                                    } else {
                                        truth = Boolean.parseBoolean(String.valueOf(cond));
                                    }
                                    return (truth ? nodes[1] : nodes[2]).eval(provider);
                                }
                                if ("getCN".equals(methodName) || "getEN".equals(methodName)) {
                                    return fnName;
                                }
                                if ("toString".equals(methodName)) {
                                    return fnName;
                                }
                                return null;
                            }
                        });
            }
        });
    }

    private static Repository createMockRepository() {
        return (Repository) Proxy.newProxyInstance(
                Repository.class.getClassLoader(),
                new Class<?>[]{Repository.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        Class<?> ret = method.getReturnType();
                        if (ret == boolean.class) return false;
                        if (ret == int.class) return 0;
                        if (ret == long.class) return 0L;
                        if (ret == String.class) return "";
                        if (ret == Browser.class || ret == BrowserProvider.class) return new Browser();
                        if (ret == Device.class) return Device.PC;
                        return null;
                    }
                }
        );
    }

    private static HttpServletRequest createMockRequest(final Map<String, String> params) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("getParameter".equals(name) && args != null && args.length > 0) {
                            return params == null ? null : params.get(String.valueOf(args[0]));
                        }
                        if ("getParameterMap".equals(name)) {
                            Map<String, String[]> map = new HashMap<>();
                            if (params != null) {
                                for (Map.Entry<String, String> entry : params.entrySet()) {
                                    map.put(entry.getKey(), new String[]{entry.getValue()});
                                }
                            }
                            return map;
                        }
                        Class<?> ret = method.getReturnType();
                        if (ret == boolean.class) return false;
                        if (ret == int.class) return 0;
                        if (ret == long.class) return 0L;
                        return null;
                    }
                }
        );
    }

    private static SessionProvider createMockSession(final Map<String, Object> originalParams) {
        return (SessionProvider) Proxy.newProxyInstance(
                SessionProvider.class.getClassLoader(),
                new Class<?>[]{SessionProvider.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("getOriginalParameterMap".equals(name)) {
                            return originalParams;
                        }
                        if ("getParameterMap".equals(name)) {
                            return originalParams;
                        }
                        if ("getParameterValue".equals(name) && args != null && args.length > 0 && originalParams != null) {
                            return originalParams.get(String.valueOf(args[0]));
                        }
                        Class<?> ret = method.getReturnType();
                        if (ret == boolean.class) return false;
                        if (ret == int.class) return 0;
                        if (ret == long.class) return 0L;
                        return null;
                    }
                }
        );
    }

    private static class FixedFirstDayWidget extends AntDateRangeWidget {
        private final DayOfWeek preference;

        FixedFirstDayWidget(DayOfWeek preference) {
            this.preference = preference;
        }

        @Override
        protected DayOfWeek readServerFirstDayOfWeekPreference() {
            return preference;
        }
    }

    private static void testFirstDayOfWeekConfigAndQuickRange() throws Exception {
        Calculator calc = Calculator.createCalculator();
        Repository repo = createMockRepository();

        FixedFirstDayWidget sunday = new FixedFirstDayWidget(DayOfWeek.SUNDAY);
        sunday.setWidgetName("firstDaySunday");
        JSONObject sunJo = sunday.createJSONConfig(repo, calc, new NodeVisitor());
        assertEquals(0, sunJo.getInt("firstDayOfWeek"), "SUNDAY preference maps to 0");

        FixedFirstDayWidget monday = new FixedFirstDayWidget(DayOfWeek.MONDAY);
        monday.setWidgetName("firstDayMonday");
        JSONObject monJo = monday.createJSONConfig(repo, calc, new NodeVisitor());
        assertEquals(1, monJo.getInt("firstDayOfWeek"), "MONDAY preference maps to 1");

        FixedFirstDayWidget tuesday = new FixedFirstDayWidget(DayOfWeek.TUESDAY);
        tuesday.setWidgetName("firstDayTuesday");
        JSONObject tueJo = tuesday.createJSONConfig(repo, calc, new NodeVisitor());
        assertEquals(1, tueJo.getInt("firstDayOfWeek"), "unsupported preference falls back to 1");

        FixedFirstDayWidget missing = new FixedFirstDayWidget(null);
        missing.setWidgetName("firstDayMissing");
        JSONObject missingJo = missing.createJSONConfig(repo, calc, new NodeVisitor());
        assertEquals(1, missingJo.getInt("firstDayOfWeek"), "null preference falls back to 1");

        // Outside a started FineReport configuration container the runtime lookup fails fast and falls back to 1.
        AntDateRangeWidget fallback = new AntDateRangeWidget();
        fallback.setWidgetName("firstDayRuntimeFallback");
        JSONObject fallbackJo = fallback.createJSONConfig(repo, calc, new NodeVisitor());
        assertEquals(1, fallbackJo.getInt("firstDayOfWeek"), "unavailable server preference falls back to 1");

        assertQuickWeekRange(sunday, "thisWeek", java.util.Calendar.SUNDAY, java.util.Calendar.SATURDAY);
        assertQuickWeekRange(monday, "thisWeek", java.util.Calendar.MONDAY, java.util.Calendar.SUNDAY);
        assertQuickWeekRange(sunday, "lastWeek", java.util.Calendar.SUNDAY, java.util.Calendar.SATURDAY);
        assertQuickWeekRange(monday, "lastWeek", java.util.Calendar.MONDAY, java.util.Calendar.SUNDAY);
    }

    private static void assertQuickWeekRange(
            AntDateRangeWidget widget,
            String quickRangeKey,
            int expectedStartDow,
            int expectedEndDow
    ) throws Exception {
        widget.setDefaultQuickRange(quickRangeKey);
        String[] pair = widget.resolveEffectiveDefaultPair(null);
        assertTrue(pair != null && pair.length == 2, quickRangeKey + " should resolve to a pair");
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        java.util.Calendar start = java.util.Calendar.getInstance();
        start.setTime(sdf.parse(pair[0]));
        java.util.Calendar end = java.util.Calendar.getInstance();
        end.setTime(sdf.parse(pair[1]));
        assertEquals(expectedStartDow, start.get(java.util.Calendar.DAY_OF_WEEK),
                quickRangeKey + " start day-of-week");
        assertEquals(expectedEndDow, end.get(java.util.Calendar.DAY_OF_WEEK),
                quickRangeKey + " end day-of-week");
        long daySpan = (end.getTimeInMillis() - start.getTimeInMillis()) / (24L * 60L * 60L * 1000L);
        assertEquals(6L, daySpan, quickRangeKey + " spans 6 days");
    }

    private static void testAvailableDisabledDateAppearanceConfig() throws Exception {
        AntDateRangeAppearance defaults = new AntDateRangeAppearance();
        assertEquals("", defaults.getPopupAvailableTextColor(), "default availableTextColor empty");
        assertEquals("transparent", defaults.getPopupAvailableBgColor(), "default availableBgColor transparent");
        assertEquals("", defaults.getPopupDisabledTextColor(), "default disabledTextColor empty");
        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_AUTO, defaults.getPopupAvailableBold(),
                "default availableBold auto");

        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_ON,
                AntDateRangeAppearance.createPreset(AntDateRangeAppearance.PRESET_QUANFENG_GAOGUAN)
                        .getPopupAvailableBold(),
                "quanfeng_gaoguan keeps availableBold on");
        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_AUTO,
                AntDateRangeAppearance.createPreset(AntDateRangeAppearance.PRESET_QUANFENG)
                        .getPopupAvailableBold(),
                "quanfeng preset keeps availableBold auto");

        AntDateRangeAppearance app = new AntDateRangeAppearance();
        app.setPopupAvailableTextColor(" #0F5132 ");
        app.setPopupAvailableBgColor(" #E8F5E9 ");
        app.setPopupDisabledTextColor(" #B42318 ");
        app.setPopupAvailableBold(" ON ");
        assertEquals("#0F5132", app.getPopupAvailableTextColor(), "availableTextColor trimmed");
        assertEquals("#E8F5E9", app.getPopupAvailableBgColor(), "availableBgColor trimmed");
        assertEquals("#B42318", app.getPopupDisabledTextColor(), "disabledTextColor trimmed");
        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_ON, app.getPopupAvailableBold(), "availableBold normalized on");

        JSONObject json = app.toJSON();
        assertEquals("#0F5132", json.getString("popupAvailableTextColor"), "toJSON availableTextColor");
        assertEquals("#E8F5E9", json.getString("popupAvailableBgColor"), "toJSON availableBgColor");
        assertEquals("#B42318", json.getString("popupDisabledTextColor"), "toJSON disabledTextColor");
        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_ON, json.getString("popupAvailableBold"),
                "toJSON availableBold");
        AntDateRangeAppearance fromJson = AntDateRangeAppearance.fromJSON(json);
        assertTrue(app.equals(fromJson), "fromJSON round-trip equals");

        AntDateRangeAppearance cloned = app.clone();
        assertTrue(app.equals(cloned), "clone equals with new date-state fields");
        cloned.setPopupAvailableBold(AntDateRangeAppearance.AVAILABLE_BOLD_OFF);
        assertTrue(!app.equals(cloned), "equals detects availableBold change");

        app.setPopupAvailableBold("invalid-mode");
        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_AUTO, app.getPopupAvailableBold(),
                "invalid availableBold falls back to auto");
        app.setPopupAvailableBold(AntDateRangeAppearance.AVAILABLE_BOLD_ON);

        AntDateRangeAppearance blank = new AntDateRangeAppearance();
        blank.setPopupAvailableTextColor("   ");
        blank.setPopupAvailableBgColor(null);
        blank.setPopupDisabledTextColor("  ");
        assertEquals("", blank.getPopupAvailableTextColor(), "blank availableTextColor normalizes empty");
        assertEquals("transparent", blank.getPopupAvailableBgColor(), "blank availableBgColor normalizes transparent");
        assertEquals("", blank.getPopupDisabledTextColor(), "blank disabledTextColor normalizes empty");

        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetName("dateStateAppearance");
        w.setAppearanceConfig(app);
        StringWriter sw = new StringWriter();
        XMLPrintWriter writer = XMLPrintWriter.create(sw);
        writer.startTAG("Widget");
        w.writeXML(writer);
        writer.end();
        writer.flush();
        String xml = sw.toString();

        AntDateRangeWidget restored = new AntDateRangeWidget();
        XMLableReader reader = XMLableReader.createXMLableReader(xml);
        reader.readXMLObject(restored);
        reader.close();
        assertEquals("#0F5132", restored.getAppearanceConfig().getPopupAvailableTextColor(),
                "availableTextColor XML round-trip");
        assertEquals("#E8F5E9", restored.getAppearanceConfig().getPopupAvailableBgColor(),
                "availableBgColor XML round-trip");
        assertEquals("#B42318", restored.getAppearanceConfig().getPopupDisabledTextColor(),
                "disabledTextColor XML round-trip");
        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_ON,
                restored.getAppearanceConfig().getPopupAvailableBold(), "availableBold XML round-trip");

        // Legacy XML without these attributes must restore compatible defaults.
        String legacyXml = xml
                .replaceAll("\\s+popupAvailableTextColor=\"[^\"]*\"", "")
                .replaceAll("\\s+popupAvailableBgColor=\"[^\"]*\"", "")
                .replaceAll("\\s+popupDisabledTextColor=\"[^\"]*\"", "")
                .replaceAll("\\s+popupAvailableBold=\"[^\"]*\"", "");
        AntDateRangeWidget legacy = new AntDateRangeWidget();
        XMLableReader legacyReader = XMLableReader.createXMLableReader(legacyXml);
        legacyReader.readXMLObject(legacy);
        legacyReader.close();
        assertEquals("", legacy.getAppearanceConfig().getPopupAvailableTextColor(),
                "legacy XML availableTextColor default");
        assertEquals("transparent", legacy.getAppearanceConfig().getPopupAvailableBgColor(),
                "legacy XML availableBgColor default");
        assertEquals("", legacy.getAppearanceConfig().getPopupDisabledTextColor(),
                "legacy XML disabledTextColor default");
        assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_AUTO,
                legacy.getAppearanceConfig().getPopupAvailableBold(), "legacy XML availableBold default");

        java.io.File tempPresetFile = java.io.File.createTempFile("ant-daterange-date-state-", ".json");
        tempPresetFile.delete();
        String prevSysProp = System.getProperty(CustomStylePresetStore.SYS_PROP_FILE);
        System.setProperty(CustomStylePresetStore.SYS_PROP_FILE, tempPresetFile.getAbsolutePath());
        try {
            AntDateRangeAppearance custom = app.clone();
            custom.setStylePreset(AntDateRangeAppearance.PRESET_CUSTOM);
            assertTrue(CustomStylePresetStore.savePreset("可选日期主题", custom), "save custom date-state preset");
            AntDateRangeAppearance loaded = CustomStylePresetStore.findPreset("可选日期主题");
            assertTrue(loaded != null, "custom date-state preset found");
            assertEquals("#0F5132", loaded.getPopupAvailableTextColor(), "custom preset availableTextColor");
            assertEquals("#E8F5E9", loaded.getPopupAvailableBgColor(), "custom preset availableBgColor");
            assertEquals("#B42318", loaded.getPopupDisabledTextColor(), "custom preset disabledTextColor");
            assertEquals(AntDateRangeAppearance.AVAILABLE_BOLD_ON, loaded.getPopupAvailableBold(),
                    "custom preset availableBold");
            AntDateRangeAppearance byKey = AntDateRangeAppearance.createPreset(
                    AntDateRangeAppearance.toUserPresetKey("可选日期主题"));
            assertEquals("#0F5132", byKey.getPopupAvailableTextColor(), "createPreset loads custom state colors");
            assertTrue(CustomStylePresetStore.deletePreset("可选日期主题"), "delete custom date-state preset");
        } finally {
            if (prevSysProp == null) {
                System.clearProperty(CustomStylePresetStore.SYS_PROP_FILE);
            } else {
                System.setProperty(CustomStylePresetStore.SYS_PROP_FILE, prevSysProp);
            }
            tempPresetFile.delete();
        }
    }

    private static void testSingleModeDialogVisibilityAndConfigPreservation() throws Exception {
        Method addMainTabs = WidgetConfigEditor.class.getDeclaredMethod(
                "addMainTabs",
                javax.swing.JTabbedPane.class,
                javax.swing.JPanel.class,
                javax.swing.JPanel.class,
                javax.swing.JPanel.class,
                javax.swing.JPanel.class,
                javax.swing.JPanel.class,
                javax.swing.JPanel.class,
                boolean.class
        );
        addMainTabs.setAccessible(true);

        javax.swing.JTabbedPane rangeTabs = new javax.swing.JTabbedPane();
        javax.swing.JPanel presetBar = new javax.swing.JPanel();
        addMainTabs.invoke(null, rangeTabs,
                new javax.swing.JPanel(), new javax.swing.JPanel(),
                new javax.swing.JPanel(), new javax.swing.JPanel(), new javax.swing.JPanel(), presetBar, false);
        assertEquals(5, rangeTabs.getTabCount(), "range dialog has 5 tabs");
        assertEquals("控件样式", rangeTabs.getTitleAt(3), "control styles");
        assertEquals("控件面板样式", rangeTabs.getTitleAt(4), "popup styles");
        assertEquals("快捷日期", rangeTabs.getTitleAt(2), "range dialog includes quick-preset tab");

        assertTrue(presetBar.getParent() == rangeTabs.getComponentAt(3), "preset bar starts on the control tab");
        rangeTabs.setSelectedIndex(4);
        assertTrue(presetBar.getParent() == rangeTabs.getComponentAt(4), "popup shares preset bar");
        rangeTabs.setSelectedIndex(3);
        assertTrue(presetBar.getParent() == rangeTabs.getComponentAt(3), "control tab regains preset bar");

        javax.swing.JTabbedPane singleTabs = new javax.swing.JTabbedPane();
        addMainTabs.invoke(null, singleTabs,
                new javax.swing.JPanel(), new javax.swing.JPanel(),
                new javax.swing.JPanel(), new javax.swing.JPanel(), new javax.swing.JPanel(), new javax.swing.JPanel(), true);
        assertEquals(4, singleTabs.getTabCount(), "single dialog has 4 tabs");
        for (int i = 0; i < singleTabs.getTabCount(); i++) {
            assertTrue(!"快捷日期".equals(singleTabs.getTitleAt(i)),
                    "single dialog must not include quick-preset tab");
        }

        AntDateRangeConfig draft = new AntDateRangeConfig();
        draft.setSelectionMode(AntDateRangeWidget.SELECTION_MODE_RANGE);
        draft.setStartPlaceholder("选择开始");
        draft.setEndPlaceholder("选择结束");
        draft.setDefaultStartDate("2026-01-01");
        draft.setDefaultEndDate("2026-01-31");
        draft.setDefaultQuickRange("last7Days");
        draft.setParamMode(AntDateRangeWidget.PARAM_MODE_SINGLE);
        draft.setStartParamName("beginParam");
        draft.setEndParamName("finishParam");
        draft.setSeparator("~");
        draft.setEnablePresets(false);
        draft.setEnabledPresets("today,lastWeek");
        draft.setAutoQuery(true);

        AntDateRangeAppearance draftApp = new AntDateRangeAppearance();
        draftApp.setSeparatorText("至");
        draftApp.setSeparatorColor("#123456");
        draftApp.setPopupInRangeBgColor("#E6F4FF");
        draftApp.setPopupPresetBgColor("#101010");
        draftApp.setPopupPresetTextColor("#202020");
        draftApp.setPopupPresetActiveBgColor("#303030");
        draftApp.setPopupPresetActiveTextColor("#404040");
        draftApp.setPopupPresetWidth(144);
        draftApp.setSeparatorGap("0.5");
        draftApp.setPopupPresetGap("0.75");
        draftApp.setPopupPresetFontSize("17px");
        draftApp.setPopupPresetBold(true);
        draft.setAppearanceConfig(draftApp);

        AntDateRangeWidget w = new AntDateRangeWidget();
        w.setWidgetConfig(draft);
        assertEquals(AntDateRangeWidget.SELECTION_MODE_RANGE, w.getSelectionMode(),
                "range config applies range mode");
        w.setSelectionMode(AntDateRangeWidget.SELECTION_MODE_SINGLE);
        AntDateRangeConfig singleDraft = w.getWidgetConfig();
        assertEquals(AntDateRangeWidget.SELECTION_MODE_SINGLE, singleDraft.getSelectionMode(),
                "switching right-side selection mode updates config snapshot");
        assertTrue(singleDraft.toString().startsWith("单选 |"), "summary shows single mode");
        assertTrue(draft.toString().startsWith("范围 |"), "summary shows range mode");

        Method preserveConfig = WidgetConfigEditor.class.getDeclaredMethod(
                "preserveSingleModeConfigValues",
                AntDateRangeConfig.class,
                AntDateRangeConfig.class
        );
        preserveConfig.setAccessible(true);
        Method preserveAppearance = WidgetConfigEditor.class.getDeclaredMethod(
                "preserveSingleModeAppearanceValues",
                AntDateRangeAppearance.class,
                AntDateRangeAppearance.class
        );
        preserveAppearance.setAccessible(true);

        AntDateRangeConfig next = new AntDateRangeConfig();
        next.setSelectionMode(AntDateRangeWidget.SELECTION_MODE_SINGLE);
        next.setStartPlaceholder("选择日期");
        next.setDefaultStartDate("2026-05-05");
        next.setAutoQuery(false);
        next.setEndPlaceholder("WRONG_END_PLACEHOLDER");
        next.setDefaultEndDate("2099-12-31");
        next.setDefaultQuickRange("today");
        next.setParamMode(AntDateRangeWidget.PARAM_MODE_DUAL);
        next.setStartParamName("wrongStart");
        next.setEndParamName("wrongEnd");
        next.setSeparator(",");
        next.setEnablePresets(true);
        next.setEnabledPresets("thisYear");

        AntDateRangeAppearance nextApp = new AntDateRangeAppearance();
        nextApp.setSeparatorText("->");
        nextApp.setSeparatorColor("#000000");
        nextApp.setPopupInRangeBgColor("#000000");
        nextApp.setPopupPresetBgColor("#000000");
        nextApp.setPopupPresetTextColor("#000000");
        nextApp.setPopupPresetActiveBgColor("#000000");
        nextApp.setPopupPresetActiveTextColor("#000000");
        nextApp.setPopupPresetWidth(80);

        preserveConfig.invoke(null, next, singleDraft);
        preserveAppearance.invoke(null, nextApp, singleDraft.getAppearanceConfig());
        next.setAppearanceConfig(nextApp);

        w.setWidgetConfig(next);
        AntDateRangeConfig after = w.getWidgetConfig();
        assertEquals(AntDateRangeWidget.SELECTION_MODE_SINGLE, after.getSelectionMode(),
                "saved config keeps single mode");
        assertEquals("选择日期", after.getStartPlaceholder(), "visible single placeholder saved");
        assertEquals("选择结束", after.getEndPlaceholder(), "hidden endPlaceholder preserved");
        assertEquals("2026-05-05", w.getDefaultStartDateRaw(), "visible single default saved");
        assertEquals("2026-01-31", w.getDefaultEndDateRaw(), "hidden defaultEndDate preserved");
        assertEquals("last7Days", after.getDefaultQuickRange(), "hidden defaultQuickRange preserved");
        assertEquals(AntDateRangeWidget.PARAM_MODE_SINGLE, after.getParamMode(), "hidden paramMode preserved");
        assertEquals("beginParam", after.getStartParamName(), "hidden startParamName preserved");
        assertEquals("finishParam", after.getEndParamName(), "hidden endParamName preserved");
        assertEquals("~", after.getSeparator(), "hidden separator preserved");
        assertEquals(false, after.isEnablePresets(), "hidden enablePresets preserved");
        assertEquals("today,lastWeek", after.getEnabledPresets(), "hidden enabledPresets preserved");
        assertEquals(false, after.isAutoQuery(), "visible autoQuery saved");

        AntDateRangeAppearance afterApp = after.getAppearanceConfig();
        assertEquals("至", afterApp.getSeparatorText(), "hidden separatorText preserved");
        assertEquals("#123456", afterApp.getSeparatorColor(), "hidden separatorColor preserved");
        assertEquals("#E6F4FF", afterApp.getPopupInRangeBgColor(), "hidden popupInRangeBgColor preserved");
        assertEquals("#101010", afterApp.getPopupPresetBgColor(), "hidden popupPresetBgColor preserved");
        assertEquals("#202020", afterApp.getPopupPresetTextColor(), "hidden popupPresetTextColor preserved");
        assertEquals("#303030", afterApp.getPopupPresetActiveBgColor(), "hidden popupPresetActiveBgColor preserved");
        assertEquals("#404040", afterApp.getPopupPresetActiveTextColor(), "hidden popupPresetActiveTextColor preserved");
        assertEquals("0.5em", afterApp.getSeparatorGap(), "hidden separator gap preserved");
        assertEquals("0.75em", afterApp.getPopupPresetGap(), "hidden shortcut gap preserved");
        assertEquals("17px", afterApp.getPopupPresetFontSize(), "hidden popupPresetFontSize preserved");
        assertTrue(afterApp.isPopupPresetBold(), "hidden popupPresetBold preserved");
        assertEquals(144, afterApp.getPopupPresetWidth(), "hidden popupPresetWidth preserved");
    }

    private static void testProvidersAndResources() {
        AntDateRangeParameterProvider paramProvider = new AntDateRangeParameterProvider();
        assertEquals(AntDateRangeWidget.class, paramProvider.classForWidget(), "param provider widget class");

        AntDateRangeFormProvider formProvider = new AntDateRangeFormProvider();
        assertEquals(AntDateRangeWidget.class, formProvider.classForWidget(), "form provider widget class");
        assertEquals(false, formProvider.isContainer(), "form provider isContainer");

        AntDateRangeJsHandler jsHandler = new AntDateRangeJsHandler();
        assertEquals(1, jsHandler.pathsForFiles().length, "JS handler paths count");
        assertTrue(jsHandler.pathsForFiles()[0].endsWith("ant-daterangepicker.iife.js"), "JS path");

        AntDateRangeCssHandler cssHandler = new AntDateRangeCssHandler();
        assertEquals(1, cssHandler.pathsForFiles().length, "CSS handler paths count");
        assertTrue(cssHandler.pathsForFiles()[0].endsWith("ant-daterangepicker.css"), "CSS path");

        AntDateRangeLocaleFinder localeFinder = new AntDateRangeLocaleFinder();
        assertEquals("com/fr/plugin/daterange/i18n/locale", localeFinder.find(), "locale path");
    }
}
