package frc.robot.commands;

import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.ScorerConstants;
import frc.robot.subsystems.Scorer;
import java.util.function.Supplier;

public class ShootCommand extends Command {
    private final Scorer scorer;
    private final Supplier<AngularVelocity> targetVelocitySupplier;
    private boolean hasReachedShooterVelocity;

    public ShootCommand(Scorer scorer) {
        this(scorer, scorer::getShooterTargetVelocity);
    }

    public ShootCommand(Scorer scorer, AngularVelocity targetVelocity) {
        this(scorer, () -> targetVelocity);
    }

    private ShootCommand(Scorer scorer, Supplier<AngularVelocity> targetVelocitySupplier) {
        this.scorer = scorer;
        this.targetVelocitySupplier = targetVelocitySupplier;
        addRequirements(scorer);
    }

    @Override
    public void initialize() {
        hasReachedShooterVelocity = false;
    }

    @Override
    public void execute() {
        AngularVelocity targetVelocity = targetVelocitySupplier.get();
        if (targetVelocity.in(Units.RotationsPerSecond) <= 0.0) {
            scorer.setShooterVelocity(targetVelocity);
            scorer.stopIntake();
            scorer.stopFeeder();
            hasReachedShooterVelocity = false;
            return;
        }

        boolean shooterAtVelocity = scorer.isShooterAtVelocity(targetVelocity);
        scorer.setShooterVelocity(targetVelocity);
        if (shooterAtVelocity) {
            hasReachedShooterVelocity = true;
            scorer.setIntakeVoltage(ScorerConstants.kIntakeVoltage);
            scorer.setFeederVoltage(ScorerConstants.kFeederForwardVoltage);
        } else if (scorer.isAntiJamEnabled()) {
            scorer.stopIntake();
            if (hasReachedShooterVelocity) {
                scorer.stopFeeder();
            } else {
                scorer.setFeederVoltage(ScorerConstants.kFeederReverseVoltage);
            }
        } else {
            scorer.setIntakeVoltage(ScorerConstants.kIntakeVoltage);
            scorer.stopFeeder();
        }
    }

    @Override
    public void end(boolean interrupted) {
        scorer.stopAll();
    }
}
