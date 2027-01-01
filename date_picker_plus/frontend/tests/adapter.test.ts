import { describe, expect, it, vi } from 'vitest';
import {
  encodeFineReportWidgetUrl,
  registerFineReportWidget,
  WIDGET_XTYPE,
} from '../src/adapter/widget';
import type { FRFormInstance, FRWidgetInstance } from '../src/types';

function createMockFineReportEnv() {
  const shortcuts: Record<string, any> = {};
  const parameterCommitSpy = vi.fn();

  function makeElement() {
    const div = document.createElement('div');
    document.body.appendChild(div);
    const jqLike: any = [div];
    jqLike.css = (obj: Record<string, any>) => {
      for (const k in obj) {
        (div.style as any)[k] = typeof obj[k] === 'number' ? `${obj[k]}px` : obj[k];
      }
      return jqLike;
    };
    jqLike.toggle = (show: boolean) => {
      div.style.display = show ? '' : 'none';
      return jqLike;
    };
    return jqLike;
  }

  const MockBaseEditor: any = function (this: any, config: Record<string, any>) {
    this._events = {};
    this.options = Object.assign({}, this._defaultConfig(), config);
    this.element = makeElement();
    this._init();
  };
  MockBaseEditor.prototype._defaultConfig = function () {
    return {};
  };
  MockBaseEditor.prototype._init = function () {};
  MockBaseEditor.prototype.on = function (event: string, fn: (...args: any[]) => void) {
    if (!this._events[event]) this._events[event] = [];
    this._events[event].push(fn);
  };
  MockBaseEditor.prototype.un = function (event: string, fn?: (...args: any[]) => void) {
    if (!this._events[event]) return;
    this._events[event] = fn ? this._events[event].filter((f: any) => f !== fn) : [];
  };
  MockBaseEditor.prototype.fireEvent = function (event: string, ...args: any[]) {
    const list = this._events[event] || [];
    for (const fn of list) {
      fn.apply(this, args);
    }
    return true;
  };
  MockBaseEditor.prototype.doResize = function () {};
  MockBaseEditor.prototype.setEnable = function () {};
  MockBaseEditor.prototype.destroy = function () {};

  class MockForm implements FRFormInstance {
    name_widgets: Record<string, FRWidgetInstance> = {};
    options?: Record<string, any>;
    private _events: Record<string, Array<(...args: any[]) => void>> = {};
    executedCharts: string[] = [];
    executedElements: string[] = [];
    fireWidgetValueChangedCount = 0;

    addWidget(widget: FRWidgetInstance) {
      this.name_widgets[widget.options.widgetName.toUpperCase()] = widget;
    }

    getWidgetByName(name: string) {
      const clean = name.startsWith('$') ? name.substring(1) : name;
      return this.name_widgets[clean.toUpperCase()] || null;
    }

    resolveVariable(name: string) {
      const w = this.getWidgetByName(name);
      return w ? w.getValue() : null;
    }

    collectionValue(extra?: Record<string, any>) {
      const e: Record<string, any> = {};
      for (const k in this.name_widgets) {
        const b = this.name_widgets[k];
        if (b.options.needSubmit !== true) continue;
        if (b.options.widgetName) {
          const v = b.getValue();
          e[b.options.widgetName.toUpperCase()] = v === undefined ? null : v;
        }
      }
      if (extra) {
        Object.assign(e, extra);
      }
      return JSON.stringify(e);
    }

    initLinkWidgetEvent(target: FRWidgetInstance) {
      const deps: string[] = target.options.widgetExeDependence || [];
      for (const dep of deps) {
        const w = this.getWidgetByName(dep);
        if (w && w !== target) {
          if (!w.$linkWidget) {
            w.$linkWidget = { data: {}, value: {} };
            w.on?.('afteredit', () => {
              this.fireWidgetValueChanged(w);
            });
          }
          w.$linkWidget.value[target.options.widgetName] = target;
        }
      }
    }

    fireWidgetValueChanged(widget: FRWidgetInstance) {
      this.fireWidgetValueChangedCount += 1;
      if (!widget.$linkWidget) return;
      const seen = new Set<string>();
      for (const name in widget.$linkWidget.value) {
        if (seen.has(name)) continue;
        seen.add(name);
        const child = widget.$linkWidget.value[name];
        if (child.xtype === 'chartwidget') {
          this.executedCharts.push(name);
        } else if (child.xtype === 'elementcase') {
          this.executedElements.push(name);
        }
      }
    }

    on(event: string, fn: (...args: any[]) => void) {
      if (!this._events[event]) this._events[event] = [];
      this._events[event].push(fn);
    }

    un(event: string, fn?: (...args: any[]) => void) {
      if (!this._events[event]) return;
      this._events[event] = fn ? this._events[event].filter((f) => f !== fn) : [];
    }
  }

  const FR: any = {
    Events: {
      AFTEREDIT: 'afteredit',
      CHANGE: 'change',
      STOPEDIT: 'stopedit',
      PARACOLLAPSE: 'paraCollapse',
      TABCHANGE: 'tabchange',
      TABCHANGESTART: 'tabchangestart',
      CARDCHANGE: 'cardchange',
    },
    BaseEditor: MockBaseEditor,
    Form: MockForm,
    jsonEncode: (obj: any) => JSON.stringify(obj),
    jsonDecode: (str: string) => JSON.parse(str),
    extend: (Super: any, proto: Record<string, any>) => {
      const Sub: any = function (this: any, config: any) {
        Super.call(this, config);
      };
      Sub.prototype = Object.create(Super.prototype);
      Sub.prototype.constructor = Sub;
      Object.assign(Sub.prototype, proto);
      Sub.superclass = Super.prototype;
      return Sub;
    },
  };

  const $: any = {
    extend: (...args: any[]) => Object.assign({}, ...args),
    shortcut: (name: string, ctor: any) => {
      shortcuts[name] = ctor;
    },
  };

  const paraForm = new MockForm();
  const win: any = {
    FR,
    $,
    _g: () => ({
      parameterEl: paraForm,
      parameterCommit: parameterCommitSpy,
      on: vi.fn(),
      un: vi.fn(),
    }),
  };

  registerFineReportWidget(win);
  return { win, FR, $, shortcuts, paraForm, MockForm, parameterCommitSpy };
}

function openWidgetPopup(widget: any): HTMLElement {
  const rootEl = widget.element[0] as HTMLElement;
  const input = rootEl.querySelector('input') as HTMLInputElement;
  input.dispatchEvent(new MouseEvent('mousedown', { bubbles: true }));
  input.click();
  return rootEl;
}

function readFirstCalendarPanel(dropdown: HTMLElement | null) {
  if (!dropdown) {
    return { headers: [] as string[], dayOneColumn: -1 };
  }
  const panels = Array.from(dropdown.querySelectorAll('.fr-ant-picker-panel'));
  const panel =
    panels.find((p) => p.querySelector('.fr-ant-picker-body thead th')) || dropdown;
  const headers = Array.from(panel.querySelectorAll('.fr-ant-picker-body thead th')).map((th) =>
    (th.textContent || '').trim()
  );
  const dayOne = panel.querySelector('.fr-ant-picker-cell[title="2026-01-01"]');
  const dayOneColumn =
    dayOne && dayOne.parentElement
      ? Array.from(dayOne.parentElement.children).indexOf(dayOne)
      : -1;
  return { headers, dayOneColumn };
}

describe('FineReport 10.0 AntDateRangePicker adapter', () => {
  it('registers xtype shortcut and emits atomic dual parameters in collectionValue', () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    expect(shortcuts[WIDGET_XTYPE]).toBeDefined();

    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      paramMode: 'dual',
      startParamName: 'startDate',
      endParamName: 'endDate',
      defaultStartDate: '2026-01-01',
      defaultEndDate: '2026-01-31',
    });
    paraForm.addWidget(widget);

    expect(widget.getStartDate()).toBe('2026-01-01');
    expect(widget.getEndDate()).toBe('2026-01-31');
    expect(widget.getValue()).toBe('2026-01-01,2026-01-31');

    const payload1 = JSON.parse(paraForm.collectionValue());
    expect(payload1.STARTDATE).toBe('2026-01-01');
    expect(payload1.ENDDATE).toBe('2026-01-31');

    // Update atomically
    expect(widget.setValue(['2026-02-01', '2026-02-28'], false)).toBe(true);
    const payload2 = JSON.parse(paraForm.collectionValue());
    expect(payload2.STARTDATE).toBe('2026-02-01');
    expect(payload2.ENDDATE).toBe('2026-02-28');
    expect(paraForm.resolveVariable('startDate')).toBe('2026-02-01');
    expect(paraForm.resolveVariable('endDate')).toBe('2026-02-28');

    // Invalid setValue does NOT overwrite last valid value
    expect(widget.setValue(['2026-02-30', '2026-03-01'], true)).toBe(false);
    expect(widget.getStartDate()).toBe('2026-02-01');
    expect(widget.getEndDate()).toBe('2026-02-28');

    widget.destroy();
    // Proxies removed cleanly on destroy
    expect(paraForm.name_widgets['STARTDATE']).toBeUndefined();
    expect(paraForm.name_widgets['ENDDATE']).toBeUndefined();
  });

  it('supports single-parameter mode with custom separator', () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      paramMode: 'single',
      separator: '|',
      defaultStartDate: '2026-03-01',
      defaultEndDate: '2026-03-15',
    });
    paraForm.addWidget(widget);

    const payload = JSON.parse(paraForm.collectionValue());
    expect(payload.DATERANGE).toBe('2026-03-01|2026-03-15');
    expect(payload.STARTDATE).toBeUndefined();
    widget.destroy();
  });

  it('triggers FRM Body linkage exactly once per change and isolates independent instances', () => {
    const { shortcuts, MockForm } = createMockFineReportEnv();
    const bodyForm = new MockForm();

    const w1 = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'range1',
      form: bodyForm,
      paramMode: 'dual',
      startParamName: 'startDate1',
      endParamName: 'endDate1',
      defaultStartDate: '2026-01-01',
      defaultEndDate: '2026-01-31',
    });
    bodyForm.addWidget(w1);

    const w2 = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'range2',
      form: bodyForm,
      paramMode: 'dual',
      startParamName: 'startDate2',
      endParamName: 'endDate2',
      defaultStartDate: '2026-02-01',
      defaultEndDate: '2026-02-28',
    });
    bodyForm.addWidget(w2);

    const trendChart: FRWidgetInstance = {
      xtype: 'chartwidget',
      options: { widgetName: 'chartTrend', widgetExeDependence: ['startDate1', 'endDate1'] },
      getValue: () => null,
      setValue: () => {},
    };
    const detailReport: FRWidgetInstance = {
      xtype: 'elementcase',
      options: { widgetName: 'reportDetail', widgetExeDependence: ['startDate1', 'endDate1'] },
      getValue: () => null,
      setValue: () => {},
    };
    const orderChart: FRWidgetInstance = {
      xtype: 'chartwidget',
      options: { widgetName: 'chartOrder', widgetExeDependence: ['startDate2', 'endDate2'] },
      getValue: () => null,
      setValue: () => {},
    };

    bodyForm.addWidget(trendChart);
    bodyForm.addWidget(detailReport);
    bodyForm.addWidget(orderChart);
    bodyForm.initLinkWidgetEvent(trendChart);
    bodyForm.initLinkWidgetEvent(detailReport);
    bodyForm.initLinkWidgetEvent(orderChart);

    // Change range1 -> ONLY chartTrend and reportDetail refresh, EXACTLY ONCE each
    w1.setValue(['2026-04-01', '2026-04-30'], true);
    expect(bodyForm.fireWidgetValueChangedCount).toBe(1);
    expect(bodyForm.executedCharts).toEqual(['chartTrend']);
    expect(bodyForm.executedElements).toEqual(['reportDetail']);
    // range2 remains completely unchanged
    expect(w2.getValue()).toBe('2026-02-01,2026-02-28');

    w1.destroy();
    w2.destroy();
  });

  it('loads FRM dependent fields asynchronously and refreshes each block once for the latest date', () => {
    const { shortcuts, MockForm, FR } = createMockFineReportEnv();
    const form = new MockForm();
    const native = form.fireWidgetValueChanged;
    const requests: any[] = [];
    FR.ajax = (request: any) => requests.push(request);
    FR.buildServletUrl = vi.fn(() => '/form');
    const field = {
      xtype: 'datetime',
      options: { widgetName: 'PREV', widgetExeDependence: ['td'] },
      getValue: () => '',
      setValue: vi.fn(),
      setSource: vi.fn(),
    };
    const block = { xtype: 'elementcase' };
    const chart = { xtype: 'chartwidget' };
    const executeElements = vi.fn();
    const executeCharts = vi.fn();
    Object.assign(form, {
      options: { form: { sessionID: 'session' } },
      getWidgetValueList: () => [],
      executeMultiElements: vi.fn(),
      executeCharts,
      executeElements,
      pushLinkWidgetIntoList: (_owner: any, targets: any, group: any) => {
        targets.PREV = field;
        group.widgetNameList.push('PREV');
        group.elementCaseWidgets.push(block, block);
        group.chartWidgets.push(chart);
      },
    });

    const picker = new shortcuts[WIDGET_XTYPE]({ widgetName: 'td', form, selectionMode: 'single' });
    form.addWidget(picker);
    form.addWidget(field);
    form.initLinkWidgetEvent(field);
    picker.setValue('2026-12-22', true);
    picker.setValue('2026-12-23', true);
    expect(form.fireWidgetValueChanged).toBe(native);
    expect(form.fireWidgetValueChangedCount).toBe(0);
    expect(requests).toHaveLength(2);
    expect(requests[1].async).toBe(true);
    expect(JSON.parse(requests[1].data.__parameters__).TD).toBe('2026-12-23');
    expect(executeElements).not.toHaveBeenCalled();
    requests[1].complete({ responseText: '{"prev":"2026-12-22"}' }, 'success');
    requests[0].complete({ responseText: '{"prev":"2026-12-21"}' }, 'success');
    expect(field.setSource).toHaveBeenCalledTimes(1);
    expect(field.setSource).toHaveBeenCalledWith('2026-12-22');
    expect(field.setSource.mock.invocationCallOrder[0]).toBeLessThan(executeElements.mock.invocationCallOrder[0]);
    expect(executeElements).toHaveBeenCalledTimes(1);
    expect(executeElements).toHaveBeenCalledWith([block]);
    expect(executeCharts).toHaveBeenCalledWith([chart]);

    picker.setValue('2026-12-24', true);
    FR.submitBtnEnable = false;
    requests[2].complete({}, 'error');
    expect(FR.submitBtnEnable).toBe(true);
    picker.setValue('2026-12-25', true);
    picker.destroy();
    requests[3].complete({ responseText: '{"PREV":"late"}' }, 'success');
    expect(executeElements).toHaveBeenCalledTimes(1);
    expect(field.setSource).toHaveBeenCalledTimes(1);
  });

  it('keeps the latest response per shared target across separate date controls', () => {
    const { shortcuts, MockForm, FR } = createMockFineReportEnv();
    const form = new MockForm();
    const requests: any[] = [];
    FR.ajax = (request: any) => requests.push(request);
    FR.buildServletUrl = () => '/form';
    const field = {
      options: { widgetName: 'shared', widgetExeDependence: ['a', 'b'] },
      getValue: () => '', setValue: vi.fn(), setSource: vi.fn(),
    };
    const executeCharts = vi.fn();
    const executeElements = vi.fn();
    Object.assign(form, {
      options: { form: { sessionID: 'session' } },
      getWidgetValueList: () => [], executeMultiElements: vi.fn(), executeCharts, executeElements,
      pushLinkWidgetIntoList: (owner: FRWidgetInstance, targets: any, group: any) => {
        targets.SHARED = field;
        group.widgetNameList.push('SHARED');
        group.chartWidgets.push(owner.options.widgetName === 'a' ? 'chart' : 'CHART');
        group.elementCaseWidgets.push(owner.options.widgetName + '_only');
      },
    });
    const a = new shortcuts[WIDGET_XTYPE]({ widgetName: 'a', form, selectionMode: 'single' });
    const b = new shortcuts[WIDGET_XTYPE]({ widgetName: 'b', form, selectionMode: 'single' });
    form.addWidget(a);
    form.addWidget(b);
    form.addWidget(field);
    form.initLinkWidgetEvent(field);
    a.setValue('2026-12-12', true);
    b.setValue('2026-12-13', true);
    expect(requests).toHaveLength(2);
    requests[1].complete({ responseText: '{"shared":"new"}' }, 'success');
    requests[0].complete({ responseText: '{"shared":"old"}' }, 'success');
    expect(field.setSource.mock.calls).toEqual([['new']]);
    expect(executeCharts.mock.calls).toEqual([[['CHART']]]);
    expect(executeElements.mock.calls).toEqual([[['b_only']], [['a_only']]]);
    a.destroy();
    b.destroy();
  });

  it('validates supplied values before and after FRM widget creation', () => {
    const { shortcuts, MockForm } = createMockFineReportEnv();
    const form = new MockForm();
    const single = {
      type: WIDGET_XTYPE, widgetName: 'first', selectionMode: 'single',
      value: '2026-02-01', maxDate: '2026-01-31', defaultStartDate: '2026-01-10',
    };
    const range = {
      type: WIDGET_XTYPE, widgetName: 'period', value: '2026-01-10,2026-01-30',
      defaultStartDate: '2026-01-10', defaultEndDate: '2026-01-11',
      allowedDates: ['2026-01-10', '2026-01-11'],
    };
    form.options = { items: [single, range] };
    expect(form.resolveVariable('first')).toBe('2026-01-10');
    expect(form.resolveVariable('endDate')).toBe('2026-01-11');
    const a = new shortcuts[WIDGET_XTYPE]({ ...single, form });
    const b = new shortcuts[WIDGET_XTYPE]({ ...range, form });
    expect(a.getValue()).toBe('2026-01-10');
    expect(b.getValue()).toBe('2026-01-10,2026-01-11');
    a.destroy();
    b.destroy();
  });

  it('triggers autoQuery in CPT ParameterPane once and enforces required validation', () => {
    const { shortcuts, paraForm, parameterCommitSpy } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      paramMode: 'dual',
      startParamName: 'startDate',
      endParamName: 'endDate',
      allowBlank: false,
      autoQuery: true,
      defaultStartDate: '2026-01-01',
      defaultEndDate: '2026-01-15',
    });
    paraForm.addWidget(widget);

    widget.setValue(['2026-01-02', '2026-01-20'], true);
    expect(parameterCommitSpy).toHaveBeenCalledTimes(1);

    // Clear on required widget must block autoQuery and fail isValidate
    widget.clear(true);
    expect(widget.isValidate()).toBe(false);
    expect(parameterCommitSpy).toHaveBeenCalledTimes(1);

    // Reset restores defaults and passes validation
    widget.reset(true);
    expect(widget.isValidate()).toBe(true);
    expect(widget.getStartDate()).toBe('2026-01-01');
    expect(widget.getEndDate()).toBe('2026-01-15');
    expect(parameterCommitSpy).toHaveBeenCalledTimes(2);

    widget.destroy();
  });

  it('renders inline component label only when labelName is provided and supports dynamic updates', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();

    const noLabelWidget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'rangeNoLabel',
      form: paraForm,
    });
    const noLabelEl = noLabelWidget.element[0] as HTMLElement;
    expect(noLabelEl.querySelector('.fr-ant-daterange-label')).toBeNull();
    noLabelWidget.destroy();

    const labeledWidget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'rangeWithLabel',
      labelName: '订单日期：',
      form: paraForm,
    });
    const labeledEl = labeledWidget.element[0] as HTMLElement;
    const labelNode = labeledEl.querySelector('.fr-ant-daterange-label') as HTMLElement | null;
    expect(labelNode).not.toBeNull();
    expect(labelNode?.tagName).toBe('SPAN');
    expect(labelNode?.textContent?.trim()).toBe('订单日期：');
    expect(labeledWidget.getLabelName()).toBe('订单日期：');

    // Clicking the label must NOT focus the start date input
    const startInput = labeledEl.querySelector('input');
    labelNode?.click();
    expect(document.activeElement).not.toBe(startInput);

    labeledWidget.setLabelName('下单区间：');
    await Promise.resolve();
    expect(labeledEl.querySelector('.fr-ant-daterange-label')?.textContent?.trim()).toBe('下单区间：');

    labeledWidget.setLabelName('');
    await Promise.resolve();
    expect(labeledEl.querySelector('.fr-ant-daterange-label')).toBeNull();

    labeledWidget.destroy();
  });

  it('supports placing label outside or inside the date control style when labelName exists', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();

    // 1. Default (outside): label sits outside picker box
    const outsideWidget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'rangeOutsideLabel',
      labelName: '订单日期：',
      labelPosition: 'outside',
      form: paraForm,
    });
    const outsideEl = outsideWidget.element[0] as HTMLElement;
    const outsideBox = outsideEl.querySelector('.fr-ant-daterange-picker-box') as HTMLElement;
    expect(outsideWidget.getLabelPosition()).toBe('outside');
    expect(outsideBox.classList.contains('fr-ant-daterange-picker-box--inside-label')).toBe(false);
    expect(outsideBox.querySelector('.fr-ant-daterange-label')).toBeNull();
    expect(outsideEl.querySelector('.fr-ant-daterange-label--outside')?.textContent?.trim()).toBe('订单日期：');
    outsideWidget.destroy();

    // 2. Inside with labelName: label renders inside styled picker box
    const insideWidget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'rangeInsideLabel',
      labelName: '订单日期：',
      labelPosition: 'inside',
      form: paraForm,
    });
    const insideEl = insideWidget.element[0] as HTMLElement;
    const insideBox = insideEl.querySelector('.fr-ant-daterange-picker-box') as HTMLElement;
    const insideLabel = insideBox.querySelector('.fr-ant-daterange-label--inside') as HTMLElement | null;
    expect(insideWidget.getLabelPosition()).toBe('inside');
    expect(insideBox.classList.contains('fr-ant-daterange-picker-box--inside-label')).toBe(true);
    expect(insideLabel).not.toBeNull();
    expect(insideLabel?.textContent?.trim()).toBe('订单日期：');
    expect(insideEl.querySelector('.fr-ant-daterange-label--outside')).toBeNull();

    // Clicking the inside label must NOT focus start input
    const startInput = insideEl.querySelector('input');
    insideLabel?.click();
    expect(document.activeElement).not.toBe(startInput);

    // Clearing labelName disables inside-label box mode
    insideWidget.setLabelName('');
    await Promise.resolve();
    expect(insideBox.classList.contains('fr-ant-daterange-picker-box--inside-label')).toBe(false);
    expect(insideEl.querySelector('.fr-ant-daterange-label')).toBeNull();

    // Restoring labelName re-applies inside-label mode, and setLabelPosition switches back to outside
    insideWidget.setLabelName('统计周期：');
    await Promise.resolve();
    expect(insideBox.classList.contains('fr-ant-daterange-picker-box--inside-label')).toBe(true);
    expect(insideBox.querySelector('.fr-ant-daterange-label--inside')?.textContent?.trim()).toBe('统计周期：');

    insideWidget.setLabelPosition('outside');
    await Promise.resolve();
    expect(insideWidget.getLabelPosition()).toBe('outside');
    expect(insideBox.classList.contains('fr-ant-daterange-picker-box--inside-label')).toBe(false);
    expect(insideEl.querySelector('.fr-ant-daterange-label--outside')?.textContent?.trim()).toBe('统计周期：');
    insideWidget.destroy();

    // 3. Inside without labelName: behaves like standard control without inside-label wrapper styles
    const emptyInsideWidget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'rangeEmptyInside',
      labelPosition: 'inside',
      form: paraForm,
    });
    const emptyInsideEl = emptyInsideWidget.element[0] as HTMLElement;
    const emptyBox = emptyInsideEl.querySelector('.fr-ant-daterange-picker-box') as HTMLElement;
    expect(emptyBox.classList.contains('fr-ant-daterange-picker-box--inside-label')).toBe(false);
    expect(emptyInsideEl.querySelector('.fr-ant-daterange-label')).toBeNull();
    emptyInsideWidget.destroy();
  });

  it('applies custom border, background, right icon, separator text, and showTime mode', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();

    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'styledDateTimeRange',
      form: paraForm,
      showTime: true,
      timeFormat: 'HH:mm:ss',
      defaultStartDate: '2026-05-01 09:00:00',
      defaultEndDate: '2026-05-01 18:30:15',
      appearance: {
        borderStyle: 'dashed',
        borderWidth: 2,
        borderColor: '#1677FF',
        borderRadius: 10,
        backgroundColor: '#F0F5FF',
        rightIconType: 'clock',
        rightIconColor: '#1677FF',
        separatorText: '至',
        separatorColor: '#333333',
      },
    });
    paraForm.addWidget(widget);

    expect(widget.getStartDate()).toBe('2026-05-01 09:00:00');
    expect(widget.getEndDate()).toBe('2026-05-01 18:30:15');
    expect(widget.getValue()).toBe('2026-05-01 09:00:00,2026-05-01 18:30:15');

    const rootEl = widget.element[0] as HTMLElement;
    const hostEl = rootEl.querySelector('.fr-ant-daterange-host') as HTMLElement;
    expect(hostEl.style.getPropertyValue('--fr-adr-border-style')).toBe('dashed');
    expect(hostEl.style.getPropertyValue('--fr-adr-border-width')).toBe('2px');
    expect(hostEl.style.getPropertyValue('--fr-adr-border-color')).toBe('#1677FF');
    expect(hostEl.style.getPropertyValue('--fr-adr-bg-color')).toBe('#F0F5FF');
    expect(rootEl.querySelector('.fr-ant-daterange-separator')?.textContent?.trim()).toBe('至');
    expect(rootEl.querySelector('.fr-ant-daterange-suffix svg')).not.toBeNull();

    // Runtime dynamic hide of icon & separator change
    widget.setAppearance({ rightIconType: 'none', separatorText: '~' });
    await Promise.resolve();
    expect(hostEl.classList.contains('fr-ant-daterange-host--no-icon')).toBe(true);
    expect(rootEl.querySelector('.fr-ant-daterange-separator')?.textContent?.trim()).toBe('~');

    widget.destroy();
  });

  it('inherits cleared control colors and sizes, including inside labels and uploaded icons', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'controlStyles', form: paraForm, labelName: '日期', labelPosition: 'inside',
      appearance: {
        stylePreset: 'feiyongguanli', textColor: '#124578', controlFontSize: '17px',
        labelFontSize: '15px', labelBold: true, labelMargin: '0 1em 0 -2px',
        controlPadding: '2px 10px', dateFontSize: '30vw', maxFontSize: 22,
        dateColor: '#223344', dateMargin: '0 4px', dateWidth: '6.25rem',
        leftIconType: 'custom', leftIconCustom: 'data:image/svg+xml;base64,PHN2Zy8+',
      },
    });
    const host = widget.element[0].querySelector('.fr-ant-daterange-host') as HTMLElement;
    const css = (key: string) => host.style.getPropertyValue('--fr-adr-' + key);
    expect(css('label-size')).toBe('15px');
    expect(css('label-weight')).toBe('700');
    expect(css('date-size')).toBe('22px');
    expect(css('date-color')).toBe('#223344');
    expect(css('label-margin')).toBe('0 1em 0 -2px');
    expect(css('padding')).toBe('2px 10px');
    expect(css('date-width')).toBe('6.25rem');
    expect(css('date-margin')).toBe('0 4px');
    expect(host.querySelector('.fr-ant-daterange-upload')).not.toBeNull();
    widget.setAppearance({
      labelColor: '', leftIconColor: '', rightIconColor: '', separatorColor: '', dateColor: '',
      labelFontSize: '', dateFontSize: '', dateWidth: 'auto', controlPadding: '-3px', dateMargin: '',
    });
    await Promise.resolve();
    for (const name of ['label', 'left-icon', 'icon', 'separator', 'date']) {
      expect(css(name + '-color')).toBe('#124578');
    }
    expect(css('label-size')).toBe('17px');
    expect(css('date-size')).toBe('17px');
    expect(css('date-width')).toBe('auto');
    expect(css('padding')).toBe('0 ' + css('pad-x'));
    expect(css('date-margin')).toBe('0');
    widget.setAppearance({ textColor: '#554422', leftIconCustom: 'invalid' });
    await Promise.resolve();
    expect(css('date-color')).toBe('#554422');
    expect(host.querySelector('.fr-ant-daterange-upload')).toBeNull();
    widget.destroy();
  });

  it.each([1366, 1920, 2560])('scales em styles once after resolving the base font at %ipx', async width => {
    vi.stubGlobal('innerWidth', width);
    vi.stubGlobal('innerHeight', 1080);
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'relativeStyle', form: paraForm, labelName: '日期',
      appearance: {
        controlFontSize: '2vw', maxFontSize: 16, labelFontSize: '1.125em', dateFontSize: '0.875',
        labelMargin: '0 0.5 0 -0.25', controlPadding: '0 1', iconGap: '0.5', separatorGap: '0.75',
        popupPadding: '0.25 0.5', popupHeaderFontSize: '1.25', popupDateFontSize: '0.875em',
        popupPresetFontSize: '1', popupDateGap: '0.5', popupPresetGap: '0.25em',
      },
    });
    try {
      const root = openWidgetPopup(widget);
      await new Promise(r => setTimeout(r, 25));
      const host = root.querySelector<HTMLElement>('.fr-ant-daterange-host')!;
      const css = (name: string) => host.style.getPropertyValue('--fr-adr-' + name);
      expect(css('font-size')).toBe('16px');
      expect(css('label-size')).toBe('18px');
      expect(css('date-size')).toBe('14px');
      expect(css('label-margin')).toBe('0 0.5em 0 -0.25em');
      expect(css('padding')).toBe('0 1em');
      expect(css('gap')).toBe('0.5em');
      expect(css('sep-pad-x')).toBe('0.75em');
      const panel = document.querySelector<HTMLElement>(`.fr-ant-daterange-dropdown--${widget._instanceId}`)!;
      const prop = (name: string) => panel.style.getPropertyValue('--fr-adr-popup-' + name);
      const size = (name: string) => parseFloat(prop(name + '-size')) * Number(prop('scale'));
      expect(size('font')).toBeCloseTo(16);
      expect(size('header')).toBeCloseTo(20);
      expect(size('date')).toBeCloseTo(14);
      expect(size('preset')).toBeCloseTo(16);
      expect(prop('padding')).toBe('0.25em 0.5em');
      expect(prop('date-gap')).toBe('0.5em');
      expect(prop('preset-gap')).toBe('0.25em');
      widget.setAppearance({ popupFontSize: '1.25em', popupDateGap: '0', popupPadding: '-1' });
      await new Promise(r => setTimeout(r, 10));
      expect(size('header')).toBeCloseTo(25);
      expect(prop('date-gap')).toBe('0');
      expect(prop('padding')).toBe('0');
      widget.setStylePreset('quanfeng');
      await new Promise(r => setTimeout(r, 10));
      expect(css('font-size')).toBe('16px');
      expect(size('font')).toBeCloseTo(20);
      expect(size('header')).toBeCloseTo(20);
    } finally {
      widget.destroy();
      vi.unstubAllGlobals();
    }
  });

  it('tracks individual input text for auto width and switches to explicit widths', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateWidths', form: paraForm, startPlaceholder: '从', endPlaceholder: '截止日期',
    });
    const host = widget.element[0] as HTMLElement;
    const inputs = host.querySelectorAll<HTMLInputElement>('input');
    const texts = () => Array.from(inputs, input => input.parentElement?.dataset.dateText);
    expect(texts()).toEqual(['从', '截止日期']);
    inputs[0].value = '2026-10-02';
    inputs[0].dispatchEvent(new Event('input', { bubbles: true }));
    expect(texts()).toEqual(['2026-10-02', '截止日期']);
    for (const width of ['90px', '5em', '6rem']) {
      widget.setAppearance({ dateWidth: width });
      await Promise.resolve();
      expect(texts()).toEqual([undefined, undefined]);
      const el = host.querySelector<HTMLElement>('.fr-ant-daterange-host')!;
      expect(el.style.getPropertyValue('--fr-adr-date-width')).toBe(width);
    }
    widget.destroy();
  });

  it('applies custom popup dropdown appearance styles at init and dynamically via setAppearance', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();

    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'darkPopupRange',
      form: paraForm,
      appearance: {
        popupBgColor: '#141B2D',
        popupBorderColor: '#2B3B59',
        popupBorderWidth: 2,
        popupBorderRadius: 12,
        popupShadow: 'strong',
        popupHeaderBgColor: '#101727',
        popupHeaderTextColor: '#E6ECF8',
        popupTextColor: '#D8E2F3',
        popupMutedTextColor: '#7E8FA9',
        popupDividerColor: '#25344E',
        popupFontSize: 13,
        popupSelectedBgColor: '#0958D9',
        popupSelectedTextColor: '#FFFFFF',
        popupInRangeBgColor: '#1D3557',
        popupHoverBgColor: '#1E2C45',
        popupTodayBorderColor: '#4096FF',
        popupCellRadius: 6,
        popupPresetBgColor: '#101727',
        popupPresetTextColor: '#C7D4EA',
        popupPresetActiveBgColor: '#1D3557',
        popupPresetActiveTextColor: '#69B1FF',
        popupPresetWidth: 128,
      },
    });
    paraForm.addWidget(widget);

    // Open the popup so the portaled dropdown mounts into #fr-ant-daterange-portal
    const rootEl = widget.element[0] as HTMLElement;
    const startInput = rootEl.querySelector('input') as HTMLInputElement;
    startInput.dispatchEvent(new MouseEvent('mousedown', { bubbles: true }));
    startInput.click();
    await new Promise((r) => setTimeout(r, 20));

    const dropdown = document.querySelector(
      `.fr-ant-daterange-dropdown--${widget._instanceId}`
    ) as HTMLElement | null;
    expect(dropdown).not.toBeNull();
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-bg')).toBe('#141B2D');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-font-size')).toBe('13px');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-border-color')).toBe('#2B3B59');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-border-width')).toBe('2px');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-radius')).toBe('12px');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-selected-bg')).toBe('#0958D9');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-in-range-bg')).toBe('#1D3557');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-preset-width')).toBe('128px');

    // Runtime update via setAppearance updates popup CSS variables live
    widget.setAppearance({
      popupBgColor: '#FFFFFF',
      popupShadow: 'none',
      popupPresetWidth: 100,
    });
    await new Promise((r) => setTimeout(r, 10));
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-bg')).toBe('#FFFFFF');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-shadow')).toBe('none');
    expect(dropdown?.style.getPropertyValue('--fr-adr-popup-preset-width')).toBe('100px');

    widget.destroy();
  });

  it('applies panel border and typography overrides and restores inheritance when cleared', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'panelStyles',
      form: paraForm,
      appearance: {
        popupFontSize: 14, popupTextColor: '#123456', popupBgColor: 'transparent',
        popupBorderStyle: 'dashed', popupPadding: '  4px   1EM 0 6px ',
        popupHeaderFontSize: '16px', popupHeaderBold: false, popupHeaderTextColor: '#fefefe',
        popupDateFontSize: '20vw', popupMaxFontSize: 19,
        popupPresetFontSize: '15px', popupPresetBold: true, popupPresetTextColor: '#654321',
      },
    });
    try {
      openWidgetPopup(widget);
      await new Promise((r) => setTimeout(r, 20));
      const dropdown = document.querySelector<HTMLElement>(`.fr-ant-daterange-dropdown--${widget._instanceId}`)!;
      const css = (key: string) => dropdown.style.getPropertyValue('--fr-adr-popup-' + key);
      const size = (key: string) => parseFloat(css(key + '-size')) * Number(css('scale'));
      expect(css('bg')).toBe('transparent');
      expect(css('padding')).toBe('4px 1em 0 6px');
      expect(css('border-style')).toBe('dashed');
      expect(css('header-weight')).toBe('400');
      expect(css('preset-weight')).toBe('700');
      expect(css('header-text')).toBe('#fefefe');
      expect(css('preset-text')).toBe('#654321');
      expect(size('header')).toBeCloseTo(16);
      expect(size('date')).toBeCloseTo(19);
      expect(size('preset')).toBeCloseTo(15);
      widget.setAppearance({
        popupFontSize: 17, popupTextColor: '#163245', popupPadding: '0 -2px', popupBorderStyle: 'none',
        popupHeaderFontSize: '', popupHeaderTextColor: '', popupDateFontSize: '',
        popupPresetFontSize: '', popupPresetTextColor: '',
      });
      await new Promise((r) => setTimeout(r, 10));
      expect(css('padding')).toBe('0');
      expect(css('border-style')).toBe('none');
      for (const part of ['header', 'date', 'preset']) expect(css(part + '-size')).toBe('17px');
      for (const part of ['header', 'available', 'preset']) expect(css(part + '-text')).toBe('#163245');
    } finally {
      widget.destroy();
    }
  });

  it('applies available/disabled date styles, bold modes, and restores follow defaults when colors clear', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateStateStyle',
      form: paraForm,
      appearance: {
        popupTextColor: '#111111',
        popupMutedTextColor: '#888888',
        popupAvailableTextColor: '#0F5132',
        popupAvailableBgColor: '#E8F5E9',
        popupDisabledTextColor: '#B42318',
        popupAvailableBold: 'on',
      },
    });
    paraForm.addWidget(widget);
    try {
      openWidgetPopup(widget);
      await new Promise((r) => setTimeout(r, 20));
      const dropdown = document.querySelector<HTMLElement>(
        `.fr-ant-daterange-dropdown--${widget._instanceId}`
      )!;
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-available-text')).toBe('#0F5132');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-available-bg')).toBe('#E8F5E9');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-disabled-text')).toBe('#B42318');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-disabled-opacity')).toBe('1');
      expect(dropdown.classList.contains('fr-ant-daterange-dropdown--bold-available')).toBe(true);

      widget.setAppearance({
        popupAvailableTextColor: '#0A7D32',
        popupAvailableBgColor: '#DFF5E1',
        popupDisabledTextColor: '#C0392B',
      });
      await new Promise((r) => setTimeout(r, 10));
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-available-text')).toBe('#0A7D32');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-available-bg')).toBe('#DFF5E1');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-disabled-text')).toBe('#C0392B');

      // Empty strings are valid values and must restore the legacy follow/opacity behavior.
      widget.setAppearance({
        popupAvailableTextColor: '',
        popupAvailableBgColor: 'transparent',
        popupDisabledTextColor: '',
      });
      await new Promise((r) => setTimeout(r, 10));
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-available-text')).toBe('#111111');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-available-bg')).toBe('transparent');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-disabled-text')).toBe('#888888');
      expect(dropdown.style.getPropertyValue('--fr-adr-popup-disabled-opacity')).toBe('0.42');

      widget.setAppearance({ popupAvailableBold: 'off' });
      await new Promise((r) => setTimeout(r, 10));
      expect(dropdown.classList.contains('fr-ant-daterange-dropdown--bold-available')).toBe(false);
      widget.setAppearance({ popupAvailableBold: 'auto' });
      await new Promise((r) => setTimeout(r, 10));
      expect(dropdown.classList.contains('fr-ant-daterange-dropdown--bold-available')).toBe(false);
      widget.setAppearance({ popupAvailableBold: 'on' });
      await new Promise((r) => setTimeout(r, 10));
      expect(dropdown.classList.contains('fr-ant-daterange-dropdown--bold-available')).toBe(true);
    } finally {
      widget.destroy();
    }

    const allowedWidget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateStateStyleWithAllowed',
      form: paraForm,
      allowedDates: ['2026-01-02', '2026-01-05'],
      appearance: { popupAvailableBold: 'auto' },
    });
    paraForm.addWidget(allowedWidget);
    try {
      openWidgetPopup(allowedWidget);
      await new Promise((r) => setTimeout(r, 20));
      const dropdown = document.querySelector<HTMLElement>(
        `.fr-ant-daterange-dropdown--${allowedWidget._instanceId}`
      )!;
      expect(dropdown.classList.contains('fr-ant-daterange-dropdown--bold-available')).toBe(true);
      allowedWidget.setAppearance({ popupAvailableBold: 'off' });
      await new Promise((r) => setTimeout(r, 10));
      expect(dropdown.classList.contains('fr-ant-daterange-dropdown--bold-available')).toBe(false);
      allowedWidget.setAppearance({ popupAvailableBold: 'on' });
      await new Promise((r) => setTimeout(r, 10));
      expect(dropdown.classList.contains('fr-ant-daterange-dropdown--bold-available')).toBe(true);
    } finally {
      allowedWidget.destroy();
    }
  });

  it.each([
    [1366, 768, '0.75vw', 12],
    [1920, 1080, '1.3vh', 14.04],
    [2560, 1440, '0.75vw', 19.2],
    [3840, 2160, '1.3vh', 24],
  ] as const)('applies the popup font once at %ix%i for %s', async (width, height, popupFontSize, expected) => {
    vi.stubGlobal('innerWidth', width);
    vi.stubGlobal('innerHeight', height);
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'popupFont',
      form: paraForm,
      appearance: { controlFontSize: '17px', minFontSize: 15, maxFontSize: 16, popupFontSize },
    });
    try {
      const root = widget.element[0] as HTMLElement;
      const input = root.querySelector('input')!;
      input.dispatchEvent(new MouseEvent('mousedown', { bubbles: true }));
      input.click();
      await new Promise((r) => setTimeout(r, 20));
      const dropdown = document.querySelector<HTMLElement>(`.fr-ant-daterange-dropdown--${widget._instanceId}`)!;
      const css = (key: string) => parseFloat(dropdown.style.getPropertyValue('--fr-adr-popup-' + key));
      const visibleFont = () => css('font-size') * css('scale');
      expect(visibleFont()).toBeCloseTo(expected);
      widget.setAppearance({ popupFontSize: '2vh', popupMinFontSize: 16, popupMaxFontSize: 18 });
      await new Promise((r) => setTimeout(r, 10));
      expect(visibleFont()).toBeCloseTo(Math.max(16, Math.min(18, height * 0.02)));
      widget.setAppearance({ popupFontSize: '15px' });
      await new Promise((r) => setTimeout(r, 10));
      expect(visibleFont()).toBeCloseTo(15);
      expect(root.querySelector<HTMLElement>('.fr-ant-daterange-host')!.style.getPropertyValue('--fr-adr-font-size')).toBe('17px');
    } finally {
      widget.destroy();
      vi.unstubAllGlobals();
    }
  });

  it('survives FR.contentForm name_widgets replacement and auto-refreshes FRM Body report blocks & charts', () => {
    const { shortcuts, MockForm } = createMockFineReportEnv();
    const bodyForm = new MockForm();

    // Step 1: Widget _init() runs before FR.contentForm assigns this.name_widgets = d.options.resultWidgets
    const w1 = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: bodyForm,
      paramMode: 'dual',
      startParamName: 'startDate',
      endParamName: 'endDate',
      defaultStartDate: '2026-01-01',
      defaultEndDate: '2026-01-31',
    });

    const reportBlock: FRWidgetInstance = {
      xtype: 'elementcase',
      options: { widgetName: 'report0', widgetExeDependence: ['startDate', 'endDate'] },
      getValue: () => null,
      setValue: () => {},
    };
    const chartBlock: FRWidgetInstance = {
      xtype: 'chartwidget',
      options: { widgetName: 'chart0', widgetExeDependence: ['startDate', 'endDate'] },
      getValue: () => null,
      setValue: () => {},
    };
    const unrelatedReport: FRWidgetInstance = {
      xtype: 'elementcase',
      options: { widgetName: 'reportOther', widgetExeDependence: ['otherParam'] },
      getValue: () => null,
      setValue: () => {},
    };

    // Step 2: Simulate FR.contentForm overwriting name_widgets with d.options.resultWidgets (wiping init-time proxies!)
    bodyForm.name_widgets = {
      DATERANGE: w1,
      REPORT0: reportBlock,
      CHART0: chartBlock,
      REPORTOTHER: unrelatedReport,
    };

    // Step 3: FR.contentForm runs initLinkWidgetEvent on all widgets
    bodyForm.initLinkWidgetEvent(reportBlock);
    bodyForm.initLinkWidgetEvent(chartBlock);
    bodyForm.initLinkWidgetEvent(unrelatedReport);

    // Patched getWidgetByName must resolve startDate/endDate proxies automatically
    expect(bodyForm.resolveVariable('startDate')).toBe('2026-01-01');
    expect(bodyForm.resolveVariable('endDate')).toBe('2026-01-31');

    // Step 4: User picks a new date range -> report0 & chart0 refresh ONCE with new dual params; reportOther untouched
    w1.setValue(['2026-07-01', '2026-07-31'], true);
    expect(bodyForm.fireWidgetValueChangedCount).toBe(1);
    expect(bodyForm.executedElements).toEqual(['report0']);
    expect(bodyForm.executedCharts).toEqual(['chart0']);

    const submitted = JSON.parse(bodyForm.collectionValue());
    expect(submitted.STARTDATE).toBe('2026-07-01');
    expect(submitted.ENDDATE).toBe('2026-07-31');

    w1.destroy();
  });

  it('supports single mode (date / time / datetime) and time-range mode cleanly', () => {
    const { shortcuts, MockForm } = createMockFineReportEnv();
    const form = new MockForm();

    // 1. Single + Date
    const singleDate = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'singleDate',
      form,
      selectionMode: 'single',
      valueType: 'date',
      defaultStartDate: '2026-08-08',
    });
    form.addWidget(singleDate);
    expect(singleDate.getValue()).toBe('2026-08-08');
    expect(singleDate.setValue('2026-08-15', false)).toBe(true);
    expect(singleDate.getValue()).toBe('2026-08-15');
    expect((singleDate.element[0] as HTMLElement).querySelectorAll('input').length).toBe(1);

    // 2. Single + Time
    const singleTime = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'singleTime',
      form,
      selectionMode: 'single',
      valueType: 'time',
      timeFormat: 'HH:mm:ss',
      defaultStartDate: '09:30:00',
    });
    form.addWidget(singleTime);
    expect(singleTime.getValue()).toBe('09:30:00');
    expect(singleTime.setValue('14:45:10', false)).toBe(true);
    expect(singleTime.getValue()).toBe('14:45:10');

    // 3. Single + DateTime
    const singleDt = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'singleDt',
      form,
      selectionMode: 'single',
      valueType: 'datetime',
      defaultStartDate: '2026-08-08 10:20:30',
    });
    form.addWidget(singleDt);
    expect(singleDt.getValue()).toBe('2026-08-08 10:20:30');

    // 4. Range + Time (dual param)
    const timeRange = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'timeRange',
      form,
      selectionMode: 'range',
      valueType: 'time',
      timeFormat: 'HH:mm:ss',
      paramMode: 'dual',
      startParamName: 'beginTime',
      endParamName: 'endTime',
      defaultStartDate: '08:00:00',
      defaultEndDate: '18:00:00',
    });
    form.addWidget(timeRange);
    expect(timeRange.getStartDate()).toBe('08:00:00');
    expect(timeRange.getEndDate()).toBe('18:00:00');
    expect((timeRange.element[0] as HTMLElement).querySelectorAll('input').length).toBe(2);

    const payload = JSON.parse(form.collectionValue());
    expect(payload.SINGLEDATE).toBe('2026-08-15');
    expect(payload.SINGLETIME).toBe('14:45:10');
    expect(payload.SINGLEDT).toBe('2026-08-08 10:20:30');
    expect(payload.BEGINTIME).toBe('08:00:00');
    expect(payload.ENDTIME).toBe('18:00:00');

    singleDate.destroy();
    singleTime.destroy();
    singleDt.destroy();
    timeRange.destroy();
  });

  it('auto-populates default date parameters on first page load / refresh in FRM Body, ChartWidget pre-init, and WT.ParameterPanel', async () => {
    const { win, shortcuts, MockForm } = createMockFineReportEnv();

    // 1. Simulate WT.ParameterPanel (FineReport 10.0 enhancement mode) loaded after plugin registration
    function MockWTParameterPanel(this: any, items: any[]) {
      this.items = items;
    }
    MockWTParameterPanel.prototype.getParameters = function () {
      const out: Record<string, any> = {};
      for (const item of this.items) {
        if (item.options.needSubmit === true) {
          out[String(item.options.widgetName || '').toUpperCase()] = item.getValue();
        }
      }
      return out;
    };
    win.WT = { ParameterPanel: MockWTParameterPanel };

    const wtForm = new MockForm();
    const wtDate = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'wtDateRange',
      form: wtForm,
      paramMode: 'dual',
      startParamName: 'wtStart',
      endParamName: 'wtEnd',
      defaultStartDate: '2026-09-01',
      defaultEndDate: '2026-09-30',
    });
    const wtPanel = new (MockWTParameterPanel as any)([wtDate]);
    const wtParams = wtPanel.getParameters();
    expect(wtParams.WTDATERANGE).toBe('2026-09-01,2026-09-30');
    expect(wtParams.WTSTART).toBe('2026-09-01');
    expect(wtParams.WTEND).toBe('2026-09-30');
    wtDate.destroy();

    // 2. Simulate ChartWidget calling form.resolveVariable BEFORE AntDateRangePicker is constructed
    const preInitForm = new MockForm();
    preInitForm.options = {
      items: [
        {
          el: {
            type: 'antdaterangepicker',
            widgetName: 'preDateRange',
            paramMode: 'dual',
            startParamName: 'preStart',
            endParamName: 'preEnd',
            defaultStartDate: '2026-10-01',
            defaultEndDate: '2026-10-15',
            needSubmit: true,
          },
        },
      ],
    };
    expect(preInitForm.resolveVariable('preStart')).toBe('2026-10-01');
    expect(preInitForm.resolveVariable('preEnd')).toBe('2026-10-15');
    expect(preInitForm.resolveVariable('preDateRange')).toBe('2026-10-01,2026-10-15');

    // 3. Simulate FRM Body first page entry / refresh:
    //    Two date widgets with default values -> name_widgets replaced -> dependent report & chart auto-refresh ONCE
    const bodyForm = new MockForm();
    const w1 = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'trendDateRange',
      form: bodyForm,
      paramMode: 'dual',
      startParamName: 'trendStart',
      endParamName: 'trendEnd',
      defaultStartDate: '2026-11-01',
      defaultEndDate: '2026-11-07',
    });
    const w2 = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'orderDateRange',
      form: bodyForm,
      paramMode: 'dual',
      startParamName: 'orderStart',
      endParamName: 'orderEnd',
      defaultStartDate: '2026-11-01',
      defaultEndDate: '2026-11-30',
    });

    const reportTrend: FRWidgetInstance = {
      xtype: 'elementcase',
      options: { widgetName: 'report_trend', widgetExeDependence: ['trendStart', 'trendEnd'] },
      getValue: () => null,
      setValue: () => {},
    };
    const chartOrder: FRWidgetInstance = {
      xtype: 'chartwidget',
      options: { widgetName: 'chart_order', widgetExeDependence: ['orderStart', 'orderEnd'] },
      getValue: () => null,
      setValue: () => {},
    };

    // Simulate FR.contentForm overwriting name_widgets right after FR.createWidget
    bodyForm.name_widgets = {
      TRENDDATERANGE: w1,
      ORDERDATERANGE: w2,
      REPORT_TREND: reportTrend,
      CHART_ORDER: chartOrder,
    };

    // Wait for post-init sync tick
    await new Promise((resolve) => setTimeout(resolve, 15));

    // Coalesced single initial linkage refresh with both widgets' proxies re-attached
    expect(bodyForm.fireWidgetValueChangedCount).toBe(1);
    expect(bodyForm.executedElements).toEqual(['report_trend']);
    expect(bodyForm.executedCharts).toEqual(['chart_order']);
    expect(bodyForm.resolveVariable('trendStart')).toBe('2026-11-01');
    expect(bodyForm.resolveVariable('trendEnd')).toBe('2026-11-07');
    expect(bodyForm.resolveVariable('orderStart')).toBe('2026-11-01');
    expect(bodyForm.resolveVariable('orderEnd')).toBe('2026-11-30');

    const submitted = JSON.parse(bodyForm.collectionValue());
    expect(submitted.TRENDSTART).toBe('2026-11-01');
    expect(submitted.TRENDEND).toBe('2026-11-07');
    expect(submitted.ORDERSTART).toBe('2026-11-01');
    expect(submitted.ORDEREND).toBe('2026-11-30');

    w1.destroy();
    w2.destroy();
  });

  it('enforces allowedDates whitelist and supports runtime getAllowedDates / setAllowedDates JS API', () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();

    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'allowedPicker',
      form: paraForm,
      allowedDates: ['2026-06-01', '2026-06-05', '2026-06-10'],
      defaultStartDate: '2026-06-01',
      defaultEndDate: '2026-06-10',
    });
    paraForm.addWidget(widget);

    expect(widget.getAllowedDates()).toEqual(['2026-06-01', '2026-06-05', '2026-06-10']);
    expect(widget.getValue()).toBe('2026-06-01,2026-06-10');
    expect(widget.isValidate()).toBe(true);

    // Setting a date outside allowedDates must be rejected without clobbering existing valid value
    expect(widget.setValue(['2026-06-01', '2026-06-06'], false)).toBe(false);
    expect(widget.getErrorMsg()).toContain('可选范围');
    expect(widget.getValue()).toBe('2026-06-01,2026-06-10');

    // Dynamically expand allowedDates via JS API (supports range string too)
    widget.setAllowedDates('2026-06-01,2026-06-05~2026-06-07');
    expect(widget.getAllowedDates()).toEqual(['2026-06-01', '2026-06-05', '2026-06-06', '2026-06-07']);
    expect(widget.setValue(['2026-06-01', '2026-06-06'], false)).toBe(true);
    expect(widget.getValue()).toBe('2026-06-01,2026-06-06');

    // Clearing allowedDates (null) removes whitelist restriction
    widget.setAllowedDates(null);
    expect(widget.getAllowedDates()).toBeNull();
    expect(widget.setValue(['2026-06-02', '2026-06-20'], false)).toBe(true);
    expect(widget.getValue()).toBe('2026-06-02,2026-06-20');

    widget.destroy();
  });

  it.each([
    ['single', 12],
    ['range', 14],
    ['range', 18],
  ])('keeps the designer font size for %s mode at %ipx across resizes', async (selectionMode, fontSize) => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'fontSizePicker',
      form: paraForm,
      selectionMode,
      fontSize,
      appearance: { popupFontSize: 16 },
    });
    const host = (widget.element[0] as HTMLElement).querySelector('.fr-ant-daterange-host') as HTMLElement;
    for (const size of [{ width: 110, height: 24 }, { width: 520, height: 52 }]) {
      widget.doResize(size);
      await Promise.resolve();
      expect(host.style.getPropertyValue('--fr-adr-font-size')).toBe(`${fontSize}px`);
      expect(host.style.getPropertyValue('--fr-adr-icon-size')).toBe(`${fontSize}px`);
    }
    widget.destroy();
  });

  it('resizes viewport fonts independently of the widget and restores the native font on reset', async () => {
    vi.stubGlobal('innerWidth', 1920);
    vi.stubGlobal('innerHeight', 1080);
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'viewportFont',
      form: paraForm,
      fontSize: 16,
      appearance: { controlFontSize: '0.75vw' },
    });
    const host = widget.element[0].querySelector('.fr-ant-daterange-host');
    const expectFontAndIcons = (size: string) => {
      expect(host.style.getPropertyValue('--fr-adr-font-size')).toBe(size);
      expect(host.style.getPropertyValue('--fr-adr-icon-size')).toBe(size);
    };
    try {
      expectFontAndIcons('14.4px');
      for (const [width, size] of [[1366, 12], [2560, 19.2], [3840, 24]]) {
        vi.stubGlobal('innerWidth', width);
        window.dispatchEvent(new Event('resize'));
        await Promise.resolve();
        expectFontAndIcons(`${size}px`);
      }
      widget.setAppearance({ controlFontSize: '1.3vh', minFontSize: 10, maxFontSize: 28 });
      await Promise.resolve();
      expectFontAndIcons('14.04px');
      vi.stubGlobal('innerHeight', 2160);
      window.dispatchEvent(new Event('resize'));
      await Promise.resolve();
      expectFontAndIcons('28px');
      for (const [value, expected] of [['30px', '30px'], ['invalid', '16px'], ['0vh', '16px'], ['', '16px']]) {
        widget.setAppearance({ controlFontSize: value });
        await Promise.resolve();
        expectFontAndIcons(expected);
      }
    } finally {
      widget.destroy();
      vi.unstubAllGlobals();
    }
  });

  it('keeps shadows independent, retains focus and validates custom em lengths', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'shadow', form: paraForm, width: 360, height: 32,
      appearance: { popupShadow: 'light' },
    });
    try {
      const root = openWidgetPopup(widget);
      await new Promise(r => setTimeout(r, 25));
      const host = root.querySelector<HTMLElement>('.fr-ant-daterange-host')!;
      const panel = document.querySelector<HTMLElement>(`.fr-ant-daterange-dropdown--${widget._instanceId}`)!;
      const css = (name: string) => host.style.getPropertyValue('--fr-adr-' + name + '-shadow');
      const popup = () => panel.style.getPropertyValue('--fr-adr-popup-shadow');
      const ring = '0 0 0 2px rgba(22, 119, 255, 0.12)';
      expect(css('control')).toBe('none');
      expect(css('focused')).toBe(ring);
      expect(popup()).toBe('0 2px 8px rgba(0, 0, 0, 0.10)');
      widget.setAppearance({
        controlShadow: 'custom', controlShadowColor: '#1677ff', controlShadowOpacity: 32,
        controlShadowOffsetX: '-0.25', controlShadowOffsetY: '0.5EM',
        controlShadowBlur: '0', controlShadowSpread: '-0.1', controlShadowInset: true,
        popupShadow: 'custom', popupShadowColor: '#123456', popupShadowOpacity: 0,
        popupShadowBlur: '1em', popupShadowSpread: '0.25',
      });
      await new Promise(r => setTimeout(r, 10));
      expect(css('control')).toBe('inset -0.25em 0.5em 0 -0.1em rgba(22, 119, 255, 0.32)');
      expect(css('focused')).toBe(ring + ', ' + css('control'));
      expect(popup()).toBe('0 0.25em 1em 0.25em rgba(18, 52, 86, 0)');
      widget.setAppearance({ controlShadow: 'none', popupShadowColor: 'red', popupShadowOpacity: 110,
        popupShadowOffsetX: '2px', popupShadowBlur: '-2' });
      await new Promise(r => setTimeout(r, 10));
      expect(css('focused')).toBe(ring);
      expect(popup()).toBe('0 0.25em 0.75em 0.25em rgba(0, 0, 0, 1)');
      widget.setAppearance({ controlShadow: 'custom', popupShadow: 'none' });
      await new Promise(r => setTimeout(r, 10));
      expect(css('control')).toContain('inset -0.25em');
      expect(popup()).toBe('none');
    } finally {
      widget.destroy();
    }
  });

  it('keeps em borders independent of height and handles zero, invalid and legacy lengths', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'relativeBorder', form: paraForm, width: 360, height: 32,
      appearance: { controlFontSize: '16px', popupFontSize: '20px', popupDateFontSize: '0.75em' },
    });
    try {
      const root = openWidgetPopup(widget);
      await new Promise(r => setTimeout(r, 25));
      const host = root.querySelector<HTMLElement>('.fr-ant-daterange-host')!;
      const panel = document.querySelector<HTMLElement>(`.fr-ant-daterange-dropdown--${widget._instanceId}`)!;
      const css = (key: string) => host.style.getPropertyValue('--fr-adr-' + key);
      const popup = (key: string) => panel.style.getPropertyValue('--fr-adr-popup-' + key);
      expect(css('border-width')).toBe('0.072em');
      expect(css('border-radius')).toBe('0.43em');
      expect(popup('radius')).toBe('0.57em');
      expect(popup('cell-radius')).toBe('0.29em');
      widget.setAppearance({
        borderWidth: '0.125', borderRadius: ' 0.5EM ', popupBorderWidth: '0.1em',
        popupBorderRadius: '0.75', popupCellRadius: '0.25em',
      });
      await new Promise(r => setTimeout(r, 10));
      expect(popup('border-width')).toBe('0.1em');
      expect(popup('radius')).toBe('0.75em');
      expect(popup('cell-radius')).toBe('0.25em');
      widget.setAppearance({ popupBorderWidth: '0', popupBorderRadius: '0em', popupCellRadius: '0' });
      await new Promise(r => setTimeout(r, 10));
      expect(popup('border-width')).toBe('0em');
      expect(popup('radius')).toBe('0em');
      expect(popup('cell-radius')).toBe('0em');
      for (const height of [24, 52]) {
        widget.doResize({ width: 360, height });
        await Promise.resolve();
        expect(css('border-width')).toBe('0.125em');
        expect(css('border-radius')).toBe('0.5em');
      }
      widget.setAppearance({ borderWidth: '0', borderRadius: '0' });
      await Promise.resolve();
      expect(css('border-style')).toBe('none');
      expect(css('border-radius')).toBe('0em');
      widget.setAppearance({ borderWidth: '-1em', borderRadius: '1 2' });
      await Promise.resolve();
      expect(css('border-width')).toBe('0.072em');
      expect(css('border-radius')).toBe('0.43em');
      widget.setAppearance({ borderWidth: '1px', borderRadius: '6px' });
      await Promise.resolve();
      expect(css('border-width')).toBe('2px');
      expect(css('border-radius')).toBe('10px');
    } finally {
      widget.destroy();
    }
  });

  it('preserves adaptive sizing for legacy numeric borders across resolutions', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'responsiveRange',
      appearance: { borderWidth: 1, borderRadius: 6 },
      form: paraForm,
      width: 320,
      height: 32,
    });

    const host = (widget.element[0] as HTMLElement).querySelector('.fr-ant-daterange-host') as HTMLElement;
    expect(host).toBeTruthy();
    expect(host.style.getPropertyValue('--fr-adr-font-size')).toBe('14px');

    // Simulate compact low-resolution / FRM scaled height (24px) & narrow width (200px)
    widget.doResize({ width: 200, height: 24 });
    await Promise.resolve();
    expect(host.style.getPropertyValue('--fr-adr-font-size')).toBe('11px');
    expect(host.style.getPropertyValue('--fr-adr-icon-size')).toBe('11px');
    const pad = host.style.getPropertyValue('--fr-adr-pad-x');
    expect(pad.endsWith('em')).toBe(true);
    expect(parseFloat(pad) * 11).toBeCloseTo(4);

    // Simulate 4K big-screen height (52px) & wide container (520px)
    widget.doResize({ width: 520, height: 52 });
    await Promise.resolve();
    expect(host.style.getPropertyValue('--fr-adr-font-size')).toBe('21px');
    expect(host.style.getPropertyValue('--fr-adr-icon-size')).toBe('21px');
    expect(host.style.getPropertyValue('--fr-adr-border-width')).toBe('2px');
    expect(host.style.getPropertyValue('--fr-adr-border-radius')).toBe('10px');

    widget.destroy();
  });

  it('applies built-in theme-widget presets (quanfeng, zigongsi_1, feiyongguanli) at init and via setStylePreset', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'themedRange',
      form: paraForm,
      labelName: '统计日期：',
      appearance: { stylePreset: 'quanfeng' },
    });

    const rootEl = widget.element[0] as HTMLElement;
    const host = rootEl.querySelector('.fr-ant-daterange-host') as HTMLElement;
    expect(widget.getStylePreset()).toBe('quanfeng');
    expect(host.style.getPropertyValue('--fr-adr-bg-color')).toBe('transparent');
    expect(host.style.getPropertyValue('--fr-adr-text-color')).toBe('#FFFFFF');
    expect(host.style.getPropertyValue('--fr-adr-label-color')).toBe('#FFFFFF');
    expect(rootEl.querySelector('.fr-ant-daterange-prefix')).not.toBeNull();

    // Switch dynamically to zigongsi_1 (light pill + deep navy bold + no left icon)
    widget.setStylePreset('zigongsi_1');
    await Promise.resolve();
    expect(widget.getStylePreset()).toBe('zigongsi_1');
    expect(host.style.getPropertyValue('--fr-adr-bg-color')).toBe('#E7EAF1');
    expect(host.style.getPropertyValue('--fr-adr-text-color')).toBe('#083880');
    expect(host.style.getPropertyValue('--fr-adr-font-weight')).toBe('700');
    expect(rootEl.querySelector('.fr-ant-daterange-prefix')).toBeNull();

    // Switch dynamically to feiyongguanli (white card + rounded 10px + slate semibold + left calendar icon)
    widget.setStylePreset('feiyongguanli');
    await Promise.resolve();
    expect(widget.getStylePreset()).toBe('feiyongguanli');
    expect(host.style.getPropertyValue('--fr-adr-border-color')).toBe('#DFE1E6');
    expect(host.style.getPropertyValue('--fr-adr-border-radius')).toBe('0.71em');
    expect(host.style.getPropertyValue('--fr-adr-text-color')).toBe('#41444C');
    expect(host.style.getPropertyValue('--fr-adr-font-weight')).toBe('600');
    expect(rootEl.querySelector('.fr-ant-daterange-prefix')).not.toBeNull();

    widget.destroy();
  });

  it('encodes widgetname query parameter twice and leaves other URLs untouched', () => {
    const rawName = '日期 范围/A#1';
    const rawUrl = `/webroot/decision/view/report?op=fr_dialog&widgetname=${rawName}&cmd=getdata`;
    const expectedName = encodeURIComponent(encodeURIComponent(rawName));
    expect(encodeFineReportWidgetUrl(rawUrl)).toBe(
      `/webroot/decision/view/report?op=fr_dialog&widgetname=${expectedName}&cmd=getdata`
    );

    const leadingUrl = `http://localhost:8080/report?widgetname=${rawName}`;
    expect(encodeFineReportWidgetUrl(leadingUrl)).toBe(
      `http://localhost:8080/report?widgetname=${encodeURIComponent(encodeURIComponent(rawName))}`
    );

    const withoutWidgetName = '/webroot/decision/view/report?op=fr_dialog&cmd=getdata&a=b%20c';
    expect(encodeFineReportWidgetUrl(withoutWidgetName)).toBe(withoutWidgetName);
    expect(encodeFineReportWidgetUrl('')).toBe('');
  });

  it('retains seeded years during form assembly and reloads selected years on a real parameter change', async () => {
    const { FR, shortcuts, paraForm } = createMockFineReportEnv();
    const calls: any[] = [];
    FR.ajax = (request: any) => calls.push(request);
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'seeded', form: paraForm, allowedDatesFilterByDisplayYear: true,
      allowedDatesLoadedYears: [2024, 2026], allowedDates: ['2024-01-01', '2026-01-02'],
      defaultStartDate: '2024-01-01', defaultEndDate: '2026-01-02', widgetUrl: '/dates',
    });
    paraForm.addWidget(widget);
    let region = 'A';
    paraForm.addWidget({
      options: { widgetName: 'region', needSubmit: true }, getValue: () => region, setValue: vi.fn(),
    });
    await new Promise(resolve => setTimeout(resolve, 10));
    expect(widget.getAllowedDates()).toEqual(['2024-01-01', '2026-01-02']);
    expect(calls).toHaveLength(0);
    region = 'B';
    expect(widget.getAllowedDates()).toEqual([]);
    expect(calls).toHaveLength(1);
    expect(calls[0].data.displayYears.split(',')).toEqual(expect.arrayContaining(['2024', '2026']));
    calls[0].complete({ responseText: '["2026-02-03"]' }, 'success');
    expect(widget.getAllowedDates()).toEqual(['2026-02-03']);
    widget.destroy();
  });

  it('seeds allowedDates year cache from loadedYears and skips AJAX for cached years', async () => {
    const { shortcuts, paraForm, FR } = createMockFineReportEnv();
    const ajax = vi.fn();
    FR.ajax = ajax;
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      allowedDatesFilterByDisplayYear: true,
      allowedDatesLoadedYears: [2026],
      allowedDates: ['2026-01-02', '2026-01-05'],
      widgetUrl: '/webroot/decision/view/report?op=fr_dialog&widgetname=日期范围',
    });
    paraForm.addWidget(widget);

    expect(Array.from(widget._allowedDatesYearCache.get(2026) || [])).toEqual([
      '2026-01-02',
      '2026-01-05',
    ]);

    await widget.loadAllowedDatesForYears([2026]);
    expect(ajax).not.toHaveBeenCalled();
    widget.destroy();
  });

  it('loads a missing year via POST, merges with cached years, and avoids refetch', async () => {
    const { shortcuts, paraForm, FR } = createMockFineReportEnv();
    const widgetUrl = '/webroot/decision/view/report?op=fr_dialog&widgetname=日期范围';
    const calls: any[] = [];
    FR.ajax = vi.fn((opts: any) => {
      calls.push(opts);
    });
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      allowedDatesFilterByDisplayYear: true,
      allowedDatesLoadedYears: [2026],
      allowedDates: ['2026-01-02', '2026-01-05'],
      widgetUrl,
    });
    paraForm.addWidget(widget);

    const setLoadingSpy = vi.spyOn(widget._pickerVm.value, 'setAllowedDatesLoading');
    const loading = widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(1);
    expect(calls[0].type).toBe('POST');
    expect(calls[0].url).toBe(encodeFineReportWidgetUrl(widgetUrl));
    expect(calls[0].data.displayYear).toBe('2025');
    expect(calls[0].data.displayYears).toBe('2025');
    expect(setLoadingSpy).toHaveBeenCalledWith(true);

    calls[0].complete(
      { responseText: JSON.stringify(['2025-03-04', '2025-03-05']) },
      'success'
    );
    await loading;

    expect(widget._allowedDatesYearCache.get(2025)).toEqual(['2025-03-04', '2025-03-05']);
    expect(widget.getAllowedDates()).toEqual([
      '2025-03-04',
      '2025-03-05',
      '2026-01-02',
      '2026-01-05',
    ]);
    expect(setLoadingSpy).toHaveBeenLastCalledWith(false);

    await widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(1);
    widget.destroy();
  });

  it('deduplicates concurrent requests and caches empty-year results', async () => {
    const { shortcuts, paraForm, FR } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      allowedDatesFilterByDisplayYear: true,
      allowedDatesLoadedYears: [2026],
      allowedDates: ['2026-01-02', '2026-01-05'],
      widgetUrl: '/webroot/decision/view/report?op=fr_dialog&widgetname=日期范围',
    });
    paraForm.addWidget(widget);
    const calls: any[] = [];
    FR.ajax = vi.fn((opts: any) => {
      calls.push(opts);
    });

    const p1 = widget.loadAllowedDatesForYears([2027]);
    const p2 = widget.loadAllowedDatesForYears([2027]);
    expect(calls.length).toBe(1);
    calls[0].complete({ responseText: '[]' }, 'success');
    await Promise.all([p1, p2]);
    expect(widget._allowedDatesYearCache.has(2027)).toBe(true);
    expect(widget._allowedDatesYearCache.get(2027)).toEqual([]);

    await widget.loadAllowedDatesForYears([2027]);
    expect(calls.length).toBe(1);

    const p3 = widget.loadAllowedDatesForYears([2025, 2028]);
    expect(calls.length).toBe(2);
    expect(calls[1].data.displayYear).toBe('2025,2028');
    expect(calls[1].data.displayYears).toBe('2025,2028');
    calls[1].complete(
      { responseText: JSON.stringify(['2025-02-02', '2028-03-03']) },
      'success'
    );
    await p3;

    expect(widget._allowedDatesYearCache.get(2025)).toEqual(['2025-02-02']);
    expect(widget._allowedDatesYearCache.get(2028)).toEqual(['2028-03-03']);
    expect(widget.getAllowedDates()).toEqual([
      '2025-02-02',
      '2026-01-02',
      '2026-01-05',
      '2028-03-03',
    ]);
    widget.destroy();
  });

  it('does not cache failed requests so the year can be retried', async () => {
    const { shortcuts, paraForm, FR } = createMockFineReportEnv();
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      allowedDatesFilterByDisplayYear: true,
      allowedDatesLoadedYears: [2026],
      allowedDates: ['2026-01-02'],
      widgetUrl: '/webroot/decision/view/report?op=fr_dialog&widgetname=日期范围',
    });
    paraForm.addWidget(widget);
    const calls: any[] = [];
    FR.ajax = vi.fn((opts: any) => {
      calls.push(opts);
    });

    const failed = widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(1);
    calls[0].error();
    await failed;
    expect(widget._allowedDatesYearCache.has(2025)).toBe(false);
    expect(widget._allowedDatesPendingYears.size).toBe(0);

    const retry = widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(2);
    calls[1].complete({ responseText: JSON.stringify(['2025-01-09']) }, 'success');
    await retry;
    expect(widget._allowedDatesYearCache.get(2025)).toEqual(['2025-01-09']);
    widget.destroy();
  });

  it('clears cache and reloads with latest __parameters__ when linked parameters change', async () => {
    const { shortcuts, paraForm, FR } = createMockFineReportEnv();
    let company = 'A';
    const companyWidget: any = {
      options: { widgetName: 'company', needSubmit: true },
      getValue: () => company,
    };
    paraForm.addWidget(companyWidget);
    const calls: any[] = [];
    FR.ajax = vi.fn((opts: any) => {
      calls.push(opts);
    });
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      startParamName: 'startDate',
      endParamName: 'endDate',
      allowedDatesFilterByDisplayYear: true,
      allowedDatesLoadedYears: [2025],
      allowedDates: ['2025-01-01'],
      widgetUrl: '/webroot/decision/view/report?op=fr_dialog&widgetname=日期范围',
    });
    paraForm.addWidget(widget);

    await widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(0);

    company = 'B';
    const reloading = widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(1);
    const sentParams = JSON.parse(calls[0].data.__parameters__);
    expect(sentParams.COMPANY).toBe('B');
    calls[0].complete({ responseText: '[]' }, 'success');
    await reloading;
    expect(widget._allowedDatesYearCache.get(2025)).toEqual([]);

    // Own widget value changes are excluded from the external snapshot.
    widget.setValue(['2025-02-01', '2025-02-02'], false);
    await widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(1);
    widget.destroy();
  });

  it('renders RangePicker and single DatePicker headers/alignment for Sunday and Monday week starts, isolated per instance', async () => {
    const { shortcuts, paraForm } = createMockFineReportEnv();
    const baseOptions = {
      form: paraForm,
      defaultStartDate: '2026-01-01',
      defaultEndDate: '2026-01-31',
      enablePresets: false,
    };

    const sundayRange = new shortcuts[WIDGET_XTYPE]({
      ...baseOptions,
      widgetName: 'weekStartSundayRange',
      firstDayOfWeek: 0,
    });
    const mondayRange = new shortcuts[WIDGET_XTYPE]({
      ...baseOptions,
      widgetName: 'weekStartMondayRange',
      firstDayOfWeek: 1,
    });
    paraForm.addWidget(sundayRange);
    paraForm.addWidget(mondayRange);

    try {
      openWidgetPopup(sundayRange);
      await new Promise((r) => setTimeout(r, 20));
      const sundayDropdown = document.querySelector<HTMLElement>(
        `.fr-ant-daterange-dropdown--${sundayRange._instanceId}`
      );
      expect(readFirstCalendarPanel(sundayDropdown)).toEqual({
        headers: ['日', '一', '二', '三', '四', '五', '六'],
        dayOneColumn: 4,
      });

      openWidgetPopup(mondayRange);
      await new Promise((r) => setTimeout(r, 20));
      const mondayDropdown = document.querySelector<HTMLElement>(
        `.fr-ant-daterange-dropdown--${mondayRange._instanceId}`
      );
      expect(readFirstCalendarPanel(mondayDropdown)).toEqual({
        headers: ['一', '二', '三', '四', '五', '六', '日'],
        dayOneColumn: 3,
      });

      // Re-open the Sunday instance while the Monday instance remains mounted.
      openWidgetPopup(sundayRange);
      await new Promise((r) => setTimeout(r, 20));
      const sundayDropdownAgain = document.querySelector<HTMLElement>(
        `.fr-ant-daterange-dropdown--${sundayRange._instanceId}`
      );
      expect(readFirstCalendarPanel(sundayDropdownAgain)).toEqual({
        headers: ['日', '一', '二', '三', '四', '五', '六'],
        dayOneColumn: 4,
      });

      const sundaySingle = new shortcuts[WIDGET_XTYPE]({
        widgetName: 'weekStartSundaySingle',
        form: paraForm,
        selectionMode: 'single',
        defaultStartDate: '2026-01-01',
        firstDayOfWeek: 0,
        enablePresets: false,
      });
      const mondaySingle = new shortcuts[WIDGET_XTYPE]({
        widgetName: 'weekStartMondaySingle',
        form: paraForm,
        selectionMode: 'single',
        defaultStartDate: '2026-01-01',
        firstDayOfWeek: 1,
        enablePresets: false,
      });
      paraForm.addWidget(sundaySingle);
      paraForm.addWidget(mondaySingle);

      try {
        openWidgetPopup(sundaySingle);
        await new Promise((r) => setTimeout(r, 20));
        const sundaySingleDropdown = document.querySelector<HTMLElement>(
          `.fr-ant-daterange-dropdown--${sundaySingle._instanceId}`
        );
        expect(readFirstCalendarPanel(sundaySingleDropdown)).toEqual({
          headers: ['日', '一', '二', '三', '四', '五', '六'],
          dayOneColumn: 4,
        });

        openWidgetPopup(mondaySingle);
        await new Promise((r) => setTimeout(r, 20));
        const mondaySingleDropdown = document.querySelector<HTMLElement>(
          `.fr-ant-daterange-dropdown--${mondaySingle._instanceId}`
        );
        expect(readFirstCalendarPanel(mondaySingleDropdown)).toEqual({
          headers: ['一', '二', '三', '四', '五', '六', '日'],
          dayOneColumn: 3,
        });
      } finally {
        sundaySingle.destroy();
        mondaySingle.destroy();
      }
    } finally {
      sundayRange.destroy();
      mondayRange.destroy();
    }
  });

  it('setAllowedDates disables auto-year loading and reloadAllowedDates forces a refresh', async () => {
    const { shortcuts, paraForm, FR } = createMockFineReportEnv();
    const calls: any[] = [];
    FR.ajax = vi.fn((opts: any) => {
      calls.push(opts);
    });
    const widget = new shortcuts[WIDGET_XTYPE]({
      widgetName: 'dateRange',
      form: paraForm,
      allowedDatesFilterByDisplayYear: true,
      allowedDatesLoadedYears: [2025],
      allowedDates: ['2025-01-01'],
      widgetUrl: '/webroot/decision/view/report?op=fr_dialog&widgetname=日期范围',
    });
    paraForm.addWidget(widget);

    await widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(0);

    widget.setAllowedDates(['2025-06-01']);
    expect(widget._allowedDatesAutoYear).toBe(false);
    expect(widget._allowedDatesYearCache.size).toBe(0);
    expect(widget.getAllowedDates()).toEqual(['2025-06-01']);

    await widget.loadAllowedDatesForYears([2025]);
    expect(calls.length).toBe(0);

    const firstReload = widget.reloadAllowedDates(2025);
    expect(widget._allowedDatesAutoYear).toBe(true);
    expect(calls.length).toBe(1);
    expect(calls[0].data.displayYear).toBe('2025');
    calls[0].complete({ responseText: JSON.stringify(['2025-07-07']) }, 'success');
    await firstReload;
    expect(widget._allowedDatesYearCache.get(2025)).toEqual(['2025-07-07']);

    const forcedReload = widget.reloadAllowedDates(2025);
    expect(calls.length).toBe(2);
    calls[1].complete({ responseText: JSON.stringify(['2025-08-08']) }, 'success');
    await forcedReload;
    expect(widget.getAllowedDates()).toEqual(['2025-08-08']);
    widget.destroy();
  });
});
