package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Drivetrain;
import java.util.function.DoubleSupplier;

public class DriveCommand extends Command {
    private final Drivetrain drivetrain;
    private final DoubleSupplier velocitySupplier;
    private final DoubleSupplier rotationSupplier;

    public DriveCommand(
            Drivetrain drivetrain,
            DoubleSupplier velocitySupplier,
            DoubleSupplier rotationSupplier) {
        this.drivetrain = drivetrain;
        this.velocitySupplier = velocitySupplier;
        this.rotationSupplier = rotationSupplier;
        addRequirements(drivetrain);
    }

    @Override
    public void execute() {
        drivetrain.drive(
                velocitySupplier.getAsDouble(),
                rotationSupplier.getAsDouble());
    }

    @Override
    public void end(boolean interrupted) {
        drivetrain.stop();
    }
}
