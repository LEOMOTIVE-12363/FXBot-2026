package frc.robot;

import edu.wpi.first.net.WebServer;
import edu.wpi.first.networktables.NetworkTableEntry;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.Constants.DashboardConstants;

public class Robot extends TimedRobot {
    private final NetworkTableEntry autoStopEntry = NetworkTableInstance.getDefault()
            .getEntry("/SmartDashboard/" + DashboardConstants.kAutoStopKey);
    private final NetworkTableEntry emergencyStopEntry = NetworkTableInstance.getDefault()
            .getEntry("/SmartDashboard/" + DashboardConstants.kEmergencyStopKey);
    private Command autonomousCommand;
    private boolean autoStopped;
    private boolean emergencyStopped;
    private final RobotContainer robotContainer;

    public Robot() {
        autoStopEntry.setDefaultBoolean(false);
        emergencyStopEntry.setDefaultBoolean(false);
        WebServer.start(
                DashboardConstants.kLayoutServerPort,
                Filesystem.getDeployDirectory().getPath());
        robotContainer = new RobotContainer();
    }

    @Override
    public void robotPeriodic() {
        emergencyStopped = emergencyStopEntry.getBoolean(false);
        if (emergencyStopped) {
            CommandScheduler.getInstance().cancelAll();
            robotContainer.stopAll();
            return;
        }
        CommandScheduler.getInstance().run();
    }

    @Override
    public void disabledInit() {}

    @Override
    public void disabledPeriodic() {}

    @Override
    public void autonomousInit() {
        autoStopped = false;
        autoStopEntry.setBoolean(false);
        robotContainer.onAutoInit();
        autonomousCommand = robotContainer.getAutonomousCommand();
        if (autonomousCommand != null) {
            CommandScheduler.getInstance().schedule(autonomousCommand);
        }
    }

    @Override
    public void autonomousPeriodic() {
        if (!autoStopped && autoStopEntry.getBoolean(false)) {
            autoStopped = true;
            if (autonomousCommand != null) {
                CommandScheduler.getInstance().cancel(autonomousCommand);
            }
        }
        if (autoStopped) {
            robotContainer.stopAll();
        }
    }

    @Override
    public void teleopInit() {
        autoStopped = false;
        autoStopEntry.setBoolean(false);
        if (autonomousCommand != null) {
            CommandScheduler.getInstance().cancel(autonomousCommand);
        }
    }

    @Override
    public void teleopPeriodic() {}

    @Override
    public void testInit() {
        CommandScheduler.getInstance().cancelAll();
    }

    @Override
    public void testPeriodic() {}

    @Override
    public void simulationInit() {}

    @Override
    public void simulationPeriodic() {}
}
