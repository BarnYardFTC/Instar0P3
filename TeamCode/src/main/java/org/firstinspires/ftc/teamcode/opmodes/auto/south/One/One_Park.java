package org.firstinspires.ftc.teamcode.opmodes.auto.south.One;

import static org.firstinspires.ftc.teamcode.opmodes.auto.south.SouthTemplate.*;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Autonomous (name = "South: 1", group = "Red South")
public class One_Park extends CommandOpMode {

    BarnRobot robot;

    @Override
    public void initialize() {
        OpModeData opModeData = new OpModeData(
                OpModeData.OpModeType.AUTONOMOUS,
                startPose
        );
        robot = BarnRobot.getInstance();
        robot.init(this, opModeData);
        robot.drive.follower.setPose(startPose);
        robot.commandGroups.closeBothGates();
        robot.backShooter.setDefaultCommand(
                robot.backShooter.operateShooterBasedOnDistance()
        );
        schedule(autoRoutine());
    }
    public Command autoRoutine() {
        return new SequentialCommandGroup(
                robot.backTurret.calibrateCommand(),
                robot.commandGroups.startCollecting(),
                robot.backTurret.setTgtCommand(75),
                new WaitCommand(2500),
                robot.commandGroups.autoShootingSequence(),
                robot.backTurret.setTgtCommand(90),
                new FollowPathCommand(robot.drive.follower, startToPark())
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
    }
}
