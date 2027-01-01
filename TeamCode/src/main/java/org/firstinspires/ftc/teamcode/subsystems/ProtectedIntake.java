package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.teamcode.general.BarnRobot;

import java.util.ArrayList;
import java.util.function.Function;

public class ProtectedIntake extends BarnSystem {
    // core fields
    private DcMotor motor;
    private ElapsedTime timer;

    public ProtectedIntake(HardwareMap hwMap, String motorName) {
        operations.add((Double[] args) -> new InstantCommand(() -> BarnRobot.getInstance().telemetry.addLine("Intake failed"), this));
        operations.add((Double[] args) -> new InstantCommand(() -> attempt(() -> motor.setPower(args[0])), this));
        operations.add((Double[] args) -> new InstantCommand(() -> attempt(() -> motor.setPower(args[1])), this));
        operations.add((Double[] args) -> pulseIntakeCommand());

        try {
            motor = hwMap.get(DcMotor.class, motorName);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            motor.setDirection(DcMotorSimple.Direction.FORWARD);
            apexIndex = operations.size() - 1;
        } catch (Exception e) {
            apexIndex = 0;
        }
    }



    // Commands can be private now
    private Command pulseIntakeCommand(){
        timer = new ElapsedTime();

        return new SequentialCommandGroup(
                new InstantCommand(timer::reset),
                new RunCommand(() -> {
                    double isTime = timer.seconds() % 1.0 < 0.5 ? 0.7 : 0.01;
                    attempt(() -> motor.setPower(isTime));
                }, this)
        );
    }
}
