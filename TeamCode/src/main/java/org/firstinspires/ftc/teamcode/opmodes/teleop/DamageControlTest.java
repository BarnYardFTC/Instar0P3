package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.subsystems.ProtectedIntake;

@TeleOp(name = "Damage Control Test", group = "Test")
public class DamageControlTest extends CommandOpMode {
    ProtectedIntake intake;
    GamepadEx gamepadEx;
    @Override
    public void initialize() {
        intake  = new ProtectedIntake(this.hardwareMap, "intake");
        gamepadEx = new GamepadEx(this.gamepad1);
        gamepadEx.getGamepadButton(GamepadKeys.Button.CROSS).whenPressed(() -> intake.getApexCommand(new Double[]{-1.0, 1.0}, 0));
        gamepadEx.getGamepadButton(GamepadKeys.Button.CIRCLE).whenPressed(() -> intake.fallBack());
    }
}
