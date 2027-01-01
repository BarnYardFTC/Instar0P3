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
import org.firstinspires.ftc.teamcode.general.DamageControl;

import java.util.ArrayList;
import java.util.function.Function;

public class ProtectedIntake extends SubsystemBase implements DamageControl {
    // core fields
    private DcMotor motor;
    private ElapsedTime timer;

    // safety fields
    private int apexIndex;
    private final ArrayList<Function<Double[], Command>> operations = new ArrayList<>();

    public ProtectedIntake(HardwareMap hwMap, String motorName) {
        operations.add((Double[] args) -> new InstantCommand(() -> BarnRobot.getInstance().telemetry.addLine("Intake failed"), this));
        operations.add((Double[] args) -> new InstantCommand(() -> safeSetPower(args[0]), this));
        operations.add((Double[] args) -> new InstantCommand(() -> safeSetPower(args[1]), this));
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

    // set power but try catch because writing it each time is meh
    private void safeSetPower(double power) {
        try {
            motor.setPower(power);
        } catch (Exception e) {
            fallBack();
        }
    }

    // returns the best command available
    @Override
    public Command getApexCommand(Double[] args, int customApexIndex) {
        return (customApexIndex == -1) ? operations.get(apexIndex).apply(args) : operations.get(customApexIndex).apply(args);
    }

    // if something fails it backpedals on expectations until nothing fails
    @Override
    public void fallBack() {
        Command current = getCurrentCommand();
        if (current != null) {
            current.cancel();
        }
        apexIndex = Math.max(0, apexIndex - 1);
    }

    // Commands can be private now
    private Command pulseIntakeCommand(){
        timer = new ElapsedTime();

        return new SequentialCommandGroup(
                new InstantCommand(timer::reset),
                new RunCommand(() -> {
                    double isTime = timer.seconds() % 1.0 < 0.5 ? 0.7 : 0.01;
                    safeSetPower(isTime);
                }, this)
        );
    }
}
