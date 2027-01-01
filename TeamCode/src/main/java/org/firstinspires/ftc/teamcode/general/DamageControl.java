package org.firstinspires.ftc.teamcode.general;

import com.seattlesolvers.solverslib.command.Command;

// basically a durability certificate
// if a subsystem implements that and the fallback is overridden correctly
// then it can adapt to failures in real time
public interface DamageControl {

    //Index to start from the most advanced -1
    Command getApexCommand(Double[] args, int startApexIndex);
    void fallBack();
}
