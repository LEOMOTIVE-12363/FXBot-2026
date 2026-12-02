# KitBot 2026 · FRC 12363 LEOMOTIVE

> English | [中文](README.md)

A WPILib 2026 KitBot project: a differential drivetrain with intake, feeder, and flywheel shooter, controlled by an Xbox controller.

## Features

- **Differential drivetrain**: closed-loop velocity control on left/right TalonFX motors, 3 m/s max linear speed and 1 rot/s max rotation; joystick inputs are smoothed with SlewRateLimiters
- **Intake**: hold LT to run the intake roller inward and the feeder in reverse
- **Outtake**: hold LB to reverse the intake roller and feeder
- **Shooting**: hold RT to start the intake roller and flywheel (50 rot/s target); the feeder only runs once the flywheel is within ±3 rot/s of the target
- **Brake**: hold A to put both drive motors into StaticBrake

## Controls

Xbox controller layout, port 0.

| Input | Action |
| --- | --- |
| Left stick Y | Forward / backward |
| Right stick X | Turn left / right |
| RT (> 0.1) | Shoot (intake + flywheel, feed once at speed) |
| LT (> 0.1, RT not pressed) | Intake |
| LB | Outtake |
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
| Flywheel target | 50 rot/s (tolerance ±3 rot/s) |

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
├── Main.java            # Entry point
├── Robot.java           # TimedRobot, runs CommandScheduler
├── RobotContainer.java  # Subsystems and controller bindings
└── subsystems/
    ├── Drivetrain.java  # Differential drivetrain
    └── Scorer.java      # Intake / feeder / shooter
```

## License and Credits

- Robot framework based on [WPILib](https://wpilib.org/) (BSD-3-Clause, see [WPILib-License.md](WPILib-License.md))
- KitBot mechanism design by FIRST
