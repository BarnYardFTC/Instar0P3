package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.photon.PhotonCore;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

import java.util.ArrayList;

@TeleOp(name = "Test teleop", group = "Test")
public class TestTeleop extends CommandOpMode {
    private static final ArrayList<String> binds = new ArrayList<>();
    private static final BarnRobot robot = BarnRobot.getInstance();

    @Override
    public void initialize() {
        PhotonCore.enable();
        OpModeData opModeData = new OpModeData(
                OpModeData.AllianceColor.RED,
                OpModeData.OpModeType.TELEOP,
                OpModeData.lastPose != null ? OpModeData.lastPose : new Pose(8.6, 8.1, Math.toRadians(90))
        );
        robot.init(this, opModeData);
        robot.drive.setDefaultCommand(robot.drive.fieldCentricCommand());
        robot.drive.follower.setPose(opModeData.initalPose);

        robot.backShooter.setGoalSide(Shooter.GOAL_SIDES.SOUTH);
//        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance(TeleopTemplate.ALLIANCE_COLOR.RED));

        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.intake.enableWithPowerCommand(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER)),
                                robot.transfer.enableIfReady(() -> robot.backShooter.getReadiness())
                        )
                )
                .whenInactive(
                        new ParallelCommandGroup(
                                robot.intake.disableCommand(),
                                robot.transfer.disableCommand()
                        )
                );

        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.transfer.enableWithPowerCommand(() -> -robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)),
                                robot.intake.enableWithPowerCommand(() -> -robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER))
                        )
                )
                .whenInactive(
                        new ParallelCommandGroup(
                                robot.transfer.disableCommand(),
                                robot.intake.disableCommand()
                        )
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.A)
                .toggleWhenPressed(
                        robot.backShooter.setGoalSideCommand(Shooter.GOAL_SIDES.SOUTH),
                        robot.backShooter.setGoalSideCommand(Shooter.GOAL_SIDES.NORTH)
                        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.B)
                .toggleWhenPressed(
                        robot.backShooter.stopShooter(),
                        robot.backShooter.operateShooterBasedOnDistance(OpModeData.AllianceColor.RED)
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
                .toggleWhenPressed(
                        robot.backGate.openCommand(),
                        robot.backGate.closeCommand()
                );
//        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
//                .whenPressed(
//                        robot.fcs.adjustByCommand(-10)
//                );
//        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
//                .whenPressed(
//                        robot.fcs.adjustByCommand(10)
//                );
    }

    @Override
    public void run() {
        super.run();
        robot.telemetry.addData("Distance to cell: ", robot.backShooter.getDistanceToGoalMM(robot.drive.follower.pose().x(), robot.drive.follower.pose().y(), robot.drive.follower.pose().heading(), robot.opModeData.allianceColor));
        robot.backShooter.displayTelemetry(robot.telemetry);

        robot.periodic();
    }

//    power1 = 0.55
//    rpm1 = 2914
//    voltage1 = 13.15
//    volts1 = 7.2325
//    kV = 0.00211667
//    kS = 1.06452362
//
//    power2 = 0.75
//    rpm2 = 4114
//    voltage2 = 13.03
//    volts2 = 9.7725


}
