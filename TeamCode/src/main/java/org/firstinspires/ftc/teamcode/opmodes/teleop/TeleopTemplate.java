package org.firstinspires.ftc.teamcode.opmodes.teleop;



import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.photon.PhotonCore;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;
import org.firstinspires.ftc.teamcode.general.OpModeData;

import java.util.ArrayList;

public class TeleopTemplate {
    private static final ArrayList<String> binds = new ArrayList<>();
    private static final BarnRobot robot = BarnRobot.getInstance();
    public static boolean isShooterReadyOperated = false;
    public static double distanceToGoalMM = 0;


    public static void apply(LinearOpMode opMode, boolean isFieldCentric, OpModeData opModeData) {
        isShooterReadyOperated = false;
        PhotonCore.enable();
        robot.init(opMode, opModeData);
        if(isFieldCentric) robot.drive.setDefaultCommand(robot.drive.fieldCentricCommand());

        // Corner with red lin
        robot.telemetry.addData("Saved pose", OpModeData.lastPose);
        robot.telemetry.addData("Requested pose", opModeData.initalPose);


        robot.drive.follower.setPose(opModeData.initalPose);
        robot.telemetry.addData("After setPose", robot.drive.follower.pose().toString());
        robot.telemetry.update();
        robot.drive.follower.update();

//        robot.backShooter.setPower(2900);
//        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance());
//        robot.frontShooter.setDefaultCommand(robot.frontShooter.operateShooterBasedOnDistance());

//        robot.backTurret.setDefaultCommand(robot.backTurret.followOtherCommand(robot.frontTurret));

        robot.backTurret.calibrateCommand().schedule();
//
//        robot.backTurret.setTgtCommand(0);
        // Binds

        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.transfer.enableIfReadyOnDistance(
                                        () -> !isShooterReadyOperated || robot.backShooter.getReadiness(),
                                        () -> distanceToGoalMM),
                                robot.intake.enableCommand()
                        )
                )
                .whenInactive(
                        robot.commandGroups.stopCollecting()
                );
        binds.add(GamepadKeys.Trigger.RIGHT_TRIGGER + ": Intake & Transfer");

        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        robot.commandGroups.openBothGates()
                )
                .whenInactive(
                        robot.commandGroups.closeBothGates()
                );


//        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.01)
//                .whileActiveOnce(
//                        new ParallelCommandGroup(
//                                robot.commandGroups.openBothGates(),
//                                robot.transfer.enableIfReady(() -> robot.backShooter.getReadiness()),//&& robot.backShooter.getReadiness robot.frontShooter.getReadiness()
//                                robot.intake.enableCommand()
//                        )
//                )
//                .whenInactive(
//                        new ParallelCommandGroup(
//                                robot.commandGroups.closeBothGates(),
//                                robot.commandGroups.stopCollecting()
//                        )
//                );

        binds.add(GamepadKeys.Trigger.LEFT_TRIGGER + ": open/close gates");

//        toggleBind(GamepadKeys.Button.A, "Change to opposite cell",
//                robot.commandGroups.setShooterGoal(Shooter.GOAL_SIDES.SOUTH),
//                robot.commandGroups.setShooterGoal(Shooter.GOAL_SIDES.NORTH)
//                );

//        keyBind(GamepadKeys.Button.A, "Toggle transfer RPM check",
//                new InstantCommand(() -> isShooterReadyOperated = !isShooterReadyOperated));

        keyBind(robot.gamepadEx1, GamepadKeys.Button.A, "Toggle turret auto tracking", robot.backTurret.autoTrackCommand());

        toggleBind(robot.gamepadEx1, GamepadKeys.Button.DPAD_UP, "frontGate", robot.frontGate.openCommand(), robot.frontGate.closeCommand());
        toggleBind(robot.gamepadEx1, GamepadKeys.Button.DPAD_DOWN, "backGate", robot.backGate.openCommand(), robot.backGate.closeCommand());
        keyBind(robot.gamepadEx1, GamepadKeys.Button.SHARE, "Reset encoder position", robot.backTurret.correctByCommand(130));
        keyBind(robot.gamepadEx1, GamepadKeys.Button.OPTIONS, "Reset encoder position", robot.backTurret.correctByCommand(-130));
        keyBind(robot.gamepadEx1, GamepadKeys.Button.TOUCHPAD, "Enable turret tracking", robot.backTurret.keepParallelCommand());
        toggleBind(robot.gamepadEx1, GamepadKeys.Button.DPAD_RIGHT, "activate intake+transfer continuosly",
                robot.commandGroups.startCollecting(),
                robot.commandGroups.stopCollecting());

        toggleBind(robot.gamepadEx1, GamepadKeys.Button.B, "Stop Shooter",
                        robot.commandGroups.deactivateShooters(),
                        robot.commandGroups.activateShooters()
        );

        keyBind(robot.gamepadEx1, GamepadKeys.Button.Y, "Reset position", opModeData.resetPositionCommand(new Pose(8.6, 8.1, Math.toRadians(90)), robot));
        toggleBind(robot.gamepadEx1, GamepadKeys.Button.X, "Outtake",
                robot.commandGroups.reverseCollecting(),
                robot.commandGroups.stopCollecting()
                );

        holdBind(robot.gamepadEx1, GamepadKeys.Button.RIGHT_BUMPER, "Turn turret right",
                robot.backTurret.setPowerCommand(0.5),
                robot.backTurret.setPowerCommand(0)
                );

        holdBind(robot.gamepadEx1, GamepadKeys.Button.LEFT_BUMPER, "Turn turret left",
                robot.backTurret.setPowerCommand(-0.5),
                robot.backTurret.setPowerCommand(0)
        );


        // Second player binds

        keyBind(robot.gamepadEx2, GamepadKeys.Button.DPAD_LEFT, "P2 correct left", robot.backTurret.correctByCommand(130));
        keyBind(robot.gamepadEx2, GamepadKeys.Button.DPAD_RIGHT, "P2 correct right", robot.backTurret.correctByCommand(-130));
        binds.add("P2 Triggers: turret correction");

        keyBind(robot.gamepadEx2, GamepadKeys.Button.CROSS, "P2 tracking", robot.backTurret.keepParallelCommand());
//        keyBind(robot.gamepadEx2, GamepadKeys.Button.TRIANGLE, "P2 power 0", robot.backTurret.setPowerCommand(0));
        keyBind(robot.gamepadEx2, GamepadKeys.Button.CIRCLE, "P2 undo triggers", robot.backTurret.undoTriggersCommand());

        keyBind(robot.gamepadEx2, GamepadKeys.Button.RIGHT_STICK_BUTTON, "P2 emergency",
                new ParallelCommandGroup(
                        robot.drive.emergencyCommand(),
                        robot.backTurret.keepParallelCommand(),
                        robot.backShooter.setCustomRPMCommand(2900)
                )
                );

        keyBind(robot.gamepadEx2, GamepadKeys.Button.RIGHT_BUMPER, "P2 shooter power up", robot.backShooter.adjustPowerCommand(0.05));
        keyBind(robot.gamepadEx2, GamepadKeys.Button.LEFT_BUMPER, "P2 shooter power down", robot.backShooter.adjustPowerCommand(- 0.05));


    }

    public static void toggleBind(GamepadEx gamepadEx, GamepadKeys.Button button, String description, Command command1, Command command2) {
        gamepadEx.getGamepadButton(button)
                .toggleWhenPressed(
                        command1,
                        command2
                );
        binds.add(button.toString() + ": " + description);
    }

    public static void keyBind(GamepadEx gamepadEx, GamepadKeys.Button button, String description, Command command1) {
        gamepadEx.getGamepadButton(button)
                .whenPressed(
                        command1
                );
        binds.add(button.toString() + ": " + description);
    }

    public static void holdBind(GamepadEx gamepadEx, GamepadKeys.Button button, String description, Command command1, Command command2) {
        gamepadEx.getGamepadButton(button)
                .whenHeld(
                        command1
                )
                .whenReleased(
                        command2
                );
        binds.add(button.toString() + ": " + description);
    }

    public static void triggerBind(GamepadEx gamepadEx, GamepadKeys.Trigger trigger, String description, Command command, Command offCommand) {
        new Trigger(() -> gamepadEx.getTrigger(trigger) > 0.5)
                .whenActive(
                        command
                )
                .whenInactive(
                        offCommand
                );
        binds.add(trigger.toString() + ": " + description);
    }

    public static void periodic(){
        distanceToGoalMM = robot.backShooter.getDistanceToGoalMM(robot.drive.follower.pose().x(), robot.drive.follower.pose().y(), robot.drive.follower.pose().heading());
        robot.telemetry.addLine("----------------------Important data-------------------");
        robot.telemetry.addData("GOAL SIDE: ", robot.backShooter.getGoalSide());
        robot.telemetry.addData("Transfer RPM check", isShooterReadyOperated ? "ON" : "OFF");

//        robot.telemetry.addData("Pinpoint status", robot.pinpoint.get().getDeviceStatus());
//        robot.telemetry.addData("Pinpoint x", robot.pinpoint.get().getEncoderX());
//        robot.telemetry.addData("Pinpoint y", robot.pinpoint.get().getEncoderY());


        robot.telemetry.addLine("________ GATE ________");
        robot.telemetry.addData("Front gate position: ", robot.frontGate.getGatePositionEnum());
        robot.telemetry.addData("Back gate position: ", robot.backGate.getGatePositionEnum());
        robot.telemetry.addLine("----------------------Other Data-----------------------");

        robot.telemetry.addLine("________ ROBOT POSITION ________");
//        robot.pinpoint.update();
//        BarnRobot.getInstance().telemetry.addData("Pinpoint encoders (ticks)", "X %d  Y %d",
//                robot.pinpoint.get().getEncoderX(), robot.pinpoint.get().getEncoderY());
//        BarnRobot.getInstance().telemetry.addData("Pinpoint status", robot.pinpoint.get().getDeviceStatus());
        robot.telemetry.addData("Robot x: ", robot.drive.follower.pose().x());
        robot.telemetry.addData("Robot y: ", robot.drive.follower.pose().y());
        robot.telemetry.addData("Robot heading: ", robot.drive.follower.pose().heading());
        robot.telemetry.addData("After update", robot.drive.follower.pose().toString());

//        robot.telemetry.addData("Robot speed: ", robot.drive.speedModifier);
        robot.telemetry.addLine("____________ SHOOTER ____________");
//        robot.telemetry.addData("Front shooter speed: ", robot.frontShooter.getRPM());
//        robot.telemetry.addData("Back shooter distance to cell: ", robot.backShooter.getDistanceToGoalMM(robot.drive.follower.pose().x(), robot.drive.follower.pose().y(), robot.drive.follower.pose().heading()));
//        robot.backShooter.displayTelemetry(robot.telemetry);
        robot.telemetry.addData("Shooter power: ", robot.backShooter.getPower());
        robot.telemetry.addLine("------------------------------");
        robot.telemetry.addData("Front shooter distance to cell", robot.frontShooter.getDistanceToGoalMM(robot.drive.follower.pose().x(), robot.drive.follower.pose().y(), robot.drive.follower.pose().heading()));
        robot.frontShooter.displayTelemetry(robot.telemetry);

        robot.telemetry.addLine("________ TURRET ________");
//        robot.telemetry.addData("Front turret angle: ", robot.frontTurret.getNominalAngle());
//        robot.telemetry.addData("Back turret angle: ", robot.backTurret.getNominalAngle());
        robot.backTurret.displayTelemetry(robot.telemetry);

        robot.telemetry.addLine("______________________ BINDS ____________________");

//        robot.telemetry.addLine("________ LIMELIGHT ________");
//        robot.telemetry.addData("isDanger?: ", robot.limelight.isTargetInDangerZone(Limelight.Colors.RED, robot.limelight.getPythonResults()));

        binds.forEach(robot.telemetry::addLine);
        robot.periodic();
    }

    public static void end() {
        binds.clear();
    }
}