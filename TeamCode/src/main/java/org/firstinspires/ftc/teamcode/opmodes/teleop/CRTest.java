package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

@TeleOp(name = "CRTest", group = "Test")
public class CRTest extends CommandOpMode {
    Turret backTurret;
    GamepadEx gamepad;

    @Override
    public void initialize() {
        backTurret = new Turret(this.hardwareMap, "backTurret", "backTurretEncoder");
        gamepad = new GamepadEx(this.gamepad1);
        gamepad.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(backTurret.trackPositionCommand(new Pose(0,0)));
        gamepad.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(backTurret.addTgtCommand(10));
        gamepad.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(backTurret.addTgtCommand(-10));
    }

    @Override
    public void run() {
        super.run();
        BarnRobot.getInstance().telemetry.addData("Back Turret", backTurret.getNominalAngle());
        BarnRobot.getInstance().telemetry.addData("Back Raw angle", backTurret.getAbsoluteAngle());
        BarnRobot.getInstance().telemetry.addData("Back Target angle", backTurret.getTgt());
        BarnRobot.getInstance().telemetry.update();
    }
}
