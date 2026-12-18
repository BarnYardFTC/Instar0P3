package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import java.util.function.DoubleSupplier;

@Configurable
public class Intake extends SubsystemBase {
    private final DcMotor intakeMotor;
    public static double motorPower = 0.5;
    private ElapsedTime intakeTimer;

    public Intake(HardwareMap hwMap, String motorName) {
        intakeMotor = hwMap.get(DcMotor.class, motorName);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
    }

    public RunCommand enableContiniousliCommand() {
        return new RunCommand(() -> intakeMotor.setPower(0.7), this);
    }

    public Command enableCommand() {
        return new InstantCommand(() -> intakeMotor.setPower(0.7), this);
    }

    public Command enableWithPowerSupplierCommand(DoubleSupplier power){
        return new RunCommand(() -> intakeMotor.setPower(power.getAsDouble()), this);
    }

    public Command enableWithPowerCommand(double power){
        return new RunCommand(() -> intakeMotor.setPower(power));
    }

    public Command disableCommand() {
        return new InstantCommand(() -> intakeMotor.setPower(0), this);
    }

    public Command stopIntakeOppALience(boolean isDangerous){
        if(!isDangerous) return new InstantCommand(() -> intakeMotor.setPower(0.7));
        else return new InstantCommand(() -> intakeMotor.setPower(0));
    }
    public RunCommand reverseCommand(){
        return new RunCommand(() -> intakeMotor.setPower(-1), this);
    }

    public Command pulseIntakeCommand(){
        intakeTimer = new ElapsedTime();

        return new SequentialCommandGroup(
            new InstantCommand(intakeTimer::reset),
            new RunCommand(() -> {
                double isTime = intakeTimer.seconds() % 1.0 < 0.5 ? 0.7 : 0.01;
                intakeMotor.setPower(isTime);
            }, this)
        );
    }
}
