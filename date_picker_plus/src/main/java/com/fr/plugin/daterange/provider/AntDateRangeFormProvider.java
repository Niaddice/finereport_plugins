package com.fr.plugin.daterange.provider;

import com.fr.design.fun.impl.AbstractFormWidgetOptionProvider;
import com.fr.design.i18n.Toolkit;
import com.fr.form.ui.Widget;
import com.fr.plugin.daterange.designer.XAntDateRangeWidget;
import com.fr.plugin.daterange.widget.AntDateRangeWidget;

/**
 * Registers AntDateRangeWidget in FRM Body, Tab Block, and Absolute Canvas toolbars.
 */
public class AntDateRangeFormProvider extends AbstractFormWidgetOptionProvider {

    @Override
    public Class<? extends Widget> classForWidget() {
        return AntDateRangeWidget.class;
    }

    @Override
    public Class<?> appearanceForWidget() {
        return XAntDateRangeWidget.class;
    }

    @Override
    public String iconPathForWidget() {
        return "com/fr/plugin/daterange/images/daterange_16.png";
    }

    @Override
    public String nameForWidget() {
        return Toolkit.i18nText("AntDateRange_Widget_Name");
    }

    @Override
    public boolean isContainer() {
        return false;
    }
}
