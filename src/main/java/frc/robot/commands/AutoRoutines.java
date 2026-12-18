package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.Constants.AutonomousConstants;
import frc.robot.subsystems.Drivetrain;
import frc.robot.subsystems.Scorer;
import java.util.Set;
import java.util.function.DoubleSupplier;

public class AutoRoutines {
    private final Drivetrain drivetrain;
    private final Scorer scorer;

    public AutoRoutines(Drivetrain drivetrain, Scorer scorer) {
        this.drivetrain = drivetrain;
        this.scorer = scorer;
    }

    public Command none() {
        return Commands.none().withName("Auto/None");
    }

    public Command driveAndShoot(DoubleSupplier directionSignSupplier) {
        DoubleSupplier signedDistanceSupplier = () -> directionSignSupplier.getAsDouble()
                * drivetrain.getAutoDriveDistanceMeters();

        return Commands.sequence(
                new DriveDistanceCommand(drivetrain, signedDistanceSupplier)
                        .withTimeout(AutonomousConstants.kDriveTimeoutSeconds),
                Commands.defer(
                        () -> new ShootCommand(scorer, scorer.getAutoShooterTargetVelocity())
                                .withTimeout(AutonomousConstants.kShotWindowSeconds),
                        Set.of(scorer)))
                .withName("Auto/DriveAndShoot");
    }
}
