# 验证记录

## 环境

- Minecraft 1.21.1
- NeoForge 21.1.248
- Applied Energistics 2 19.2.17
- GuideME 21.1.17
- Just Enough Items 19.51.0.418
- JDK 21.0.12.1（编译目标 `--release 21`，class major 65）

## 端到端冒烟测试

测试使用开发客户端 + 本地专用服务器的真实 NeoForge 环境；客户端通过 `--quickPlayMultiplayer 127.0.0.1:25575`
连接服务器，在游戏客户端内发送真实聊天包并查询 JEI 运行时的配方。测试用的临时启动钩子在最终发布 jar 中已移除，
不包含在产物内。

测试步骤与实际结果：

1. 新世界首次进入，奖励计数基线 `rewards=0`，生命 `health=20.0`。
2. 发送完整聊天消息 `我是萝莉控`。3 tick 后读取客户端已同步的状态：
   - `rewards=1`（恰好新增 1 颗自定义名称为「翔」的可可豆）
   - `health=1.0`，`lost=19.0`
   - 最近伤害来源 `xiang:retribution_lightning`，消息 ID `magic`
3. 随后发送 `我不是萝莉控`（只在句子里包含触发词，不是完整消息）：
   - 奖励仍为 `rewards=1`
   - 没有受到额外伤害（期间只有自然回血，`health=3.0`）
4. 查询 JEI：`createRecipeLookup(xiang:creative_me_cell_acquisition)` 返回 1 条；以 AE2 创造ME元件为输出焦点
   查询返回 1 条；通过 JEI 运行时打开该页面并截取游戏内实际渲染结果，即 [`jei-preview-full.png`](jei-preview-full.png)
   与裁切后的 [`jei-preview.png`](jei-preview.png)。
5. 客户端日志出现 `SMOKE PASSED; stopping client`，游戏正常退出（Gradle `runClient` 退出码 0）。

关键日志摘录（UTF-8）：

```text
[XIANG-SMOKE] before: rewards=0, health=20.0
[XIANG-SMOKE] after trigger: rewards=1, health=1.0, lost=19.0
[XIANG-SMOKE] damage source=xiang:retribution_lightning, msg=magic
[XIANG-SMOKE] after non-trigger: rewards=1, health=3.0
[XIANG-SMOKE] recipes for cell = 1
[XIANG-SMOKE] screenshot: Saved screenshot as 2026-12-17_22.06.36.png
[XIANG-SMOKE] SMOKE PASSED; stopping client
BUILD SUCCESSFUL
```

服务端没有与数据包/伤害类型/标签相关的报错。该次运行中服务端日志记录了 Dev 加入、发送
`我是萝莉控` 与 `我不是萝莉控`，以及随后客户端正常断开。

## 最终产物检查

最终发布前执行 `clean build`，对 `build/libs/xiang-1.0.0.jar` 做了以下静态检查：

- zip 完整性测试通过，所有 `.json` 资源均可解析。
- `XiangMod.class` 的 class major 为 65（Java 21）。
- jar 包含聊天处理、闪电伤害逻辑、JEI 插件、中英文语言文件、自定义伤害类型与 8 个 `bypasses_*` 标签文件。
- jar **不包含**测试钩子类，且未打包 JEI / AE2 / GuideME 的类或依赖。
- 最终文件：`xiang-1.0.0.jar`，14,173 字节，SHA-256 `98660d25afc3e59918015355b10b28963f1f3bc9fcd9652522dc2842b218db90`。
