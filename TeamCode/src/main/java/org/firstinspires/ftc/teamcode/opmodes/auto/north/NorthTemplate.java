package org.firstinspires.ftc.teamcode.opmodes.auto.north;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class NorthTemplate {

    public static PoseFactory poseFactory = PoseFactory.degrees();

    /** POSES: */

    // General Poses
    public static Pose start = poseFactory.of(62.5, 132.8085, 270);
    public static Pose gardenCollect = poseFactory.of(7.9, 9.1, 270);
    public static Pose shootPose = poseFactory.of(44.7, 126, 270);
    public static Pose parkPose = poseFactory.of(14, 120, 270);

    // Control Points
    public static Pose point1Control1 = poseFactory.of(16, 86.7581, 270);


    // BackUp Poses (static turret)

    /** PATHS: */

    // Paths For 1 TIP:
    public static Path goCollect() {
        return Paths.curve(start, point1Control1, gardenCollect).constant(gardenCollect);
    }

    public static Path goShoot() {
        return Paths.line(gardenCollect, shootPose).constant(shootPose);
    }

    public static Path goPark() {
        return Paths.line(shootPose, parkPose).constant(parkPose);
    }
}