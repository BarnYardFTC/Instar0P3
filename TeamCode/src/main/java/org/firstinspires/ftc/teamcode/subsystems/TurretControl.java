package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.math.Pose;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.teamcode.general.BarnRobot;

public class TurretControl extends SubsystemBase { // shooter implementation canceled because this class becomes more dedicated for turrets
    private final Pose RED_NORTH = new Pose(57, 87);
    private final Pose RED_SOUTH = new Pose(57, 53);
    private final Pose BLUE_NORTH = new Pose(83, 87);
    private final Pose BLUE_SOUTH = new Pose(83, 53);

    private Turret.InputSource inputSource = Turret.InputSource.ANGLE;

    public TurretControl() {}

    public Pose getClosestBasket() {
        Pose robotPose = BarnRobot.getInstance().drive.follower.pose();
        boolean isRed = robotPose.x() < 141.5 / 2; // TODO: implement OpmodeData once in dev
        boolean isNorth = robotPose.y() < 141.5 / 2;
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

    @Override
    public void periodic() {
        BarnRobot.getInstance().frontTurret.operate();
        BarnRobot.getInstance().backTurret.operate();
    }

    private void backFollowsFront() {// idk what else to call this lol
        if (inputSource != Turret.InputSource.POWER) {
            BarnRobot.getInstance().backTurret.setTgt(BarnRobot.getInstance().frontTurret.getTgt());
        } else {
            BarnRobot.getInstance().backTurret.setTgt(BarnRobot.getInstance().frontTurret.getNominalAngle());
        }
    }

    public RunCommand runAutomatic() {
        return new RunCommand(() -> {
            inputSource = Turret.InputSource.POSE;
            BarnRobot.getInstance().frontTurret.setTgtPose(getClosestBasket());
            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.POSE);
            backFollowsFront();
        }, this);
    }

    public Command turnRightCommand() {
        return new RunCommand(() -> {
//            inputSource = Turret.InputSource.POWER;
//            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.POWER);
//            BarnRobot.getInstance().frontTurret.applyPower(0.1);
            inputSource = Turret.InputSource.ANGLE;
            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.ANGLE);
            BarnRobot.getInstance().frontTurret.setTgt(BarnRobot.getInstance().frontTurret.getNominalAngle() + 10);
            backFollowsFront();
        }, this).whenFinished(() -> {
            BarnRobot.getInstance().frontTurret.applyPower(0);
            BarnRobot.getInstance().frontTurret.setTgt(BarnRobot.getInstance().frontTurret.getNominalAngle());
            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.ANGLE);
            inputSource = Turret.InputSource.ANGLE;
            backFollowsFront();
        });
    }

    public Command turnLeftCommand() {
        return new RunCommand(() -> {
//            inputSource = Turret.InputSource.POWER;
//            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.POWER);
//            BarnRobot.getInstance().frontTurret.applyPower(-0.1);
            inputSource = Turret.InputSource.ANGLE;
            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.ANGLE);
            BarnRobot.getInstance().frontTurret.setTgt(BarnRobot.getInstance().frontTurret.getNominalAngle() - 10);
            backFollowsFront();

        }, this).whenFinished(() -> {
            BarnRobot.getInstance().frontTurret.applyPower(0);
            BarnRobot.getInstance().frontTurret.setTgt(BarnRobot.getInstance().frontTurret.getNominalAngle());
            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.ANGLE);
            inputSource = Turret.InputSource.ANGLE;
            backFollowsFront();
        });
    }

    public Command adjustByCommand(double angle) {
        return new InstantCommand(() -> {
            inputSource = Turret.InputSource.ANGLE;
            BarnRobot.getInstance().frontTurret.setTgt(BarnRobot.getInstance().frontTurret.getTgt() + angle);
            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.ANGLE);
            backFollowsFront();
        }, this);
    }

    public Command traverseToCommand(double angle) {
        return new InstantCommand(() -> {
            inputSource = Turret.InputSource.ANGLE;
            BarnRobot.getInstance().frontTurret.setTgt(angle);
            BarnRobot.getInstance().frontTurret.setSource(Turret.InputSource.ANGLE);
            backFollowsFront();
        }, this);
    }
}