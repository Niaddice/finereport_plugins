<template>
  <div
    ref="hostRef"
    v-show="visibleState"
    class="fr-ant-daterange-host"
    :class="[
      fitContainer ? 'fr-ant-daterange-host--fit' : 'fr-ant-daterange-host--fixed',
      {
        'fr-ant-daterange-host--no-icon': appearanceState.rightIconType === 'none',
        'fr-ant-daterange-host--label-inside': isLabelInside,
      },
    ]"
    :style="appearanceCssVars"
    :title="errorMessage || undefined"
    @input.capture="syncDateTextWidths"
    @keydown.capture="handleHostKeydown"
    @focusout="handleHostFocusOut"
  >
    <span
      v-if="hasLabel && !isLabelInside"
      class="fr-ant-daterange-label fr-ant-daterange-label--outside"
      :class="{ 'fr-ant-daterange-label--disabled': disabledState }"
    >
      <span class="fr-ant-daterange-label-text">{{ labelState }}</span>
    </span>
    <div
      class="fr-ant-daterange-picker-box"
      :class="{
        'fr-ant-daterange-picker-box--unified': hasUnifiedBox,
        'fr-ant-daterange-picker-box--inside-label': isLabelInside,
        'fr-ant-daterange-picker-box--focused': hasUnifiedBox && isBoxFocused,
        'fr-ant-daterange-picker-box--error': hasUnifiedBox && Boolean(errorMessage),
        'fr-ant-daterange-picker-box--disabled': hasUnifiedBox && disabledState,
      }"
      @click.self="togglePicker"
      @focusin="handlePickerBoxFocusIn"
      @focusout="handlePickerBoxFocusOut"
    >
      <span
        v-if="isLabelInside"
        class="fr-ant-daterange-label fr-ant-daterange-label--inside"
        :class="{ 'fr-ant-daterange-label--disabled': disabledState }"
      >
        <span class="fr-ant-daterange-label-text">{{ labelState }}</span>
      </span>
      <span
        v-if="hasLeftIcon"
        class="fr-ant-daterange-prefix"
        aria-hidden="true"
        @mousedown.prevent
        @click="togglePicker"
      >
        <span
          v-if="customLeftIcon"
          class="fr-ant-daterange-upload"
          :style="{ maskImage: customLeftIcon, WebkitMaskImage: customLeftIcon }"
        />
        <svg
          v-else
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="1.8"
          stroke-linecap="round"
          stroke-linejoin="round"
        >
          <rect x="3" y="5" width="18" height="16" rx="3" />
          <path d="M7 3v4m10-4v4M3 10h18" />
        </svg>
      </span>
      <ConfigProvider :locale="antLocale" prefix-cls="fr-ant" :theme="themeConfig">
        <!-- 1. Single + Time -->
        <TimePicker
          v-if="isSingleMode && resolvedValueType === 'time'"
          ref="pickerRef"
          :value="displaySingleValue"
          :open="openState"
          :disabled="disabledState"
          :allow-clear="allowClear"
          :format="dateFormat"
          :placeholder="effectiveStartPlaceholder"
          :status="errorMessage ? 'error' : ''"
          :get-popup-container="getPopupContainer"
          :popup-class-name="popupClassName"
          :popup-style="popupCssVars"
          :input-read-only="false"
          @openChange="handleOpenChange"
          @change="handleSinglePickerChange"
        >
          <template v-if="appearanceState.rightIconType !== 'none'" #suffixIcon>
            <component :is="renderSuffixIcon" />
          </template>
        </TimePicker>

        <!-- 2. Single + Date or DateTime -->
        <DatePicker
          v-else-if="isSingleMode"
          ref="pickerRef"
          :value="displaySingleValue"
          :open="openState"
          :disabled="disabledState"
          :allow-clear="allowClear"
          :format="dateFormat"
          :show-time="resolvedValueType === 'datetime' ? singleShowTimeConfig : false"
          :placeholder="effectiveStartPlaceholder"
          :disabled-date="isCalendarDateDisabled"
          :status="errorMessage ? 'error' : ''"
          :get-popup-container="getPopupContainer"
          :popup-class-name="popupClassName"
          :popup-style="popupCssVars"
          :input-read-only="false"
          @openChange="handleOpenChange"
          @panelChange="handleSinglePanelChange"
          @change="handleSinglePickerChange"
          @ok="handleSinglePickerOk"
        >
          <template v-if="appearanceState.rightIconType !== 'none'" #suffixIcon>
            <component :is="renderSuffixIcon" />
          </template>
        </DatePicker>

        <!-- 3. Range + Time -->
        <TimeRangePicker
          v-else-if="resolvedValueType === 'time'"
          ref="pickerRef"
          :value="displayRangeValue"
          :open="openState"
          :disabled="disabledState"
          :allow-clear="allowClear"
          :format="dateFormat"
          :placeholder="[effectiveStartPlaceholder, effectiveEndPlaceholder]"
          :status="errorMessage ? 'error' : ''"
          :get-popup-container="getPopupContainer"
          :popup-class-name="popupClassName"
          :popup-style="popupCssVars"
          :input-read-only="false"
          @openChange="handleOpenChange"
          @change="handleRangePickerChange"
          @ok="handleRangePickerOk"
        >
          <template #separator>
            <span class="fr-ant-daterange-separator">{{ appearanceState.separatorText }}</span>
          </template>
          <template v-if="appearanceState.rightIconType !== 'none'" #suffixIcon>
            <component :is="renderSuffixIcon" />
          </template>
        </TimeRangePicker>

        <!-- 4. Range + Date or DateTime -->
        <RangePicker
          v-else
          ref="pickerRef"
          :value="displayRangeValue"
          :open="openState"
          :disabled="disabledState"
          :allow-clear="allowClear"
          :format="dateFormat"
          :show-time="resolvedValueType === 'datetime' ? rangeShowTimeConfig : false"
          :placeholder="[effectiveStartPlaceholder, effectiveEndPlaceholder]"
          :disabled-date="isCalendarDateDisabled"
          :status="errorMessage ? 'error' : ''"
          :get-popup-container="getPopupContainer"
          :popup-class-name="popupClassName"
          :popup-style="popupCssVars"
          :panel-render="panelRenderFn"
          :input-read-only="false"
          @openChange="handleOpenChange"
          @panelChange="handleRangePanelChange"
          @calendarChange="handleCalendarChange"
          @change="handleRangePickerChange"
          @ok="handleRangePickerOk"
        >
          <template #separator>
            <span class="fr-ant-daterange-separator">{{ appearanceState.separatorText }}</span>
          </template>
          <template v-if="appearanceState.rightIconType !== 'none'" #suffixIcon>
            <component :is="renderSuffixIcon" />
          </template>
        </RangePicker>
      </ConfigProvider>
      <div
        v-if="errorMessage"
        class="fr-ant-daterange-error-tip"
        :class="{ 'fr-ant-daterange-error-tip--right': errorTipAlignRight }"
        role="alert"
      >
        {{ errorMessage }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, h, nextTick, onBeforeUnmount, onMounted, onUpdated, ref } from 'vue';
import {
  ConfigProvider, DatePicker, RangePicker, TimePicker, TimeRangePicker,
  legacyLogicalPropertiesTransformer, useStyleProvider,
} from 'ant-design-vue';
import zhCN from 'ant-design-vue/es/locale/zh_CN';
import dayjs, { type Dayjs } from 'dayjs';
import 'dayjs/locale/zh-cn';
import type {
  AppearanceConfig,
  DateRangePair,
  FirstDayOfWeek,
  LabelPosition,
  PresetItem,
  SelectionMode,
  SingleDateValue,
  StylePresetKey,
  ValueTypeMode,
} from '../types';
import { applyStylePreset, DEFAULT_APPEARANCE, resolveStylePreset } from '../utils/presets';
import {
  buildPresetItems,
  DEFAULT_DATE_FORMAT,
  DEFAULT_ENABLED_PRESETS,
  DEFAULT_TIME_FORMAT,
  formatLocalDate,
  getDayjsLocaleForWeekStart,
  isDateOutOfBounds,
  normalizeAllowedDates,
  normalizeFirstDayOfWeek,
  parseLocalDate,
  rangeEquals,
  resolveDefaultRange,
  resolveDefaultSingleValue,
  resolveEffectiveFormat,
  resolveValueType,
  validateDateRange,
  validateSingleValue,
} from '../utils/date';
import {
  computeControlMetrics,
  computePopupResponsivePlan,
  computeViewportClampDelta,
  detectElementScale,
  resolveFontSize,
  type PopupResponsivePlan,
} from '../utils/responsive';

dayjs.locale('zh-cn');

// Older Chromium drops entire Ant Design rules containing :where().
if (typeof CSS === 'undefined' || !CSS.supports?.('selector(:where(*))') || !CSS.supports('inset-block', '0')) {
  useStyleProvider({ hashPriority: 'high', transformers: [legacyLogicalPropertiesTransformer] });
}

export interface DateRangePickerProps {
  fontSize?: number;
  labelName?: string;
  labelPosition?: LabelPosition;
  selectionMode?: SelectionMode;
  valueType?: ValueTypeMode;
  initialRange?: DateRangePair;
  initialSingle?: SingleDateValue;
  disabled?: boolean;
  visible?: boolean;
  allowBlank?: boolean;
  allowClear?: boolean;
  errorMsg?: string;
  defaultStartDate?: string;
  defaultEndDate?: string;
  defaultQuickRange?: string;
  minDate?: string;
  maxDate?: string;
  allowedDates?: string[] | string | null;
  allowedDatesFilterByDisplayYear?: boolean;
  firstDayOfWeek?: FirstDayOfWeek;
  format?: string;
  showTime?: boolean;
  timeFormat?: string;
  appearance?: AppearanceConfig;
  enablePresets?: boolean;
  enabledPresets?: string;
  startPlaceholder?: string;
  endPlaceholder?: string;
  fitContainer?: boolean;
  instanceId?: string;
  onRequestAllowedYears?: (years: number[]) => void;
  onCommit?: (range: DateRangePair, prevRange: DateRangePair) => void;
  onSingleCommit?: (val: SingleDateValue, prevVal: SingleDateValue) => void;
  onSelecting?: (dates: [string | null, string | null]) => void;
  onClear?: () => void;
  onOpen?: () => void;
  onClose?: () => void;
}

const props = withDefaults(defineProps<DateRangePickerProps>(), {
  labelName: '',
  labelPosition: 'outside',
  selectionMode: 'range',
  valueType: undefined,
  initialRange: null,
  initialSingle: null,
  disabled: false,
  visible: true,
  allowBlank: true,
  allowClear: true,
  errorMsg: '',
  defaultStartDate: '',
  defaultEndDate: '',
  defaultQuickRange: '',
  minDate: '',
  maxDate: '',
  allowedDates: null,
  allowedDatesFilterByDisplayYear: false,
  firstDayOfWeek: 1,
  format: DEFAULT_DATE_FORMAT,
  showTime: false,
  timeFormat: DEFAULT_TIME_FORMAT,
  appearance: undefined,
  enablePresets: true,
  enabledPresets: DEFAULT_ENABLED_PRESETS,
  startPlaceholder: '开始日期',
  endPlaceholder: '结束日期',
  fitContainer: true,
  instanceId: 'default',
});

const isSingleMode = computed(() => props.selectionMode === 'single');
const resolvedValueType = computed<ValueTypeMode>(() =>
  resolveValueType(props.valueType, Boolean(props.showTime))
);
const dateFormat = computed(() =>
  resolveEffectiveFormat(props.format, resolvedValueType.value, props.timeFormat)
);
const normalizedFirstDayOfWeek = computed<FirstDayOfWeek>(() =>
  normalizeFirstDayOfWeek(props.firstDayOfWeek)
);
const antLocale = computed(() => {
  const localeName = getDayjsLocaleForWeekStart(normalizedFirstDayOfWeek.value);
  const baseDatePicker = zhCN.DatePicker!;
  const baseCalendar = zhCN.Calendar || baseDatePicker;
  return {
    ...zhCN,
    DatePicker: {
      ...baseDatePicker,
      lang: { ...baseDatePicker.lang, locale: localeName },
    },
    Calendar: {
      ...baseCalendar,
      lang: { ...baseCalendar.lang, locale: localeName },
    },
  };
});

const effectiveStartPlaceholder = computed(() => {
  if (props.startPlaceholder && props.startPlaceholder !== '开始日期') {
    return props.startPlaceholder;
  }
  if (resolvedValueType.value === 'time') {
    return isSingleMode.value ? '选择时间' : '开始时间';
  }
  return isSingleMode.value ? '选择日期' : '开始日期';
});

const effectiveEndPlaceholder = computed(() => {
  if (props.endPlaceholder && props.endPlaceholder !== '结束日期') {
    return props.endPlaceholder;
  }
  return resolvedValueType.value === 'time' ? '结束时间' : '结束日期';
});

const rangeShowTimeConfig = computed(() => {
  const tf = (props.timeFormat || DEFAULT_TIME_FORMAT).trim() || DEFAULT_TIME_FORMAT;
  return {
    format: tf,
    defaultValue: [dayjs('00:00:00', 'HH:mm:ss'), dayjs('23:59:59', 'HH:mm:ss')],
  };
});

const singleShowTimeConfig = computed(() => {
  const tf = (props.timeFormat || DEFAULT_TIME_FORMAT).trim() || DEFAULT_TIME_FORMAT;
  return {
    format: tf,
    defaultValue: dayjs('00:00:00', 'HH:mm:ss'),
  };
});

function positiveSize(value: number | undefined, fallback: number): number {
  return value && Number.isFinite(value) && value > 0 ? value : fallback;
}

function emLength(value: string, signed = false): string {
  const match = /^(-?\d*\.?\d+)(?:em)?$/i.exec(value.trim());
  if (!match || (!signed && match[1].startsWith('-')) || !Number.isFinite(Number(match[1]))) return '';
  return Number(match[1]) === 0 ? '0' : match[1] + 'em';
}

// Legacy numbers use pixel sizing. Editor and API strings are relative to the styled element.
function borderLength(raw: string | number | undefined, fallback: string | number): string | number {
  if (typeof raw === 'number') return Number.isFinite(raw) ? Math.max(0, raw) : fallback;
  if (typeof raw !== 'string') return fallback;
  const value = raw.trim();
  if (/^\d{1,9}px$/i.test(value)) return parseInt(value, 10);
  const em = emLength(value);
  return em === '0' ? '0em' : em || fallback;
}

function borderCss(length: string | number): string {
  return typeof length === 'number' ? `${length}px` : length;
}

// Ant Design theme tokens require numeric pixels, while CSS can use the em lengths directly.
function borderPixels(length: string | number, fontSize: number): number {
  return typeof length === 'number' ? length : parseFloat(length) * fontSize;
}

function spacing(raw: string, margin: boolean): string {
  const values = raw.trim().toLowerCase().split(/\s+/);
  if (values.length > 4) return '';
  const lengths = values.map(value => {
    if (margin && value === 'auto') return value;
    if (!margin && value.startsWith('-')) return '';
    // Retain explicit units from existing templates.
    if (/^-?\d*\.?\d+(px|rem|%|vw|vh)$/.test(value)) return value;
    return emLength(value, margin);
  });
  return lengths.every(Boolean) ? lengths.join(' ') : '';
}

function shadowOpacity(value: number | undefined, fallback: number): number {
  return typeof value === 'number' && Number.isFinite(value) ? Math.max(0, Math.min(100, Math.round(value))) : fallback;
}

function shadowColor(value: string | undefined, fallback: string): string {
  return typeof value === 'string' && /^#[0-9a-f]{6}$/i.test(value.trim()) ? value.trim() : fallback;
}

function normalizeAppearance(raw?: AppearanceConfig): Required<AppearanceConfig> {
  const base =
    raw?.stylePreset && raw.stylePreset !== 'default' && raw.stylePreset !== 'custom'
      ? resolveStylePreset(raw.stylePreset)
      : DEFAULT_APPEARANCE;
  const width = raw?.dateWidth?.trim().toLowerCase() || '';
  return {
    stylePreset: raw?.stylePreset || base.stylePreset,
    borderStyle: raw?.borderStyle || base.borderStyle,
    borderWidth: borderLength(raw?.borderWidth, base.borderWidth),
    borderColor: raw?.borderColor || base.borderColor,
    hoverBorderColor: raw?.hoverBorderColor || base.hoverBorderColor,
    focusBorderColor: raw?.focusBorderColor || base.focusBorderColor,
    borderRadius: borderLength(raw?.borderRadius, base.borderRadius),
    backgroundColor: raw?.backgroundColor || base.backgroundColor,
    textColor: raw?.textColor || base.textColor,
    labelColor: raw?.labelColor?.trim() ?? base.labelColor,
    labelBold: raw?.labelBold ?? base.labelBold,
    labelFontSize: raw?.labelFontSize ?? base.labelFontSize,
    labelMargin: spacing(raw?.labelMargin ?? base.labelMargin, true),
    iconGap: emLength(raw?.iconGap ?? base.iconGap),
    separatorGap: emLength(raw?.separatorGap ?? base.separatorGap),
    controlPadding: spacing(raw?.controlPadding ?? base.controlPadding, false),
    dateColor: raw?.dateColor?.trim() ?? base.dateColor,
    dateFontSize: raw?.dateFontSize ?? base.dateFontSize,
    dateWidth: width === 'auto' || (/^\d*\.?\d+(px|rem|em)$/.test(width) && parseFloat(width) > 0) ? width : '',
    dateMargin: spacing(raw?.dateMargin ?? base.dateMargin, true),
    leftIconCustom: raw?.leftIconCustom ?? base.leftIconCustom,
    fontWeight: raw?.fontWeight || base.fontWeight,
    controlFontSize: typeof raw?.controlFontSize === 'string' ? raw.controlFontSize : base.controlFontSize,
    minFontSize: positiveSize(raw?.minFontSize, base.minFontSize),
    maxFontSize: positiveSize(raw?.maxFontSize, base.maxFontSize),
    leftIconType: raw?.leftIconType || base.leftIconType,
    leftIconColor: raw?.leftIconColor?.trim() ?? base.leftIconColor,
    rightIconType: raw?.rightIconType || base.rightIconType,
    rightIconColor: raw?.rightIconColor?.trim() ?? base.rightIconColor,
    rightIconCustom: raw?.rightIconCustom !== undefined ? raw.rightIconCustom : base.rightIconCustom,
    separatorText: raw?.separatorText !== undefined ? raw.separatorText : base.separatorText,
    separatorColor: raw?.separatorColor?.trim() ?? base.separatorColor,

    popupBorderStyle: raw?.popupBorderStyle ?? base.popupBorderStyle,
    popupDateGap: emLength(raw?.popupDateGap ?? base.popupDateGap),
    popupPresetGap: emLength(raw?.popupPresetGap ?? base.popupPresetGap),
    popupPadding: spacing(raw?.popupPadding ?? base.popupPadding, false),
    popupHeaderFontSize: raw?.popupHeaderFontSize ?? base.popupHeaderFontSize,
    popupHeaderBold: raw?.popupHeaderBold ?? base.popupHeaderBold,
    popupDateFontSize: raw?.popupDateFontSize ?? base.popupDateFontSize,
    popupPresetFontSize: raw?.popupPresetFontSize ?? base.popupPresetFontSize,
    popupPresetBold: raw?.popupPresetBold ?? base.popupPresetBold,
    popupBgColor: raw?.popupBgColor || base.popupBgColor,
    popupBorderColor: raw?.popupBorderColor || base.popupBorderColor,
    popupBorderWidth: borderLength(raw?.popupBorderWidth, base.popupBorderWidth),
    popupBorderRadius: borderLength(raw?.popupBorderRadius, base.popupBorderRadius),
    controlShadow: raw?.controlShadow || base.controlShadow,
    controlShadowColor: shadowColor(raw?.controlShadowColor, base.controlShadowColor),
    controlShadowOpacity: shadowOpacity(raw?.controlShadowOpacity, base.controlShadowOpacity),
    controlShadowOffsetX: emLength(String(raw?.controlShadowOffsetX ?? ''), true) || base.controlShadowOffsetX,
    controlShadowOffsetY: emLength(String(raw?.controlShadowOffsetY ?? ''), true) || base.controlShadowOffsetY,
    controlShadowBlur: emLength(String(raw?.controlShadowBlur ?? '')) || base.controlShadowBlur,
    controlShadowSpread: emLength(String(raw?.controlShadowSpread ?? ''), true) || base.controlShadowSpread,
    controlShadowInset: raw?.controlShadowInset === true,
    popupShadow: raw?.popupShadow || base.popupShadow,
    popupShadowColor: shadowColor(raw?.popupShadowColor, base.popupShadowColor),
    popupShadowOpacity: shadowOpacity(raw?.popupShadowOpacity, base.popupShadowOpacity),
    popupShadowOffsetX: emLength(String(raw?.popupShadowOffsetX ?? ''), true) || base.popupShadowOffsetX,
    popupShadowOffsetY: emLength(String(raw?.popupShadowOffsetY ?? ''), true) || base.popupShadowOffsetY,
    popupShadowBlur: emLength(String(raw?.popupShadowBlur ?? '')) || base.popupShadowBlur,
    popupShadowSpread: emLength(String(raw?.popupShadowSpread ?? ''), true) || base.popupShadowSpread,
    popupShadowInset: raw?.popupShadowInset === true,
    popupHeaderBgColor: raw?.popupHeaderBgColor || base.popupHeaderBgColor,
    popupHeaderTextColor: raw?.popupHeaderTextColor?.trim() ?? base.popupHeaderTextColor,
    popupTextColor: raw?.popupTextColor || base.popupTextColor,
    popupMutedTextColor: raw?.popupMutedTextColor || base.popupMutedTextColor,
    popupAvailableTextColor:
      typeof raw?.popupAvailableTextColor === 'string'
        ? raw.popupAvailableTextColor.trim()
        : base.popupAvailableTextColor,
    popupAvailableBgColor:
      typeof raw?.popupAvailableBgColor === 'string' && raw.popupAvailableBgColor.trim() !== ''
        ? raw.popupAvailableBgColor.trim()
        : base.popupAvailableBgColor,
    popupDisabledTextColor:
      typeof raw?.popupDisabledTextColor === 'string'
        ? raw.popupDisabledTextColor.trim()
        : base.popupDisabledTextColor,
    popupAvailableBold:
      raw?.popupAvailableBold === 'on' ||
      raw?.popupAvailableBold === 'off' ||
      raw?.popupAvailableBold === 'auto'
        ? raw.popupAvailableBold
        : base.popupAvailableBold,
    popupDividerColor: raw?.popupDividerColor || base.popupDividerColor,
    popupFontSize: typeof raw?.popupFontSize === 'string' && /^1[1-8]$/.test(raw.popupFontSize.trim())
      ? Number(raw.popupFontSize) : raw?.popupFontSize ?? base.popupFontSize,
    popupMinFontSize: positiveSize(raw?.popupMinFontSize, base.popupMinFontSize),
    popupMaxFontSize: positiveSize(raw?.popupMaxFontSize, base.popupMaxFontSize),
    popupSelectedBgColor: raw?.popupSelectedBgColor || base.popupSelectedBgColor,
    popupSelectedTextColor: raw?.popupSelectedTextColor || base.popupSelectedTextColor,
    popupInRangeBgColor: raw?.popupInRangeBgColor || base.popupInRangeBgColor,
    popupHoverBgColor: raw?.popupHoverBgColor || base.popupHoverBgColor,
    popupTodayBorderColor: raw?.popupTodayBorderColor || base.popupTodayBorderColor,
    popupCellRadius: borderLength(raw?.popupCellRadius, base.popupCellRadius),
    popupPresetBgColor: raw?.popupPresetBgColor || base.popupPresetBgColor,
    popupPresetTextColor: raw?.popupPresetTextColor?.trim() ?? base.popupPresetTextColor,
    popupPresetActiveBgColor: raw?.popupPresetActiveBgColor || base.popupPresetActiveBgColor,
    popupPresetActiveTextColor: raw?.popupPresetActiveTextColor || base.popupPresetActiveTextColor,
    popupPresetWidth: typeof raw?.popupPresetWidth === 'number' ? raw.popupPresetWidth : base.popupPresetWidth,
  };
}

const appearanceState = ref<Required<AppearanceConfig>>(normalizeAppearance(props.appearance));
const hostBoxSize = ref<{ width: number; height: number }>({ width: 0, height: 0 });
const errorTipAlignRight = ref(false);
const popupPlan = ref<PopupResponsivePlan>({
  stackedPresets: false,
  stackPanels: false,
  scale: 1,
  maxWidth: 1200,
  maxHeight: 800,
});
const popupClamped = ref(false);

const viewport = ref({ width: window.innerWidth, height: window.innerHeight });
function updateViewport() {
  viewport.value = { width: window.innerWidth, height: window.innerHeight };
}

const controlMetrics = computed(() => {
  const a = appearanceState.value;
  return computeControlMetrics({
    width: hostBoxSize.value.width,
    height: hostBoxSize.value.height,
    fontSize: resolveFontSize(a.controlFontSize, viewport.value, a.minFontSize, a.maxFontSize) ?? props.fontSize,
    isSingleMode: isSingleMode.value,
    isDateTime: resolvedValueType.value === 'datetime',
    hasLabel: hasLabel.value,
    borderWidth: typeof a.borderWidth === 'number' ? a.borderWidth : undefined,
    borderRadius: typeof a.borderRadius === 'number' ? a.borderRadius : undefined,
  });
});

function popupSize(value: string | number, fallback: number): number {
  const a = appearanceState.value;
  if (typeof value === 'number') return positiveSize(value, fallback);
  // Resolve em against the visible base, then compensate for the panel transform once.
  const scale = popupPlan.value.scale;
  const size = resolveFontSize(value, viewport.value, a.popupMinFontSize, a.popupMaxFontSize, fallback * scale);
  return size === undefined ? fallback : size / scale;
}

const popupFontSize = computed(() =>
  popupSize(appearanceState.value.popupFontSize, controlMetrics.value.fontSize / popupPlan.value.scale)
);

const appearanceCssVars = computed<Record<string, string>>(() => {
  const a = appearanceState.value;
  const m = controlMetrics.value;
  // Only legacy numeric lengths use height scaling. CSS resolves em from the control font.
  const width = typeof a.borderWidth === 'number' ? m.borderWidth : a.borderWidth;
  const radius = typeof a.borderRadius === 'number' ? m.borderRadius : a.borderRadius;
  const noBorder = a.borderStyle === 'none' || width === 0 || width === '0em';
  const fontWeightVal = a.fontWeight === 'bold' ? '700' : a.fontWeight === 'semibold' ? '600' : '400';
  const fontSize = (size: string) =>
    resolveFontSize(size, viewport.value, a.minFontSize, a.maxFontSize, m.fontSize) ?? m.fontSize;
  const em = (pixels: number) => `${pixels / m.fontSize}em`;
  const shadow = resolveShadowCss(a, 'controlShadow');
  const ring = '0 0 0 2px rgba(22, 119, 255, 0.12)';
  return {
    '--fr-adr-control-shadow': shadow,
    '--fr-adr-focused-shadow': shadow === 'none' ? ring : `${ring}, ${shadow}`,
    '--fr-adr-border-style': noBorder ? 'none' : a.borderStyle,
    '--fr-adr-border-width': noBorder ? '0px' : borderCss(width),
    '--fr-adr-border-color': a.borderColor,
    '--fr-adr-hover-border-color': noBorder ? 'transparent' : a.hoverBorderColor,
    '--fr-adr-focus-border-color': noBorder ? 'transparent' : a.focusBorderColor,
    '--fr-adr-border-radius': borderCss(radius),
    '--fr-adr-bg-color': a.backgroundColor,
    '--fr-adr-text-color': a.textColor,
    '--fr-adr-label-color': a.labelColor || a.textColor,
    '--fr-adr-label-size': `${fontSize(a.labelFontSize)}px`,
    '--fr-adr-label-weight': a.labelBold ? '700' : '400',
    '--fr-adr-label-margin': a.labelMargin || `0 ${em(m.gap)} 0 0`,
    '--fr-adr-padding': a.controlPadding || `0 ${em(m.padX)}`,
    '--fr-adr-date-color': a.dateColor || a.textColor,
    '--fr-adr-date-size': `${fontSize(a.dateFontSize)}px`,
    '--fr-adr-date-width': a.dateWidth || 'auto',
    '--fr-adr-date-track': a.dateWidth && a.dateWidth !== 'auto' ? a.dateWidth : 'max-content',
    '--fr-adr-date-margin': a.dateMargin || '0',
    '--fr-adr-font-weight': fontWeightVal,
    '--fr-adr-left-icon-color': a.leftIconColor || a.textColor,
    '--fr-adr-icon-color': a.rightIconColor || a.textColor,
    '--fr-adr-separator-color': a.separatorColor || a.textColor,
    '--fr-adr-font-size': `${m.fontSize}px`,
    '--fr-adr-sep-font-size': `${m.sepFontSize}px`,
    '--fr-adr-icon-size': `${m.iconSize}px`,
    '--fr-adr-pad-x': em(m.padX),
    '--fr-adr-sep-pad-x': a.separatorGap || em(m.sepPadX),
    '--fr-adr-gap': a.iconGap || em(m.gap),
    '--fr-adr-suffix-gap': a.iconGap || '0.285714em',
  };
});

function resolveShadowCss(a: Required<AppearanceConfig>, key: 'controlShadow' | 'popupShadow'): string {
  const preset = a[key];
  if (preset === 'custom') {
    const rgb = parseInt(a[`${key}Color`].slice(1), 16);
    const color = `rgba(${rgb >> 16}, ${(rgb >> 8) & 255}, ${rgb & 255}, ${a[`${key}Opacity`] / 100})`;
    const inset = a[`${key}Inset`] ? 'inset ' : '';
    return inset + [a[`${key}OffsetX`], a[`${key}OffsetY`], a[`${key}Blur`], a[`${key}Spread`], color].join(' ');
  }
  if (preset === 'none') return 'none';
  if (preset === 'light') return '0 2px 8px rgba(0, 0, 0, 0.10)';
  if (preset === 'strong') return '0 12px 32px rgba(0, 0, 0, 0.22), 0 4px 12px rgba(0, 0, 0, 0.14)';
  if (preset !== 'default' && key === 'controlShadow') return 'none';
  return '0 6px 16px 0 rgba(0, 0, 0, 0.08), 0 3px 6px -4px rgba(0, 0, 0, 0.12), 0 9px 28px 8px rgba(0, 0, 0, 0.05)';
}

const popupCssVars = computed<Record<string, string>>(() => {
  const a = appearanceState.value;
  const font = popupFontSize.value;
  const dateSize = popupSize(a.popupDateFontSize, font);
  return {
    '--fr-adr-popup-border-style': a.popupBorderStyle,
    '--fr-adr-popup-date-gap': a.popupDateGap || '0.571429em',
    '--fr-adr-popup-preset-gap': a.popupPresetGap || '0.142857em',
    '--fr-adr-popup-padding': a.popupPadding || '0',
    '--fr-adr-popup-header-size': `${popupSize(a.popupHeaderFontSize, font)}px`,
    '--fr-adr-popup-header-weight': a.popupHeaderBold ? '700' : '400',
    '--fr-adr-popup-date-size': `${dateSize}px`,
    '--fr-adr-popup-preset-size': `${popupSize(a.popupPresetFontSize, font)}px`,
    '--fr-adr-popup-preset-weight': a.popupPresetBold ? '700' : '400',
    '--fr-adr-popup-bg': a.popupBgColor,
    '--fr-adr-popup-border-color': a.popupBorderColor,
    '--fr-adr-popup-border-width': borderCss(a.popupBorderWidth),
    '--fr-adr-popup-radius': borderCss(a.popupBorderRadius),
    '--fr-adr-popup-shadow': resolveShadowCss(a, 'popupShadow'),
    '--fr-adr-popup-header-bg': a.popupHeaderBgColor,
    '--fr-adr-popup-header-text': a.popupHeaderTextColor || a.popupTextColor,
    '--fr-adr-popup-text': a.popupTextColor,
    '--fr-adr-popup-muted-text': a.popupMutedTextColor,
    '--fr-adr-popup-available-text': a.popupAvailableTextColor || a.popupTextColor,
    '--fr-adr-popup-available-bg': a.popupAvailableBgColor || 'transparent',
    '--fr-adr-popup-disabled-text': a.popupDisabledTextColor || a.popupMutedTextColor,
    '--fr-adr-popup-disabled-opacity': a.popupDisabledTextColor ? '1' : '0.42',
    '--fr-adr-popup-divider': a.popupDividerColor,
    '--fr-adr-popup-font-size': `${popupFontSize.value}px`,
    '--fr-adr-popup-cell-height': `${Math.max(24, dateSize * 1.72)}px`,
    '--fr-adr-popup-selected-bg': a.popupSelectedBgColor,
    '--fr-adr-popup-selected-text': a.popupSelectedTextColor,
    '--fr-adr-popup-in-range-bg': a.popupInRangeBgColor,
    '--fr-adr-popup-hover-bg': a.popupHoverBgColor,
    '--fr-adr-popup-today-border': a.popupTodayBorderColor,
    '--fr-adr-popup-cell-radius': borderCss(a.popupCellRadius),
    '--fr-adr-popup-preset-bg': a.popupPresetBgColor,
    '--fr-adr-popup-preset-text': a.popupPresetTextColor || a.popupTextColor,
    '--fr-adr-popup-preset-active-bg': a.popupPresetActiveBgColor,
    '--fr-adr-popup-preset-active-text': a.popupPresetActiveTextColor,
    '--fr-adr-popup-preset-width': `${a.popupPresetWidth}px`,
    '--fr-adr-popup-scale': String(popupPlan.value.scale),
    '--fr-adr-popup-max-width': `${popupPlan.value.maxWidth}px`,
    '--fr-adr-popup-max-height': `${popupPlan.value.maxHeight}px`,
  };
});

const themeConfig = computed(() => {
  const a = appearanceState.value;
  return {
    token: {
      colorPrimary: a.popupSelectedBgColor || a.focusBorderColor || '#1677ff',
      colorPrimaryHover: a.hoverBorderColor || '#4096ff',
      colorBorder: a.borderColor || '#d9d9d9',
      colorBgContainer: a.backgroundColor || '#ffffff',
      colorBgElevated: a.popupBgColor || '#ffffff',
      colorText: a.popupTextColor || '#262626',
      colorTextHeading: a.popupHeaderTextColor || a.popupTextColor,
      colorTextDescription: a.popupMutedTextColor || '#8c8c8c',
      colorIcon: a.popupMutedTextColor || '#8c8c8c',
      colorSplit: a.popupDividerColor || '#f0f0f0',
      controlItemBgActive: a.popupInRangeBgColor || '#e6f4ff',
      controlItemBgHover: a.popupHoverBgColor || '#f5f5f5',
      borderRadius: typeof a.borderRadius === 'number' ? controlMetrics.value.borderRadius
        : borderPixels(a.borderRadius, controlMetrics.value.fontSize),
      borderRadiusLG: borderPixels(a.popupBorderRadius, popupFontSize.value),
      borderRadiusSM: borderPixels(a.popupCellRadius, popupSize(a.popupDateFontSize, popupFontSize.value)),
      fontSize: popupFontSize.value,
      controlHeight: 32,
      motionDurationMid: '0.2s',
    },
  };
});

function isImageUrl(val: string): boolean {
  if (!val) return false;
  const v = val.trim();
  return (
    /^https?:\/\//i.test(v) ||
    /^data:image\//i.test(v) ||
    v.startsWith('/') ||
    v.endsWith('.png') ||
    v.endsWith('.svg')
  );
}

function renderSuffixIcon() {
  const a = appearanceState.value;
  if (a.rightIconType === 'custom' && isImageUrl(a.rightIconCustom)) {
    return h('span', { class: 'fr-ant-daterange-suffix', 'aria-hidden': 'true' }, [
      h('img', { src: a.rightIconCustom, alt: '' }),
    ]);
  }
  if (a.rightIconType === 'custom' && a.rightIconCustom) {
    return h('span', { class: 'fr-ant-daterange-suffix', 'aria-hidden': 'true' }, a.rightIconCustom);
  }
  if (
    a.rightIconType === 'clock' ||
    (resolvedValueType.value === 'time' && a.rightIconType === 'calendar')
  ) {
    return h('span', { class: 'fr-ant-daterange-suffix', 'aria-hidden': 'true' }, [
      h(
        'svg',
        {
          viewBox: '0 0 16 16',
          fill: 'none',
          stroke: 'currentColor',
          'stroke-width': '1.4',
          'stroke-linecap': 'round',
          'stroke-linejoin': 'round',
        },
        [h('circle', { cx: '8', cy: '8', r: '6.2' }), h('path', { d: 'M8 4.5V8l2.5 1.5' })]
      ),
    ]);
  }
  if (a.rightIconType === 'down') {
    return h('span', { class: 'fr-ant-daterange-suffix', 'aria-hidden': 'true' }, [
      h(
        'svg',
        {
          viewBox: '0 0 16 16',
          fill: 'none',
          stroke: 'currentColor',
          'stroke-width': '1.6',
          'stroke-linecap': 'round',
          'stroke-linejoin': 'round',
        },
        [h('path', { d: 'M4 6l4 4 4-4' })]
      ),
    ]);
  }
  if (a.stylePreset === 'zigongsi_1' && a.rightIconType === 'calendar') {
    return h('span', { class: 'fr-ant-daterange-suffix', 'aria-hidden': 'true' }, [
      h('svg', { viewBox: '0 0 24 24', fill: 'currentColor' }, [
        h('path', {
          'fill-rule': 'evenodd',
          d: 'M3 2.2H21A2.4 2.4 0 0 1 23.4 4.6V21A2.4 2.4 0 0 1 21 23.4H3A2.4 2.4 0 0 1 0.6 21V4.6A2.4 2.4 0 0 1 3 2.2ZM2.8 4.4H21.2V8.8H2.8V4.4ZM5.5 12.6H9.3A1.1 1.1 0 0 1 9.3 14.8H5.5A1.1 1.1 0 0 1 5.5 12.6ZM14.7 12.6H18.5A1.1 1.1 0 0 1 18.5 14.8H14.7A1.1 1.1 0 0 1 14.7 12.6ZM5.5 17.2H9.3A1.1 1.1 0 0 1 9.3 19.4H5.5A1.1 1.1 0 0 1 5.5 17.2ZM14.7 17.2H18.5A1.1 1.1 0 0 1 18.5 19.4H14.7A1.1 1.1 0 0 1 14.7 17.2Z',
        }),
        h('rect', { x: '5.8', y: '0.2', width: '2.3', height: '6.2', rx: '1.15' }),
        h('rect', { x: '15.9', y: '0.2', width: '2.3', height: '6.2', rx: '1.15' }),
      ]),
    ]);
  }
  return h('span', { class: 'fr-ant-daterange-suffix', 'aria-hidden': 'true' }, [
    h(
      'svg',
      {
        viewBox: '0 0 16 16',
        fill: 'none',
        stroke: 'currentColor',
        'stroke-width': '1.3',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round',
      },
      [
        h('rect', { x: '2', y: '3', width: '12', height: '11', rx: '1.8' }),
        h('path', { d: 'M2 6.5h12M5.2 1.8v2.4M10.8 1.8v2.4' }),
      ]
    ),
  ]);
}

const hostRef = ref<HTMLElement | null>(null);
const pickerRef = ref<any>(null);

const committedRange = ref<DateRangePair>(props.initialRange ? [...props.initialRange] : null);
const committedSingle = ref<SingleDateValue>(props.initialSingle ?? null);
const editingRange = ref<[Dayjs | null, Dayjs | null] | null>(null);
const openState = ref(false);
const pickerBoxFocused = ref(false);
const isBoxFocused = computed(() => pickerBoxFocused.value || openState.value);
const disabledState = ref(props.disabled);
const visibleState = ref(props.visible);
const labelState = ref((props.labelName || '').trim());
const labelPositionState = ref<LabelPosition>(props.labelPosition === 'inside' ? 'inside' : 'outside');
const hasLabel = computed(() => labelState.value.length > 0);
const isLabelInside = computed(() => hasLabel.value && labelPositionState.value === 'inside');
const customLeftIcon = computed(() => {
  const { leftIconType, leftIconCustom } = appearanceState.value;
  if (leftIconType !== 'custom' || !/^data:image\/(png|svg\+xml);base64,[A-Za-z0-9+/]+=*$/.test(leftIconCustom)) return '';
  return `url("${leftIconCustom}")`;
});
const hasLeftIcon = computed(() => appearanceState.value.leftIconType === 'calendar' || !!customLeftIcon.value);
const hasUnifiedBox = computed(() => isLabelInside.value || hasLeftIcon.value || !!appearanceState.value.controlPadding);
const errorMessage = ref('');
const manualInputDirty = ref(false);
const manualInputError = ref('');
let commitNotifyDepth = 0;
const presetRefreshTick = ref(0);
const allowedDatesState = ref<string[] | string | null | undefined>(props.allowedDates);
const allowedDatesLoading = ref(false);
const activePanelYears = ref<number[]>([]);
const allowedDatesSet = computed<Set<string> | null>(() =>
  normalizeAllowedDates(allowedDatesState.value, dateFormat.value)
);

const popupClassName = computed(() => {
  const classes = [
    'fr-ant-daterange-dropdown',
    `fr-ant-daterange-dropdown--${props.instanceId}`,
  ];
  if (popupPlan.value.stackedPresets) {
    classes.push('fr-ant-daterange-dropdown--stacked-presets');
  }
  if (popupPlan.value.stackPanels) {
    classes.push('fr-ant-daterange-dropdown--stacked-panels');
  }
  if (popupPlan.value.scale !== 1) {
    classes.push('fr-ant-daterange-dropdown--scaled');
  }
  if (typeof appearanceState.value.popupFontSize === 'string') {
    classes.push('fr-ant-daterange-dropdown--custom-font');
  }
  if (popupClamped.value || popupPlan.value.scale !== 1) {
    classes.push('fr-ant-daterange-dropdown--no-arrow');
  }
  const availableBold = appearanceState.value.popupAvailableBold;
  const boldAvailable =
    availableBold === 'on' ||
    (availableBold !== 'off' &&
      (appearanceState.value.stylePreset === 'quanfeng_gaoguan' || allowedDatesSet.value !== null));
  if (boldAvailable) {
    classes.push('fr-ant-daterange-dropdown--bold-available');
  }
  if (allowedDatesLoading.value) {
    classes.push('fr-ant-daterange-dropdown--loading');
  }
  return classes.join(' ');
});

function pairToDayjs(pair: DateRangePair): [Dayjs, Dayjs] | undefined {
  if (!pair) return undefined;
  const vt = resolvedValueType.value;
  const s = parseLocalDate(pair[0], dateFormat.value, vt === 'datetime' ? 'start' : undefined, vt);
  const e = parseLocalDate(pair[1], dateFormat.value, vt === 'datetime' ? 'end' : undefined, vt);
  if (!s || !e) return undefined;
  return [s, e];
}

const displayRangeValue = computed<[Dayjs, Dayjs] | undefined>(() => {
  if (editingRange.value && editingRange.value[0] && editingRange.value[1]) {
    return [editingRange.value[0], editingRange.value[1]];
  }
  return pairToDayjs(committedRange.value);
});

const displaySingleValue = computed<Dayjs | undefined>(() => {
  if (!committedSingle.value) return undefined;
  const vt = resolvedValueType.value;
  const d = parseLocalDate(committedSingle.value, dateFormat.value, vt === 'datetime' ? 'start' : undefined, vt);
  return d || undefined;
});

const presetItems = computed<PresetItem[]>(() => {
  if (isSingleMode.value || resolvedValueType.value === 'time') {
    return [];
  }
  void presetRefreshTick.value;
  return buildPresetItems(
    props.enabledPresets,
    props.minDate,
    props.maxDate,
    dateFormat.value,
    dayjs(),
    resolvedValueType.value === 'datetime',
    allowedDatesSet.value,
    normalizedFirstDayOfWeek.value
  );
});

let portalEl: HTMLElement | null = null;
function getPopupContainer(): HTMLElement {
  if (typeof document === 'undefined') {
    return {} as HTMLElement;
  }
  if (!portalEl || !document.body.contains(portalEl)) {
    let existing = document.getElementById('fr-ant-daterange-portal');
    if (!existing) {
      existing = document.createElement('div');
      existing.id = 'fr-ant-daterange-portal';
      existing.className = 'fr-ant-daterange-portal';
      document.body.appendChild(existing);
    }
    portalEl = existing;
  }
  return portalEl;
}

function isCalendarDateDisabled(current: Dayjs): boolean {
  if (!current) return false;
  return isDateOutOfBounds(
    current,
    props.minDate,
    props.maxDate,
    dateFormat.value,
    resolvedValueType.value,
    allowedDatesSet.value
  );
}

function isPresetActive(item: PresetItem): boolean {
  return rangeEquals(committedRange.value, item.range);
}

const panelRenderFn = computed(() => {
  if (!props.enablePresets || presetItems.value.length === 0) {
    return undefined;
  }
  return (panelNode: any) =>
    h('div', { class: 'fr-ant-daterange-panel-wrapper' }, [
      h('div', { class: 'fr-ant-daterange-presets-shell' }, [
        h(
          'div',
          {
            class: 'fr-ant-daterange-presets',
            role: 'listbox',
            'aria-label': '快捷日期范围',
          },
          presetItems.value.map((item) =>
            h(
              'button',
              {
                key: item.key,
                type: 'button',
                class: [
                  'fr-ant-daterange-preset-btn',
                  { 'fr-ant-daterange-preset-btn--active': isPresetActive(item) },
                ],
                disabled: item.disabled,
                onMousedown: (e: MouseEvent) => e.preventDefault(),
                onClick: () => handlePresetClick(item),
              },
              item.label
            )
          )
        ),
      ]),
      h('div', { class: 'fr-ant-daterange-calendar-slot' }, [panelNode]),
    ]);
});

function clearManualInputState() {
  manualInputDirty.value = false;
  manualInputError.value = '';
}

function markManualInputError(message: string) {
  manualInputDirty.value = true;
  manualInputError.value = message || errorMessage.value;
}

function notifyCommit(fn: () => void) {
  commitNotifyDepth += 1;
  try {
    fn();
  } finally {
    commitNotifyDepth -= 1;
  }
}

function commitRange(next: DateRangePair, fireCallbacks = true): boolean {
  const check = validateDateRange(next, {
    format: dateFormat.value,
    valueType: resolvedValueType.value,
    timeFormat: props.timeFormat,
    minDate: props.minDate,
    maxDate: props.maxDate,
    allowedDates: allowedDatesSet.value,
    allowBlank: props.allowBlank,
    errorMsg: props.errorMsg,
  });

  if (!check.valid) {
    errorMessage.value = check.errorMsg;
    return false;
  }

  const prev = committedRange.value ? ([...committedRange.value] as [string, string]) : null;
  errorMessage.value = '';
  clearManualInputState();
  editingRange.value = null;
  committedRange.value = check.normalized;

  if (fireCallbacks && !rangeEquals(prev, check.normalized)) {
    notifyCommit(() => props.onCommit?.(check.normalized, prev));
  }
  return true;
}

function commitSingle(next: SingleDateValue, fireCallbacks = true): boolean {
  const check = validateSingleValue(next, {
    format: dateFormat.value,
    valueType: resolvedValueType.value,
    timeFormat: props.timeFormat,
    minDate: props.minDate,
    maxDate: props.maxDate,
    allowedDates: allowedDatesSet.value,
    allowBlank: props.allowBlank,
    errorMsg: props.errorMsg,
  });

  if (!check.valid) {
    errorMessage.value = check.errorMsg;
    return false;
  }

  const prev = committedSingle.value;
  errorMessage.value = '';
  clearManualInputState();
  committedSingle.value = check.normalized;

  if (fireCallbacks && prev !== check.normalized) {
    notifyCommit(() => props.onSingleCommit?.(check.normalized, prev));
  }
  return true;
}

let hostResizeObserver: ResizeObserver | null = null;
let popupAdjustRaf1: number | null = null;
let popupAdjustRaf2: number | null = null;

function cancelPopupAdjust() {
  if (typeof cancelAnimationFrame === 'function') {
    if (popupAdjustRaf1 !== null) {
      cancelAnimationFrame(popupAdjustRaf1);
      popupAdjustRaf1 = null;
    }
    if (popupAdjustRaf2 !== null) {
      cancelAnimationFrame(popupAdjustRaf2);
      popupAdjustRaf2 = null;
    }
  }
}

function updateHostSize(explicitWidth?: number, explicitHeight?: number) {
  const el = hostRef.value;
  let w = explicitWidth ?? 0;
  let h = explicitHeight ?? 0;
  if ((!w || !h) && el) {
    if (el.offsetWidth > 0 || el.offsetHeight > 0) {
      w = w || el.offsetWidth;
      h = h || el.offsetHeight;
    } else if (typeof el.getBoundingClientRect === 'function') {
      const rect = el.getBoundingClientRect();
      w = w || rect.width;
      h = h || rect.height;
    }
  }
  if (w > 0 || h > 0) {
    hostBoxSize.value = { width: Math.round(w), height: Math.round(h) };
  }
  if (el && typeof window !== 'undefined' && typeof el.getBoundingClientRect === 'function') {
    const rect = el.getBoundingClientRect();
    const vw = window.innerWidth || document.documentElement.clientWidth || 1280;
    errorTipAlignRight.value = rect.left > 0 && vw - rect.left < 260;
  }
}

function computeAndApplyPopupPlan(naturalWidth?: number, naturalHeight?: number) {
  if (typeof window === 'undefined') return;
  const vw = window.innerWidth || document.documentElement.clientWidth || 1280;
  const vh = window.innerHeight || document.documentElement.clientHeight || 720;
  const hostScale = detectElementScale(hostRef.value);
  const hostH = hostBoxSize.value.height || hostRef.value?.offsetHeight || 32;
  popupPlan.value = computePopupResponsivePlan({
    viewportWidth: vw,
    viewportHeight: vh,
    hostScale,
    hostHeight: hostH,
    enablePresets: Boolean(props.enablePresets && presetItems.value.length > 0),
    isSingleMode: isSingleMode.value,
    valueType: resolvedValueType.value,
    presetWidth: appearanceState.value.popupPresetWidth,
    naturalWidth,
    naturalHeight,
  });
}

function clampActivePopupToViewport() {
  if (typeof window === 'undefined' || !openState.value) return;
  const root = portalEl || document;
  const dropdownEl = root.querySelector<HTMLElement>(`.fr-ant-daterange-dropdown--${props.instanceId}`);
  if (!dropdownEl) return;
  const panelContainer =
    dropdownEl.querySelector<HTMLElement>('.fr-ant-picker-panel-container') || dropdownEl;

  const vw = window.innerWidth || document.documentElement.clientWidth || 1280;
  const vh = window.innerHeight || document.documentElement.clientHeight || 720;

  // Refine scale using actual measured unscaled layout dimensions of the panel container
  const natW = panelContainer.offsetWidth;
  const natH = panelContainer.offsetHeight;
  if (natW > 0 && natH > 0) {
    computeAndApplyPopupPlan(natW, natH);
  }

  const applyClamp = () => {
    if (!openState.value) return;
    const visualRect = panelContainer.getBoundingClientRect();
    if (visualRect.width <= 0 || visualRect.height <= 0) return;
    const triggerRect = hostRef.value ? hostRef.value.getBoundingClientRect() : null;
    const { dx, dy } = computeViewportClampDelta(visualRect, triggerRect, vw, vh, 8);
    if (dx !== 0 || dy !== 0) {
      const computedStyle = window.getComputedStyle(dropdownEl);
      const curLeft = parseFloat(dropdownEl.style.left || computedStyle.left || '0') || 0;
      const curTop = parseFloat(dropdownEl.style.top || computedStyle.top || '0') || 0;
      if (dx !== 0) {
        dropdownEl.style.left = `${Math.round(curLeft + dx)}px`;
      }
      if (dy !== 0) {
        dropdownEl.style.top = `${Math.round(curTop + dy)}px`;
      }
      popupClamped.value = true;
    }
  };

  if (typeof requestAnimationFrame === 'function') {
    popupAdjustRaf2 = requestAnimationFrame(() => {
      popupAdjustRaf2 = null;
      applyClamp();
    });
  } else {
    applyClamp();
  }
}

function schedulePopupViewportAdjust() {
  cancelPopupAdjust();
  nextTick(() => {
    if (!openState.value) return;
    if (typeof requestAnimationFrame === 'function') {
      popupAdjustRaf1 = requestAnimationFrame(() => {
        popupAdjustRaf1 = null;
        clampActivePopupToViewport();
      });
    } else {
      clampActivePopupToViewport();
    }
  });
}

function coerceDayjsValue(val: Dayjs | string | null | undefined): Dayjs | null {
  if (!val) return null;
  if (dayjs.isDayjs(val)) {
    return val.isValid() ? val : null;
  }
  if (typeof val === 'string') {
    return parseLocalDate(val, dateFormat.value, undefined, resolvedValueType.value);
  }
  return null;
}

function computeCurrentDisplayedYears(): number[] {
  const years = new Set<number>();
  if (isSingleMode.value) {
    const d = displaySingleValue.value || dayjs();
    years.add(d.year());
  } else {
    const pair = displayRangeValue.value;
    if (pair && pair[0]) {
      years.add(pair[0].year());
      if (pair[0].month() === 11) {
        years.add(pair[0].year() + 1);
      }
      if (pair[1]) {
        years.add(pair[1].year());
      }
    } else {
      const now = dayjs();
      years.add(now.year());
      if (now.month() === 11) {
        years.add(now.year() + 1);
      }
    }
  }
  return Array.from(years).sort((a, b) => a - b);
}

function requestAllowedYears(years: number[]) {
  const clean = Array.from(
    new Set(years.filter((y) => Number.isInteger(y) && y >= 1 && y <= 9999))
  ).sort((a, b) => a - b);
  if (clean.length === 0) return;
  activePanelYears.value = clean;
  if (props.allowedDatesFilterByDisplayYear && props.onRequestAllowedYears) {
    props.onRequestAllowedYears(clean);
  }
}

function handleSinglePanelChange(val: Dayjs | string | null, mode?: string) {
  if (mode === 'decade' || mode === 'year') {
    return;
  }
  const d = coerceDayjsValue(val);
  if (d) {
    requestAllowedYears([d.year()]);
  }
}

function handleRangePanelChange(
  vals: [Dayjs | string | null, Dayjs | string | null] | null,
  modes?: [string, string]
) {
  if (!vals) return;
  const m0 = modes?.[0];
  const m1 = modes?.[1];
  const panel0YearPicking = m0 === 'decade' || m0 === 'year';
  const panel1YearPicking = m1 === 'decade' || m1 === 'year';
  if (panel0YearPicking && panel1YearPicking) {
    return;
  }
  const years: number[] = [];
  const d0 = !panel0YearPicking ? coerceDayjsValue(vals[0]) : null;
  const d1 = !panel1YearPicking ? coerceDayjsValue(vals[1]) : null;
  if (d0) {
    years.push(d0.year());
    if (d0.month() === 11) {
      years.push(d0.year() + 1);
    }
  }
  if (d1) {
    years.push(d1.year());
    if (d1.month() === 0) {
      years.push(d1.year() - 1);
    }
  }
  if (years.length > 0) {
    requestAllowedYears(years);
  }
}

function handleOpenChange(nextOpen: boolean) {
  if (disabledState.value && nextOpen) {
    return;
  }
  if (nextOpen) {
    updateHostSize();
    popupClamped.value = false;
    computeAndApplyPopupPlan();
    presetRefreshTick.value += 1;
    openState.value = true;
    requestAllowedYears(computeCurrentDisplayedYears());
    props.onOpen?.();
    schedulePopupViewportAdjust();
  } else {
    cancelPopupAdjust();
    editingRange.value = null;
    openState.value = false;
    popupClamped.value = false;
    syncManualInputTextToCommitted();
    props.onClose?.();
  }
}

function handleCalendarChange(
  dates: [Dayjs | string | null, Dayjs | string | null] | null
) {
  if (!dates) {
    editingRange.value = null;
    return;
  }
  const vt = resolvedValueType.value;
  const d0 =
    typeof dates[0] === 'string'
      ? parseLocalDate(dates[0], dateFormat.value, vt === 'datetime' ? 'start' : undefined, vt)
      : dates[0];
  const d1 =
    typeof dates[1] === 'string'
      ? parseLocalDate(dates[1], dateFormat.value, vt === 'datetime' ? 'end' : undefined, vt)
      : dates[1];
  editingRange.value = [d0, d1];
  const s = d0 ? formatLocalDate(d0, dateFormat.value) : null;
  const e = d1 ? formatLocalDate(d1, dateFormat.value) : null;
  if ((s && !e) || (!s && e)) {
    props.onSelecting?.([s, e]);
  }
}

function handleSinglePickerChange(val: Dayjs | string | null) {
  if (!val) {
    const prev = committedSingle.value;
    committedSingle.value = null;
    clearManualInputState();
    errorMessage.value = !props.allowBlank
      ? props.errorMsg || (resolvedValueType.value === 'time' ? '请选择时间' : '请选择日期')
      : '';
    props.onClear?.();
    if (prev !== null) {
      notifyCommit(() => props.onSingleCommit?.(null, prev));
    }
    return;
  }
  const str = typeof val === 'string' ? val : formatLocalDate(val, dateFormat.value);
  const ok = commitSingle(str, true);
  if (!ok) {
    syncManualInputTextToCommitted();
  } else if (resolvedValueType.value === 'date') {
    openState.value = false;
  }
}

function handleSinglePickerOk(val: Dayjs | string | null) {
  if (!val) return;
  const str = typeof val === 'string' ? val : formatLocalDate(val, dateFormat.value);
  if (commitSingle(str, true)) {
    openState.value = false;
  }
}

function handleRangePickerChange(
  dates: [Dayjs | string | null, Dayjs | string | null] | null
) {
  if (!dates || (!dates[0] && !dates[1])) {
    const prev = committedRange.value ? ([...committedRange.value] as [string, string]) : null;
    editingRange.value = null;
    committedRange.value = null;
    clearManualInputState();
    errorMessage.value = !props.allowBlank
      ? props.errorMsg || (resolvedValueType.value === 'time' ? '请选择时间范围' : '请选择日期范围')
      : '';
    props.onClear?.();
    if (prev !== null) {
      notifyCommit(() => props.onCommit?.(null, prev));
    }
    return;
  }

  const sStr = typeof dates[0] === 'string' ? dates[0] : formatLocalDate(dates[0], dateFormat.value);
  const eStr = typeof dates[1] === 'string' ? dates[1] : formatLocalDate(dates[1], dateFormat.value);

  const ok = commitRange([sStr, eStr], true);
  if (!ok) {
    editingRange.value = null;
    syncManualInputTextToCommitted();
  } else if (resolvedValueType.value === 'date') {
    openState.value = false;
  }
}

function handleRangePickerOk(
  dates: [Dayjs | string | null, Dayjs | string | null] | null
) {
  if (!dates || !dates[0] || !dates[1]) {
    return;
  }
  const sStr = typeof dates[0] === 'string' ? dates[0] : formatLocalDate(dates[0], dateFormat.value);
  const eStr = typeof dates[1] === 'string' ? dates[1] : formatLocalDate(dates[1], dateFormat.value);
  if (commitRange([sStr, eStr], true)) {
    openState.value = false;
  }
}

function handlePresetClick(item: PresetItem) {
  if (item.disabled || disabledState.value) {
    return;
  }
  const ok = commitRange([item.range[0], item.range[1]], true);
  if (ok) {
    openState.value = false;
    props.onClose?.();
  }
}

function syncManualInputTextToCommitted() {
  nextTick(syncDateTextWidths);
  clearManualInputState();
  const host = hostRef.value;
  if (!host) return;
  const inputs = host.querySelectorAll<HTMLInputElement>('input');
  if (isSingleMode.value) {
    if (inputs.length >= 1) {
      const target = committedSingle.value || '';
      if (inputs[0].value !== target) inputs[0].value = target;
    }
    return;
  }
  if (inputs.length < 2) return;
  const targetStart = committedRange.value ? committedRange.value[0] : '';
  const targetEnd = committedRange.value ? committedRange.value[1] : '';
  if (inputs[0].value !== targetStart) inputs[0].value = targetStart;
  if (inputs[1].value !== targetEnd) inputs[1].value = targetEnd;
}

function validateAndCommitManualInputs(): boolean {
  const host = hostRef.value;
  if (!host) return true;
  const inputs = host.querySelectorAll<HTMLInputElement>('input');

  if (isSingleMode.value) {
    if (inputs.length < 1) return true;
    const raw = inputs[0].value.trim();
    if ((committedSingle.value || '') === raw) {
      errorMessage.value = '';
      clearManualInputState();
      return true;
    }
    const ok = commitSingle(raw || null, true);
    if (ok) {
      clearManualInputState();
      openState.value = false;
    } else {
      markManualInputError(errorMessage.value || `格式无效，应为 ${dateFormat.value}`);
    }
    return ok;
  }

  if (inputs.length < 2) return true;
  const s = inputs[0].value.trim();
  const e = inputs[1].value.trim();
  const committedStart = committedRange.value ? committedRange.value[0] : '';
  const committedEnd = committedRange.value ? committedRange.value[1] : '';
  if (s === committedStart && e === committedEnd) {
    errorMessage.value = '';
    clearManualInputState();
    return true;
  }
  if (!committedRange.value && s === '' && e === '') {
    if (!props.allowBlank) {
      const message = props.errorMsg || '请选择日期范围';
      errorMessage.value = message;
      markManualInputError(message);
      return false;
    }
    errorMessage.value = '';
    clearManualInputState();
    return true;
  }
  const ok = commitRange([s, e], true);
  if (ok) {
    clearManualInputState();
    openState.value = false;
  } else {
    markManualInputError(errorMessage.value || `格式无效，应为 ${dateFormat.value}`);
  }
  return ok;
}

interface PendingManualInputCheck {
  pending: boolean;
  valid: boolean;
  errorMsg: string;
}

function inspectPendingManualInput(): PendingManualInputCheck | null {
  const host = hostRef.value;
  if (!host) return null;
  const inputs = host.querySelectorAll<HTMLInputElement>('input');

  if (isSingleMode.value) {
    if (inputs.length < 1) return null;
    const raw = inputs[0].value.trim();
    if (raw === (committedSingle.value || '')) {
      return { pending: false, valid: true, errorMsg: '' };
    }
    const check = validateSingleValue(raw || null, {
      format: dateFormat.value,
      valueType: resolvedValueType.value,
      timeFormat: props.timeFormat,
      minDate: props.minDate,
      maxDate: props.maxDate,
      allowedDates: allowedDatesSet.value,
      allowBlank: props.allowBlank,
      errorMsg: props.errorMsg,
    });
    return { pending: true, valid: check.valid, errorMsg: check.errorMsg };
  }

  if (inputs.length < 2) return null;
  const s = inputs[0].value.trim();
  const e = inputs[1].value.trim();
  const committedStart = committedRange.value ? committedRange.value[0] : '';
  const committedEnd = committedRange.value ? committedRange.value[1] : '';
  if (s === committedStart && e === committedEnd) {
    return { pending: false, valid: true, errorMsg: '' };
  }
  const check = validateDateRange([s, e], {
    format: dateFormat.value,
    valueType: resolvedValueType.value,
    timeFormat: props.timeFormat,
    minDate: props.minDate,
    maxDate: props.maxDate,
    allowedDates: allowedDatesSet.value,
    allowBlank: props.allowBlank,
    errorMsg: props.errorMsg,
  });
  return { pending: true, valid: check.valid, errorMsg: check.errorMsg };
}

function handleHostKeydown(evt: KeyboardEvent) {
  if (evt.key === 'Escape') {
    editingRange.value = null;
    errorMessage.value = '';
    clearManualInputState();
    if (openState.value) {
      openState.value = false;
      props.onClose?.();
    }
    syncManualInputTextToCommitted();
  } else if (evt.key === 'Enter') {
    const ok = validateAndCommitManualInputs();
    if (!ok) {
      evt.preventDefault();
      evt.stopPropagation();
    }
  }
}

function togglePicker() {
  if (disabledState.value) return;
  handleOpenChange(!openState.value);
}

function handlePickerBoxFocusIn() {
  if (!disabledState.value) {
    pickerBoxFocused.value = true;
  }
}

function handlePickerBoxFocusOut(evt: FocusEvent) {
  const box = evt.currentTarget as HTMLElement | null;
  const next = evt.relatedTarget as Node | null;
  if (next && box?.contains(next)) {
    return;
  }
  pickerBoxFocused.value = false;
}

function handleHostFocusOut(evt: FocusEvent) {
  const nextTarget = evt.relatedTarget as Node | null;
  if (nextTarget && hostRef.value?.contains(nextTarget)) return;
  if (nextTarget && portalEl?.contains(nextTarget)) return;
  if (!openState.value) {
    const ok = validateAndCommitManualInputs();
    if (!ok) {
      editingRange.value = null;
    }
  }
}

function getRange(): DateRangePair {
  return committedRange.value ? [committedRange.value[0], committedRange.value[1]] : null;
}

function setRange(next: DateRangePair, fireCallbacks = false): boolean {
  if (next === null) {
    const prev = committedRange.value ? ([...committedRange.value] as [string, string]) : null;
    editingRange.value = null;
    committedRange.value = null;
    errorMessage.value = '';
    clearManualInputState();
    syncManualInputTextToCommitted();
    if (fireCallbacks && prev !== null) {
      notifyCommit(() => props.onCommit?.(null, prev));
    }
    return true;
  }
  const ok = commitRange(next, fireCallbacks);
  if (ok) syncManualInputTextToCommitted();
  return ok;
}

function getSingleValue(): SingleDateValue {
  return committedSingle.value;
}

function setSingleValue(next: SingleDateValue, fireCallbacks = false): boolean {
  if (next === null || next === '') {
    const prev = committedSingle.value;
    committedSingle.value = null;
    errorMessage.value = '';
    clearManualInputState();
    syncManualInputTextToCommitted();
    if (fireCallbacks && prev !== null) {
      notifyCommit(() => props.onSingleCommit?.(null, prev));
    }
    return true;
  }
  const ok = commitSingle(next, fireCallbacks);
  if (ok) syncManualInputTextToCommitted();
  return ok;
}

function clear(fireCallbacks = true) {
  if (isSingleMode.value) {
    const prev = committedSingle.value;
    committedSingle.value = null;
    errorMessage.value = !props.allowBlank
      ? props.errorMsg || (resolvedValueType.value === 'time' ? '请选择时间' : '请选择日期')
      : '';
    syncManualInputTextToCommitted();
    if (fireCallbacks) {
      props.onClear?.();
      if (prev !== null) {
        notifyCommit(() => props.onSingleCommit?.(null, prev));
      }
    }
    return;
  }
  const prev = committedRange.value ? ([...committedRange.value] as [string, string]) : null;
  editingRange.value = null;
  committedRange.value = null;
  errorMessage.value = !props.allowBlank
    ? props.errorMsg || (resolvedValueType.value === 'time' ? '请选择时间范围' : '请选择日期范围')
    : '';
  syncManualInputTextToCommitted();
  if (fireCallbacks) {
    props.onClear?.();
    if (prev !== null) {
      notifyCommit(() => props.onCommit?.(null, prev));
    }
  }
}

function reset(fireCallbacks = true): DateRangePair | SingleDateValue {
  const allowedList = allowedDatesSet.value ? Array.from(allowedDatesSet.value) : null;
  if (isSingleMode.value) {
    const def = resolveDefaultSingleValue(
      {
        defaultQuickRange: props.defaultQuickRange,
        defaultStartDate: props.defaultStartDate,
        minDate: props.minDate,
        maxDate: props.maxDate,
        allowedDates: allowedList,
        format: dateFormat.value,
        valueType: resolvedValueType.value,
        timeFormat: props.timeFormat,
        firstDayOfWeek: normalizedFirstDayOfWeek.value,
      },
      dayjs()
    );
    setSingleValue(def, fireCallbacks);
    return getSingleValue();
  }
  const def = resolveDefaultRange(
    {
      defaultQuickRange: props.defaultQuickRange,
      defaultStartDate: props.defaultStartDate,
      defaultEndDate: props.defaultEndDate,
      minDate: props.minDate,
      maxDate: props.maxDate,
      allowedDates: allowedList,
      format: dateFormat.value,
      valueType: resolvedValueType.value,
      timeFormat: props.timeFormat,
      firstDayOfWeek: normalizedFirstDayOfWeek.value,
    },
    dayjs()
  );
  setRange(def, fireCallbacks);
  return getRange();
}

function setDisabled(flag: boolean) {
  disabledState.value = Boolean(flag);
  if (disabledState.value) {
    pickerBoxFocused.value = false;
    if (openState.value) openState.value = false;
  }
}

function setVisible(flag: boolean) {
  visibleState.value = Boolean(flag);
  if (!visibleState.value && openState.value) openState.value = false;
}

function getLabelName(): string {
  return labelState.value;
}

function setLabelName(text: string) {
  labelState.value = text ? String(text).trim() : '';
}

function getLabelPosition(): LabelPosition {
  return labelPositionState.value;
}

function setLabelPosition(position: LabelPosition) {
  labelPositionState.value = position === 'inside' ? 'inside' : 'outside';
}

function setAppearance(patch: AppearanceConfig) {
  appearanceState.value = normalizeAppearance({
    ...appearanceState.value,
    ...patch,
  });
}

function getStylePreset(): StylePresetKey {
  return appearanceState.value.stylePreset || 'default';
}

function setStylePreset(preset: StylePresetKey | string) {
  appearanceState.value = applyStylePreset(preset, appearanceState.value);
}

function getAllowedDates(): string[] | null {
  return allowedDatesSet.value ? Array.from(allowedDatesSet.value) : null;
}

function setAllowedDates(dates: string[] | string | null | undefined) {
  allowedDatesState.value = dates ?? null;
  presetRefreshTick.value += 1;
}

function setAllowedDatesLoading(flag: boolean) {
  allowedDatesLoading.value = Boolean(flag);
}

function getDisplayedYears(): number[] {
  return activePanelYears.value.length > 0
    ? [...activePanelYears.value]
    : computeCurrentDisplayedYears();
}

function closePopup() {
  if (openState.value) {
    editingRange.value = null;
    openState.value = false;
    syncManualInputTextToCommitted();
    props.onClose?.();
  }
}

function validate(): { valid: boolean; errorMsg: string } {
  // Keep an uncorrected manual-input error sticky until the user commits a
  // valid edit, clears, or explicitly cancels the edit (Escape).
  if (manualInputDirty.value) {
    const message =
      manualInputError.value || errorMessage.value || `格式无效，应为 ${dateFormat.value}`;
    errorMessage.value = message;
    return { valid: false, errorMsg: message };
  }
  // While notifying an already-committed change, the rendered inputs may not
  // have flushed to the new value yet; validate the committed value instead.
  const pending = commitNotifyDepth > 0 ? null : inspectPendingManualInput();
  if (pending?.pending && !pending.valid) {
    const message = pending.errorMsg || errorMessage.value || `格式无效，应为 ${dateFormat.value}`;
    errorMessage.value = message;
    markManualInputError(message);
    return { valid: false, errorMsg: message };
  }

  if (isSingleMode.value) {
    const check = validateSingleValue(committedSingle.value, {
      format: dateFormat.value,
      valueType: resolvedValueType.value,
      timeFormat: props.timeFormat,
      minDate: props.minDate,
      maxDate: props.maxDate,
      allowedDates: allowedDatesSet.value,
      allowBlank: props.allowBlank,
      errorMsg: props.errorMsg,
    });
    errorMessage.value = check.valid ? '' : check.errorMsg;
    return { valid: check.valid, errorMsg: check.errorMsg };
  }
  const check = validateDateRange(committedRange.value, {
    format: dateFormat.value,
    valueType: resolvedValueType.value,
    timeFormat: props.timeFormat,
    minDate: props.minDate,
    maxDate: props.maxDate,
    allowedDates: allowedDatesSet.value,
    allowBlank: props.allowBlank,
    errorMsg: props.errorMsg,
  });
  errorMessage.value = check.valid ? '' : check.errorMsg;
  return { valid: check.valid, errorMsg: check.errorMsg };
}

function refreshLayout(size?: { width?: number; height?: number }) {
  updateHostSize(size?.width, size?.height);
}

// Chrome 75 has no field-sizing: content. Mirror each input in its wrapper's
// pseudo-element so CSS measures the actual glyphs, including typed text.
function syncDateTextWidths() {
  const width = appearanceState.value.dateWidth;
  hostRef.value?.querySelectorAll<HTMLInputElement>('.fr-ant-picker-input > input').forEach(input => {
    const wrapper = input.parentElement!;
    if (width && width !== 'auto') {
      wrapper.removeAttribute('data-date-text');
    } else {
      const text = input.value || input.placeholder;
      if (wrapper.dataset.dateText !== text) wrapper.dataset.dateText = text;
    }
  });
}

let dateTextObserver: MutationObserver | undefined;
onUpdated(syncDateTextWidths);
onMounted(() => {
  syncDateTextWidths();
  // Ant also previews hovered dates without updating the parent component.
  if (typeof MutationObserver !== 'undefined' && hostRef.value) {
    dateTextObserver = new MutationObserver(syncDateTextWidths);
    dateTextObserver.observe(hostRef.value, { subtree: true, attributeFilter: ['value', 'placeholder'] });
  }
  window.addEventListener('resize', updateViewport);
  updateHostSize();
  if (typeof ResizeObserver !== 'undefined' && hostRef.value) {
    hostResizeObserver = new ResizeObserver((entries) => {
      const entry = entries[0];
      if (!entry) return;
      const { width, height } = entry.contentRect;
      updateHostSize(width, height);
    });
    hostResizeObserver.observe(hostRef.value);
  }
});

onBeforeUnmount(() => {
  dateTextObserver?.disconnect();
  window.removeEventListener('resize', updateViewport);
  cancelPopupAdjust();
  if (hostResizeObserver) {
    hostResizeObserver.disconnect();
    hostResizeObserver = null;
  }
  openState.value = false;
});

defineExpose({
  getRange,
  setRange,
  getSingleValue,
  setSingleValue,
  clear,
  reset,
  setDisabled,
  setVisible,
  getLabelName,
  setLabelName,
  getLabelPosition,
  setLabelPosition,
  setAppearance,
  getStylePreset,
  setStylePreset,
  getAllowedDates,
  setAllowedDates,
  setAllowedDatesLoading,
  getDisplayedYears,
  refreshLayout,
  closePopup,
  validate,
});
</script>
