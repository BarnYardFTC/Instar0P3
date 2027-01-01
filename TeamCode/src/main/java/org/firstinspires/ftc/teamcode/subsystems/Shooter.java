package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.DamageControl;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

@Configurable
public class Shooter extends SubsystemBase implements DamageControl {
    private static final double TICKS_PER_REVOLUTION = 28;
    private static final double DELTA_TIME = 20;
    public static double kS = 0.65, kV = 0.0021, kP = 0.015;
    private DcMotorEx shooterMotor;
    private String motorName;
    private  VoltageSensor voltageSensor;
    private final ElapsedTime voltageTimer = new ElapsedTime();

    private ElapsedTime tgtTestTimer = new ElapsedTime();
    private double tgtRpmDifference = 0;
    private boolean isTrackingRpmDiff = false;
    private double RPM_THRESHOLD = 1500;

    private ElapsedTime positionTestTimer = new ElapsedTime();
    private double positionDifference = 0;
    private boolean isTrackingPositionDiff = false;

    private double lastTime;
    private int lastPosition;
    private double rpm = 0;
    public static double rpmOffset = 0;
    public static double tgtRpm = 0; // delete static when done testing!!!!!!!!!!!!!!!!!!
    private double shooterVoltage;
    private boolean isReady;

    public enum READINESS {READY, UNREADY}

    public static double power = 0.6;

    public enum ShooterMode {POLLEN, NECTAR}

    public enum GOAL_SIDES {NORTH, SOUTH}

    private ShooterMode shooterMode;
    public GOAL_SIDES goalSide = GOAL_SIDES.NORTH;

    public final double POLLEN_SHOOTER_ANGLE = 53.0;
    public final double NECTAR_SHOOTER_ANGLE = 47.0;

    public final double POLLEN_SHOOTER_OFFSET_Y = -95.25;
    public final double NECTAR_SHOOTER_OFFSET_Y = 27.4;

    public static final double GRAVITY = 9810.0;
    public static final double SHOOTER_HEIGHT = 153.0;
    public static final double WHEEL_RADIUS = 48.0;

    public final double RED_NORTH_SIDE_X = 1505.0;
    public final double RED_NORTH_SIDE_Y = 2229.1;

    public final double RED_SOUTH_SIDE_X = 1505.0;
    public final double RED_SOUTH_SIDE_Y = 1428.5;

//    public final double BLUE_NORTH_SIDE_X = 2152.7;
//    public final double BLUE_NORTH_SIDE_Y = 1428.5;
//
//    public final double BLUE_SOUTH_SIDE_X = 2152.7;
//    public final double BLUE_SOUTH_SIDE_Y = 2229.1;

    public final double GOAL_Z = 1512.6;

    private static final TreeMap<Double, Double> POLLEN_RPM_TABLE = new TreeMap<>();
    private static final TreeMap<Double, Double> NECTAR_RPM_TABLE = new TreeMap<>();

    static {
//        POLLEN_RPM_TABLE.put(800.0, 3630.0);
        POLLEN_RPM_TABLE.put(900.0, 2900.0);
        POLLEN_RPM_TABLE.put(1000.0, 2900.0);
        POLLEN_RPM_TABLE.put(1100.0, 2900.0);
        POLLEN_RPM_TABLE.put(1200.0, 2925.0);
        POLLEN_RPM_TABLE.put(1300.0, 3000.0);
        POLLEN_RPM_TABLE.put(1400.0, 3075.0);
        POLLEN_RPM_TABLE.put(1450.0, 3125.0);
        POLLEN_RPM_TABLE.put(1550.0, 3200.0);
        POLLEN_RPM_TABLE.put(1650.0, 3275.0);
        POLLEN_RPM_TABLE.put(1750.0, 3350.0);
//        POLLEN_RPM_TABLE.put(1850.0, 4630.0);


        NECTAR_RPM_TABLE.put(800.0, 3300.0);
        NECTAR_RPM_TABLE.put(900.0, 3595.0);
        NECTAR_RPM_TABLE.put(1000.0, 3630.0);
        NECTAR_RPM_TABLE.put(1100.0, 3695.0);
        NECTAR_RPM_TABLE.put(1200.0, 3715.0);
        NECTAR_RPM_TABLE.put(1300.0, 3815.0);
        NECTAR_RPM_TABLE.put(1400.0, 3895.0);
        NECTAR_RPM_TABLE.put(1450.0, 3980.0);
        NECTAR_RPM_TABLE.put(1550.0, 4090.0);
        NECTAR_RPM_TABLE.put(1650.0, 4155.0);
        NECTAR_RPM_TABLE.put(1750.0, 4305.0);
        NECTAR_RPM_TABLE.put(1850.0, 4480.0);
    }

    private int apexIndex;
    private final ArrayList<Function<Double[], Command>> operations = new ArrayList<>();

    public Shooter(HardwareMap hwMap, String motorName, ShooterMode shooterMode, DcMotorSimple.Direction direction) {
        operations.add((Double[] args) -> new InstantCommand(() -> BarnRobot.getInstance().telemetry.addLine("Shooter failed"), this));
        operations.add((Double[] args) -> new InstantCommand(this::updateMotorRawPower));
        operations.add((Double[] args) -> new ParallelCommandGroup(
                new InstantCommand(this::updateRPM, this),
                new InstantCommand(this::updateMotorPower, this),
                new InstantCommand(this::updateReadiness, this)
        ));

        try {
            shooterMotor = hwMap.get(DcMotorEx.class, motorName);

            shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            shooterMotor.setDirection(direction);
            shooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            this.voltageSensor = hwMap.voltageSensor.iterator().next();
            this.shooterVoltage = voltageSensor.getVoltage();

            lastTime = System.currentTimeMillis();
            lastPosition = shooterMotor.getCurrentPosition();
            this.shooterMode = shooterMode;
            this.isReady = false;
            this.motorName = motorName;
            tgtRpm = 0;
            power = 0.6;
            apexIndex = operations.size() - 1;
        } catch (Exception e){
            apexIndex = 0;
        }

    }

    @Override
    public Command getApexCommand(Double[] args, int customApexIndex) {
        return (customApexIndex == -1) ? operations.get(apexIndex).apply(args) : operations.get(customApexIndex).apply(args);
    }

    @Override
    public void fallBack() {
        Command current = getCurrentCommand();
        if (current != null) {
            current.cancel();
        }
        apexIndex = Math.max(0, apexIndex - 1);
    }

    @Override
    public void periodic() {
        if (voltageTimer.milliseconds() >= 100) {
            double voltage = voltageSensor.getVoltage();
            if (voltage > 5.0) shooterVoltage = voltage;
            voltageTimer.reset();
        }
        getApexCommand(new Double[0], -1).execute();
    }

    public void updateRPM() {
//        double encoderSign = (shooterMode == ShooterMode.POLLEN) ? -1.0 : 1.0;
        double rawRpm = (shooterMotor.getVelocity() * 60.0) / TICKS_PER_REVOLUTION;
        this.rpm = (this.rpm == 0) ? rawRpm : (00.2 * rawRpm + 0.8 * this.rpm);
    }

    public double getRPM() {
        return this.rpm;
    }

    public void setTargetRPM(double rpmTarget) {
        this.tgtRpm = rpmTarget;
    }

    private void updateMotorPower() {
        tgtRpmDifference = Math.abs(tgtRpm - rpm);

        if (tgtRpmDifference > RPM_THRESHOLD){
            if(!isTrackingRpmDiff) {
                tgtTestTimer.reset();
                isTrackingRpmDiff = true;
            }

            if (tgtTestTimer.seconds() >= 3){
                fallBack();
                isTrackingRpmDiff = false;
            }
        } else isTrackingRpmDiff = false;

        if (tgtRpm <= 0) {
            shooterMotor.setPower(0);
            return;
        }

        if (tgtRpm - rpm > 120) {
            power = 1;
        } else {
            power = (kS + kV * tgtRpm + kP * (tgtRpm - rpm)) / shooterVoltage;
        }

        shooterMotor.setPower(Math.max(0.0, Math.min(power, 1)));
    }

    private void updateMotorRawPower(){
        try {
            shooterMotor.setPower(power);
        }catch (Exception e){
            fallBack();
        }

    }

    private void updateReadiness() {
        if (tgtRpm <= 0) {
            isReady = false;
            return;
        }
        if (!isReady && Math.abs(rpm - tgtRpm) < 30) {
            isReady = true;
        } else if (isReady && Math.abs(rpm - tgtRpm) > 75) {
            isReady = false;
        }
    }

    public READINESS isReady() {
        return isReady ? READINESS.READY : READINESS.UNREADY;
    }

    public boolean getReadiness() {
        return isReady;
    }

    public Command setCustomRPMCommand(double rpm) {
        return new InstantCommand(() -> setTargetRPM(rpm));
    }

    public Command adjustRPM(double adjustment) {
        return new InstantCommand(() -> setTargetRPM(tgtRpm + adjustment));
    }

    public Command setPowerCommand(double newPower) {
        return new InstantCommand(() -> power = newPower);
    }

    public Command adjustPowerCommand(double difference) {
        return new InstantCommand(() -> power += difference);
    }

    public double getVoltage() {
        return shooterVoltage;
    }

    public double getPower() {
        return shooterMotor.getPower();
    }

    public double getTgtRpm() {
        return tgtRpm;
    }

    public double getDistanceToGoalMM(double robotXInches, double robotYInches, double headingRad) {
        double goalX;
        double goalY;
        autoSideSetter(robotYInches);

//        if (alliance == OpModeData.AllianceColor.RED) {
        goalX = (goalSide == GOAL_SIDES.NORTH) ? RED_NORTH_SIDE_X : RED_SOUTH_SIDE_X;
        goalY = (goalSide == GOAL_SIDES.NORTH) ? RED_NORTH_SIDE_Y : RED_SOUTH_SIDE_Y;
//        }
//        else {
//            goalX = (goalSide == GOAL_SIDES.NORTH) ? BLUE_NORTH_SIDE_X : BLUE_SOUTH_SIDE_X;
//            goalY = (goalSide == GOAL_SIDES.NORTH) ? BLUE_NORTH_SIDE_Y : BLUE_SOUTH_SIDE_Y;
//        }

        double offsetMM = (shooterMode == ShooterMode.POLLEN) ? POLLEN_SHOOTER_OFFSET_Y : NECTAR_SHOOTER_OFFSET_Y;
        double shooterYMM = (robotYInches * 25.4) + offsetMM * Math.sin(headingRad);
        double shooterXMM = (robotXInches * 25.4) + offsetMM * Math.cos(headingRad);

        double deltaX = goalX - shooterXMM;
        double deltaY = goalY - shooterYMM;
        return Math.hypot(deltaX, deltaY);
    }


    private double interpolateRPM(TreeMap<Double, Double> table, double distance) {

        Map.Entry<Double, Double> lower = table.floorEntry(distance);
        Map.Entry<Double, Double> upper = table.ceilingEntry(distance);

        if (lower == null && upper == null) return 0.0;
        if (lower == null) return upper.getValue();
        if (upper == null) return lower.getValue();
        if (lower.getKey().equals(upper.getKey())) return lower.getValue();

        double distanceMultiplier = (distance - lower.getKey()) / (upper.getKey() - lower.getKey());
        double speedAddition = distanceMultiplier * (upper.getValue() - lower.getValue());

        return lower.getValue() + speedAddition;
    }

    public double calculateInterpolatedRPM(double robotXInches, double robotYInches, double headingRad) {
        double distanceMM = getDistanceToGoalMM(robotXInches, robotYInches, headingRad);
        TreeMap<Double, Double> table = (shooterMode == ShooterMode.POLLEN) ? POLLEN_RPM_TABLE : NECTAR_RPM_TABLE;
        return interpolateRPM(table, distanceMM) + rpmOffset;
    }

    public double setShooterSpeedDependsOnDist() {
        double currentX = BarnRobot.getInstance().drive.follower.pose().x();
        double currentY = BarnRobot.getInstance().drive.follower.pose().y();
        double headingRad = BarnRobot.getInstance().drive.follower.pose().heading();

        positionDifference = Math.abs(currentY + currentY);

        if (currentX < 0 && apexIndex > 1){
            fallBack();
        }else if(positionDifference == 0 && apexIndex > 1){
            if (!isTrackingPositionDiff){
                positionTestTimer.reset();
                isTrackingPositionDiff = true;
            }

            if (positionTestTimer.seconds() > 5){
                fallBack();
                isTrackingPositionDiff = false;
            }
        }
        return calculateInterpolatedRPM(currentX, currentY, headingRad);
    }

    public void setGoalSide(GOAL_SIDES goal_side) {
        goalSide = goal_side;
    }

    public Command setGoalSideCommand(GOAL_SIDES goal_side) {
        return new InstantCommand(() -> setGoalSide(goal_side));
    }

    public GOAL_SIDES getGoalSide() {
        return goalSide;
    }

    private void autoSideSetter(double robotY) {
        if (robotY < 72.0) {
            setGoalSide(GOAL_SIDES.SOUTH);
        } else setGoalSide(GOAL_SIDES.NORTH);
    }

    public RunCommand operateShooterBasedOnDistance() {
        return new RunCommand(() -> setTargetRPM(setShooterSpeedDependsOnDist()), this);
    }

    public RunCommand stopShooter() {
        return new RunCommand(() -> setTargetRPM(0), this);
    }

    public void displayTelemetry(Telemetry telemetry) {
        telemetry.addData(motorName + " rpm", getRPM());
        telemetry.addData(motorName + " target rpm", getTgtRpm());
//        telemetry.addData(motorName + " voltage", getVoltage());
        telemetry.addData("Goal side ", getGoalSide());
        telemetry.addData("Is " + motorName + " ready ", isReady());
    }
}
