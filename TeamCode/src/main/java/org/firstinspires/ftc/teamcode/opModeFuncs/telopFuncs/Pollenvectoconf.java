package org.firstinspires.ftc.teamcode.opModeFuncs.telopFuncs;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.subsystems.Master;


public class Pollenvectoconf {
    private Master master;
    public static double pollen;
    public static double nectar;
    public double pollenOffset;
    public double nectarOffset;
    public double offsetIncrementPollen;
    public double offsetIncrementNectar;

    public Pollenvectoconf(Master master) {
        this.master = master;
        pollen = 2500;
        nectar = 2500;
        pollenOffset = 150;
        nectarOffset = 0;
        offsetIncrementNectar = 50;
        offsetIncrementPollen = 50;
    }

    public void setPollenOffset(double inc) {
        pollenOffset += inc;
    }
    public void setNectarOffset(double inc) {
        nectarOffset += inc;
    }
    public double getPollenOffset() {
        return pollenOffset;
    }
    public double getNectarOffset() {
        return nectarOffset;
    }
}
