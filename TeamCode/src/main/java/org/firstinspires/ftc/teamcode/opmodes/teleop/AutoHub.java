package org.firstinspires.ftc.teamcode.opmodes.teleop;

import static org.firstinspires.ftc.teamcode.opmodes.auto.red.activeAlliance.north.RedNorthTemplate.start;

import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.CommandScheduler;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;
import org.firstinspires.ftc.teamcode.opmodes.auto.red.activeAlliance.north.NorthPreloadPark;
import org.firstinspires.ftc.teamcode.opmodes.auto.red.activeAlliance.north.RedNorthTemplate;
import org.firstinspires.ftc.teamcode.opmodes.auto.red.staticAlliance.RedStaticAllianceTemplate;
import org.firstinspires.ftc.teamcode.subsystems.RoutePlanner;

import java.nio.file.Path;
import java.util.List;

@TeleOp(name = "Auto Hub", group = "Test")
public class AutoHub extends CommandOpMode {

    BarnRobot robot;
    enum State { MENU, TO_START, AUTO, PAUSED, TO_HOME }

    State state = State.MENU;
    State beforePause;

    String[] names = { "North" };
    Pose[] starts = { new Pose(62.2004, 132.7015, 270) };
    List<Pose> route;

    int selected = 0;
    boolean poseKnown = false;
    Pose home;
    Path pausedPath;
    CommandOpMode auto;

    private static final Pose START = new Pose(9.11, 133, Math.toRadians(90));

    @Override
    public void initialize() {
        OpModeData opModeData = new OpModeData(
                OpModeData.AllianceColor.RED,
                OpModeData.OpModeType.AUTONOMOUS,
                start
        );
        robot = BarnRobot.getInstance();
        robot.init(this, opModeData);
        follower().setPose(START);
    }

    @Override
    public void run() {
        if (state != state.AUTO) follower().update();

        handleButtons();
        handleState();
        showScreen();

        robot.periodic();
        super.run();
    }

    @Override
    public void end() {
        super.end();
        OpModeData.lastPose = robot.drive.follower.pose();
    }

    void handleButtons() {
        boolean b = gamepad1.bWasPressed();
        boolean x = gamepad1.xWasPressed();
        boolean y = gamepad1.yWasPressed();

        if (b) {
            cancel();
        } else if (y && home != null) {
            goHome();
        } else if (x && state == State.PAUSED) {
            resume();
        } else if (x && state != State.MENU) {
            pause();
        }
    }

    void handleState() {
        boolean a = gamepad1.aWasPressed();
        boolean back = gamepad1.backWasPressed();
        boolean up = gamepad1.dpadUpWasPressed();
        boolean down = gamepad1.dpadUpWasPressed();

        switch (state) {
            case MENU:
                follower().manual(-gamepad1.left_stick_y,
                        -gamepad1.left_stick_x, -gamepad1.right_stick_x);

                if (down) selected = (selected + 1) % names.length;
                if (up) selected = (selected + names.length - 1) % names.length;

                if (back) {
                    follower().setPose(starts[selected]);
                    poseKnown = true;
                }

                if (a && poseKnown) {
                    home = follower().pose();
                    if (driveTo(starts[selected])) state = State.TO_START;
                }
                break;

            case TO_START:
                if (arrived()) launchAuto();
                break;

            case TO_HOME:
                if (arrived()) state = State.MENU;
                break;

            case PAUSED:
                break;
        }
    }

    void launchAuto() {
        Pose realPose = follower().pose();
        CommandScheduler.getInstance().cancelAll();

        auto = createSelected();

        auto.initialize();
        follower().setPose(realPose);
        state = State.AUTO;
    }

    private void pause() {
    }

    private void resume() {
    }

    private void goHome() {
        CommandScheduler.getInstance().cancelAll();
        if (driveTo(home)) state = State.TO_HOME;
        else state = State.MENU;
    }

    private void cancel() {
        CommandScheduler.getInstance().cancelAll();
        state = State.MENU;
    }

    Follower follower() {
        return robot.drive.follower;
    }

    Telemetry telemetry() {
        return robot.telemetry;
    }

    CommandOpMode createSelected() {
        //if (selected == 0) {
        return new NorthPreloadPark();
        //}
    }
    boolean driveTo(Pose target) {
        route = RoutePlanner.findRoute(follower().pose(), target);
        if (route == null) return false;
        driveLine(route.remove(0));
        return true;
    }
    void driveLine(Pose target) {
        Pose now = follower().pose();
        if (now.distance(target) < 1) follower().hold(target);
        else follower().follow(Paths.line(now, target).linear(now, target));
    }
    boolean arrived() {
        if (follower().isBusy()) return false;
        if (route.isEmpty()) return true;
        driveLine(route.remove(0));
        return false;
    }

    void showScreen() {
        for (int i = 0; i < names.length; i++) {
            telemetry().addLine((i == selected ? "> " : "  ") + names[i]);
        }
        telemetry().addData("State", state);
        telemetry().addData("Pose known", poseKnown);
        telemetry().update();
    }
}
