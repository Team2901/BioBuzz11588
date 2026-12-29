package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.hardware.mocks.MockDcMotor;

import java.util.ArrayList;

public class Transfer {
    public DcMotorEx transferMotor;
    public Telemetry telemetry;
    public final TransferPosition START = new TransferPosition("START", 0);
    public final TransferPosition END = new TransferPosition("END", 1050);
    ArrayList<TransferPosition> positions;
    int positionIndex;
    public Transfer(HardwareMap _hardwareMap, Telemetry _telemetry, ArrayList<TransferPosition> _positions){
        telemetry = _telemetry;
        positions = _positions;
        positions.add(0,START);
        positions.add(END);
        positionIndex = 0;
        try {
            transferMotor = _hardwareMap.get(DcMotorEx.class, "transfer");
        } catch (IllegalArgumentException e) {
            transferMotor = new MockDcMotor();
            telemetry.addLine("Can't find transfer: making a mock");
        }
    }
    public Transfer(HardwareMap _hardwareMap, Telemetry _telemetry){
        this(_hardwareMap, _telemetry, new ArrayList<>());
    }
    // For Testing Purposes: The Programming board has a motor which is named motor when testing on
    // actual robot use other constructor
    public Transfer(HardwareMap _hardwareMap, Telemetry _telemetry, ArrayList<TransferPosition> _positions, int n){
        telemetry = _telemetry;
        positions = _positions;
        positions.add(0,START);
        positions.add(END);
        positionIndex = 0;
        try {
            transferMotor = _hardwareMap.get(DcMotorEx.class, "motor");
        } catch (IllegalArgumentException e) {
            transferMotor = new MockDcMotor();
            telemetry.addLine("Can't find transfer: making a mock");
        }
    }
    public String getPosition(){
        return positions.get(positionIndex).toString();
    }
    public int getMotorPosition(){
        return transferMotor.getCurrentPosition();
    }

    /**
     * Checks if the incoming value of i represents an entry in the positions list.
     * @param i The index to check.
     * @return Returns whether the index i exists within the positions list.
     */
    public boolean checkInBounds(int i){
        return i >= 0 && i < positions.size();
    }

    /**
     * Moves transfer motor to next position in the positions list.
     */
    public void moveToNext(){
        moveToN(positionIndex+1);
    }
    public void goToStart(){
        moveToN(0);
    }
    public void goToEnd(){
        moveToN(positions.size()-1);
    }
    public void moveToPrevious(){
        moveToN(positionIndex-1);
    }

    /**
     * Checks if n is in bounds and if so moves the transfer to the n index in positions list.
     * @param n The target index in the positions list.
     *
     */
    public void moveToN(int n){
        if(!checkInBounds(n)){
            return;
        }
        positionIndex = n;
        moveTransfer(positions.get(positionIndex).getValue());
    }

    /**
     * Sets the robot in motion to the target position in run to position mode at max motor power.
     * @param target Target encoder tick value.
     */
    public void moveTransfer(int target){
        transferMotor.setTargetPosition(target);
        transferMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        transferMotor.setPower(1);
    }

    /**
     *
     * @return Whether the robot is in the process of moving to the target position.
     */
    public boolean isMoving(){
        return transferMotor.isBusy();
    }
}