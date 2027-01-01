# AntDateRangePicker — FineReport 10.0 日期范围选择控件插件

基于 **Vue 3 + Ant Design Vue 4.x (`RangePicker`) + Day.js** 封装的 FineReport 10.0 原生扩展控件插件，离线内置全部前端静态资源（无外部 CDN 依赖），支持 PC Web 端的 **CPT 参数面板**、**FRM 参数面板**、**FRM Body**、**Tab 块** 及 **绝对画布块**。

## 1. 已验证构建环境

| 项目 | 版本 / 信息 |
| --- | --- |
| 目标平台 | FineReport 10.0（基于本机 `/Applications/FineReport` 10.0 JAR 编译验证） |
| JDK | OpenJDK 1.8.0_452 (Zulu 8) |
| 前端技术栈 | Vue 3.5 + Ant Design Vue 4.2 + Day.js 1.11 (`zh-cn`，周一为每周第一天) + Vite 6 |
| 插件 ID | `com.fr.plugin.ant.daterangepicker` |
| 插件版本 | `1.0.7` |
| 浏览器目标 | Chrome 75 及以上、现代 Edge（不支持 IE） |

## 2. 安装步骤

1. 打开 FineReport 10.0 设计器，进入 **服务器 -> 插件管理 -> 从本地安装**。
2. 选择插件安装包 `dist/AntDateRangePicker-1.0.7.zip` 完成安装并重启设计器。
3. 如部署到独立报表服务器，在决策平台 **管理系统 -> 插件管理 -> 从本地安装** 上传同一个 ZIP 包。
4. 安装完成后，可在以下位置看到 **日期范围** 控件：
   - CPT 普通报表 -> 参数面板工具栏
   - FRM 决策报表 -> 参数面板工具栏
   - FRM 决策报表 -> Body / Tab 块 / 绝对画布块控件栏

## 3. 从源码构建

### 方式 A：使用内置构建脚本（推荐）

```bash
# 默认读取 /Applications/FineReport 下的 FineReport 10.0 JAR
# 若安装路径不同，可通过 FR_HOME 环境变量指定，或将 JAR 放入 lib/ 目录
cd frontend && npm install && cd ..
./build.sh
```

构建完成后产出：
- `build/libs/fr-plugin-ant-date-range-picker-1.0.7.jar`
- `dist/AntDateRangePicker-1.0.7.zip`

### 方式 B：使用 Gradle

```bash
gradle packagePlugin
```

### 运行自动化测试

```bash
# 前端单测与 FineReport 适配器集成测试（Vitest）
cd frontend && npm run test && npm run typecheck

# Java 插件模型 XML/JSON/Provider 验证测试（构建脚本第 4 步会自动编译并执行）
./build.sh

# 如仅需重新执行 Java 验证套件（跳过前端构建）
SKIP_FRONTEND=1 ./build.sh
```

## 4. 设计器属性说明

右侧属性面板保留 FineReport 原生基础属性（控件名称 `widgetName`、标签名称 `labelName`、可用、可见、允许为空、错误信息及事件面板），并在高级属性区直接前置 **「选择模式」（`selectionMode`）**、**「标签位置」（`labelPosition`）** 与 **「预设样式」（`stylePreset`：默认样式 / 全风主题 / 全风高管 / 子公司样式 / 费用管理 / 用户自定义预设 / 自定义）** 下拉框（实时刷新画布并与弹窗双向同步），其下方为统一配置入口 **「日期范围配置」（`widgetConfig`）**。双日期模式显示以下五个分页，单日期模式隐藏「快捷日期」。

| 分页 | 配置项 | 默认值 |
| --- | --- | --- |
| **日期与基础** | 控件与面板的基础字号、vw/vh 范围、标签名称（与原生栏双向同步，填入后显示静态文本标签）、允许为空、允许清空、自适应容器尺寸、为空提示、起止提示文字、**选择模式**（双日期范围模式 / 单日期模式）、**显示类型**（日期型 / 时间型 / 日期+时间型）、**时间格式**（可下拉选择 `HH:mm:ss`/`HH:mm`/`HH`/`HH时mm分ss秒` 等并支持自定义编辑）、**日期格式**（可下拉选择 `YYYY-MM-DD`/`YYYY/MM/DD`/`YYYY.MM.DD`/`YYYYMMDD`/`YYYY年MM月DD日` 等并支持自定义编辑）、默认开始/单值与结束值（支持无/日期/文本或时间/帆软公式）、默认动态范围、最小/最大可选值、**可选日期范围**（支持帆软公式返回日期数组/数据集列如 `=ds1.select(date)`、`=ARRAY(...)`，或文本列表与区间如 `2026-01-01,2026-01-05~2026-01-07`） | 双日期范围 + 日期型（`YYYY-MM-DD`），标签位于控件外部，允许清空，自适应容器 |
| **参数与联动** | 参数返回模式（双参数 / 单参数）、开始/结束日期参数名、单参数分隔符、选完自动查询 | 双参数，`startDate` / `endDate`，分隔符 `,` |
| **快捷日期** | 启用快捷日期栏开关、12 项快捷范围多选（含全选 / 全不选） | 启用，全选 12 项 |
| **控件样式** | 字体样式、标签样式、边框设置、背景色、日期文字、图标与中间文本。顶部可预览默认、悬浮和聚焦效果 | 白底、实线边框、右侧日历图标，区间用 `→` 分隔 |
| **控件面板样式** | 字体样式、边框设置、背景色、年月标题、日期文字、选中与高亮、快捷日期栏 | Ant Design 默认样式 |

两个样式页共用预设。可切换内置主题、保存或删除自定义预设，也可恢复默认。自定义预设保存在 `~/.finereport/ant-daterangepicker-presets.json`，可从属性栏复用。

### 控件样式

| 分组 | 填写方法 |
| --- | --- |
| 字体样式 | 设置控件字体颜色。基础字号和 vw/vh 范围在「日期与基础」中设置，属性栏原生字号只读。 |
| 标签样式 | 在「日期与基础」填写标签名称，在这里选择位置、加粗及边距。字号和颜色留空时跟随控件。 |
| 边框设置 | 设置样式、阴影、宽度、圆角和默认、悬浮、聚焦三种边框色。边距按 CSS `padding` 处理。 |
| 背景色 | 选择背景色或勾选透明。 |
| 日期文字 | 字号和颜色留空时跟随控件。可选常规、半粗、加粗。每个日期的宽度留空或填 `auto` 时按文本自适应，也可填 `90px`、`6rem` 或 `6em`。 |
| 图标与中间文本 | 左侧支持上传 1 MB 以内的 PNG 或 SVG，图片嵌入模板，按透明度着色，建议使用透明底单色图标。左右图标和中间文本颜色留空时沿用控件字体颜色。图标间距控制图标和日期之间的距离，分隔间距作用于中间文本两侧。单日期模式隐藏中间文本和分隔间距。 |

标签和日期边距按 CSS `margin` 处理，边框内边距按 `padding` 处理。都可按上、右、下、左顺序填 1 至 4 个值，如 `0 0.5` 或 `0.25 0.5 0.25 1`。只有外边距可使用负值或 `auto`。

### 控件面板样式

面板顶部提供实时预览和三种快捷配色。切换快捷配色只更新面板颜色，保留已设置的字号、加粗、边距和边框样式。面板默认沿用控件字号，可在「日期与基础」中单独指定。年月标题、日期和快捷栏的字号及常规文字色留空时跟随面板。各部分可独立设置加粗。

| 分组 | 填写方法 |
| --- | --- |
| 字体样式 | 设置面板字体颜色。 |
| 边框设置 | 可选实线、虚线、点线或无边框，设置宽度、圆角、颜色、阴影和分割线。边距按 CSS `padding` 处理，留空使用默认值，可填 1 至 4 个非负值，如 `0.25 0.5`。 |
| 背景色 | 设置面板底色或勾选透明。标题、可选日期和快捷栏的背景可分别设为透明。 |
| 年月标题 | 设置年月文字的字号、颜色、加粗和标题栏背景。 |
| 日期文字 | 设置日期字号、行间距、可选日期的文字色、加粗方式和背景。可单独设置星期及非本月日期颜色。不可选文字色留空时使用淡化效果。 |
| 选中与高亮 | 设置选中文字色和背景色、悬浮色、今日边框色、日期圆角及区间背景色。 |
| 快捷日期栏 | 设置字号、颜色、加粗、栏宽、选项间距、背景及悬浮和选中时的高亮颜色。单日期模式隐藏快捷日期栏和区间背景色，保留原有配置。 |

### 边框设置 → 边框阴影

控件和日期面板各自选择「无阴影」「轻阴影」「默认柔和阴影」「强阴影」或「自定义」。控件默认无阴影，聚焦光圈独立保留。面板沿用原有预设。切换阴影模式会保留自定义值。

选择「自定义」后，可以选颜色、设置不透明度（0 至 100%）和勾选内阴影。偏移、模糊和扩展按各自的基础字号计算，支持纯数字或带 em 的值。水平正值向右，垂直正值向下，模糊半径不能为负。正扩展值会增大阴影范围，负值会收缩范围。例如字号为 16px 时，垂直偏移 `0.25`、模糊半径 `0.75` 分别对应 4px 和 12px。

```js
widget.setAppearance({
  controlShadow: 'custom', controlShadowColor: '#1677FF', controlShadowOpacity: 24,
  controlShadowOffsetX: '0', controlShadowOffsetY: '0.25em',
  controlShadowBlur: '0.75em', controlShadowSpread: '-0.125em', controlShadowInset: false,
  popupShadow: 'light'
});
```

面板自定义参数使用相同后缀，如 `popupShadowColor`、`popupShadowBlur`。阴影模式为 `none`、`light`、`default`、`strong` 或 `custom`。

### 日期与基础 → 基础字号

- **控件字号**留空时沿用模板原生字号，新控件默认 14px。
- **面板字号**留空或填 `1em` 时跟随控件，填 `1.25em` 时为控件字号的 1.25 倍。也可独立填写下表中的单位。旧版面板的 11 至 18 整数仍随整个弹窗缩放。

| 两处均可填写 | 效果 | 1920 × 1080 视口 |
| --- | --- | --- |
| `16px` | 固定字号，不受上下限影响 | 16px |
| `0.75vw` | 视口宽度的 0.75% | 14.4px |
| `1.3vh` | 视口高度的 1.3% | 14.04px |

两处的「vw / vh 字号范围」分别设置，默认均为 12 至 24px。浏览器在窗口变化时重新计算字号。嵌入 iframe 时以报表所在框架的视口为准。设计器按 1920 × 1080 预览并取整。切换内置主题保留基础字号和范围。自定义预设可保存、恢复整套设置。

### 两个样式页中的 em

字号、边距、间距、边框宽度和圆角可以只填数字。例如 `1.25` 与 `1.25em` 等效。先计算基础字号和上下限，再乘局部字号倍数。局部字号留空继承，边距和间距留空采用默认值。间距填单个非负值，填 `0` 取消间距。已有模板中显式填写的 px、vw、vh 字号及带单位的边距继续按原单位计算。

控件和面板的边框宽度、圆角分别按各自的基础字号计算，日期圆角按日期字号计算。每项都可填一个非负数，留空恢复默认值，填 `0` 取消边框或圆角。浏览器会把边框线宽对齐到设备像素，缩放时可能出现小幅取整。

旧模板和自定义预设中的整数字段会显示为带 `px` 的值，保留原有缩放逻辑。要改成相对字号，直接在设计器中填写倍数或带 `em` 的值。调用 `setAppearance` 时请使用字符串表示 em 倍数，数值类型继续沿用旧版像素逻辑。

| 设置 | 示例 | 控件和面板基础字号均为 16px 时 |
| --- | --- | --- |
| 标签字号、年月标题字号 | `1.25` | 20px |
| 标签边距 | `0 0.5 0 0` | 若标签为 20px，右边距为 10px |
| 控件或面板内边距 | `0.25 0.5` | 上下 4px，左右 8px |
| 边框宽度、圆角 | `0.125`、`0.5em` | 边框 2px，圆角 8px |
| 日期圆角 | `0.25` | 若日期字号为 14px，圆角为 3.5px |
| 日期字号、日期行间距 | `0.875`、`0.5` | 日期为 14px，行间距为 7px |
| 快捷项间距 | `0.25` | 若快捷项字号为 16px，间距为 4px |

## 5. 参数传递与 SQL 边界建议

### 双参数模式（推荐）

控件同时维护并原子提交 `startDate` 与 `endDate`（无需手工配置两个隐藏控件；若模板中已放置同名隐藏控件也会自动静默同步并去重联动）：

```sql
-- 推荐：对于时间戳 / DATETIME 字段，使用半开区间确保包含结束日全天数据
SELECT *
FROM orders
WHERE order_time >= '${startDate} 00:00:00'
  AND order_time < DATE_ADD('${endDate}', INTERVAL 1 DAY)
```

对于纯日期（`DATE`）字段：

```sql
SELECT *
FROM orders
WHERE order_date >= '${startDate}'
  AND order_date <= '${endDate}'
```

### 单参数模式

控件名为 `dateRange`，返回形如 `2026-01-01,2026-01-31`（分隔符可配置），可在帆软公式或 SQL 中拆分使用。

## 6. JavaScript 控件 API

在 CPT 参数面板或 FRM 决策报表中通过 `getWidgetByName` 获取控件实例：

```javascript
// CPT 参数面板
var picker = _g().parameterEl.getWidgetByName("dateRange");
// FRM 决策报表 Body
var picker = _g().getWidgetByName("dateRange");

picker.getValue();                             // "2026-01-01,2026-01-31"（空时返回 ""）
picker.setValue(["2026-02-01", "2026-02-28"]); // 支持数组 / 字符串 / {startDate, endDate}
picker.setValue("2026-02-01,2026-02-28", true);// 第二个参数传 true 触发联动与事件

picker.getStartDate();                         // "2026-02-01"
picker.getEndDate();                           // "2026-02-28"
picker.setStartDate("2026-02-05", true);
picker.setEndDate("2026-02-20", true);

picker.clear();                                // 同步清空起止日期
picker.reset();                                // 恢复设计器默认值（动态范围按当天重算）
picker.setEnable(false);                       // 禁用 / 启用
picker.setVisible(false);                      // 隐藏 / 显示
picker.getLabelName();                         // 读取组件标签文本
picker.setLabelName("统计周期：");              // 动态更新组件标签（传空串可隐藏）
picker.getLabelPosition();                     // 读取标签位置（"outside" | "inside"）
picker.setLabelPosition("inside");             // 动态切换标签位置（"outside" 控件外部 / "inside" 控件样式内部）
picker.getAllowedDates();                      // 读取当前可选日期白名单（未限制时返回 null）
picker.setAllowedDates(["2026-01-01", "2026-01-05", "2026-01-10"]); // 动态设置可选日期（支持数组 / 逗号分隔文本或区间 / 传 null 取消限制）
picker.getStylePreset();                       // 读取当前预设样式名（"default" | "quanfeng" | "quanfeng_gaoguan" | "zigongsi_1" | "feiyongguanli" | "custom"）
picker.setStylePreset("zigongsi_1");           // 运行时一键切换预设样式（同步控件与弹窗全套主题）
picker.setAppearance({ separatorText: "至", borderColor: "#1677FF", rightIconType: "clock", popupBgColor: "#141B2D", popupSelectedBgColor: "#1677FF" }); // 动态调整输入框与弹窗外观
picker.setAppearance({ controlFontSize: "0.75vw", minFontSize: 12, maxFontSize: 24 });
picker.setAppearance({
  textColor: "#123456", labelFontSize: "1.125em", labelBold: true, labelMargin: "0 0.5 0 0",
  borderWidth: "0.125em", borderRadius: "0.5em",
  popupBorderWidth: "0.125em", popupBorderRadius: "0.75em", popupCellRadius: "0.25em",
  controlPadding: "0 0.75", dateColor: "", dateFontSize: "1em", fontWeight: "bold",
  dateWidth: "6em", dateMargin: "0 0.125", leftIconType: "calendar", leftIconColor: "",
  iconGap: "0.5em", separatorGap: "0.75em", popupFontSize: "1em", popupPadding: "0.25 0.5",
  popupHeaderFontSize: "1.25em", popupDateFontSize: "0.875em", popupDateGap: "0.5em", popupPresetGap: "0.25em"
});
picker.setAppearance({ popupFontSize: "1.3vh", popupMinFontSize: 12, popupMaxFontSize: 24 });
picker.setAppearance({ popupFontSize: 14 }); // 恢复随弹窗整体缩放的数字字号
picker.setAppearance({ controlFontSize: "" }); // 恢复原生字号
picker.isValidate();                           // 校验当前值是否合法（含必填与上下限）
picker.getErrorMsg();                          // 获取校验错误信息
```

## 7. 支持事件

| 事件名 | 说明 |
| --- | --- |
| `afterinit` | 控件初始化完成后触发 |
| `selecting` | 仅选中起点或终点、尚未完成完整区间选择时触发（不触发查询/联动） |
| `afteredit` | 完成完整区间选择、快捷项点击或有效输入确认后触发（驱动帆软原生联动） |
| `change` | 有效日期范围发生变化时触发 |
| `clear` | 点击清空或调用 `clear()` 后触发 |
| `open` / `close` | 日历弹窗打开 / 关闭时触发 |
| `stopedit` | 兼容帆软原生停止编辑事件 |

在 FineReport 10.0 的 FRM Body 中，选定日期后，如果联动需要先计算其他控件的值，插件会异步请求这些值，再刷新关联图表和报表块。连续改选时会忽略同一日期控件已过期的计算结果。`afteredit` 和 `stopedit` 触发时可读取新选中的日期，依赖控件和报表数据可能仍在更新。

## 8. 示例模板

`examples/` 目录下提供三个验收示例模板：
- `examples/日期范围查询示例.cpt`：CPT 参数面板查询、双参数传递与回显。
- `examples/日期范围参数示例.frm`：FRM 参数面板动态默认范围与自动查询。
- `examples/日期范围联动示例.frm`：无参数面板的 FRM Body 绝对画布双控件独立联动示例。

## 9. 已知说明与限制

- PC Web 端以 Chrome 75 为最低构建目标。旧版 Chromium 使用兼容样式，字号上下限由 JavaScript 计算。暂不支持 IE11 和移动端触屏布局。
- 仅日期选择模式严格按本地日历日期解析，不执行 UTC 时区转换。
- 弹窗挂载至 `document.body` 下的独立命名空间容器 `#fr-ant-daterange-portal`（样式前缀 `fr-ant`，无全局样式重置），避免在参数面板、Tab 块及缩放画布中被裁剪。
- 支持多分辨率自适应：输入框与标签各自的字号留空时沿用控件字号，控件字号留空时使用原生字号。均无有效值时按容器尺寸计算字号。控件通过 `ResizeObserver` 与 `doResize` 感知容器尺寸。em 边框和圆角随字号变化，旧版像素边框和圆角保留以 `32px` 高度为基准的自适应算法。弹窗以 `1920px` 视口（或 FRM 宿主缩放比）为基准在 `0.85× ~ 1.5×` 区间连续等比缩放弹窗布局和未带单位的数字字号，并支持窄屏自动切换顶部横向快捷栏、超窄屏纵向堆叠双月面板与视口边缘自动钳制防溢出。
- 建议安装到目标 FineReport 10.0 设计器与服务器后，使用 `examples/` 下模板按开发计划第十二节验收清单逐项实测确认。
