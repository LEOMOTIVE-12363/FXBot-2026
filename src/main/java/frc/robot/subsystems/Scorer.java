package frc.robot.subsystems;


import com.ctre.phoenix6.configs.FeedbackConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Scorer extends SubsystemBase {
    private final VoltageOut intakeOutput = new VoltageOut(Units.Volts.of(4));
    private final VoltageOut outtakeOutput = new VoltageOut(Units.Volts.of(-4));
    private final VoltageOut feederOutput = new VoltageOut(Units.Volts.of(4));
    private final VoltageOut feederOutputReversed = new VoltageOut(Units.Volts.of(-4));
    private final VelocityVoltage shooterOutput = new VelocityVoltage(Units.RotationsPerSecond.of(50));
    private final AngularVelocity shooterTolerance = Units.RotationsPerSecond.of(3);

    private final TalonFX intake = new TalonFX(2);
    private final TalonFX feeder = new TalonFX(3);
    private final TalonFX shooter = new TalonFX(4);

    public Scorer() {
        intake.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive).withNeutralMode(NeutralModeValue.Brake));
        intake.getConfigurator().apply(new Slot0Configs());
        feeder.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive).withNeutralMode(NeutralModeValue.Brake));
        feeder.getConfigurator().apply(new Slot0Configs());
        shooter.getConfigurator().apply(new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive));
        shooter.getConfigurator().apply(new Slot0Configs().withKP(1).withKS(0.2).withKV(0.2));
        shooter.getConfigurator().apply(new FeedbackConfigs().withSensorToMechanismRatio(35.0 / 20));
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
            intake.setControl(intakeOutput);
            shooter.setControl(shooterOutput);
            if (shooter.getVelocity().getValue().isNear(shooterOutput.getVelocityMeasure(), shooterTolerance)) {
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

