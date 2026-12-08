package org.firstinspires.ftc.teamcode.opmodes.auto.red.north;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;


public class RedNorthTemplate {
    //Positions

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose startPose = poseFactory.of(62, 132.1, 180);
    public static final Pose lineNShootPose = poseFactory.of(34.0781, 130.2301, 180);
    public static final Pose lineNShootPoseControl1 = poseFactory.of(60.68, 94.38, 0);
    public static final Pose lineNShootPoseControl2 = poseFactory.of(-93, 90, 0);
    public static final Pose lineNShootPoseControl3 = poseFactory.of(180, -25, 0);
    public static final Pose lineNShootPoseControl4 = poseFactory.of(-31, -110, 0);
    public static final Pose lineNShootPoseControl5 = poseFactory.of(-75, 100, 0);
    public static final Pose lineNShootPoseControl6 = poseFactory.of(80.58, 13.54, 0);
    public static final Pose lineNShootPoseControl7 = poseFactory.of(-10, 20, 0);
    public static final Pose lineNShootPoseControl8 = poseFactory.of(22.68, 79.55, 0);
    public static final Pose northParkPose = poseFactory.of(10.0558, 119.0276, 180);
    public static final Pose southParkPose = poseFactory.of(7.67, 95.69, 180);

    //Paths

    public static Path lineNShoot() {
        return Paths.curve(startPose, lineNShootPoseControl1, lineNShootPoseControl2, lineNShootPoseControl3, lineNShootPoseControl4, lineNShootPoseControl5, lineNShootPoseControl6, lineNShootPoseControl7, lineNShootPoseControl8, lineNShootPose).constant(lineNShootPose);
    }

    public static Path shootToNorthPark() {
        return Paths.line(lineNShootPose, northParkPose).constant(northParkPose);
    }

    public static Path shootToSouthPark() {
        return Paths.line(lineNShootPose, southParkPose).constant(southParkPose);
    }
}
