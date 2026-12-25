package org.firstinspires.ftc.teamcode.opmodes.auto.south.tests;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class SouthTemplate_aslans {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(62.2611, 8.8944, 180);
    public static final Pose goCollect = poseFactory.of(8, 10, 180);
//    public static final Pose goCollectControl1 = poseFactory.of(37.7869, 60.8905, 270);
    public static final Pose shooting = poseFactory.of(43.8271, 122.887, 180);
    public static final Pose goShootControl1 = poseFactory.of(0, 10, 180);
    public static final Pose goShootControl2 = poseFactory.of(0, 5, 180);
    public static final Pose goShootControl3 = poseFactory.of(0, 5, 180);
    public static final Pose goShootControl4 = poseFactory.of(13.18, 22.17, 180);


    public static final Pose goPark = poseFactory.of(9.6599, 115.57, 180);

    public static Path goCollectAndShoot() {
        return Paths.curve(start, goShootControl1, goShootControl2, goShootControl3, goShootControl4, shooting).constant(goCollect);
    }

//    public static Path goShoot() {
//        return Paths.curve(goCollect, goShootControl1, goShootControl2, goShoot).constant(goShoot);
//    }

    public static Path goPark() {
        return Paths.line(shooting, goPark).constant(goPark);
    }
}
