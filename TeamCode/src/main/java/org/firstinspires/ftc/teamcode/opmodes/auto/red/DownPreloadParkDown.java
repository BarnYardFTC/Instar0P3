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
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;

@Autonomous(name = "DownPreloadParkDown", group = "Test")
public class DownPreloadParkDown extends CommandOpMode {

    private Follower follower;
    BarnRobot robot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(62.0822, 9.4311, 90);
    private final Pose point1 = poseFactory.of(55.0079, 125.4001, 180);
    private final Pose point1Control1 = poseFactory.of(-82, 10, 0);
    private final Pose point1Control2 = poseFactory.of(110.5525, -3, 0);
    private final Pose point1Control3 = poseFactory.of(-10, 57.0864, 0);
    private final Pose point1Control4 = poseFactory.of(27.7402, 114.6577, 0);
    private final Pose point2 = poseFactory.of(9.3916, 94.8104, 180);
    private final Pose point2Control1 = poseFactory.of(30.0745, 85.1404, 0);

    public Path path1() {
        return Paths.curve(start, point1Control1, point1Control2, point1Control3, point1Control4, point1).constant(point1);
    }

    public Path path2() {
        return Paths.curve(point1, point2Control1, point2).constant(point2);
    }

    @Override
    public void initialize() {
        robot = BarnRobot.getInstance();
        robot.init(this);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);

        schedule(robot.backShooter.setCustomRPMCommand(4900));
        schedule(robot.backGate.openCommand());
        schedule(autoRoutine());
    }

    public Command autoRoutine(){
        return new SequentialCommandGroup(
                new FollowPathCommand(follower, path1()),
                new FollowPathCommand(follower, path2())
        );
    }

    @Override
    public void run() {
        robot.periodic();
        follower.update();
        super.run();
    }
}
