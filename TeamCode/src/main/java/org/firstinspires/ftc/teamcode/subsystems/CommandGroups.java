package org.firstinspires.ftc.teamcode.subsystems;

import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;

public class CommandGroups {
    private final BarnRobot robot;

    public CommandGroups(BarnRobot robot){
        this.robot = robot;
    }

    public Command openBothGates(){
        return new ParallelCommandGroup(
                robot.frontGate.openCommand(),
                robot.backGate.openCommand()
        );
    }

    public Command closeBothGates(){
        return new ParallelCommandGroup(
                robot.frontGate.closeCommand(),
                robot.backGate.closeCommand()
        );
    }

    public Command autoCollecting(){
        return new ParallelCommandGroup(
                robot.intake.pulseIntakeCommand(),
                robot.transfer.enableCommand()
        );
    }

    public Command startCollecting(){
        return new ParallelCommandGroup(
                robot.intake.enableCommand(),
                robot.transfer.enableCommand()
        );
    }

    public Command stopCollecting(){
        return new ParallelCommandGroup(
                robot.intake.disableCommand(),
                robot.transfer.disableCommand()
        );
    }

    public Command reverseCollecting(){
        return new ParallelCommandGroup(
                robot.intake.reverseCommand(),
                robot.transfer.reverseCommand()
        );
    }

    public Command activateShooters(OpModeData.AllianceColor color){
        return new ParallelCommandGroup(
                robot.frontShooter.operateShooterBasedOnDistance(color),
                robot.backShooter.operateShooterBasedOnDistance(color)
        );
    }

    public Command deactivateShooters(){
        return new ParallelCommandGroup(
                robot.frontShooter.stopShooter(),
                robot.backShooter.stopShooter()
        );
    }

    public Command setShooterGoal(Shooter.GOAL_SIDES goalSide){
        return new ParallelCommandGroup(
                robot.frontShooter.setGoalSideCommand(goalSide),
                robot.backShooter.setGoalSideCommand(goalSide)
        );
    }

    public Command addTurretTargetAngles(double frontAngleDeg, double backAngleDeg) {
        return new ParallelCommandGroup(
                robot.frontTurret.addTgtCommand(frontAngleDeg),
                robot.backTurret.addTgtCommand(backAngleDeg)
        );
    }

    public Command setTurretTargetAngles(double frontAngleDeg, double backAngleDeg) {
        return new ParallelCommandGroup(
                robot.frontTurret.setTgtCommand(frontAngleDeg),
                robot.backTurret.setTgtCommand(backAngleDeg)
        );
    }

    public Command autoShootingSequence(){
        return new SequentialCommandGroup(
                openBothGates(),
                autoCollecting(),
                new WaitCommand(3000),
                closeBothGates()
        );
    }

}
