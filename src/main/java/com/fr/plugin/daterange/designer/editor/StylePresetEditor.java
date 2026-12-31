package com.fr.plugin.daterange.designer.editor;

import com.fr.design.designer.properties.items.Item;
import com.fr.design.i18n.Toolkit;
import com.fr.design.mainframe.widget.editors.ComboEditor;
import com.fr.plugin.daterange.widget.AntDateRangeAppearance;
import com.fr.plugin.daterange.widget.CustomStylePresetStore;

import javax.swing.DefaultComboBoxModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Direct property-sheet ComboEditor for switching between built-in and user-saved
 * widget + popup theme presets. Dynamically refreshes user-saved presets on display.
 */
public class StylePresetEditor extends ComboEditor {

    public StylePresetEditor() {
        super(buildItems(null));
    }

    private static String safeI18n(String key, String fallback) {
        try {
            String text = Toolkit.i18nText(key);
            return (text == null || text.isEmpty() || text.equals(key)) ? fallback : text;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static Item[] buildItems(String extraUserKey) {
        List<Item> list = new ArrayList<>();
        list.add(new Item(safeI18n("AntDateRange_StylePreset_Default", "\u9ed8\u8ba4\u6837\u5f0f"), AntDateRangeAppearance.PRESET_DEFAULT));
        list.add(new Item(safeI18n("AntDateRange_StylePreset_Quanfeng", "\u5168\u98ce\u4e3b\u9898"), AntDateRangeAppearance.PRESET_QUANFENG));
        list.add(new Item(safeI18n("AntDateRange_StylePreset_QuanfengGaoguan", "\u5168\u98ce\u9ad8\u7ba1"), AntDateRangeAppearance.PRESET_QUANFENG_GAOGUAN));
        list.add(new Item(safeI18n("AntDateRange_StylePreset_Zigongsi", "\u5b50\u516c\u53f8\u6837\u5f0f"), AntDateRangeAppearance.PRESET_ZIGONGSI));
        list.add(new Item(safeI18n("AntDateRange_StylePreset_Feiyongguanli", "\u8d39\u7528\u7ba1\u7406"), AntDateRangeAppearance.PRESET_FEIYONGGUANLI));

        boolean extraIncluded = false;
        for (String name : CustomStylePresetStore.listNames()) {
            String key = AntDateRangeAppearance.toUserPresetKey(name);
            if (key.equalsIgnoreCase(extraUserKey)) {
                extraIncluded = true;
            }
            list.add(new Item("[\u6211\u7684] " + name, key));
        }
        if (AntDateRangeAppearance.isUserPresetKey(extraUserKey) && !extraIncluded) {
            String name = AntDateRangeAppearance.extractUserPresetName(extraUserKey);
            list.add(new Item("[\u6211\u7684] " + name, extraUserKey.trim()));
        }
        list.add(new Item(safeI18n("AntDateRange_StylePreset_Custom", "\u81ea\u5b9a\u4e49"), AntDateRangeAppearance.PRESET_CUSTOM));
        return list.toArray(new Item[0]);
    }

    @Override
    public void setValue(Object value) {
        String key = value == null ? AntDateRangeAppearance.PRESET_DEFAULT : String.valueOf(value).trim();
        if (key.isEmpty()) {
            key = AntDateRangeAppearance.PRESET_DEFAULT;
        }
        Item[] items = buildItems(key);
        comboBox.setModel(new DefaultComboBoxModel<>(items));
        comboBox.setSelectedItem(new Item("", key));
    }

    @Override
    public Object getValue() {
        Object selected = comboBox.getSelectedItem();
        if (selected instanceof Item) {
            return ((Item) selected).getValue();
        }
        return AntDateRangeAppearance.PRESET_DEFAULT;
    }

    @Override
    public boolean refreshInTime() {
        return true;
    }
}
