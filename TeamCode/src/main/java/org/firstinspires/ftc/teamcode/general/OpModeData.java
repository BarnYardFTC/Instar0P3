package org.firstinspires.ftc.teamcode.general;

import com.pedropathing.math.Pose;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;

public class OpModeData {
    public enum AllianceColor{BLUE, RED}
    public enum OpModeType{AUTONOMOUS, TELEOP}
    public OpModeType opModeType;
    public static AllianceColor allianceColor;
    public Pose initalPose;
    public static Pose lastPose = null;


    public OpModeData(OpModeType type, Pose initPose){
        this.opModeType = type;
        initalPose = initPose;
        allianceColor = AllianceColor.RED;
    }

    public void resetPosition(Pose resetPose, BarnRobot robot){
        robot.drive.follower.setPose(resetPose);
    }

    public Command resetPositionCommand(Pose resetPose, BarnRobot robot){
        return new InstantCommand(() -> resetPosition(resetPose, robot));
    }
}
