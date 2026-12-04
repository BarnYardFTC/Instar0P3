package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import java.util.ArrayList;
import java.util.HashSet;

public class Limelight extends SubsystemBase {
    private final Limelight3A limelight;
    private LLResult latestResult;
    public double tx = 0.0;
    public double ta = 0.0;
    public double targetId = -1;
//    public boolean isData = false;
//    public boolean isValid = false;
    public int currentPipeline = 7;
    private double targetSizeCoefficient = 1.677;
//    public boolean targetAchieved = false;
    public enum Colors {RED, BLUE}

    // Intake tracking state & thresholds
    private int intakenArtifactCount = 0;
    private boolean wasInIntakeZone = false;
    // Entry thresholds for yellow vs red/blue artifacts due to size differences
    public double yellowIntakeEntryTx = 200;
    public double yellowIntakeEntryTa = 9.0;
    public double colorArtifactIntakeEntryTx = 200.0;
    public double colorArtifactIntakeEntryTa = 9.0;

    // Fallback default thresholds
    public double intakeEntryTy = -8.0;
    public double intakeEntryTa = 8.0;

    private double[] pythonOutput;
    private final ArrayList<double[]> numberedPythonOutputs = new ArrayList<>();
    private final HashSet<Double> countedTargetIds = new HashSet<>();
    private double intakeZoneTargetId = -1;
    private double pythonOutputId = 0;


//    private List<LLResultTypes.ColorResult> colorResults;
    public Limelight(HardwareMap hwMap, String limelightName) {
        limelight = hwMap.get(Limelight3A.class, limelightName);
        limelight.setPollRateHz(100);
        limelight.start();
        limelight.pipelineSwitch(currentPipeline);
    }

    public void switchPipeline(int num) {
        limelight.pipelineSwitch(num);
        currentPipeline = num;
    }

    public void update() {
//        if (!targetAchieved)
        latestResult = limelight.getLatestResult();
        updatePythonTargets();
        updateIntakeTracker();
    }

    public void updateIntakeTracker() {
        ArrayList<double[]> pythonTargets = getPythonResults();
        double[] bestTarget = getBestPythonTarget(pythonTargets);

        if (bestTarget != null && bestTarget.length >= 3) {
            tx = Math.abs(bestTarget[0]);
            ta = Math.abs(bestTarget[2]);
            targetId = bestTarget[4];
            int colorId = bestTarget.length >= 4 ? (int) Math.round(bestTarget[3]) : 1;
            double entryTy = colorId==2 || colorId==3 ? colorArtifactIntakeEntryTx : yellowIntakeEntryTx;
            double entryTa = colorId==2 || colorId==3 ? colorArtifactIntakeEntryTa : yellowIntakeEntryTa;
            if ((tx <= entryTy || ta >= entryTa) && !countedTargetIds.contains(targetId)) {
                wasInIntakeZone = true;
                intakeZoneTargetId = targetId;
            } else if (wasInIntakeZone) {
                wasInIntakeZone = false;
                intakenArtifactCount++;
                countedTargetIds.add(intakeZoneTargetId);
                intakeZoneTargetId = -1;
            }
        } else if (wasInIntakeZone) {
            wasInIntakeZone = false;
            intakenArtifactCount++;
            countedTargetIds.add(intakeZoneTargetId);
            intakeZoneTargetId = -1;
        }
    }
    public boolean isInTargetZone(){
        return wasInIntakeZone;
    }
    public int getIntakenArtifactCount() {
        return intakenArtifactCount;
    }

    public void resetIntakenArtifactCount() {
        intakenArtifactCount = 0;
        wasInIntakeZone = false;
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


    public Limelight3A get() {
        return limelight;
    }

    private void updatePythonTargets() {
        ArrayList<double[]> previousOutputs = new ArrayList<>(numberedPythonOutputs);
        numberedPythonOutputs.clear();

        if (latestResult == null) {
            return;
        }

        pythonOutput = latestResult.getPythonOutput();
        if (pythonOutput == null || pythonOutput.length < 4) {
            return;
        }

        for (int i = 0; i + 3 < pythonOutput.length; i += 4) {
            double tx = pythonOutput[i];
            double ty = pythonOutput[i+1];
            double ta = pythonOutput[i+2];
            double colorId = pythonOutput[i+3];

            double matchId = -1;

            for (double[] outputs : previousOutputs) {
                if (outputs[3] == colorId && Math.abs(outputs[0] - tx) <= 50 && Math.abs(outputs[1] - ty) <= 50) {
                    matchId = outputs[4];
                    break;
                }
            }

            if (matchId != -1) {
                numberedPythonOutputs.add(new double[]{tx, ty, ta, colorId, matchId});
            } else {
                numberedPythonOutputs.add(new double[]{tx, ty, ta, colorId, pythonOutputId++});
            }
        }
    }

    /**
     * 0 - x offset from center of screen to center of target(pixels)
     * 1 - y offset from center of screen to center of target(pixels)
     * 2 - area in percentage of detected target(percents)
     * 3 - color ID (1 - yellow, 2 - blue, 3 - red)
     * 4 - tracked object ID (for each new/different target)
     *
     * @return array of these 5 numbers for every target on the screen
     * PIPELINE WILL WORK ONLY WITH FULL LIGHT ON
     */
    public ArrayList<double[]> getPythonResults() {
        return new ArrayList<>(numberedPythonOutputs);
    }

    public double[] getBestPythonTarget() {
        return getBestPythonTarget(getPythonResults());
    }

    public double[] getBestPythonTarget(ArrayList<double[]> pythonTargets) {
        if (pythonTargets == null || pythonTargets.isEmpty()) return null;
        double[] best = pythonTargets.get(0);
        for (double[] target : pythonTargets) {
            if (target != null && target.length >= 3 && best != null && best.length >= 3) {
                if (target[2] > best[2]) {
                    best = target;
                }
            }
        }
        return best;
    }

    public ArrayList<double[]> detectOppositeColor(Colors color, ArrayList<double[]> pythonOutputs){
        ArrayList<double[]> oppositeTargets = new ArrayList<>();
        switch (color){
            case BLUE:
                for (double[] target : pythonOutputs) {
                    if (target[3] == 3){
                        oppositeTargets.add(target);
                    }
                }
                break;
            case RED:
                for (double[] target : pythonOutputs) {
                    if (target[3] == 2){
                        oppositeTargets.add(target);
                    }
                }
                break;
        }
        return oppositeTargets;
    }

    public boolean isTargetInDangerZone(Colors color, ArrayList<double[]> pythonOutputs){
        ArrayList<double[]> oppositeTargets = new ArrayList<>();
        oppositeTargets = detectOppositeColor(color,pythonOutputs );
        double distanceLimit = 8; //it was 9
        for (double[] target:oppositeTargets) {
            if (target[2] >= distanceLimit){
                return true;
            }
        }
        return false;
    }




    @Override
    public void periodic() {
        super.periodic();
        update();
    }
}