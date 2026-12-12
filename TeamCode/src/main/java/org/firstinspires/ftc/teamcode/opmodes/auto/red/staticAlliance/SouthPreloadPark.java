package org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance.RedStaticAllianceTemplate.*;


import com.seattlesolvers.solverslib.command.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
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
        robot.backGate.closeCommand();
        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance(opModeData.allianceColor));
        schedule(autoRoutine());
    }

    public Command autoRoutine(){
        return new SequentialCommandGroup(
                robot.backShooter.setGoalSideCommand(Shooter.GOAL_SIDES.SOUTH),
                robot.backTurret.setTgtCommand(78),
                new WaitCommand(1000),
                new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),
                new ParallelCommandGroup(robot.frontGate.openCommand(), robot.backGate.openCommand()),
                new WaitCommand(4000),
                new ParallelCommandGroup(robot.frontGate.closeCommand(), robot.backGate.closeCommand()),
                robot.backTurret.setTgtCommand(-95),
                new FollowPathCommand(robot.drive.follower, goCollectLineNShoot()),
                new ParallelCommandGroup(robot.intake.disableCommand(), robot.transfer.disableCommand()),
                robot.backShooter.setGoalSideCommand(Shooter.GOAL_SIDES.NORTH),
                new WaitCommand(1000),
//                new WaitCommand(5000), // time to aim turret by hands
                new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),
                new ParallelCommandGroup(robot.frontGate.openCommand(), robot.backGate.openCommand()),
                new WaitCommand(4000),
                new ParallelCommandGroup(robot.frontGate.closeCommand(), robot.backGate.closeCommand()),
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
