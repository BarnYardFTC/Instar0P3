package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.opmodes.teleop.TeleopTemplate;

import java.util.Map;
import java.util.TreeMap;

@Configurable
public class Shooter extends SubsystemBase {
    private static final double TICKS_PER_REVOLUTION = 28;
    private static final double DELTA_TIME = 20;

    public static double p = 120.0, i = 0.0, d = 0.0, f = 14.0;
    private double lastP = p, lastI = i, lastD = d, lastF = f;

    public static int CLOSE_RPM = 3400, MID_RPM = 3600, FAR_RPM = 3800;

    private DcMotorEx shooterMotor;

    private double lastTime;
    private int lastPosition;
    private double rpm = 0;
    public static double tgtRpm = 0; // delete static when done testing!!!!!!!!!!!!!!!!!!

    public enum ShooterMode {POLLEN, NECTAR}

    public enum GOAL_SIDES {NORTH, SOUTH}

    private ShooterMode shooterMode;
    private GOAL_SIDES goalSide;

    public final double POLLEN_SHOOTER_ANGLE = 53.0;
    public final double NECTAR_SHOOTER_ANGLE = 47.0;

    public final double POLLEN_SHOOTER_OFFSET_Y = -156.6;
    public final double NECTAR_SHOOTER_OFFSET_Y =27.4;

    public static final double GRAVITY = 9810.0;
    public static final double SHOOTER_HEIGHT = 153.0;
    public static final double WHEEL_RADIUS = 48.0;

    public final double RED_NORTH_SIDE_X = 1505.0;
    public final double RED_NORTH_SIDE_Y = 2229.1;

    public final double RED_SOUTH_SIDE_X = 1505.0;
    public final double RED_SOUTH_SIDE_Y = 1428.5;

    public final double BLUE_NORTH_SIDE_X = 2152.7;
    public final double BLUE_NORTH_SIDE_Y = 1428.5;

    public final double BLUE_SOUTH_SIDE_X = 2152.7;
    public final double BLUE_SOUTH_SIDE_Y = 2229.1;

    public final double GOAL_Z = 1512.6;

    private static final TreeMap<Double, Double> POLLEN_RPM_TABLE = new TreeMap<>();
    private static final TreeMap<Double, Double> NECTAR_RPM_TABLE = new TreeMap<>();

    static {
        POLLEN_RPM_TABLE.put(800.0, 3450.0);
        POLLEN_RPM_TABLE.put(900.0, 3565.0);
        POLLEN_RPM_TABLE.put(1000.0, 3600.0);
        POLLEN_RPM_TABLE.put(1100.0, 3665.0);
        POLLEN_RPM_TABLE.put(1200.0, 3685.0);
        POLLEN_RPM_TABLE.put(1300.0, 3785.0);
        POLLEN_RPM_TABLE.put(1400.0, 3865.0);
        POLLEN_RPM_TABLE.put(1450.0, 3950.0);
        POLLEN_RPM_TABLE.put(1550.0, 4060.0);
        POLLEN_RPM_TABLE.put(1650.0, 4125.0);
        POLLEN_RPM_TABLE.put(1750.0, 4275.0);
        POLLEN_RPM_TABLE.put(1850.0, 4450.0);

        NECTAR_RPM_TABLE.put(700.0, 3200.0);
        NECTAR_RPM_TABLE.put(1200.0, 3600.0);
        NECTAR_RPM_TABLE.put(1775.0, 4400.0);
        NECTAR_RPM_TABLE.put(2500.0, 5000.0);
    }

    public Shooter(HardwareMap hwMap, String motorName, ShooterMode shooterMode) {
        shooterMotor = hwMap.get(DcMotorEx.class, motorName);

        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        lastTime = System.currentTimeMillis();
        lastPosition = shooterMotor.getCurrentPosition();
        shooterMotor.setVelocityPIDFCoefficients(p, i, d, f);
        this.shooterMode = shooterMode;
    }

    @Override
    public void periodic() {
        if (p != lastP || i != lastI || d != lastD || f != lastF) {
            shooterMotor.setVelocityPIDFCoefficients(p, i, d, f);
            lastP = p; lastI = i; lastD = d; lastF = f;
        }
        updateRPM();
        updateMotorPower();
    }

    public void updateRPM() {
        this.rpm = (shooterMotor.getVelocity() * 60.0) / TICKS_PER_REVOLUTION;
    }

    public double getRPM() {
        return this.rpm;
    }

    public void setTargetRPM(double rpmTarget) {
        this.tgtRpm = rpmTarget;
    }

    private void updateMotorPower() {
        if (tgtRpm <= 0) {
            shooterMotor.setVelocity(0);
            return;
        }

        double targetTicksPerSec = (tgtRpm * TICKS_PER_REVOLUTION) / 60.0;
        shooterMotor.setVelocity(targetTicksPerSec);
    }

    /**
     * Assumes robotXInches and robotYInches are passed in INCHES from Odometry/PedroPathing.
     */

    public boolean isReady() {
        if (tgtRpm == 0) return false;
        return Math.abs(rpm - tgtRpm) < 50;
    }

    public Command setCustomRPMCommand(double rpm) {
        return new InstantCommand(() -> setTargetRPM(rpm));
    }

    public Command adjustRPM(double adjustment){
        return new InstantCommand(() -> setTargetRPM(tgtRpm + adjustment));
    }

    public double getDistanceToGoalMM(double robotXInches, double robotYInches,double headingRad, TeleopTemplate.ALLIANCE_COLOR alliance) {
        double goalX;
        double goalY;

        if (alliance == TeleopTemplate.ALLIANCE_COLOR.RED) {
            goalX = (goalSide == GOAL_SIDES.NORTH) ? RED_NORTH_SIDE_X : RED_SOUTH_SIDE_X;
            goalY = (goalSide == GOAL_SIDES.NORTH) ? RED_NORTH_SIDE_Y : RED_SOUTH_SIDE_Y;
        } else {
            goalX = (goalSide == GOAL_SIDES.NORTH) ? BLUE_NORTH_SIDE_X : BLUE_SOUTH_SIDE_X;
            goalY = (goalSide == GOAL_SIDES.NORTH) ? BLUE_NORTH_SIDE_Y : BLUE_SOUTH_SIDE_Y;
        }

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

    public double calculateInterpolatedRPM(double robotXInches, double robotYInches, double headingRad, TeleopTemplate.ALLIANCE_COLOR alliance) {
        double distanceMM = getDistanceToGoalMM(robotXInches, robotYInches, headingRad, alliance);
        TreeMap<Double, Double> table = (shooterMode == ShooterMode.POLLEN) ? POLLEN_RPM_TABLE : NECTAR_RPM_TABLE;
        return interpolateRPM(table, distanceMM);
    }

    public double setShooterSpeedDependsOnDist(TeleopTemplate.ALLIANCE_COLOR alliance) {
        double currentX = BarnRobot.getInstance().drive.follower.pose().x();
        double currentY = BarnRobot.getInstance().drive.follower.pose().y();
        double headingRad = BarnRobot.getInstance().drive.follower.pose().heading();
        return calculateInterpolatedRPM(currentX, currentY, headingRad, alliance);
    }

    public void setGoalSide(GOAL_SIDES goal_side){
        goalSide = goal_side;
    }

    public Command setGoalSideCommand(GOAL_SIDES goal_side){
        return new InstantCommand(() -> setGoalSide(goal_side));
    }

    public GOAL_SIDES getGoalSide(){
        return goalSide;
    }

    public RunCommand operateShooterBasedOnDistance(TeleopTemplate.ALLIANCE_COLOR alliance){
        return new RunCommand(() -> setTargetRPM(setShooterSpeedDependsOnDist(alliance)), this);
    }

    public RunCommand stopShooter(){
        return new RunCommand(() -> setTargetRPM(0), this);
    }
}
