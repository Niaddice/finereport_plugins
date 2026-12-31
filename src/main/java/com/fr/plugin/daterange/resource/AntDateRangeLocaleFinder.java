package com.fr.plugin.daterange.resource;

import com.fr.stable.fun.impl.AbstractLocaleFinder;

/**
 * Registers i18n resource bundle for AntDateRangePicker plugin.
 */
public class AntDateRangeLocaleFinder extends AbstractLocaleFinder {

    @Override
    public int currentAPILevel() {
        return CURRENT_LEVEL;
    }

    @Override
    public String find() {
        return "com/fr/plugin/daterange/i18n/locale";
    }
}
