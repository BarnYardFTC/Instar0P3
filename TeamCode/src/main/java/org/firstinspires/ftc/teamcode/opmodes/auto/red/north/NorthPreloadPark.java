package org.firstinspires.ftc.teamcode.opmodes.auto.red.north;
import static org.firstinspires.ftc.teamcode.opmodes.auto.red.north.RedNorthTemplate.*;


import com.seattlesolvers.solverslib.command.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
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

        schedule(autoRoutine());
    }

    public Command autoRoutine(){
        return new SequentialCommandGroup(
                new FollowPathCommand(robot.drive.follower, collectLine()),
                new FollowPathCommand(robot.drive.follower, lineToShoot()),
                new FollowPathCommand(robot.drive.follower, lineToShoot())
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
