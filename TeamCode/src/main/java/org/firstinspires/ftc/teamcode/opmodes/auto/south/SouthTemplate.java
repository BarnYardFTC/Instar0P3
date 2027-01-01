package org.firstinspires.ftc.teamcode.opmodes.auto.south;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class SouthTemplate {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    /** POSES: */

    // General Poses
    public static final Pose startPose = poseFactory.of(62.2611, 8.8944, 180);
    public static final Pose gardenCollectPose = poseFactory.of(7.9, 8.1203, 180);
    public static final Pose shootPose = poseFactory.of(44.1689, 126.2655, 90);
    public static final Pose parkPose = poseFactory.of(15.202, 120.9916, 90);
    public static final Pose flowerNorth = poseFactory.of(46.67, 130, 90);

    // Control Points:
    public static final Pose controlStartPark = poseFactory.of(17.6903, 15.6079, 0);
    public static final Pose controlCollectPark = poseFactory.of(48.7842, 56.2381, 0);


    // BackUp poses (static shooter)
    public static final Pose parkPoseBackup = poseFactory.of(15.202, 120.9916, 0);
    public static final Pose shootPoseBackup = poseFactory.of(44.1689, 126.2655, 0);

    /** PATHS: */

    /* Paths For 1 TIP: */
    public static Path startToPark() {
        return Paths.curve(startPose, controlStartPark, parkPose).linear(startPose, parkPose);
    }
    public static Path collectToPark() {
        return Paths.curve(gardenCollectPose, controlCollectPark, parkPose).linear(gardenCollectPose, parkPose);
    }

    /*Paths For 1.5 TIP: */
    public static Path goGardenCollect() {
        return Paths.line(startPose, gardenCollectPose).constant(gardenCollectPose);
    }

    public static Path gardenToShoot() {
        return Paths.line(gardenCollectPose, shootPose).constant(shootPose);
    }

    public static Path shootToPark() {
        return Paths.line(shootPose, parkPose).constant(parkPose);
    }

    /* Paths For 2 TIPS: */
    public static Path goCollectFlower(){
        return Paths.line(shootPose,flowerNorth).constant(flowerNorth);
    }

    public static Path flowerToPark() {
        return Paths.line(flowerNorth, parkPose).constant(parkPose);
    }


    }
