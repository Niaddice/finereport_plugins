import type { FRFormInstance, FRWidgetInstance } from '../types';

interface SourceForm extends FRFormInstance {
  getWidgetValueList: (widgets: Record<string, FRWidgetInstance>) => unknown;
  executeMultiElements: (...args: any[]) => void;
  pushLinkWidgetIntoList: NonNullable<FRFormInstance['pushLinkWidgetIntoList']>;
  executeCharts: NonNullable<FRFormInstance['executeCharts']>;
  executeElements: NonNullable<FRFormInstance['executeElements']>;
}

// Different date widgets may share a dependent field or report block. Only
// the latest request for each target on this form may update that target.
type Target = FRWidgetInstance | string;
const latestByForm = new WeakMap<FRFormInstance, Map<Target, object>>();

function targetKey(target: Target): Target {
  const name = typeof target === 'string' ? target : target.options?.widgetName;
  return name ? String(name).toUpperCase() : target;
}

// FineReport 10 content forms normally run form_getsource synchronously during
// afteredit. Keep the native dependency traversal and refresh order, but wait
// for the source response without blocking the date picker's closing paint.
export function createSourceLinkage(FR: any, form: FRFormInstance | undefined, owner: FRWidgetInstance) {
  let pending: (() => void) | undefined;

  function cancel() {
    if (pending) {
      pending();
      pending = undefined;
      FR.submitBtnEnable = true;
    }
  }

  function start(source: FRWidgetInstance): boolean {
    const f = form as SourceForm | undefined;
    const links = source.$linkWidget;
    const sessionID = f?.options?.form?.sessionID;
    if (!f || !links || !sessionID ||
        typeof f.executeMultiElements !== 'function' || typeof f.getWidgetValueList !== 'function' ||
        typeof f.pushLinkWidgetIntoList !== 'function' || typeof f.executeCharts !== 'function' ||
        typeof f.executeElements !== 'function' || typeof FR.ajax !== 'function' ||
        typeof FR.buildServletUrl !== 'function' || typeof FR.jsonDecode !== 'function' ||
        typeof FR.jsonEncode !== 'function') {
      return false;
    }
    // Charts and report blocks alone already use the non-blocking native path.
    if (!Object.keys(links.data).length && Object.values(links.value).every(
      w => w.xtype === 'chartwidget' || w.xtype === 'elementcase'
    )) return false;

    const targets: Record<string, FRWidgetInstance> = {};
    const group = { widgetNameList: [], chartWidgets: [], elementCaseWidgets: [] };
    for (const widget of Object.values(links.data)) widget.reset?.();
    const params = FR.jsonDecode(f.collectionValue());
    f.pushLinkWidgetIntoList(source, targets, group, params);
    pending?.();
    const latest = latestByForm.get(f) ?? new Map<Target, object>();
    latestByForm.set(f, latest);
    const keys = new Set([...Object.values(targets), ...group.chartWidgets, ...group.elementCaseWidgets].map(targetKey));
    const request = {};
    for (const key of keys) latest.set(key, request);
    const isCurrent = (target: Target) => latest.get(targetKey(target)) === request;
    const release = () => {
      for (const key of keys) {
        if (latest.get(key) === request) latest.delete(key);
      }
    };
    pending = release;

    const refresh = () => {
      const charts = [...new Set(group.chartWidgets)].filter(isCurrent);
      const elements = [...new Set(group.elementCaseWidgets)].filter(isCurrent);
      if (charts.length) f.executeCharts(charts);
      if (elements.length) f.executeElements(elements);
    };
    const value = owner.getValue();
    try {
      if (!group.widgetNameList.length) {
        refresh();
        cancel();
        return true;
      }
      FR.ajax({
        type: 'POST',
        async: true,
        url: FR.buildServletUrl({
          _: Date.now(), op: 'fr_form', cmd: 'form_getsource', sessionID,
          __widgetname__: group.widgetNameList,
          __widgetvalue__: f.getWidgetValueList(targets),
        }),
        data: { __parameters__: FR.jsonEncode(params) },
        complete(xhr: any, status: string) {
          if (pending !== release) return;
          try {
            if (status !== 'success' || owner.getValue() !== value || f.options?.form?.sessionID !== sessionID) return;
            const sources = FR.jsonDecode(xhr.responseText);
            for (const key of Object.keys(sources)) {
              const widget = targets[key] || targets[key.toUpperCase()];
              if (widget && isCurrent(widget)) widget.setSource?.(sources[key]);
            }
            refresh();
          } finally {
            if (pending === release) cancel();
          }
        },
      });
    } catch (error) {
      cancel();
      throw error;
    }
    return true;
  }

  // Only intercept this widget's synchronous native afteredit listener.
  // Never replace FR.ajax, prototypes or other widgets' request handlers.
  function notifyAfterEdit(notify: () => void) {
    const original = form?.fireWidgetValueChanged;
    if (!form || !original) return notify();
    const own = Object.prototype.hasOwnProperty.call(form, 'fireWidgetValueChanged');
    const dispatch = function (this: FRFormInstance, source: FRWidgetInstance) {
      if (source !== owner || !start(source)) return original.call(this, source);
    };
    form.fireWidgetValueChanged = dispatch;
    try {
      notify();
    } finally {
      if (form.fireWidgetValueChanged === dispatch) {
        if (own) form.fireWidgetValueChanged = original;
        else delete form.fireWidgetValueChanged;
      }
    }
  }

  return { start, notifyAfterEdit, cancel };
}
