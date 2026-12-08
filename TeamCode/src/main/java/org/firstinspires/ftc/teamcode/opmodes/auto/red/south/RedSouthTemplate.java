package org.firstinspires.ftc.teamcode.opmodes.auto.red.south;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class RedSouthTemplate {
    //Positions
    private static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose startPose = poseFactory.of(62.0822, 9.4311, 180);
    public static final Pose lineShootPose = poseFactory.of(55.0079, 125.4001, 180);
    public static final Pose lineShootPoseControl1 = poseFactory.of(-82, 10, 0);
    public static final Pose lineShootPoseControl2 = poseFactory.of(110.5525, -3, 0);
    public static final Pose lineShootPoseControl3 = poseFactory.of(-10, 57.0864, 0);
    public static final Pose lineShootPoseControl4 = poseFactory.of(27.7402, 114.6577, 0);
    public static final Pose northParkPose = poseFactory.of(10.286, 121.4646, 180);
    public static final Pose southParkPose = poseFactory.of(9.3672, 97.2075, 180);
    public static final Pose southParkPoseControl1 = poseFactory.of(26.8923, 77.8133, 0);

    //Paths
    public static Path collectNShootLine() {
        return Paths.curve(startPose, lineShootPoseControl1, lineShootPoseControl2, lineShootPoseControl3, lineShootPoseControl4, lineShootPose).constant(lineShootPose);
    }

    public static Path shootToNorthPark() {
        return Paths.line(lineShootPose, northParkPose).constant(northParkPose);
    }


    public static Path shootToSouthPark() {
        return Paths.curve(lineShootPose, southParkPoseControl1, southParkPose).constant(southParkPose);
    }
}
