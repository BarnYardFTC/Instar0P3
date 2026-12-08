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

    private void backFollowsFront() { // idk what else to call this lol
        BarnRobot.getInstance().backTurret.setTgt(BarnRobot.getInstance().frontTurret.getNominalAngle()); // this is really strange but if it proves to be good ill keep it
    }

    public RunCommand runAutomatic() {
        Pose closestBasket = BarnRobot.getInstance().fcs.getClosestBasket();
        return new RunCommand(() -> {
                BarnRobot.getInstance().frontTurret.setTgtPose(closestBasket);
                BarnRobot.getInstance().frontTurret.setTracking(true);
                backFollowsFront();
        }, this);
    }

    public Command adjustByCommand(double angle) {
        return new InstantCommand(() -> {
                BarnRobot.getInstance().frontTurret.setTgt(BarnRobot.getInstance().frontTurret.getTgt() + angle);
                BarnRobot.getInstance().frontTurret.setTracking(false);
                backFollowsFront();
        }, this);
    }

    public Command traverseToCommand(double angle) {
        return new InstantCommand(() -> {
                    BarnRobot.getInstance().frontTurret.setTgt(angle);
                    BarnRobot.getInstance().frontTurret.setTracking(false);
                    backFollowsFront();
        }, this);
    }
}
