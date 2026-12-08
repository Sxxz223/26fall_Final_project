# 中国象棋（XiangQi）— Java Swing 项目

> CS109 计算机程序设计基础 · 2026 秋 · Final Project
>
> 一个基于 **Java + Swing**、完全独立实现图形界面的中国象棋程序，支持登录/注册、游客模式、存读档、完整走子规则、将军/将死/困毙判定，以及悔棋、对局计时、界面美化等高级功能。

---

## 目录

1. [项目介绍](#1-项目介绍)
2. [技术栈与运行方式](#2-技术栈与运行方式)
3. [整体架构](#3-整体架构)
4. [按评分标准逐项讲解](#4-按评分标准逐项讲解)
   - [Task 1 游戏初始化（10 分）](#task-1-游戏初始化10-分)
   - [Task 2 多用户登录（15 分）](#task-2-多用户登录15-分)
   - [Task 3 存读档（15 分）](#task-3-存读档15-分)
   - [Task 4 游戏运行（30 分）](#task-4-游戏运行30-分)
   - [Task 5 图形化界面（10 分）](#task-5-图形化界面10-分)
   - [Task 6 / Advanced 高级功能](#task-6--advanced-高级功能)
5. [关键调用链条汇总（时序图）](#5-关键调用链条汇总时序图)
6. [存档文件格式](#6-存档文件格式)
7. [项目文件清单](#7-项目文件清单)

---

## 1. 项目介绍

本项目实现了经典棋盘游戏**中国象棋**：

- **棋盘**：9 列 × 10 行交叉点，河界分隔双方，上下各有九宫（3×3 交叉点）。
- **棋子**：每方 16 枚，共 7 种——帅/将、仕/士、相/象、马、车、炮、兵/卒。
- **规则**：红方先行，轮流走子；实现全部七类棋子的合法走法、吃子、将军、将帅照面、绝杀（将死）、困毙、认输与双方同意和棋。
- **交互**：纯图形界面（Swing），通过鼠标点击棋子完成选子与落子，全程无需命令行交互。

### 功能一览

| 模块 | 功能 |
|---|---|
| 多用户 | 登录、注册（用户名唯一校验）、游客模式 |
| 持久化 | 用户数据写入 `users.txt`（SHA-256 密码摘要） |
| 存读档 | 注册用户可存/读档，存档记录棋盘、回合、走棋历史并带完整损坏校验 |
| 对局逻辑 | 七种棋子走法、吃子、将军、将帅照面、绝杀、困毙、认输、求和 |
| 图形界面 | 自绘棋盘、渐变棋子、圆角渐变按钮、开始主菜单、状态栏 |
| 高级功能 | 悔棋、每方限时计时器（读秒警示）、被将军闪烁特效、上一步文字显示、对局状态机 |

---

## 2. 技术栈与运行方式

- **语言**：Java（已在 JDK 21 验证编译通过；项目源码兼容更高版本）
- **GUI**：Swing（JDK 自带，**无任何第三方运行时依赖**）
- **构建**：本项目已简化为纯 `javac` 编译（无 `pom.xml`），也可自行放入 Maven 工程管理

### 目录结构约定

```text
XiangQi/
├── src/main/java/edu/sustech/xiangqi/
│   ├── Main.java                  # 程序入口
│   ├── model/                     # 模型层（棋盘、棋子、规则判定）
│   ├── view/                      # 视图层（登录/主菜单/棋盘窗口）
│   ├── controller/                # 控制层（点击处理、存读档交互）
│   ├── user/UserStore.java        # 用户注册/登录持久化
│   ├── save/GameStore.java        # 对局存档/读档
│   └── timer/GameTimer.java       # 对局计时器
└── users.txt                      # 运行时生成的用户数据（首次注册后生成）
```

### 编译与运行

在项目根目录执行：

```bash
# 1. 编译（-encoding UTF-8 保证中文源码正确编译）
javac -encoding UTF-8 -d out $(find src -name '*.java')

# 2. 运行（在项目根目录运行，保证 users.txt 落在根目录）
java -cp out edu.sustech.xiangqi.Main
```

> 首次启动先进入**登录窗口**：可注册、登录或以游客身份进入。登录/注册成功后会先进入**主菜单**，点击「开始对局」才真正开局。

---

## 3. 整体架构

项目采用 **MVC（Model-View-Controller）分层**，并额外拆分出 `user`、`save`、`timer` 三个独立职责包。

### 3.1 分层职责

| 层 | 包 | 职责 | 关键类 |
|---|---|---|---|
| 模型 Model | `model` | 棋盘数据、棋子走法、走子/悔棋/将军/胜负判定 | `Board`、`Piece`（及 7 个子类）、`MoveValidator`、`CheckDetector`、`CheckmateDetector` |
| 视图 View | `view` | 所有 Swing 窗口与绘制 | `LoginFrame`、`RegisterDialog`、`StartFrame`、`ChessFrame`、`BoardPanel` |
| 控制器 Controller | `controller` | 鼠标事件、选中状态、按钮动作、状态刷新 | `ChessController`、`SelectionState`、`StatusText`、`GamePersistenceUI` |
| 用户 | `user` | 注册/登录/持久化 | `UserStore` |
| 存档 | `save` | 对局序列化/反序列化/校验 | `GameStore` |
| 计时 | `timer` | 双方限时、步时、超时判负 | `GameTimer` |

### 3.2 架构图

```mermaid
flowchart LR
    subgraph view["view 视图层"]
        LoginFrame["LoginFrame 登录窗口"]
        RegisterDialog["RegisterDialog 注册对话框"]
        StartFrame["StartFrame 主菜单"]
        ChessFrame["ChessFrame 对局窗口"]
        BoardPanel["BoardPanel 棋盘绘制"]
    end

    subgraph controller["controller 控制层"]
        ChessController["ChessController 鼠标/按钮处理"]
        SelectionState["SelectionState 选中状态"]
        StatusText["StatusText 文案拼装"]
        GamePersistenceUI["GamePersistenceUI 存读档交互"]
    end

    subgraph model["model 模型层"]
        Board["Board 棋盘/走子/悔棋"]
        MoveValidator["MoveValidator 走法预检"]
        CheckDetector["CheckDetector 将军判定"]
        CheckmateDetector["CheckmateDetector 绝杀/困毙"]
        Piece["Piece 及 7 个棋子子类"]
    end

    subgraph service["独立服务"]
        UserStore["UserStore 用户"]
        GameStore["GameStore 存档"]
        GameTimer["GameTimer 计时"]
    end

    Main["Main 入口"] --> LoginFrame
    LoginFrame --> StartFrame
    StartFrame --> ChessFrame
    ChessFrame --> BoardPanel
    BoardPanel -->|点击事件| ChessController
    ChessController --> Board
    Board --> MoveValidator
    Board --> CheckDetector
    Board --> CheckmateDetector
    MoveValidator --> Piece
    CheckDetector --> Piece
    CheckmateDetector --> Piece
    ChessController --> GameTimer
    ChessController --> GamePersistenceUI
    GamePersistenceUI --> GameStore
    LoginFrame --> UserStore
    GameStore --> Board
```

### 3.3 数据流与依赖方向

- **View 只依赖 Model 与 Controller 提供的接口**：`BoardPanel` 持有 `Board` 引用用于绘制棋子；`ChessController` 同时持有 `Board` 与 `BoardPanel`，负责把用户点击翻译成模型调用、再把模型变化刷新回视图。
- **Model 不依赖任何 Swing 类**：`Board`、棋子、判定器都是纯 Java 逻辑，可独立测试。
- **Controller 是唯一“胶水”**：所有按钮（暂停/悔棋/存读档/认输/求和/重新开始）的 `ActionListener` 都在 `Main` 里绑定到 `ChessController` 的方法上。

```mermaid
flowchart TD
    U["用户点击"] --> V["BoardPanel 捕获坐标"]
    V --> C["ChessController.mouseClicked → handleClick"]
    C --> M["Board.tryMove"]
    M --> MV["MoveValidator 预检"]
    M --> CD["CheckDetector 将军判定"]
    M --> CM["CheckmateDetector 胜负判定"]
    C --> T["GameTimer 计时更新"]
    C --> V2["BoardPanel.repaint / JLabel 刷新"]
```

---

## 4. 按评分标准逐项讲解

以下严格对照《Project_Evaluation_Sheet_中文.pdf》中的评分项，逐条说明**实现路径**（文件 → 类 → 方法）与**调用方法链条**。

---

### Task 1 游戏初始化（10 分）

| 评分项 | 实现位置 | 说明 |
|---|---|---|
| ✅ 正确开始游戏 | `Main.openGame()` | 创建 `Board` + `ChessFrame` + `ChessController`，点击「开始对局」后才 `gameTimer.start()` |
| ✅ 正确绘制棋盘（界河/九宫/初始棋子） | `BoardPanel.drawBoard()`、`Board.initializePieces()` | 自绘网格、九宫对角线、楚河汉界文字；红方在下（行 6~9），黑方在上（行 0~3） |
| ✅ 正确显示游戏状态 | `ChessController.updateStatus()` | 状态栏显示「当前玩家：红方/黑方」 |
| ✅ 可重新开始（不重跑代码） | `ChessController.startOrRestartGame()` / `restartGame()` | 「开始对局」按钮首次点击开始，之后变「重新开始」 |
| ✅ 正确显示当前玩家 | `StatusText.currentPlayer()` | 被将军时附加「（被将军！）」 |
| ✅ 游戏运行顺畅 | Swing EDT + `Timer` | 所有 UI 更新在事件分发线程，绘制用双缓冲 `JPanel` |

#### 实现路径与调用链

**启动 → 开局：**

```text
Main.main()
  └─ SwingUtilities.invokeLater(...)
       └─ new UserStore("users.txt")                    // 读取已注册用户
       └─ new LoginFrame(store, Main::openStartScreen)  // 登录/注册/游客
             └─ 成功后 onSuccess.accept(username)
                  └─ Main.openStartScreen(username)
                       └─ new StartFrame(username)       // 主菜单
                            └─ 「开始对局」按钮
                                 └─ Main.openGame(username)
                                      ├─ new Board()                 // 摆放初始棋子
                                      ├─ new ChessFrame(board, name) // 构建窗口/棋盘面板
                                      ├─ new ChessController(...)    // 绑定所有组件
                                      └─ setVisible(true)
```

**初始化棋盘：**

```text
new Board()
  └─ Board.initializePieces()
       ├─ pieces[9][0..8] = 红方 车马相仕帅仕相马车
       ├─ pieces[7][1]/[7][7] = 红炮
       ├─ pieces[6][0,2,4,6,8] = 红兵
       ├─ pieces[0][0..8] = 黑方 车马象士将士象马车
       ├─ pieces[2][1]/[2][7] = 黑炮
       └─ pieces[3][0,2,4,6,8] = 黑卒
```

初始棋盘（`row` 0 在上为黑方，`row` 9 在下为红方）：

```text
    col:  0     1     2     3     4     5     6     7     8
row 0    [车]  [马]  [象]  [士]  [将]  [士]  [象]  [马]  [车]     ← 黑方
row 1     ·     ·     ·     ·     ·     ·     ·     ·     ·
row 2     ·   [炮]    ·     ·     ·     ·     ·   [炮]    ·
row 3   [卒]    ·   [卒]    ·   [卒]    ·   [卒]    ·   [卒]
row 4     ·     ·     ·     ·     ·     ·     ·     ·     ·     ← 楚河
row 5     ·     ·     ·     ·     ·     ·     ·     ·     ·     ← 汉界
row 6   [兵]    ·   [兵]    ·   [兵]    ·   [兵]    ·   [兵]
row 7     ·   [炮]    ·     ·     ·     ·     ·   [炮]    ·
row 8     ·     ·     ·     ·     ·     ·     ·     ·     ·
row 9    [车]  [马]  [相]  [仕]  [帅]  [仕]  [相]  [马]  [车]     ← 红方
```

**重新开始：**

```text
「重新开始」按钮
  └─ ChessController.startOrRestartGame()
       ├─ 首次：started=true → 按钮改「重新开始」→ gameTimer.start()
       └─ 之后：restartGame()
            ├─ board.reset()               // 清空 + 重新摆棋 + 清历史/悔棋栈
            ├─ clearSelection()            // 取消选中
            ├─ boardPanel.clearCheck()     // 停止将军闪烁
            ├─ gameEnded=false; paused=false
            ├─ gameTimer.restart()         // 双方时间复位、红方重新计时
            └─ updateStatus()              // 显示「当前玩家：红方」
```

---

### Task 2 多用户登录（15 分）

| 评分项 | 实现位置 | 说明 |
|---|---|---|
| ✅ 登录界面 + 密码验证 | `LoginFrame` + `UserStore.login()` | 密码以 SHA-256 摘要比对 |
| ✅ 游客模式无需登录、无法存档 | `LoginFrame` 游客按钮 + `GamePersistenceUI` 校验 `LoginFrame.isGuest` | 游客进入主菜单但存/读档会弹窗拒绝 |
| ✅ 注册（用户名重复不可注册） | `RegisterDialog` + `UserStore.register()` | `users.containsKey(username)` 防重复 |
| ✅ 退出后重新运行仍可登录 | `UserStore.save()` 写回 `users.txt`，启动时 `load()` | 持久化到根目录 `users.txt` |

#### 实现路径与调用链

```mermaid
sequenceDiagram
    participant U as 用户
    participant LF as LoginFrame
    participant RD as RegisterDialog
    participant US as UserStore
    participant F as users.txt

    U->>LF: 输入用户名/密码点「注册」
    LF->>RD: new RegisterDialog(store, onSuccess)
    U->>RD: 填用户名 + 两次密码
    RD->>US: register(username, password)
    US->>US: containsKey 查重 + hash(SHA-256)
    US->>F: save() 写 "用户名:密码摘要"
    RD-->>LF: onSuccess.accept(username)
    LF-->>Main: onSuccess 回调打开主菜单

    U->>LF: 下次启动输入账号点「登录」
    LF->>US: login(username, password)
    US->>F: load() 已读取用户表
    US-->>LF: true/false
    LF-->>Main: 校验通过打开主菜单
```

**关键实现细节：**

- 密码**不落明文**：`UserStore.hash()` 使用 `MessageDigest.getInstance("SHA-256")` 生成十六进制摘要，`users.txt` 中只保存摘要。
- `users.txt` 格式：每行 `用户名:密码摘要`（`:` 分隔），启动时 `load()` 解析；读文件失败时按空用户表处理，不影响游客模式进入。
- `LoginFrame.isGuest` 与 `LoginFrame.userName` 是两个静态字段：前者决定能否存读档，后者写入存档表示归属。

---

### Task 3 存读档（15 分）

| 评分项 | 实现位置 | 说明 |
|---|---|---|
| ✅ 登录用户可存读档 | `GamePersistenceUI.saveGame()/loadGame()` + `GameStore` | 通过 `JFileChooser` 选择 `.txt` 文件 |
| ✅ 存档可覆盖 | `JFileChooser.showSaveDialog` + 默认文件名 | 选择已有文件即可覆盖 |
| ✅ 存档含棋子位置、回合等信息 | `GameStore.save()` | 写入 `TURN`、10 行 `ROW`、`HISTORY` |
| ✅ 损坏存档不崩溃 | `GameStore.load()` 全量校验 | 表头/用户名/回合/棋盘/棋子名/数量/历史逐项校验，异常弹窗提示 |
| ✅ 只能读自己的存档 | `GameStore.load()` 校验 `Name` 行 | 存档内 `Name` 必须等于当前 `LoginFrame.userName` |

#### 实现路径与调用链

**保存：**

```text
「保存对局」按钮
  └─ ChessController.saveGame()
       └─ GamePersistenceUI.saveGame(board, boardPanel)
            ├─ 游客校验（isGuest == true → 弹窗拒绝，直接 return）
            ├─ JFileChooser 选择文件（自动补全 .txt）
            └─ new GameStore().save(board, file)
                 ├─ 写表头 "#XQSAVE1"
                 ├─ 写 "Name" + LoginFrame.userName
                 ├─ 写 "TURN R|B"
                 ├─ 写 10 行 "ROW R车 B马 ..."（空位为 "--"）
                 └─ 写 "HISTORY n" + 每条 7 字段走棋记录
```

**读取：**

```text
「读取对局」按钮
  └─ ChessController.loadGame()
       └─ GamePersistenceUI.loadGame(board, boardPanel, afterLoad)
            ├─ 游客校验
            ├─ JFileChooser 选择文件
            └─ new GameStore().load(board, file)
                 ├─ 校验表头 / 用户名 / TURN
                 ├─ 校验 10×9 棋盘编码 + 双方将帅各 1 枚 + 每方 ≤15 子
                 ├─ 校验 HISTORY 条数与每条 7 字段合法性
                 ├─ 全部通过后：
                 │    board.clearPieces()
                 │    board.setPieceAt(...)        // 恢复棋子
                 │    board.restoreHistory(records) // 恢复历史 + 重建悔棋栈
                 │    board.setTurn(redTurn)
                 │    board.resetGameState()
                 └─ 异常抛 SaveFormatException/IOException
            ├─ afterLoad.run()  // 刷新选中/上一步/将军特效/状态
            └─ 弹窗「读取成功」
```

> **关键设计**：`GameStore.load()` 先在一个临时 `Piece[][]` 中解析校验，**全部通过后才写入 `Board`**。因此即使读入的是损坏文件，也绝不会破坏当前正在进行的对局，程序不报错不崩溃。

---

### Task 4 游戏运行（30 分）

这是评分权重最高的部分，核心逻辑分布在 `model` 包。

#### 4.1 走子总流程（调用方法链条）

```mermaid
flowchart TD
    A["用户点击棋盘交叉点"] --> B["BoardPanel.getIntersectionAt(x,y)"]
    B --> C["ChessController.mouseClicked"]
    C --> D["handleClick(row,col)"]
    D --> E{"未开局/已结束/暂停?"}
    E -- 是 --> Z["直接忽略"]
    E -- 否 --> F{"是否已有选中棋子?"}
    F -- 否 --> G["select() 选中该子"]
    F -- 是 --> H{"点击己方另一子?"}
    H -- 是 --> G
    H -- 否 --> I["board.tryMove(fromRow,fromCol,toRow,toCol)"]
    I --> J["MoveValidator.resolveMove() 预检"]
    J --> K{"局部走法合法?"}
    K -- 否 --> Z2["返回 ILLEGAL，保留选中"]
    K -- 是 --> L{"目标是对方将/帅?"}
    L -- 是 --> M["吃将获胜：设置 RED_WIN/BLACK_WIN"]
    L -- 否 --> N["试走一步"]
    N --> O{"走后己方被将军?"}
    O -- 是 --> P["回滚，返回 SELF_CHECK，弹窗提示"]
    O -- 否 --> Q["记录历史 + 悔棋栈 + 切换回合"]
    Q --> R{"对方无任何合法走法?"}
    R -- 是 --> S["绝杀(被将军)/困毙(未将军)判负"]
    R -- 否 --> T["SUCCESS：刷新状态/上一步/特效/计时"]
```

对应的代码调用链：

```text
BoardPanel.mouseClicked（由 ChessController 监听）
  └─ ChessController.mouseClicked(event)
       └─ ChessController.handleClick(row, col)
            └─ Board.tryMove(fromRow, fromCol, toRow, toCol)
                 ├─ MoveValidator.resolveMove(...)     // ① 走法预检
                 │    ├─ 状态/边界/同点/无子/回合/友方占用检查
                 │    └─ piece.canMove(board, ...)     // ② 七种棋子各自规则
                 ├─ 吃将分支：gameState = RED_WIN/BLACK_WIN
                 ├─ 试走 + CheckDetector.isInCheck()  // ③ 不能送将
                 ├─ undoStack.push(UndoEntry)          // ④ 记录悔棋
                 ├─ history.add(MoveRecord)            // ⑤ 记录历史
                 ├─ turn = !turn                       // ⑥ 切换回合
                 └─ CheckmateDetector.hasAnyLegalMove() // ⑦ 绝杀/困毙
            └─ 返回 SUCCESS 后：
                 ├─ clearSelection()
                 ├─ updateStatus()        // StatusText.currentPlayer
                 ├─ updateLastMoveLabel() // StatusText.lastMove
                 ├─ updateCheckEffect()   // 被将军闪烁
                 └─ gameTimer.onMoveCompleted()
```

#### 4.2 七种棋子走法规则详解

所有棋子都继承抽象类 `Piece`，重写 `canMove(Board, fromRow, fromCol, toRow, toCol)`。`Board` 用 `Piece[][]` 数组存子，`null` 表示空位。

| 棋子 | 类 | 规则实现要点 |
|---|---|---|
| 车 | `ChariotPiece` | 同横/竖线；沿路径逐格检查，中间有子即阻挡（**直线无障碍**） |
| 马 | `HorsePiece` | 行 2 列 1 或 行 1 列 2（日字）；取起终中点作“马腿”，有子则蹩脚 |
| 炮 | `CannonPiece` | 直走时路径 0 子；吃子时路径上**恰好 1 个炮架** |
| 仕/士 | `AdvisorPiece` | 行列各变化 1（斜走一步）；列 3~5；红方行 7~9，黑方行 0~2（九宫内） |
| 相/象 | `ElephantPiece` | 行列各变化 2（田字）；不能过河（红行 5~9，黑行 0~4）；象眼（中点）无子 |
| 将/帅 | `GeneralPiece` | 曼哈顿距离 == 1（直线一步）；列 3~5；己方九宫内 |
| 兵/卒 | `SoldierPiece` | 一步；红向上（`toRow-fromRow<=0`）黑向下；未过河只能直走，过河后可横走，**不可后退** |

**棋子走法调用链（以“马”为例）：**

```text
Board.tryMove(...)
  └─ MoveValidator.resolveMove(...)          // 先做通用预检
       └─ piece.canMove(board, fromRow, fromCol, toRow, toCol)
            └─ HorsePiece.canMove(...)
                 ├─ dr=abs(toRow-fromRow), dc=abs(toCol-fromCol)
                 ├─ 校验 (dr==2 && dc==1) || (dr==1 && dc==2)
                 ├─ 计算马腿：dr==2 时 (toRow+fromRow)/2，否则 (toCol+fromCol)/2
                 └─ 马腿有子 → return false
```

#### 4.3 将军（Check）判定

`CheckDetector.isInCheck(Board, isRed)` 做两件事：

1. **普通将军**：遍历棋盘上所有敌方棋子，只要任意一枚能 `canMove` 到己方将/帅位置，即为被将军。
2. **将帅照面**：双方将/帅同列且中间无子 → 也判被将军（对应规则“将帅不得照面”）。

```text
Board.isCheck()                        // 当前行动方是否被将军
  └─ CheckDetector.isInCheck(this, turn)
       ├─ findGeneral(isRed) 定位己方将/帅
       ├─ 遍历敌方棋子，任一 canMove 到将帅位置 → true
       └─ 将帅照面检查（同列 + 中间无子）→ true
```

#### 4.4 不能“送将”（走后己方被将军）

`Board.tryMove()` 在真正落子前先**试走**，再调 `CheckDetector.isInCheck(this, piece.isRed())`：

- 若走后己方将帅被将军 → 撤销试走（把子和被吃子放回原位），返回 `MoveResult.SELF_CHECK`；
- 控制器收到 `SELF_CHECK` 后弹窗「你正在被将军，必须先解除将军！」并**保留选中**，让玩家重选落点。

#### 4.5 绝杀（将死）与困毙

每次成功走子并切换回合后，`Board.tryMove()` 调用 `CheckmateDetector.hasAnyLegalMove(board)`：

- 遍历当前行动方每一枚棋子、每一个目标点，做**无副作用试走**（`isMoveSafe`），判断是否存在“走法合法且走后己方将帅安全”的着法；
- 若**一个都没有**：`endReason = 被将军 ? "绝杀" : "困毙"`，当前行动方判负，对方获胜。

```text
Board.tryMove(...) 成功走子并 turn=!turn 后
  └─ CheckmateDetector.hasAnyLegalMove(board)
       └─ 双重循环遍历己方每子每个目标点
            └─ isMoveSafe(...)：piece.canMove + 试走 + CheckDetector 安全
                 └─ 存在任一 → true；否则 false
```

#### 4.6 吃子 / 认输 / 和棋 / 上一步显示

| 评分项 | 实现位置 | 调用链 |
|---|---|---|
| 吃子 | `Board.tryMove()` | 目标点有敌子 → 覆盖；被吃子记入 `UndoEntry.captured` 与 `MoveRecord.capturedName` |
| 认输 | `ChessController.giveUp()` | 当前回合方认输 → `endGame("对方认输")` |
| 和棋 | `ChessController.offerDraw()` | 弹出确认框，双方同意 → `endGame("双方和棋")` |
| 上一步显示 | `StatusText.lastMove()` | 取 `history` 最后一条，格式 `上一步：马 A1 -> C2（吃掉车）` |

**上一步显示坐标换算：** 内部坐标 `(row,col)` 转换为界面习惯 `列字母 A-I + 行号 1-10`：

```java
String.format("上一步：%s %c%d -> %c%d",
    last.pieceName,
    'A' + last.fromCol, Board.ROWS - last.fromRow,   // col→字母, row→行号
    'A' + last.toCol,   Board.ROWS - last.toRow);
```

#### 4.7 对局结束状态机

`Board.GameState` 枚举：`PLAYING / RED_WIN / BLACK_WIN / DRAW`，配合 `endReason`（`绝杀`/`困毙`/`吃掉对方将帅`）。

```mermaid
stateDiagram-v2
    [*] --> PLAYING: new Board / reset
    PLAYING --> RED_WIN: 黑方无合法走法(绝杀/困毙) / 黑超时 / 黑认输 / 红吃黑将
    PLAYING --> BLACK_WIN: 红方无合法走法(绝杀/困毙) / 红超时 / 红认输 / 黑吃红将
    PLAYING --> DRAW: 双方同意和棋
    RED_WIN --> PLAYING: restartGame / 读档
    BLACK_WIN --> PLAYING: restartGame / 读档
    DRAW --> PLAYING: restartGame / 读档
```

> 结束后棋盘被锁定（`gameEnded=true`），不再响应走子；点击「重新开始」才可重开。

---

### Task 5 图形化界面（10 分）

| 评分项 | 实现位置 | 说明 |
|---|---|---|
| ✅ 图形界面显示游戏 | `ChessFrame` + `BoardPanel` | 自绘棋盘与棋子，`repaint()` 刷新 |
| ✅ 点击棋子移动 | `ChessController extends MouseAdapter` | `BoardPanel.addMouseListener(controller)`，坐标反算交叉点 |
| ✅ 无需命令行交互 | 全程 Swing | 所有输入输出都是窗口/弹窗 |
| ✅ 界面显示无异常 | 防偏移固定尺寸、布局管理器 | 状态栏标签按最长文本预置宽度，避免文本变长导致棋盘跳动 |

**点击坐标反算（关键实现）：**

```text
鼠标点击
  └─ ChessController.mouseClicked(event)
       └─ BoardPanel.getIntersectionAt(x, y)
            ├─ col = round((x - MARGIN) / CELL_SIZE)
            ├─ row = round((y - MARGIN) / CELL_SIZE)
            ├─ 越界 → 返回 null
            ├─ 计算到最近交叉点距离，超过 HIT_RADIUS → 返回 null
            └─ 返回 new Point(col, row)
```

> 注意 `getIntersectionAt` 返回的 `Point` 以 `(col, row)` 存储，控制器再调 `handleClick(position.y, position.x)` 转回 `(row, col)`，保证模型层始终用 `(row, col)`。

---

### Task 6 / Advanced 高级功能

评分表允许的高级功能中，本项目实现了以下多项（均已完整集成到对局流程）：

#### 6.1 悔棋（Undo）⭐

悔棋由 **`Board` 的 `UndoEntry` 栈** + **`GameTimer` 的时间回退**共同完成。

**数据结构：**

```java
// Board 内部类
private static final class UndoEntry {
    final int fromRow, fromCol, toRow, toCol;
    final Piece moved;    // 走动的棋子
    final Piece captured; // 被吃的棋子，null 表示未吃子
}
private final Deque<UndoEntry> undoStack = new ArrayDeque<>();
```

**调用链：**

```text
「悔棋」按钮
  └─ ChessController.undoMove()
       ├─ 未开始/已结束/暂停 → 直接忽略
       └─ Board.undoMove()
            ├─ undoStack 空 → return false → 弹窗「当前没有可悔的棋步」
            ├─ UndoEntry entry = undoStack.pop()
            ├─ pieces[toRow][toCol] = entry.captured   // 恢复被吃子
            ├─ pieces[fromRow][fromCol] = entry.moved  // 放回原位置
            ├─ history.remove(size-1)                  // 移除最后一条历史
            ├─ turn = entry.moved.isRed()              // 回到该走子方
            ├─ gameState = PLAYING; endReason = null   // 恢复对局状态
            └─ return true
       └─ 成功后：
            ├─ clearSelection()
            ├─ updateStatus()
            ├─ updateLastMoveLabel()
            ├─ updateCheckEffect()
            └─ gameTimer.onMoveUndone()   // 收回 +5 秒并换回计时方
```

**悔棋的时间回退**（`GameTimer.onMoveUndone()`）：

```java
redToMove = !redToMove;                       // 回到上一手走子方
moveElapsedMs = 0;
if (redToMove) redBankMs = max(0, redBankMs - INCREMENT_MS);   // 收回 5 秒加成
else           blackBankMs = max(0, blackBankMs - INCREMENT_MS);
```

> 读档时 `Board.restoreHistory()` 会根据历史记录**重建** `undoStack`，因此读档后依然可以继续悔棋。

#### 6.2 计时器（Timer）⭐

`GameTimer` 用 `javax.swing.Timer`（100ms 一个 tick）实现**每方总时限 + 每步限时 + 步时加成**：

| 规则 | 常量 | 值 |
|---|---|---|
| 每方总时间 | `TOTAL_BANK_MS` | 25 分钟 |
| 每步限时 | `MOVE_LIMIT_MS` | 1 分钟 |
| 每走一步加成 | `INCREMENT_MS` | +5 秒 |
| 读秒提示阈值 | `COUNTDOWN_MS` | ≤ 30 秒 |
| Tick 间隔 | `TICK_MS` | 100 ms |

**调用链：**

```text
gameTimer.start()                       // 开局（第一次点「开始对局」）
  └─ running=true; lastTickAt=now; ticker.start()

ticker 每 100ms 触发一次
  └─ GameTimer.tick()
       ├─ advance(now - lastTickAt)
       │    ├─ 当前方 bankMs 扣减 delta
       │    ├─ moveElapsedMs 累加
       │    └─ bank 耗尽 或 步时超限 → stopClock + listener.onTimeout(redToMove)
       └─ listener.onTick() → ChessController.refreshTimerLabel()

走子成功
  └─ GameTimer.onMoveCompleted()
       ├─ 当前方 bank += 5s
       ├─ moveElapsedMs = 0
       └─ redToMove = !redToMove   // 换对方计时

暂停/继续
  ├─ pause()  → ticker.stop()，冻结计时
  └─ resume() → lastTickAt=now, ticker.start()
```

**超时判负：**

```text
GameTimer.advance() 检测超时
  └─ listener.onTimeout(redTimedOut)
       └─ ChessController.handleTimeout(redTimedOut)
            └─ endGame(winner + "获胜（超时）", ...)
                 ├─ gameEnded = true
                 ├─ gameTimer.stopClock()
                 └─ 弹窗宣布胜负
```

**界面呈现**：`timerLabel` 显示 `▶ 红方 25:00　黑方 25:00`，`▶` 标记正在计时的一方；暂停显示「（暂停）」，总时间 ≤30 秒显示「（读秒）」且标签文字变红。

#### 6.3 界面美化（UI Beautification）⭐

- **主菜单 `StartFrame`**：曜石黑渐变背景、金色标题、自绘对称渐隐金线 + 中心菱形纹样、扁平化悬停变色按钮、回车键直接开始。
- **对局窗口 `ChessFrame`**：自绘 `StyledButton` 圆角渐变按钮（普通键深底金字 / 主键金底深字），悬停/按压有明暗反馈；1px 圆角描边 `RoundedBorder`。
- **棋子 `BoardPanel.drawModernPiece()`**：柔和落影 + 哑光对角渐变 + 顶部柔光 + 金属细环 + 深色收边；红方胭脂红配香槟金环，黑方曜石黑配钛银环。
- **棋盘 `BoardPanel.drawBoard()`**：木质底色、棕褐网格、九宫对角线、楚河汉界衬线大字。
- **防抖动**：状态栏标签按最长可能文本预置 `PreferredSize`，将军/读秒/终局提示变长时棋盘不偏移。

```text
ChessFrame 构造
  ├─ styledButton(text, primary)  → new StyledButton(...)
  │    └─ paintComponent() 自绘渐变圆角
  └─ BoardPanel.paintComponent()
       ├─ drawBoard(g)   // 网格 + 九宫 + 楚河汉界
       └─ drawPieces(g)  // 每枚棋子 drawModernPiece + 文字
```

#### 6.4 被将军红圈闪烁特效

被将军时，`ChessController.updateCheckEffect()` 定位当前行动方将/帅，调用 `BoardPanel.showCheck(row,col)`：

```text
updateCheckEffect()
  └─ board.isCheck() 为 true
       └─ board.findGeneral(board.isRedTurn())
            └─ boardPanel.showCheck(row, col)
                 └─ checkTimer = Timer(350ms)：checkFlashVisible 翻转 + repaint()
                      └─ drawPieces() 中在将/帅位置画红色粗圈（闪烁）
```

#### 6.5 上一步文字显示（高级/规范项）

`StatusText.lastMove()` 从 `history` 取最后一条 `MoveRecord`，输出 `上一步：马 A1 -> C2（吃掉车）`，配合吃子信息。

#### 6.6 认输 / 求和（规范项 + 高级交互）

```text
「认输」→ ChessController.giveUp()
  └─ 当前回合方认输 → endGame(对方获胜（认输）)

「求和」→ ChessController.offerDraw()
  └─ JOptionPane.showConfirmDialog「对方请求和棋，是否同意？」
       ├─ 同意 → endGame(双方和棋)
       └─ 拒绝 → 继续对局
```

#### 6.7 存档格式完整性校验（高级健壮性）

`GameStore.load()` 逐层校验（详见 Task 3），任何格式/内容错误都抛 `SaveFormatException`，由 `GamePersistenceUI` 弹窗「存档无效」，**不崩溃、不影响当前局面**。

---

## 5. 关键调用链条汇总（时序图）

### 5.1 完整启动流程

```mermaid
sequenceDiagram
    participant M as Main
    participant LF as LoginFrame
    participant US as UserStore
    participant SF as StartFrame
    participant CF as ChessFrame
    participant CC as ChessController
    participant B as Board

    M->>US: new UserStore("users.txt") → load()
    M->>LF: new LoginFrame(store, Main::openStartScreen)
    LF-->>M: 登录/注册/游客成功 → onSuccess.accept(username)
    M->>SF: openStartScreen(username)
    SF-->>M: 点击「开始对局」
    M->>B: new Board() → initializePieces()
    M->>CF: new ChessFrame(board, username)
    M->>CC: new ChessController(board, panel, labels, buttons)
    M->>CF: 绑定各按钮 ActionListener 到 CC
    CF-->>M: setVisible(true)
```

### 5.2 一次合法走子（含将军/绝杀判定）

```mermaid
sequenceDiagram
    participant U as 用户
    participant BP as BoardPanel
    participant CC as ChessController
    participant B as Board
    participant MV as MoveValidator
    participant CD as CheckDetector
    participant CM as CheckmateDetector
    participant T as GameTimer

    U->>BP: 点击起点棋子（选中）
    BP->>CC: mouseClicked → handleClick → select()
    U->>BP: 点击目标交叉点
    BP->>CC: getIntersectionAt → handleClick(row,col)
    CC->>B: tryMove(from,to)
    B->>MV: resolveMove() 预检 + piece.canMove()
    MV-->>B: 返回合法棋子
    B->>B: 试走一步
    B->>CD: isInCheck(己方) → 送将检查
    CD-->>B: false（安全）
    B->>B: 记录 history + undoStack，turn 切换
    B->>CM: hasAnyLegalMove(对方)
    CM-->>B: true（对方还能走）→ PLAYING
    B-->>CC: MoveResult.SUCCESS
    CC->>CC: clearSelection + updateStatus + updateLastMoveLabel + updateCheckEffect
    CC->>T: onMoveCompleted()（+5s、换方计时）
    CC->>BP: repaint()
```

### 5.3 悔棋时序

```mermaid
sequenceDiagram
    participant U as 用户
    participant CC as ChessController
    participant B as Board
    participant T as GameTimer
    participant BP as BoardPanel

    U->>CC: 点击「悔棋」
    CC->>B: undoMove()
    B->>B: pop UndoEntry，恢复 moved/captured，删历史，turn 回退
    B-->>CC: true
    CC->>T: onMoveUndone()（收回 5s、换回计时方）
    CC->>CC: clearSelection/updateStatus/updateLastMoveLabel/updateCheckEffect
    CC->>BP: repaint()
```

### 5.4 存读档时序

```mermaid
sequenceDiagram
    participant U as 用户
    participant CC as ChessController
    participant UI as GamePersistenceUI
    participant GS as GameStore
    participant B as Board
    participant F as 文件

    U->>CC: 点击「保存对局」
    CC->>UI: saveGame(board, panel)
    UI->>UI: 游客校验 + JFileChooser
    UI->>GS: save(board, file)
    GS->>F: 写 #XQSAVE1/Name/TURN/ROW×10/HISTORY
    UI-->>U: 弹窗「保存成功」

    U->>CC: 点击「读取对局」
    CC->>UI: loadGame(board, panel, afterLoad)
    UI->>GS: load(board, file)
    GS->>F: 读取并逐项校验
    GS->>B: 校验通过 → clearPieces/setPieceAt/restoreHistory/setTurn/resetGameState
    UI->>CC: afterLoad.run()
    UI-->>U: 弹窗「读取成功」
```

---

## 6. 存档文件格式

存档为 UTF-8 文本文件（`.txt`），示例：

```text
#XQSAVE1
Nameadmin
TURN R
ROW R车 R马 R相 R仕 R帅 R仕 R相 R马 R车
ROW -- -- -- -- -- -- -- -- --
ROW -- R炮 -- -- -- -- -- R炮 --
ROW R兵 -- R兵 -- R兵 -- R兵 -- R兵
ROW -- -- -- -- -- -- -- -- --
ROW -- -- -- -- -- -- -- -- --
ROW B卒 -- B卒 -- B卒 -- B卒 -- B卒
ROW -- B炮 -- -- -- -- -- B炮 --
ROW -- -- -- -- -- -- -- -- --
ROW B车 B马 B象 B士 B将 B士 B象 B马 B车
HISTORY 2
9,1,7,2,1,马,--
7,7,4,7,0,炮,R兵
```

- `#XQSAVE1`：版本表头。
- `Name<用户名>`：归属校验，保证用户只能读自己的存档。
- `TURN R|B`：当前回合。
- `ROW` 共 10 行 × 9 列：`R`/`B` + 棋子名，空位为 `--`。
- `HISTORY n` 后跟 n 条走棋记录，每条 7 字段：`fromRow,fromCol,toRow,toCol,走子方(1红0黑),棋子名,被吃子名(--表示未吃)`。

---

## 7. 项目文件清单

```text
src/main/java/edu/sustech/xiangqi/
├── Main.java                            # 入口 + 窗口串联
├── model/
│   ├── Board.java                       # 棋盘/走子/悔棋/状态机
│   ├── Piece.java                       # 棋子抽象类
│   ├── PieceFactory.java                # 按名创建棋子（读档/悔棋共用）
│   ├── MoveValidator.java               # 走法预检
│   ├── MoveRecord.java                  # 走棋历史记录
│   ├── MoveResult.java                  # 走子结果枚举
│   ├── CheckDetector.java               # 将军/照面判定
│   ├── CheckmateDetector.java           # 绝杀/困毙判定
│   └── Pieces/
│       ├── GeneralPiece.java            # 将/帅
│       ├── AdvisorPiece.java            # 仕/士
│       ├── ElephantPiece.java           # 相/象
│       ├── HorsePiece.java              # 马
│       ├── ChariotPiece.java            # 车
│       ├── CannonPiece.java             # 炮
│       └── SoldierPiece.java            # 兵/卒
├── controller/
│   ├── ChessController.java             # 鼠标/按钮控制核心
│   ├── SelectionState.java              # 选中状态
│   ├── StatusText.java                  # 状态栏/上一步文案
│   └── GamePersistenceUI.java           # 存读档界面交互
├── view/
│   ├── LoginFrame.java                  # 登录窗口
│   ├── RegisterDialog.java              # 注册对话框
│   ├── StartFrame.java                  # 主菜单
│   ├── ChessFrame.java                  # 对局窗口（自绘按钮）
│   └── BoardPanel.java                  # 棋盘/棋子绘制
├── user/UserStore.java                  # 用户注册/登录/SHA-256 持久化
├── save/GameStore.java                  # 对局存档/读档/校验
└── timer/GameTimer.java                 # 双方限时/步时/超时判负
```

---

> **项目说明**：本项目在 Demo 基础上独立实现了图形界面、完整规则引擎与多项高级功能；所有源码注释均为中文，逻辑按 Model/View/Controller 分层组织，便于阅读与二次开发。
