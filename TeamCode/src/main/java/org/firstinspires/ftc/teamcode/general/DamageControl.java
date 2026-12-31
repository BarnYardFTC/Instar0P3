package org.firstinspires.ftc.teamcode.general;

import com.seattlesolvers.solverslib.command.Command;

// basically a durability certificate
// if a subsystem implements that and the fallback is overridden correctly
// then it can adapt to failures in real time
public interface DamageControl {
    Command getApexCommand(Double[] args);
    void fallBack();
}
