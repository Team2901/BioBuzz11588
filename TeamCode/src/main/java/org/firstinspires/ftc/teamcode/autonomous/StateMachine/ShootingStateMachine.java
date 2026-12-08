package org.firstinspires.ftc.teamcode.autonomous.StateMachine;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.hardware.Hardware;

import java.util.ArrayList;

@Configurable
public class ShootingStateMachine {

    ArrayList<State> order;
    Telemetry telemetry;
    int orderIndex;
    public ShootingStateMachine(ArrayList<State> _order, Telemetry _telemetry) {
        telemetry = _telemetry;
        order = _order;
        cancel();
    }
    public boolean isRunning(){
        return isInBounds(orderIndex);
    }
    public State getState() {
        if(isInBounds(orderIndex)){
            return order.get(orderIndex);
        }
        return null;
    }
    public int getOrderIndex(){
        return orderIndex;
    }
    public void cancel(){
        orderIndex = -1;
    }
    public void start(){
        orderIndex = 0;
        order.get(orderIndex).enter();
    }
    public boolean isInBounds(int num){
        return num>-1 && num<order.size();
    }
    public void update() {
        if(orderIndex < 0){
            return;
        }
        State nextState = null;
        if(order.get(orderIndex).isEnded()){
            order.get(orderIndex).leaving();
            if(isInBounds(orderIndex+1)){
                orderIndex++;
                nextState = order.get(orderIndex);
            }else{ // This is so that if not entering END state; state will be null
                orderIndex = -1;
            }
        }
        if (nextState != null) {
            order.get(orderIndex).enter();
        }
        if(isInBounds(orderIndex)){
            order.get(orderIndex).update();
        }

    }
    public static class SpinUp extends State {
        Hardware robot;
        public SpinUp(Hardware robot){
            this.robot = robot;
        }
        @Override
        public void enter() {
            robot.launcher.setVelocity(Hardware.defaultVelocity);
        }

        @Override
        public boolean isEnded() {
            return (Math.abs(robot.launcher.getVelocity()- Hardware.defaultVelocity)<=10);
        }
    }
}
