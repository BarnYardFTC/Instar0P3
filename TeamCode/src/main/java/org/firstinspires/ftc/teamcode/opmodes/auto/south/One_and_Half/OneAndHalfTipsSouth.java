package org.firstinspires.ftc.teamcode.opmodes.auto.south.One_and_Half;
import static org.firstinspires.ftc.teamcode.opmodes.auto.south.SouthTemplate.*;
import com.pedropathing.api.Paths;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Autonomous(name = "South: 1.5", group = "Red South")
public class OneAndHalfTipsSouth extends CommandOpMode {

    BarnRobot robot;
    private boolean lastCross = false;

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

        while (opModeInInit()){
            if (gamepad1.cross && !lastCross) {
                opModeData.setAllianceColor((opModeData.getAllianceColor() == OpModeData.AllianceColor.RED) ? OpModeData.AllianceColor.BLUE : OpModeData.AllianceColor.RED);
            }
            lastCross = gamepad1.cross;

            robot.telemetry.addData("Alliance color ", opModeData.getAllianceColor());
            robot.telemetry.update();
        }
        schedule(autoRoutine());
    }

    public Command autoRoutine() {
        return new SequentialCommandGroup(
                robot.backTurret.calibrateCommand(),
                robot.commandGroups.startCollecting(),
                robot.backTurret.setTgtCommand(75),
                new WaitCommand(2500),
                robot.commandGroups.autoShootingSequence(),
                new ParallelCommandGroup(
                        robot.backTurret.setTgtCommand(-105),
                        new FollowPathCommand(
                                robot.drive.follower,
                                Paths.path(
                                        goGardenCollect().with(Constants.foresightConfig.maxPathSpeed.at(0.3)),
                                        gardenToShoot()
                                )
                        )
                ),
                robot.commandGroups.autoShootingSequence(),
                robot.backTurret.setTgtCommand(90),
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