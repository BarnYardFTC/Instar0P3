package org.firstinspires.ftc.teamcode.general;

import com.pedropathing.math.Pose;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;

public class OpModeData {
    public enum AllianceColor{BLUE, RED}
    public enum OpModeType{AUTONOMOUS, TELEOP}
    public OpModeType opModeType;
    public AllianceColor allianceColor;
    public Pose initalPose;
    public static Pose lastPose = null;


    public OpModeData(AllianceColor color, OpModeType type, Pose initPose){
        this.allianceColor = color;
        this.opModeType = type;
        initalPose = initPose;
    }

    public void resetPosition(Pose resetPose){
        lastPose = resetPose;
    }

    public Command resetPositionCommand(Pose resetPose){
        return new InstantCommand(() -> resetPosition(resetPose));
    }
}
