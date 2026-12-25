package org.firstinspires.ftc.teamcode.opmodes.auto.south.tests;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class SouthTemplate {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(62.2611, 8.8944, 270);
    public static final Pose goCollect = poseFactory.of(7, 10.5, 270);
    public static final Pose goCollectControl1 = poseFactory.of(37.7869, 60.8905, 270);
    public static final Pose goShoot = poseFactory.of(43.8271, 122.887, 270);
    public static final Pose goShootControl1 = poseFactory.of(51.5337, 65.077, 270);
    public static final Pose goShootControl2 = poseFactory.of(26.0872, 109.7722, 270);
    public static final Pose goPark = poseFactory.of(10, 115.57, 270);

    public static Path goCollect() {
        return Paths.curve(start, goCollectControl1, goCollect).constant(goCollect);
    }

    public static Path goShoot() {
        return Paths.curve(goCollect, goShootControl1, goShootControl2, goShoot).constant(goShoot);
    }

    public static Path goPark() {
        return Paths.line(goShoot, goPark).constant(goPark);
    }
}
