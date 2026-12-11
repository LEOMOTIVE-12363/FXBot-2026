package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Drivetrain;

public class BrakeCommand extends Command {
    private final Drivetrain drivetrain;

    public BrakeCommand(Drivetrain drivetrain) {
        this.drivetrain = drivetrain;
        addRequirements(drivetrain);
    }

    @Override
    public void initialize() {
        drivetrain.brake();
    }

    @Override
    public void end(boolean interrupted) {
        drivetrain.stop();
    }
}
