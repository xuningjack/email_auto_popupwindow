# 邮箱自动补全

输入邮箱时，一旦出现 `@`，就按用户名补全常见邮箱后缀。点选一行写入完整地址，再输入域名片段会继续缩小候选。

原工程是 2014 年的 Eclipse / Java 项目，`minSdk 11`、`targetSdk 19`，用 `PopupWindow` + `ListView` 弹出列表。现已改为 Kotlin 与 Jetpack Compose，并按 2026 年的设备分布重新划定兼容范围。

## 兼容范围

数据来自 2026 年 10 月 Google Play 七天活跃设备（Android Studio 分布）和 2026 年 8 月 31 日起的 Play 目标版本要求。

| 版本 | API | 活跃设备占比 | 本项目 |
| --- | --- | --- | --- |
| Android 17 | 37 | 约 1% | 已在 API 37 模拟器上跑通 |
| Android 16 | 36 | 25.4% | `targetSdk 36` |
| Android 15 | 35 | 14.7% | 边到边与手势导航 |
| Android 14 | 34 | 15.3% | 同上 |
| Android 13 | 33 | 11.8% | 应用内语言 |
| Android 12 / 12L | 31–32 | 9.6% | Material You 动态取色 |
| Android 11 | 30 | 10.5% | WindowInsets |
| Android 10 | 29 | 5.7% | 同上 |
| Android 9 | 28 | 3.1% | 同上 |
| Android 8.1 / 8.0 | 27 / 26 | 2.0% | `minSdk 26` |
| Android 7 及更早 | ≤25 | 约 0.9% | 不再覆盖 |

`minSdk 26` 覆盖约 99% 的活跃设备，也是自适应图标和自动填充邮箱的起点。Android 7 及更早已经不是主流机型。

`targetSdk 36` 满足 2026 年 8 月 31 日起「新应用和更新必须面向 Android 16（API 36）或更高」的要求。`compileSdk` 用 37.2，因为 2026 年 12 月的 Compose BOM 在编译期要求这个版本。目标版本保持 36，应用在 Android 17 上按已验证的行为运行，不额外打开 17 的新运行时开关。

原生设备上还处理了这些差异：

- API 35 起强制边到边。界面使用系统栏和输入法的 `WindowInsets`，列表在键盘上方滚动，而不是被键盘盖住后无法滑动。
- 刘海和手势导航条走安全区，不锁死竖屏，折叠屏和分屏可以调整窗口大小。
- Android 12 及以上跟随系统动态取色，更早版本使用固定的浅色 / 深色配色。
- 默认中文，英文设备读取 `values-en`。API 33 起可在系统设置里切换应用语言。
- 输入框声明邮箱自动填充，点击区域至少 48dp。
- 依赖里的 native 库按 16 KB 页面对齐打包，`zipalign -P 16` 已通过。

`PopupWindow.showAsDropDown` 没有沿用。它在 API 24–25 会忽略 gravity，在刘海屏和 API 35 的边到边窗口里坐标也会偏。候选列表现在画在输入框下面的同一棵 Compose 树里，宽度跟输入框一致。

## 架构

单模块就够。补全规则是纯函数，没有网络和数据库，不必再拆 Gradle 模块。依赖方向是界面指向领域，领域不引用 Android。

```mermaid
flowchart TB
    subgraph entry [入口]
        MainActivity["MainActivity\n边到边 + Compose"]
    end
    subgraph ui [界面]
        Route["EmailAutocompleteRoute"]
        ViewModel["EmailAutocompleteViewModel\nSavedStateHandle"]
        Screen["EmailAutocompleteScreen"]
    end
    subgraph domain [领域]
        Suggest["suggestEmails"]
        Suffixes["EmailSuffixes"]
    end
    MainActivity --> Route
    Route --> ViewModel
    Route --> Screen
    ViewModel --> Screen
    Screen --> Suggest
    Suggest --> Suffixes
```

| 层 | 代码 | 职责 |
| --- | --- | --- |
| 入口 | `MainActivity` | `enableEdgeToEdge()`，套上主题 |
| 界面 | `ui` | 输入、清空、候选列表；查询字符串放在 `SavedStateHandle`，旋转和进程回收后还在 |
| 领域 | `domain` | 13 个原始后缀，以及「出现 `@` 之后生成候选」的规则 |
| 主题 | `ui/theme` | Material 3。API 31 及以上用动态颜色 |

匹配规则和原来的列表一致，并修掉了旧实现里「弹层已经显示后就不再刷新」的问题：

- `@` 之前不给候选。
- 用户名是第一个 `@` 之前的内容，大小写原样保留。
- 候选是「用户名 + 后缀」。后缀比较忽略大小写，所以首字母被键盘大写时仍然能对上 `gmail.com`。
- 当前文本已经等于某一条完整地址时，列表收起。
- 继续输入域名会按包含关系过滤，例如 `jack@g` 只剩 `jack@gmail.com`，`jack@1` 会留下 `163`、`126`、`139` 和 `189`。

后缀顺序保持原样：`sina.com`、`163.com`、`qq.com`、`126.com`、`vip.sina.com`、`sina.cn`、`hotmail.com`、`gmail.com`、`sohu.com`、`139.com`、`wo.com.cn`、`189.cn`、`21cn.com`。

## 界面

Android 17（API 37）模拟器上的运行截图。状态栏、手势条和输入法都留出了安全区。

| 空输入 | 输入 `jack@` 后展开全部后缀，列表可在键盘上方滚动 | 继续输入 `g`，只保留 Gmail | 点选一行后写入完整地址，列表关闭，右侧可清空 |
| :---: | :---: | :---: | :---: |
| <img src="image/idle.png" alt="空输入" width="180"> | <img src="image/suggestions.png" alt="输入 jack@ 后的候选" width="180"> | <img src="image/filtered.png" alt="过滤到 gmail" width="180"> | <img src="image/selected.png" alt="选中 jack@qq.com" width="180"> |

原来的红色输入框和 `PopupWindow` 效果：

![原来的红色输入框和 PopupWindow](image/0.jpg)

## 构建和运行

需要 JDK 21 和 Android SDK Platform 37.2。

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

调试包在 `app/build/outputs/apk/debug/app-debug.apk`。

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.emailpopup/.MainActivity
```

`gradle.properties` 里把 Maven 请求设成直连。这台机器的系统代理指向已经关闭的 `127.0.0.1`，Gradle 会跟着走并连接失败。如果构建环境必须走代理，删掉其中的 `systemProp.http.*` 和 `systemProp.https.*`。

单元测试覆盖后缀表、`@` 前后的开关、域名过滤和完整地址收起列表：

```bash
./gradlew :app:testDebugUnitTest
```
