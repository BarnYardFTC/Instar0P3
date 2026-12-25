package org.firstinspires.ftc.teamcode.opmodes.auto.south;
import static org.firstinspires.ftc.teamcode.opmodes.auto.south.SoutTemplate.*;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Autonomous(name = "Sout`PreloadPark", group = "Red South")
public class SoutPreloadPark extends CommandOpMode {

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
//        robot.intake.setDefaultCommand(
//                robot.intake.pulseIntakeCommand()
//        );
        robot.backTurret.setDefaultCommand(robot.backTurret.autoTrackCommand());
        schedule(autoRoutine());
    }

    public Command autoRoutine() {
        return new SequentialCommandGroup(
                robot.commandGroups.startCollecting(),
                new WaitCommand(1000),
                robot.commandGroups.autoShootingSequence(),
                new FollowPathCommand(robot.drive.follower, goGardenCollect(), 0.5),
                new FollowPathCommand(robot.drive.follower, gardenToShoot()),
                robot.commandGroups.autoShootingSequence(),
                new FollowPathCommand(robot.drive.follower, shootToPark())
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