package com.fr.plugin.daterange.resource;

import com.fr.stable.fun.impl.AbstractCssFileHandler;

/**
 * Serves the scoped stylesheet for AntDateRangePicker to CPT and FRM Web pages.
 */
public class AntDateRangeCssHandler extends AbstractCssFileHandler {

    @Override
    public int currentAPILevel() {
        return CURRENT_LEVEL;
    }

    @Override
    public String[] pathsForFiles() {
        return new String[]{
                "com/fr/plugin/daterange/web/ant-daterangepicker.css"
        };
    }
}
