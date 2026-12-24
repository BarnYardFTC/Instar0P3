package org.firstinspires.ftc.teamcode.opmodes.auto.south;
import static org.firstinspires.ftc.teamcode.opmodes.auto.south.SouthTemplate.*;

import com.seattlesolvers.solverslib.command.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Autonomous(name = "SouthPreloadPark", group = "Red South")
public class SouthPreloadPark extends CommandOpMode {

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
        robot.backShooter.setDefaultCommand(
                robot.backShooter.operateShooterBasedOnDistance()
        );
        robot.intake.setDefaultCommand(
                robot.intake.pulseIntakeCommand()
        );
        robot.transfer.setDefaultCommand(robot.transfer.enableIfReady(() -> robot.backShooter.getReadiness()));
        schedule(autoRoutine());
    }

    public Command autoRoutine() {
        return new SequentialCommandGroup(
                robot.backTurret.setTgtCommand(173),
                new WaitCommand(1000),
                robot.commandGroups.autoShootingSequence(),
                new FollowPathCommand(robot.drive.follower, goCollect(), 0.7),
                new WaitCommand(1800),
                robot.backTurret.setTgtCommand(-20),
                new FollowPathCommand(robot.drive.follower, goShoot()),
                robot.commandGroups.autoShootingSequence(),
                new FollowPathCommand(robot.drive.follower, goPark())
        );
    }

    @Override
    public void run() {
        robot.backTurret.displayTelemetry(robot.telemetry);
        robot.periodic();
        super.run();
    }

    @Override
    public void end() {
        super.end();
        OpModeData.lastPose = robot.drive.follower.pose();
    }
}