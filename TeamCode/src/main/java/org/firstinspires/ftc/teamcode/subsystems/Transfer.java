package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.ConditionalCommand;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

public class Transfer extends SubsystemBase {

    private final DcMotor transferMotor;

    public Transfer(HardwareMap hwMap, String motorName){
        transferMotor = hwMap.get(DcMotor.class, motorName);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transferMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        transferMotor.setDirection(DcMotorSimple.Direction.FORWARD);
    }

    public Command enableCommand(){
        return new InstantCommand(() -> transferMotor.setPower(1), this);
    }

    public RunCommand enableContiniousliCommand() {
        return new RunCommand(() -> transferMotor.setPower(1), this);
    }
    public Command enableWithPowerCommand(DoubleSupplier power) {
        return new RunCommand(() -> transferMotor.setPower(power.getAsDouble()), this);
    }


    public RunCommand enableIfReady(BooleanSupplier isReady) {
        return new RunCommand(
                () -> transferMotor.setPower(isReady.getAsBoolean() ? 1: 0.0),
                this
        );
    }

    public RunCommand enableIfReadyOnDistance(BooleanSupplier isReady, DoubleSupplier distance){
        return new RunCommand(
                () -> transferMotor.setPower((distance.getAsDouble() < 1450) ? 1 : (isReady.getAsBoolean()) ? 1 : 0),
                this
        );
    }

    public Command disableCommand(){
        return new InstantCommand(() -> transferMotor.setPower(0), this);
    }

    public Command reverseCommand(){
        return new InstantCommand(() -> transferMotor.setPower(-1), this);
    }

}
