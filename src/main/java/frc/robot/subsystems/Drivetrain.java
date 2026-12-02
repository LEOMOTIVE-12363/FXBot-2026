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
import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.units.measure.LinearVelocity;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

import java.util.function.Supplier;

public class Drivetrain extends SubsystemBase {
    private final Distance TRACK_WIDTH = Units.Centimeters.of(66.4);
    private final Distance WHEEL_RADIUS = Units.Centimeters.of(7.5);
    private final LinearVelocity MAX_VELOCITY = Units.MetersPerSecond.of(3);
    private final AngularVelocity MAX_ANGULAR_VELOCITY = Units.RotationsPerSecond.of(1);

    private final TalonFX left = new TalonFX(0);
    private final TalonFX right = new TalonFX(1);

    public Drivetrain() {
        final var slotConfig = new Slot0Configs().withKP(2).withKS(0.15).withKV(1.1);
        final var feedbackConfig = new FeedbackConfigs().withSensorToMechanismRatio(74.0/8);
        left.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive));
        left.getConfigurator().apply(slotConfig);
        left.getConfigurator().apply(feedbackConfig);
        right.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.CounterClockwise_Positive));
        right.getConfigurator().apply(slotConfig);
        right.getConfigurator().apply(feedbackConfig);
    }

    private void drive(double velocity, double rotate) {
        var v = velocity * MAX_VELOCITY.in(Units.MetersPerSecond);
        var r = rotate * MAX_ANGULAR_VELOCITY.in(Units.RadiansPerSecond) * TRACK_WIDTH.in(Units.Meters) / 2;
        var leftAngularVelocity = Units.RadiansPerSecond.of((v - r) / WHEEL_RADIUS.in(Units.Meters));
        var rightAngularVelocity = Units.RadiansPerSecond.of((v + r) / WHEEL_RADIUS.in(Units.Meters));

        left.setControl(new VelocityVoltage(leftAngularVelocity));
        right.setControl(new VelocityVoltage(rightAngularVelocity));
    }

    public Command drive(Supplier<Double> velocity, Supplier<Double> rotate) {
        return run(() -> drive(velocity.get(), rotate.get()));
    }

    public Command brake() {
        return startEnd(() -> {
            left.setControl(new StaticBrake());
            right.setControl(new StaticBrake());
        }, () -> {
            left.stopMotor();
            right.stopMotor();
        });
    }
}

