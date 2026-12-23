package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.controller.PIDFController;
import com.seattlesolvers.solverslib.hardware.motors.CRServoEx;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Configurable
public class Turret extends SubsystemBase {

    CRServoEx servo;

    // nominal is basically a simulated encoder, the most crucial part
    private double nominal; // number is assumed from real turret starting direction
    private double tgt;
    private double power = 0;
    private double lastRawAngle;
    private double currentRawAngle;
    private final double GEAR_RATIO = 2.75;
    public static double magicMultiplier = 1; // to correct nominal because raw readings are off depending on the servo

    private Pose tgtPose;
    private Pose robotPose;
    public enum InputSource {POWER, ANGLE, POSE}
    private InputSource inputSource = InputSource.ANGLE;
    private double offset;

    private boolean isInitialized = false;
    private final double MAX_TICK_DELTA = 45.0;
    private double LIMIT_MAX;
    private double LIMIT_MIN;

    private final Pose RED_NORTH = new Pose(57, 87);
    private final Pose RED_SOUTH = new Pose(57, 53);
    private final Pose BLUE_NORTH = new Pose(83, 87);
    private final Pose BLUE_SOUTH = new Pose(83, 53);

    // var + number format so its viewed in the correct order in panels
    public static double var1P = 0.06;
    public static double var2I = 0.0;
    public static double var3D = 0.003;
    public static double var4F = 0.0;


    private final PIDFController controller = new PIDFController(var1P, var2I, var3D, var4F);

    public Turret(HardwareMap hardwareMap, String servoName, String encoderName, double startingAngle, double offset) {
        nominal = startingAngle;
        tgt = startingAngle;
        LIMIT_MIN = startingAngle - 160;
        LIMIT_MAX = startingAngle + 160;
        servo = new CRServoEx(hardwareMap, servoName, encoderName, 3.3, AngleUnit.DEGREES, CRServoEx.RunMode.RawPower);
        controller.setMinOutput(0.001);
        controller.setMaxOutput(0.7);
        controller.setTolerance(0.5);
        currentRawAngle = servo.getAbsoluteEncoder().getCurrentPosition();
        lastRawAngle = currentRawAngle;
        this.offset = offset;
    }

    @Override
    public void periodic() {
        keepTrack();

        // for pidf tuning
        controller.setPIDF(var1P, var2I, var3D, var4F);

        switch (inputSource) {
            case POWER:
                servo.set(power);
                power = 0;
                break;
            case POSE:
                robotPose = BarnRobot.getInstance().drive.follower.pose();

                // delta of coordinates with the turret position (parallax correction)
                double dx = tgtPose.x() - (robotPose.x() + offset * Math.cos(robotPose.heading()));
                double dy = tgtPose.y() - (robotPose.y() + offset * Math.sin(robotPose.heading()));

                double targetFieldAngleRad = Math.atan2(dy, dx);
                double targetRobotAngleRad = robotPose.heading() - targetFieldAngleRad;
                double targetAngleDeg = Math.toDegrees(targetRobotAngleRad);

                double diffDeg = targetAngleDeg - nominal;
                double shortestDeltaDeg = Math.toDegrees(Math.atan2(Math.sin(Math.toRadians(diffDeg)), Math.cos(Math.toRadians(diffDeg))));
                double candidateTgt = nominal + shortestDeltaDeg;
                tgt = Math.min(Math.max(candidateTgt, LIMIT_MIN), LIMIT_MAX);
                // dont add break this is intentional
            case ANGLE:
                double error = tgt - nominal;
                if (Math.abs(error) < 0.5) {
                    servo.set(0);
                    controller.reset();
                } else {
                    servo.set(controller.calculate(nominal, tgt));
                }
                break;
        }
    }

    private void keepTrack() {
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
            nominal += delta / GEAR_RATIO * magicMultiplier;
        }
        lastRawAngle = currentRawAngle;
    }

    private void setTgt(double angle){
        inputSource = InputSource.ANGLE;
        tgt = Math.min(Math.max(angle, LIMIT_MIN), LIMIT_MAX);
    }

    private void setTgtPose(Pose pose){
        inputSource = InputSource.POSE;
        tgtPose = pose;
    }
    
    private void setPower(double power){
        inputSource = InputSource.POWER;
        this.power = power;
    }

    public double getNominalAngle(){
        return nominal;
    }

    public double getTgt() {
        return tgt;
    }

    public Pose getClosestBasket() {
        Pose robotPose = BarnRobot.getInstance().drive.follower.pose();
        boolean isRed = robotPose.x() < 141.5 / 2;
        boolean isNorth = robotPose.y() > 141.5 / 2;
        if (isRed) {
            if (isNorth) {
                return RED_NORTH;
            } else {
                return RED_SOUTH;
            }
        } else {
            if (isNorth) {
                return BLUE_NORTH;
            } else {
                return BLUE_SOUTH;
            }
        }
    }

    public Pose getClosestBasket(OpModeData.AllianceColor color) {
        Pose robotPose = BarnRobot.getInstance().drive.follower.pose();
        boolean isNorth = robotPose.y() < 141.5 / 2;
        if (color == OpModeData.AllianceColor.RED) {
            if (isNorth) {
                return RED_NORTH;
            } else {
                return RED_SOUTH;
            }
        } else {
            if (isNorth) {
                return BLUE_NORTH;
            } else {
                return BLUE_SOUTH;
            }
        }
    }

    public InputSource getSource() {
        return inputSource;
    }

    private void followOther(Turret leader) {
        if (leader.getSource() == InputSource.POSE) {
            setTgtPose(getClosestBasket());
        } else {
            setTgt(leader.getNominalAngle());
        }
    }

    public Command setTgtCommand(double angle) {
        return new InstantCommand(() -> setTgt(angle), this);
    }

    public RunCommand autoTrackCommand() {
        return new RunCommand(() -> setTgtPose(getClosestBasket()), this);
    }

    public RunCommand autoTrackCommand(OpModeData.AllianceColor color) {
        return new RunCommand(() -> setTgtPose(getClosestBasket(color)), this);
    }

    public RunCommand setPowerCommand(double power) {
        return new RunCommand(() -> setPower(power), this);
    }

    public RunCommand followOtherCommand(Turret leader) {
        return new RunCommand(() -> followOther(leader), this);
    }

    public Command stopCommand() {
        return new InstantCommand(() -> setTgt(nominal), this);
    }
}