import { createApp, h, ref, type App as VueApp } from 'vue';
import DateRangePicker from '../components/DateRangePicker.vue';
import type {
  AntDateRangeOptions,
  AppearanceConfig,
  DateRangePair,
  FRFormInstance,
  LabelPosition,
  SingleDateValue,
  StylePresetKey,
  ValueTypeMode,
} from '../types';
import { applyStylePreset } from '../utils/presets';
import {
  DEFAULT_DATE_FORMAT,
  DEFAULT_ENABLED_PRESETS,
  DEFAULT_TIME_FORMAT,
  normalizeAllowedDates,
  normalizeFirstDayOfWeek,
  parseExternalSingleValue,
  parseExternalValue,
  parseLocalDate,
  rangeEquals,
  resolveDefaultRange,
  resolveDefaultSingleValue,
  resolveInitialRange,
  resolveInitialSingleValue,
  resolveEffectiveFormat,
  resolveValueType,
  validateDateRange,
  validateSingleValue,
} from '../utils/date';
import {
  bindParameterCollapseDismiss,
  ensureDualParamCollectionPatch,
  isInParameterPane,
  triggerParameterAutoQuery,
} from './cpt';
import {
  bindFrmContainerLifecycle,
  ensureFrmGetWidgetByNamePatch,
  scheduleInitialDefaultSync,
  setupDualParamAndFrmLinkage,
  type DualParamBinding,
} from './frm';

let instanceCounter = 0;

export const WIDGET_XTYPE = 'antdaterangepicker';

// During FRM assembly, later widgets may simply add keys to collectionValue().
function onlyAddsParameters(previous: string, current: string): boolean {
  if (!current) return false;
  try {
    const before = JSON.parse(previous || '{}');
    const after = JSON.parse(current);
    return Object.keys(before).every(key => JSON.stringify(before[key]) === JSON.stringify(after[key]));
  } catch {
    return false;
  }
}

/**
 * Mirrors FineReport's FR.URLSource._getEncodeURL() encoding rule so widgetUrl requests
 * reach WidgetRequestService / FieldEditor.createJSONData cleanly even with non-ASCII widget names.
 */
export function encodeFineReportWidgetUrl(rawUrl: string): string {
  if (!rawUrl || !rawUrl.includes('widgetname=')) {
    return rawUrl;
  }
  const qIdx = rawUrl.indexOf('?');
  if (qIdx < 0) {
    return rawUrl;
  }
  const prefix = rawUrl.slice(0, qIdx + 1);
  const query = rawUrl
    .slice(qIdx + 1)
    .split('&')
    .map((part) => {
      if (part.startsWith('widgetname=')) {
        const rawName = part.slice('widgetname='.length);
        return `widgetname=${encodeURIComponent(encodeURIComponent(rawName))}`;
      }
      return part;
    })
    .join('&');
  return prefix + query;
}

/**
 * Registers FR.AntDateRangePicker and $.shortcut('antdaterangepicker', FR.AntDateRangePicker)
 * on the FineReport 10.0 runtime, supporting both single & range selection modes
 * across date, time, and datetime display types.
 */
export function registerFineReportWidget(win: any = typeof window !== 'undefined' ? window : undefined): boolean {
  if (!win || !win.FR || !win.$) {
    return false;
  }

  const FR = win.FR;
  const $ = win.$;

  ensureDualParamCollectionPatch(FR, win);
  ensureFrmGetWidgetByNamePatch(FR);

  const BaseClass = FR.BaseEditor || FR.Widget;
  if (!BaseClass || typeof FR.extend !== 'function') {
    return false;
  }

  FR.AntDateRangePicker = FR.extend(BaseClass, {
    _defaultConfig: function () {
      const parentDefaults =
        FR.AntDateRangePicker.superclass && FR.AntDateRangePicker.superclass._defaultConfig
          ? FR.AntDateRangePicker.superclass._defaultConfig.apply(this)
          : {};
      return $.extend(parentDefaults, {
        width: 320,
        height: 32,
        labelName: '',
        labelPosition: 'outside',
        allowBlank: true,
        allowClear: true,
        disabled: false,
        invisible: false,
        selectionMode: 'range',
        valueType: undefined,
        defaultStartDate: '',
        defaultEndDate: '',
        defaultQuickRange: '',
        minDate: '',
        maxDate: '',
        allowedDates: null,
        allowedDatesFilterByDisplayYear: false,
        allowedDatesLoadedYears: undefined,
        widgetUrl: '',
        firstDayOfWeek: 1,
        format: DEFAULT_DATE_FORMAT,
        showTime: false,
        timeFormat: DEFAULT_TIME_FORMAT,
        appearance: undefined,
        paramMode: 'dual',
        startParamName: 'startDate',
        endParamName: 'endDate',
        separator: ',',
        autoQuery: false,
        enablePresets: true,
        enabledPresets: DEFAULT_ENABLED_PRESETS,
        startPlaceholder: '开始日期',
        endPlaceholder: '结束日期',
        fitContainer: true,
        needSubmit: true,
        _isAntDateRangeWidget: true,
      });
    },

    _isSingleMode: function (): boolean {
      return this.options?.selectionMode === 'single';
    },

    _getValueType: function (): ValueTypeMode {
      return resolveValueType(this.options?.valueType, Boolean(this.options?.showTime));
    },

    _getEffectiveFormat: function (): string {
      return resolveEffectiveFormat(this.options?.format, this._getValueType(), this.options?.timeFormat);
    },

    _init: function () {
      if (FR.AntDateRangePicker.superclass && FR.AntDateRangePicker.superclass._init) {
        FR.AntDateRangePicker.superclass._init.apply(this, arguments);
      }

      ensureDualParamCollectionPatch(FR, win);

      const self = this;
      const opts: AntDateRangeOptions = this.options;
      opts._isAntDateRangeWidget = true;
      opts.needSubmit = opts.needSubmit !== false;

      const isSingle = opts.selectionMode === 'single';
      const vt = resolveValueType(opts.valueType, Boolean(opts.showTime));
      const effectiveFmt = resolveEffectiveFormat(opts.format, vt, opts.timeFormat);
      opts.valueType = vt;
      opts.format = effectiveFmt;
      opts.firstDayOfWeek = normalizeFirstDayOfWeek(opts.firstDayOfWeek);
      if (isSingle) {
        // Single mode submits its single value directly under widgetName
        opts.paramMode = 'single';
      }

      this._instanceId = `inst_${++instanceCounter}`;
      this._cleanups = [] as Array<() => void>;
      this._vueApp = null as VueApp | null;
      this._pickerVm = null as any;
      this._destroyed = false;
      this.errorMsg = '';

      this._currentRange = null as DateRangePair;
      this._currentSingle = null as SingleDateValue;
      this._allowedDatesAutoYear = Boolean(
        opts.allowedDatesFilterByDisplayYear &&
          opts.allowedDates !== null &&
          opts.allowedDates !== undefined &&
          vt !== 'time'
      );
      this._allowedDatesYearCache = new Map<number, string[]>();
      this._allowedDatesPendingYears = new Map<number, Promise<void>>();
      this._allowedDatesParamsSnapshot = '';
      this._allowedDatesRequestVersion = 0;

      if (this._allowedDatesAutoYear) {
        this._assemblingForm = true;
        this._seedAllowedDatesYearCache(opts.allowedDates, opts.allowedDatesLoadedYears);
        this._allowedDatesParamsSnapshot = this._collectExternalParamsInfo().snapshot;
        const timer = setTimeout(() => {
          self._syncAllowedDatesWithExternalParams();
          self._assemblingForm = false;
        }, 0);
        this._cleanups.push(() => clearTimeout(timer));
      }

      if (isSingle) {
        this._currentSingle = resolveInitialSingleValue(opts);
      } else {
        this._currentRange = resolveInitialRange(opts);
      }

      // Register dual-param proxies (range + dual param mode) & FRM Body linkage
      this._dualBinding = setupDualParamAndFrmLinkage(FR, opts.form as FRFormInstance | undefined, self) as DualParamBinding;
      if (!isSingle) {
        if (this._currentRange) {
          this._dualBinding.syncExternalHiddenWidgets(this._currentRange[0], this._currentRange[1]);
        } else {
          this._dualBinding.syncExternalHiddenWidgets('', '');
        }
      }

      const mountDiv = document.createElement('div');
      mountDiv.className = 'fr-ant-daterange-mount';
      mountDiv.style.width = '100%';
      mountDiv.style.height = '100%';
      mountDiv.style.display = 'flex';
      mountDiv.style.alignItems = 'center';

      const rootEl = this.element && this.element[0] ? this.element[0] : this.element;
      if (rootEl) {
        rootEl.innerHTML = '';
        rootEl.appendChild(mountDiv);
      }
      this._mountEl = mountDiv;

      const pickerRef = ref<any>(null);
      const vueApp = createApp({
        render() {
          return h(DateRangePicker, {
            ref: pickerRef,
            fontSize: opts.fontSize,
            labelName: opts.labelName || '',
            labelPosition: opts.labelPosition === 'inside' ? 'inside' : 'outside',
            selectionMode: isSingle ? 'single' : 'range',
            valueType: vt,
            initialRange: self._currentRange,
            initialSingle: self._currentSingle,
            disabled: Boolean(opts.disabled),
            visible: !opts.invisible,
            allowBlank: opts.allowBlank !== false,
            allowClear: opts.allowClear !== false,
            errorMsg: opts.errorMsg || '',
            defaultStartDate: opts.defaultStartDate || '',
            defaultEndDate: opts.defaultEndDate || '',
            defaultQuickRange: opts.defaultQuickRange || '',
            minDate: opts.minDate || '',
            maxDate: opts.maxDate || '',
            allowedDates: opts.allowedDates ?? null,
            allowedDatesFilterByDisplayYear: Boolean(self._allowedDatesAutoYear),
            firstDayOfWeek: normalizeFirstDayOfWeek(opts.firstDayOfWeek),
            format: effectiveFmt,
            showTime: vt === 'datetime',
            timeFormat: opts.timeFormat || DEFAULT_TIME_FORMAT,
            appearance: opts.appearance,
            enablePresets: opts.enablePresets !== false,
            enabledPresets: opts.enabledPresets ?? DEFAULT_ENABLED_PRESETS,
            startPlaceholder: opts.startPlaceholder || '开始日期',
            endPlaceholder: opts.endPlaceholder || '结束日期',
            fitContainer: opts.fitContainer !== false,
            instanceId: self._instanceId,
            onRequestAllowedYears: (years: number[]) => {
              void self.loadAllowedDatesForYears(years);
            },
            onCommit: (nextRange: DateRangePair, prevRange: DateRangePair) => {
              self._handleCommittedChange(nextRange, prevRange, true);
            },
            onSingleCommit: (nextVal: SingleDateValue, prevVal: SingleDateValue) => {
              self._handleSingleCommittedChange(nextVal, prevVal, true);
            },
            onSelecting: (dates: [string | null, string | null]) => {
              self.fireEvent('selecting', dates);
            },
            onClear: () => {
              // Sync widget state and dual parameters before notifying clear listeners.
              if (self._isSingleMode()) {
                self._currentSingle = null;
              } else {
                self._currentRange = null;
                if (self._dualBinding) {
                  self._dualBinding.syncExternalHiddenWidgets('', '');
                }
              }
              self.fireEvent('clear');
            },
            onOpen: () => {
              self.fireEvent('open');
            },
            onClose: () => {
              self.fireEvent('close');
            },
          });
        },
      });

      vueApp.mount(mountDiv);
      this._vueApp = vueApp;
      this._pickerVm = pickerRef;

      this.doResize({ width: opts.width || 320, height: opts.height || 32 });

      const dismiss = () => self._pickerVm?.value?.closePopup?.();
      this._cleanups.push(bindParameterCollapseDismiss(FR, win, dismiss));
      this._cleanups.push(bindFrmContainerLifecycle(FR, opts.form as FRFormInstance | undefined, rootEl, dismiss));
      this._cleanups.push(
        scheduleInitialDefaultSync(opts.form as FRFormInstance | undefined, self, (w) =>
          isInParameterPane(w, win)
        )
      );
    },

    _fireCommitEventsAndLinkage: function (prevValue: any) {
      const opts: AntDateRangeOptions = this.options;
      // Required/invalid empty values still notify via the dedicated clear event,
      // but must not refresh linked charts/reports or trigger auto query.
      if (!this.isValidate()) {
        return;
      }
      const inParaPane = isInParameterPane(this, win);
      const ownerHasNativeLink = Boolean(
        this.$linkWidget &&
          (Object.keys(this.$linkWidget.value || {}).length > 0 ||
            Object.keys(this.$linkWidget.data || {}).length > 0)
      );

      let handledByFrmLinkage = false;
      if (!inParaPane && this._dualBinding && ownerHasNativeLink) {
        handledByFrmLinkage = this._dualBinding.triggerLinkageOnce(true);
      }

      this.fireEvent(FR.Events?.CHANGE || 'change', this.getValue(), prevValue);
      const afterEdit = () => this.fireEvent(FR.Events?.AFTEREDIT || 'afteredit', this.getValue(), prevValue);
      if (!inParaPane && ownerHasNativeLink && this._dualBinding) {
        this._dualBinding.notifyAfterEdit(afterEdit);
      } else {
        afterEdit();
      }
      this.fireEvent(FR.Events?.STOPEDIT || 'stopedit', this.getValue());

      if (!inParaPane && !ownerHasNativeLink && this._dualBinding) {
        handledByFrmLinkage = this._dualBinding.triggerLinkageOnce(false);
      }

      if (opts.autoQuery === true && !handledByFrmLinkage) {
        if (this.isValidate()) {
          triggerParameterAutoQuery(this, win);
        }
      }
    },

    _handleCommittedChange: function (nextRange: DateRangePair, prevRange: DateRangePair, triggerAutoOrLinkage: boolean) {
      if (this._destroyed) return;
      this._currentRange = nextRange ? [nextRange[0], nextRange[1]] : null;

      const startVal = this._currentRange ? this._currentRange[0] : '';
      const endVal = this._currentRange ? this._currentRange[1] : '';
      if (this._dualBinding) {
        this._dualBinding.syncExternalHiddenWidgets(startVal, endVal);
      }

      if (!triggerAutoOrLinkage) {
        return;
      }
      this._fireCommitEventsAndLinkage(prevRange);
    },

    _handleSingleCommittedChange: function (nextVal: SingleDateValue, prevVal: SingleDateValue, triggerAutoOrLinkage: boolean) {
      if (this._destroyed) return;
      this._currentSingle = nextVal;
      if (!triggerAutoOrLinkage) {
        return;
      }
      this._fireCommitEventsAndLinkage(prevVal);
    },

    getValue: function (): string {
      if (this._isSingleMode()) {
        return this._currentSingle || '';
      }
      if (!this._currentRange) {
        return '';
      }
      const sep = this.options.separator || ',';
      return `${this._currentRange[0]}${sep}${this._currentRange[1]}`;
    },

    getEditValue: function (): string {
      return this.getValue();
    },

    getText: function (): string {
      return this.getValue();
    },

    getStartDate: function (): string {
      if (this._isSingleMode()) {
        return this._currentSingle || '';
      }
      return this._currentRange ? this._currentRange[0] : '';
    },

    getEndDate: function (): string {
      if (this._isSingleMode()) {
        return this._currentSingle || '';
      }
      return this._currentRange ? this._currentRange[1] : '';
    },

    setValue: function (val: any, fireEvent?: boolean): boolean {
      this._syncAllowedDatesWithExternalParams();
      const opts: AntDateRangeOptions = this.options;
      const vt = this._getValueType();
      const format = this._getEffectiveFormat();

      if (this._isSingleMode()) {
        const parsed = parseExternalSingleValue(val, format, vt);
        if (parsed === 'INVALID') {
          this.errorMsg = `格式无效，应为 ${format}`;
          return false;
        }
        const check = validateSingleValue(parsed, {
          format,
          valueType: vt,
          timeFormat: opts.timeFormat,
          minDate: opts.minDate,
          maxDate: opts.maxDate,
          allowedDates: opts.allowedDates,
          allowBlank: true,
          errorMsg: opts.errorMsg,
        });
        if (!check.valid) {
          this.errorMsg = check.errorMsg;
          return false;
        }
        const prev = this._currentSingle;
        this.errorMsg = '';
        this._currentSingle = check.normalized;
        if (this._pickerVm?.value?.setSingleValue) {
          this._pickerVm.value.setSingleValue(check.normalized, false);
        }
        const shouldFire = fireEvent === true && prev !== check.normalized;
        this._handleSingleCommittedChange(check.normalized, prev, shouldFire);
        return true;
      }

      const sep = opts.separator || ',';
      const parsed = parseExternalValue(val, format, sep, vt);
      if (parsed === 'INVALID') {
        this.errorMsg = `范围格式无效，应为 ${format}${sep}${format}`;
        return false;
      }

      const check = validateDateRange(parsed, {
        format,
        valueType: vt,
        timeFormat: opts.timeFormat,
        minDate: opts.minDate,
        maxDate: opts.maxDate,
        allowedDates: opts.allowedDates,
        allowBlank: true,
        errorMsg: opts.errorMsg,
      });
      if (!check.valid) {
        this.errorMsg = check.errorMsg;
        return false;
      }

      const prev = this._currentRange ? ([...this._currentRange] as [string, string]) : null;
      this.errorMsg = '';
      this._currentRange = check.normalized;

      if (this._pickerVm?.value?.setRange) {
        this._pickerVm.value.setRange(check.normalized, false);
      }

      const shouldFire = fireEvent === true && !rangeEquals(prev, check.normalized);
      this._handleCommittedChange(check.normalized, prev, shouldFire);
      return true;
    },

    setStartDate: function (val: any, fireEvent?: boolean): boolean {
      if (this._isSingleMode()) {
        return this.setValue(val, fireEvent);
      }
      const vt = this._getValueType();
      const format = this._getEffectiveFormat();
      if (val == null || String(val).trim() === '') {
        this.clear(fireEvent === true);
        return true;
      }
      const parsedStart = parseLocalDate(val, format, vt === 'datetime' ? 'start' : undefined, vt);
      if (!parsedStart) {
        this.errorMsg = `开始值格式无效，应为 ${format}`;
        return false;
      }
      const startStr = parsedStart.format(format);
      const endStr = this._currentRange ? this._currentRange[1] : startStr;
      return this.setValue([startStr, endStr], fireEvent);
    },

    setEndDate: function (val: any, fireEvent?: boolean): boolean {
      if (this._isSingleMode()) {
        return this.setValue(val, fireEvent);
      }
      const vt = this._getValueType();
      const format = this._getEffectiveFormat();
      if (val == null || String(val).trim() === '') {
        this.clear(fireEvent === true);
        return true;
      }
      const parsedEnd = parseLocalDate(val, format, vt === 'datetime' ? 'end' : undefined, vt);
      if (!parsedEnd) {
        this.errorMsg = `结束值格式无效，应为 ${format}`;
        return false;
      }
      const endStr = parsedEnd.format(format);
      const startStr = this._currentRange ? this._currentRange[0] : endStr;
      return this.setValue([startStr, endStr], fireEvent);
    },

    clear: function (fireEvent = true) {
      if (this._isSingleMode()) {
        const prev = this._currentSingle;
        this._currentSingle = null;
        if (this._pickerVm?.value?.clear) {
          this._pickerVm.value.clear(false);
        }
        if (fireEvent) {
          this.fireEvent('clear');
          this._handleSingleCommittedChange(null, prev, prev !== null);
        }
        return;
      }
      const prev = this._currentRange ? ([...this._currentRange] as [string, string]) : null;
      this._currentRange = null;
      if (this._dualBinding) {
        this._dualBinding.syncExternalHiddenWidgets('', '');
      }
      if (this._pickerVm?.value?.clear) {
        this._pickerVm.value.clear(false);
      }
      if (fireEvent) {
        this.fireEvent('clear');
        this._handleCommittedChange(null, prev, prev !== null);
      }
    },

    reset: function (fireEvent = false) {
      this._syncAllowedDatesWithExternalParams();
      if (this._isSingleMode()) {
        const prev = this._currentSingle;
        const def = resolveDefaultSingleValue(this.options);
        this._currentSingle = def;
        this.errorMsg = '';
        if (this._pickerVm?.value?.reset) {
          this._pickerVm.value.reset(false);
        }
        this._handleSingleCommittedChange(def, prev, fireEvent === true && prev !== def);
        return;
      }
      const prev = this._currentRange ? ([...this._currentRange] as [string, string]) : null;
      const def = resolveDefaultRange(this.options);
      this._currentRange = def;
      this.errorMsg = '';
      if (this._pickerVm?.value?.reset) {
        this._pickerVm.value.reset(false);
      }
      this._handleCommittedChange(def, prev, fireEvent === true && !rangeEquals(prev, def));
    },

    isValidate: function (): boolean {
      this._syncAllowedDatesWithExternalParams();
      if (this._pickerVm?.value?.validate) {
        const res = this._pickerVm.value.validate();
        this.errorMsg = res.errorMsg || '';
        return res.valid;
      }
      const opts: AntDateRangeOptions = this.options;
      const vt = this._getValueType();
      const format = this._getEffectiveFormat();
      if (this._isSingleMode()) {
        const check = validateSingleValue(this._currentSingle, {
          format,
          valueType: vt,
          timeFormat: opts.timeFormat,
          minDate: opts.minDate,
          maxDate: opts.maxDate,
          allowedDates: opts.allowedDates,
          allowBlank: opts.allowBlank !== false,
          errorMsg: opts.errorMsg,
        });
        this.errorMsg = check.errorMsg || '';
        return check.valid;
      }
      const check = validateDateRange(this._currentRange, {
        format,
        valueType: vt,
        timeFormat: opts.timeFormat,
        minDate: opts.minDate,
        maxDate: opts.maxDate,
        allowedDates: opts.allowedDates,
        allowBlank: opts.allowBlank !== false,
        errorMsg: opts.errorMsg,
      });
      this.errorMsg = check.errorMsg || '';
      return check.valid;
    },

    getErrorMsg: function (): string {
      return this.errorMsg || '';
    },

    setEnable: function (enable: boolean) {
      this.options.disabled = !enable;
      if (this._pickerVm?.value?.setDisabled) {
        this._pickerVm.value.setDisabled(!enable);
      }
      if (FR.AntDateRangePicker.superclass && FR.AntDateRangePicker.superclass.setEnable) {
        FR.AntDateRangePicker.superclass.setEnable.call(this, enable);
      }
    },

    enable: function () {
      this.setEnable(true);
    },

    disable: function () {
      this.setEnable(false);
    },

    isEnabled: function (): boolean {
      return !this.options.disabled;
    },

    setVisible: function (visible: boolean) {
      this.options.invisible = !visible;
      if (this._pickerVm?.value?.setVisible) {
        this._pickerVm.value.setVisible(Boolean(visible));
      }
      if (this.element && typeof this.element.toggle === 'function') {
        this.element.toggle(Boolean(visible));
      }
    },

    visible: function () {
      this.setVisible(true);
    },

    invisible: function () {
      this.setVisible(false);
    },

    isVisible: function (): boolean {
      return !this.options.invisible;
    },

    getLabelName: function (): string {
      if (this._pickerVm?.value?.getLabelName) {
        return this._pickerVm.value.getLabelName();
      }
      return this.options.labelName || '';
    },

    setLabelName: function (label: string) {
      this.options.labelName = label ? String(label).trim() : '';
      if (this._pickerVm?.value?.setLabelName) {
        this._pickerVm.value.setLabelName(this.options.labelName);
      }
    },

    getLabelPosition: function (): LabelPosition {
      if (this._pickerVm?.value?.getLabelPosition) {
        return this._pickerVm.value.getLabelPosition();
      }
      return this.options.labelPosition === 'inside' ? 'inside' : 'outside';
    },

    setLabelPosition: function (position: LabelPosition) {
      const normalized: LabelPosition = position === 'inside' ? 'inside' : 'outside';
      this.options.labelPosition = normalized;
      if (this._pickerVm?.value?.setLabelPosition) {
        this._pickerVm.value.setLabelPosition(normalized);
      }
    },

    setAppearance: function (appearancePatch: AppearanceConfig) {
      this.options.appearance = Object.assign({}, this.options.appearance || {}, appearancePatch || {});
      if (this._pickerVm?.value?.setAppearance) {
        this._pickerVm.value.setAppearance(appearancePatch || {});
      }
    },

    getStylePreset: function (): StylePresetKey {
      if (this._pickerVm?.value?.getStylePreset) {
        return this._pickerVm.value.getStylePreset();
      }
      return (this.options.appearance?.stylePreset as StylePresetKey) || 'default';
    },

    setStylePreset: function (preset: StylePresetKey | string) {
      const resolved = applyStylePreset(preset, this.options.appearance);
      this.options.appearance = Object.assign({}, resolved);
      if (this._pickerVm?.value?.setStylePreset) {
        this._pickerVm.value.setStylePreset(preset);
      }
    },

    _seedAllowedDatesYearCache: function (
      initialDates: string[] | string | null | undefined,
      loadedYears?: number[]
    ) {
      this._allowedDatesYearCache.clear();
      if (Array.isArray(loadedYears)) {
        for (const rawY of loadedYears) {
          const y = Number(rawY);
          if (Number.isInteger(y) && y >= 1 && y <= 9999) {
            this._allowedDatesYearCache.set(y, []);
          }
        }
      }
      const normalized = normalizeAllowedDates(initialDates ?? null, this._getEffectiveFormat());
      if (normalized) {
        for (const day of normalized) {
          const y = Number(day.slice(0, 4));
          if (Number.isInteger(y) && y >= 1 && y <= 9999) {
            const bucket = this._allowedDatesYearCache.get(y) || [];
            bucket.push(day);
            this._allowedDatesYearCache.set(y, bucket);
          }
        }
      }
    },

    _collectExternalParamsInfo: function (): { json: string; snapshot: string } {
      const form = this.options?.form as FRFormInstance | undefined;
      if (!form || typeof form.collectionValue !== 'function') {
        return { json: '', snapshot: '' };
      }
      try {
        const raw = form.collectionValue();
        if (!raw || typeof raw !== 'string') {
          return { json: '', snapshot: '' };
        }
        const parsed =
          typeof FR.jsonDecode === 'function' ? FR.jsonDecode(raw) : JSON.parse(raw);
        if (!parsed || typeof parsed !== 'object') {
          return { json: raw, snapshot: raw };
        }
        const selfKeys = new Set<string>();
        const excludedParamKeys: unknown[] = [this.options?.widgetName];
        const singleParam = this._isSingleMode() || this.options?.paramMode === 'single';
        if (!singleParam) {
          // Only dual-parameter range mode owns startParamName / endParamName.
          // In single date / single-parameter mode those names may belong to
          // unrelated external controls that drive the whitelist.
          excludedParamKeys.push(this.options?.startParamName, this.options?.endParamName);
        }
        for (const k of excludedParamKeys) {
          if (k && typeof k === 'string') {
            selfKeys.add(k.trim().toUpperCase());
          }
        }
        const filtered: Record<string, unknown> = {};
        for (const key of Object.keys(parsed).sort()) {
          if (!selfKeys.has(key.toUpperCase())) {
            filtered[key] = parsed[key];
          }
        }
        return { json: raw, snapshot: JSON.stringify(filtered) };
      } catch {
        return { json: '', snapshot: '' };
      }
    },

    /**
     * Detects external parameter changes before the next year-load request.
     * Immediately retires the previous whitelist so stale dates cannot be
     * accepted/validated until a fresh request succeeds.
     */
    _syncAllowedDatesWithExternalParams: function (
      precomputed?: { json: string; snapshot: string }
    ): boolean {
      if (!this._allowedDatesAutoYear) {
        return false;
      }
      const paramInfo = precomputed || this._collectExternalParamsInfo();
      if (paramInfo.snapshot === this._allowedDatesParamsSnapshot) {
        return false;
      }
      const previous = this._allowedDatesParamsSnapshot;
      this._allowedDatesParamsSnapshot = paramInfo.snapshot;
      if (this._assemblingForm && !this._allowedDatesPendingYears.size && onlyAddsParameters(previous, paramInfo.snapshot)) {
        return false;
      }
      this._allowedDatesYearCache.clear();
      this._allowedDatesPendingYears.clear();
      this._allowedDatesRequestVersion = (this._allowedDatesRequestVersion || 0) + 1;
      this.options.allowedDates = [];
      if (this._pickerVm?.value?.setAllowedDates) {
        this._pickerVm.value.setAllowedDates([]);
      }
      this._syncAllowedDatesLoadingState();
      // A direct sync has no caller already loading the next set of years.
      if (!precomputed) {
        const years = this._pickerVm?.value?.getDisplayedYears?.() || [];
        const selected = this._isSingleMode() ? [this._currentSingle] : this._currentRange || [];
        for (const value of selected) {
          const date = parseLocalDate(value, this._getEffectiveFormat());
          if (date) years.push(date.year());
        }
        this.loadAllowedDatesForYears(years);
      }
      return true;
    },

    _mergeCachedAllowedDates: function (): string[] {
      const merged = new Set<string>();
      const sortedYears = Array.from(this._allowedDatesYearCache.keys() as Iterable<number>).sort(
        (a, b) => a - b
      );
      for (const y of sortedYears) {
        const list = this._allowedDatesYearCache.get(y);
        if (list) {
          for (const d of list) {
            merged.add(d);
          }
        }
      }
      return Array.from(merged);
    },

    _syncAllowedDatesLoadingState: function () {
      const loading = Boolean(this._allowedDatesPendingYears && this._allowedDatesPendingYears.size > 0);
      if (this._pickerVm?.value?.setAllowedDatesLoading) {
        this._pickerVm.value.setAllowedDatesLoading(loading);
      }
    },

    loadAllowedDatesForYears: function (years: number[], forceReload = false): Promise<void> {
      if (this._destroyed || !this._allowedDatesAutoYear) {
        return Promise.resolve();
      }
      const widgetUrl = this.options?.widgetUrl;
      if (!widgetUrl || typeof FR.ajax !== 'function') {
        return Promise.resolve();
      }

      const paramInfo = this._collectExternalParamsInfo();
      if (this._syncAllowedDatesWithExternalParams(paramInfo)) {
        forceReload = true;
      }
      if (forceReload && this._allowedDatesPendingYears.size > 0) {
        // A forced reload invalidates any in-flight response from the previous cache generation.
        this._allowedDatesPendingYears.clear();
        this._allowedDatesRequestVersion = (this._allowedDatesRequestVersion || 0) + 1;
        this._syncAllowedDatesLoadingState();
      }

      const validYears = Array.from(
        new Set(
          (years || [])
            .map((v) => Number(v))
            .filter((y) => Number.isInteger(y) && y >= 1 && y <= 9999)
        )
      ).sort((a, b) => a - b);

      if (validYears.length === 0) {
        return Promise.resolve();
      }

      const waiters: Array<Promise<void>> = [];
      const toFetch: number[] = [];

      for (const y of validYears) {
        if (!forceReload && this._allowedDatesYearCache.has(y)) {
          continue;
        }
        const pending = this._allowedDatesPendingYears.get(y);
        if (pending) {
          waiters.push(pending);
        } else {
          toFetch.push(y);
        }
      }

      if (toFetch.length === 0) {
        return waiters.length > 0 ? Promise.all(waiters).then(() => undefined) : Promise.resolve();
      }

      const self = this;
      const yearParam = toFetch.join(',');
      const requestUrl = encodeFineReportWidgetUrl(widgetUrl);
      const requestData: Record<string, string> = {
        displayYear: yearParam,
        displayYears: yearParam,
      };
      if (paramInfo.json) {
        requestData.__parameters__ = paramInfo.json;
      }

      const requestVersion = this._allowedDatesRequestVersion || 0;
      const requestSnapshot = paramInfo.snapshot;
      let resolveRequest: () => void = () => {};
      const reqPromise = new Promise<void>((resolve) => {
        resolveRequest = resolve;
      });
      let settled = false;
      const finish = (responseText?: string) => {
        if (settled) {
          return;
        }
        settled = true;
        const currentSnapshot = self._collectExternalParamsInfo().snapshot;
        const isCurrentRequest =
          !self._destroyed &&
          requestVersion === (self._allowedDatesRequestVersion || 0) &&
          requestSnapshot === self._allowedDatesParamsSnapshot &&
          requestSnapshot === currentSnapshot;
        if (isCurrentRequest && typeof responseText === 'string') {
          try {
            const decoded =
              typeof FR.jsonDecode === 'function'
                ? FR.jsonDecode(responseText)
                : JSON.parse(responseText);
            if (Array.isArray(decoded)) {
              const grouped = new Map<number, string[]>();
              for (const y of toFetch) {
                grouped.set(y, []);
              }
              const normalized = normalizeAllowedDates(decoded, self._getEffectiveFormat());
              if (normalized) {
                for (const day of normalized) {
                  const dy = Number(day.slice(0, 4));
                  if (grouped.has(dy)) {
                    grouped.get(dy)!.push(day);
                  }
                }
              }
              for (const [y, list] of grouped.entries()) {
                self._allowedDatesYearCache.set(y, list);
              }
              const merged = self._mergeCachedAllowedDates();
              self.options.allowedDates = merged;
              if (self._pickerVm?.value?.setAllowedDates) {
                self._pickerVm.value.setAllowedDates(merged);
              }
            }
          } catch {
            // Ignore malformed response so user can retry on next panel interaction
          }
        }
        for (const y of toFetch) {
          if (self._allowedDatesPendingYears.get(y) === reqPromise) {
            self._allowedDatesPendingYears.delete(y);
          }
        }
        self._syncAllowedDatesLoadingState();
        resolveRequest();
      };

      for (const y of toFetch) {
        this._allowedDatesPendingYears.set(y, reqPromise);
      }
      this._syncAllowedDatesLoadingState();

      try {
        FR.ajax({
          type: 'POST',
          url: requestUrl,
          data: requestData,
          async: true,
          complete: (xhr: any, status?: string) => {
            if (status && status !== 'success' && status !== 'notmodified') {
              finish(undefined);
              return;
            }
            finish(typeof xhr?.responseText === 'string' ? xhr.responseText : undefined);
          },
          error: () => {
            finish(undefined);
          },
        });
      } catch {
        finish(undefined);
      }

      waiters.push(reqPromise);
      return Promise.all(waiters).then(() => undefined);
    },

    reloadAllowedDates: function (years?: number | number[]): Promise<void> {
      if (this.options?.allowedDatesFilterByDisplayYear && this._getValueType() !== 'time') {
        this._allowedDatesAutoYear = true;
      }
      this._allowedDatesYearCache.clear();
      this._allowedDatesPendingYears.clear();
      this._allowedDatesRequestVersion = (this._allowedDatesRequestVersion || 0) + 1;
      this._syncAllowedDatesLoadingState();
      const targetYears =
        typeof years === 'number'
          ? [years]
          : Array.isArray(years) && years.length > 0
          ? years
          : this._pickerVm?.value?.getDisplayedYears?.() || [new Date().getFullYear()];
      return this.loadAllowedDatesForYears(targetYears, true);
    },

    getAllowedDates: function (): string[] | null {
      this._syncAllowedDatesWithExternalParams();
      if (this._pickerVm?.value?.getAllowedDates) {
        return this._pickerVm.value.getAllowedDates();
      }
      const set = normalizeAllowedDates(this.options.allowedDates, this._getEffectiveFormat());
      return set ? Array.from(set) : null;
    },

    setAllowedDates: function (dates: string[] | string | null | undefined) {
      this._allowedDatesAutoYear = false;
      this._allowedDatesYearCache.clear();
      this._allowedDatesPendingYears.clear();
      this._allowedDatesRequestVersion = (this._allowedDatesRequestVersion || 0) + 1;
      this._syncAllowedDatesLoadingState();
      const normalized = normalizeAllowedDates(dates ?? null, this._getEffectiveFormat());
      this.options.allowedDates = normalized ? Array.from(normalized) : null;
      if (this._pickerVm?.value?.setAllowedDates) {
        this._pickerVm.value.setAllowedDates(this.options.allowedDates);
      }
    },

    doResize: function (size?: { width?: number; height?: number }) {
      if (FR.AntDateRangePicker.superclass && FR.AntDateRangePicker.superclass.doResize) {
        FR.AntDateRangePicker.superclass.doResize.call(this, size);
      }
      const w = size?.width ?? this.options.width;
      const h = size?.height ?? this.options.height;
      if (this.element && typeof this.element.css === 'function') {
        const cssObj: Record<string, any> = {};
        if (w && w > 0) cssObj.width = w;
        if (h && h > 0) cssObj.height = h;
        this.element.css(cssObj);
      }
      if (this._pickerVm?.value?.refreshLayout) {
        this._pickerVm.value.refreshLayout({ width: w, height: h });
      }
    },

    destroy: function () {
      if (this._destroyed) return;
      this._destroyed = true;
      if (this._cleanups) {
        for (const fn of this._cleanups) {
          try {
            fn();
          } catch {
            // ignore cleanup errors
          }
        }
        this._cleanups = [];
      }
      if (this._dualBinding) {
        this._dualBinding.cleanup();
        this._dualBinding = null;
      }
      if (this._vueApp) {
        try {
          this._vueApp.unmount();
        } catch {
          // ignore unmount errors
        }
        this._vueApp = null;
      }
      this._pickerVm = null;
      if (this._mountEl && this._mountEl.parentNode) {
        this._mountEl.parentNode.removeChild(this._mountEl);
      }
      this._mountEl = null;
      if (FR.AntDateRangePicker.superclass && FR.AntDateRangePicker.superclass.destroy) {
        FR.AntDateRangePicker.superclass.destroy.apply(this, arguments);
      }
    },
  });

  if (typeof $.shortcut === 'function') {
    $.shortcut(WIDGET_XTYPE, FR.AntDateRangePicker);
  }
  return true;
}
