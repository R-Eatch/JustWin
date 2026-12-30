# What If I Just Win? · NeoForge

Minecraft Java 1.21.1 · NeoForge 21.1.248 · Java 21 · JustWin 1.0.0

本目录是独立的 NeoForge 工程，保留了 2026-12-29 23:06 更新的 JustWin 演出、工头动作、五矿高炉、成就同步、巨型龙床与护送入泉。上级目录仍是 Fabric 工程。后续更新其中一个版本时需要同步另一端的玩法代码。

## 安装

1. 选择 Minecraft 1.21.1 的 NeoForge 实例，使用 21.1.248 或更新的 21.1.x。
2. 将 `justwin-1.0.0-neoforge-1.21.1.jar` 放进 `mods`，只保留一个 JustWin 版本。无需 Fabric API。
3. 建议用开启结构生成的新存档。在主世界聊天栏输入带斜杠的命令。单人世界主人无需开启作弊。

| 命令 | 功能 |
| --- | --- |
| `/justwin` | 完整演出 |
| `/justwin short` | 600 个游戏刻的精华版，20 TPS 下约 30 秒 |
| `/justwin short vertical` | 精华版加居中 9:16 遮幅，供录屏后裁剪 |
| `/justwin stop` | 由主演、OP 或服务器控制台中止演出 |

F5 切换视角，F1 隐藏界面。中文和英语随游戏语言切换。普通聊天里的 `justwin` 不会触发演出。短版的计时不包括等待末地加载及原版片尾。

服务端需安装此模组，观看专属演出的玩家也需安装。每个服务器同时仅运行一场。**末地水晶和床会真实爆炸，进度和物品会写入存档。** 中止演出不会撤销已经结算的内容。

## 打包

在本目录运行 `./gradlew assemble`。本机离线缓存对应以下 PowerShell 命令。

```powershell
$env:GRADLE_USER_HOME = "$PWD\.offline"
.\gradlew.bat --offline build
```

可安装文件在 `build/libs/justwin-1.0.0-neoforge-1.21.1.jar`。带 `-sources` 后缀的文件仅供查看源码。

`build` 同时运行 `workshopChecks`，检查物料结算、传送门、时序和中英文文本。实机测试另见 [NeoForge 客户端回归说明](../qa/neo/README.md)。

## English

Use Minecraft 1.21.1 with Java 21 and NeoForge 21.1.248. Install the NeoForge JAR in your instance's `mods` folder. Start in a fresh Overworld and type `/justwin`, `/justwin short` or `/justwin short vertical`. The two short cuts last approximately 30 seconds at 20 TPS. Press F5 to change cameras or F1 to hide the HUD. Use `/justwin stop` to stop. Bed and crystal explosions can damage the End. Stopping the show does not roll back world changes.

## 开源协议 / License

本项目采用 [MIT License](../LICENSE) 开源协议。

This project is licensed under the [MIT License](../LICENSE).
