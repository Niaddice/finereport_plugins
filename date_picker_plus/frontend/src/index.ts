import './styles/daterange.css';
import { registerFineReportWidget, WIDGET_XTYPE } from './adapter/widget';
import DateRangePicker from './components/DateRangePicker.vue';

const LOADED_KEY = '__FR_ANT_DATE_RANGE_PICKER_LOADED__';

function bootstrap(): void {
  if (typeof window === 'undefined') {
    return;
  }
  const win = window as any;
  if (win[LOADED_KEY]) {
    return;
  }
  if (registerFineReportWidget(win)) {
    win[LOADED_KEY] = true;
  }
}

bootstrap();

export { DateRangePicker, registerFineReportWidget, WIDGET_XTYPE };
