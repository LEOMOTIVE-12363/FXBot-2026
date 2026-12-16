# FXBot 2026 · FRC 12363 LEOMOTIVE

> English | [中文](README.md)

FXBot is a 2026 robot designed in-house by FRC 12363 LEOMOTIVE. Its WPILib 2026 robot code controls a differential drivetrain, intake, feeder, and flywheel shooter with an Xbox controller.

**Mechanical CAD**: [View in Onshape](https://cad.onshape.com/documents/bd5f2cc53581d5e8346058a0/w/76e968024303d50f88e41322/e/9c4f1781ea0f116bea197ff7)

## Features

- **Differential drivetrain**: closed-loop velocity control on left/right TalonFX motors, 3 m/s max linear speed and 1 rot/s max rotation; joystick inputs are smoothed with SlewRateLimiters
- **Intake**: hold LT to run the intake roller inward and the feeder in reverse
- **Outtake**: hold LB to reverse the intake roller and feeder
- **Shooting**: hold RT to start the intake roller and flywheel (30 rot/s default target, adjustable from 0–45 rot/s in Elastic); the feeder only runs once the flywheel is within ±3 rot/s of the target
- **Brake**: hold A to put both drive motors into StaticBrake

## Controls

Xbox controller layout, port 0.

| Input | Action |
| --- | --- |
| Left stick Y | Forward / backward |
| Right stick X | Turn left / right |
| RT (> 0.1) | Shoot (intake + flywheel, feed once at speed) |
| LT (> 0.1, RT not pressed) | Intake |
| LB (RT not pressed) | Outtake |
| A | Brake |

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

## Elastic Shooter Settings

The layout is `src/main/deploy/elastic-layout-1213.json`. Open it in Elastic with **File → Open Layout**. The robot also serves its deploy directory on port 5800, so a connected Elastic instance can use **File → Load Layout From Robot → elastic-layout-1213**.

When editing the layout manually, use JSON floating-point values (for example, `128.0`) for widget `x`, `y`, `width`, and `height`, and for slider `min_value` and `max_value`, to match Elastic 2026.1.1 parsing.

On the **Scorer** tab, use the slider to adjust the flywheel target speed:

- **Target Speed Slider**: a 0–45 rot/s slider with 5 rot/s steps; the new target applies when the slider is released.
- **Zero-target protection**: a 0 rot/s target stops the intake and feeder during shooting. For positive targets, the flywheel must be rotating forward and within tolerance before the feeder starts.
- **Anti-Jam**: off by default on the first run. When enabled, the intake pauses and the feeder reverses until the shooter first reaches its target. Normal shooting then resumes. If the shooter later falls below target, the intake and feeder stop; there is no continuous timed forward/reverse cycle.

The NetworkTables keys are `/SmartDashboard/Scorer/Target Speed (RPS)`, `/SmartDashboard/Scorer/Current Speed (RPS)`, and `/SmartDashboard/Scorer/Anti-Jam Enabled`. The target and anti-jam switch are persistent NetworkTables settings, so robot-code or roboRIO restarts restore their previous values. The 30 rot/s target and disabled anti-jam defaults apply only when no persistent values exist.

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
│   ├── BrakeCommand.java      # Drivetrain braking
│   ├── DriveCommand.java      # Controller-based differential driving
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
