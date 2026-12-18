package frc.robot.commands;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.AutonomousConstants;
import frc.robot.subsystems.Drivetrain;
import java.util.function.DoubleSupplier;

public class DriveDistanceCommand extends Command {
    private final Drivetrain drivetrain;
    private final DoubleSupplier distanceSupplier;
    private final PIDController leftPid = new PIDController(
            AutonomousConstants.kDrivePositionKP,
            AutonomousConstants.kDrivePositionKI,
            AutonomousConstants.kDrivePositionKD);
    private final PIDController rightPid = new PIDController(
            AutonomousConstants.kDrivePositionKP,
            AutonomousConstants.kDrivePositionKI,
            AutonomousConstants.kDrivePositionKD);

    public DriveDistanceCommand(Drivetrain drivetrain, DoubleSupplier distanceSupplier) {
        this.drivetrain = drivetrain;
        this.distanceSupplier = distanceSupplier;
        leftPid.setTolerance(AutonomousConstants.kDriveToleranceMeters);
        rightPid.setTolerance(AutonomousConstants.kDriveToleranceMeters);
        leftPid.setIntegratorRange(
                -AutonomousConstants.kDriveIntegratorRange,
                AutonomousConstants.kDriveIntegratorRange);
        rightPid.setIntegratorRange(
                -AutonomousConstants.kDriveIntegratorRange,
                AutonomousConstants.kDriveIntegratorRange);
        addRequirements(drivetrain);
    }

    @Override
    public void initialize() {
        double requestedDistance = distanceSupplier.getAsDouble();
        double targetDistance = Double.isFinite(requestedDistance)
                ? MathUtil.clamp(
                        requestedDistance,
                        -AutonomousConstants.kMaxDriveDistanceMeters,
                        AutonomousConstants.kMaxDriveDistanceMeters)
                : 0.0;

        drivetrain.resetEncoders();
        leftPid.reset();
        rightPid.reset();
        leftPid.setSetpoint(targetDistance);
        rightPid.setSetpoint(targetDistance);
    }

    @Override
    public void execute() {
        double leftOutput = MathUtil.clamp(
                leftPid.calculate(drivetrain.getLeftPositionMeters()),
                -AutonomousConstants.kDriveMaxOutput,
                AutonomousConstants.kDriveMaxOutput);
        double rightOutput = MathUtil.clamp(
                rightPid.calculate(drivetrain.getRightPositionMeters()),
                -AutonomousConstants.kDriveMaxOutput,
                AutonomousConstants.kDriveMaxOutput);
        drivetrain.setDutyCycle(leftOutput, rightOutput);
    }

    @Override
    public boolean isFinished() {
        return leftPid.atSetpoint()
                && rightPid.atSetpoint()
                && Math.abs(drivetrain.getLeftVelocityMetersPerSecond())
                        < AutonomousConstants.kDriveSettleVelocityMetersPerSecond
                && Math.abs(drivetrain.getRightVelocityMetersPerSecond())
                        < AutonomousConstants.kDriveSettleVelocityMetersPerSecond;
    }

    @Override
    public void end(boolean interrupted) {
        drivetrain.stop();
    }
}
