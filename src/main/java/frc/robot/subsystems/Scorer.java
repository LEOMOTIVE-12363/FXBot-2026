package frc.robot.subsystems;


import com.ctre.phoenix6.configs.FeedbackConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Scorer extends SubsystemBase {
    private static final String SHOOTER_TARGET_SPEED_KEY = "Scorer/Target Speed (RPS)";
    private static final String SHOOTER_CURRENT_SPEED_KEY = "Scorer/Current Speed (RPS)";
    private static final double DEFAULT_SHOOTER_TARGET_SPEED_RPS = 45;
    private static final double MAX_SHOOTER_TARGET_SPEED_RPS = 45;

    private final VoltageOut intakeOutput = new VoltageOut(Units.Volts.of(4));
    private final VoltageOut outtakeOutput = new VoltageOut(Units.Volts.of(-4));
    private final VoltageOut feederOutput = new VoltageOut(Units.Volts.of(4));
    private final VoltageOut feederOutputReversed = new VoltageOut(Units.Volts.of(-4));
    private final VelocityVoltage shooterOutput = new VelocityVoltage(Units.RotationsPerSecond.of(DEFAULT_SHOOTER_TARGET_SPEED_RPS));
    private final AngularVelocity shooterTolerance = Units.RotationsPerSecond.of(3);

    private final TalonFX intake = new TalonFX(2);
    private final TalonFX feeder = new TalonFX(3);
    private final TalonFX shooter = new TalonFX(4);

    public Scorer() {
        SmartDashboard.putNumber(SHOOTER_TARGET_SPEED_KEY, DEFAULT_SHOOTER_TARGET_SPEED_RPS);
        intake.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive).withNeutralMode(NeutralModeValue.Brake));
        intake.getConfigurator().apply(new Slot0Configs());
        feeder.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive).withNeutralMode(NeutralModeValue.Brake));
        feeder.getConfigurator().apply(new Slot0Configs());
        shooter.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive));
        shooter.getConfigurator().apply(new Slot0Configs().withKP(1).withKS(0.2).withKV(0.2));
        shooter.getConfigurator().apply(new FeedbackConfigs().withSensorToMechanismRatio(35.0 / 20));
    }

    @Override
    public void periodic() {
        double requestedSpeed = SmartDashboard.getNumber(SHOOTER_TARGET_SPEED_KEY, DEFAULT_SHOOTER_TARGET_SPEED_RPS);
        double targetSpeed = sanitizeShooterTargetSpeed(requestedSpeed);
        if (Double.compare(requestedSpeed, targetSpeed) != 0) {
            SmartDashboard.putNumber(SHOOTER_TARGET_SPEED_KEY, targetSpeed);
        }
        SmartDashboard.putNumber(SHOOTER_CURRENT_SPEED_KEY, shooter.getVelocity().getValue().in(Units.RotationsPerSecond));
    }

    private static double sanitizeShooterTargetSpeed(double requestedSpeed) {
        if (!Double.isFinite(requestedSpeed)) {
            return DEFAULT_SHOOTER_TARGET_SPEED_RPS;
        }
        return MathUtil.clamp(requestedSpeed, 0, MAX_SHOOTER_TARGET_SPEED_RPS);
    }

    public Command intake() {
        return startEnd(() -> {
            intake.setControl(intakeOutput);
            feeder.setControl(feederOutputReversed);
        }, () -> {
            intake.stopMotor();
            feeder.stopMotor();
        });
    }

    public Command outtake() {
        return startEnd(() -> {
            intake.setControl(outtakeOutput);
            feeder.setControl(feederOutput);
        }, () -> {
            intake.stopMotor();
            feeder.stopMotor();
        });
    }

    public Command shoot() {
        return runEnd(() -> {
            double targetSpeed = sanitizeShooterTargetSpeed(SmartDashboard.getNumber(SHOOTER_TARGET_SPEED_KEY, DEFAULT_SHOOTER_TARGET_SPEED_RPS));
            AngularVelocity targetVelocity = Units.RotationsPerSecond.of(targetSpeed);
            intake.setControl(intakeOutput);
            shooter.setControl(shooterOutput.withVelocity(targetVelocity));
            if (shooter.getVelocity().getValue().isNear(targetVelocity, shooterTolerance)) {
                feeder.setControl(feederOutput);
            } else {
                feeder.stopMotor();
            }
        }, () -> {
            intake.stopMotor();
            shooter.stopMotor();
            feeder.stopMotor();
        });
    }
}

