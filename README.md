# 翔 (Xiang)

Minecraft **1.21.1 / NeoForge** 的整活 JEI 模组。  
在 JEI 中查看 AE2「创造ME元件」的获取方式时，会看到参考图里的页面；照着页面在聊天框发送
`我是萝莉控` 后，背包里得到的不是创造ME元件，而是一颗命名为 **「翔」的可可豆**，同时原地劈下一道
**19 点、无法被防御机制减免的魔法闪电**。

![JEI 页面预览](docs/jei-preview.png)

## 实际效果

### JEI 页面

- 目标物品：`ae2:creative_storage_cell`，即 AE2 19.x 的「创造ME元件」（Creative ME Storage Cell）。
- 在 JEI 搜索该物品并按 **R**（查看配方 / 获取方式），会看到本模组注册的自定义页面。
- 页面按参考图 1:1 比例绘制：320×126 的浅灰蓝面板、两行居中文字、右下角的大号物品槽与创造ME元件图标。
- 中文页面文字：
  - `聊天框里发 我是萝莉控`
  - `自动获取创造ME元件`
- 这个页面只是 JEI 展示；**并不会真的发放创造ME元件**。真正的获得物见下一节。
- 在英文语言下也有对应的英文文案，但触发词仍然必须是中文 `我是萝莉控`。

### 聊天触发

在普通玩家聊天栏发送**完整消息** `我是萝莉控`（首尾空白会被忽略，不能只是其他句子的一部分）会立即：

1. 发放 1 颗 `minecraft:cocoa_beans`，通过 `DataComponents.CUSTOM_NAME` 命名为「翔」。背包满时掉落在玩家脚下，不会静默消失。
2. 在玩家当前位置生成一道原版 `LightningBolt`，保留闪电的渲染、音效和天空闪光。
3. 对发送者造成 **19 点**（9.5 颗心）自定义魔法伤害，伤害类型为 `xiang:retribution_lightning`。

闪电实体被设为 `visualOnly`，所以不会叠加原版闪电本身的 5 点伤害和点燃效果；玩家实际受到的伤害只有上面这一笔
固定的 19 点。该伤害类型的 `scaling` 为 `never`，不随游戏难度改变。

`xiang:retribution_lightning` 使用 `magic` 的死亡消息，并同时加入了原版的所有伤害穿透标签：

| 标签 | 效果 |
| --- | --- |
| `bypasses_armor` / `bypasses_wolf_armor` | 无视护甲、狼铠 |
| `bypasses_shield` | 盾牌无法格挡 |
| `bypasses_enchantments` | 保护类附魔不减免 |
| `bypasses_effects` / `bypasses_resistance` | 抗性提升等效果不减免 |
| `bypasses_cooldown` | 无视受击后的无敌帧，连续发送也会每次结算 |
| `bypasses_invulnerability` | 创造模式无敌、出生保护与不死图腾都不能挡住 |

> 满血（20 点）玩家会剩 1 点生命；低于 20 点生命时可能被直接击杀。每条符合条件的聊天消息都会再次触发一次，
> 请只在允许整活的存档或服务器里使用。

## 环境要求

| 组件 | 要求 | 开发 / 验证版本 |
| --- | --- | --- |
| Minecraft | 1.21.1 | 1.21.1 |
| NeoForge | 21.1.238 或更高 | 21.1.248 |
| Applied Energistics 2 | 19.0.0 或更高 | 19.2.17 |
| Just Enough Items | 19.0.0–19.x（仅客户端需要） | 19.51.0.418 |
| GuideME | AE2 19.x 自带的前置要求 | 21.1.17 |

本模组的构建产物**不包含**以上依赖；AE2、GuideME 和 JEI 需要按各自正常方式安装在游戏的 `mods` 目录中。
AE2 是双端必需的前置；在专用服务器上可以没有 JEI，但客户端需要 JEI 才能看到页面。

## 安装

1. 安装 Minecraft 1.21.1 与 NeoForge 21.1.238+。
2. 安装 Applied Energistics 2 19.x 及其依赖 GuideME。
3. 客户端安装 JEI 19.x。
4. 将 [`xiang-1.0.0.jar`](artifacts/xiang-1.0.0.jar) 放入对应游戏实例的 `mods` 目录。
5. 启动游戏，在 JEI 搜索「创造ME元件」并按 R 即可查看页面。

## 构建

需要 JDK 21。项目使用 Gradle Wrapper + ModDevGradle 2.0.147。

```powershell
./gradlew.bat build
```

Linux / macOS 使用 `./gradlew build`。产物位于 `build/libs/xiang-1.0.0.jar`。

`libs/` 中随项目提供了一份 JEI 用于编译、以及 AE2 / GuideME / JEI 用于 `runClient` 的本地 jar；
它们只用于构建与开发运行，不会被打进模组 jar。详见 [`libs/README.md`](libs/README.md)。
在本机的离线缓存齐全时，可以加上 `--offline` 构建。

开发运行：

```powershell
./gradlew.bat runClient
```

## 代码结构

- `src/main/java/com/dfzhb/xiang/XiangMod.java`：模组入口。
- `src/main/java/com/dfzhb/xiang/ChatRewardHandler.java`：`ServerChatEvent` 监听、匹配触发词、发放「翔」可可豆并调用闪电惩罚。
- `src/main/java/com/dfzhb/xiang/RetributionLightning.java`：生成视觉闪电实体，并施加 19 点 `xiang:retribution_lightning` 伤害。
- `src/main/java/com/dfzhb/xiang/client/XiangJeiPlugin.java`：JEI 插件入口，注册分类与假配方。
- `src/main/java/com/dfzhb/xiang/client/CreativeMeCellRecipeCategory.java`：按参考图绘制 320×126 的 JEI 页面。
- `src/main/java/com/dfzhb/xiang/client/CreativeMeCellRecipe.java`：JEI 页面使用的轻量配方对象，并通过物品注册表查找 AE2 创造ME元件。
- `src/main/resources/data/xiang/damage_type/retribution_lightning.json` 与 `data/minecraft/tags/damage_type/*.json`：自定义伤害类型及穿透标签。
- `src/main/resources/assets/xiang/lang/`：中英文 JEI 文案。

## 验证

已在开发客户端 + 本地专用服务器上用真实的 JEI 19.51.0.418、AE2 19.2.17、NeoForge 21.1.248 进行端到端验证：
聊天触发后奖励恰为 1 颗「翔」可可豆，生命从 20.0 降到 1.0（恰好损失 19.0），伤害来源为
`xiang:retribution_lightning`；非触发消息不生效；JEI 的配方查询能定位到创造ME元件并打开本模组页面。
详细记录见 [`docs/verification.md`](docs/verification.md)。

## 许可

[MIT](LICENSE)
