package org.firstinspires.ftc.teamcode.opmodes.teleop;



import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.ConditionalCommand;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.photon.PhotonCore;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

import java.util.ArrayList;

public class TeleopTemplate {
    private static final ArrayList<String> binds = new ArrayList<>();
    private static final BarnRobot robot = BarnRobot.getInstance();
    public enum ALLIANCE_COLOR {RED, BLUE}
    public static boolean isReady = false;


    public static void apply(OpMode opMode, boolean isFieldCentric, ALLIANCE_COLOR alliance) {
        PhotonCore.enable();
        robot.init(opMode);
        if(isFieldCentric) robot.drive.setDefaultCommand(robot.drive.fieldCentricCommand());

        // Corner with red line
        robot.drive.follower.setPose(new Pose(8.6, 8.1, Math.toRadians(90)));

        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance(Shooter.GOAL_SIDES.NO_FLOWER, ALLIANCE_COLOR.RED));
//        else robot.drive.setDefaultCommand(robot.drive.followPollenCommand());
        // Binds
//        triggerBind(GamepadKeys.Trigger.LEFT_TRIGGER, "Reverse Transfer & Intake", new ParallelCommandGroup(robot.intake.reverseCommand(), robot.transfer.reverseCommand()),new ParallelCommandGroup(robot.intake.disableCommand(),robot.transfer.disableCommand()));
//        triggerBind(GamepadKeys.Trigger.RIGHT_TRIGGER, "Intake & Transfer", new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableIfReady(() -> robot.backShooter.isReady())),new ParallelCommandGroup(robot.intake.disableCommand(),robot.transfer.disableCommand()) );

//        triggerBind(GamepadKeys.Trigger.RIGHT_TRIGGER, "Intake",
//              robot.intake.stopIntakeOppALience(robot.limelight.isTargetInDangerZone(Limelight.Colors.RED, robot.limelight.getPythonResults())),
//              robot.intake.stopIntakeOppALience(robot.limelight.isTargetInDangerZone(Limelight.Colors.RED, robot.limelight.getPythonResults()))
//        );

        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.intake.enableWithPowerCommand(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER)),
                                robot.transfer.enableIfReady(() -> robot.backShooter.isReady(), () -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER))
                        )
                )
                .whenInactive(
                        new ParallelCommandGroup(
                                robot.intake.disableCommand(),
                                robot.transfer.disableCommand()
                        )
                );

        binds.add(GamepadKeys.Trigger.RIGHT_TRIGGER.toString() + ": Intake & Transfer");
        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.transfer.enableWithPowerCommand(() -> -robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)),
                                robot.intake.enableWithPowerCommand(() -> -robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER))
                        )
                )
                .whenInactive(
                        new ParallelCommandGroup(
                                robot.transfer.disableCommand(),
                                robot.intake.disableCommand()
                        )
                );
        binds.add(GamepadKeys.Trigger.LEFT_TRIGGER.toString() + ": activate reversed intake + transfer");

        holdBind(GamepadKeys.Button.LEFT_STICK_BUTTON, "Change speed", robot.drive.setSlowModeCommand(), robot.drive.setFastModeCommand());

        keyBind(GamepadKeys.Button.DPAD_UP, "frontGate open", robot.frontGate.openCommand());
        keyBind(GamepadKeys.Button.DPAD_DOWN, "frontGate close", robot.frontGate.closeCommand());

        keyBind(GamepadKeys.Button.DPAD_LEFT, "backGate open", robot.backGate.openCommand());
        keyBind(GamepadKeys.Button.DPAD_RIGHT, "backGate close", robot.backGate.closeCommand());

        keyBind(GamepadKeys.Button.A, "Shooter speed: Low",
//                robot.backShooter.setCustomRPMCommand(Shooter.CLOSE_RPM)
                robot.backShooter.adjustRPM(-50)
        );
        keyBind(GamepadKeys.Button.B, "Shooter speed: Mid",
//                robot.backShooter.setCustomRPMCommand(Shooter.MID_RPM)
                robot.backShooter.adjustRPM(50)
        );
//        keyBind(GamepadKeys.Button.Y, "Shooter speed: Fast",
//                robot.backShooter.setCustomRPMCommand(Shooter.FAR_RPM)
//        );
//        keyBind(GamepadKeys.Button.X, "Stop Shooter",
//                robot.backShooter.setCustomRPMCommand(0)
//        );
//        keyBind(GamepadKeys.Button.RIGHT_BUMPER, "Turn Turret Right",
//                new ParallelCommandGroup(robot.backTurret.adjustAngleCommand(10))
//        );
//        keyBind(GamepadKeys.Button.LEFT_BUMPER, "Turn Turret Left",
//            new ParallelCommandGroup(robot.backTurret.adjustAngleCommand(-10))
//        );
    }

    public static void toggleBind(GamepadKeys.Button button, String description, Command command1, Command command2) {
        robot.gamepadEx1.getGamepadButton(button)
                .toggleWhenPressed(
                        command1,
                        command2
                );
        binds.add(button.toString() + ": " + description);
    }

    public static void keyBind(GamepadKeys.Button button, String description, Command command1) {
        robot.gamepadEx1.getGamepadButton(button)
                .whenPressed(
                        command1
                );
        binds.add(button.toString() + ": " + description);
    }

    public static void holdBind(GamepadKeys.Button button, String description, Command command1, Command command2) {
        robot.gamepadEx1.getGamepadButton(button)
                .whenHeld(
                        command1
                )
                .whenReleased(
                        command2
                );
        binds.add(button.toString() + ": " + description);
    }

    public static void triggerBind(GamepadKeys.Trigger trigger, String description, Command command, Command offCommand) {
        new Trigger(() -> robot.gamepadEx1.getTrigger(trigger) > 0.5)
                .whenActive(
                        command
                )
                .whenInactive(
                        offCommand
                );
        binds.add(trigger.toString() + ": " + description);
    }

    public static void periodic(){
        binds.forEach(robot.telemetry::addLine);
        isReady = robot.backShooter.isReady();

        robot.telemetry.addLine("________ ROBOT POSITION ________");
        robot.telemetry.addData("Robot x: ", robot.drive.follower.pose().x());
        robot.telemetry.addData("Robot y: ", robot.drive.follower.pose().y());

        robot.telemetry.addData("Robot speed: ", robot.drive.speedModifier);
        robot.telemetry.addLine("________ SHOOTER ________");
//        robot.telemetry.addData("Front shooter speed: ", robot.frontShooter.getRPM());
        robot.telemetry.addData("Distance to cell: ", robot.backShooter.getDistanceToGoalMM(robot.drive.follower.pose().x(), robot.drive.follower.pose().y(), robot.drive.follower.pose().heading(), Shooter.GOAL_SIDES.NO_FLOWER, ALLIANCE_COLOR.RED));
        robot.telemetry.addData("Back shooter speed: ", robot.backShooter.getRPM());
        robot.telemetry.addData("Is back Shooter ready? ", robot.backShooter.isReady());

        robot.telemetry.addLine("________ TURRET ________");
//        robot.telemetry.addData("Front turret angle: ", robot.frontTurret.getAngle());
//        robot.telemetry.addData("Back turret angle: ", robot.backTurret.getAngle());

        robot.telemetry.addLine("________ GATE ________");
        robot.telemetry.addData("Front gate position: ", robot.frontGate.getGatePosition());
        robot.telemetry.addData("Back gate position: ", robot.backGate.getGatePosition());

//        robot.telemetry.addLine("________ LIMELIGHT ________");
//        robot.telemetry.addData("isDanger?: ", robot.limelight.isTargetInDangerZone(Limelight.Colors.RED, robot.limelight.getPythonResults()));
        robot.periodic();
    }

    public static void end() {
        binds.clear();
    }
}