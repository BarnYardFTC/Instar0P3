package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.subsystems.Gate;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

@TeleOp(name = "Gate tuning", group = "Tuning")
public class GateTuning extends CommandOpMode {
    Gate backGate;
    GamepadEx gamepad;

    @Override
    public void initialize() {
        backGate = new Gate(this.hardwareMap, "backGate", 0.7, 0.25);
        gamepad = new GamepadEx(this.gamepad1);
    }

    @Override
    public void run() {
        super.run();
//        BarnRobot.getInstance().telemetry.update();
    }
}
