# RustedAI Core 0.2 — strategy engine prototype

这是可运行、可测试的**策略核心原型**，不是完整 Android APK，也不是已经能在《铁锈战争》里自动操作的成品。

## 本版实际完成
- 从用户提供的 Rusted Warfare 1.15 APK 中提取单位目录，生成 `unit_catalog.json`。
- 编写独立 Java 战术决策核心 `StrategyEngine`。
- 开局顺序：陆军工厂 → T2 → 等离子坦克。
- 侦测到空中威胁时，优先要求防空应对。
- 默认避开自行火炮、实验单位、直升机、重型悬浮坦克等低优先级类别；明确标记的紧急反制单位可例外。
- 只有观察器确认某个动作当前确实存在时，策略核心才会输出该动作意图。
- 附带无第三方依赖的 Java 测试。

## 尚未完成
- APK 的 DEX 尚未完整反编译；已定位到 AI 控制候选类 `com.corrodinggames.rts.game.a.a` 和单位混编选择相关类 `com.corrodinggames.rts.game.a.q`，但未还原最高难度 AI 的全部逻辑。
- 尚无战场视觉识别、屏幕捕获、地图坐标标定、单位/建筑识别。
- 尚无 Android 无障碍/触控执行器，也没有真实游戏内闭环测试。
- 当前交付的是 Java 策略核心源码，不是 APK。

## 运行核心测试
需要 JDK（含 `javac`、`java`）：

```bash
mkdir -p out
javac -d out core/src/main/java/com/rustedai/core/StrategyEngine.java core/src/test/java/com/rustedai/core/StrategyEngineTest.java
java -cp out com.rustedai.core.StrategyEngineTest
```

预期输出：`PASS: 5 strategy assertions`

## 下一阶段
1. 继续定位并反编译原版 AI 的真正决策类，比较最高难度与普通难度。
2. 把 `Snapshot` 接到可靠的战场观察器。
3. 实现只点击已识别、已校验的游戏按钮的执行器，并加入急停。
4. 在单机自定义房间验证观察—决策—执行闭环，再考虑联机真人对战。
