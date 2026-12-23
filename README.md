# FXBot 2026 · FRC 12363 LEOMOTIVE

> 中文 | [English](README.en.md)

FXBot 是 FRC 12363 LEOMOTIVE 自主设计的 2026 机器人，控制代码基于 WPILib 2026：差速底盘 + 吸球/送球/射球机构，可在 Elastic 选择 Xbox 或 PS4 手柄操控。

**机械设计 CAD**：[在 Onshape 中查看](https://cad.onshape.com/documents/bd5f2cc53581d5e8346058a0/w/76e968024303d50f88e41322/e/9c4f1781ea0f116bea197ff7)

## 功能

- **差速底盘**：左右 TalonFX 速度闭环，最大线速度 3 m/s、最大转向 1 rot/s；摇杆输入经 0.06 死区与 SlewRateLimiter 平滑
- **自动程序**：Elastic 可选 `None`、`Hub Front Shot`、`Hub Corner Shot` 或 `Custom`；两个 Hub 预设对应贴 Hub 正面与贴角斜射站位（固定前进 1.0 m / 25 rot/s、前进 1.3 m / 26.5 rot/s），`Custom` 可按所选方向、距离（默认后退 1.8 m）和独立自动转速自由调参发射
- **停止控制**：Elastic 提供自动专用 A-Stop 与全局 E-Stop 软件停止按钮
- **吸球**：按住 LT / L2，吸球辊向内、送球轮反向转动
- **吐球**：按住 LB / L1，吸球辊与送球轮反向吐出
- **射球**：按住 RT / R2，吸球辊与飞轮启动（目标默认 30 rot/s，可通过 Elastic 调整 0–45 rot/s）；飞轮进入 ±3 rot/s 容差后才开始送球
- **刹车**：按住 A / Cross，左右驱动进入 StaticBrake

## 控制映射

手柄端口为 0，默认 Xbox 布局，可在 Elastic 的 **Controller Layout** 中切换为 PS4；两种布局的功能位置保持一致。前后与转向摇杆使用 0.06 死区过滤静止漂移，超出死区后连续映射；自动程序不读取手柄摇杆。

| 动作 | Xbox | PS4 |
| --- | --- | --- |
| 前进 / 后退 | 左摇杆 Y 轴 | 左摇杆 Y 轴 |
| 左转 / 右转 | 右摇杆 X 轴 | 右摇杆 X 轴 |
| 射球（吸球 + 飞轮，到速后送球） | RT（> 0.1） | R2（> 0.1） |
| 吸球（且射球未按下） | LT（> 0.1） | L2（> 0.1） |
| 吐球（且射球未按下） | LB | L1 |
| 刹车 | A | Cross（×） |

## CAN 映射

| CAN ID | 设备 | 用途 |
| --- | --- | --- |
| 0 | TalonFX | 左驱动 |
| 1 | TalonFX | 右驱动 |
| 2 | TalonFX | 吸球辊 |
| 3 | TalonFX | 送球轮 |
| 4 | TalonFX | 射球飞轮 |

## 关键参数

| 参数 | 值 |
| --- | --- |
| 轮距 | 66.4 cm |
| 轮半径 | 7.5 cm |
| 驱动齿轮比 | 74:8 |
| 射球齿轮比 | 35:20 |
| 最大线速度 | 3 m/s |
| 最大角速度 | 1 rot/s |
| 飞轮目标转速 | 默认 30 rot/s；Elastic 可调 0–45 rot/s（容差 ±3 rot/s） |

## Elastic 设置

布局文件为 `src/main/deploy/elastic-layout-1223.json`。在 Elastic 中选择 **File → Open Layout** 打开该文件；机器人程序也通过 5800 端口提供部署目录，可在连接机器人后选择 **File → Load Layout From Robot → elastic-layout-1223**。

手工编辑布局时，控件的 `x`、`y`、`width`、`height` 以及滑条的 `min_value`、`max_value` 必须使用 JSON 浮点数（例如 `128.0`），以兼容 Elastic 2026.1.1 的解析方式。

所有控件位于同一个 **Control** 页签：

- **A-Stop**：自动阶段软件停止按钮。触发后取消本次自动命令，并在整个自动阶段持续停止底盘和射球机构；离开自动或重新初始化自动时复位。
- **E-Stop**：全局软件停止按钮。触发后取消所有命令、停止命令调度并持续停止全部机构输出；再次点击解除。Driver Station 的硬件禁用仍由 Driver Station 自身执行。
- **Auto Selector**：`None`（默认）、`Hub Front Shot`、`Hub Corner Shot` 或 `Custom`。
- **Controller Layout**：`Xbox`（默认）或 `PS4`；切换手动驾驶的摇杆、扳机与按钮映射，不影响自动程序。
- **Direction**：`Backward`（默认）或 `Forward`；仅供 `Custom` 使用，距离滑条设置正数米数，方向选择决定其行驶符号，两个 Hub 预设固定前进、不读取此项。
- **Drive Distance**：0–2.4 m，刻度标签间隔 0.1 m，拖动连续取值、松开生效，默认 1.8 m；在 `Custom` 行驶命令初始化时读取，两个 Hub 预设不读取此项。
- **Auto Target Speed**：`Custom` 专用自动射球目标速度，0–45 rot/s，刻度标签间隔 5 rot/s，拖动连续取值、松开生效，默认 45 rot/s。开始射球时读取一次并在本次射球中保持固定；手动速度滑条不会影响自动，两个 Hub 预设也不读取此项。
- **Manual Target Speed**：手动射球目标速度，0–45 rot/s（刻度标签间隔 5 rot/s，拖动连续取值、松开生效），默认 30 rot/s；不影响任何自动射球转速。
- **Anti-Jam**：防卡开关，首次运行时默认关闭。开启后，射球首次到速前暂停吸球并反向送球；到速后恢复正常射球。之后若飞轮掉速，则停止吸球和送球，不会持续定时正反转。手动与自动射球共用此开关。
- **零目标保护**：目标为 0 rot/s 时，射球命令停止吸球和送球；正目标下，飞轮必须实际正向转动并进入容差才会开始送球。
- **Hub Front Shot**：机器人正对 Hub、贴着 Hub 摆放时使用。固定 `Forward` 前进 1.0 m，随后以固定 25 rot/s 执行 2 秒射球窗口；行驶有 8 秒超时兜底，超时停止行驶后继续射球。不读取 Direction、Drive Distance、Auto Target Speed 或手动转速滑条。
- **Hub Corner Shot**：机器人贴着当前 align zone（Hub 侧区域）左边的角或右边的角、斜向摆放使 shooter 对准 Hub 中心时使用；左右两角共用同一选项，自动阶段只做直线行驶、不主动转向。固定 `Forward` 前进 1.3 m，随后以固定 26.5 rot/s 执行 2 秒射球窗口（8 秒行驶超时兜底同上）。同样不读取 Direction、Drive Distance、Auto Target Speed 或手动转速滑条。
- **Custom**：按所选 Direction、Drive Distance 和 Auto Target Speed 自由调参行驶与射球（例如预设不准时临时改用其他距离或转速）。到位后执行 2 秒射球窗口；行驶有 8 秒超时兜底，超时停止行驶后继续射球。自动目标转速与手动转速保持分离。

自动行驶的当前调试初值为最大输出幅值 0.40，左右输出分别以 0.80/秒从 0 缓升；持续满需求时约 0.50 秒达到限幅，用于减小起步电流冲击。实际电流、到位时间与终点表现待实车确认。

距离上限是保守初值。根据 [2026 官方游戏手册](https://firstfrc.blob.core.windows.net/frc2026/Manual/2026GameManual.pdf) 第 5.4 节，Hub 中心距联盟墙 158.6 in，Hub 边长 47 in，所以 Hub 靠联盟一侧到墙的净距离为 `(158.6 - 47 / 2) × 0.0254 = 3.43154 m`。按无 Tower 遮挡的直线路径、车身前后长度不超过 0.9 m 估算，理论余量为 2.53154 m；面板再收窄到 2.4 m，额外保留约 0.13 m。实际车长、贴 Hub 的摆放和行驶方向仍需实车核对。

NetworkTables 键：

- 手动：`/SmartDashboard/Scorer/Target Speed (RPS)`、`/SmartDashboard/Scorer/Current Speed (RPS)`、`/SmartDashboard/Scorer/Anti-Jam Enabled`；手柄布局选择器为 `/SmartDashboard/Controller Layout`。
- 自动：`/SmartDashboard/Auto Selector`、`/SmartDashboard/Auto Direction`、`/SmartDashboard/Auto/Drive Distance (m)`、`/SmartDashboard/Auto/Target Speed (RPS)`。
- 停止：`/SmartDashboard/A-Stop`、`/SmartDashboard/E-Stop`。

手动/自动目标速度、自动距离、防卡开关与手柄布局选择都通过 NetworkTables 持久化，机器人程序或 roboRIO 重启后恢复上次设置。没有持久化记录时，手动目标为 30 rot/s、自动目标为 45 rot/s、距离为 1.8 m、防卡关闭、手柄布局为 `Xbox`；自动程序和方向选择器分别以 `None`、`Backward` 为默认项。A-Stop 与 E-Stop 不持久化，启动时默认解除。

## 构建与运行

需要 WPILib 2026（自带 JDK 17）。

```bash
./gradlew build        # 编译并运行测试
./gradlew simulateJava # 桌面仿真
./gradlew deploy       # 部署到 roboRIO（队号 12363）
```

## 项目结构

```
src/main/java/frc/robot/
├── Main.java                  # 程序入口
├── Constants.java             # CAN ID、机构参数、控制参数与 dashboard 键
├── Robot.java                 # TimedRobot 生命周期与 CommandScheduler
├── RobotContainer.java        # 子系统、默认命令、手柄绑定与自动命令
├── commands/                  # 命令逻辑与子系统资源要求
│   ├── AutoRoutines.java      # None、Hub 站位预设与 Custom 自动例程
│   ├── BrakeCommand.java      # 底盘刹车
│   ├── DriveCommand.java      # 手柄差速驾驶
│   ├── DriveDistanceCommand.java # 编码器距离闭环
│   ├── IntakeCommand.java     # 吸球
│   ├── OuttakeCommand.java    # 吐球
│   └── ShootCommand.java      # 射球与到速送球
└── subsystems/                # 硬件控制与状态读取
    ├── Drivetrain.java        # 差速底盘
    └── Scorer.java            # 吸球 / 送球 / 射球
```

## 许可与致谢

- 本仓库中 FRC Team 12363: LEOMOTIVE 自有的代码与文档采用 [MIT License](LICENSE)
- 机器人框架基于 [WPILib](https://wpilib.org/)（BSD-3-Clause，见 [WPILib-License.md](WPILib-License.md)）；源自 WPILib 及其模板的文件仍遵循该许可，版权声明予以保留
- FXBot 整机与机构设计由 FRC 12363 LEOMOTIVE 自主完成
