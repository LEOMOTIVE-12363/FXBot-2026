# FXBot 2026 · FRC 12363 LEOMOTIVE

> English | [中文](README.md)

FXBot is a 2026 robot designed in-house by FRC 12363 LEOMOTIVE. Its WPILib 2026 robot code controls a differential drivetrain, intake, feeder, and flywheel shooter with an Xbox or PS4 controller selected in Elastic.

**Mechanical CAD**: [View in Onshape](https://cad.onshape.com/documents/bd5f2cc53581d5e8346058a0/w/76e968024303d50f88e41322/e/9c4f1781ea0f116bea197ff7)

## Features

- **Differential drivetrain**: closed-loop velocity control on left/right TalonFX motors, 3 m/s max linear speed and 1 rot/s max rotation; joystick inputs use a 0.06 deadband and SlewRateLimiters
- **Autonomous routines**: select `None`, `Hub Front Shot`, `Hub Corner Shot`, or `Custom` in Elastic; the two Hub presets cover touching-Hub front and corner diagonal starts (fixed 1.0 m forward at 25 rot/s and 1.3 m forward at 26.5 rot/s), while `Custom` freely adjusts direction, distance (1.8 m backward by default), and independent auto target speed
- **Stop controls**: autonomous-only A-Stop and global E-Stop software buttons in Elastic
- **Intake**: hold LT / L2 to run the intake roller inward and the feeder in reverse
- **Outtake**: hold LB / L1 to reverse the intake roller and feeder
- **Shooting**: hold RT / R2 to start the intake roller and flywheel (30 rot/s default target, adjustable from 0–45 rot/s in Elastic); the feeder only runs once the flywheel is within ±3 rot/s of the target
- **Brake**: hold A / Cross to put both drive motors into StaticBrake

## Controls

The controller uses port 0 and defaults to the Xbox layout. Use **Controller Layout** in Elastic to switch to PS4; equivalent controls retain the same functions in both layouts. A 0.06 deadband rejects stick drift on throttle and steering, with continuous scaling above the deadband. Autonomous routines do not read joystick inputs.

| Action | Xbox | PS4 |
| --- | --- | --- |
| Forward / backward | Left stick Y | Left stick Y |
| Turn left / right | Right stick X | Right stick X |
| Shoot (intake + flywheel, feed once at speed) | RT (> 0.1) | R2 (> 0.1) |
| Intake (shoot not pressed) | LT (> 0.1) | L2 (> 0.1) |
| Outtake (shoot not pressed) | LB | L1 |
| Brake | A | Cross (×) |

## CAN Map

| CAN ID | Device | Function |
| --- | --- | --- |
| 0 | TalonFX | Left drive |
| 1 | TalonFX | Right drive |
| 2 | TalonFX | Intake roller |
| 3 | TalonFX | Feeder |
| 4 | TalonFX | Shooter flywheel |

## Key Parameters

| Parameter | Value |
| --- | --- |
| Track width | 66.4 cm |
| Wheel radius | 7.5 cm |
| Drive gear ratio | 74:8 |
| Shooter gear ratio | 35:20 |
| Max linear speed | 3 m/s |
| Max angular speed | 1 rot/s |
| Flywheel target | 30 rot/s default; adjustable from 0–45 rot/s in Elastic (tolerance ±3 rot/s) |

## Elastic Settings

The layout is `src/main/deploy/elastic-layout-1223.json`. Open it in Elastic with **File → Open Layout**. The robot also serves its deploy directory on port 5800, so a connected Elastic instance can use **File → Load Layout From Robot → elastic-layout-1223**.

When editing the layout manually, use JSON floating-point values (for example, `128.0`) for widget `x`, `y`, `width`, and `height`, and for slider `min_value` and `max_value`, to match Elastic 2026.1.1 parsing.

All widgets are on a single **Control** tab:

- **A-Stop**: software stop for autonomous mode. It cancels the selected autonomous command and keeps the drivetrain and shooter stopped for the rest of autonomous mode. It resets when autonomous mode is exited or initialized again.
- **E-Stop**: global software stop. It cancels every command, pauses command scheduling, and keeps all mechanism outputs stopped. Click the button again to release it. Hardware disabling remains handled by the Driver Station.
- **Auto Selector**: `None` (default), `Hub Front Shot`, `Hub Corner Shot`, or `Custom`.
- **Controller Layout**: `Xbox` (default) or `PS4`; switches the manual joystick, trigger, and button mappings without changing autonomous routines.
- **Direction**: `Backward` (default) or `Forward`; used only by `Custom`. The distance slider sets a positive magnitude and this chooser sets its sign. Both Hub presets drive Forward and ignore this chooser.
- **Drive Distance**: 0–2.4 m with 0.1 m label spacing (continuous drag value, applied on release), defaulting to 1.8 m; read when the `Custom` drive command initializes. Both Hub presets ignore it.
- **Auto Target Speed**: `Custom`-only flywheel target, 0–45 rot/s with 5 rot/s label spacing (continuous drag value, applied on release), defaulting to 45 rot/s. It is read once when shooting starts and remains fixed for that shot. The manual speed slider does not affect autonomous shooting, and both Hub presets ignore this slider.
- **Manual Target Speed**: manual shooting target, 0–45 rot/s (5 rot/s label spacing, continuous drag value, applied on release), with a 30 rot/s default. It never changes any autonomous shooting speed.
- **Anti-Jam**: off by default on the first run. When enabled, the intake pauses and the feeder reverses until the shooter first reaches its target. Normal shooting then resumes. If the shooter later falls below target, the intake and feeder stop; there is no continuous timed forward/reverse cycle. Manual and autonomous shooting share this switch.
- **Zero-target protection**: a 0 rot/s target stops the intake and feeder during shooting. For positive targets, the flywheel must be rotating forward and within tolerance before the feeder starts.
- **Hub Front Shot**: for starting straight-on and touching the Hub, facing it. Drives fixed `Forward` 1.0 m, then runs a 2-second shooting window at a fixed 25 rot/s. Driving has an 8-second timeout; after a timeout, the drivetrain stops and shooting still runs. Ignores Direction, Drive Distance, Auto Target Speed, and the manual speed slider.
- **Hub Corner Shot**: for touching the left or right corner of the current align zone (Hub-side zone), placed at a diagonal so the shooter points at the Hub center. Both left and right corners share this one option; autonomous motion is straight-line only with no active turning. Drives fixed `Forward` 1.3 m, then runs a 2-second shooting window at a fixed 26.5 rot/s (same 8-second drive timeout fallback). Also ignores Direction, Drive Distance, Auto Target Speed, and the manual speed slider.
- **Custom**: freely adjusts autonomous driving and shooting with Direction, Drive Distance, and Auto Target Speed (for example when a fixed preset needs different distance or speed on the field). After reaching the target it runs a 2-second shooting window; driving has an 8-second timeout fallback and shooting still runs afterward. The auto target speed stays independent of the manual speed.

The current autonomous tuning limits output magnitude to 0.40 and ramps each side from zero at 0.80 output per second, reaching the cap in about 0.50 seconds under sustained full demand to reduce startup current spikes. Actual current draw, travel time, and stopping behavior require on-robot verification.

The distance limit is a conservative initial value. Section 5.4 of the [official 2026 game manual](https://firstfrc.blob.core.windows.net/frc2026/Manual/2026GameManual.pdf) places the Hub center 158.6 in from the alliance wall and gives the Hub a 47 in side length. The clear distance from its alliance-facing side to the wall is therefore `(158.6 - 47 / 2) × 0.0254 = 3.43154 m`. Assuming a straight path with no Tower obstruction and a robot front-to-back length of at most 0.9 m leaves 2.53154 m; the dashboard limit is narrowed further to 2.4 m, retaining about 0.13 m of additional margin. Verify the actual robot length, starting placement against the Hub, and driving direction on the real field.

NetworkTables keys:

- Manual: `/SmartDashboard/Scorer/Target Speed (RPS)`, `/SmartDashboard/Scorer/Current Speed (RPS)`, and `/SmartDashboard/Scorer/Anti-Jam Enabled`; the controller layout chooser is `/SmartDashboard/Controller Layout`.
- Autonomous: `/SmartDashboard/Auto Selector`, `/SmartDashboard/Auto Direction`, `/SmartDashboard/Auto/Drive Distance (m)`, and `/SmartDashboard/Auto/Target Speed (RPS)`.
- Stop controls: `/SmartDashboard/A-Stop` and `/SmartDashboard/E-Stop`.

The manual and autonomous targets, autonomous distance, anti-jam switch, and controller layout selection are persistent NetworkTables settings, so robot-code or roboRIO restarts restore their previous values. Without saved values, the defaults are 30 rot/s manual, 45 rot/s autonomous, 1.8 m, anti-jam off, and `Xbox` layout. The autonomous routine and direction choosers default to `None` and `Backward`, respectively. A-Stop and E-Stop are not persistent and start released.

## Build and Run

Requires WPILib 2026 (bundled JDK 17).

```bash
./gradlew build        # Compile and run tests
./gradlew simulateJava # Desktop simulation
./gradlew deploy       # Deploy to the roboRIO (team 12363)
```

## Project Structure

```
src/main/java/frc/robot/
├── Main.java                  # Entry point
├── Constants.java             # CAN IDs, mechanism/control parameters, and dashboard keys
├── Robot.java                 # TimedRobot lifecycle and CommandScheduler
├── RobotContainer.java        # Subsystems, default commands, bindings, and autonomous command
├── commands/                  # Command logic and subsystem requirements
│   ├── AutoRoutines.java      # None, Hub preset, and Custom autonomous routines
│   ├── BrakeCommand.java      # Drivetrain braking
│   ├── DriveCommand.java      # Controller-based differential driving
│   ├── DriveDistanceCommand.java # Encoder-based distance control
│   ├── IntakeCommand.java     # Intake
│   ├── OuttakeCommand.java    # Outtake
│   └── ShootCommand.java      # Shooting and feed-at-speed control
└── subsystems/                # Hardware control and state access
    ├── Drivetrain.java        # Differential drivetrain
    └── Scorer.java            # Intake / feeder / shooter
```

## License and Credits

- Original code and documentation by FRC Team 12363: LEOMOTIVE in this repository are released under the [MIT License](LICENSE)
- Robot framework based on [WPILib](https://wpilib.org/) (BSD-3-Clause, see [WPILib-License.md](WPILib-License.md)); files derived from WPILib and its templates stay under that license, and its copyright notice is retained
- FXBot was designed in-house by FRC 12363 LEOMOTIVE
