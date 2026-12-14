package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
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
        robot.drive.follower.update();

        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance(opModeData.allianceColor));
        robot.frontShooter.setDefaultCommand(robot.frontShooter.operateShooterBasedOnDistance(opModeData.allianceColor));


        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.intake.pulseIntakeCommand(),
                                robot.transfer.enableCommand()
                        )
                )
                .whenInactive(
                        robot.commandGroups.stopCollecting()
                );

        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.commandGroups.openBothGates(),
                                robot.transfer.enableIfReady(() -> robot.frontShooter.getReadiness() && robot.backShooter.getReadiness()),//&& robot.backShooter.getReadiness
                                robot.intake.enableCommand()
                        )
                )
                .whenInactive(
                        new ParallelCommandGroup(
                                robot.commandGroups.closeBothGates(),
                                robot.commandGroups.stopCollecting()
                        )
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.A)
                .toggleWhenPressed(
                        robot.commandGroups.setShooterGoal(Shooter.GOAL_SIDES.SOUTH),
                        robot.commandGroups.setShooterGoal(Shooter.GOAL_SIDES.NORTH)
                        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.B)
                .toggleWhenPressed(
                        robot.commandGroups.deactivateShooters(),
                        robot.commandGroups.activateShooters(opModeData.allianceColor)
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
                .toggleWhenPressed(
                        robot.backGate.openCommand(),
                        robot.backGate.closeCommand()
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_UP)
                .toggleWhenPressed(
                        robot.frontGate.openCommand(),
                        robot.frontGate.closeCommand()
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.X)
                .toggleWhenPressed(
                        robot.commandGroups.reverseCollecting(),
                        robot.commandGroups.stopCollecting()
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.Y)
                .whenPressed(
                        opModeData.resetPositionCommand(new Pose(8.6, 8.1, Math.toRadians(90)), robot)
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
                .whenPressed(
                        robot.commandGroups.addTurretTargetAngles(-10, -10)
                );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whenPressed(
                        robot.commandGroups.addTurretTargetAngles(10, 10)
                );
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
