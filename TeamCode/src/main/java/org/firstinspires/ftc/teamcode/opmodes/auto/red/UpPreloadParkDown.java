package org.firstinspires.ftc.teamcode.opmodes.auto.red;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.seattlesolvers.solverslib.command.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;

@Autonomous(name = "UpPreloadParkDown", group = "Test")
public class UpPreloadParkDown extends CommandOpMode {

    private Follower follower;
    BarnRobot robot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(61.3666, 132.8635, 270);
    private final Pose point1 = poseFactory.of(8.1394, 9.6599, 180);
    private final Pose point1Control1 = poseFactory.of(0, 141.5, 0);
    private final Pose point1Control2 = poseFactory.of(59.7255, 0, 0);
    private final Pose point2 = poseFactory.of(34.0781, 130.2301, 180);
    private final Pose point3 = poseFactory.of(11.3594, 95.7048, 180);
    private final Pose point3Control1 = poseFactory.of(36.8656, 87.844, 0);

    public Path path1() {
        return Paths.curve(start, point1Control1, point1Control2, point1).linear(start, point1);
    }

    public Path path2() {
        return Paths.line(point1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).constant(point3);
    }

    @Override
    public void initialize() {
        robot = BarnRobot.getInstance();
        robot.init(this);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);

        schedule(autoRoutine());
    }

    public Command autoRoutine(){
        return new SequentialCommandGroup(
                new FollowPathCommand(follower, path1()),
                new FollowPathCommand(follower, path2()),
                new FollowPathCommand(follower, path3())
        );
    }

    @Override
    public void run() {
        robot.periodic();
        follower.update();
        super.run();
    }

}
