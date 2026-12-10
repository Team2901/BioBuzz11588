package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.hardware.Transfer;
import org.firstinspires.ftc.teamcode.hardware.TransferPosition;

import java.util.ArrayList;

@TeleOp (name = "TestTransfer", group = "test")
public class TestTransfer extends OpMode {
    Transfer testTransfer;
    @Override
    public void init() {
        TransferPosition MIDDLE = new TransferPosition("MIDDLE", 525);
        TransferPosition RIDDLE = new TransferPosition("RIDDLE", 725);
        ArrayList<TransferPosition> positions = new ArrayList<>();
        positions.add(MIDDLE);
        positions.add(RIDDLE);
        testTransfer = new Transfer(this.hardwareMap, telemetry, positions,-1);
    }

    @Override
    public void loop() {
        if(gamepad1.aWasPressed()){
            telemetry.addData("Position", testTransfer.getPositionAsString());
        }

        if(gamepad1.bWasPressed()){
            telemetry.addData("Motor Position", testTransfer.getMotorPosition());
        }

        if(gamepad1.yWasPressed()){
            testTransfer.moveToNext();
        }

        if(gamepad1.xWasPressed()){
            testTransfer.goToStart();
        }

        if(gamepad1.dpadDownWasPressed()){
            testTransfer.goToEnd();
        }

        if(gamepad1.dpadUpWasPressed()){
            testTransfer.moveToPrevious();
        }

        if(gamepad1.dpadRightWasPressed()){
            testTransfer.moveToN(1);
        }
    }
}

