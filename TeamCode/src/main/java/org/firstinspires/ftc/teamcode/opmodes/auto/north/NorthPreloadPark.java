package org.firstinspires.ftc.teamcode.opmodes.auto.north;

import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.*;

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

    // --- Shooter & Path Constants ---
    private static final double SHOOTER_POWER = 0.6;
    private static final double COLLECT_MAX_PATH_SPEED = 0.3; // fraction of max speed (0.0 - 1.0)

    // --- Timing Constants (milliseconds) ---
    private static final long PRELOAD_SPINUP_WAIT_MS = 2500;

    // --- Turret Target Angles (North side) ---
    private static final int PRELOAD_TURRET_ANGLE = 0;
    private static final int COLLECT_SHOT_TURRET_ANGLE = -18;
    private static final int PARK_TURRET_ANGLE = 90;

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
        schedule(autoRoutine());
    }

    public Command autoRoutine() {
        return new SequentialCommandGroup(
                robot.backTurret.calibrateCommand(),
                robot.commandGroups.startCollecting(),
                robot.backTurret.setTgtCommand(PRELOAD_TURRET_ANGLE),
//                new WaitCommand(PRELOAD_SPINUP_WAIT_MS),
    //                robot.commandGroups.autoShootingSequence(),
                new FollowPathCommand(robot.drive.follower ,goCollect()),
                robot.backTurret.setTgtCommand(COLLECT_SHOT_TURRET_ANGLE),
//                robot.commandGroups.autoShootingSequence(),
                robot.backTurret.setTgtCommand(PARK_TURRET_ANGLE),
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
    }
}