import type { FRFormInstance, FRWidgetInstance } from '../types';

const PATCHED_FLAG = '__frAntDateRangeCollectionPatched__';
const WT_PATCHED_FLAG = '__frAntDateRangeWtParamsPatched__';

function injectDualParamEntries(
  target: Record<string, any>,
  widgets: Iterable<FRWidgetInstance | null | undefined>
): void {
  for (const w of widgets) {
    if (
      w &&
      w.options &&
      w.options._isAntDateRangeWidget &&
      w.options.needSubmit !== false &&
      w.options.paramMode === 'dual'
    ) {
      const startName = String(w.options.startParamName || 'startDate').trim();
      const endName = String(w.options.endParamName || 'endDate').trim();
      const startVal = typeof (w as any).getStartDate === 'function' ? (w as any).getStartDate() : '';
      const endVal = typeof (w as any).getEndDate === 'function' ? (w as any).getEndDate() : '';
      if (startName) {
        target[startName.toUpperCase()] = startVal == null ? '' : startVal;
      }
      if (endName) {
        target[endName.toUpperCase()] = endVal == null ? '' : endVal;
      }
    }
  }
}

/**
 * Safely and idempotently patches FR.Form.prototype.collectionValue (and WT.ParameterPanel.prototype.getParameters
 * in FineReport 10.0 enhancement mode) so that any AntDateRangePicker widget in dual-parameter mode
 * atomically emits both startParamName and endParamName on initial load, refresh, and query submit.
 */
export function ensureDualParamCollectionPatch(FRGlobal: any, win?: any): void {
  if (FRGlobal && FRGlobal.Form && FRGlobal.Form.prototype) {
    const proto = FRGlobal.Form.prototype;
    if (!proto[PATCHED_FLAG] && typeof proto.collectionValue === 'function') {
      const originalCollectionValue = proto.collectionValue;
      proto.collectionValue = function patchedCollectionValue(this: FRFormInstance, extra?: Record<string, any>) {
        const rawJson = originalCollectionValue.call(this, extra);
        if (!this || !this.name_widgets || typeof rawJson !== 'string') {
          return rawJson;
        }

        const widgets = Object.values(this.name_widgets);
        let hasDualWidget = false;
        for (const w of widgets) {
          if (w && w.options && w.options._isAntDateRangeWidget && w.options.paramMode === 'dual') {
            hasDualWidget = true;
            break;
          }
        }
        if (!hasDualWidget) {
          return rawJson;
        }

        try {
          const decoded = FRGlobal.jsonDecode ? FRGlobal.jsonDecode(rawJson) : JSON.parse(rawJson);
          if (decoded && typeof decoded === 'object') {
            injectDualParamEntries(decoded, widgets);
            return FRGlobal.jsonEncode ? FRGlobal.jsonEncode(decoded) : JSON.stringify(decoded);
          }
        } catch {
          return rawJson;
        }
        return rawJson;
      };
      proto[PATCHED_FLAG] = true;
    }
  }

  const wtProto = win?.WT?.ParameterPanel?.prototype;
  if (wtProto && !wtProto[WT_PATCHED_FLAG] && typeof wtProto.getParameters === 'function') {
    const originalGetParameters = wtProto.getParameters;
    wtProto.getParameters = function patchedGetParameters(this: any) {
      const result = originalGetParameters.apply(this, arguments);
      if (!result || typeof result !== 'object' || !Array.isArray(this?.items)) {
        return result;
      }
      injectDualParamEntries(result, this.items);
      return result;
    };
    wtProto[WT_PATCHED_FLAG] = true;
  }
}

/**
 * Determines whether the widget lives inside a CPT or FRM Parameter Pane.
 */
export function isInParameterPane(widget: FRWidgetInstance, win: any): boolean {
  try {
    const form = widget.options?.form;
    const contentPane = typeof win?._g === 'function' ? win._g() : null;
    if (contentPane && contentPane.parameterEl && form && contentPane.parameterEl === form) {
      return true;
    }
    const el = widget.element && widget.element[0] ? widget.element[0] : widget.element;
    if (el && typeof el.closest === 'function') {
      if (
        el.closest(
          '.parameter-container, .para-container, .pmeter-container, [widgetname="para"], .fr-param-pane'
        )
      ) {
        return true;
      }
    }
  } catch {
    // Fallback false
  }
  return false;
}

/**
 * Triggers CPT / FRM Parameter Pane query submission cleanly once.
 */
export function triggerParameterAutoQuery(widget: FRWidgetInstance, win: any): boolean {
  try {
    const g = typeof win?._g === 'function' ? win._g() : null;
    if (!g) {
      return false;
    }
    if (typeof g.parameterCommit === 'function') {
      g.parameterCommit();
      return true;
    }
    const form = widget.options?.form;
    if (form && typeof form.parameterCommit === 'function') {
      form.parameterCommit();
      return true;
    }
  } catch {
    return false;
  }
  return false;
}

/**
 * Binds parameter panel collapse listener so open popups close immediately when collapsed.
 */
export function bindParameterCollapseDismiss(
  FRGlobal: any,
  win: any,
  onDismiss: () => void
): () => void {
  const cleanups: Array<() => void> = [];

  try {
    const g = typeof win?._g === 'function' ? win._g() : null;
    const collapseEvent = FRGlobal?.Events?.PARACOLLAPSE || 'paraCollapse';
    if (g && typeof g.on === 'function') {
      const handler = () => onDismiss();
      g.on(collapseEvent, handler);
      cleanups.push(() => {
        if (typeof g.un === 'function') {
          g.un(collapseEvent, handler);
        }
      });
    }
  } catch {
    // Ignore when _g is unavailable
  }

  if (typeof document !== 'undefined') {
    const docClick = (e: Event) => {
      const target = e.target as HTMLElement | null;
      if (
        target &&
        typeof target.closest === 'function' &&
        target.closest('.parameter-container-collapseimg-up, .parameter-container-collapseimg-down')
      ) {
        onDismiss();
      }
    };
    document.addEventListener('click', docClick, true);
    cleanups.push(() => document.removeEventListener('click', docClick, true));
  }

  return () => {
    for (const fn of cleanups) {
      fn();
    }
  };
}
