package org.firstinspires.ftc.teamcode.opmodes.auto.south;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class SoutTemplate {
    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose startPose = poseFactory.of(62.2611, 8.8944, 180);
    public static final Pose gardenCollectPose = poseFactory.of(7.9, 8.1203, 180);

    public static final Pose shootPose = poseFactory.of(44.1689, 126.2655, 180);
    public static final Pose parkPose = poseFactory.of(15.202, 120.9916, 180);

    // BackUp poses (static shooter)
    public static final Pose parkPoseBackup = poseFactory.of(15.202, 120.9916, 0);
    public static final Pose shootPoseBackup = poseFactory.of(44.1689, 126.2655, 0);

    public static Path goGardenCollect() {
        return Paths.line(startPose, gardenCollectPose).constant(gardenCollectPose);
    }

    public static Path gardenToShoot() {
        return Paths.line(gardenCollectPose, shootPose).constant(shootPose);
    }

    public static Path shootToPark() {
        return Paths.line(shootPose, parkPose).constant(parkPose);
    }
}
