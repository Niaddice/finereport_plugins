export type DateRangePair = [string, string] | null;
export type SingleDateValue = string | null;

export type SelectionMode = 'range' | 'single';
export type ValueTypeMode = 'date' | 'time' | 'datetime';
export type FirstDayOfWeek = 0 | 1;
export type AvailableBoldMode = 'auto' | 'on' | 'off';
export type ParamMode = 'dual' | 'single';
export type LabelPosition = 'outside' | 'inside';

export type QuickPresetKey =
  | 'today'
  | 'yesterday'
  | 'last7Days'
  | 'last30Days'
  | 'thisWeek'
  | 'lastWeek'
  | 'thisMonth'
  | 'lastMonth'
  | 'thisQuarter'
  | 'lastQuarter'
  | 'thisYear'
  | 'ytd';

export interface PresetItem {
  key: QuickPresetKey;
  label: string;
  range: [string, string];
  disabled: boolean;
}

export interface DateRangeValidationResult {
  valid: boolean;
  errorMsg: string;
  normalized: DateRangePair;
}

export type StylePresetKey =
  | 'default'
  | 'quanfeng'
  | 'quanfeng_gaoguan'
  | 'zigongsi_1'
  | 'feiyongguanli'
  | 'custom'
  | (string & {});

export type BorderStyleType = 'solid' | 'dashed' | 'dotted' | 'none';
export type FontWeightType = 'normal' | 'semibold' | 'bold';
export type LeftIconType = 'none' | 'calendar' | 'custom';
export type RightIconType = 'calendar' | 'clock' | 'down' | 'none' | 'custom';
export type PopupShadowType = 'default' | 'light' | 'strong' | 'none' | 'custom';

export interface AppearanceConfig {
  stylePreset?: StylePresetKey;
  borderStyle?: BorderStyleType;
  /** Border widths and radii use em strings. Numeric values retain legacy pixel sizing. */
  borderWidth?: number | string;
  borderColor?: string;
  hoverBorderColor?: string;
  focusBorderColor?: string;
  borderRadius?: number | string;
  backgroundColor?: string;
  textColor?: string;
  labelColor?: string;
  labelFontSize?: string;
  labelBold?: boolean;
  labelMargin?: string;
  iconGap?: string;
  separatorGap?: string;
  controlPadding?: string;
  dateColor?: string;
  dateFontSize?: string;
  dateWidth?: string;
  dateMargin?: string;
  leftIconCustom?: string;
  fontWeight?: FontWeightType;
  controlFontSize?: string;
  minFontSize?: number;
  maxFontSize?: number;
  leftIconType?: LeftIconType;
  leftIconColor?: string;
  rightIconType?: RightIconType;
  rightIconColor?: string;
  rightIconCustom?: string;
  separatorText?: string;
  separatorColor?: string;

  popupBorderStyle?: BorderStyleType;
  popupDateGap?: string;
  popupPresetGap?: string;
  popupPadding?: string;
  popupHeaderFontSize?: string;
  popupHeaderBold?: boolean;
  popupDateFontSize?: string;
  popupPresetFontSize?: string;
  popupPresetBold?: boolean;
  popupBgColor?: string;
  popupBorderColor?: string;
  popupBorderWidth?: number | string;
  popupBorderRadius?: number | string;
  controlShadow?: PopupShadowType;
  controlShadowColor?: string;
  controlShadowOpacity?: number;
  controlShadowOffsetX?: string;
  controlShadowOffsetY?: string;
  controlShadowBlur?: string;
  controlShadowSpread?: string;
  controlShadowInset?: boolean;
  popupShadow?: PopupShadowType;
  popupShadowColor?: string;
  popupShadowOpacity?: number;
  popupShadowOffsetX?: string;
  popupShadowOffsetY?: string;
  popupShadowBlur?: string;
  popupShadowSpread?: string;
  popupShadowInset?: boolean;
  popupHeaderBgColor?: string;
  popupHeaderTextColor?: string;
  popupTextColor?: string;
  popupMutedTextColor?: string;
  popupAvailableTextColor?: string;
  popupAvailableBgColor?: string;
  popupDisabledTextColor?: string;
  popupAvailableBold?: AvailableBoldMode;
  popupDividerColor?: string;
  popupFontSize?: number | string;
  popupMinFontSize?: number;
  popupMaxFontSize?: number;
  popupSelectedBgColor?: string;
  popupSelectedTextColor?: string;
  popupInRangeBgColor?: string;
  popupHoverBgColor?: string;
  popupTodayBorderColor?: string;
  popupCellRadius?: number | string;
  popupPresetBgColor?: string;
  popupPresetTextColor?: string;
  popupPresetActiveBgColor?: string;
  popupPresetActiveTextColor?: string;
  popupPresetWidth?: number;
}

export interface AntDateRangeOptions {
  widgetName: string;
  fontSize?: number;
  labelName?: string;
  labelPosition?: LabelPosition;
  width?: number;
  height?: number;
  disabled?: boolean;
  invisible?: boolean;
  allowBlank?: boolean;
  errorMsg?: string;
  allowClear?: boolean;
  defaultStartDate?: string;
  defaultEndDate?: string;
  defaultQuickRange?: string;
  minDate?: string;
  maxDate?: string;
  allowedDates?: string[] | string | null;
  allowedDatesFilterByDisplayYear?: boolean;
  allowedDatesLoadedYears?: number[];
  widgetUrl?: string;
  firstDayOfWeek?: FirstDayOfWeek;
  selectionMode?: SelectionMode;
  valueType?: ValueTypeMode;
  format?: string;
  showTime?: boolean;
  timeFormat?: string;
  appearance?: AppearanceConfig;
  paramMode?: ParamMode;
  startParamName?: string;
  endParamName?: string;
  separator?: string;
  autoQuery?: boolean;
  enablePresets?: boolean;
  enabledPresets?: string;
  startPlaceholder?: string;
  endPlaceholder?: string;
  fitContainer?: boolean;
  value?: unknown;
  needSubmit?: boolean;
  _isAntDateRangeWidget?: boolean;
  form?: FRFormInstance;
}

export interface FRLinkWidgetMap {
  data: Record<string, FRWidgetInstance>;
  value: Record<string, FRWidgetInstance>;
}

export interface FRWidgetInstance {
  xtype?: string;
  options: Record<string, any>;
  element?: any;
  $linkWidget?: FRLinkWidgetMap;
  errorMsg?: string;
  getValue: () => any;
  getEditValue?: () => any;
  setValue: (val: any, fireEvent?: boolean) => any;
  isValidate?: () => boolean;
  reset?: () => void;
  on?: (event: string, fn: (...args: any[]) => void) => void;
  un?: (event: string, fn?: (...args: any[]) => void) => void;
  fireEvent?: (event: string, ...args: any[]) => any;
  executeChart?: () => void;
  setSource?: (src: any) => void;
  gotoPage?: (...args: any[]) => void;
}

export interface FRFormInstance {
  sessionID?: string;
  name_widgets: Record<string, FRWidgetInstance>;
  options?: Record<string, any>;
  getWidgetByName: (name: string) => FRWidgetInstance | null;
  resolveVariable?: (name: string) => any;
  collectionValue: (extra?: Record<string, any>) => string;
  fireWidgetValueChanged?: (widget: FRWidgetInstance) => void;
  pushLinkWidgetIntoList?: (...args: any[]) => void;
  executeWidgets?: (...args: any[]) => void;
  executeCharts?: (charts: FRWidgetInstance[]) => void;
  executeElements?: (elements: FRWidgetInstance[]) => void;
  parameterCommit?: (arg?: any) => void;
  on?: (event: string, fn: (...args: any[]) => void) => void;
  un?: (event: string, fn?: (...args: any[]) => void) => void;
}
