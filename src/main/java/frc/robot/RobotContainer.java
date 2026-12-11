package frc.robot;

import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Constants.DrivetrainConstants;
import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.BrakeCommand;
import frc.robot.commands.DriveCommand;
import frc.robot.commands.IntakeCommand;
import frc.robot.commands.OuttakeCommand;
import frc.robot.commands.ShootCommand;
import frc.robot.subsystems.Drivetrain;
import frc.robot.subsystems.Scorer;

public class RobotContainer {
    private final CommandXboxController driverController =
            new CommandXboxController(OperatorConstants.kDriverControllerPort);
    private final Drivetrain drivetrain = new Drivetrain();
    private final Scorer scorer = new Scorer();

    public RobotContainer() {
        configureDefaultCommands();
        configureBindings();
    }

    private void configureDefaultCommands() {
        SlewRateLimiter velocityLimiter =
                new SlewRateLimiter(DrivetrainConstants.kVelocitySlewRatePerSecond);
        SlewRateLimiter rotationLimiter =
                new SlewRateLimiter(DrivetrainConstants.kRotationSlewRatePerSecond);

        drivetrain.setDefaultCommand(
                new DriveCommand(
                        drivetrain,
                        () -> velocityLimiter.calculate(-driverController.getLeftY()),
                        () -> rotationLimiter.calculate(-driverController.getRightX())));
    }

    private void configureBindings() {
        Trigger rightTrigger = driverController.rightTrigger(OperatorConstants.kTriggerThreshold);
        rightTrigger.whileTrue(new ShootCommand(scorer));
        driverController
                .leftTrigger(OperatorConstants.kTriggerThreshold)
                .and(rightTrigger.negate())
                .whileTrue(new IntakeCommand(scorer));
        driverController.a().whileTrue(new BrakeCommand(drivetrain));
        driverController
                .leftBumper()
                .and(rightTrigger.negate())
                .whileTrue(new OuttakeCommand(scorer));
    }

    public Command getAutonomousCommand() {
        return Commands.none();
    }
}
