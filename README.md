# AntDateRangePicker — FineReport 10.0 日期范围选择控件插件

基于 **Vue 3 + Ant Design Vue 4.x (`RangePicker`) + Day.js** 封装的 FineReport 10.0 原生扩展控件插件，离线内置全部前端静态资源（无外部 CDN 依赖），支持 PC Web 端的 **CPT 参数面板**、**FRM 参数面板**、**FRM Body**、**Tab 块** 及 **绝对画布块**。

## 1. 已验证构建环境

| 项目 | 版本 / 信息 |
| --- | --- |
| 目标平台 | FineReport 10.0（基于本机 `/Applications/FineReport` 10.0 JAR 编译验证） |
| JDK | OpenJDK 1.8.0_452 (Zulu 8) |
| 前端技术栈 | Vue 3.5 + Ant Design Vue 4.2 + Day.js 1.11 (`zh-cn`，周一为每周第一天) + Vite 6 |
| 插件 ID | `com.fr.plugin.ant.daterangepicker` |
| 插件版本 | `1.0.0` |
| 浏览器目标 | Chrome 75 及以上、现代 Edge（不支持 IE） |

## 2. 安装步骤

1. 打开 FineReport 10.0 设计器，进入 **服务器 -> 插件管理 -> 从本地安装**。
2. 选择插件安装包 `dist/AntDateRangePicker-1.0.0.zip` 完成安装并重启设计器。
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
- `build/libs/fr-plugin-ant-date-range-picker-1.0.0.jar`
- `dist/AntDateRangePicker-1.0.0.zip`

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

右侧属性面板保留 FineReport 原生基础属性（控件名称 `widgetName`、标签名称 `labelName`、可用、可见、允许为空、错误信息及事件面板），并在高级属性区直接前置 **「选择模式」（`selectionMode`）**、**「标签位置」（`labelPosition`）** 与 **「预设样式」（`stylePreset`：默认样式 / 全风主题 / 全风高管 / 子公司样式 / 费用管理 / 用户自定义预设 / 自定义）** 下拉框（实时刷新画布并与弹窗双向同步），其下方为统一配置入口 **「日期范围配置」（`widgetConfig`）**。点击后打开 4 个分页的统一配置弹窗：

| 分页 | 配置项 | 默认值 |
| --- | --- | --- |
| **日期与基础** | 标签名称（与原生栏双向同步，填入后显示静态文本标签）、**标签位置**（标签内容非空时可选：控件外部 / 控件样式内部）、允许为空、允许清空、自适应容器尺寸、为空提示、起止提示文字、**选择模式**（双日期范围模式 / 单日期模式）、**显示类型**（日期型 / 时间型 / 日期+时间型）、**时间格式**（可下拉选择 `HH:mm:ss`/`HH:mm`/`HH`/`HH时mm分ss秒` 等并支持自定义编辑）、**日期格式**（可下拉选择 `YYYY-MM-DD`/`YYYY/MM/DD`/`YYYY.MM.DD`/`YYYYMMDD`/`YYYY年MM月DD日` 等并支持自定义编辑）、默认开始/单值与结束值（支持无/日期/文本或时间/帆软公式）、默认动态范围、最小/最大可选值、**可选日期范围**（支持帆软公式返回日期数组/数据集列如 `=ds1.select(date)`、`=ARRAY(...)`，或文本列表与区间如 `2026-01-01,2026-01-05~2026-01-07`） | 双日期范围 + 日期型（`YYYY-MM-DD`），标签位于控件外部，允许清空，自适应容器 |
| **参数与联动** | 参数返回模式（双参数 / 单参数）、开始/结束日期参数名、单参数分隔符、选完自动查询 | 双参数，`startDate` / `endDate`，分隔符 `,` |
| **快捷日期** | 启用快捷日期栏开关、12 项快捷范围多选（含全选 / 全不选） | 启用，全选 12 项 |
| **样式设置** | 合并**控件外观**与**弹窗样式**于同一分页，顶部置顶「预设样式」管理栏（下拉切换内置主题：默认 / 全风 / 全风高管 / 子公司 / 费用管理，或用户自建预设；支持**保存为预设...**、覆盖更新、**删除预设**与恢复默认，持久化存储于本地 `~/.finereport/ant-daterangepicker-presets.json` 并在右侧属性面板同步复用）；下方可一键切换编辑「控件外观」（边框/背景/日期与标签文字色/字重/左右图标/分隔符，含默认·悬浮·聚焦实时预览）与「弹窗样式」（弹窗容器/头部与文字/选中与高亮态/快捷栏，含深色大屏·科技蓝调快捷配色与实时弹窗预览） | Ant Design 默认样式（`1px solid #D9D9D9`、`#FFFFFF`、`#1677FF` 主题蓝、日历图标、`→`） |

### 设置自适应字号

打开 **日期范围配置 → 样式设置**，可以分别设置两处字号。

- **控件外观 → 背景与文字 → 控件字号** 控制输入文字、占位文字和标签。日历图标和下拉箭头的宽高与控件实际字号相同，随字号同步缩放。留空时沿用原生「字体大小」，新建控件默认 14px。
- **弹窗样式 → 头部与文字 → 弹窗字号** 控制日历、时间、快捷日期及底部操作文字。原有的 11 至 18 的整数仍随弹窗整体缩放。填写带单位的值时，插件会抵消弹窗缩放对字号的影响。

| 两处均可填写 | 效果 | 1920 × 1080 视口 |
| --- | --- | --- |
| `16px` | 固定字号，不受上下限影响 | 16px |
| `0.75vw` | 视口宽度的 0.75% | 14.4px |
| `1.3vh` | 视口高度的 1.3% | 14.04px |

两处的「vw / vh 字号范围」分别设置，默认均为 12 至 24px。浏览器在窗口变化时重新计算字号。嵌入 iframe 时以报表所在框架的视口为准。设计器按 1920 × 1080 预览并取整。切换样式预设会同时切换字号设置，需要复用时可保存为自定义预设。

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
- 支持多分辨率自适应：输入框与标签优先使用「控件字号」，留空时使用原生字号。两者均无有效值时才按容器尺寸计算字号。控件通过 `ResizeObserver` 与 `doResize` 按实际容器宽高自动缩放内边距、圆角与边框宽度（以 `32px` 高度为基准，覆盖低分紧凑屏至 4K 大屏）；弹窗以 `1920px` 视口（或 FRM 宿主缩放比）为基准在 `0.85× ~ 1.5×` 区间连续等比缩放弹窗布局和未带单位的数字字号，并支持窄屏自动切换顶部横向快捷栏、超窄屏纵向堆叠双月面板与视口边缘自动钳制防溢出。
- 建议安装到目标 FineReport 10.0 设计器与服务器后，使用 `examples/` 下模板按开发计划第十二节验收清单逐项实测确认。
