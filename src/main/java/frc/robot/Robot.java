package frc.robot;

import edu.wpi.first.net.WebServer;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj2.command.CommandScheduler;

public class Robot extends TimedRobot
{
    private final RobotContainer robotContainer;

    public Robot()
    {
        WebServer.start(5800, Filesystem.getDeployDirectory().getPath());
        robotContainer = new RobotContainer();
    }
    
    @Override
    public void robotPeriodic()
    {
        CommandScheduler.getInstance().run();
    }
}
