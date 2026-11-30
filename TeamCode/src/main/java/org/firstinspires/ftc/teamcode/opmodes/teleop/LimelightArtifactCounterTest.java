package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
@TeleOp(name="LimelightArtifactCounterTest", group="test")
public class LimelightArtifactCounterTest extends CommandOpMode {
    BarnRobot robot = BarnRobot.getInstance();
    @Override
    public void initialize() {
        robot.init(this);
//        robot.drive.setDefaultCommand(robot.drive.followPollenCommand());
//        robot.intake.enableContiniousliCommand();
        robot.telemetry.addData("Ta:", robot.limelight.getTa()); //track ty and ta when the artifacts get into the intake
        robot.telemetry.addData("Ty:", robot.limelight.getTa());
        robot.telemetry.addData("artifacts intaken:", robot.limelight.getIntakenArtifactCount());
        robot.telemetry.addData("intargetzone:", robot.limelight.isInTargetZone());
//        TeleopTemplate.apply(this, false);
    }

    @Override
    public void run() {
        super.run();
//        if (robot.limelight.getIntakenArtifactCount()==4) {
//            robot.intake.disableCommand();
//            telemetry.addLine("transfer is full");
//        }
        telemetry.update();
        robot.periodic();

    }

    @Override
    public void end() {
        super.end();
//        TeleopTemplate.end();
    }
}
