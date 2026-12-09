package org.firstinspires.ftc.teamcode.opmodes.auto.red.north;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.north.RedNorthTemplate.*;


import com.pedropathing.follower.Follower;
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
                new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),
                new FollowPathCommand(robot.drive.follower, collectLine()),
                new WaitCommand(200),
                new ParallelCommandGroup(robot.intake.disableCommand(), robot.transfer.disableCommand()),
                new FollowPathCommand(robot.drive.follower, lineToShoot()),
                new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),
                new ParallelCommandGroup(robot.frontGate.openCommand(), robot.backGate.openCommand()),
                new WaitCommand(4000),
                new ParallelCommandGroup(robot.frontGate.closeCommand(), robot.backGate.closeCommand()),
                new FollowPathCommand(robot.drive.follower, shootToPark())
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
