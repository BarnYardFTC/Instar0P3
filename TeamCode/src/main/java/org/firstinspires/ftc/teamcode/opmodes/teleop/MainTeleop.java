package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;
import org.firstinspires.ftc.teamcode.general.OpModeData;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Pinpoint;

import java.util.ArrayList;

@TeleOp(name = "Main Teleop", group = "main")
public class MainTeleop extends CommandOpMode {
//    private GoBildaPinpointDriver pinpoint;
//    private Pinpoint pinpoint;

    @Override
    public void initialize() {
        OpModeData opModeData = new OpModeData(
                OpModeData.OpModeType.TELEOP,
                OpModeData.lastPose != null ? OpModeData.lastPose : new Pose(8.6, 8.1, Math.toRadians(90))
        );

        TeleopTemplate.apply(this, true, opModeData);
//        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, Constants.localizerConfig.name.get());
//        pinpoint = new Pinpoint(hardwareMap, "pinpoint");
//        if (pinpoint.get().getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY) {
//            OpModeData.lastPose = new Pose(8.6, 8.1, Math.toRadians(90));
//        }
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
