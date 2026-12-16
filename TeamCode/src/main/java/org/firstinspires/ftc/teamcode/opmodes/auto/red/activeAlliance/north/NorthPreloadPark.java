package org.firstinspires.ftc.teamcode.opmodes.auto.red.activeAlliance.north;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.activeAlliance.north.RedNorthTemplate.*;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance.RedStaticAllianceTemplate.goCollectLineNShoot;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance.RedStaticAllianceTemplate.goParkNorth;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance.RedStaticAllianceTemplate.startPose;


import com.seattlesolvers.solverslib.command.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Autonomous(name = "NorthPreloadPark", group = "Red North")
public class NorthPreloadPark extends CommandOpMode {

    BarnRobot robot;

    @Override
    public void initialize() {
        OpModeData opModeData = new OpModeData(
                OpModeData.AllianceColor.RED,
                OpModeData.OpModeType.AUTONOMOUS,
                start
        );
        robot = BarnRobot.getInstance();
        robot.init(this, opModeData);
        robot.drive.follower.setPose(start);
        robot.commandGroups.closeBothGates();
        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance(opModeData.allianceColor));
        robot.intake.setDefaultCommand(robot.intake.pulseIntakeCommand());
        schedule(autoRoutine());
    }



    public Command autoRoutine(){
        return new SequentialCommandGroup(
                robot.transfer.enableCommand(),
                robot.backTurret.setTgtCommand(78),
//                robot.commandGroups.setTurretTargetAngles(78, 78),
                new WaitCommand(1000),
                robot.commandGroups.autoShootingSequence(),
//                robot.commandGroups.setTurretTargetAngles(-95, -95),
                robot.backTurret.setTgtCommand(-95),
                new FollowPathCommand(robot.drive.follower, goCollectGarden()),
                new WaitCommand(500),
                new FollowPathCommand(robot.drive.follower, goShootNorth()),
                robot.commandGroups.autoShootingSequence(),
                robot.backTurret.setTgtCommand(0),
//                robot.commandGroups.setTurretTargetAngles(0, 0),
                new FollowPathCommand(robot.drive.follower, parkFromNorth())
                );
    }
//    public Command autoRoutine(){
//        return new SequentialCommandGroup(
//                robot.transfer.enableCommand(),
//                robot.commandGroups.setTurretTargetAngles(78, 78),
//
//
//                new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),
//                new ParallelCommandGroup(robot.frontGate.openCommand(), robot.backGate.openCommand()),
//                new WaitCommand(4000),
//                new ParallelCommandGroup(robot.frontGate.closeCommand(), robot.backGate.closeCommand()),
//                new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),
//                new FollowPathCommand(robot.drive.follower, path1()),
//                new WaitCommand(1000),
//                new ParallelCommandGroup(robot.intake.disableCommand(), robot.transfer.disableCommand()),
//                new FollowPathCommand(robot.drive.follower, path2()),
//                new WaitCommand(5000), // time to aim turret by hands
//                new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),
//                new ParallelCommandGroup(robot.frontGate.openCommand(), robot.backGate.openCommand()),
//                new WaitCommand(4000),
//                new ParallelCommandGroup(robot.frontGate.closeCommand(), robot.backGate.closeCommand()),
//                new FollowPathCommand(robot.drive.follower, path3())
//                );
//    }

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
