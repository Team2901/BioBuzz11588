package org.firstinspires.ftc.teamcode.hardware;

import androidx.annotation.NonNull;

public class TransferPosition {
    private final String name;
    private final int value;
    public TransferPosition(String _name, int _value){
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
