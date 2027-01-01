import { describe, expect, it } from 'vitest';
import dayjs from 'dayjs';
import {
  buildPresetItems,
  computePresetRange,
  getDayjsLocaleForWeekStart,
  isDateOutOfBounds,
  normalizeAllowedDates,
  normalizeFirstDayOfWeek,
  parseExternalSingleValue,
  parseExternalValue,
  parseLocalDate,
  resolveDefaultRange,
  resolveDefaultSingleValue,
  resolveEffectiveFormat,
  validateDateRange,
  validateSingleValue,
} from '../src/utils/date';

describe('date utils - strict local calendar parsing & validation', () => {
  it('parses valid local calendar dates including leap day without UTC shift', () => {
    const leap = parseLocalDate('2024-02-29');
    expect(leap?.format('YYYY-MM-DD')).toBe('2024-02-29');
    expect(parseLocalDate('2025-02-29')).toBeNull();
    expect(parseLocalDate('2026-02-30')).toBeNull();
    expect(parseLocalDate('2026-13-01')).toBeNull();
    expect(parseLocalDate('not-a-date')).toBeNull();
  });

  it('preserves SSS in date/time input, day-end bounds and quick ranges', () => {
    const format = 'YYYY-MM-DD HH:mm:ss.SSS';
    const day = '2026-12-31';
    const last = day + ' 23:59:59.999';
    const time = 'HH:mm:ss.SSS';
    expect(parseLocalDate(day, format, 'end', 'datetime')?.format(format)).toBe(last);
    expect(parseLocalDate(new Date(2026, 11, 31, 23, 59, 59, 999), format)?.format(format)).toBe(last);
    expect(computePresetRange('today', dayjs(day), format, true)?.[1]).toBe(last);
    expect(validateSingleValue('14:00:00.125', { valueType: 'time', timeFormat: time }).normalized).toBe('14:00:00.125');
    const opts = { valueType: 'datetime' as const, format, maxDate: day };
    expect(validateDateRange([last, last], opts).valid).toBe(true);
    const earlier = day + ' 23:59:59.998';
    expect(validateDateRange([last, earlier], opts).valid).toBe(false);
    expect(validateSingleValue(last, { ...opts, maxDate: earlier }).valid).toBe(false);
  });

  it('validates same-day, cross-month, cross-year, order, min/max, and required rules', () => {
    expect(validateDateRange(['2026-01-15', '2026-01-15']).valid).toBe(true);
    expect(validateDateRange(['2025-12-20', '2026-01-10']).valid).toBe(true);

    const inverted = validateDateRange(['2026-02-10', '2026-01-15']);
    expect(inverted.valid).toBe(false);
    expect(inverted.errorMsg).toContain('不能晚于');

    const beforeMin = validateDateRange(['2026-01-01', '2026-01-15'], { minDate: '2026-01-05' });
    expect(beforeMin.valid).toBe(false);

    const afterMax = validateDateRange(['2026-01-10', '2026-01-31'], { maxDate: '2026-01-20' });
    expect(afterMax.valid).toBe(false);

    const requiredEmpty = validateDateRange(null, { allowBlank: false, errorMsg: '日期必填' });
    expect(requiredEmpty.valid).toBe(false);
    expect(requiredEmpty.errorMsg).toBe('日期必填');

    expect(validateDateRange(null, { allowBlank: true }).valid).toBe(true);
  });

  it('parses external values in string, array, and object formats', () => {
    expect(parseExternalValue('2026-01-01,2026-01-31')).toEqual(['2026-01-01', '2026-01-31']);
    expect(parseExternalValue('2026-01-01 ~ 2026-01-31', 'YYYY-MM-DD', '~')).toEqual(['2026-01-01', '2026-01-31']);
    expect(parseExternalValue(['2026-01-01', '2026-01-31'])).toEqual(['2026-01-01', '2026-01-31']);
    expect(parseExternalValue({ startDate: '2026-01-01', endDate: '2026-01-31' })).toEqual([
      '2026-01-01',
      '2026-01-31',
    ]);
    expect(parseExternalValue('')).toBeNull();
    expect(parseExternalValue('2026-02-30,2026-03-01')).toBe('INVALID');
  });
});

describe('date utils - 12 P0 quick presets & midnight recalculation', () => {
  // 2026-01-04 is Sunday -> Monday-based week is 2025-12-29 .. 2026-01-04
  const sundayAnchor = dayjs('2026-01-04');

  it('computes all 12 quick presets accurately with Monday as first day of week', () => {
    expect(computePresetRange('today', sundayAnchor)).toEqual(['2026-01-04', '2026-01-04']);
    expect(computePresetRange('yesterday', sundayAnchor)).toEqual(['2026-01-03', '2026-01-03']);
    expect(computePresetRange('last7Days', sundayAnchor)).toEqual(['2025-12-29', '2026-01-04']);
    expect(computePresetRange('last30Days', sundayAnchor)).toEqual(['2025-12-06', '2026-01-04']);
    expect(computePresetRange('thisWeek', sundayAnchor)).toEqual(['2025-12-29', '2026-01-04']);
    expect(computePresetRange('lastWeek', sundayAnchor)).toEqual(['2025-12-22', '2025-12-28']);
    expect(computePresetRange('thisMonth', sundayAnchor)).toEqual(['2026-01-01', '2026-01-31']);
    expect(computePresetRange('lastMonth', sundayAnchor)).toEqual(['2025-12-01', '2025-12-31']);
    expect(computePresetRange('thisQuarter', sundayAnchor)).toEqual(['2026-01-01', '2026-03-31']);
    expect(computePresetRange('lastQuarter', sundayAnchor)).toEqual(['2025-10-01', '2025-12-31']);
    expect(computePresetRange('thisYear', sundayAnchor)).toEqual(['2026-01-01', '2026-12-31']);
    expect(computePresetRange('ytd', sundayAnchor)).toEqual(['2026-01-01', '2026-01-04']);
  });

  it('handles leap-year February lastMonth properly', () => {
    const march2024 = dayjs('2024-03-10');
    expect(computePresetRange('lastMonth', march2024)).toEqual(['2024-02-01', '2024-02-29']);
  });

  it('disables presets that violate minDate or maxDate', () => {
    const items = buildPresetItems(
      'today,last7Days,thisYear',
      '2026-01-01',
      '2026-01-31',
      'YYYY-MM-DD',
      sundayAnchor
    );
    expect(items.find((i) => i.key === 'today')?.disabled).toBe(false);
    // last7Days starts 2025-12-29 < minDate 2026-01-01 -> disabled
    expect(items.find((i) => i.key === 'last7Days')?.disabled).toBe(true);
    // thisYear ends 2026-12-31 > maxDate 2026-01-31 -> disabled
    expect(items.find((i) => i.key === 'thisYear')?.disabled).toBe(true);
  });

  it('recalculates dynamic defaults across midnight', () => {
    const day1 = resolveDefaultRange({ defaultQuickRange: 'today' }, dayjs('2026-05-01'));
    const day2 = resolveDefaultRange({ defaultQuickRange: 'today' }, dayjs('2026-05-02'));
    expect(day1).toEqual(['2026-05-01', '2026-05-01']);
    expect(day2).toEqual(['2026-05-02', '2026-05-02']);
  });
});

describe('date utils - configurable week start (FineReport server preference)', () => {
  const sundayAnchor = dayjs('2026-01-04');

  it('registers isolated Sunday/Monday Day.js locales without polluting global zh-cn', () => {
    expect(dayjs.locale()).toBe('zh-cn');
    expect(dayjs.Ls['zh-cn-sun'].weekStart).toBe(0);
    expect(dayjs.Ls['zh-cn-mon'].weekStart).toBe(1);
    expect(dayjs().locale('zh-cn-sun').localeData().firstDayOfWeek()).toBe(0);
    expect(dayjs().locale('zh-cn-mon').localeData().firstDayOfWeek()).toBe(1);
    expect(dayjs().locale('zh-cn').localeData().firstDayOfWeek()).toBe(1);
    expect(dayjs.locale()).toBe('zh-cn');

    expect(normalizeFirstDayOfWeek(0)).toBe(0);
    expect(normalizeFirstDayOfWeek('0')).toBe(0);
    expect(normalizeFirstDayOfWeek('sunday')).toBe(0);
    expect(normalizeFirstDayOfWeek('SUN')).toBe(0);
    expect(normalizeFirstDayOfWeek(1)).toBe(1);
    expect(normalizeFirstDayOfWeek('1')).toBe(1);
    expect(normalizeFirstDayOfWeek(undefined)).toBe(1);
    expect(normalizeFirstDayOfWeek('unexpected')).toBe(1);

    expect(getDayjsLocaleForWeekStart(0)).toBe('zh-cn-sun');
    expect(getDayjsLocaleForWeekStart(1)).toBe('zh-cn-mon');
  });

  it('computes thisWeek/lastWeek, presets, and defaults according to week start', () => {
    expect(computePresetRange('thisWeek', sundayAnchor, 'YYYY-MM-DD', false, 0)).toEqual([
      '2026-01-04',
      '2026-01-10',
    ]);
    expect(computePresetRange('lastWeek', sundayAnchor, 'YYYY-MM-DD', false, 0)).toEqual([
      '2025-12-28',
      '2026-01-03',
    ]);
    expect(computePresetRange('thisWeek', sundayAnchor, 'YYYY-MM-DD', false, 1)).toEqual([
      '2025-12-29',
      '2026-01-04',
    ]);
    expect(computePresetRange('lastWeek', sundayAnchor, 'YYYY-MM-DD', false, 1)).toEqual([
      '2025-12-22',
      '2025-12-28',
    ]);

    const sundayItems = buildPresetItems(
      'thisWeek,lastWeek',
      '',
      '',
      'YYYY-MM-DD',
      sundayAnchor,
      false,
      null,
      0
    );
    expect(sundayItems.find((i) => i.key === 'thisWeek')?.range).toEqual([
      '2026-01-04',
      '2026-01-10',
    ]);
    expect(sundayItems.find((i) => i.key === 'lastWeek')?.range).toEqual([
      '2025-12-28',
      '2026-01-03',
    ]);

    const mondayItems = buildPresetItems(
      'thisWeek,lastWeek',
      '',
      '',
      'YYYY-MM-DD',
      sundayAnchor,
      false,
      null,
      1
    );
    expect(mondayItems.find((i) => i.key === 'thisWeek')?.range).toEqual([
      '2025-12-29',
      '2026-01-04',
    ]);

    expect(
      resolveDefaultRange({ defaultQuickRange: 'thisWeek', firstDayOfWeek: 0 }, sundayAnchor)
    ).toEqual(['2026-01-04', '2026-01-10']);
    expect(
      resolveDefaultSingleValue({ defaultQuickRange: 'thisWeek', firstDayOfWeek: 0 }, sundayAnchor)
    ).toBe('2026-01-04');
    expect(
      resolveDefaultRange({ defaultQuickRange: 'thisWeek', firstDayOfWeek: 1 }, sundayAnchor)
    ).toEqual(['2025-12-29', '2026-01-04']);
  });
});

describe('date utils - showTime (HH:mm:ss) support', () => {
  it('preserves HH:mm:ss and validates second-level ordering & bounds', () => {
    const ok = validateDateRange(['2026-01-15 08:30:00', '2026-01-15 17:45:30'], {
      format: 'YYYY-MM-DD',
      showTime: true,
      timeFormat: 'HH:mm:ss',
      minDate: '2026-01-15 08:00:00',
      maxDate: '2026-01-15 18:00:00',
    });
    expect(ok.valid).toBe(true);
    expect(ok.normalized).toEqual(['2026-01-15 08:30:00', '2026-01-15 17:45:30']);

    const invertedSameDay = validateDateRange(['2026-01-15 18:00:00', '2026-01-15 09:00:00'], {
      showTime: true,
    });
    expect(invertedSameDay.valid).toBe(false);

    // Date-only min/max bounds expand to 00:00:00 .. 23:59:59 in showTime mode
    const withinDateBounds = validateDateRange(['2026-01-15 00:00:00', '2026-01-15 23:59:59'], {
      showTime: true,
      minDate: '2026-01-15',
      maxDate: '2026-01-15',
    });
    expect(withinDateBounds.valid).toBe(true);
  });

  it('computes quick presets with 00:00:00 to 23:59:59 when showTime is enabled', () => {
    const anchor = dayjs('2026-06-10 14:22:33');
    expect(computePresetRange('today', anchor, 'YYYY-MM-DD', true)).toEqual([
      '2026-06-10 00:00:00',
      '2026-06-10 23:59:59',
    ]);
    expect(computePresetRange('last7Days', anchor, 'YYYY-MM-DD', true)).toEqual([
      '2026-06-04 00:00:00',
      '2026-06-10 23:59:59',
    ]);
  });

  it('supports time-only and single selection modes across date, time, and datetime', () => {
    expect(resolveEffectiveFormat('YYYY-MM-DD', 'time', 'HH:mm:ss')).toBe('HH:mm:ss');
    expect(resolveEffectiveFormat('YYYY-MM-DD', 'time', 'HH:mm')).toBe('HH:mm');
    expect(resolveEffectiveFormat('YYYY-MM-DD', 'datetime', 'HH:mm:ss')).toBe('YYYY-MM-DD HH:mm:ss');
    expect(resolveEffectiveFormat('YYYY-MM-DD', 'date', 'HH:mm:ss')).toBe('YYYY-MM-DD');

    // Time range validation
    const timeRangeOk = validateDateRange(['08:30:00', '17:45:00'], {
      valueType: 'time',
      minDate: '08:00:00',
      maxDate: '18:00:00',
    });
    expect(timeRangeOk.valid).toBe(true);
    expect(timeRangeOk.normalized).toEqual(['08:30:00', '17:45:00']);

    expect(validateDateRange(['18:00:00', '08:00:00'], { valueType: 'time' }).valid).toBe(false);
    expect(validateDateRange(['25:00:00', '26:00:00'], { valueType: 'time' }).valid).toBe(false);

    // Single mode validation for date, time, datetime
    expect(validateSingleValue('2026-05-20', { valueType: 'date' }).normalized).toBe('2026-05-20');
    expect(validateSingleValue('09:15:30', { valueType: 'time' }).normalized).toBe('09:15:30');
    expect(
      validateSingleValue('2026-05-20 09:15:30', { valueType: 'datetime' }).normalized
    ).toBe('2026-05-20 09:15:30');
    expect(
      validateSingleValue('07:59:59', { valueType: 'time', minDate: '08:00:00' }).valid
    ).toBe(false);

    expect(parseExternalSingleValue('14:20:00', 'HH:mm:ss', 'time')).toBe('14:20:00');
    expect(
      resolveDefaultSingleValue(
        { defaultStartDate: '09:00:00', valueType: 'time', timeFormat: 'HH:mm:ss' },
        dayjs('2026-06-10')
      )
    ).toBe('09:00:00');

    // Custom date & time formats (e.g. YYYY/MM/DD, YYYY年MM月DD日, HH时mm分)
    expect(
      validateSingleValue('2026/05/20', { valueType: 'date', format: 'YYYY/MM/DD' }).normalized
    ).toBe('2026/05/20');
    expect(
      validateSingleValue('2026年05月20日', { valueType: 'date', format: 'YYYY年MM月DD日' }).normalized
    ).toBe('2026年05月20日');
    expect(
      validateDateRange(['09时30分', '18时00分'], { valueType: 'time', timeFormat: 'HH时mm分' }).normalized
    ).toEqual(['09时30分', '18时00分']);
  });
});

describe('date utils - allowedDates whitelist & formula date sets', () => {
  it('normalizes array, delimited string, range tokens, and distinguishes null vs empty array', () => {
    expect(normalizeAllowedDates(null)).toBeNull();
    expect(normalizeAllowedDates(undefined)).toBeNull();
    expect(normalizeAllowedDates('   ')).toBeNull();

    const emptySet = normalizeAllowedDates([]);
    expect(emptySet).not.toBeNull();
    expect(emptySet?.size).toBe(0);

    const parsed = normalizeAllowedDates('2026-01-01, 2026/01/03~2026/01/05; 20260110\n2026年01月12日');
    expect(Array.from(parsed || [])).toEqual([
      '2026-01-01',
      '2026-01-03',
      '2026-01-04',
      '2026-01-05',
      '2026-01-10',
      '2026-01-12',
    ]);
  });

  it('filters calendar dates, quick presets, single/range validation, and defaults against allowedDates', () => {
    const allowed = ['2026-01-01', '2026-01-04', '2026-01-10', '2026-01-20'];

    expect(isDateOutOfBounds(dayjs('2026-01-04'), '', '', 'YYYY-MM-DD', 'date', allowed)).toBe(false);
    expect(isDateOutOfBounds(dayjs('2026-01-05'), '', '', 'YYYY-MM-DD', 'date', allowed)).toBe(true);
    // Empty whitelist disables every date
    expect(isDateOutOfBounds(dayjs('2026-01-04'), '', '', 'YYYY-MM-DD', 'date', [])).toBe(true);

    // Intersects with minDate / maxDate
    expect(isDateOutOfBounds(dayjs('2026-01-01'), '2026-01-02', '2026-01-15', 'YYYY-MM-DD', 'date', allowed)).toBe(true);
    expect(isDateOutOfBounds(dayjs('2026-01-10'), '2026-01-02', '2026-01-15', 'YYYY-MM-DD', 'date', allowed)).toBe(false);

    // Single & range validation (range checks endpoints, allowing discrete trading/data days)
    expect(validateSingleValue('2026-01-10', { allowedDates: allowed }).valid).toBe(true);
    expect(validateSingleValue('2026-01-11', { allowedDates: allowed }).valid).toBe(false);
    expect(validateDateRange(['2026-01-04', '2026-01-20'], { allowedDates: allowed }).valid).toBe(true);
    expect(validateDateRange(['2026-01-04', '2026-01-15'], { allowedDates: allowed }).valid).toBe(false);

    // Presets respect allowedDates
    const presets = buildPresetItems('today,yesterday', '', '', 'YYYY-MM-DD', dayjs('2026-01-04'), false, allowed);
    expect(presets.find((p) => p.key === 'today')?.disabled).toBe(false);
    expect(presets.find((p) => p.key === 'yesterday')?.disabled).toBe(true);

    // Default resolution respects allowedDates
    expect(
      resolveDefaultRange({
        defaultStartDate: '2026-01-01',
        defaultEndDate: '2026-01-10',
        allowedDates: allowed,
      })
    ).toEqual(['2026-01-01', '2026-01-10']);
    expect(
      resolveDefaultRange({
        defaultStartDate: '2026-01-01',
        defaultEndDate: '2026-01-09',
        allowedDates: allowed,
      })
    ).toBeNull();
  });
});
