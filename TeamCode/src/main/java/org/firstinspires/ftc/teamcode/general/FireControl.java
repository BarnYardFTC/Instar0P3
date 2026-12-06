package org.firstinspires.ftc.teamcode.general;

import com.pedropathing.math.Pose;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;

public class FireControl { // TODO: shooter implementation
    private final Pose RED_NORTH = new Pose(57, 87);
    private final Pose RED_SOUTH = new Pose(57, 53);
    private final Pose BLUE_NORTH = new Pose(83, 87);
    private final Pose BLUE_SOUTH = new Pose(83, 53);

    public FireControl() {}

    private Pose getClosestBasket() {
        Pose robotPose = BarnRobot.getInstance().drive.follower.pose();
        boolean isRed = robotPose.x() < 141.5 / 2;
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

    public RunCommand runAutomatic() {
        return new RunCommand(() -> {
            BarnRobot.getInstance().frontTurret.setTgtPose(getClosestBasket());
            BarnRobot.getInstance().frontTurret.setTracking(true);
            BarnRobot.getInstance().backTurret.setTgtPose(getClosestBasket());
            BarnRobot.getInstance().backTurret.setTracking(true);
        });
    }

    public SequentialCommandGroup adjustByCommand(double angle) {
        return new SequentialCommandGroup(
                BarnRobot.getInstance().frontTurret.setTgtCommand(BarnRobot.getInstance().frontTurret.getTgt() + angle),
                BarnRobot.getInstance().frontTurret.setTrackingCommand(false),
                BarnRobot.getInstance().backTurret.setTgtCommand(BarnRobot.getInstance().frontTurret.getTgt() + angle),
                BarnRobot.getInstance().backTurret.setTrackingCommand(false)
        );
    }

    public SequentialCommandGroup traverseToCommand(double angle) {
        return new SequentialCommandGroup(
                BarnRobot.getInstance().frontTurret.setTgtCommand(angle),
                BarnRobot.getInstance().frontTurret.setTrackingCommand(false),
                BarnRobot.getInstance().backTurret.setTgtCommand(angle),
                BarnRobot.getInstance().backTurret.setTrackingCommand(false)
        );
    }
}
