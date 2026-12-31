import { createSourceLinkage } from './frmSources';
import type { FRFormInstance, FRLinkWidgetMap, FRWidgetInstance } from '../types';
import {
  normalizeFirstDayOfWeek,
  parseExternalSingleValue,
  parseExternalValue,
  resolveDefaultRange,
  resolveDefaultSingleValue,
  resolveEffectiveFormat,
  resolveValueType,
} from '../utils/date';

const GET_WIDGET_PATCHED_FLAG = '__frAntDateRangeGetWidgetPatched__';
const RESOLVE_VAR_PATCHED_FLAG = '__frAntDateRangeResolveVarPatched__';

export interface DualParamBinding {
  startProxy: FRWidgetInstance | null;
  endProxy: FRWidgetInstance | null;
  startKey: string;
  endKey: string;
  getProxyByKey: (upperKey: string) => FRWidgetInstance | null;
  syncExternalHiddenWidgets: (startVal: string, endVal: string) => void;
  notifyAfterEdit: (notify: () => void) => void;
  triggerLinkageOnce: (ownerHasNativeLink: boolean) => boolean;
  cleanup: () => void;
}

function normalizeParamKey(raw: unknown): string {
  if (raw == null) return '';
  let s = String(raw).trim();
  if (s.startsWith('$')) {
    s = s.substring(1).trim();
  }
  return s.toUpperCase();
}

function isDateParamOwnerOrProxyReady(form: FRFormInstance | undefined, upperKey: string): boolean {
  const widgets = (form as any)?.name_widgets;
  if (!widgets || typeof widgets !== 'object') {
    return false;
  }
  for (const key in widgets) {
    const w = widgets[key] as any;
    if (!w || w._destroyed || !w.options) {
      continue;
    }
    if (w.options._isAntDateRangeProxy) {
      if (
        normalizeParamKey(key) === upperKey ||
        normalizeParamKey(w.options.widgetName) === upperKey
      ) {
        return true;
      }
      continue;
    }
    if (!w.options._isAntDateRangeWidget) {
      continue;
    }
    const widgetKey = normalizeParamKey(w.options.widgetName || key);
    const singleParam = w.options.selectionMode === 'single' || w.options.paramMode === 'single';
    if (singleParam) {
      if (widgetKey === upperKey) {
        return true;
      }
      continue;
    }
    if (
      widgetKey === upperKey ||
      normalizeParamKey(w.options.startParamName || 'startDate') === upperKey ||
      normalizeParamKey(w.options.endParamName || 'endDate') === upperKey
    ) {
      return true;
    }
  }
  return false;
}

/**
 * Patches FR.Form.prototype.getWidgetByName so virtual dual-parameter proxies
 * survive FR.contentForm's `this.name_widgets = d.options.resultWidgets;` overwrite
 * right before `initLinkWidgetEvent` runs!
 *
 * When a report block (ElementCase) or chart (ChartWidget) in FRM Body depends on
 * `$startDate` / `$endDate`, FineReport calls `form.getWidgetByName("startDate")`
 * during `initLinkWidgetEvent` and `resolveVariable`. This patch resolves and
 * lazily re-attaches the proxy automatically.
 */
export function ensureFrmGetWidgetByNamePatch(FRGlobal: any): void {
  if (!FRGlobal || !FRGlobal.Form || !FRGlobal.Form.prototype) {
    return;
  }
  const proto = FRGlobal.Form.prototype;
  if (!proto[GET_WIDGET_PATCHED_FLAG] && typeof proto.getWidgetByName === 'function') {
    const originalGetWidgetByName = proto.getWidgetByName;
    proto.getWidgetByName = function patchedGetWidgetByName(this: FRFormInstance, name: string) {
      const found = originalGetWidgetByName.call(this, name);
      if (found != null) {
        return found;
      }
      if (!name || !this || !this.name_widgets) {
        return found;
      }

      const upper = normalizeParamKey(name);
      if (!upper) {
        return found;
      }

      for (const key in this.name_widgets) {
        const w = this.name_widgets[key] as any;
        if (!w || !w.options || !w.options._isAntDateRangeWidget || w.options.paramMode !== 'dual') {
          continue;
        }
        const binding: DualParamBinding | undefined = w._dualBinding;
        const proxy = binding ? binding.getProxyByKey(upper) : null;
        if (proxy) {
          // Re-attach lazily into current name_widgets map so subsequent lookups & collectionValue find it directly
          this.name_widgets[upper] = proxy;
          return proxy;
        }
      }
      return found;
    };
    proto[GET_WIDGET_PATCHED_FLAG] = true;
  }

  if (!proto[RESOLVE_VAR_PATCHED_FLAG] && typeof proto.resolveVariable === 'function') {
    const originalResolveVariable = proto.resolveVariable;
    proto.resolveVariable = function patchedResolveVariable(this: FRFormInstance, name: string) {
      const val = originalResolveVariable.call(this, name);
      if (val != null && val !== '') {
        return val;
      }
      const upper = normalizeParamKey(name);
      if (!upper || !this || !this.options) {
        return val;
      }
      // Once the matching widget or its dual parameter proxy exists, an empty
      // resolved value is intentional (e.g. the user cleared the control) and
      // must not be replaced with the designer default again.
      if (isDateParamOwnerOrProxyReady(this, upper)) {
        return val;
      }
      const fallback = resolveDefaultFromFormConfigTree(this.options, upper);
      return fallback !== undefined ? fallback : val;
    };
    proto[RESOLVE_VAR_PATCHED_FLAG] = true;
  }
}

/**
 * Resolves a default parameter value directly from a form's raw widget config tree.
 * Handles the case where a ChartWidget initializes BEFORE AntDateRangePicker during FR.createWidget(a)
 * and calls form.resolveVariable("startDate") before the date widget instance exists in name_widgets.
 */
function resolveDefaultFromFormConfigTree(node: any, upperKey: string, depth = 0): string | undefined {
  if (!node || typeof node !== 'object' || depth > 16) {
    return undefined;
  }

  if (node.type === 'antdaterangepicker' && node.needSubmit !== false) {
    const isSingle = node.selectionMode === 'single';
    const vt = resolveValueType(node.valueType, Boolean(node.showTime));
    const effectiveFmt = resolveEffectiveFormat(node.format, vt, node.timeFormat);
    const sep = node.separator || ',';
    const widgetKey = normalizeParamKey(node.widgetName);

    if (isSingle) {
      if (widgetKey === upperKey) {
        let singleVal: string | null = null;
        if (node.value !== undefined && node.value !== null && node.value !== '') {
          const parsed = parseExternalSingleValue(node.value, effectiveFmt, vt);
          if (parsed !== 'INVALID') singleVal = parsed;
        }
        if (!singleVal) {
          singleVal = resolveDefaultSingleValue({
            ...node,
            valueType: vt,
            format: effectiveFmt,
            firstDayOfWeek: normalizeFirstDayOfWeek(node.firstDayOfWeek),
          });
        }
        if (singleVal) return singleVal;
      }
    } else {
      const paramMode = node.paramMode === 'single' ? 'single' : 'dual';
      const startKey = normalizeParamKey(node.startParamName || 'startDate');
      const endKey = normalizeParamKey(node.endParamName || 'endDate');
      const matchesWidget = widgetKey === upperKey;
      const matchesStart = paramMode === 'dual' && startKey === upperKey;
      const matchesEnd = paramMode === 'dual' && endKey === upperKey;

      if (matchesWidget || matchesStart || matchesEnd) {
        let range: [string, string] | null = null;
        if (node.value !== undefined && node.value !== null && node.value !== '') {
          const parsed = parseExternalValue(node.value, effectiveFmt, sep, vt);
          if (parsed !== 'INVALID') range = parsed;
        }
        if (!range) {
          range = resolveDefaultRange({
            ...node,
            valueType: vt,
            format: effectiveFmt,
            firstDayOfWeek: normalizeFirstDayOfWeek(node.firstDayOfWeek),
          });
        }
        if (range) {
          if (matchesStart) return range[0];
          if (matchesEnd) return range[1];
          return `${range[0]}${sep}${range[1]}`;
        }
      }
    }
  }

  if (node.el && typeof node.el === 'object') {
    const found = resolveDefaultFromFormConfigTree(node.el, upperKey, depth + 1);
    if (found !== undefined) return found;
  }
  if (Array.isArray(node.items)) {
    for (const item of node.items) {
      const found = resolveDefaultFromFormConfigTree(item, upperKey, depth + 1);
      if (found !== undefined) return found;
    }
  }
  return undefined;
}

function createVirtualParamProxy(
  paramName: string,
  owner: FRWidgetInstance,
  role: 'start' | 'end'
): FRWidgetInstance {
  const listeners: Record<string, Array<(...args: any[]) => void>> = {};

  const proxy: FRWidgetInstance = {
    xtype: 'antdaterangepicker_param_proxy',
    options: {
      widgetName: paramName,
      needSubmit: true,
      _isAntDateRangeProxy: true,
      _ownerWidgetName: owner.options?.widgetName || '',
      _proxyRole: role,
    },
    getValue: () => {
      return role === 'start' ? (owner as any).getStartDate() : (owner as any).getEndDate();
    },
    getEditValue: () => {
      return role === 'start' ? (owner as any).getStartDate() : (owner as any).getEndDate();
    },
    setValue: (val: any, fireEvent?: boolean) => {
      if (role === 'start') {
        return (owner as any).setStartDate(val, fireEvent);
      }
      return (owner as any).setEndDate(val, fireEvent);
    },
    isValidate: () => true,
    reset: () => {
      // Reset is coordinated once on the owner widget
    },
    on: (event: string, fn: (...args: any[]) => void) => {
      if (!listeners[event]) {
        listeners[event] = [];
      }
      listeners[event].push(fn);
    },
    un: (event: string, fn?: (...args: any[]) => void) => {
      if (!listeners[event]) return;
      if (!fn) {
        delete listeners[event];
      } else {
        listeners[event] = listeners[event].filter((item) => item !== fn);
      }
    },
    fireEvent: (event: string, ...args: any[]) => {
      const list = listeners[event];
      if (!list) return true;
      for (const fn of list) {
        fn.apply(proxy, args);
      }
      return true;
    },
  };

  return proxy;
}

function collectMergedLinks(sources: Array<FRWidgetInstance | null | undefined>): FRLinkWidgetMap | null {
  const mergedData: Record<string, FRWidgetInstance> = {};
  const mergedValue: Record<string, FRWidgetInstance> = {};
  let count = 0;

  for (const src of sources) {
    if (!src || !src.$linkWidget) continue;
    if (src.$linkWidget.data) {
      for (const k in src.$linkWidget.data) {
        mergedData[k] = src.$linkWidget.data[k];
        count += 1;
      }
    }
    if (src.$linkWidget.value) {
      for (const k in src.$linkWidget.value) {
        mergedValue[k] = src.$linkWidget.value[k];
        count += 1;
      }
    }
  }

  return count > 0 ? { data: mergedData, value: mergedValue } : null;
}

function hasAnyParamMatch(depList: unknown, paramKeys: Set<string>): boolean {
  if (!Array.isArray(depList) || depList.length === 0) {
    return false;
  }
  for (const item of depList) {
    const key = normalizeParamKey(item);
    if (key && paramKeys.has(key)) {
      return true;
    }
  }
  return false;
}

/**
 * Scans form.name_widgets for any ElementCase (report block), ChartWidget, or dependent widget
 * whose widgetExeDependence / valueDependence / dependence references any of `paramKeys`.
 * Guarantees linkage even for widgets in lazy Tab blocks or when name_widgets was replaced after _init().
 */
function discoverDependentWidgetsInForm(
  form: FRFormInstance | undefined,
  owner: FRWidgetInstance,
  paramKeys: Set<string>
): FRLinkWidgetMap | null {
  if (!form || !form.name_widgets || paramKeys.size === 0) {
    return null;
  }

  const dataLinks: Record<string, FRWidgetInstance> = {};
  const valueLinks: Record<string, FRWidgetInstance> = {};
  let found = 0;

  for (const key in form.name_widgets) {
    const candidate = form.name_widgets[key];
    if (
      !candidate ||
      candidate === owner ||
      !candidate.options ||
      candidate.options._isAntDateRangeProxy
    ) {
      continue;
    }
    const cname = candidate.options.widgetName || key;

    if (
      hasAnyParamMatch(candidate.options.widgetExeDependence, paramKeys) ||
      hasAnyParamMatch(candidate.options.valueDependence, paramKeys)
    ) {
      valueLinks[cname] = candidate;
      found += 1;
    }
    if (hasAnyParamMatch(candidate.options.dependence, paramKeys)) {
      dataLinks[cname] = candidate;
      found += 1;
    }
  }

  return found > 0 ? { data: dataLinks, value: valueLinks } : null;
}

/**
 * Sets up dual-parameter registration and deduplicated FRM Body linkage for an AntDateRangePicker widget.
 */
export function setupDualParamAndFrmLinkage(
  FRGlobal: any,
  form: FRFormInstance | undefined,
  owner: FRWidgetInstance
): DualParamBinding {
  ensureFrmGetWidgetByNamePatch(FRGlobal);
  const sources = createSourceLinkage(FRGlobal, form, owner);

  const paramMode = owner.options?.paramMode === 'single' ? 'single' : 'dual';
  const ownerKey = normalizeParamKey(owner.options?.widgetName);
  const startParamName = String(owner.options?.startParamName || 'startDate').trim();
  const endParamName = String(owner.options?.endParamName || 'endDate').trim();
  const startKey = normalizeParamKey(startParamName);
  const endKey = normalizeParamKey(endParamName);

  let startProxy: FRWidgetInstance | null = null;
  let endProxy: FRWidgetInstance | null = null;

  if (paramMode === 'dual') {
    if (startKey && startKey !== ownerKey) {
      const existing = form?.name_widgets?.[startKey];
      if (!existing || existing.options?._isAntDateRangeProxy) {
        startProxy = createVirtualParamProxy(startParamName, owner, 'start');
        if (form && form.name_widgets) {
          form.name_widgets[startKey] = startProxy;
        }
      }
    }
    if (endKey && endKey !== ownerKey && endKey !== startKey) {
      const existing = form?.name_widgets?.[endKey];
      if (!existing || existing.options?._isAntDateRangeProxy) {
        endProxy = createVirtualParamProxy(endParamName, owner, 'end');
        if (form && form.name_widgets) {
          form.name_widgets[endKey] = endProxy;
        }
      }
    }
  }

  function getProxyByKey(upperKey: string): FRWidgetInstance | null {
    if (paramMode !== 'dual' || !upperKey) {
      return null;
    }
    if (startProxy && upperKey === startKey) {
      return startProxy;
    }
    if (endProxy && upperKey === endKey) {
      return endProxy;
    }
    return null;
  }

  function findExternalWidget(key: string, proxy: FRWidgetInstance | null): FRWidgetInstance | null {
    if (!form || !form.name_widgets || !key || key === ownerKey) {
      return null;
    }
    const w = form.name_widgets[key];
    if (!w || w === owner || w === proxy || w.options?._isAntDateRangeProxy) {
      return null;
    }
    return w;
  }

  function syncExternalHiddenWidgets(startVal: string, endVal: string) {
    if (paramMode !== 'dual') {
      return;
    }
    // Ensure proxies stay attached if form.name_widgets was replaced by FR.contentForm
    if (form && form.name_widgets) {
      if (startProxy && !form.name_widgets[startKey]) {
        form.name_widgets[startKey] = startProxy;
      }
      if (endProxy && !form.name_widgets[endKey]) {
        form.name_widgets[endKey] = endProxy;
      }
    }
    const extStart = findExternalWidget(startKey, startProxy);
    const extEnd = findExternalWidget(endKey, endProxy);
    if (extStart && typeof extStart.setValue === 'function') {
      extStart.setValue(startVal, false);
    }
    if (extEnd && typeof extEnd.setValue === 'function') {
      extEnd.setValue(endVal, false);
    }
  }

  function buildTrackedParamKeys(): Set<string> {
    const set = new Set<string>();
    if (ownerKey) set.add(ownerKey);
    if (paramMode === 'dual') {
      if (startKey) set.add(startKey);
      if (endKey) set.add(endKey);
    }
    return set;
  }

  function triggerLinkageOnce(ownerHasNativeLink: boolean): boolean {
    if (!form || typeof form.fireWidgetValueChanged !== 'function') {
      return false;
    }

    // Only dual-parameter range mode is bound to external start/end widgets.
    // Single date / single-parameter widgets must never absorb unrelated
    // widgets that happen to be named startDate/endDate.
    const extStart = paramMode === 'dual' ? findExternalWidget(startKey, startProxy) : null;
    const extEnd = paramMode === 'dual' ? findExternalWidget(endKey, endProxy) : null;
    const trackedKeys = buildTrackedParamKeys();
    const discovered = discoverDependentWidgetsInForm(form, owner, trackedKeys);
    const proxyLinks = collectMergedLinks([startProxy, endProxy, extStart, extEnd]);

    const mergedExtra: FRLinkWidgetMap = { data: {}, value: {} };
    let extraCount = 0;
    for (const map of [proxyLinks, discovered]) {
      if (!map) continue;
      for (const k in map.data) {
        mergedExtra.data[k] = map.data[k];
        extraCount += 1;
      }
      for (const k in map.value) {
        mergedExtra.value[k] = map.value[k];
        extraCount += 1;
      }
    }

    if (extraCount === 0) {
      return ownerHasNativeLink;
    }

    // If owner itself already has native FRM linkage attached, merge extra links into owner.$linkWidget
    // so FineReport's native AFTEREDIT handler refreshes every dependent report block / chart ONCE.
    if (ownerHasNativeLink && owner.$linkWidget) {
      Object.assign(owner.$linkWidget.data, mergedExtra.data);
      Object.assign(owner.$linkWidget.value, mergedExtra.value);
      return true;
    }

    // Otherwise execute the deduplicated merged linkage set ONCE directly
    const mergedAll = collectMergedLinks([owner, startProxy, endProxy, extStart, extEnd]);
    const finalData = Object.assign({}, mergedAll?.data || {}, mergedExtra.data);
    const finalValue = Object.assign({}, mergedAll?.value || {}, mergedExtra.value);
    if (Object.keys(finalData).length === 0 && Object.keys(finalValue).length === 0) {
      return false;
    }

    const carrier: FRWidgetInstance = {
      options: { widgetName: owner.options?.widgetName || '' },
      $linkWidget: { data: finalData, value: finalValue },
      getValue: () => owner.getValue(),
      setValue: (v: any) => owner.setValue(v, false),
    };
    if (!sources.start(carrier)) form.fireWidgetValueChanged(carrier);
    return true;
  }

  function cleanup() {
    sources.cancel();
    if (form && form.name_widgets) {
      if (startProxy && form.name_widgets[startKey] === startProxy) {
        delete form.name_widgets[startKey];
      }
      if (endProxy && form.name_widgets[endKey] === endProxy) {
        delete form.name_widgets[endKey];
      }
    }
    startProxy = null;
    endProxy = null;
  }

  return {
    notifyAfterEdit: sources.notifyAfterEdit,
    startProxy,
    endProxy,
    startKey,
    endKey,
    getProxyByKey,
    syncExternalHiddenWidgets,
    triggerLinkageOnce,
    cleanup,
  };
}

interface PendingFormSync {
  owners: Set<any>;
  isInParaPane: (widget: FRWidgetInstance) => boolean;
}

const pendingFormSyncs = new WeakMap<FRFormInstance, PendingFormSync>();

/**
 * Schedules a single coalesced post-initialization sync per form after FR.contentForm finishes
 * `this.name_widgets = d.options.resultWidgets; initLinkWidgetEvent(...);`.
 *
 * 1. Re-attaches dual-parameter proxies and syncs hidden widgets for all AntDateRangePicker widgets.
 * 2. In FRM Body (outside Parameter Pane), if any AntDateRangePicker has a non-empty default value,
 *    refreshes all dependent report blocks (ElementCase), charts (ChartWidget), and widgets ONCE
 *    so initial page entry and page refresh immediately receive the default date parameters.
 */
export function scheduleInitialDefaultSync(
  form: FRFormInstance | undefined,
  owner: any,
  isInParaPane: (widget: FRWidgetInstance) => boolean
): () => void {
  if (!form || !owner) {
    return () => {};
  }

  let entry = pendingFormSyncs.get(form);
  if (!entry) {
    entry = { owners: new Set(), isInParaPane };
    pendingFormSyncs.set(form, entry);

    const timerId = setTimeout(() => {
      const current = pendingFormSyncs.get(form);
      pendingFormSyncs.delete(form);
      if (!current) return;

      const aliveOwners: any[] = [];
      for (const w of current.owners) {
        if (!w || w._destroyed) continue;
        if (w._mountEl && typeof w._mountEl.isConnected === 'boolean' && !w._mountEl.isConnected) {
          continue;
        }
        aliveOwners.push(w);
      }
      if (aliveOwners.length === 0) return;

      // Phase 1: Re-attach dual-param proxies & sync external hidden widgets for all live widgets
      for (const w of aliveOwners) {
        const isSingle = typeof w._isSingleMode === 'function' ? w._isSingleMode() : w.options?.selectionMode === 'single';
        if (!isSingle && w._dualBinding) {
          const s = typeof w.getStartDate === 'function' ? w.getStartDate() : '';
          const e = typeof w.getEndDate === 'function' ? w.getEndDate() : '';
          w._dualBinding.syncExternalHiddenWidgets(s, e);
        }
      }

      // Phase 2: In FRM Body, refresh dependent widgets ONCE for any widget with an initial default value
      if (typeof form.fireWidgetValueChanged !== 'function') {
        return;
      }
      const mergedData: Record<string, FRWidgetInstance> = {};
      const mergedValue: Record<string, FRWidgetInstance> = {};

      for (const w of aliveOwners) {
        if (current.isInParaPane(w)) continue;
        const val = typeof w.getValue === 'function' ? w.getValue() : '';
        if (!val) continue;

        const paramMode = w.options?.paramMode === 'single' ? 'single' : 'dual';
        const ownerKey = normalizeParamKey(w.options?.widgetName);
        const startKey = normalizeParamKey(w.options?.startParamName || 'startDate');
        const endKey = normalizeParamKey(w.options?.endParamName || 'endDate');

        const trackedKeys = new Set<string>();
        if (ownerKey) trackedKeys.add(ownerKey);
        if (paramMode === 'dual') {
          if (startKey) trackedKeys.add(startKey);
          if (endKey) trackedKeys.add(endKey);
        }

        const binding: DualParamBinding | undefined = w._dualBinding;
        const discovered = discoverDependentWidgetsInForm(form, w, trackedKeys);
        const linked = collectMergedLinks([w, binding?.startProxy, binding?.endProxy]);

        for (const map of [linked, discovered]) {
          if (!map) continue;
          for (const k in map.data) mergedData[k] = map.data[k];
          for (const k in map.value) mergedValue[k] = map.value[k];
        }
      }

      if (Object.keys(mergedData).length === 0 && Object.keys(mergedValue).length === 0) {
        return;
      }

      const firstOwner = aliveOwners[0];
      const carrier: FRWidgetInstance = {
        options: { widgetName: firstOwner.options?.widgetName || '' },
        $linkWidget: { data: mergedData, value: mergedValue },
        getValue: () => firstOwner.getValue(),
        setValue: (v: any) => firstOwner.setValue(v, false),
      };
      form.fireWidgetValueChanged(carrier);
    }, 0);

    // Keep cancellation available if all owners are destroyed before tick
    (entry as any).timerId = timerId;
  }

  entry.owners.add(owner);

  return () => {
    const current = pendingFormSyncs.get(form);
    if (!current) return;
    current.owners.delete(owner);
    if (current.owners.size === 0) {
      clearTimeout((current as any).timerId);
      pendingFormSyncs.delete(form);
    }
  };
}

/**
 * Watches FRM Tab switches, card layout changes, container scroll, and window resize
 * so open popups never float detached across tabs or scaled canvases.
 */
export function bindFrmContainerLifecycle(
  FRGlobal: any,
  form: FRFormInstance | undefined,
  hostEl: HTMLElement | null,
  onDismiss: () => void
): () => void {
  const cleanups: Array<() => void> = [];

  if (form && typeof form.on === 'function') {
    const tabEvents = [
      FRGlobal?.Events?.TABCHANGE || 'tabchange',
      FRGlobal?.Events?.TABCHANGESTART || 'tabchangestart',
      FRGlobal?.Events?.CARDCHANGE || 'cardchange',
    ];
    for (const evt of tabEvents) {
      const fn = () => onDismiss();
      form.on(evt, fn);
      cleanups.push(() => {
        if (typeof form.un === 'function') {
          form.un(evt, fn);
        }
      });
    }
  }

  if (typeof window !== 'undefined') {
    const onResize = () => onDismiss();
    window.addEventListener('resize', onResize, { passive: true });
    cleanups.push(() => window.removeEventListener('resize', onResize));
  }

  if (hostEl && typeof hostEl.parentElement !== 'undefined') {
    let cur = hostEl.parentElement;
    const scrollHandler = () => onDismiss();
    let depth = 0;
    while (cur && depth < 12) {
      const style = typeof window !== 'undefined' && window.getComputedStyle ? window.getComputedStyle(cur) : null;
      const overflow = style ? `${style.overflow} ${style.overflowX} ${style.overflowY}` : '';
      if (/auto|scroll/.test(overflow)) {
        cur.addEventListener('scroll', scrollHandler, { passive: true });
        const target = cur;
        cleanups.push(() => target.removeEventListener('scroll', scrollHandler));
      }
      cur = cur.parentElement;
      depth += 1;
    }
  }

  return () => {
    for (const fn of cleanups) {
      fn();
    }
  };
}
