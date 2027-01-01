import dayjs, { type Dayjs } from 'dayjs';
import customParseFormat from 'dayjs/plugin/customParseFormat';
import isoWeek from 'dayjs/plugin/isoWeek';
import localeData from 'dayjs/plugin/localeData';
import quarterOfYear from 'dayjs/plugin/quarterOfYear';
import 'dayjs/locale/zh-cn';
import type {
  AntDateRangeOptions,
  DateRangePair,
  DateRangeValidationResult,
  FirstDayOfWeek,
  PresetItem,
  QuickPresetKey,
  SingleDateValue,
  ValueTypeMode,
} from '../types';

dayjs.extend(customParseFormat);
dayjs.extend(isoWeek);
dayjs.extend(localeData);
dayjs.extend(quarterOfYear);
dayjs.locale('zh-cn');

export const ZH_CN_SUN_LOCALE = 'zh-cn-sun';
export const ZH_CN_MON_LOCALE = 'zh-cn-mon';

function registerWeekStartLocales(): void {
  const base = dayjs.Ls['zh-cn'];
  if (!base) {
    return;
  }
  if (!dayjs.Ls[ZH_CN_SUN_LOCALE]) {
    dayjs.locale({ ...base, name: ZH_CN_SUN_LOCALE, weekStart: 0 }, undefined, true);
  }
  if (!dayjs.Ls[ZH_CN_MON_LOCALE]) {
    dayjs.locale({ ...base, name: ZH_CN_MON_LOCALE, weekStart: 1 }, undefined, true);
  }
}

registerWeekStartLocales();

export function normalizeFirstDayOfWeek(val: unknown): FirstDayOfWeek {
  if (val === 0 || val === '0') {
    return 0;
  }
  if (typeof val === 'string') {
    const lower = val.trim().toLowerCase();
    if (lower === 'sunday' || lower === 'sun') {
      return 0;
    }
  }
  return 1;
}

export function getDayjsLocaleForWeekStart(firstDayOfWeek: FirstDayOfWeek): string {
  return normalizeFirstDayOfWeek(firstDayOfWeek) === 0 ? ZH_CN_SUN_LOCALE : ZH_CN_MON_LOCALE;
}

export const DEFAULT_DATE_FORMAT = 'YYYY-MM-DD';
export const DEFAULT_TIME_FORMAT = 'HH:mm:ss';

export const ALL_PRESET_DEFINITIONS: ReadonlyArray<{ key: QuickPresetKey; label: string }> = [
  { key: 'today', label: '今天' },
  { key: 'yesterday', label: '昨天' },
  { key: 'last7Days', label: '最近7天' },
  { key: 'last30Days', label: '最近30天' },
  { key: 'thisWeek', label: '本周' },
  { key: 'lastWeek', label: '上周' },
  { key: 'thisMonth', label: '本月' },
  { key: 'lastMonth', label: '上月' },
  { key: 'thisQuarter', label: '本季度' },
  { key: 'lastQuarter', label: '上季度' },
  { key: 'thisYear', label: '本年' },
  { key: 'ytd', label: '年初至今' },
];

export const DEFAULT_ENABLED_PRESETS = ALL_PRESET_DEFINITIONS.map((p) => p.key).join(',');

const PRESET_KEY_SET = new Set<string>(ALL_PRESET_DEFINITIONS.map((p) => p.key));
const MAX_ALLOWED_RANGE_DAYS = 3660;
const ALLOWED_DATE_FALLBACK_FORMATS = [
  'YYYY-MM-DD',
  'YYYY/MM/DD',
  'YYYY.MM.DD',
  'YYYYMMDD',
  'YYYY年MM月DD日',
  'YYYY-MM-DD HH:mm:ss',
  'YYYY-MM-DD HH:mm',
  'YYYY/MM/DD HH:mm:ss',
  'YYYY-M-D',
  'YYYY/M/D',
];

function parseAllowedDayToken(token: string, format: string): Dayjs | null {
  const s = token.trim();
  if (!s) return null;
  const primary = parseLocalDate(s, format, 'start', 'date');
  if (primary) return primary.startOf('day');
  for (const fmt of ALLOWED_DATE_FALLBACK_FORMATS) {
    if (fmt === format) continue;
    const d = dayjs(s, fmt, true);
    if (d.isValid()) {
      return d.startOf('day');
    }
  }
  return null;
}

function addAllowedDatesFromString(raw: string, out: Set<string>, format: string): void {
  const tokens = raw.split(/[,，;；\r\n]+/);
  for (const rawToken of tokens) {
    const token = rawToken.trim();
    if (!token) continue;
    let rangeParts: string[] | null = null;
    if (token.includes('~')) {
      rangeParts = token.split('~');
    } else if (token.includes('..')) {
      rangeParts = token.split('..');
    } else if (token.includes('至')) {
      rangeParts = token.split('至');
    }
    if (rangeParts && rangeParts.length === 2) {
      const start = parseAllowedDayToken(rangeParts[0], format);
      const end = parseAllowedDayToken(rangeParts[1], format);
      if (start && end) {
        if (!start.isAfter(end, 'day')) {
          let cur = start;
          let steps = 0;
          while (!cur.isAfter(end, 'day') && steps <= MAX_ALLOWED_RANGE_DAYS) {
            out.add(cur.format(DEFAULT_DATE_FORMAT));
            cur = cur.add(1, 'day');
            steps += 1;
          }
        }
        continue;
      }
    }
    const single = parseAllowedDayToken(token, format);
    if (single) {
      out.add(single.format(DEFAULT_DATE_FORMAT));
    }
  }
}

/**
 * Normalizes an allowedDates whitelist (array, delimited string with optional ranges, or Set)
 * into a Set of canonical YYYY-MM-DD strings.
 * Returns null when unrestricted (null / undefined / blank string).
 * Returns an empty Set when explicitly configured with an empty array [].
 */
export function normalizeAllowedDates(
  raw: string[] | string | Set<string> | null | undefined,
  format = DEFAULT_DATE_FORMAT
): Set<string> | null {
  if (raw == null) {
    return null;
  }
  if (raw instanceof Set) {
    return raw;
  }
  if (typeof raw === 'string') {
    if (!raw.trim()) {
      return null;
    }
    const set = new Set<string>();
    addAllowedDatesFromString(raw, set, format);
    return set;
  }
  if (Array.isArray(raw)) {
    const set = new Set<string>();
    for (const item of raw) {
      if (item == null) continue;
      addAllowedDatesFromString(String(item), set, format);
    }
    return set;
  }
  return null;
}

export function hasTimeTokens(format?: string): boolean {
  return Boolean(format && /[Hhms]/.test(format));
}

export function hasDateTokens(format?: string): boolean {
  return Boolean(format && /[YyDdM]/.test(format));
}

export function resolveValueType(valueType?: ValueTypeMode | string, showTime?: boolean): ValueTypeMode {
  if (valueType === 'time') return 'time';
  if (valueType === 'datetime') return 'datetime';
  if (valueType === 'date') return 'date';
  return showTime ? 'datetime' : 'date';
}

export function resolveEffectiveFormat(
  format?: string,
  showTimeOrType: boolean | ValueTypeMode = false,
  timeFormat = DEFAULT_TIME_FORMAT
): string {
  const base = (format || DEFAULT_DATE_FORMAT).trim() || DEFAULT_DATE_FORMAT;
  const tf = (timeFormat || DEFAULT_TIME_FORMAT).trim() || DEFAULT_TIME_FORMAT;
  const vt: ValueTypeMode =
    typeof showTimeOrType === 'string'
      ? showTimeOrType
      : showTimeOrType
        ? 'datetime'
        : 'date';

  if (vt === 'time') {
    if (!hasDateTokens(base) && hasTimeTokens(base)) {
      return base;
    }
    return tf;
  }
  if (vt === 'datetime') {
    if (hasTimeTokens(base)) {
      return base;
    }
    return `${base} ${tf}`;
  }
  return base;
}

function timePrecision(format: string): 'millisecond' | 'second' {
  return format.includes('SSS') ? 'millisecond' : 'second';
}

/**
 * Strictly parses a local calendar date, datetime, or time-only string without UTC conversion.
 * Rejects nonexistent calendar dates (e.g. 2026-02-30, 2025-02-29) and invalid clock times (e.g. 25:00:00).
 */
export function parseLocalDate(
  raw: unknown,
  format = DEFAULT_DATE_FORMAT,
  boundaryFallback?: 'start' | 'end',
  valueType?: ValueTypeMode
): Dayjs | null {
  if (raw == null) {
    return null;
  }
  const isTimeOnly = valueType === 'time' || (!hasDateTokens(format) && hasTimeTokens(format));
  const withTime = isTimeOnly || valueType === 'datetime' || hasTimeTokens(format);
  const precision = timePrecision(format);

  function normalize(value: Dayjs): Dayjs {
    if (isTimeOnly) {
      return dayjs().startOf('day').hour(value.hour()).minute(value.minute()).second(value.second())
        .millisecond(precision === 'millisecond' ? value.millisecond() : 0);
    }
    return value.startOf(withTime ? precision : 'day');
  }

  if (dayjs.isDayjs(raw) || raw instanceof Date) {
    const date = dayjs(raw);
    return date.isValid() ? normalize(date) : null;
  }

  const str = String(raw).trim();
  if (!str) return null;
  const parsed = dayjs(str, format, true);
  if (parsed.isValid() && parsed.format(format) === str) return normalize(parsed);
  if (isTimeOnly) return null;

  if (withTime && boundaryFallback) {
    const dateOnly = dayjs(str, DEFAULT_DATE_FORMAT, true);
    if (dateOnly.isValid() && dateOnly.format(DEFAULT_DATE_FORMAT) === str) {
      return boundaryFallback === 'end' ? dateOnly.endOf('day').startOf(precision) : dateOnly.startOf('day');
    }
  }

  return null;
}

export function formatLocalDate(d: Dayjs | null | undefined, format = DEFAULT_DATE_FORMAT): string {
  if (!d || !d.isValid()) {
    return '';
  }
  return d.format(format);
}

/**
 * Computes any of the 12 P0 natural-day preset ranges relative to `now`.
 */
export function computePresetRange(
  key: string,
  now: Dayjs = dayjs(),
  format = DEFAULT_DATE_FORMAT,
  showTime = false,
  firstDayOfWeek: FirstDayOfWeek = 1
): [string, string] | null {
  if (!PRESET_KEY_SET.has(key)) {
    return null;
  }
  const effectiveFmt = resolveEffectiveFormat(format, showTime ? 'datetime' : 'date');
  const withTime = showTime || hasTimeTokens(effectiveFmt);
  const today = now.startOf('day');
  const weekStartsOnSunday = normalizeFirstDayOfWeek(firstDayOfWeek) === 0;
  const startOfWeek = (day: Dayjs): Dayjs =>
    weekStartsOnSunday ? day.subtract(day.day(), 'day').startOf('day') : day.startOf('isoWeek');
  let start: Dayjs;
  let end: Dayjs;

  switch (key as QuickPresetKey) {
    case 'today':
      start = today;
      end = today;
      break;
    case 'yesterday':
      start = today.subtract(1, 'day');
      end = start;
      break;
    case 'last7Days':
      start = today.subtract(6, 'day');
      end = today;
      break;
    case 'last30Days':
      start = today.subtract(29, 'day');
      end = today;
      break;
    case 'thisWeek':
      start = startOfWeek(today);
      end = start.add(6, 'day').startOf('day');
      break;
    case 'lastWeek': {
      start = startOfWeek(today).subtract(7, 'day');
      end = start.add(6, 'day').startOf('day');
      break;
    }
    case 'thisMonth':
      start = today.startOf('month');
      end = today.endOf('month').startOf('day');
      break;
    case 'lastMonth': {
      const prev = today.subtract(1, 'month');
      start = prev.startOf('month');
      end = prev.endOf('month').startOf('day');
      break;
    }
    case 'thisQuarter':
      start = today.startOf('quarter');
      end = today.endOf('quarter').startOf('day');
      break;
    case 'lastQuarter': {
      const prev = today.startOf('quarter').subtract(1, 'day');
      start = prev.startOf('quarter');
      end = prev.endOf('quarter').startOf('day');
      break;
    }
    case 'thisYear':
      start = today.startOf('year');
      end = today.endOf('year').startOf('day');
      break;
    case 'ytd':
      start = today.startOf('year');
      end = today;
      break;
    default:
      return null;
  }

  const finalStart = start.startOf('day');
  const finalEnd = withTime ? end.endOf('day').startOf(timePrecision(effectiveFmt)) : end.startOf('day');
  return [formatLocalDate(finalStart, effectiveFmt), formatLocalDate(finalEnd, effectiveFmt)];
}

export function isDateOutOfBounds(
  d: Dayjs,
  minDate?: string,
  maxDate?: string,
  format = DEFAULT_DATE_FORMAT,
  valueType: ValueTypeMode = 'date',
  allowedDates?: string[] | string | Set<string> | null
): boolean {
  if (valueType === 'time') {
    return false;
  }
  const target = d.startOf('day');
  const min = parseLocalDate(minDate, format, 'start', valueType);
  if (min && target.isBefore(min.startOf('day'), 'day')) {
    return true;
  }
  const max = parseLocalDate(maxDate, format, 'end', valueType);
  if (max && target.isAfter(max.startOf('day'), 'day')) {
    return true;
  }
  const allowedSet = normalizeAllowedDates(allowedDates, format);
  if (allowedSet !== null && !allowedSet.has(target.format(DEFAULT_DATE_FORMAT))) {
    return true;
  }
  return false;
}

export function isPresetDisabled(
  range: [string, string],
  minDate?: string,
  maxDate?: string,
  format = DEFAULT_DATE_FORMAT,
  valueType: ValueTypeMode = 'date',
  allowedDates?: string[] | string | Set<string> | null
): boolean {
  const withTime = valueType === 'datetime' || hasTimeTokens(format);
  const unit = withTime ? timePrecision(format) : 'day';
  const start = parseLocalDate(range[0], format, 'start', valueType);
  const end = parseLocalDate(range[1], format, 'end', valueType);
  if (!start || !end) {
    return true;
  }
  const min = parseLocalDate(minDate, format, 'start', valueType);
  if (min && start.isBefore(min, unit)) {
    return true;
  }
  const max = parseLocalDate(maxDate, format, 'end', valueType);
  if (max && end.isAfter(max, unit)) {
    return true;
  }
  if (valueType !== 'time') {
    const allowedSet = normalizeAllowedDates(allowedDates, format);
    if (
      allowedSet !== null &&
      (!allowedSet.has(start.format(DEFAULT_DATE_FORMAT)) ||
        !allowedSet.has(end.format(DEFAULT_DATE_FORMAT)))
    ) {
      return true;
    }
  }
  return false;
}

export function buildPresetItems(
  enabledPresetsRaw: string | undefined,
  minDate?: string,
  maxDate?: string,
  format = DEFAULT_DATE_FORMAT,
  now: Dayjs = dayjs(),
  showTime = false,
  allowedDates?: string[] | string | Set<string> | null,
  firstDayOfWeek: FirstDayOfWeek = 1
): PresetItem[] {
  const vt: ValueTypeMode = showTime ? 'datetime' : 'date';
  const effectiveFmt = resolveEffectiveFormat(format, vt);
  const allowedSet = normalizeAllowedDates(allowedDates, effectiveFmt);
  // `undefined` / `null` means not configured (defaults to all presets).
  // An explicit empty string means the user unchecked every preset item.
  const resolvedRaw =
    enabledPresetsRaw == null ? DEFAULT_ENABLED_PRESETS : String(enabledPresetsRaw).trim();
  const requested =
    resolvedRaw.length > 0
      ? resolvedRaw
          .split(',')
          .map((s) => s.trim())
          .filter((s) => PRESET_KEY_SET.has(s))
      : [];

  const labelMap = new Map(ALL_PRESET_DEFINITIONS.map((p) => [p.key, p.label]));
  const seen = new Set<string>();
  const items: PresetItem[] = [];

  for (const key of requested) {
    if (seen.has(key)) {
      continue;
    }
    seen.add(key);
    const range = computePresetRange(key, now, effectiveFmt, showTime, firstDayOfWeek);
    if (!range) {
      continue;
    }
    items.push({
      key: key as QuickPresetKey,
      label: labelMap.get(key as QuickPresetKey) || key,
      range,
      disabled: isPresetDisabled(range, minDate, maxDate, effectiveFmt, vt, allowedSet),
    });
  }
  return items;
}

export interface SingleValidationResult {
  valid: boolean;
  errorMsg: string;
  normalized: SingleDateValue;
}

/**
 * Validates a single date, time, or datetime value against format, bounds, and allowBlank.
 */
export function validateSingleValue(
  raw: unknown,
  opts: {
    format?: string;
    valueType?: ValueTypeMode;
    showTime?: boolean;
    timeFormat?: string;
    minDate?: string;
    maxDate?: string;
    allowedDates?: string[] | string | Set<string> | null;
    allowBlank?: boolean;
    errorMsg?: string;
  } = {}
): SingleValidationResult {
  const vt = resolveValueType(opts.valueType, opts.showTime);
  const format = resolveEffectiveFormat(opts.format, vt, opts.timeFormat);
  const unit = vt === 'date' ? 'day' : timePrecision(format);
  const allowBlank = opts.allowBlank !== false;

  const isEmpty = raw == null || String(raw).trim() === '';
  if (isEmpty) {
    if (!allowBlank) {
      return {
        valid: false,
        errorMsg: opts.errorMsg || (vt === 'time' ? '请选择时间' : '请选择日期'),
        normalized: null,
      };
    }
    return { valid: true, errorMsg: '', normalized: null };
  }

  const parsed = parseLocalDate(raw, format, vt === 'datetime' ? 'start' : undefined, vt);
  if (!parsed) {
    return {
      valid: false,
      errorMsg: `格式无效，应为 ${format}`,
      normalized: null,
    };
  }

  const min = parseLocalDate(opts.minDate, format, 'start', vt);
  if (min && parsed.isBefore(min, unit)) {
    return {
      valid: false,
      errorMsg: `不能早于 ${formatLocalDate(min, format)}`,
      normalized: null,
    };
  }

  const max = parseLocalDate(opts.maxDate, format, 'end', vt);
  if (max && parsed.isAfter(max, unit)) {
    return {
      valid: false,
      errorMsg: `不能晚于 ${formatLocalDate(max, format)}`,
      normalized: null,
    };
  }

  if (vt !== 'time') {
    const allowedSet = normalizeAllowedDates(opts.allowedDates, format);
    if (allowedSet !== null && !allowedSet.has(parsed.format(DEFAULT_DATE_FORMAT))) {
      return {
        valid: false,
        errorMsg: '所选日期不在可选范围内',
        normalized: null,
      };
    }
  }

  return {
    valid: true,
    errorMsg: '',
    normalized: formatLocalDate(parsed, format),
  };
}

/**
 * Validates a range pair for date, time, or datetime mode.
 */
export function validateDateRange(
  pair: [unknown, unknown] | null | undefined,
  opts: {
    format?: string;
    valueType?: ValueTypeMode;
    showTime?: boolean;
    timeFormat?: string;
    minDate?: string;
    maxDate?: string;
    allowedDates?: string[] | string | Set<string> | null;
    allowBlank?: boolean;
    errorMsg?: string;
  } = {}
): DateRangeValidationResult {
  const vt = resolveValueType(opts.valueType, opts.showTime);
  const format = resolveEffectiveFormat(opts.format, vt, opts.timeFormat);
  const unit = vt === 'date' ? 'day' : timePrecision(format);
  const allowBlank = opts.allowBlank !== false;

  const startRaw = pair ? pair[0] : null;
  const endRaw = pair ? pair[1] : null;
  const isStartEmpty = startRaw == null || String(startRaw).trim() === '';
  const isEndEmpty = endRaw == null || String(endRaw).trim() === '';

  if (isStartEmpty && isEndEmpty) {
    if (!allowBlank) {
      return {
        valid: false,
        errorMsg: opts.errorMsg || (vt === 'time' ? '请选择时间范围' : '请选择日期范围'),
        normalized: null,
      };
    }
    return { valid: true, errorMsg: '', normalized: null };
  }

  if (isStartEmpty || isEndEmpty) {
    return {
      valid: false,
      errorMsg: vt === 'time' ? '请完整选择开始时间和结束时间' : '请完整选择开始日期和结束日期',
      normalized: null,
    };
  }

  const start = parseLocalDate(startRaw, format, vt === 'datetime' ? 'start' : undefined, vt);
  if (!start) {
    return {
      valid: false,
      errorMsg: `开始值格式无效，应为 ${format}`,
      normalized: null,
    };
  }

  const end = parseLocalDate(endRaw, format, vt === 'datetime' ? 'end' : undefined, vt);
  if (!end) {
    return {
      valid: false,
      errorMsg: `结束值格式无效，应为 ${format}`,
      normalized: null,
    };
  }

  if (start.isAfter(end, unit)) {
    return {
      valid: false,
      errorMsg: vt === 'time' ? '开始时间不能晚于结束时间' : '开始日期不能晚于结束日期',
      normalized: null,
    };
  }

  const min = parseLocalDate(opts.minDate, format, 'start', vt);
  if (min && start.isBefore(min, unit)) {
    return {
      valid: false,
      errorMsg: `开始值不能早于 ${formatLocalDate(min, format)}`,
      normalized: null,
    };
  }

  const max = parseLocalDate(opts.maxDate, format, 'end', vt);
  if (max && end.isAfter(max, unit)) {
    return {
      valid: false,
      errorMsg: `结束值不能晚于 ${formatLocalDate(max, format)}`,
      normalized: null,
    };
  }

  if (vt !== 'time') {
    const allowedSet = normalizeAllowedDates(opts.allowedDates, format);
    if (allowedSet !== null) {
      if (!allowedSet.has(start.format(DEFAULT_DATE_FORMAT))) {
        return {
          valid: false,
          errorMsg: '开始日期不在可选范围内',
          normalized: null,
        };
      }
      if (!allowedSet.has(end.format(DEFAULT_DATE_FORMAT))) {
        return {
          valid: false,
          errorMsg: '结束日期不在可选范围内',
          normalized: null,
        };
      }
    }
  }

  return {
    valid: true,
    errorMsg: '',
    normalized: [formatLocalDate(start, format), formatLocalDate(end, format)],
  };
}

export function parseExternalSingleValue(
  input: unknown,
  format = DEFAULT_DATE_FORMAT,
  valueType: ValueTypeMode = 'date'
): SingleDateValue | 'INVALID' {
  if (input == null) {
    return null;
  }
  if (Array.isArray(input)) {
    if (input.length === 0 || input[0] == null || String(input[0]).trim() === '') {
      return null;
    }
    const parsed = parseLocalDate(input[0], format, valueType === 'datetime' ? 'start' : undefined, valueType);
    return parsed ? formatLocalDate(parsed, format) : 'INVALID';
  }
  if (typeof input === 'string' && input.trim() === '') {
    return null;
  }
  const parsed = parseLocalDate(input, format, valueType === 'datetime' ? 'start' : undefined, valueType);
  return parsed ? formatLocalDate(parsed, format) : 'INVALID';
}

export function parseExternalValue(
  input: unknown,
  format = DEFAULT_DATE_FORMAT,
  separator = ',',
  valueType: ValueTypeMode = 'date'
): [string, string] | null | 'INVALID' {
  const fbStart = valueType === 'datetime' ? 'start' : undefined;
  const fbEnd = valueType === 'datetime' ? 'end' : undefined;

  if (input == null) {
    return null;
  }
  if (typeof input === 'string') {
    const trimmed = input.trim();
    if (!trimmed) {
      return null;
    }
    const sep = separator || ',';
    // Try every separator occurrence instead of blindly splitting on all of them.
    // This keeps round-tripping working when the separator characters also appear
    // inside the configured date format (e.g. separator "-" with "YYYY-MM-DD").
    let searchFrom = 0;
    while (searchFrom <= trimmed.length - sep.length) {
      const idx = trimmed.indexOf(sep, searchFrom);
      if (idx < 0) {
        break;
      }
      const left = trimmed.slice(0, idx).trim();
      const right = trimmed.slice(idx + sep.length).trim();
      if (left && right) {
        const start = parseLocalDate(left, format, fbStart, valueType);
        const end = parseLocalDate(right, format, fbEnd, valueType);
        if (start && end) {
          return [formatLocalDate(start, format), formatLocalDate(end, format)];
        }
      }
      searchFrom = idx + sep.length;
    }
    return 'INVALID';
  }
  if (Array.isArray(input)) {
    if (input.length === 0 || (input[0] == null && input[1] == null)) {
      return null;
    }
    if (input.length !== 2) {
      return 'INVALID';
    }
    const start = parseLocalDate(input[0], format, fbStart, valueType);
    const end = parseLocalDate(input[1], format, fbEnd, valueType);
    if (!start || !end) {
      return 'INVALID';
    }
    return [formatLocalDate(start, format), formatLocalDate(end, format)];
  }
  if (typeof input === 'object') {
    const obj = input as Record<string, unknown>;
    const rawStart = obj.startDate ?? obj.start ?? null;
    const rawEnd = obj.endDate ?? obj.end ?? null;
    if (
      (rawStart == null || String(rawStart).trim() === '') &&
      (rawEnd == null || String(rawEnd).trim() === '')
    ) {
      return null;
    }
    const start = parseLocalDate(rawStart, format, fbStart, valueType);
    const end = parseLocalDate(rawEnd, format, fbEnd, valueType);
    if (!start || !end) {
      return 'INVALID';
    }
    return [formatLocalDate(start, format), formatLocalDate(end, format)];
  }
  return 'INVALID';
}

// Both the pre-mount form lookup and the mounted widget must reject an
// invalid supplied value before falling back to the configured defaults.
export function resolveInitialSingleValue(opts: AntDateRangeOptions): SingleDateValue {
  const vt = resolveValueType(opts.valueType, opts.showTime);
  const format = resolveEffectiveFormat(opts.format, vt, opts.timeFormat);
  const parsed = parseExternalSingleValue(opts.value, format, vt);
  if (parsed && parsed !== 'INVALID') {
    const result = validateSingleValue(parsed, opts);
    if (result.valid) return result.normalized;
  }
  return resolveDefaultSingleValue(opts);
}

export function resolveInitialRange(opts: AntDateRangeOptions): DateRangePair {
  const vt = resolveValueType(opts.valueType, opts.showTime);
  const format = resolveEffectiveFormat(opts.format, vt, opts.timeFormat);
  const parsed = parseExternalValue(opts.value, format, opts.separator, vt);
  if (parsed && parsed !== 'INVALID') {
    const result = validateDateRange(parsed, opts);
    if (result.valid) return result.normalized;
  }
  return resolveDefaultRange(opts);
}

export function resolveDefaultSingleValue(
  opts: Pick<
    AntDateRangeOptions,
    | 'defaultQuickRange'
    | 'defaultStartDate'
    | 'minDate'
    | 'maxDate'
    | 'allowedDates'
    | 'format'
    | 'valueType'
    | 'showTime'
    | 'timeFormat'
    | 'firstDayOfWeek'
  >,
  now: Dayjs = dayjs()
): SingleDateValue {
  const vt = resolveValueType(opts.valueType, opts.showTime);
  const format = resolveEffectiveFormat(opts.format, vt, opts.timeFormat);

  if (vt !== 'time' && opts.defaultQuickRange && opts.defaultQuickRange.trim()) {
    const quick = computePresetRange(
      opts.defaultQuickRange.trim(),
      now,
      format,
      vt === 'datetime',
      normalizeFirstDayOfWeek(opts.firstDayOfWeek)
    );
    if (quick) {
      const check = validateSingleValue(quick[0], {
        format,
        valueType: vt,
        minDate: opts.minDate,
        maxDate: opts.maxDate,
        allowedDates: opts.allowedDates,
        allowBlank: true,
      });
      if (check.valid) {
        return check.normalized;
      }
    }
  }

  if (opts.defaultStartDate) {
    const check = validateSingleValue(opts.defaultStartDate, {
      format,
      valueType: vt,
      minDate: opts.minDate,
      maxDate: opts.maxDate,
      allowedDates: opts.allowedDates,
      allowBlank: true,
    });
    if (check.valid) {
      return check.normalized;
    }
  }

  return null;
}

export function resolveDefaultRange(
  opts: Pick<
    AntDateRangeOptions,
    | 'defaultQuickRange'
    | 'defaultStartDate'
    | 'defaultEndDate'
    | 'minDate'
    | 'maxDate'
    | 'allowedDates'
    | 'format'
    | 'valueType'
    | 'showTime'
    | 'timeFormat'
    | 'firstDayOfWeek'
  >,
  now: Dayjs = dayjs()
): DateRangePair {
  const vt = resolveValueType(opts.valueType, opts.showTime);
  const format = resolveEffectiveFormat(opts.format, vt, opts.timeFormat);

  if (vt !== 'time' && opts.defaultQuickRange && opts.defaultQuickRange.trim()) {
    const quick = computePresetRange(
      opts.defaultQuickRange.trim(),
      now,
      format,
      vt === 'datetime',
      normalizeFirstDayOfWeek(opts.firstDayOfWeek)
    );
    if (quick) {
      const check = validateDateRange(quick, {
        format,
        valueType: vt,
        minDate: opts.minDate,
        maxDate: opts.maxDate,
        allowedDates: opts.allowedDates,
        allowBlank: true,
      });
      if (check.valid) {
        return check.normalized;
      }
    }
  }

  if (opts.defaultStartDate || opts.defaultEndDate) {
    const check = validateDateRange([opts.defaultStartDate, opts.defaultEndDate], {
      format,
      valueType: vt,
      minDate: opts.minDate,
      maxDate: opts.maxDate,
      allowedDates: opts.allowedDates,
      allowBlank: true,
    });
    if (check.valid) {
      return check.normalized;
    }
  }

  return null;
}

export function rangeEquals(a: DateRangePair, b: DateRangePair): boolean {
  if (a === b) return true;
  if (!a || !b) return false;
  return a[0] === b[0] && a[1] === b[1];
}
