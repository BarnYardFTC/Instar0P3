package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;

import java.util.ArrayList;

@TeleOp(name="LimelightIntakeTest", group="test")
public class LimelightIntakeTest extends CommandOpMode {
    BarnRobot robot = BarnRobot.getInstance();
    @Override
    public void initialize() {
        robot.init(this);
    }

    @Override
    public void run() {
        super.run();        telemetry.update();
        robot.periodic();

    }

    @Override
    public void end() {
        super.end();
    }
}
