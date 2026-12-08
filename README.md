# RustedAI 第一版

RustedAI 是面向《Rusted Warfare》的 Android 辅助控制器原型。

## 当前第一版包含
- Android 应用入口。
- 一个可悬浮在其他应用上层的启动/停止控制按钮。
- 前台服务维持悬浮控制器。
- Java 策略核心：陆军工厂开局、升 T2、等离子坦克生产、空中威胁优先防空。
- 单元测试与 GitHub Actions APK 构建流程。

## 明确尚未实现
- 尚未读取游戏画面、识别地图/单位/建筑/资源。
- 尚未接入 Android 无障碍点击或任何自动触控执行。
- 悬浮按钮开关目前只控制悬浮控制器状态，不代表游戏 AI 已经开始操作。
- 尚未完成《Rusted Warfare》实战测试。

因此，本版是可安装的悬浮控制器 + 策略核心集成原型，不是能独立进行游戏对战的完整 AI。

## 构建
仓库内的 GitHub Actions 工作流会执行：
`gradle --no-daemon testDebugUnitTest assembleDebug`

成功后生成：
`app/build/outputs/apk/debug/app-debug.apk`

## 玩家策略约束
- 默认优先：陆军工厂 → T2 → 等离子坦克。
- 等离子坦克不能攻击飞机，观察到空中威胁时必须安排防空。
- 默认降低自行火炮、实验单位、直升机、重型悬浮坦克的生产优先级；明确的紧急反制需求可例外。
- 不修改游戏资金、生命值、伤害、射程、速度、护甲或建造速度。
