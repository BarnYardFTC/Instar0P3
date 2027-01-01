package org.firstinspires.ftc.teamcode.subsystems;

import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import java.util.ArrayList;
import java.util.function.Function;

public abstract class BarnSystem extends SubsystemBase {
    protected int apexIndex;
    protected final ArrayList<Function<Double[], Command>> operations = new ArrayList<>();
    public BarnSystem() {
        super();
    }
    public Command getApexCommand(Double[] args, int customApexIndex) {
        return (customApexIndex == -1) ? operations.get(apexIndex).apply(args) : operations.get(customApexIndex).apply(args);
    }
    public void fallBack() {
        Command current = getCurrentCommand();
        if (current != null) {
            current.cancel();
        }
        apexIndex = Math.max(0, apexIndex - 1);
    }
    protected boolean attempt(Runnable action) {
        try {
            action.run();
            return true;
        } catch (Exception e) {
            fallBack();
            return false;
        }
    }
}
