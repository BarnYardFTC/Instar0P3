package org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class RedStaticAllianceTemplate {
    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose startPose = poseFactory.of(62.2611, 8.8944, 180);
    public static final Pose lineNShootPose = poseFactory.of(43.8271, 122.887, 180);
    public static final Pose lineNShootPoseControl1 = poseFactory.of(0, 8.3047, 0);
    public static final Pose lineNShootPoseControl2 = poseFactory.of(0, 7.5982, 0);
    public static final Pose lineNShootPoseControl3 = poseFactory.of(-10, 5.9033, 0);
    public static final Pose lineNShootPoseControl4 = poseFactory.of(57.667, 32.2507, 0);
    public static final Pose lineNShootPoseControl5 = poseFactory.of(0, 94.2672, 0);
    public static final Pose northParkPose = poseFactory.of(9.6599, 115.5613, 180);

    public static Path goCollectLineNShoot() {
        return Paths.curve(startPose, lineNShootPoseControl1, lineNShootPoseControl2, lineNShootPoseControl3, lineNShootPoseControl4, lineNShootPoseControl5, lineNShootPose).linear(startPose, lineNShootPose);
    }

    public static Path goParkNorth() {
        return Paths.line(lineNShootPose, northParkPose).constant(northParkPose);
    }
}
