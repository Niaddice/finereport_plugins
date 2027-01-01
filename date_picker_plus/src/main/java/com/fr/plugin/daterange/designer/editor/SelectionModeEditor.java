package com.fr.plugin.daterange.designer.editor;

import com.fr.design.designer.properties.items.Item;
import com.fr.design.i18n.Toolkit;
import com.fr.design.mainframe.widget.editors.ComboEditor;
import com.fr.plugin.daterange.widget.AntDateRangeWidget;

/**
 * Direct property-sheet ComboEditor for switching between Dual-Date (Range) and Single-Date modes.
 */
public class SelectionModeEditor extends ComboEditor {

    public SelectionModeEditor() {
        super(new Item[]{
                new Item(Toolkit.i18nText("AntDateRange_SelectionMode_Range"), AntDateRangeWidget.SELECTION_MODE_RANGE),
                new Item(Toolkit.i18nText("AntDateRange_SelectionMode_Single"), AntDateRangeWidget.SELECTION_MODE_SINGLE)
        });
    }

    @Override
    public void setValue(Object value) {
        String mode = AntDateRangeWidget.SELECTION_MODE_SINGLE.equalsIgnoreCase(String.valueOf(value))
                ? AntDateRangeWidget.SELECTION_MODE_SINGLE
                : AntDateRangeWidget.SELECTION_MODE_RANGE;
        comboBox.setSelectedItem(new Item("", mode));
    }

    @Override
    public Object getValue() {
        Object selected = comboBox.getSelectedItem();
        if (selected instanceof Item) {
            return ((Item) selected).getValue();
        }
        return AntDateRangeWidget.SELECTION_MODE_RANGE;
    }

    @Override
    public boolean refreshInTime() {
        return true;
    }
}
