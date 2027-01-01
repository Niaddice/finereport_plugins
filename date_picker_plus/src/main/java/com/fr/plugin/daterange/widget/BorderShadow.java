package com.fr.plugin.daterange.widget;

import com.fr.json.JSONException;
import com.fr.json.JSONObject;
import com.fr.stable.xml.XMLPrintWriter;
import com.fr.stable.xml.XMLableReader;

import java.io.Serializable;
import java.util.Objects;

/** Immutable so cloned appearances can safely share the saved custom values. */
public final class BorderShadow implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String CUSTOM = "custom";
    public final String mode, color, offsetX, offsetY, blur, spread;
    public final int opacity;
    public final boolean inset;

    public BorderShadow(String mode, String color, int opacity, String offsetX, String offsetY,
                        String blur, String spread, boolean inset) {
        this.mode = modeOrDefault(mode, "none");
        this.color = validColor(color) ? color.trim() : "#000000";
        this.opacity = Math.max(0, Math.min(100, opacity));
        this.offsetX = length(offsetX, true, "0");
        this.offsetY = length(offsetY, true, "0.25em");
        this.blur = length(blur, false, "0.75em");
        this.spread = length(spread, true, "0");
        this.inset = inset;
    }

    static BorderShadow defaults(String mode) {
        return new BorderShadow(mode, null, 18, null, null, null, null, false);
    }

    private static String modeOrDefault(String value, String fallback) {
        if (value == null) return fallback;
        String mode = value.trim().toLowerCase(java.util.Locale.ROOT);
        switch (mode) {
            case "none": case "light": case "default": case "strong": case CUSTOM:
                return mode;
            default:
                return fallback;
        }
    }

    BorderShadow withMode(String value, String fallback) {
        return new BorderShadow(modeOrDefault(value, fallback), color, opacity, offsetX, offsetY, blur, spread, inset);
    }

    public static boolean validColor(String value) {
        return value != null && value.trim().matches("#[0-9a-fA-F]{6}");
    }

    private static String length(String raw, boolean signed, String fallback) {
        String em = AntDateRangeAppearance.emValue(raw, signed);
        return em.isEmpty() ? fallback : em;
    }

    public static boolean validLength(String raw, boolean signed) {
        return raw.trim().isEmpty() || !AntDateRangeAppearance.emValue(raw, signed).isEmpty();
    }

    // Keep the original popupShadow key as a string for older reports and API clients.
    void writeJSON(JSONObject jo, String key) throws JSONException {
        jo.put(key, mode);
        jo.put(key + "Color", color);
        jo.put(key + "Opacity", opacity);
        jo.put(key + "OffsetX", offsetX);
        jo.put(key + "OffsetY", offsetY);
        jo.put(key + "Blur", blur);
        jo.put(key + "Spread", spread);
        jo.put(key + "Inset", inset);
    }

    static BorderShadow fromJSON(JSONObject jo, String key, String fallback) {
        return new BorderShadow(modeOrDefault(jo.optString(key, ""), fallback), jo.optString(key + "Color", ""),
                jo.optInt(key + "Opacity", 18), jo.optString(key + "OffsetX", ""), jo.optString(key + "OffsetY", ""),
                jo.optString(key + "Blur", ""), jo.optString(key + "Spread", ""), jo.optBoolean(key + "Inset", false));
    }

    void writeXML(XMLPrintWriter writer, String key) {
        writer.attr(key, mode).attr(key + "Color", color).attr(key + "Opacity", opacity)
                .attr(key + "OffsetX", offsetX).attr(key + "OffsetY", offsetY)
                .attr(key + "Blur", blur).attr(key + "Spread", spread).attr(key + "Inset", inset);
    }

    static BorderShadow readXML(XMLableReader reader, String key, String fallback) {
        return new BorderShadow(modeOrDefault(reader.getAttrAsString(key, ""), fallback),
                reader.getAttrAsString(key + "Color", ""), reader.getAttrAsInt(key + "Opacity", 18),
                reader.getAttrAsString(key + "OffsetX", ""), reader.getAttrAsString(key + "OffsetY", ""),
                reader.getAttrAsString(key + "Blur", ""), reader.getAttrAsString(key + "Spread", ""),
                reader.getAttrAsBoolean(key + "Inset", false));
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof BorderShadow)) return false;
        BorderShadow other = (BorderShadow) obj;
        return mode.equals(other.mode) && color.equals(other.color) && opacity == other.opacity && inset == other.inset
                && offsetX.equals(other.offsetX) && offsetY.equals(other.offsetY)
                && blur.equals(other.blur) && spread.equals(other.spread);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mode, color, opacity, offsetX, offsetY, blur, spread, inset);
    }
}
