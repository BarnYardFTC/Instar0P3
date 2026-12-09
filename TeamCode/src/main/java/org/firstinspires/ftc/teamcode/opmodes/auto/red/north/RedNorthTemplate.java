package org.firstinspires.ftc.teamcode.opmodes.auto.red.north;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;


public class RedNorthTemplate {
    //Positions

    public static final PoseFactory poseFactory = PoseFactory.degrees();

//    public static final Pose startPose = poseFactory.of(62, 132.1, 180);
//    public static final Pose lineNShootPose = poseFactory.of(34.0781, 130.2301, 180);
//    public static final Pose lineNShootPoseControl1 = poseFactory.of(60.68, 94.38, 0);
//    public static final Pose lineNShootPoseControl2 = poseFactory.of(-93, 90, 0);
//    public static final Pose lineNShootPoseControl3 = poseFactory.of(180, -25, 0);
//    public static final Pose lineNShootPoseControl4 = poseFactory.of(-31, -110, 0);
//    public static final Pose lineNShootPoseControl5 = poseFactory.of(-75, 100, 0);
//    public static final Pose lineNShootPoseControl6 = poseFactory.of(80.58, 13.54, 0);
//    public static final Pose lineNShootPoseControl7 = poseFactory.of(-10, 20, 0);
//    public static final Pose lineNShootPoseControl8 = poseFactory.of(22.68, 79.55, 0);
//    public static final Pose northParkPose = poseFactory.of(10.0558, 119.0276, 180);
//    public static final Pose southParkPose = poseFactory.of(7.67, 95.69, 180);

    public static final Pose startPose = poseFactory.of(62.2004, 132.7015, 270);
    public static final Pose lineCollectPose = poseFactory.of(8.5857, 8.1841, 270);
    public static final Pose lineCollectPoseControl1 = poseFactory.of(4.5217, 75.7703, 0);
    public static final Pose lineCollectPoseControl2 = poseFactory.of(23.092, 20.2829, 0);
    public static final Pose lineCollectPoseControl3 = poseFactory.of(8.8112, 33.0443, 0);
    public static final Pose shootPose = poseFactory.of(46.7633, 122.1377, 270);
    public static final Pose shootPoseControl1 = poseFactory.of(20.9082, 88.7016, 0);
    public static final Pose northParkPose = poseFactory.of(11.891, 118.3113, 270);

    //Paths

    public static Path collectLine() {
        return Paths.curve(startPose, lineCollectPoseControl1, lineCollectPoseControl2, lineCollectPoseControl3, lineCollectPose).constant(lineCollectPose);
    }

    public static Path lineToShoot() {
        return Paths.curve(lineCollectPose, shootPoseControl1, shootPose).constant(shootPose);
    }

    public static Path shootToPark() {
        return Paths.line(shootPose, northParkPose).constant(northParkPose);
    }
}
