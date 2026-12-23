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
        public static final double kDriverDeadband = 0.06;
        public static final String kDefaultControllerLayout = "Xbox";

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

    public static final class AutonomousConstants {
        public static final String kDriveDistanceKey = "Auto/Drive Distance (m)";
        public static final double kDefaultDriveDistanceMeters = 1.8;
        public static final double kMinDriveDistanceMeters = 0.0;
        public static final double kMaxDriveDistanceMeters = 2.4;
        public static final double kBackwardDirectionSign = -1.0;
        public static final double kForwardDirectionSign = 1.0;

        public static final double kHubFrontDriveDistanceMeters = 1.0;
        public static final double kHubFrontShooterTargetSpeedRps = 25.0;
        public static final double kHubCornerDriveDistanceMeters = 1.3;
        public static final double kHubCornerShooterTargetSpeedRps = 26.5;

        public static final double kDrivePositionKP = 1.5;
        public static final double kDrivePositionKI = 0.5;
        public static final double kDrivePositionKD = 0.0;
        public static final double kDriveIntegratorRange = 0.3;
        public static final double kDriveMaxOutput = 0.4;
        public static final double kDriveOutputSlewRatePerSecond = 0.8;
        public static final double kDriveToleranceMeters = 0.02;
        public static final double kDriveSettleVelocityMetersPerSecond = 0.15;
        public static final double kDriveTimeoutSeconds = 8.0;
        public static final double kShotWindowSeconds = 2.0;

        private AutonomousConstants() {}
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
        public static final String kAutoShooterTargetSpeedKey = "Auto/Target Speed (RPS)";
        public static final String kShooterCurrentSpeedKey = "Scorer/Current Speed (RPS)";
        public static final String kAntiJamEnabledKey = "Scorer/Anti-Jam Enabled";
        public static final boolean kDefaultAntiJamEnabled = false;
        public static final double kDefaultShooterTargetSpeedRps = 30.0;
        public static final double kDefaultAutoShooterTargetSpeedRps = 45.0;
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
        public static final String kAutoSelectorKey = "Auto Selector";
        public static final String kAutoDirectionKey = "Auto Direction";
        public static final String kControllerLayoutKey = "Controller Layout";
        public static final String kAutoStopKey = "A-Stop";
        public static final String kEmergencyStopKey = "E-Stop";

        private DashboardConstants() {}
    }
}
