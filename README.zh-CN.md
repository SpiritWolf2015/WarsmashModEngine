# Warsmash: Mod Engine

这是一个使用 LibGDX 游戏引擎开发的《魔兽争霸 III》模拟器。出于显而易见的原因，Warsmash 项目并不包含《魔兽争霸 III》的游戏资源。要运行该模拟器，你需要从 Activision Blizzard 购买正版《魔兽争霸 III》，并将 Warsmash 配置为使用这些资源。

### 新闻动态

一些新闻网站和社交媒体曾声称 Warsmash 在 2022 年因 Activision Blizzard 的停止侵权函而下线，但事实并非如此。这场误会源于一个几乎立即被下架的 YouTube 恶搞视频。如果你对此有更多疑问，欢迎加入 Warsmash 的 Discord 服务器（链接见下方）提问。

关于 Warsmash 下线的未经证实的谣言，其传播速度远远超过了任何正当的技术讨论。也正因如此，在现代注意力经济的作用下，项目和作者没有任何有效的数字扩音器来讲述真实情况、澄清事实。如果你想支持 Warsmash，请不要憎恨 Activision，而是去热爱《魔兽争霸 III》的 MOD 制作。事情真的就是这么简单。

## 游戏演示
[![游戏演示视频](http://img.youtube.com/vi/EO-FDeQhFWc/0.jpg)](https://www.youtube.com/watch?v=EO-FDeQhFWc)

## Discord
https://discord.com/invite/ucjftZ7x7H

## 开始之前：INI 文件

无论你是想在 IDE 中编辑 Warsmash、从命令行运行它，还是构建一个二进制发布版，都会遇到 `warsmash.ini` 配置文件的问题。自 2012 年以来我一直在维护 Retera Model Studio 项目，尤其是我一直在不断更新我的代码，紧跟 Activision Blizzard 的《魔兽争霸 III》直至「重制版」（Reforged）发布。他们经典游戏团队在这些年做出的决定，极大地影响并割裂了《魔兽争霸 III》的 MOD 制作社区。Reforged 并非一次性发布并破坏所有东西，而是在 2017 至 2019 年间进行了一系列补丁更新，其中一些补丁极大地改变和重构了游戏，有时在每一个补丁中都采用全新的文件结构，而且**当时并未打上 Reforged 的标签**。这一补丁周期的第一个版本是 1.27，随后又有很多其他版本。最初，在 2017 年，我为 Retera Model Studio 编写的游戏资源加载工具，使用的是我当时写的代码，通过 Windows 注册表自动检测用户计算机上「唯一的」《魔兽争霸 III》安装位置。

但不幸的是，Activision 取消了这一注册表键的使用，到 Reforged 发布时又换成了另一个。在此过程中，有一些 Frozen Throne 版本既不遵守也不记录其安装位置的注册表键。此外，2018 年《魔兽争霸 III》安装目录内的文件被大幅重组为 Activision 新的内容分发归档格式，因此即使能够自动定位用户计算机上的《魔兽争霸 III》副本，也无法保证自动检测到的游戏具有特定的文件布局或结构来找到 3D 资源。

因此，在 2019 年 Frozen Throne 时代即将结束、Reforged 即将开始时，Retera Model Studio 做出了根本性的转变。我将「自动检测」改为干脆不再自动检测。通过让用户自己负责查找《魔兽争霸 III》的安装文件，用户也能够自行解决该工具在定位资源时遇到的任何问题。

所以，当我把这套资源解析方案复制到 Warsmash 并对其进行扩展时，我同样希望用户对资源的位置拥有可配置的掌控权。但现在它多了一个设计约束：目标是让用户能够在同一个 INI 文件中记录许多不同的配置，然后用同一个 Warsmash 二进制文件从其中任意一种配置启动。INI 文件中标记为 `[DataSources]` 的部分，描述的是一个由一层或多层「查找文件的位置」构成的虚拟文件系统。可以加载多个归档，每次解析给定路径的文件时，都会按顺序从新到旧遍历每个归档来查找该文件。因此，这个虚拟文件系统的搭建掌握在用户手中。不过，一旦用户完成了配置，Warsmash 就能够从根本上接受并运行以下任意一种虚拟文件系统中的游戏（所有这些我都曾在某个时间点测试过）：

- 《魔兽争霸 III：冰封王座》1.22 - 1.28 版本
  - `[DataSources]` 使用 MPQ 文件 + Warsmash 的 "resources" 文件夹
  - `[Emulator]` 部分必须设置 `MaxPlayers=16`
- 《魔兽争霸 III：冰封王座》1.29 版本
  - `[DataSources]` 使用 MPQ 文件 + Warsmash 的 "resources" 文件夹，但 `War3Patch.mpq` 已不存在，应从列表中移除
  - `[Emulator]` 部分必须设置 `MaxPlayers=28`
- 《魔兽争霸 III：冰封王座》1.30 版本
  - `[DataSources]` 使用手动解包的文件夹，其中包含 CASC 文件中的内容，也就是说这些文件夹名为 `.mpq`，但并不是旧版本中所见的 MPQ 归档
  - 仍然需要包含 Warsmash 的 "resources" 文件夹（这是一个包含 Warsmash 所需的、补丁无关的自定义资源的文件夹，需要纳入该虚拟文件系统）
  - Warsmash 中的 CASC 解析器目前仅适用于 1.32.10 及更高版本，但如果将 1.30 特有的地砖等文件夹名称纳入虚拟文件系统，Warsmash 会探测这些独特名称——这些文件名与其他任何补丁都不匹配
  - `[Emulator]` 部分必须设置 `MaxPlayers=28`
  - 这个版本大约有一年没有在 Warsmash 上测试过了，可能会因近期代码改动而出现意外问题
- 《魔兽争霸 III：冰封王座》1.31 版本
  - `[DataSources]` 使用手动解包的文件夹，其中包含 CASC 文件中的内容，也就是说这些文件夹名为 `.w3mod`，既不是旧版本中所见的 MPQ 归档，在该版本上甚至也不叫 `MPQ`
  - 仍然需要包含 Warsmash 的 "resources" 文件夹（这是一个包含 Warsmash 所需的、补丁无关的自定义资源的文件夹，需要纳入该虚拟文件系统）
  - Warsmash 中的 CASC 解析器目前仅适用于 1.32.10 及更高版本，但如果将 1.31 特有的地砖等文件夹名称纳入虚拟文件系统，Warsmash 会探测这些独特名称——这些文件名通常也与 Reforged 匹配
  - `[Emulator]` 部分必须设置 `MaxPlayers=28`
  - 这个版本大约有一年没有在 Warsmash 上测试过了，可能会因近期代码改动而出现意外问题
- 《魔兽争霸 III：冰封王座》1.32 版本
  - `[DataSources]` 直接使用 CASC。Warsmash 的 INI 中有一种特殊记法叫做 "Prefixes"，用于指定要加载哪些 `.w3mod`，这是 1.31 及之后版本的新命名方式，使用虚拟文件系统的子目录来取代旧版本中原本各自独立的 MPQ 归档
  - 如果你想显示 Reforged 的高清单位模型，请添加 `war3.w3mod\_hd.w3mod` 前缀，同时还要加上 `war3.w3mod\_hd.w3mod\_locales\enus.w3mod`（示例参见 `./core/assets/warsmashRF.ini`），当然你也可以用其他语言替代 `enus`。关于 `_hd.w3mod` 的使用效果，参见：https://youtu.be/-Oa3iOY6wU0
  - 仍然需要包含 Warsmash 的 "resources" 文件夹（这是一个包含 Warsmash 所需的、补丁无关的自定义资源的文件夹，需要纳入该虚拟文件系统）
  - Warsmash 中的 CASC 解析器目前仅适用于 1.32.10 及更高版本，但过去一两年里我在 1.32.10 上测试过，效果非常好
  - `[Emulator]` 部分必须设置 `MaxPlayers=28`
  - 从这个版本开始，部分音效数据表被重新格式化，Warsmash 尚未完整读取新的表格格式和文件位置。可能只有音乐和战斗攻击音效可用——单位语音为了适配 Reforged 的口型同步而进行了修改，即使你使用「经典」画面并避免加载上面列出的 `_hd.w3mod` 模组，目前在 Warsmash 中也无法加载
  - 从这个版本开始，所有纹理资源都是 DDS 格式而非 BLP，这引入了一个在 BLP 上必要、但在 DDS 上不再必要的 sRGB 计算。历史上曾出现过这样的情况：即便处理的是 DDS 纹理，Warsmash 中仍启用了 BLP 的 sRGB 修正，导致某些纹理视觉上异常昏暗（在「Reforged」和「经典」画面下都出现过）。这个 bug 现在大概已经修复，但仍值得留意。一些粉丝发现，「经典」画质下的 DDS 压缩伪影确实看起来与历史上的 BLP 版本不同，甚至可能更糟。例如英雄的辉光效果会显示为方块状，而不是平滑的渐变辉光，除了鼓励你使用更老版本的《魔兽争霸 III》资源之外，Warsmash 对此无能为力
  - 从这个版本开始，所有音频资源都是 FLAC 格式而非 WAV。我使用的 LibGDX 游戏引擎本身并不原生支持 FLAC，因此 Warsmash 会在解析时尝试即时将其在内存中转换为 WAV。这一转换层使用了网上找到的一个开源 FLAC 解析器（引用见 https://github.com/Retera/WarsmashModEngine/blob/main/desktop/src/io/nayuki/flac/README.md）。值得注意的是，这个 FLAC 解析器会丢弃部分数据并降低精度，以便将数据塞进 LibGDX 的 WAV 解析器中。因此，音频听起来可能会「发闷」或出现非预期的音质下降，与底层实际文件并不一致。如果你用外部程序单独播放这些音频文件，实际声音可能会比 Warsmash 中的效果更好。这一点在 `_hd.w3mod` 模组（「Reforged」）中包含的修改版音频文件上尤为明显
- **但不包括**《魔兽争霸 III：冰封王座》1.33 及更高版本
  - 在这些版本上保存的地图，或许仍能在配置为使用 1.32.10 资源的 Warsmash 中打开，但从这个版本开始，《魔兽争霸 III》的所有 3D 模型在格式上都发生了根本性的变化。Warsmash 并不解析新的模型格式，因为即便我想体验「Reforged」画质，使用旧版本也能玩得很开心。如果你确实需要这个功能，并且由于某种原因被最新版本所束缚，欢迎为 Warsmash 贡献代码

## 如何构建/运行代码

### 在 IntelliJ IDE 中
1. 下载 IntelliJ
2. 使用 "Open from VCS" 打开仓库，输入 Warsmash 的地址：https://github.com/Retera/WarsmashModEngine.git
3. 手动修改 `core/assets/warsmash.ini` 的内容，使其指向你计算机上的游戏资源（即《魔兽争霸 III》）
4. 运行名为 `runGame` 的 Gradle target
5. 如果你想反复游玩某张测试地图，可以使用 `runGame -Pargs="-loadfile WorldEditTestMap.w3x -window"`，在从 IDE 启动 Warsmash 时自动以窗口模式加载名为 `WorldEditTestMap.w3x` 的地图

### 在 Eclipse IDE 中
1. 下载 Eclipse
2. 进入 `Help > Eclipse Marketplace`，找到并安装名为 `ANTLR 4 IDE` 的插件
3. 在 Eclipse 之外使用 `git clone https://github.com/Retera/WarsmashModEngine.git` 将 Warsmash 复制到某个文件夹
   1. 我通常使用 `C:/Users/<name>/source/repos/Warsmash/project`
4. 指定一个**不是**上述第 3 步所创建文件夹的 Eclipse 工作区
   1. 我通常使用 `C:/Users/<name>/source/repos/Warsmash/workspace`
5. 现在，在安装了 ANTLR 插件的 Eclipse 中，使用 `File > Import`，选择 `Gradle > Existing Gradle Project`
6. 慢慢浏览各个菜单，使用 `Next` 按钮而不是 `Finish`
   1. 如果某一步出现 Java 堆栈跟踪的崩溃，而不是项目组件列表，这说明你的 Eclipse 在运行 Gradle 时使用的是系统安装的 Java，而其他一切使用的却是偏好设置中指定的 Java 版本
   2. 要解决上述问题，请下载并安装 Eclipse Temurin JDK 17 到系统上，然后重启 Eclipse 并重复 Gradle 导入
7. 我们必须手动更改 ANTLR 偏好设置中的某些选项，这些设置会在 Eclipse 每次关闭再打开时重置，因为该 ANTLR 插件维护不善
   1. 选择 `Window > Preferences` 然后进入 `ANTLR 4 > Tools`。点击展开 `Options`
   2. 取消勾选 `Generate a parse tree listener (-listener)`
   3. 勾选 `Generate parse tree visitors (-visitor)`
   4. 将 `Directory` 设置修改为 `./build/generated-src`
   5. 如果运行 Warsmash 时出现静默失败，请下载 ANTLR 4.7 的 JAR 文件（而非默认的 4.4），并将 ANTLR JAR 设置指向该文件，不过通常我不需要这么做
   6. 按 OK 退出该菜单
8. 选中所有项目（`warsmas-core`、`warsmash-desktop`、`warsmash-fdfparser`、`warsmash-jassparser`、`warsmash-server`、`warsmash-shared`），然后执行 `右键 > Gradle > Refresh Gradle Project`
9. 专门进入 `warsmash-fdfparser/antlr-src` 文件夹，在其中的文件里添加再删除一个空格，然后保存。这应该会触发 ANTLR 插件重新生成生成的代码
10. 对 `warsmash-jassparser/antlr-src` 文件夹重复第 9 步。如果这些文件夹中的 `build/generated-src` 在你在偏好设置中指定 `visitor` 而非 `listener` 之前就已生成过一些文件，你可能还需要删除其中的内容
11. 当上述问题都解决、各个 Java 项目不再显示红色错误图标后，按 `CTRL+SHIFT+T` 输入 `DesktopLauncher` 打开 `DesktopLauncher.java` 文件。在 `main` 方法名上右键，选择 `Run as > Java application`
12. 现在进入绿色播放按钮旁的下拉菜单，选择 `Run configurations`，在弹出的窗口中左侧应选中 `DesktopLauncher` 树节点，然后导航到 `Arguments` 标签页
13. 在 `Arguments` 标签页上，点击底部附近的 `Workspace` 按钮来指定 `Working directory`。选择 `warsmash-desktop/assets` 目录，然后按 `OK` 再按 `Close`
14. 手动修改 `core/assets/warsmash.ini` 的内容，使其指向你计算机上的游戏资源（即《魔兽争霸 III》）
    1. 一份已经过时的配置指南见此处：https://www.hiveworkshop.com/threads/overview-and-setup.331776/
    2. 对于 1.22 版本（2008 年 merger 之前的最后一个补丁），你可以直接用 `CTRL+R` 进行查找替换，把示例中的《魔兽争霸 III》绝对路径替换为你电脑上的路径
    3. 对于 1.29 版本（2018 年 Reforged 公布之前的最后一个补丁，当时游戏仍可被 MOD 化），你可以从 Hive Workshop 下载 Warsmash 的二进制构建版，其附带的示例配置 `warsmash.ini` 是为《魔兽争霸 III: 1.29.2》准备的，这也是 Hive 上开发自己衍生版《魔兽争霸 III》的开发者们所偏爱的版本
    4. 对于 1.32 版本（2022 年 Reforged 在引入 PlaySide studios 并将未经测试的代码推入生产环境之前的最后一个补丁，这让 Reforged 变得更糟——总之），你可以将 1.29 构建版的 `[Emulator]` 配置与过时的 `core/assets/warsmashRF.ini` 中的 `[DataSources]` 配置组合起来，然后根据你指定的 `w3mod` 前缀，玩一个能模拟 Reforged 画质切换功能的 Warsmash 版本

### 从 GNU/Linux 命令行
1. `git clone https://github.com/Retera/WarsmashModEngine.git`
2. 如果你使用 `ubuntu` 的包管理器，可能还有其他一些包管理器，`sudo apt-get install` 命令安装的 OpenJDK 17 会被一些奇怪的二进制文件「污染」，导致原因不明地崩溃
3. 要临时绕过 OpenJDK 17 的这个 bug，我通常从他们的网站下载 Eclipse Temurin JDK 17。可以下载 ZIP 包并解压到一个文件夹
4. `cd WarsmashModEngine`（进入你克隆仓库的位置）
5. `vim ./core/assets/warsmash.ini`（或你喜欢的任何其他编辑器），按照上面针对其他 IDE 的描述修改文件，使其指向你的 War3 安装位置。在 Linux 上，INI 文件中的文件路径必须使用正斜杠 `'/'` 而不是反斜杠 `'\'`
6. `JAVA_HOME=~/Downloads/temurinJDK17/bin ./gradlew desktop:runGame` 应该就能启动游戏并运行，前提是 Temurin 文件夹解压在 `~/Downloads/temurinJDK17`

## 如何构建发布版二进制文件

1. 克隆仓库
2. 运行 `./gradlew desktop:runtime`
3. 找到 `./desktop/build/image`
4. 在 image 文件夹中，添加任何必要的游戏资源（即《魔兽争霸 III》）以及一份描述如何找到它们的 `warsmash.ini` 文件
5. 在 "image" 文件夹中，在 Windows 上运行 `./bin/warsmash.bat`（或在其他系统上运行 `./bin/warsmash.sh`）
6. 可选地，使用我的另一个项目 "Warsmsh Windows Wrapper" 在 Windows 上制作一个调用该 .bat 的 EXE：https://github.com/Retera/WarsmashWindowsWrapper/tree/experimental

## 背景与历史

我目前的代码库运行在 Java 17 上（但只使用 Java 8 语法），结合了 LibGDX 游戏引擎和 mdx-m3-viewer 引擎的移植版。它包含：

- 对那个 WebGL 查看器中必要部分的转写，用于加载 MDX 模型和 W3X 地图数据并显示模型 https://github.com/flowtsohg/mdx-m3-viewer
  - 我在撰写本文时对查看器做了几处修改，例如对 Light 对象进行了朴素的实现，以支持游戏的昼夜循环，并支持火炬和其他游戏物体的点光源，但我的 Light 系统存在内存泄漏，会在较慢的计算机上导致逐渐增加的卡顿
  - 在本项目开发开始后，这个仓库中的 MDLX 解析器与 ReteraModelStudio 的 "conflictfixes" 分支中的解析器之间进行了代码共享。其他用户（tw1lac 和 flowtsohg）在该解析器位于那个仓库时对其做出了贡献，随后我又将其修改复制回这个仓库，因此目前这个仓库包含了那些用户做出的一些改动，但并没有文档记录。我希望将来能清理这个问题，把这两个项目中的 MDLX 解析器拆分到它自己的仓库中。不过，对于他们的改动，尤其是（我想主要是）flowtsohg 的改动，我要表达感谢和敬意！这个仓库中缺少这些改动的 git 历史，并不是我试图抹去对他们工作的署名/致谢，而纯粹是懒惰的结果
- 对 HiveWE 地形渲染系统的转写，随后加以修改以与移植后的查看器 MDX 渲染良好对接 https://github.com/stijnherfst/HiveWE
  - 我将悬崖网格的方向旋转了 90 度，比 HiveWE 更准确地再现了我们在《魔兽争霸 III》世界编辑器中观察到的效果。有时我也调整过 Ramp 逻辑，目前它与 HiveWE 并非 1:1 一致，但仍然有许多问题
- 来自上述两个项目的 GLSL 着色器代码，最初几乎原样复制，只做了一些必要的修改。因此，即便在同一个项目中，不同功能所使用的 GLSL 版本仍然存在奇怪的差异
- 来自该 fork 的查看器图形增强：https://github.com/d07RiV/wc3data
  （通过复制上面的仓库，我得以加入水面波浪、地图边缘的阴影、建筑物下的阴影、建筑物下的 UberSplat、单位下的小阴影图片，以及单位选择鼠标相交代码的一些早期草稿，不过目前我大多已将其替换。我不得不大量修改 Splat 逻辑以使其可移动，因为该仓库当时只能在静态位置创建阴影，并将单一位置上传到显卡。理论上，我发现了某些地图地形的 Ramp 情况在该仓库中能被正确处理，而 HiveWE 的地形渲染或我复制的版本都不能正确处理，但我从未优先去研究这些 Ramp 问题）
- 我使用基于 Java 的 blp-iio-plugin，这样就无需移植查看器中的 BLP 解析器，但我使用的这个版本有个问题：战役美术纹理的 alpha 通道没有加载，例如 NightElfCampaign3D_exp 在棕榈叶周围就有渲染瑕疵 https://github.com/DrSuperGood/blp-iio-plugin
- 我使用了同一位作者 DrSuperGood 编写的 MPQ 解析器，但他没有把它放到 GitHub 上，所以我暂时把源代码包含在仓库里
- 为了加载单位数据，我有两套 SLK 解析器和两套 INI 解析器，这很糟糕。其中一套复制自 ReteraModelStudio，另一套转写自查看器。在可能的情况下我主要使用 ReteraModelStudio 的那套，因为它是我多年前凭自己的直觉写的，不是任何东西的复制品，而且它的 API 接口能更好地对接我从 ReteraModelStudio 复制过来的高层单位数据 API（https://github.com/Retera/ReterasModelStudio）
- 为了加载地图变更集单位数据（Object Editor），我使用了对 PitzerMike 为 Grimoire/Widgetizer 编写的解析器的转写。有人在 Hive 上给了我一则远古 pastebin 链接，里面包含那些 C++ 代码，于是我在我的模型编辑器仓库里写了一个 Java 移植版，并将其复制到这个仓库并做了一些清理
- 为了加载 TGA 图像文件（例如建筑 pathing），我使用了 ReteraModelStudio 代码库中的同一个 TGA 解析器。这是 OgerLord 很久以前写的 https://github.com/OgerLord/WcDataLibrary/blob/master/src/de/wc3data/image/TgaFile.java

## 法律相关

_注意：以下内容并非法律建议，只是粗略的推测。此外，Warsmash 可能包含来自其他项目的重新打包的代码（在相应位置均有说明），而这些其他项目可能受其他许可协议（例如 GPL）的约束。在审阅代码时，这些项目的许可协议应当有明确标示。_

早期版本的 Warsmash 曾有一条脚注，暗示官方《魔兽争霸 III》也许有一天能够复制 Warsmash 的组件作为改进自身的一种方式，因为 Warsmash 当时是 MIT 许可的。有人提醒我，Warsmash 的某个依赖项是 GPL 许可的，更具体地说，GPL 的条款要求任何使用 GPL 代码作为依赖项的项目（也就是 Warsmash）为了遵守 GPL 条款，其自身也必须采用 GPL 许可。因此，如果 Activision 真的复制了 Warsmash 的代码并将其放入 Reforged，他们就有法律风险导致整个 Reforged 本身不得不变成自由软件——大概是因为 Warsmash 同样有义务成为自由软件，尽管之前版本的文档对这件事的理解/记载并不正确。

为了消除任何混淆，Warsmash 的许可协议已变更为 AGPL。详情请参见许可证文件。
