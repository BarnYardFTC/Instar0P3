package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@Configurable
public class Gate extends SubsystemBase {

    private final Servo gateServo;
    private String servoName;
    public double closePos;
    public double openPos;
    public double servoPos = 0.9;
    public boolean isOpened = false;
    public enum POSITIONS {FLOW, BLOCK}

    public Gate(HardwareMap hwMap, String servoName, double closePos, double openPos){
        gateServo = hwMap.get(Servo.class, servoName);
        gateServo.setDirection(Servo.Direction.FORWARD);
        this.openPos = openPos;
        this.closePos = closePos;
        this.servoName = servoName;
        setClose();
    }

    @Override
    public void periodic() {
        gateServo.setPosition(servoPos);
    }

    public void setServoPos(double pos){
        servoPos = pos;
    }

    public double getServoPos(){
        return gateServo.getPosition();
    }

    public void setOpen(){
        servoPos = openPos;
        isOpened = true;
    }

    public void setClose(){
        servoPos = closePos;
        isOpened = false;
    }

    public boolean getGatePosition(){
        return isOpened;
    }

    public POSITIONS getGatePositionEnum(){
        return isOpened ? POSITIONS.FLOW : POSITIONS.BLOCK;
    }

    public Command closeCommand(){
        return new InstantCommand(this::setClose, this);
    }

    public Command openCommand(){
        return new InstantCommand(this::setOpen, this);
    }

    public void displayTelemetry(Telemetry telemetry){
        telemetry.addData(servoName + " position: ", getGatePosition());
    }
}
