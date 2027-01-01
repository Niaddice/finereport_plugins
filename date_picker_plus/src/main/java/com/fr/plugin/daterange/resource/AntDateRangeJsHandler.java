package com.fr.plugin.daterange.resource;

import com.fr.plugin.transform.ExecuteFunctionRecord;
import com.fr.plugin.transform.FunctionRecorder;
import com.fr.stable.fun.impl.AbstractJavaScriptFileHandler;

/**
 * Serves the offline Vue + Ant Design Vue RangePicker IIFE bundle to CPT and FRM Web pages.
 */
@FunctionRecorder(id = "com.fr.plugin.ant.daterangepicker", localeKey = "AntDateRange_Plugin_Name")
public class AntDateRangeJsHandler extends AbstractJavaScriptFileHandler {

    @Override
    public int currentAPILevel() {
        return CURRENT_LEVEL;
    }

    @Override
    @ExecuteFunctionRecord
    public String[] pathsForFiles() {
        return new String[]{
                "com/fr/plugin/daterange/web/ant-daterangepicker.iife.js"
        };
    }
}
