<?xml version="1.0" encoding="UTF-8"?>
<Form xmlVersion="20211223" releaseVersion="10.0.0">
<TableDataMap/>
<Parameters/>
<Layout class="com.fr.form.ui.container.WBorderLayout">
<WidgetName name="form"/>
<WidgetAttr aspectRatioLocked="false" aspectRatioBackup="-1.0" description="">
<PrivilegeControl/>
</WidgetAttr>
<Margin top="0" left="0" bottom="0" right="0"/>
<Border>
<border style="0" color="-723724" borderRadius="0" type="0" borderStyle="0"/>
<WidgetTitle>
<O><![CDATA[FRM Body 独立联动示例]]></O>
<FRFont name="SimSun" style="0" size="72"/>
<Position pos="0"/>
</WidgetTitle>
<Alpha alpha="1.0"/>
</Border>
<LCAttr vgap="0" hgap="0" compInterval="0"/>
<Center class="com.fr.form.ui.container.WFitLayout">
<WidgetName name="body"/>
<WidgetAttr aspectRatioLocked="false" aspectRatioBackup="-1.0" description="">
<PrivilegeControl/>
</WidgetAttr>
<Margin top="12" left="12" bottom="12" right="12"/>
<Border>
<border style="0" color="-723724" borderRadius="0" type="0" borderStyle="0"/>
<WidgetTitle>
<O><![CDATA[无参数面板看板]]></O>
<FRFont name="SimSun" style="0" size="72"/>
<Position pos="0"/>
</WidgetTitle>
<Alpha alpha="1.0"/>
</Border>
<LCAttr vgap="0" hgap="0" compInterval="8"/>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.form.ui.container.WAbsoluteLayout">
<WidgetName name="absolute_toolbar"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<Margin top="0" left="0" bottom="0" right="0"/>
<Border>
<border style="0" color="-723724" borderRadius="0" type="0" borderStyle="0"/>
<WidgetTitle>
<O><![CDATA[绝对画布筛选区]]></O>
<FRFont name="SimSun" style="0" size="72"/>
<Position pos="0"/>
</WidgetTitle>
<Alpha alpha="1.0"/>
</Border>
<LCAttr vgap="0" hgap="0" compInterval="0"/>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.plugin.daterange.widget.AntDateRangeWidget">
<WidgetName name="trendDateRange"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<AntDateRangeAttr allowClear="true" defaultStartDate="" defaultEndDate="" defaultQuickRange="last7Days" minDate="" maxDate="" formatText="YYYY-MM-DD" paramMode="dual" startParamName="trendStart" endParamName="trendEnd" separator="," autoQuery="false" enablePresets="true" enabledPresets="today,yesterday,last7Days,last30Days,thisWeek,thisMonth" startPlaceholder="趋势开始日期" endPlaceholder="趋势结束日期" fitContainer="true"/>
</InnerWidget>
<BoundsAttr x="12" y="10" width="320" height="32"/>
</Widget>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.plugin.daterange.widget.AntDateRangeWidget">
<WidgetName name="orderDateRange"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<AntDateRangeAttr allowClear="true" defaultStartDate="" defaultEndDate="" defaultQuickRange="thisMonth" minDate="" maxDate="" formatText="YYYY-MM-DD" paramMode="dual" startParamName="orderStart" endParamName="orderEnd" separator="," autoQuery="false" enablePresets="true" enabledPresets="thisMonth,lastMonth,thisQuarter,lastQuarter,thisYear,ytd" startPlaceholder="订单开始日期" endPlaceholder="订单结束日期" fitContainer="true"/>
</InnerWidget>
<BoundsAttr x="480" y="10" width="320" height="32"/>
</Widget>
</InnerWidget>
<BoundsAttr x="0" y="0" width="936" height="56"/>
</Widget>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.form.ui.ElementCaseEditor">
<WidgetName name="report_trend"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<FormElementCase>
<ReportPageAttr><HR/><FR/><HC/><FC/></ReportPageAttr>
<ColumnPrivilegeControl/>
<RowPrivilegeControl/>
<RowHeight defaultValue="723900"><![CDATA[900000,723900]]></RowHeight>
<ColumnWidth defaultValue="2743200"><![CDATA[4572000,4572000]]></ColumnWidth>
<CellElementList>
<C c="0" r="0"><O><![CDATA[销售趋势区间起点 ($trendStart)]]></O><PrivilegeControl/><Expand/></C>
<C c="1" r="0"><O><![CDATA[销售趋势区间终点 ($trendEnd)]]></O><PrivilegeControl/><Expand/></C>
<C c="0" r="1"><O t="Formula" class="Formula"><Attributes><![CDATA[=$trendStart]]></Attributes></O><PrivilegeControl/><Expand/></C>
<C c="1" r="1"><O t="Formula" class="Formula"><Attributes><![CDATA[=$trendEnd]]></Attributes></O><PrivilegeControl/><Expand/></C>
</CellElementList>
<ReportAttrSet><ReportSettings headerHeight="0" footerHeight="0"><PaperSetting/></ReportSettings></ReportAttrSet>
</FormElementCase>
</InnerWidget>
<BoundsAttr x="0" y="64" width="464" height="440"/>
</Widget>
<Widget class="com.fr.form.ui.container.WAbsoluteLayout$BoundsWidget">
<InnerWidget class="com.fr.form.ui.ElementCaseEditor">
<WidgetName name="report_order"/>
<WidgetAttr description="">
<PrivilegeControl/>
</WidgetAttr>
<FormElementCase>
<ReportPageAttr><HR/><FR/><HC/><FC/></ReportPageAttr>
<ColumnPrivilegeControl/>
<RowPrivilegeControl/>
<RowHeight defaultValue="723900"><![CDATA[900000,723900]]></RowHeight>
<ColumnWidth defaultValue="2743200"><![CDATA[4572000,4572000]]></ColumnWidth>
<CellElementList>
<C c="0" r="0"><O><![CDATA[订单统计区间起点 ($orderStart)]]></O><PrivilegeControl/><Expand/></C>
<C c="1" r="0"><O><![CDATA[订单统计区间终点 ($orderEnd)]]></O><PrivilegeControl/><Expand/></C>
<C c="0" r="1"><O t="Formula" class="Formula"><Attributes><![CDATA[=$orderStart]]></Attributes></O><PrivilegeControl/><Expand/></C>
<C c="1" r="1"><O t="Formula" class="Formula"><Attributes><![CDATA[=$orderEnd]]></Attributes></O><PrivilegeControl/><Expand/></C>
</CellElementList>
<ReportAttrSet><ReportSettings headerHeight="0" footerHeight="0"><PaperSetting/></ReportSettings></ReportAttrSet>
</FormElementCase>
</InnerWidget>
<BoundsAttr x="472" y="64" width="464" height="440"/>
</Widget>
<Sorted sorted="false"/>
<MobileWidgetList/>
<FrozenWidgets/>
<WidgetZoomAttr compState="0"/>
<AppRelayout appRelayout="true"/>
<Size width="960" height="540"/>
</Center>
</Layout>
<DesignerVersion DesignerVersion="KAA"/>
<PreviewType PreviewType="0"/>
</Form>
