package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.autonomous.StateMachine.State;
import org.firstinspires.ftc.teamcode.hardware.Hardware;

public abstract class BaseAbstractState extends State {
    public boolean done;
    public Gamepad gamepad1;
    public Telemetry telemetry;
    public Hardware robot;

    public BaseAbstractState(Hardware robot,Gamepad gamepad1, Telemetry telemetry) {
        this.gamepad1 = gamepad1;
        this.telemetry = telemetry;
        this.robot = robot;
    }

    public BaseAbstractState() {

    }

    public abstract void enter();

    public abstract boolean isEnded();

}
