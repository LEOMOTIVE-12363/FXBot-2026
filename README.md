# FXBot 2026 · FRC 12363 LEOMOTIVE

> 中文 | [English](README.en.md)

FXBot 是 FRC 12363 LEOMOTIVE 自主设计的 2026 机器人，控制代码基于 WPILib 2026：差速底盘 + 吸球/送球/射球机构，使用 Xbox 手柄操控。

**机械设计 CAD**：[在 Onshape 中查看](https://cad.onshape.com/documents/bd5f2cc53581d5e8346058a0/w/76e968024303d50f88e41322/e/9c4f1781ea0f116bea197ff7)

## 功能

- **差速底盘**：左右 TalonFX 速度闭环，最大线速度 3 m/s、最大转向 1 rot/s；摇杆输入经 SlewRateLimiter 平滑
- **吸球**：按住 LT，吸球辊向内、送球轮反向转动
- **吐球**：按住 LB，吸球辊与送球轮反向吐出
- **射球**：按住 RT，吸球辊与飞轮启动（目标默认 30 rot/s，可通过 Elastic 调整 0–45 rot/s）；飞轮进入 ±3 rot/s 容差后才开始送球
- **刹车**：按住 A，左右驱动进入 StaticBrake

## 控制映射

手柄为 Xbox 布局，端口 0。

| 输入 | 动作 |
| --- | --- |
| 左摇杆 Y 轴 | 前进 / 后退 |
| 右摇杆 X 轴 | 左转 / 右转 |
| RT（> 0.1） | 射球（吸球 + 飞轮，到速后送球） |
| LT（> 0.1，且 RT 未按下） | 吸球 |
| LB（且 RT 未按下） | 吐球 |
| A | 刹车 |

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

## Elastic 射球设置

布局文件为 `src/main/deploy/elastic-layout-1213.json`。在 Elastic 中选择 **File → Open Layout** 打开该文件；机器人程序也通过 5800 端口提供部署目录，可在连接机器人后选择 **File → Load Layout From Robot → elastic-layout-1213**。

手工编辑布局时，控件的 `x`、`y`、`width`、`height` 以及滑条的 `min_value`、`max_value` 必须使用 JSON 浮点数（例如 `128.0`），以兼容 Elastic 2026.1.1 的解析方式。

在 **Scorer** 页签中，可用滑条或精确输入调节飞轮目标速度：

- **Target Speed Slider**：0–45 rot/s 滑条，步进 5 rot/s，松开滑条后生效。
- **Target Speed Exact**：输入精确目标值并回车或点击提交；机器人会将输入限制到 0–45 rot/s，非有限数值恢复为默认值 30 rot/s。
- **Current Speed**：飞轮当前转速，只读。
- **零目标保护**：目标为 0 rot/s 时，射球命令停止吸球和送球；正目标下，飞轮必须实际正向转动并进入容差才会开始送球。
- **Anti-Jam**：防卡开关，首次运行时默认关闭。开启后，射球首次到速前暂停吸球并反向送球；到速后恢复正常射球。之后若飞轮掉速，则停止吸球和送球，不会持续定时正反转。

NetworkTables 键为 `/SmartDashboard/Scorer/Target Speed (RPS)`、`/SmartDashboard/Scorer/Current Speed (RPS)` 和 `/SmartDashboard/Scorer/Anti-Jam Enabled`。目标速度与防卡开关都通过 NetworkTables 持久化，机器人程序或 roboRIO 重启后恢复上次设置；没有持久化记录时才使用 30 rot/s 和关闭防卡的默认值。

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
│   ├── BrakeCommand.java      # 底盘刹车
│   ├── DriveCommand.java      # 手柄差速驾驶
│   ├── IntakeCommand.java     # 吸球
│   ├── OuttakeCommand.java    # 吐球
│   └── ShootCommand.java      # 射球与到速送球
└── subsystems/                # 硬件控制与状态读取
    ├── Drivetrain.java        # 差速底盘
    └── Scorer.java            # 吸球 / 送球 / 射球
```

## 许可与致谢

- 机器人框架基于 [WPILib](https://wpilib.org/)（BSD-3-Clause，见 [WPILib-License.md](WPILib-License.md)）
- FXBot 整机与机构设计由 FRC 12363 LEOMOTIVE 自主完成
