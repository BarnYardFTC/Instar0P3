package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;

import org.firstinspires.ftc.teamcode.general.BarnRobot;

import java.util.ArrayList;

@TeleOp(name="LimelightArtifactCounterTest", group="test")
public class LimelightArtifactCounterTest extends CommandOpMode {
    BarnRobot robot = BarnRobot.getInstance();
    @Override
    public void initialize() {
        robot.init(this);
//        robot.drive.setDefaultCommand(robot.drive.followPollenCommand());
        robot.intake.setDefaultCommand(robot.intake.enableContiniousliCommand());
        robot.transfer.setDefaultCommand(robot.transfer.enableContiniousliCommand());
//        robot.transfer.setDefaultCommand(robot.transfer.enableCommand());
//        robot.telemetry.addData("Ta:", robot.limelight.ta); //track ty and ta when the artifacts get into the intake
//        robot.telemetry.addData("Ty:", robot.limelight.ty);
//        robot.telemetry.addData("artifacts intaken:", robot.limelight.getIntakenArtifactCount());
//        robot.telemetry.addData("intargetzone:", robot.limelight.isInTargetZone());
//        robot.telemetry.addData("valid? :", robot.limelight.getLatestResult() != null);
//        TeleopTemplate.apply(this, false);
    }

    @Override
    public void run() {
        super.run();

        ArrayList<double[]> pythonResults = robot.limelight.getPythonResults();
        double[] bestTarget = robot.limelight.getBestPythonTarget(pythonResults);

        if (bestTarget != null && bestTarget.length >= 3) {
            double tx = bestTarget[0];
            double ty = bestTarget[1];
            double ta = bestTarget[2];
            int colorId = bestTarget.length >= 4 ? (int) Math.round(bestTarget[3]) : -1;

            robot.telemetry.addData("Python Tx:", tx);
            robot.telemetry.addData("Python Ty:", ty);
            robot.telemetry.addData("Python Ta:", ta);
            robot.telemetry.addData("Python Color ID:", colorId);
        } else {
            robot.telemetry.addData("Python Target:", "None detected");
        }

        robot.telemetry.addData("Targets Found:", pythonResults != null ? pythonResults.size() : 0);
        robot.telemetry.addData("Artifacts Intaken:", robot.limelight.getIntakenArtifactCount());
        robot.telemetry.addData("In Target Zone:", robot.limelight.isInTargetZone());
        robot.telemetry.addData("Valid LL Result?:", robot.limelight.getLatestResult() != null);

        telemetry.update();
        robot.periodic();
    }

    @Override
    public void end() {
        super.end();
    }
}
