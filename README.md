# AE2 NEI Chain 1.2.1 · GTNH 2.9.3

本项目是基于 djp440 的 [rt-game-440/AE2-NEI-Chain](https://github.com/rt-game-440/AE2-NEI-Chain) [v1.1.2](https://github.com/rt-game-440/AE2-NEI-Chain/tree/v1.1.2) 的独立 fork，保留原 MIT 许可证。沿用 modid `ae2neichain`，请在客户端和服务端替换旧版，避免同时安装。

GTNH 2.7+ 的 NEI 书签「合成链自动合成」原本只支持工作台类 GUI。本附属 mod 让 **AE2 ME 合成终端** 和 **无线合成终端（WCT）** 也能使用：

- 材料从 **ME 网络**（其次是背包）提取；背包里的合成工具（如 GT 的锤子、锉刀）用完还回背包；
- **中间产物存回 ME 网络**，下一步直接取用；**最终产物**（书签里要的物品）**放进背包**，背包满了再存 ME；
- 合成链结束后在**聊天栏输出汇总**：每种产物合成了多少、去了哪里，失败的步骤标红并写明原因（材料不足、没有权限等）；
- 合成链计算、合成树、可合成面板、配方缺料提示（NEI 2.8.178 起还有「按可合成排序」）会把 ME 库存算作「已有物品」。

## 使用教程

第一次建议用 **原木 → 木板 → 木棍** 试一遍。它只用工作台配方，无需编码样板或合成 CPU。多人游戏需要客户端和服务端都安装本模组。下文以 GTNH 2.9.3 的 NEI 2.8.178 为例，快捷键以游戏内绑定为准。

### 1. 收藏两条配方

把原木放进 ME 网络，打开带 **3×3 合成格** 的 ME 合成终端。看不到 NEI 面板时按 `O`。下面两张实机截图中，**青色箭头帮你选对配方，黄色箭头指向按 `Shift + A` 时鼠标要停的位置**。

**先收藏木棍配方。** 搜索木棍，把鼠标移到搜索结果中的木棍上按 `R`。找到两块木板上下排列的工作台配方（图中最下面一条）。把鼠标移到**同一行右侧产物格里的木棍**上，按 `Shift + A`。NEI 会轮换显示可替代的木板，颜色可能与图中不同。

![木棍配方实机截图。青色箭头标出上下排列的两块木板，黄色箭头指向右侧产物格中的两根木棍。](docs/nei-bookmark-stick.png)

**再收藏木板配方。** 搜索橡木木板并按 `R`，找到 1 根橡木原木合成 2 块木板的工作台配方（图中第二条）。鼠标停在**右侧产物格里的木板**上，再按一次 `Shift + A`。回到终端后，检查左侧书签栏里是否有木棍和木板两条配方。

![木板配方实机截图。左上角显示已收藏的木棍配方，中间的青色箭头指向橡木原木，黄色箭头指向要收藏的木板产物。](docs/nei-bookmark-planks.png)

> 找不到对应配方时，按材料和产物核对，页码可能因排序而变化。按 `R` 时指向搜索结果，按 `Shift + A` 时指向配方内的产物。图中木棍目标已调至 16 根，数量调整方法见第 3 步。

### 2. 在书签栏分组，开启合成链

打开 ME 合成终端，看屏幕**左上角**。木棍和木板图标左边有一条很窄的竖线，分组和开启合成链都在这里操作。

![GTNH 2.9.3 的 ME 合成终端实机截图。黄色箭头指向左上角两行书签左边的竖线。](docs/nei-terminal.png)

下图是同一界面的局部截图。箭头和文字是操作标注，灰色和绿色是 NEI 分组条在这套界面中的实际颜色。

| ① 左键拖动建组 | ② 右键单击开启 | ③ 确认合成链已开启 |
|---|---|---|
| ![沿木棍和木板左侧的窄条向下拖动](docs/nei-drag.png) | ![右键单击连接两行的灰色括号](docs/nei-toggle.png) | ![绿色括号表示已开启，木板用量变为 16，原木用量变为 8](docs/nei-active.png) |

1. **建组。** 松开 `Shift`，在木棍行左侧按住鼠标左键，沿竖线拖到木板行再松开。看到灰色括号连起两行，就分好组了。如果拖起来的是物品图标，把鼠标再往左移一点。
2. **开启。** 在灰色括号上**单击一次右键**。不要按住右键拖动，那会把划过的行移出分组。如果括号已经是绿色，跳过这一步，再点一次会关闭合成链。
3. **确认。** 开启后 NEI 会按目标数量重算材料。图中已将木棍设为 16 根，第二行随之从单次配方的 2 块木板、1 根原木变为 **16 块木板、8 根原木**。

#### 按 `T` 查看合成树

回到合成终端，把鼠标停在**连接两条配方的绿色分组条**上，按 `T`。这一步只查看材料需求，不会开始合成。

![ME 合成终端实机截图。青色箭头指向左上角的绿色分组条，鼠标停在这里按 T。](docs/nei-tree-key.png)

合成树从上往下读。目标是 **16 根木棍**，往下依次是需要制作的 **16 块木板**和需要准备的 **8 根原木**。如果树只显示到木板，先检查木板配方是否也已收藏并划入同一组。

![NEI 合成树实机截图。箭头依次标出顶层的 16 根木棍、中间的 16 块木板和底层的 8 根原木。](docs/nei-crafting-tree.png)

### 3. 设置数量并执行

退出配方或合成树界面，回到合成终端。先把鼠标放在书签里的**木棍图标**上，按住 `Ctrl` 滚动滚轮，把目标调到 16 根。再把鼠标移回**分组条**，选择一种方式启动。

| 快捷键 | 什么时候用 |
|---|---|
| `Shift + C` | 按书签目标完整制作一批。 |
| `Ctrl + Shift + C` | 计入已有库存，只补缺少的量。例如目标 16 根木棍，已有 10 根时只需补 6 根。 |

保持终端开启，等聊天栏显示汇总。如果起初只有 64 根原木，按上述配方制作 16 根木棍后应剩 **56 根原木**，背包收到 **16 根木棍**。中间产物优先回存 ME，背包满时成品也会存入 ME。

### 4. 换用无线合成终端（WCT）

给无线合成终端充电，在目标网络的安全终端完成绑定，确认有存取权限并处于无线覆盖范围内。手持终端右键打开，或使用已绑定的 WCT 打开快捷键。找到之前建好的书签组，无需重新收藏。

![GTNH 2.9.3 无线合成终端实机截图，左上角的绿条旁标出启动合成链的快捷键](docs/wct-terminal.png)

**调数量时指向成品，启动时指向绿条。** 下图用同一组配方把目标从 8 根木棍调到 16 根。箭头和文字是操作标注。

| ① 指向木棍图标，按住 `Ctrl` 滚动滚轮 | ② 移到左边的绿色分组条，按 `Shift + C` |
|---|---|
| ![黄色箭头指向第一行的木棍成品图标，当前目标为 8 根](docs/wct-quantity.png) | ![青色箭头指向绿色分组条，当前目标为 16 根，按 Shift 加 C 启动](docs/wct-start.png) |

1. **调整数量。** 看木棍图标右下角的数字。这个配方每次产出 2 根，图标左上角的 `×4` 表示做 4 次，共 8 根。向上滚动到 `×8`，目标就变成 16 根，所需原木也从 4 根变为 8 根。
2. **启动合成链。** 松开 `Ctrl`，把鼠标移到绿色分组条上，按 `Shift + C` 制作完整一批。如果只想补足库存，改按 `Ctrl + Shift + C`。分组条还是灰色时，先右键单击分组条使它变绿。
3. **查看结果。** 保持无线终端打开，等聊天栏显示完成汇总。本例从 ME 取用 8 根原木，网络里剩 56 根，背包收到 16 根木棍。

<details>
<summary>查看无线合成完成后的实机截图（ME 库存和背包）</summary>

![无线终端合成结果，绿色箭头指向 ME 里的 56 根原木，黄色箭头指向背包里的 16 根木棍](docs/wct-result.png)

</details>

### 5. 用 GT 工具把铁锭做成铁板和铁螺丝

这一组有两个目标，**4 块铁板和 8 颗铁螺丝**。铁板用锤子直接敲，螺丝要先做铁杆，再锯成铁螺栓，最后用锉刀加工。两条路线共用铁锭，做螺丝不用先做铁板。

#### 收藏四条工作台配方

在 NEI 搜索铁板（本例的物品名显示为 `Iron板` 和 `Iron螺丝`），鼠标指向搜索结果按 `R`，找到图中带工具的**工作台合成**。把鼠标移到黄色箭头所指的**右侧产物格**，按 `Shift + A` 收藏整条配方。再搜索铁螺丝，按同样的方法收藏。

| ① 铁板 | ② 铁螺丝 |
|---|---|
| ![铁板工作台配方，箭头标出锤子和收藏铁板的位置](docs/gt-plate.png) | ![铁螺丝工作台配方，箭头标出锉刀和收藏螺丝的位置](docs/gt-screw.png) |

接着从螺丝配方往回找。指向**左侧材料格**里的铁螺栓按 `R`，打开带锯子的配方，指向**右侧产物**按 `Shift + A`。再指向左侧铁杆按 `R`，收藏用锉刀加工铁锭的配方。

| ③ 铁螺栓 | ④ 铁杆 |
|---|---|
| ![铁螺栓工作台配方，箭头标出锯子和收藏螺栓的位置](docs/gt-bolt.png) | ![铁杆工作台配方，箭头标出锉刀和收藏铁杆的位置](docs/gt-rod.png) |

#### 分组、调数量、看合成树

1. 回到终端，分别指向书签每行最左边的**铁板**和**铁螺丝**图标，按住 `Ctrl` 滚动滚轮，调到 **4** 和 **8**。铁螺栓、铁杆保留单次配方的数量。
2. 松开快捷键，在铁板行左边的细竖线上按住鼠标左键，拖到铁杆行再松开。检查灰色括号包住全部四行，右键单击括号，让它变绿。
3. 鼠标停在绿色分组条上按 `T`。如果树里螺丝下面只有螺栓，检查螺栓和铁杆的配方是否都在这一组。

| 左键拖选四行 | 开启后检查中间产物数量 |
|---|---|
| ![箭头标出书签左侧竖线及拖选的起止行](docs/gt-drag.png) | ![箭头标出绿色分组条和按 T 查看合成树的位置](docs/gt-keys.png) |

从树底往上看，左边用 **8 个铁锭**敲出 4 块铁板。右边用**另外 8 个铁锭**锉出 8 根铁杆，锯成 16 个铁螺栓，每两个螺栓锉成一颗铁螺丝。

![GTNH 2.9.3 实机合成树，箭头标出铁板和铁螺丝两条路线及各级数量](docs/gt-treeguide.png)

#### 放好工具并启动

退出合成树，回到合成终端。本例把铁锭存进 ME，快捷栏从左到右放**锻造锤、锉刀、锯子**各一把，九宫格留空。工具也可以放在 ME。合成树按配方累计工具使用次数，锉刀做铁杆和螺丝各用 8 次，**一把耐久足够的锉刀就能完成这 16 次加工**。耐久不足时提前放一把备用。

![箭头分别标出 ME 里的铁锭、空合成格和快捷栏中的锻造锤、锉刀、锯子](docs/gt-tools.png)

鼠标移到**绿色分组条**上按 `Shift + C`，保持终端开启直到聊天栏显示完成。这次实机操作中，ME 的铁锭从 **64 减到 48**，铁杆和螺栓在后续步骤中用完，三把工具回到快捷栏，旁边多了 **4 块铁板和 8 颗铁螺丝**。

![合成完成后的 ME 终端，箭头标出剩余 48 个铁锭、已归还的工具和两种成品](docs/gt-result.png)

### 常见问题

- **GT 工具放哪里？** 锤子、锉刀、锯子可以放在 ME 或背包。背包里的工具用完会归还，耐久不足时可提前放一把备用工具。
- **按键没反应？** 确认打开的是合成终端、鼠标停在分组条上、NEI 已启用自动合成，并检查“合成物品”键位。联机时若服务端未安装本模组，客户端不会发送合成链请求。
- **能跑机器配方吗？** 这里只执行终端能完成的工作台配方。高炉、组装机等机器步骤需要另行处理。安装 NEE 后，`Ctrl` 点击配方旁的按钮仍用于 AE2 下单。

## 原理

| 问题 | 处理 |
|---|---|
| NEE/AE2 的终端 overlay handler 没实现 `transferRecipe/canCraft/craft`，NEI 合成链直接跳过 | 打开终端时把原 handler 包装成 `ChainAwareTerminalOverlayHandler`，保留原有填格/缺料显示，补上这三个方法 |
| 包装后 NEE 认不出自己的 handler，配方旁的按钮失去 `Ctrl／Alt` 点击下单 | NEI 生成配方按钮时，替 NEE 换回它的下单按钮（`NeeCompat`） |
| NEI 统计「已有物品」时只读 GUI 槽位，看不到 ME | Mixin 在统计结果里追加终端 ME 视图（`GuiMEMonitorable.repo`）。NEI 2.8.177 及以前统计入口是 `AutoCraftingManager.getInventoryItems`，2.8.178 起改为 `ItemStackAmount.of(GuiContainer)`；两处都注入且找不到目标时跳过，同一个 jar 兼容新旧版本；启动时若两处都没接上，游戏日志里会有一条警告（`NeiCompat`） |
| 产物需要回存 ME | 自定义包 `PacketChainCraft`：服务端主线程填格（同 AE2 NEI 填格逻辑）→ 调 AE2 `SlotCraftingTerm.craftItem` 批量合成 → 产物 `poweredInsert` 回 ME → 残留材料回 ME，tick 末尾回执 |

## 1.2.1 更新

- 修复联机时 NEI 重算需求可能重复合成最终产物的问题。仅在当前合成链中计入已交付数量，排除掉落物。
- 新增真实无线合成终端的 5 个测试场景，严格核对产量、耗材和产物去向。
- 修正无线测试设备对 NEE 下单的干扰，支持识别原生下单按钮和无 NEE 环境。脚本只跟踪指定实例的游戏进程。

## 1.2.0 更新

- 适配 NEI 2.8.178 的库存入口，修复旧 Mixin 目标失效。仅在加载 `neenergistics` 时恢复 NEE 配方按钮。
- 兼容 AE2Thing 的终端合成扩展，防止重复包装和库存重复计数。已放入不可取出快捷栏槽位的最终产物计入完成量。若产物掉落、回执超时或库存未同步，停止本轮自动合成，避免重复消耗。
- 无效配方保留原合成格。拒绝非正次数、非法 NBT 和单格超过 64 个候选的请求。每 tick 最多处理 8 个请求，超出单次合成上限时按上限执行并提示。
- 隔离掉线和发送失败，移除回执轮询，合并等待中的回执后再结算。中间产物和最终产物分别显示进入背包、ME 和掉落的数量。

## 构建与部署

准备可运行 Gradle 9.2.1 的 JDK 和 Java 8 编译工具链。编译直接读取实例里的 jar，包含 NEE 按钮适配所需的编译依赖。运行时 NEE 可选。

```powershell
$env:GTNH_INSTANCE = Join-Path $env:APPDATA 'PrismLauncher/instances/2.9.3'
./gradlew.bat "-PgtnhInstance=$env:GTNH_INSTANCE" build
# 也可运行 ./scripts/build.ps1 -Instance $env:GTNH_INSTANCE
```

Windows 手动运行 `.\gradlew.bat build` 默认读取并部署到 `%APPDATA%\PrismLauncher\instances\2.9.3`。请先关闭游戏。通过检查后覆盖同版、校验 SHA-256 并清理同模组旧版，不改调试配置。使用 `-PskipDeploy` 可只构建。CI、单独的 test 和 assemble 不自动部署。

编译依赖优先使用 `-PgtnhInstance`，其次读取 `GTNH_INSTANCE`。这两个选项不改变自动部署目标，构建其他实例时请加 `-PskipDeploy`。所有脚本都支持 `-Instance` 或该环境变量。发布文件为 `build/libs/ae2neichain-1.2.1.jar`，请勿部署 `-dev.jar`。关闭游戏后可用 `./scripts/deploy.ps1` 替换该实例中的旧版并关闭调试，也可加 `-Debug` 开启调试。

## 自动验收

在专用测试实例中运行，脚本会部署 jar、改写调试配置并创建测试世界。通过 `-Prism` 指定启动器，或设置 `PRISM_LAUNCHER`。

```powershell
./scripts/autotest.ps1 -Instance $env:GTNH_INSTANCE -Prism $env:PRISM_LAUNCHER
```

流程：构建 → 部署（`autoTest=true`）→ 启动实例 → 自动新建创造超平坦世界 `ae2neichain-autotest` → 打开玩家背包停留 3 秒（`PLAYER_INV`，#5 在新版 NEI 上就是这一步崩溃）→ 依次对每个场景执行 `/ae2neichain e2e <场景>`（搭控制器+创造能源+驱动器+合成终端，按场景放入材料，打开终端）→ 用 NEI 合成链 API 执行合成链 → `report final` 判定 → 退出游戏。场景：`WOOD`（原木 → 木板 → 16 木棍）、`GT_ME`（铁锭 → 4 铁板 + 8 铁螺丝，用锤、锉、锯，工具在 ME）、`GT_INV`（同上，工具在背包）、`GT_BREAK`（锤子中途用坏，换备用的继续）、`GT_FULL`（背包除工具外全满）、`NEE_ORDER`（不跑合成链：网络里放一个木棍样板，打开木棍配方，按住 `Ctrl` 点击配方旁的按钮，应弹出 AE2 下单界面；模拟按键依赖 lwjgl3ify）。`e2e` 会清空玩家背包并换掉测试驱动器里的存储元件，只在测试存档里使用。退出码 0 表示全部通过。全程无需鼠标键盘操作（整合包自带的 Bogosorter 在收到第一次键鼠输入前让所有格子“不可取出”，自测会代为打开这个开关）。

日志：`<实例>/.minecraft/logs/ae2neichain/yyyy-MM-dd HH-mm-ss.log`（仅 `debug=true` 时写入）。

调试命令（`debug=true` 时注册，需 OP）：`/ae2neichain setup | open | e2e [场景] | report [final 场景]`。

安装 WCT 时，脚本还会在测试网络中放置安全终端和无线访问点，绑定并打开无线合成终端，重复上述 5 项合成测试（`WCT_*`）。未安装 NEE 时仅跳过 `NEE_ORDER`。无 NEE 验收请先在有 NEE 的环境构建，再对无 NEE 的副本使用 `-SkipBuild`。

## 联机验收（独立服务端 + 客户端）

```bash
pwsh scripts/autotest-server.ps1
```

指定 `-ServerDir`、`-Instance`、`-Prism`、`-Java` 或设置对应的 `GTNH_SERVER_DIR`、`GTNH_INSTANCE`、`PRISM_LAUNCHER`、`GTNH_JAVA`。默认用 GTNH 2.9.3。首次运行会把官方服务端包下载解压到指定的独立测试目录。请先阅读 [Minecraft EULA](https://aka.ms/MinecraftEULA)，同意后在测试服根目录的 `eula.txt` 写入 `eula=true` 并重新运行；客户端用指定的 Prism 测试副本，以离线玩家 `AE2Test` 在启动时直连本机服务端（端口 25599）。服务端只监听本机。分三个阶段，每个阶段各启动一次两端：

| 阶段 | 装本 mod 的一端 | 验什么 |
|---|---|---|
| `BOTH` | 两端 | 与单机验收相同的全部场景，合成结果由服务端判定 |
| `NO_SERVER_MOD` | 仅客户端 | 打开背包和合成终端、发起合成链不出错且不发合成请求，`Ctrl` 点击下单照常可用 |
| `NO_CLIENT_MOD` | 仅服务端 | 客户端能进服，停留 60 秒不掉线 |

模拟远程服务器加 `-LatencyMs 200`（单程延迟，游戏内 ping 约两倍）。游戏偶尔在启动阶段原生崩溃（`SDL3.dll`），没进服就退出的阶段会自动重试一次。只跑部分阶段用 `-Phase NO_SERVER_MOD,NO_CLIENT_MOD`；`NO_SERVER_MOD` 依赖 `BOTH` 留下的测试世界。服务端控制台日志保存在服务端目录的 `logs/autotest-console-<阶段>.log`。

客户端实际连的是本地中转端口 25600（`scripts/DelayProxy.java`），它让服务端的首个回应晚 2 秒到达：Forge 启动直连时有 `FMLClientHandler.playClientBlock` 竞态（与本 mod 无关），本机回环下约一半的启动会在进世界前自己断开。

## 配置 `config/ae2neichain.cfg`

| 键 | 默认 | 说明 |
|---|---|---|
| `debug` | false | 调试日志与调试命令 |
| `autoTest` | false | 启动即自动验收并退出（仅 autotest 脚本临时开启） |
| `autoTestRemote` | false | 联机验收时客户端进服后自测（仅 autotest-server 脚本临时开启） |
| `maxCraftsPerRequest` | 64 | 单次请求最大合成次数 |
| `replyTimeoutMillis` | 5000 | 客户端等待回执超时 |

## 上游 1.1.2 验收记录

以下为 djp440 在上游 1.1.2 的测试结果。该版本在以下三套环境通过游戏内自动验收：

- GTNH 2.9.3（NEI 2.8.178-GTNH、AE2 rv3-beta-1104-GTNH、NotEnoughEnergistics 1.8.0、WirelessCraftingTerminal 1.12.18）；
- GTNH 2.9.0（NEI 2.8.171-GTNH、AE2 rv3-beta-1095-GTNH、NotEnoughEnergistics 1.7.50、WirelessCraftingTerminal 1.12.17）；
- GTNH 2.9.0-beta-3（NEI 2.8.130-GTNH、AE2 rv3-beta-1050-GTNH、NotEnoughEnergistics 1.7.41）。对其他实例跑验收：`pwsh scripts/autotest.ps1 -Instance <实例目录> -SkipBuild`。

NEI 2.8.178 起合成链默认先慢后快地分小批合成（服务器给了 `autocraft-instant` 权限的玩家除外），在终端里同样生效，本 mod 不绕过这个限速。

GTNH 2.9.3 另通过了独立服务端的联机验收（见上文；服务端与客户端在同一台机器，用单程 200 ms 的模拟延迟跑过）。

上游 1.1.2 的记录未覆盖无线终端，以下为本 fork 新增的实测。

## 1.2.1 正式版游戏内验收 · GTNH 2.9.3

直接从 GitHub 下载 [正式版 jar](https://github.com/RuomingYe/AE2-NEI-Chain/releases/download/v1.2.1/ae2neichain-1.2.1.jar)，校验 SHA-256 后部署，跳过本地构建。**全部 8 组环境通过**，共完成 40 条合成链，其中 20 条使用无线终端。共处理 443 次合成请求，未新增崩溃报告。[下载正式版完整验收报告](https://github.com/RuomingYe/AE2-NEI-Chain/releases/download/v1.2.1/GTNH-2.9.3-official-1.2.1-acceptance.txt)

| 环境 | 安装 NEE | 无 NEE |
|---|---|---|
| 单人 | 12/12 通过，160 次请求 | 11/11 通过，155 次请求 |
| 独立服，两端安装本模组 | 12/12 通过，64 次请求 | 11/11 通过，64 次请求 |
| 独立服，仅客户端安装本模组 | 3/3 通过，0 次请求 | 2/2 通过，0 次请求 |
| 独立服，仅服务端安装本模组 | 通过，在线 63 秒 | 通过，在线 62 秒 |

单人和双端安装均检查打开背包，并在 ME 合成终端和无线合成终端各跑 5 项。安装 NEE 时还验证了 Ctrl 点击能打开下单数量界面。

- 木棍链消耗 8 根原木，背包得到 16 根木棍。
- GT 链覆盖工具存放在 ME、工具存放在背包、锤子损坏换备用和满背包。每次都消耗 16 个铁锭，得到 4 块铁板和 8 颗螺丝。满背包时成品全部存入 ME，未复现重复合成。
- 仅客户端安装时，背包正常，发起合成链后客户端保持在线且未向服务端发送合成请求。有 NEE 时原生下单窗口正常。仅服务端安装时，两轮均达到连续在线 60 秒的要求。

单人副本保留 GTNHLib 0.12.27 和 AE2Thing 1.4.13。独立服使用官方 2.9.3 服务端包和匹配的客户端副本（GTNHLib 0.11.60，未安装 AE2Thing）。联机使用本机单客户端和单程 200 ms 模拟延迟，未覆盖多人并发和真实公网。发布构建时另有 6/6 项 JUnit 测试通过。

## GTNH 2.9.3 依赖核对

下表记录实际 jar 的字节码及编译核对结果。

| 实例文件 | 结论 |
|---|---|
| `NotEnoughItems-2.8.178-GTNH.jar` | `AutoCraftingManager.getInventoryItems` 已移除。`AutoCraftingManager$1` 用 `ItemStackAmount.of(GuiContainer)` 初始化和刷新库存，Mixin 按完整描述符选择该重载。`runProcessing` 在切回终端后调用 `RecipeChainMath.createMasterRoot`，会话在方法入口登记并识别配方页背后的终端。`processing`、`hasMasterRoot`、`recipeIngredients`、`recipeResults`、`outputRecipes`、`BookmarkItem`、`presenceOverlay`、继承自 `NEIServerUtils` 的 `areStacksSameTypeCraftingWithNBT` 和按钮 Post 事件均可用。 |
| `appliedenergistics2-rv3-beta-1104-GTNH.jar` | 私有 `SlotCraftingTerm.craftItem(EntityPlayer, ItemStack, IMEMonitor, IItemList)` 返回 ItemStack。`GuiMEMonitorable.repo` 为 ItemRepo，其 `list` 可迭代。`IContainerCraftingPacket`、Platform 的 `findMatchingRecipe`、`extractItemsByRecipe`、`poweredExtraction`、`poweredInsert`、`AEItemStack.create` 与 `GuiBridge.GUI_CRAFTING_TERMINAL` 匹配。 |
| `NotEnoughEnergistics-1.8.0.jar` | modid 为 `neenergistics`。`com.github.vfyjxf.nee.nei` 下的 `NEECraftingTerminalHandler` 构造器私有，事件按 handler 类型判断。包装后通过 `NEETerminalOverlayButton(GuiOverlayButton)` 恢复按钮。 |
| `ae2thing-1.4.13.jar` | 仅在本模组服务端支持合成链的真实合成终端上，让 AE2Thing 的 `TerminalCraftOverlay.isSupportedTerminal` 跳过重复的处理器包装和库存追加。 |
| `WirelessCraftingTerminal-1.12.18.jar` | modid 为 `ae2wct`。GUI 继承 GuiMEMonitorable，容器实现 IContainerCraftingPacket，使用真实物品、crafting 库存及 SlotCraftingTerm。 |
| `+unimixins-all-1.7.10-0.3.1.jar` | 提供 LateMixin、ILateMixinLoader 和 Mixin 注入接口。 |
| `gtnhlib-0.12.27.jar` | 保留编译依赖，AE2 TileDrive 需要 CapabilityProvider。 |
| `CodeChickenCore-1.4.24.jar` | 已移除直接编译依赖。无需从整合包删除。 |

## 手动复测清单

1. 在 ME 合成终端执行已知可用的两步书签链，确认中间产物回 ME、最终产物进背包、聊天汇总正确。
2. 在绑定同一网络的无线合成终端重复操作，检查 NEI 填格、库存计数与 NEE 按钮。
3. 缺料时检查提示与残料同步。合成中关闭界面或断线，重连后确认新请求仍有回执。
4. 分别测试背包满、ME 无法存入、两者同时满，核对聊天数量和实际掉落。
5. 在测试副本中禁用 NEE 后重启，验证启动、终端填格与合成链。

## 许可证

[MIT](LICENSE)
