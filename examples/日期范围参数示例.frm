<?xml version="1.0" encoding="UTF-8"?>
<Form xmlVersion="20211223" releaseVersion="10.0.0">
<TableDataMap/>
<Parameters>
<Parameter>
<Attributes name="startDate"/>
<O><![CDATA[2026-01-01]]></O>
</Parameter>
<Parameter>
<Attributes name="endDate"/>
<O><![CDATA[2026-01-31]]></O>
</Parameter>
</Parameters>
<Layout class="com.fr.form.ui.container.WBorderLayout">
<WidgetName name="form"/>
<WidgetAttr aspectRatioLocked="false" aspectRatioBackup="-1.0" description="">
<PrivilegeControl/>
</WidgetAttr>
<Margin top="0" left="0" bottom="0" right="0"/>
<Border>
<border style="0" color="-723724" borderRadius="0" type="0" borderStyle="0"/>
<WidgetTitle>
<O><![CDATA[销售看板参数面板示例]]></O>
<FRFont name="SimSun" style="0" size="72"/>
<Position pos="0"/>
</WidgetTitle>
<Alpha alpha="1.0"/>
</Border>
<LCAttr vgap="0" hgap="0" compInterval="0"/>
<NorthAttr size="68"/>
<North class="com.fr.form.ui.container.WParameterLayout">
<WidgetName name="para"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<Margin top="0" left="0" bottom="0" right="0"/>
<Border>
<border style="0" color="-723724" borderRadius="0" type="0" borderStyle="0"/>
<WidgetTitle>
<O><![CDATA[参数面板]]></O>
<FRFont name="SimSun" style="0" size="72"/>
<Position pos="0"/>
</WidgetTitle>
<Alpha alpha="1.0"/>
</Border>
<Background name="ColorBackground" color="-526086"/>
<LCAttr vgap="0" hgap="0" compInterval="0"/>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.form.ui.Label">
<WidgetName name="label0"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<widgetValue>
<O><![CDATA[统计区间：]]></O>
</widgetValue>
<LabelAttr verticalcenter="true" textalign="4" autoline="true"/>
<FRFont name="SimSun" style="0" size="72"/>
<border style="0" color="-723724"/>
</InnerWidget>
<BoundsAttr x="24" y="18" width="84" height="32"/>
</Widget>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.plugin.daterange.widget.AntDateRangeWidget">
<WidgetName name="dateRange"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<AntDateRangeAttr allowClear="true" defaultStartDate="" defaultEndDate="" defaultQuickRange="thisMonth" minDate="" maxDate="" formatText="YYYY-MM-DD" paramMode="dual" startParamName="startDate" endParamName="endDate" separator="," autoQuery="true" enablePresets="true" enabledPresets="today,yesterday,last7Days,last30Days,thisWeek,lastWeek,thisMonth,lastMonth,thisQuarter,lastQuarter,thisYear,ytd" startPlaceholder="开始日期" endPlaceholder="结束日期" fitContainer="true"/>
</InnerWidget>
<BoundsAttr x="116" y="18" width="320" height="32"/>
</Widget>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.form.parameter.FormSubmitButton">
<WidgetName name="Search"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<Text><![CDATA[查询]]></Text>
<Hotkeys><![CDATA[enter]]></Hotkeys>
</InnerWidget>
<BoundsAttr x="456" y="18" width="80" height="32"/>
</Widget>
<Sorted sorted="false"/>
<Display display="true"/>
<DelayDisplayContent delay="false"/>
<UseParamsTemplate use="false"/>
<Position position="0"/>
<Design_Width design_width="960"/>
<NameTagModified/>
<WidgetNameTagMap/>
</North>
<Center class="com.fr.form.ui.container.WFitLayout">
<WidgetName name="body"/>
<WidgetAttr aspectRatioLocked="false" aspectRatioBackup="-1.0" description="">
<PrivilegeControl/>
</WidgetAttr>
<Margin top="8" left="8" bottom="8" right="8"/>
<Border>
<border style="0" color="-723724" borderRadius="0" type="0" borderStyle="0"/>
<WidgetTitle>
<O><![CDATA[看板主体]]></O>
<FRFont name="SimSun" style="0" size="72"/>
<Position pos="0"/>
</WidgetTitle>
<Alpha alpha="1.0"/>
</Border>
<LCAttr vgap="0" hgap="0" compInterval="8"/>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.form.ui.ElementCaseEditor">
<WidgetName name="report_summary"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<FormElementCase>
<ReportPageAttr>
<HR/>
<FR/>
<HC/>
<FC/>
</ReportPageAttr>
<ColumnPrivilegeControl/>
<RowPrivilegeControl/>
<RowHeight defaultValue="723900"><![CDATA[1000000,723900]]></RowHeight>
<ColumnWidth defaultValue="2743200"><![CDATA[5486400,5486400]]></ColumnWidth>
<CellElementList>
<C c="0" r="0"><O><![CDATA[趋势汇总块 - 开始日期]]></O><PrivilegeControl/><Expand/></C>
<C c="1" r="0"><O><![CDATA[趋势汇总块 - 结束日期]]></O><PrivilegeControl/><Expand/></C>
<C c="0" r="1"><O t="Formula" class="Formula"><Attributes><![CDATA[=$startDate]]></Attributes></O><PrivilegeControl/><Expand/></C>
<C c="1" r="1"><O t="Formula" class="Formula"><Attributes><![CDATA[=$endDate]]></Attributes></O><PrivilegeControl/><Expand/></C>
</CellElementList>
<ReportAttrSet>
<ReportSettings headerHeight="0" footerHeight="0"><PaperSetting/></ReportSettings>
</ReportAttrSet>
</FormElementCase>
</InnerWidget>
<BoundsAttr x="0" y="0" width="944" height="460"/>
</Widget>
<Sorted sorted="false"/>
<MobileWidgetList/>
<FrozenWidgets/>
<WidgetZoomAttr compState="0"/>
<AppRelayout appRelayout="true"/>
<Size width="960" height="480"/>
</Center>
</Layout>
<DesignerVersion DesignerVersion="KAA"/>
<PreviewType PreviewType="0"/>
</Form>
