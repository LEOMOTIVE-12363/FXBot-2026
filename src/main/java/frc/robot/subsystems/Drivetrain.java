package frc.robot.subsystems;

import com.ctre.phoenix6.configs.FeedbackConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.controls.StaticBrake;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.DrivetrainConstants;

public class Drivetrain extends SubsystemBase {
    private final TalonFX leftMotor = new TalonFX(DrivetrainConstants.kLeftMotorCanId);
    private final TalonFX rightMotor = new TalonFX(DrivetrainConstants.kRightMotorCanId);

    private final VelocityVoltage leftVelocityRequest =
            new VelocityVoltage(Units.RadiansPerSecond.of(0));
    private final VelocityVoltage rightVelocityRequest =
            new VelocityVoltage(Units.RadiansPerSecond.of(0));
    private final StaticBrake brakeRequest = new StaticBrake();

    public Drivetrain() {
        Slot0Configs slotConfigs = new Slot0Configs()
                .withKP(DrivetrainConstants.kVelocityKP)
                .withKS(DrivetrainConstants.kVelocityKS)
                .withKV(DrivetrainConstants.kVelocityKV);
        FeedbackConfigs feedbackConfigs = new FeedbackConfigs()
                .withSensorToMechanismRatio(DrivetrainConstants.kSensorToMechanismRatio);

        leftMotor.getConfigurator().apply(
                new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive));
        leftMotor.getConfigurator().apply(slotConfigs);
        leftMotor.getConfigurator().apply(feedbackConfigs);

        rightMotor.getConfigurator().apply(
                new MotorOutputConfigs().withInverted(InvertedValue.CounterClockwise_Positive));
        rightMotor.getConfigurator().apply(slotConfigs);
        rightMotor.getConfigurator().apply(feedbackConfigs);
    }

    public void drive(double normalizedVelocity, double normalizedRotation) {
        double linearVelocityMetersPerSecond = normalizedVelocity
                * DrivetrainConstants.kMaxLinearVelocity.in(Units.MetersPerSecond);
        double rotationalComponentMetersPerSecond = normalizedRotation
                * DrivetrainConstants.kMaxAngularVelocity.in(Units.RadiansPerSecond)
                * DrivetrainConstants.kTrackWidth.in(Units.Meters)
                / 2.0;

        AngularVelocity leftWheelVelocity = Units.RadiansPerSecond.of(
                (linearVelocityMetersPerSecond - rotationalComponentMetersPerSecond)
                        / DrivetrainConstants.kWheelRadius.in(Units.Meters));
        AngularVelocity rightWheelVelocity = Units.RadiansPerSecond.of(
                (linearVelocityMetersPerSecond + rotationalComponentMetersPerSecond)
                        / DrivetrainConstants.kWheelRadius.in(Units.Meters));

        leftMotor.setControl(leftVelocityRequest.withVelocity(leftWheelVelocity));
        rightMotor.setControl(rightVelocityRequest.withVelocity(rightWheelVelocity));
    }

    public void brake() {
        leftMotor.setControl(brakeRequest);
        rightMotor.setControl(brakeRequest);
    }

    public void stop() {
        leftMotor.stopMotor();
        rightMotor.stopMotor();
    }
}
