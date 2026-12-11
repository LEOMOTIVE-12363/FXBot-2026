package frc.robot.commands;

import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.ScorerConstants;
import frc.robot.subsystems.Scorer;

public class ShootCommand extends Command {
    private final Scorer scorer;

    public ShootCommand(Scorer scorer) {
        this.scorer = scorer;
        addRequirements(scorer);
    }

    @Override
    public void execute() {
        AngularVelocity targetVelocity = scorer.getShooterTargetVelocity();
        scorer.setIntakeVoltage(ScorerConstants.kIntakeVoltage);
        scorer.setShooterVelocity(targetVelocity);
        if (scorer.isShooterAtVelocity(targetVelocity)) {
            scorer.setFeederVoltage(ScorerConstants.kFeederForwardVoltage);
        } else {
            scorer.stopFeeder();
        }
    }

    @Override
    public void end(boolean interrupted) {
        scorer.stopAll();
    }
}
