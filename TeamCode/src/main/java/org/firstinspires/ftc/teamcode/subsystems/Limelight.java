package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.general.BarnRobot;
import org.firstinspires.ftc.teamcode.general.OpModeData;

import java.util.ArrayList;
import java.util.List;

public class Limelight extends SubsystemBase {
    private Limelight3A limelight;
    private LLResult latestResult;
    public enum TippedCell{NORTH, SOUTH, NONE}
    private final int TAGS_PER_CELL = 4;
    private List<LLResultTypes.FiducialResult> fiducialResults;
    public Limelight(HardwareMap hwMap, String limelightName) {
        try {
            limelight = hwMap.get(Limelight3A.class, limelightName);
            limelight.setPollRateHz(100);
            limelight.start();
            limelight.pipelineSwitch(1);
        } catch (Exception e){
            limelight = null;
            BarnRobot.getInstance().telemetry.addLine("Limelight init error");
        }
    }

    public void start() {
        if (limelight != null) limelight.start();
    }

    public void update() {
        if (limelight == null) return;

        LLResult result = limelight.getLatestResult();
        if (result != null) {
            latestResult = result;
            fiducialResults = latestResult.getFiducialResults();
        }
    }
    public LLResult getLatestResult() {
        return latestResult;
    }

    public boolean hasValidTarget() {
        return latestResult != null && latestResult.isValid();
    }
    public double getTx() {
        return hasValidTarget() ? latestResult.getTx() : 0.0;
    }

    public double getTy() {
        return hasValidTarget() ? latestResult.getTy() : 0.0;
    }

    public double getTa() {
        return hasValidTarget() ? latestResult.getTa() : 0.0;
    }
    public ArrayList<Integer> getCellTagsId() {
        LLResultTypes.FiducialResult goalID;
        ArrayList<Integer> tagsList = new ArrayList<>();
        if (fiducialResults == null) return tagsList;

        for (LLResultTypes.FiducialResult fr : fiducialResults) {
                goalID = fr;
                tagsList.add(goalID.getFiducialId());
        }
        return tagsList;
    }


    public TippedCell getTippedCell(OpModeData.AllianceColor allianceColor) {
        final boolean isRed = allianceColor == OpModeData.AllianceColor.RED;

        int northStartId = isRed ? 30 : 42;
        int southStartId = isRed ? 34 : 38;

        for (int id : getCellTagsId()) {
            if (id >= northStartId && id < northStartId + TAGS_PER_CELL) {
                return TippedCell.NORTH;
            }

            if (id >= southStartId && id < southStartId + TAGS_PER_CELL) {
                return TippedCell.SOUTH;
            }
        }

        return TippedCell.NONE;
    }

    public Limelight3A get() {
        return limelight;
    }

    @Override
    public void periodic() {
        super.periodic();
        update();
    }
}