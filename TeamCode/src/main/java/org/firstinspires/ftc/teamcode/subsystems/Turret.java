package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.CRServoEx;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.general.BarnRobot;

public class Turret extends SubsystemBase {

    CRServoEx servo;

    // nominal is basically a simulated encoder, we rely on it for setting power
    private double nominal; // number is assumed from real turret starting direction
    private double tgt;
    private double lastRawAngle;
    private double currentRawAngle;
    private final double GEAR_RATIO = 2.75;

    private Pose tgtPose;
    private Pose robotPose;
    private boolean isTracking = false; // only changed from fcs

    private boolean isInitialized = false;
    private final double MAX_TICK_DELTA = 45.0;
    private double LIMIT_MAX;
    private double LIMIT_MIN;


    public Turret(HardwareMap hardwareMap, String servoName, String encoderName, double startingAngle) {
        nominal = startingAngle;
        tgt = startingAngle;
        LIMIT_MIN = startingAngle - 180;
        LIMIT_MAX = startingAngle + 180;
        servo = new CRServoEx(hardwareMap, servoName, encoderName, 3.3, AngleUnit.DEGREES, CRServoEx.RunMode.RawPower);
        currentRawAngle = servo.getAbsoluteEncoder().getCurrentPosition();
        lastRawAngle = currentRawAngle;
    }

    @Override
    public void periodic() {
        if (isTracking) {
            robotPose = BarnRobot.getInstance().drive.follower.pose();
            double dx = tgtPose.x() - robotPose.x();
            double dy = tgtPose.y() - robotPose.y();
            double targetFieldAngleRad = Math.atan2(dy, dx);
            double targetRobotAngleRad = robotPose.heading() - targetFieldAngleRad;
            double targetAngleDeg = Math.toDegrees(targetRobotAngleRad);

            double diffDeg = targetAngleDeg - nominal;
            double shortestDeltaDeg = Math.toDegrees(Math.atan2(Math.sin(Math.toRadians(diffDeg)), Math.cos(Math.toRadians(diffDeg))));
            setTgt(nominal + shortestDeltaDeg);
        }

        currentRawAngle = servo.getAbsoluteEncoder().getCurrentPosition();

        // guard against startup hardware garbage on frame 1
        if (!isInitialized) {
            lastRawAngle = currentRawAngle;
            isInitialized = true;
            return;
        }

        // trigonometric unwrapping: smoothly maps delta to [-180, 180] with zero floating-point edge cases
        double deltaRad = Math.toRadians(currentRawAngle - lastRawAngle);
        double delta = Math.toDegrees(Math.atan2(Math.sin(deltaRad), Math.cos(deltaRad)));

        // glitch & Slip Rejection: drop impossible single-tick jumps (>45° in 20ms) to protect nominal
        if (Math.abs(delta) < MAX_TICK_DELTA) {
            nominal += delta / GEAR_RATIO;
        }
        lastRawAngle = currentRawAngle;

        // smooth proportional deceleration near target to stop mechanical shaft slip
        double error = tgt - nominal;
        if (Math.abs(error) < 1.0) { // change back to 3.0 if the turret is acting out
            servo.set(0);
        } else {
            double power = Math.signum(error) * Math.min(0.1, Math.max(0.03, Math.abs(error) * 0.01));
            servo.set(power);
        }
    }

    private void setTgt(double angle){
        tgt = Math.min(Math.max(angle, LIMIT_MIN), LIMIT_MAX);
    }

    private void setTgtPose(Pose pose){
        tgtPose = pose;
    }

    private void setTracking(boolean tracking){ // only access in fcs !!!
        isTracking = tracking;
    }

    public double getNominalAngle(){
        return nominal;
    }

    public double getTgt() {
        return tgt;
    }

    public Command setTgtCommand (double angle){
        return new InstantCommand(() -> setTgt(angle), this);
    }

    public Command trackPositionCommand(Pose pose) {
        return new InstantCommand(() -> setTgtPose(pose), this);
    }

    public Command setTrackingCommand(boolean tracking) {
        return new InstantCommand(() -> setTracking(tracking), this);
    }

    public RunCommand runAutomatic() {
        Pose closestBasket = BarnRobot.getInstance().fcs.getClosestBasket();
        return new RunCommand(() -> {
            BarnRobot.getInstance().frontTurret.setTgtPose(closestBasket);
            BarnRobot.getInstance().frontTurret.setTracking(true);
            BarnRobot.getInstance().backTurret.setTgtPose(closestBasket);
            BarnRobot.getInstance().backTurret.setTracking(true);
        }, this);
    }
}