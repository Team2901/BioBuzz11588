package org.firstinspires.ftc.teamcode.hardware;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;

public class Transfer {
    // Adding transfer class because manual set positioning sucks
    // What we want it to do:
    public DcMotorEx transferMotor;
    public Telemetry telemetry;
    public final TransferPosition START = new TransferPosition("START", 0);
    public final TransferPosition MAX = new TransferPosition("START", 1050);
    ArrayList<TransferPosition> positions;
    int positionIndex;
    public Transfer(HardwareMap _hardwareMap, Telemetry _telemetry, ArrayList<TransferPosition> _positions){
        telemetry = _telemetry;
        positions = _positions;
        positions.add(0,START);
        positions.add(positions.size()-1,MAX);
        positionIndex = 0;
        try {
            transferMotor = _hardwareMap.get(DcMotorEx.class, "transfer");
        } catch (IllegalArgumentException e) {
            transferMotor = new MockDcMotor();
            telemetry.addLine("Can't find transfer: making a mock");
        }
    }
    public Transfer(HardwareMap _hardwareMap, Telemetry _telemetry){
        telemetry = _telemetry;
        positions = new ArrayList<>();
        positions.add(START);
        positions.add(MAX);
        positionIndex = 0;
        try {
            transferMotor = _hardwareMap.get(DcMotorEx.class, "transfer");
        } catch (IllegalArgumentException e) {
            transferMotor = new MockDcMotor();
            telemetry.addLine("Can't find transfer: making a mock");
        }
    }
    public String getPosition(){
        for(int i = 0; i<positions.size(); i++){
            if(i == positionIndex){
                return positions.get(i).toString();
            }
        }
        return "positionIndex out of bounds";
    }
    public int getMotorPosition(){
        return transferMotor.getCurrentPosition();
    }
    public boolean checkInBounds(int i){
        return i >= 0 && i < positions.size();
    }
    public void MoveToNext(){
        if(checkInBounds(positionIndex+1)){
            telemetry.addLine("positionIndex+1 out of bounds");
            return;
        }
        positionIndex += 1;
        moveTransfer(positions.get(positionIndex).getValue());
    }
    public void goToStart(){
        moveTransfer(positions.get(0).getValue());
    }
    public void goToEnd(){
        moveTransfer(positions.get(positions.size()-1).getValue());
    }
    public void MoveToPrevious(){
        if(checkInBounds(positionIndex-1)){
            telemetry.addLine("positionIndex-1 out of bounds");
            return;
        }
        positionIndex -= 1;
        moveTransfer(positions.get(positionIndex).getValue());
    }
    public void MoveToN(int n){
        if(checkInBounds(n-1)){
            telemetry.addLine("n out of bounds");
            return;
        }
        positionIndex = n-1;
        moveTransfer(positions.get(positionIndex).getValue());
    }
    public void moveTransfer(int target){
        transferMotor.setTargetPosition(target);
        transferMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        transferMotor.setPower(1);
    }
}
class TransferPosition{
    private final String name;
    private final int value;
    TransferPosition(String _name, int _value){
        name = _name;
        value = _value;
    }
    public String getName(){
        return name;
    }
    public int getValue(){
        return value;
    }
    @NonNull
    public String toString(){
        if(getName() == null){
            return "Null: "+getValue();
        }
        return getName()+": "+getValue();
    }
}
