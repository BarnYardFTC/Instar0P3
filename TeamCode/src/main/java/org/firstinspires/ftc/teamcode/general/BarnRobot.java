package org.firstinspires.ftc.teamcode.general;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;

import com.bylazar.gamepad.PanelsGamepad;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.subsystems.CommandGroups;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Gate;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;
import org.firstinspires.ftc.teamcode.subsystems.Pinpoint;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;


public class BarnRobot {
    private static BarnRobot instance;
    public Telemetry telemetry;
    public OpModeData opModeData;
    private Gamepad rawGamepad1;
    private Gamepad rawGamepad2;
    public GamepadEx gamepadEx1;
    public GamepadEx gamepadEx2;

    public Drivetrain drive;
    public Intake intake;
    public Transfer transfer;
    public Gate frontGate;
    public Gate backGate;
    public final double FRONT_OPEN_POS = 0.56;
    public final double FRONT_CLOSE_POS = 0.4;
    public final double BACK_OPEN_POS = 0.60;
    public final double BACK_CLOSE_POS = 0.35;
    public Shooter frontShooter;
    public Shooter backShooter;
    public Turret frontTurret;
    public Turret backTurret;
    public Pinpoint pinpoint;
    public Limelight limelight;
    public CommandGroups commandGroups;

    public enum Hardware {
        DRIVETRAIN_LB("leftBackDrivetrain"),
        DRIVETRAIN_LF("leftFrontDrivetrain"),
        DRIVETRAIN_RB("rightBackDrivetrain"),
        DRIVETRAIN_RF("rightFrontDrivetrain"),
        PINPOINT("pinpoint"),
        LIMELIGHT("limelight"),
        INTAKE("intake"),
        TRANSFER("transfer"),
        FRONT_GATE("frontGate"),
        BACK_GATE("backGate"),
        FRONT_TURRET("frontTurret"),
        BACK_TURRET("backTurret"),
        FRONT_TURRET_ENCODER("frontTurretEncoder"),
        BACK_TURRET_ENCODER("backTurretEncoder"),
        SHOOTER_FRONT("shooterMotorFront"),
        SHOOTER_BACK("shooterMotorBack");

        public final String key;

        Hardware(String key) {
            this.key = key;
        }
    }
    public static boolean isRobotInitialized = false;

    public static synchronized BarnRobot getInstance() {
        if (instance == null) {
            instance = new BarnRobot();
            isRobotInitialized = true;
        }
        return instance;
    }

    public void init(LinearOpMode opMode){
        init(opMode, new OpModeData(OpModeData.OpModeType.TELEOP, new Pose(8.6, 8.1, Math.toRadians(90))));
    }

    public void init(LinearOpMode opMode, OpModeData opModeData) {
        this.opModeData = opModeData;
        rawGamepad1 = opMode.gamepad1;
        rawGamepad2 = opMode.gamepad2;
        gamepadEx1 = new GamepadEx(rawGamepad1);
        gamepadEx2 = new GamepadEx(rawGamepad2);
        telemetry = new JoinedTelemetry(opMode.telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());

        pinpoint = new Pinpoint(opMode.hardwareMap, Hardware.PINPOINT.key);
//        limel.ight = new Limelight(opMode.hardwareMap, Hardware.LIMELIGHT.key);
        drive = new Drivetrain(
                opMode.hardwareMap,
                Hardware.DRIVETRAIN_LF.key,
                Hardware.DRIVETRAIN_RF.key,
                Hardware.DRIVETRAIN_LB.key,
                Hardware.DRIVETRAIN_RB.key
        );
        intake = new Intake(opMode.hardwareMap, Hardware.INTAKE.key);
        transfer = new Transfer(opMode.hardwareMap, Hardware.TRANSFER.key);
        frontGate = new Gate(opMode.hardwareMap, Hardware.FRONT_GATE.key, FRONT_CLOSE_POS, FRONT_OPEN_POS);
        backGate = new Gate(opMode.hardwareMap, Hardware.BACK_GATE.key, BACK_CLOSE_POS, BACK_OPEN_POS);
        frontShooter = new Shooter(opMode.hardwareMap, Hardware.SHOOTER_FRONT.key, Shooter.ShooterMode.NECTAR, DcMotorSimple.Direction.REVERSE);
        backShooter = new Shooter(opMode.hardwareMap, Hardware.SHOOTER_BACK.key, Shooter.ShooterMode.POLLEN, DcMotorSimple.Direction.REVERSE);
        frontTurret = new Turret(opMode.hardwareMap, Hardware.FRONT_TURRET.key, Hardware.FRONT_TURRET_ENCODER.key, 90, 8, false);
        backTurret = new Turret(opMode.hardwareMap, Hardware.BACK_TURRET.key, Hardware.BACK_TURRET_ENCODER.key, 90, -3.75, true);
        commandGroups = new CommandGroups(this);
    }

    public void periodic() {
        telemetry.update();
        updateGamepad();
        drive.follower.update();
        pinpoint.update();
        if (pinpoint.get().getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY) {
            OpModeData.lastPose = drive.follower.pose();
        }
    }

    public boolean sticksUsed() {
        return Math.abs(gamepadEx1.getLeftX()) > 0.05 ||
                Math.abs(gamepadEx1.getLeftY()) > 0.05 ||
                Math.abs(gamepadEx1.getRightX()) > 0.05;
    }

    public void updateGamepad() {
        if (gamepadEx1 != null && rawGamepad1 != null) {
            gamepadEx1.gamepad = PanelsGamepad.INSTANCE
                    .getFirstManager()
                    .asCombinedFTCGamepad(rawGamepad1);
        }

        if (gamepadEx2 != null && rawGamepad2 != null) {
            gamepadEx2.gamepad = PanelsGamepad.INSTANCE
                    .getSecondManager().asCombinedFTCGamepad(rawGamepad2);
        }
    }

    public InstantCommand rumble(){
        return new InstantCommand(() -> gamepad1.rumble(100));
    }
}
