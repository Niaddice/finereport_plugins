package com.fr.plugin.daterange.designer.editor;

import com.fr.design.designer.properties.items.Item;
import com.fr.design.i18n.Toolkit;
import com.fr.design.mainframe.widget.editors.ComboEditor;
import com.fr.plugin.daterange.widget.AntDateRangeWidget;

/**
 * Direct property-sheet ComboEditor for choosing whether the widget label
 * renders outside the date control or inside the date control frame when labelName is set.
 */
public class LabelPositionEditor extends ComboEditor {

    public LabelPositionEditor() {
        super(new Item[]{
                new Item(Toolkit.i18nText("AntDateRange_LabelPosition_Outside"), AntDateRangeWidget.LABEL_POSITION_OUTSIDE),
                new Item(Toolkit.i18nText("AntDateRange_LabelPosition_Inside"), AntDateRangeWidget.LABEL_POSITION_INSIDE)
        });
    }

    @Override
    public void setValue(Object value) {
        String pos = AntDateRangeWidget.LABEL_POSITION_INSIDE.equalsIgnoreCase(String.valueOf(value))
                ? AntDateRangeWidget.LABEL_POSITION_INSIDE
                : AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
        comboBox.setSelectedItem(new Item("", pos));
    }

    @Override
    public Object getValue() {
        Object selected = comboBox.getSelectedItem();
        if (selected instanceof Item) {
            return ((Item) selected).getValue();
        }
        return AntDateRangeWidget.LABEL_POSITION_OUTSIDE;
    }

    @Override
    public boolean refreshInTime() {
        return true;
    }
}
