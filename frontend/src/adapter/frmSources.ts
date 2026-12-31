import type { FRFormInstance, FRWidgetInstance } from '../types';

interface SourceForm extends FRFormInstance {
  getWidgetValueList: (widgets: Record<string, FRWidgetInstance>) => unknown;
  executeMultiElements: (...args: any[]) => void;
  pushLinkWidgetIntoList: NonNullable<FRFormInstance['pushLinkWidgetIntoList']>;
  executeCharts: NonNullable<FRFormInstance['executeCharts']>;
  executeElements: NonNullable<FRFormInstance['executeElements']>;
}

// FineReport 10 content forms normally run form_getsource synchronously during
// afteredit. Keep the native dependency traversal and refresh order, but wait
// for the source response without blocking the date picker's closing paint.
export function createSourceLinkage(FR: any, form: FRFormInstance | undefined, owner: FRWidgetInstance) {
  let pending: object | undefined;

  function cancel() {
    if (pending) {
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
    const refresh = () => {
      f.executeCharts([...new Set(group.chartWidgets)]);
      f.executeElements([...new Set(group.elementCaseWidgets)]);
    };
    if (!group.widgetNameList.length) {
      FR.submitBtnEnable = true;
      refresh();
      return true;
    }

    const value = owner.getValue();
    const request = {};
    pending = request;
    try {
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
          if (pending !== request) return;
          cancel();
          if (status !== 'success' || owner.getValue() !== value || f.options?.form?.sessionID !== sessionID) return;
          const sources = FR.jsonDecode(xhr.responseText);
          for (const key of Object.keys(sources)) {
            const widget = targets[key] || targets[key.toUpperCase()];
            widget?.setSource?.(sources[key]);
          }
          refresh();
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
