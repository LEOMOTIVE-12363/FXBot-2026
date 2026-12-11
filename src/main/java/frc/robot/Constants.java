package frc.robot;

import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.units.measure.LinearVelocity;

public final class Constants {
    private Constants() {}

    public static final class OperatorConstants {
        public static final int kDriverControllerPort = 0;
        public static final double kTriggerThreshold = 0.1;

        private OperatorConstants() {}
    }

    public static final class DrivetrainConstants {
        public static final int kLeftMotorCanId = 0;
        public static final int kRightMotorCanId = 1;

        public static final Distance kTrackWidth = Units.Centimeters.of(66.4);
        public static final Distance kWheelRadius = Units.Centimeters.of(7.5);
        public static final LinearVelocity kMaxLinearVelocity = Units.MetersPerSecond.of(3);
        public static final AngularVelocity kMaxAngularVelocity = Units.RotationsPerSecond.of(1);

        public static final double kVelocitySlewRatePerSecond = 1.0;
        public static final double kRotationSlewRatePerSecond = 5.0;
        public static final double kSensorToMechanismRatio = 74.0 / 8.0;
        public static final double kVelocityKP = 2.0;
        public static final double kVelocityKS = 0.15;
        public static final double kVelocityKV = 1.1;

        private DrivetrainConstants() {}
    }

    public static final class ScorerConstants {
        public static final int kIntakeMotorCanId = 2;
        public static final int kFeederMotorCanId = 3;
        public static final int kShooterMotorCanId = 4;

        public static final double kIntakeVoltage = 4.0;
        public static final double kOuttakeVoltage = -4.0;
        public static final double kFeederForwardVoltage = 4.0;
        public static final double kFeederReverseVoltage = -4.0;

        public static final String kShooterTargetSpeedKey = "Scorer/Target Speed (RPS)";
        public static final String kShooterCurrentSpeedKey = "Scorer/Current Speed (RPS)";
        public static final String kAntiJamEnabledKey = "Scorer/Anti-Jam Enabled";
        public static final boolean kDefaultAntiJamEnabled = false;
        public static final double kDefaultShooterTargetSpeedRps = 45.0;
        public static final double kMinShooterTargetSpeedRps = 0.0;
        public static final double kMaxShooterTargetSpeedRps = 45.0;
        public static final AngularVelocity kShooterVelocityTolerance = Units.RotationsPerSecond.of(3);

        public static final double kShooterSensorToMechanismRatio = 35.0 / 20.0;
        public static final double kShooterKP = 1.0;
        public static final double kShooterKS = 0.2;
        public static final double kShooterKV = 0.2;

        private ScorerConstants() {}
    }

    public static final class DashboardConstants {
        public static final int kLayoutServerPort = 5800;

        private DashboardConstants() {}
    }
}
