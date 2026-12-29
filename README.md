# ShiftMate · 学生兼职匹配

**郭兆轩**　·　Android 团队项目 · 组长 / 产品设计

一份时薪更高的兼职，可能正好撞上必修课。我把最低时薪、时间冲突和申请状态放在同一条筛选路径上。

[Android 源码](android/) · [搜索页 XML](android/app/src/main/res/layout/activity_search.xml) · [课表测试](android/app/src/test/java/com/example/shiftmate/ShiftAvailabilityTest.java)

## 我负责的部分

我负责 Figma 界面设计，参与 Android XML 布局，并担任小组组长。搜索页将关键词、地区、最低时薪和课表条件放在同一流程中。项目后期，我协调界面整合、协助检查交互与功能衔接，组织最终复测并整理提交材料。

## 团队分工

依据 A2 报告第 67 页的同伴评价。百分比为该次作业的贡献分配，不代表代码行数。源码是三人共同交付的版本。

成员 | 分工 | A2 占比
---|---|---:
成员 1 | Android Studio 工程搭建与页面导航结构 | 35%
郭兆轩 · 组长 | Figma、部分 XML 布局、界面整合、复测协调与提交 | 30%
成员 3 | SQLite 数据库、岗位搜索与筛选、定位集成、测试与竞品分析 | 35%

团队报告包含 11 项用例。例如，TC06 记录了定位异常后的模拟位置复测，TC11 检查了再次打开已申请岗位时按钮是否禁用。下面的本地测试仅覆盖其中一部分相关逻辑。

## 运行 Android 工程

进入 android 目录，使用 JDK 21、Gradle 9.6.0 和 Android SDK 37。设置 ANDROID_HOME 后运行以下命令，或通过 Android Studio 导入该目录。仓库仅包含文本源码，未打包 Gradle Wrapper 二进制文件。

```sh
cd android
gradle :app:assembleDebug :app:testDebugUnitTest
```

公开版保留 Java、资源 XML、测试和构建配置。低版本启动图标改用工程内矢量资源。设备定位为可选功能，演示可直接按地区筛选。未上传定位记录、签名文件、APK、测试截图或原始报告。

**复测结果**　调试版构建成功。两项 ShiftAvailability 课表测试和一项模板测试通过。未运行设备测试，未重新验证 GPS。SearchActivity 编译时有过时 API 提示。

## 离线演示 · 模拟数据

周二班次 | 时薪 | 与 10–12 时课程的关系 | 交互结果
---|---:|---|---
图书馆 08–10 | RM 12 | 上课前结束 | 可申请
活动接待 11–14 | RM 20 | 重叠一小时 | 提示冲突
咖啡店 12–16 | RM 16 | 下课时开始 | 可申请

## 体验流程

[下载交互演示](https://github.com/Gxxzz101/shiftmate/raw/refs/heads/main/index.html) · [查看演示源码](index.html)

用浏览器打开下载的 HTML，无需安装依赖。取消“避开上课时间”，查看冲突提示。模拟申请后重置条件，确认同一岗位不能重复申请。

根目录 index.html 是另做的轻量交互演示，原项目源码位于上方链接的子目录。
