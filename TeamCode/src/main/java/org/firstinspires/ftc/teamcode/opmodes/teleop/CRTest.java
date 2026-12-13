package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import org.firstinspires.ftc.teamcode.general.BarnRobot;

@TeleOp(name = "CRTest", group = "Test")
public class CRTest extends CommandOpMode {
    BarnRobot robot;
    @Override
    public void initialize() {
        robot = BarnRobot.getInstance();
        robot.turretTestInit(this);
        robot.drive.follower.setPose(new Pose(13.1, 118.5, 180));
        robot.drive.setDefaultCommand(robot.drive.fieldCentricCommand());

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.CROSS).toggleWhenPressed(
                robot.fcs.runAutomatic(),
                robot.fcs.traverseToCommand(robot.frontTurret.getTgt())
        );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(
                robot.fcs.turnLeftCommand()
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whileActiveOnce(
                robot.fcs.turnRightCommand()
        );

        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
                robot.fcs.traverseToCommand(0)
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(
                robot.fcs.traverseToCommand(90)
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
                robot.fcs.traverseToCommand(180)
        );
        robot.gamepadEx1.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(
                robot.fcs.traverseToCommand(-90)
        );
    }

    @Override
    public void run() {
        super.run();
        robot.telemetry.addData("pose: ", robot.drive.follower.pose().toString());
        robot.telemetry.addLine("_____ FRONT TURRET _____");
        robot.telemetry.addData("front nominal: ", robot.frontTurret.getNominalAngle());
        robot.telemetry.addData("front tgt: ", robot.frontTurret.getTgt());
        robot.telemetry.addLine("_____ BACK TURRET ______");
        robot.telemetry.addData("back nominal: ", robot.backTurret.getNominalAngle());
        robot.telemetry.addData("back tgt: ", robot.backTurret.getTgt());
        robot.periodic();
    }
}