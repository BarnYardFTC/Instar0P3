package org.firstinspires.ftc.teamcode.opmodes.auto.north;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.*;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.goShoot;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.goCollect;
import static org.firstinspires.ftc.teamcode.opmodes.auto.north.NorthTemplate.goPark;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.Constants;
import org.firstinspires.ftc.teamcode.general.OpModeData;

@Configurable
@Autonomous(name = "Handicapped North", group = "Red North")
public class NorthHandicapped extends CommandOpMode {

    BarnRobot robot;
    public static double delayInS = 10;

    @Override
    public void initialize() {
        robot = BarnRobot.getInstance();
        robot.init(this);
        robot.drive.emergencyCommand();
        robot.commandGroups.closeBothGates();
        robot.backShooter.setDefaultCommand(
                robot.backShooter.setCustomRPMCommand(3200)
        );
        schedule(autoRoutine());
    }



    public Command autoRoutine(){
        return new SequentialCommandGroup(
                robot.backTurret.calibrateCommand(),
                robot.commandGroups.startCollecting(),
                robot.backTurret.setTgtCommand(0),
                new WaitCommand((long) delayInS * 1000),
                robot.commandGroups.autoShootingSequence(),
                robot.drive.moveCommand(0, 1, 1)
        );
    }

    @Override
    public void run() {
        robot.periodic();
        super.run();
    }

    @Override
    public void end() {
        super.end();
    }
}
