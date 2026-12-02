package frc.robot;

import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.Drivetrain;
import frc.robot.subsystems.Scorer;

public class RobotContainer {
    private final CommandXboxController controller = new CommandXboxController(0);
    private final Drivetrain drivetrain = new Drivetrain();
    private final Scorer scorer = new Scorer();

    public RobotContainer() {
        configureBindings();
        SlewRateLimiter velocityLimiter = new SlewRateLimiter(1);
        SlewRateLimiter rotateLimiter = new SlewRateLimiter(5);
        drivetrain.setDefaultCommand(drivetrain.drive(() -> velocityLimiter.calculate(-controller.getLeftY()), () -> rotateLimiter.calculate(-controller.getRightX())));
    }

    private void configureBindings() {
        final var rightTrigger = controller.rightTrigger(0.1);
        rightTrigger.whileTrue(scorer.shoot());
        controller.leftTrigger(0.1).and(rightTrigger.negate()).whileTrue(scorer.intake());
        controller.a().whileTrue(drivetrain.brake());
        controller.leftBumper().whileTrue(scorer.outtake());
    }
}
