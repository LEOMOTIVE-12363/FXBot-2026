package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.ScorerConstants;
import frc.robot.subsystems.Scorer;

public class OuttakeCommand extends Command {
    private final Scorer scorer;

    public OuttakeCommand(Scorer scorer) {
        this.scorer = scorer;
        addRequirements(scorer);
    }

    @Override
    public void initialize() {
        scorer.setIntakeVoltage(ScorerConstants.kOuttakeVoltage);
        scorer.setFeederVoltage(ScorerConstants.kFeederForwardVoltage);
    }

    @Override
    public void end(boolean interrupted) {
        scorer.stopIntake();
        scorer.stopFeeder();
    }
}
