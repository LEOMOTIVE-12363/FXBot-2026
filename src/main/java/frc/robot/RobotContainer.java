package frc.robot;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.networktables.NetworkTableEntry;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.CommandPS4Controller;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Constants.AutonomousConstants;
import frc.robot.Constants.DashboardConstants;
import frc.robot.Constants.DrivetrainConstants;
import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.AutoRoutines;
import frc.robot.commands.BrakeCommand;
import frc.robot.commands.DriveCommand;
import frc.robot.commands.IntakeCommand;
import frc.robot.commands.OuttakeCommand;
import frc.robot.commands.ShootCommand;
import frc.robot.subsystems.Drivetrain;
import frc.robot.subsystems.Scorer;

public class RobotContainer {
    private enum ControllerLayout {
        XBOX,
        PS4
    }

    private final CommandXboxController xboxController =
            new CommandXboxController(OperatorConstants.kDriverControllerPort);
    private final CommandPS4Controller ps4Controller =
            new CommandPS4Controller(OperatorConstants.kDriverControllerPort);
    private final Drivetrain drivetrain = new Drivetrain();
    private final Scorer scorer = new Scorer();
    private final AutoRoutines autoRoutines = new AutoRoutines(drivetrain, scorer);
    private final SendableChooser<Command> autoChooser = new SendableChooser<>();
    private final SendableChooser<Double> autoDirectionChooser = new SendableChooser<>();
    private final SendableChooser<ControllerLayout> controllerLayoutChooser = new SendableChooser<>();
    private final NetworkTableEntry controllerLayoutSelectionEntry = NetworkTableInstance.getDefault()
            .getEntry("/SmartDashboard/" + DashboardConstants.kControllerLayoutKey + "/selected");

    public RobotContainer() {
        configureControllerLayout();
        configureDefaultCommands();
        configureBindings();
        configureAutoChoosers();
    }

    private void configureControllerLayout() {
        controllerLayoutChooser.setDefaultOption(OperatorConstants.kDefaultControllerLayout,
                ControllerLayout.XBOX);
        controllerLayoutChooser.addOption("PS4", ControllerLayout.PS4);
        SmartDashboard.putData(DashboardConstants.kControllerLayoutKey, controllerLayoutChooser);
        controllerLayoutSelectionEntry.setDefaultString(OperatorConstants.kDefaultControllerLayout);
        controllerLayoutSelectionEntry.setPersistent();
    }

    private boolean isPs4Selected() {
        return controllerLayoutChooser.getSelected() == ControllerLayout.PS4;
    }

    private void configureDefaultCommands() {
        SlewRateLimiter velocityLimiter =
                new SlewRateLimiter(DrivetrainConstants.kVelocitySlewRatePerSecond);
        SlewRateLimiter rotationLimiter =
                new SlewRateLimiter(DrivetrainConstants.kRotationSlewRatePerSecond);

        drivetrain.setDefaultCommand(
                new DriveCommand(
                        drivetrain,
                        () -> velocityLimiter.calculate(getVelocityInput()),
                        () -> rotationLimiter.calculate(getRotationInput())));
    }

    private double getVelocityInput() {
        return MathUtil.applyDeadband(
                isPs4Selected() ? -ps4Controller.getLeftY() : -xboxController.getLeftY(),
                OperatorConstants.kDriverDeadband);
    }

    private double getRotationInput() {
        return MathUtil.applyDeadband(
                isPs4Selected() ? -ps4Controller.getRightX() : -xboxController.getRightX(),
                OperatorConstants.kDriverDeadband);
    }

    private void configureBindings() {
        Trigger xboxShoot = xboxController.rightTrigger(OperatorConstants.kTriggerThreshold)
                .and(() -> !isPs4Selected());
        Trigger ps4Shoot = new Trigger(() -> isPs4Selected()
                && ps4Controller.getR2Axis() > OperatorConstants.kTriggerThreshold);
        Trigger shoot = xboxShoot.or(ps4Shoot);
        shoot.whileTrue(new ShootCommand(scorer));

        Trigger xboxIntake = xboxController.leftTrigger(OperatorConstants.kTriggerThreshold)
                .and(() -> !isPs4Selected());
        Trigger ps4Intake = new Trigger(() -> isPs4Selected()
                && ps4Controller.getL2Axis() > OperatorConstants.kTriggerThreshold);
        xboxIntake.or(ps4Intake).and(shoot.negate()).whileTrue(new IntakeCommand(scorer));

        Trigger brake = xboxController.a()
                .and(() -> !isPs4Selected())
                .or(ps4Controller.cross().and(this::isPs4Selected));
        brake.whileTrue(new BrakeCommand(drivetrain));

        Trigger outtake = xboxController.leftBumper()
                .and(() -> !isPs4Selected())
                .or(ps4Controller.L1().and(this::isPs4Selected));
        outtake.and(shoot.negate()).whileTrue(new OuttakeCommand(scorer));
    }

    private void configureAutoChoosers() {
        autoDirectionChooser.setDefaultOption(
                "Backward", AutonomousConstants.kBackwardDirectionSign);
        autoDirectionChooser.addOption("Forward", AutonomousConstants.kForwardDirectionSign);
        SmartDashboard.putData(DashboardConstants.kAutoDirectionKey, autoDirectionChooser);

        autoChooser.setDefaultOption("None", autoRoutines.none());
        autoChooser.addOption("Hub Front Shot", autoRoutines.hubFrontShot());
        autoChooser.addOption("Hub Corner Shot", autoRoutines.hubCornerShot());
        autoChooser.addOption(
                "Custom", autoRoutines.customDriveAndShoot(this::getAutoDirectionSign));
        SmartDashboard.putData(DashboardConstants.kAutoSelectorKey, autoChooser);
    }

    private double getAutoDirectionSign() {
        Double directionSign = autoDirectionChooser.getSelected();
        return directionSign != null && directionSign > 0.0
                ? AutonomousConstants.kForwardDirectionSign
                : AutonomousConstants.kBackwardDirectionSign;
    }

    public void onAutoInit() {
        stopAll();
    }

    public void stopAll() {
        drivetrain.stop();
        scorer.stopAll();
    }

    public Command getAutonomousCommand() {
        Command selectedCommand = autoChooser.getSelected();
        return selectedCommand != null ? selectedCommand : autoRoutines.none();
    }
}
