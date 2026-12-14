package org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance.RedStaticAllianceTemplate.*;


import com.seattlesolvers.solverslib.command.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@Autonomous(name = "SouthPreloadPark", group = "Red South")
public class SouthPreloadPark extends CommandOpMode {

    BarnRobot robot;

    @Override
    public void initialize() {
        OpModeData opModeData = new OpModeData(
                OpModeData.AllianceColor.RED,
                OpModeData.OpModeType.AUTONOMOUS,
                startPose
        );
        robot = BarnRobot.getInstance();
        robot.init(this, opModeData);
        robot.drive.follower.setPose(startPose);
        robot.commandGroups.closeBothGates();
        robot.commandGroups.startCollecting();
        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance(opModeData.allianceColor));
        schedule(autoRoutine());
    }

    public Command autoRoutine(){
        return new SequentialCommandGroup(
                robot.commandGroups.setTurretTargetAngles(78, 78),
                new WaitCommand(1000),
                robot.commandGroups.autoShootingSequence(),
                robot.commandGroups.setTurretTargetAngles(-95, -95),
                new FollowPathCommand(robot.drive.follower, goCollectLineNShoot()),
                new WaitCommand(1000),
                robot.commandGroups.autoShootingSequence(),
                robot.commandGroups.setTurretTargetAngles(0, 0),
                new FollowPathCommand(robot.drive.follower, goParkNorth())
        );
    }

    @Override
    public void run() {
        robot.periodic();
        super.run();
    }

    @Override
    public void end() {
        super.end();
        OpModeData.lastPose = robot.drive.follower.pose();
    }
}
