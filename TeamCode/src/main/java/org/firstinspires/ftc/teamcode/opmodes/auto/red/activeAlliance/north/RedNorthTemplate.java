package org.firstinspires.ftc.teamcode.opmodes.auto.red.activeAlliance.north;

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

    public static final Pose start = poseFactory.of(62.2004, 132.7015, 270);
    public static final Pose point1 = poseFactory.of(8.5857, 8.1841, 270);
    public static final Pose point1Control1 = poseFactory.of(4.5217, 75.7703, 0);
    public static final Pose point1Control2 = poseFactory.of(23.092, 20.2829, 0);
    public static final Pose point1Control3 = poseFactory.of(8.8112, 33.0443, 0);
    public static final Pose point2 = poseFactory.of(46.7633, 122.1377, 270);
    public static final Pose point2Control1 = poseFactory.of(20.9082, 88.7016, 0);
    public static final Pose point3 = poseFactory.of(11.891, 118.3113, 270);

    public static Path goCollectGarden() {
        return Paths.curve(start, point1Control1, point1Control2, point1Control3, point1).constant(point1);
    }

    public static Path goShootNorth() {
        return Paths.curve(point1, point2Control1, point2).constant(point2);
    }

    public static Path parkFromNorth() {
        return Paths.line(point2, point3).constant(point3);
    }
}
