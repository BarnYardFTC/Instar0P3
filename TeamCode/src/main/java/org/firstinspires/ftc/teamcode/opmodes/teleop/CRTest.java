package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.photon.PhotonCore;

import org.firstinspires.ftc.teamcode.general.BarnRobot;

@TeleOp(name = "CRTest", group = "Test")
public class CRTest extends CommandOpMode {
    BarnRobot robot;
    @Override
    public void initialize() {
        PhotonCore.enable();
        robot = BarnRobot.getInstance();
        robot.init(this);
//        robot.backTurret.setDefaultCommand(robot.backTurret.followOtherCommand(robot.frontTurret));
        robot.drive.follower.setPose(new Pose(8.6, 8.1, Math.toRadians(90)));
        robot.drive.setDefaultCommand(robot.drive.fieldCentricCommand());

        robot.backTurret.calibrateCommand().schedule();

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.CROSS).toggleWhenPressed(
                robot.backTurret.autoTrackCommand(),
                robot.backTurret.stopCommand()
        );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(
                robot.backTurret.setPowerCommand(-1))
                .whenInactive(robot.backTurret.setPowerCommand(0)
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whileActiveOnce(
                robot.backTurret.setPowerCommand(1))
                .whenInactive(robot.backTurret.setPowerCommand(0)
        );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
                robot.backTurret.setTgtCommand(0)
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(
                robot.backTurret.setTgtCommand(90)
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
                robot.backTurret.setTgtCommand(180)
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(
                robot.backTurret.setTgtCommand(-90)
        );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.TRIANGLE).whenPressed(
                robot.backTurret.correctByCommand(-130)
        );
    }

    @Override
    public void run() {
        super.run();
        robot.telemetry.addData("pose: ", robot.drive.follower.pose().toString());
        robot.telemetry.addData("closest basket: ", robot.frontTurret.getClosestBasket().toString());
//        robot.telemetry.addLine("_____ FRONT TURRET _____");
//        robot.telemetry.addData("front nominal ", robot.frontTurret.getNominalAngle());
//        robot.telemetry.addData("front tgt ", robot.frontTurret.getTgt());
        robot.telemetry.addLine("_____ BACK TURRET ______");
        robot.backTurret.displayTelemetry(robot.telemetry);
        robot.periodic();
    }
}