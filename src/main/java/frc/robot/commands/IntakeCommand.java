package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.ScorerConstants;
import frc.robot.subsystems.Scorer;

public class IntakeCommand extends Command {
    private final Scorer scorer;

    public IntakeCommand(Scorer scorer) {
        this.scorer = scorer;
        addRequirements(scorer);
    }

    @Override
    public void initialize() {
        scorer.setIntakeVoltage(ScorerConstants.kIntakeVoltage);
        scorer.setFeederVoltage(ScorerConstants.kFeederReverseVoltage);
    }

    @Override
    public void end(boolean interrupted) {
        scorer.stopIntake();
        scorer.stopFeeder();
    }
}
