package org.firstinspires.ftc.teamcode.opmodes.auto;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.seattlesolvers.solverslib.command.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.robotcontroller.external.samples.ConceptAprilTag;
import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;

@Autonomous(name = "TipPark", group = "Test")
public class TipPark extends CommandOpMode {

    private Follower follower;
    BarnRobot robot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(61.39123891785023, 131.93721596874477, 270);
    private final Pose path1 = poseFactory.of(5.43, 115.27, 270);
    private final Pose point1Control = poseFactory.of(57.18, 93.07, 270);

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
                robot.backGate.closeCommand(),
                new WaitCommand(3000),
                robot.transfer.enableCommand(),
                new WaitCommand(3000),
                robot.transfer.disableCommand(),
                robot.backGate.openCommand(),
                new FollowPathCommand(follower, path1())
        );
    }

    @Override
    public void run() {
        robot.periodic();
        follower.update();
        super.run();
    }

    public Path path1() {
        return Paths.curve(start, path1, point1Control).constant(path1);
    }

}
