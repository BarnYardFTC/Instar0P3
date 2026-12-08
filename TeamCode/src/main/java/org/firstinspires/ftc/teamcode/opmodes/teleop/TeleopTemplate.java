package org.firstinspires.ftc.teamcode.opmodes.teleop;



import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.ParallelRaceGroup;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.photon.PhotonCore;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

import java.util.ArrayList;

public class TeleopTemplate {
    private static final ArrayList<String> binds = new ArrayList<>();
    private static final BarnRobot robot = BarnRobot.getInstance();


    public static void apply(OpMode opMode, boolean isFieldCentric, OpModeData opModeData) {
        PhotonCore.enable();
        robot.init(opMode, opModeData);
        if(isFieldCentric) robot.drive.setDefaultCommand(robot.drive.fieldCentricCommand());

        // Corner with red line
        robot.drive.follower.setPose(opModeData.initalPose);
        robot.drive.follower.update();

        robot.backShooter.setDefaultCommand(robot.backShooter.operateShooterBasedOnDistance(opModeData.allianceColor));
        robot.frontShooter.setDefaultCommand(robot.frontShooter.operateShooterBasedOnDistance(opModeData.allianceColor));
//        else robot.drive.setDefaultCommand(robot.drive.followPollenCommand());
        // Binds
//        triggerBind(GamepadKeys.Trigger.LEFT_TRIGGER, "Reverse Transfer & Intake", new ParallelCommandGroup(robot.intake.reverseCommand(), robot.transfer.reverseCommand()),new ParallelCommandGroup(robot.intake.disableCommand(),robot.transfer.disableCommand()));
//        triggerBind(GamepadKeys.Trigger.RIGHT_TRIGGER, "Intake & Transfer", new ParallelCommandGroup(robot.intake.enableCommand(), robot.transfer.enableCommand()),new ParallelCommandGroup(robot.intake.disableCommand(),robot.transfer.disableCommand())) ;

//        triggerBind(GamepadKeys.Trigger.RIGHT_TRIGGER, "Intake",
//              robot.intake.stopIntakeOppALience(robot.limelight.isTargetInDangerZone(Limelight.Colors.RED, robot.limelight.getPythonResults())),
//              robot.intake.stopIntakeOppALience(robot.limelight.isTargetInDangerZone(Limelight.Colors.RED, robot.limelight.getPythonResults()))
//        );

        new Trigger(() -> robot.gamepadEx1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.01)
                .whileActiveOnce(
                        new ParallelCommandGroup(
                                robot.frontGate.openCommand(), robot.backGate.openCommand(),
                                robot.transfer.enableIfReady(() -> robot.frontShooter.getReadiness() && robot.backShooter.getReadiness()),//&& robot.backShooter.getReadiness
                                robot.intake.enableCommand()
                        )
                )
                .whenInactive(
                        new ParallelCommandGroup(
                                robot.frontGate.closeCommand(), robot.backGate.closeCommand(),
                                robot.intake.disableCommand(),
                                robot.transfer.disableCommand()
                        )
                );



        binds.add(GamepadKeys.Trigger.RIGHT_TRIGGER + ": Intake & Transfer");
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
        binds.add(GamepadKeys.Trigger.LEFT_TRIGGER + ": activate reversed intake + transfer");

        toggleBind(GamepadKeys.Button.A, "Change to opposite cell",
                new ParallelCommandGroup(
                    robot.backShooter.setGoalSideCommand(Shooter.GOAL_SIDES.SOUTH),
                    robot.frontShooter.setGoalSideCommand(Shooter.GOAL_SIDES.SOUTH)
                ),
                new ParallelCommandGroup(
                    robot.backShooter.setGoalSideCommand(Shooter.GOAL_SIDES.NORTH),
                    robot.frontShooter.setGoalSideCommand(Shooter.GOAL_SIDES.NORTH)
                ));

        holdBind(GamepadKeys.Button.LEFT_STICK_BUTTON, "Change speed", robot.drive.setSlowModeCommand(), robot.drive.setFastModeCommand());

        toggleBind(GamepadKeys.Button.DPAD_UP, "frontGate", robot.frontGate.openCommand(), robot.frontGate.closeCommand());
        toggleBind(GamepadKeys.Button.DPAD_DOWN, "backGate", robot.backGate.openCommand(), robot.backGate.closeCommand());

        toggleBind(GamepadKeys.Button.B, "Stop Shooter",
                new ParallelCommandGroup(
                        robot.backShooter.stopShooter(),
                        robot.frontShooter.stopShooter()
                ),
                new ParallelCommandGroup(
                    robot.backShooter.operateShooterBasedOnDistance(opModeData.allianceColor),
                    robot.frontShooter.operateShooterBasedOnDistance(opModeData.allianceColor)
                )
        );

        keyBind(GamepadKeys.Button.X, "Reset position", opModeData.resetPositionCommand(new Pose(8.6, 8.1, Math.toRadians(90)), robot));

        keyBind(GamepadKeys.Button.RIGHT_BUMPER, "Turn Turret Right",
                new ParallelCommandGroup(
                        robot.backTurret.addTgtCommand(10),
                        robot.frontTurret.addTgtCommand(10)
                )
        );
        keyBind(GamepadKeys.Button.LEFT_BUMPER, "Turn Turret Left",
            new ParallelCommandGroup(
                    robot.backTurret.addTgtCommand(-10),
                    robot.frontTurret.addTgtCommand(-10)
            )
        );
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

        robot.telemetry.addLine("________ ROBOT POSITION ________");
        robot.telemetry.addData("Robot x: ", robot.drive.follower.pose().x());
        robot.telemetry.addData("Robot y: ", robot.drive.follower.pose().y());
        robot.telemetry.addData("Robot heading: ", robot.drive.follower.pose().heading());

        robot.telemetry.addData("Robot speed: ", robot.drive.speedModifier);
        robot.telemetry.addLine("________ SHOOTER ________");
        robot.telemetry.addData("Front shooter speed: ", robot.frontShooter.getRPM());
        robot.telemetry.addData("Back shooter distance to cell: ", robot.backShooter.getDistanceToGoalMM(robot.drive.follower.pose().x(), robot.drive.follower.pose().y(), robot.drive.follower.pose().heading(), robot.opModeData.allianceColor));
        robot.backShooter.displayTelemetry(robot.telemetry);
        robot.telemetry.addLine("------------------------------");
        robot.telemetry.addData("Front shooter distance to cell", robot.frontShooter.getDistanceToGoalMM(robot.drive.follower.pose().x(), robot.drive.follower.pose().y(), robot.drive.follower.pose().heading(), robot.opModeData.allianceColor));
        robot.frontShooter.displayTelemetry(robot.telemetry);

        robot.telemetry.addLine("________ TURRET ________");
//        robot.telemetry.addData("Front turret angle: ", robot.frontTurret.getAngle());
//        robot.telemetry.addData("Back turret angle: ", robot.backTurret.getAngle());

        robot.telemetry.addLine("________ GATE ________");
        robot.telemetry.addData("Front gate position: ", robot.frontGate.getGatePositionEnum());
        robot.telemetry.addData("Back gate position: ", robot.backGate.getGatePositionEnum());

//        robot.telemetry.addLine("________ LIMELIGHT ________");
//        robot.telemetry.addData("isDanger?: ", robot.limelight.isTargetInDangerZone(Limelight.Colors.RED, robot.limelight.getPythonResults()));

        binds.forEach(robot.telemetry::addLine);

        robot.periodic();
    }

    public static void end() {
        OpModeData.lastPose = robot.drive.follower.pose();
        binds.clear();
    }
}