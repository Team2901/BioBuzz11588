package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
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
    public boolean checkInBounds(int i){
        return i >= 0 && i < positions.size();
    }
    public void moveToNext(){
        MoveToN(positionIndex+1);
    }
    public void goToStart(){
        MoveToN(0);
    }
    public void goToEnd(){
        MoveToN(positions.size()-1);
    }
    public void MoveToPrevious(){
        MoveToN(positionIndex-1);
    }
    public void MoveToN(int n){
        if(!checkInBounds(n)){
            return;
        }
        positionIndex = n;
        moveTransfer(positions.get(positionIndex).getValue());
    }
    public void moveTransfer(int target){
        transferMotor.setTargetPosition(target);
        transferMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        transferMotor.setPower(1);
    }
}