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
import edu.wpi.first.networktables.NetworkTableEntry;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.ScorerConstants;

public class Scorer extends SubsystemBase {
    private final TalonFX intakeMotor = new TalonFX(ScorerConstants.kIntakeMotorCanId);
    private final TalonFX feederMotor = new TalonFX(ScorerConstants.kFeederMotorCanId);
    private final TalonFX shooterMotor = new TalonFX(ScorerConstants.kShooterMotorCanId);
    private final NetworkTableEntry shooterTargetSpeedEntry = NetworkTableInstance.getDefault()
            .getEntry("/SmartDashboard/" + ScorerConstants.kShooterTargetSpeedKey);
    private final NetworkTableEntry autoShooterTargetSpeedEntry = NetworkTableInstance.getDefault()
            .getEntry("/SmartDashboard/" + ScorerConstants.kAutoShooterTargetSpeedKey);
    private final NetworkTableEntry antiJamEnabledEntry = NetworkTableInstance.getDefault()
            .getEntry("/SmartDashboard/" + ScorerConstants.kAntiJamEnabledKey);

    private final VoltageOut intakeRequest = new VoltageOut(Units.Volts.of(0));
    private final VoltageOut feederRequest = new VoltageOut(Units.Volts.of(0));
    private final VelocityVoltage shooterRequest =
            new VelocityVoltage(Units.RotationsPerSecond.of(ScorerConstants.kDefaultShooterTargetSpeedRps));

    public Scorer() {
        shooterTargetSpeedEntry.setDefaultDouble(ScorerConstants.kDefaultShooterTargetSpeedRps);
        shooterTargetSpeedEntry.setPersistent();
        autoShooterTargetSpeedEntry.setDefaultDouble(
                ScorerConstants.kDefaultAutoShooterTargetSpeedRps);
        autoShooterTargetSpeedEntry.setPersistent();
        antiJamEnabledEntry.setDefaultBoolean(ScorerConstants.kDefaultAntiJamEnabled);
        antiJamEnabledEntry.setPersistent();

        intakeMotor.getConfigurator().apply(
                new MotorOutputConfigs()
                        .withInverted(InvertedValue.Clockwise_Positive)
                        .withNeutralMode(NeutralModeValue.Brake));
        intakeMotor.getConfigurator().apply(new Slot0Configs());

        feederMotor.getConfigurator().apply(
                new MotorOutputConfigs()
                        .withInverted(InvertedValue.Clockwise_Positive)
                        .withNeutralMode(NeutralModeValue.Brake));
        feederMotor.getConfigurator().apply(new Slot0Configs());

        shooterMotor.getConfigurator().apply(
                new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive));
        shooterMotor.getConfigurator().apply(
                new Slot0Configs()
                        .withKP(ScorerConstants.kShooterKP)
                        .withKS(ScorerConstants.kShooterKS)
                        .withKV(ScorerConstants.kShooterKV));
        shooterMotor.getConfigurator().apply(
                new FeedbackConfigs().withSensorToMechanismRatio(
                        ScorerConstants.kShooterSensorToMechanismRatio));
    }

    @Override
    public void periodic() {
        sanitizeTargetSpeedEntry(
                shooterTargetSpeedEntry, ScorerConstants.kDefaultShooterTargetSpeedRps);
        sanitizeTargetSpeedEntry(
                autoShooterTargetSpeedEntry, ScorerConstants.kDefaultAutoShooterTargetSpeedRps);
        SmartDashboard.putNumber(
                ScorerConstants.kShooterCurrentSpeedKey,
                shooterMotor.getVelocity().getValue().in(Units.RotationsPerSecond));
    }

    private static void sanitizeTargetSpeedEntry(NetworkTableEntry entry, double defaultSpeed) {
        double requestedSpeed = entry.getDouble(defaultSpeed);
        double targetSpeed = sanitizeShooterTargetSpeed(requestedSpeed, defaultSpeed);
        if (Double.compare(requestedSpeed, targetSpeed) != 0) {
            entry.setDouble(targetSpeed);
        }
    }

    private static double sanitizeShooterTargetSpeed(double requestedSpeed, double defaultSpeed) {
        if (!Double.isFinite(requestedSpeed)) {
            return defaultSpeed;
        }
        return MathUtil.clamp(
                requestedSpeed,
                ScorerConstants.kMinShooterTargetSpeedRps,
                ScorerConstants.kMaxShooterTargetSpeedRps);
    }

    public AngularVelocity getShooterTargetVelocity() {
        double requestedSpeed = shooterTargetSpeedEntry.getDouble(
                ScorerConstants.kDefaultShooterTargetSpeedRps);
        return Units.RotationsPerSecond.of(sanitizeShooterTargetSpeed(
                requestedSpeed, ScorerConstants.kDefaultShooterTargetSpeedRps));
    }

    public AngularVelocity getAutoShooterTargetVelocity() {
        double requestedSpeed = autoShooterTargetSpeedEntry.getDouble(
                ScorerConstants.kDefaultAutoShooterTargetSpeedRps);
        return Units.RotationsPerSecond.of(sanitizeShooterTargetSpeed(
                requestedSpeed, ScorerConstants.kDefaultAutoShooterTargetSpeedRps));
    }

    public boolean isAntiJamEnabled() {
        return antiJamEnabledEntry.getBoolean(ScorerConstants.kDefaultAntiJamEnabled);
    }

    public boolean isShooterAtVelocity(AngularVelocity targetVelocity) {
        AngularVelocity currentVelocity = shooterMotor.getVelocity().getValue();
        return targetVelocity.in(Units.RotationsPerSecond) > 0.0
                && currentVelocity.in(Units.RotationsPerSecond) > 0.0
                && currentVelocity.isNear(
                        targetVelocity,
                        ScorerConstants.kShooterVelocityTolerance);
    }

    public void setIntakeVoltage(double voltage) {
        intakeMotor.setControl(intakeRequest.withOutput(Units.Volts.of(voltage)));
    }

    public void setFeederVoltage(double voltage) {
        feederMotor.setControl(feederRequest.withOutput(Units.Volts.of(voltage)));
    }

    public void setShooterVelocity(AngularVelocity velocity) {
        shooterMotor.setControl(shooterRequest.withVelocity(velocity));
    }

    public void stopIntake() {
        intakeMotor.stopMotor();
    }

    public void stopFeeder() {
        feederMotor.stopMotor();
    }

    public void stopShooter() {
        shooterMotor.stopMotor();
    }

    public void stopAll() {
        stopIntake();
        stopShooter();
        stopFeeder();
    }
}
