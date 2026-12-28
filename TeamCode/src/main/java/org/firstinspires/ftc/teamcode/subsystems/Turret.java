package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.controller.PIDFController;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.hardware.motors.CRServoEx;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.general.BarnRobot;

import java.util.function.BooleanSupplier;

@Configurable
public class Turret extends SubsystemBase {

    CRServoEx servo;
    private final String servoName;
    // nominal is basically a simulated encoder, the most crucial part
    private double nominal; // number is assumed from real turret starting direction
    private double tgt;
    private double power = 0;
    private double lastRawAngle;
    private double currentRawAngle;
    private final double GEAR_RATIO = 2.75;
    private double effectivePower = 0;

    private Pose tgtPose;
    private Pose robotPose;
    public enum InputSource {POWER, ANGLE, POSE}
    private InputSource inputSource = InputSource.ANGLE;
    private final double offset;
    private double correctionStep = 5;
    private boolean isTriggerCorrected = false;
    private double totalTriggerCorrection = 0;
    public static double triggerCorrectionMultiplier = 1;

    private boolean isInitialized = false;
    private final double MAX_TICK_DELTA = 180.0;
    private final double LIMIT_MAX = 160;
    private final double LIMIT_MIN = - 160;

    private final Pose RED_NORTH = new Pose(60, 141.5 - 53); // dont ask why these x values, this thing doesnt follow no fizix
    private final Pose RED_SOUTH = new Pose(60, 53);

    // var + number format so its viewed in the correct order in panels
    public static double var1P = 0.02;
    public static double var2I = 0.05;
    public static double var3D = 0.001;
    public static double var4F = 0;

    private final PIDFController controller = new PIDFController(var1P, var2I, var3D, var4F);
    private final BooleanSupplier readyToCalibrate = () -> controller.atSetPoint() && isInitialized;

    public Turret(HardwareMap hardwareMap, String servoName, String encoderName, double startingAngle, double offset, boolean isTriggerCorrected) {
        nominal = startingAngle;
        tgt = startingAngle;
        servo = new CRServoEx(hardwareMap, servoName, encoderName, 3.3, AngleUnit.DEGREES, CRServoEx.RunMode.RawPower);
        controller.setMinOutput(0.0001);
        controller.setMaxOutput(0.7);
        controller.setTolerance(0.5);
        currentRawAngle = servo.getAbsoluteEncoder().getCurrentPosition();
        lastRawAngle = currentRawAngle;
        this.offset = offset;
        this.servoName = servoName;
        this.isTriggerCorrected = isTriggerCorrected;
    }

    @Override
    public void periodic() {

        // for tuning
        controller.setPIDF(var1P, var2I, var3D, var4F);

        switch (inputSource) {
            case POWER:
                // power is set via setPower(power)
                break;
            case POSE:
                robotPose = BarnRobot.getInstance().drive.follower.pose();

                // delta of coordinates with the turret position (parallax correction)
                double dx = tgtPose.x() - (robotPose.x() + offset * Math.cos(robotPose.heading()));
                double dy = tgtPose.y() - (robotPose.y() + offset * Math.sin(robotPose.heading()));

                double targetFieldAngleRad = Math.atan2(dy, dx);
                double targetRobotAngleRad = robotPose.heading() - targetFieldAngleRad;
                double targetAngleDeg = Math.toDegrees(targetRobotAngleRad);

                tgt = clampAngle(targetAngleDeg);
                // dont add break this is intentional
            case ANGLE:
                double error = tgt - nominal;
                if (Math.abs(error) < 0.5) {
                    power = 0;
                    controller.reset();
                } else {
                    power = controller.calculate(nominal, tgt);
                }
                break;
        }

        servo.set(power);
        effectivePower = Math.max(Math.abs(power), effectivePower * 0.85);
        keepTrack();

        if (isTriggerCorrected) {
            double currentCorrection = BarnRobot.getInstance().gamepadEx2.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)
                    - BarnRobot.getInstance().gamepadEx2.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER);
            totalTriggerCorrection += currentCorrection * triggerCorrectionMultiplier;
            nominal += currentCorrection * triggerCorrectionMultiplier;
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

        // encoder glitch rejection. max ticks are calculated dynamically with this fancy formula
        double thresholdMultiplier = effectivePower / (effectivePower * 2.12 + 0.1) + 0.25;
        if (Math.abs(delta) < MAX_TICK_DELTA * thresholdMultiplier) {
            nominal += (delta / GEAR_RATIO);
            lastRawAngle = currentRawAngle;
        }
    }

    private double clampAngle(double angle) {
        double targetNorm = Math.toDegrees(Math.atan2(Math.sin(Math.toRadians(angle)), Math.cos(Math.toRadians(angle))));
        return Math.min(Math.max(targetNorm, LIMIT_MIN), LIMIT_MAX);
    }

    private void setTgt(double angle){
        inputSource = InputSource.ANGLE;
        tgt = clampAngle(angle);
    }

    private void setTgtPose(Pose pose){
        inputSource = InputSource.POSE;
        tgtPose = pose;
    }

    private void setPower(double power){
        inputSource = InputSource.POWER;
        this.power = power;
    }

    private void resetEncoder(){
        inputSource = InputSource.ANGLE;
        this.nominal = 90;
        this.tgt = 90;
    }

    public double getNominalAngle(){
        return nominal;
    }

    public double getTgt() {
        return tgt;
    }
    public double getRawAngle(){
        return currentRawAngle;
    }

    public Pose getClosestBasket() {
        Pose robotPose = BarnRobot.getInstance().drive.follower.pose();
        boolean isNorth = robotPose.y() > 141.5 / 2;
        if (isNorth) {
            return RED_NORTH;
        } else {
            return RED_SOUTH;
        }
    }

    public InputSource getSource() {
        return inputSource;
    }

    public double getCorrectionStep() {
        return correctionStep;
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

    public Command resetEncoderCommand(){
        return new InstantCommand(this::resetEncoder, this);
    }

    public RunCommand setPowerCommand(double power) {
        return new RunCommand(() -> setPower(power), this);
    }

    public RunCommand followOtherCommand(Turret leader) {
        return new RunCommand(() -> followOther(leader), this);
    }

    public Command correctByCommand(double angle) {
        return new InstantCommand(() -> nominal += angle);
    }

    public Command setStepCommand(double step) {
        return new InstantCommand(() -> correctionStep = step, this);
    }

    public Command correctRightCommand() {
        return new InstantCommand(() -> nominal -= correctionStep, this);
    }

    public Command correctLeftCommand() {
        return new InstantCommand(() -> nominal += correctionStep, this);
    }

    public RunCommand stopCommand() {
        return new RunCommand(() -> setTgt(nominal), this);
    }

    public Command calibrateCommand() {
        return new RunCommand(() -> setTgt(0), this).interruptOn(readyToCalibrate).andThen(correctByCommand(15));
    }

    public Command undoTriggersCommand() {
        return new InstantCommand(() -> {
            nominal -= totalTriggerCorrection;
            totalTriggerCorrection = 0;
        }, this);
    }

    public RunCommand keepParallelCommand() {
        return new RunCommand(() -> {
            double closest;
            double heading = Math.toDegrees(BarnRobot.getInstance().drive.follower.pose().heading());
            if (heading < 180) closest = 90;
            else closest = 270;
            setTgt(Math.toDegrees(BarnRobot.getInstance().drive.follower.pose().heading()) - closest);
        }, this);
    }

    public void displayTelemetry(Telemetry telemetry){
        telemetry.addData(servoName + " target angle ", this.getTgt());
        telemetry.addData(servoName + "nominal angle ", this.getNominalAngle());
        telemetry.addData(servoName + " raw angle ", this.getRawAngle());
        telemetry.addData(servoName + "basket pose ", this.getClosestBasket());
    }
}