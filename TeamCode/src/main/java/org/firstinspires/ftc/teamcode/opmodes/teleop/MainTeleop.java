package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;

import java.util.ArrayList;

@TeleOp(name = "Main Teleop", group = "main")
public class MainTeleop extends CommandOpMode {

    @Override
    public void initialize() {
        OpModeData opModeData = new OpModeData(
                OpModeData.AllianceColor.RED,
                OpModeData.OpModeType.TELEOP,
                OpModeData.lastPose != null ? OpModeData.lastPose : new Pose(8.6, 8.1, Math.toRadians(90))
        );

        TeleopTemplate.apply(this, true, opModeData);
    }

    @Override
    public void run() {
        super.run();
        TeleopTemplate.periodic();


    }

    @Override
    public void end() {
        super.end();
        TeleopTemplate.end();
    }
}
