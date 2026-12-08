package org.firstinspires.ftc.teamcode.opmodes.auto.red.north;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;


public class RedNorthTemplate {
    //Positions

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose startPose = poseFactory.of(61.3666, 132.8635, 270);
    public static final Pose lineCollectPose = poseFactory.of(9.3608, 9.566, 180);
    public static final Pose lineCollectPoseControl1 = poseFactory.of(-10, 65, 0);
    public static final Pose lineCollectPoseControl2 = poseFactory.of(71.2823, 6.1072, 0);
    public static final Pose lineShootPose = poseFactory.of(34.0781, 130.2301, 180);
    public static final Pose northParkPose = poseFactory.of(10.0558, 119.0276, 180);
    public static final Pose southParkPose = poseFactory.of(7.67, 95.69, 180);

    //Paths

    public static Path collectLine() {
        return Paths.curve(startPose, lineCollectPoseControl1, lineCollectPoseControl2, lineCollectPose).linear(startPose, lineCollectPose);
    }

    public static Path lineToShoot() {
        return Paths.line(lineCollectPose, lineShootPose).constant(lineShootPose);
    }

    public static Path shootToNorthPark() {
        return Paths.line(lineShootPose, northParkPose).constant(northParkPose);
    }

    public static Path shootToSouthPark() {
        return Paths.line(lineShootPose, southParkPose).constant(southParkPose);
    }
}
