package org.firstinspires.ftc.teamcode.opmodes.auto.north;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.*;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.goShoot;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.goCollect;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.goPark;

import com.pedropathing.api.Paths;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Autonomous(name = "NorthPreloadPark", group = "Red North")
public class NorthPreloadPark extends CommandOpMode {

    BarnRobot robot;

    @Override
    public void initialize() {
        OpModeData opModeData = new OpModeData(
                OpModeData.OpModeType.AUTONOMOUS,
                start
        );
        robot = BarnRobot.getInstance();
        robot.init(this, opModeData);
        robot.drive.follower.setPose(start);
        robot.commandGroups.closeBothGates();
//        robot.backShooter.setDefaultCommand(
//                robot.backShooter.operateShooterBasedOnDistance()
//        );
        schedule(autoRoutine());
    }



    public Command autoRoutine(){
        return new SequentialCommandGroup(
                robot.backShooter.setPowerCommand(0.6),
                robot.backTurret.calibrateCommand(),
                robot.commandGroups.startCollecting(),
                robot.backTurret.setTgtCommand(0),
                new WaitCommand(2500),
                new FollowPathCommand(robot.drive.follower, goCollect()),
                robot.backTurret.setTgtCommand(-18),
                new WaitCommand(1800),
                new FollowPathCommand(robot.drive.follower, goShoot()),
                new WaitCommand(500),
                robot.commandGroups.autoShootingSequence(),
                robot.backTurret.setTgtCommand(90),
                new FollowPathCommand(robot.drive.follower, goPark())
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
    }
}
