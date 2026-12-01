package org.firstinspires.ftc.teamcode.autonomous;

import android.annotation.SuppressLint;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.autonomous.StateMachine.State;
import org.firstinspires.ftc.teamcode.autonomous.StateMachine.StateMachine;
import org.firstinspires.ftc.teamcode.hardware.Hardware;
import org.firstinspires.ftc.teamcode.testing.BaseAbstractState;

import java.util.ArrayList;

@Autonomous(name = "StateMachineAuto")
public class StateMachineAuto extends OpMode {
    //TODO find where located
    private final static Pose2D GARDEN_POSE = new Pose2D(DistanceUnit.INCH,61.16,-62.10, AngleUnit.DEGREES,-90);
    private final static Pose2D NEAR_SHOOTING_POSE = new Pose2D(DistanceUnit.INCH,60.55,-12.93, AngleUnit.DEGREES,-90);
    private final static Pose2D NEAR_FLOWER_POSE = new Pose2D(DistanceUnit.INCH,22.99,-58.46, AngleUnit.DEGREES,-90);
    private final static Pose2D PARKING_POSE = new Pose2D(DistanceUnit.INCH,-22.12,-60.84, AngleUnit.DEGREES,-90);
    private final static boolean INTAKE_ON = true;
    private final static boolean INTAKE_OFF = false;
    public Hardware robot = new Hardware();
    StateMachine stateMachine;

    @Override
    public void init() {
        robot.init(hardwareMap, telemetry);
        MoveToState moveToGarden = new MoveToState(robot,gamepad1,telemetry,GARDEN_POSE,"GardenPose", INTAKE_ON);
        ShootBallsState shootBalls = new ShootBallsState(robot,gamepad1,telemetry);
        MoveToState moveToShootingLocation = new MoveToState(robot,gamepad1,telemetry,NEAR_SHOOTING_POSE, "Shooting location ", INTAKE_OFF);
        MoveToState moveToNearFlower = new MoveToState(robot,gamepad1,telemetry,NEAR_FLOWER_POSE, "Near flower", INTAKE_ON);
        MoveToState moveToParkingZone = new MoveToState(robot,gamepad1,telemetry,PARKING_POSE, "Parking zone ", INTAKE_OFF);
        MoveToState moveToSecondShootingLocation = new MoveToState(robot, gamepad1, telemetry, NEAR_SHOOTING_POSE, "Second Shooting location", INTAKE_OFF);

        ArrayList<State> listOfStates = new ArrayList<State>();
        listOfStates.add(shootBalls);
        listOfStates.add(moveToGarden);
        listOfStates.add(moveToShootingLocation);
        listOfStates.add(shootBalls);
        listOfStates.add(moveToNearFlower);
        listOfStates.add(moveToSecondShootingLocation);
        listOfStates.add(shootBalls);
        listOfStates.add(moveToParkingZone);
        stateMachine = new StateMachine(listOfStates);
    }
    @Override
    public void start() {
        stateMachine.start();
    }

    @Override
    public void loop() {
        telemetry.addData("Current State", stateMachine.getState());
        robot.pinpoint.update();
        robot.turret.update(robot.pinpoint.getPosition());
        stateMachine.update();
    }
}
class MoveToState extends BaseAbstractState {
    String label;
    Pose2D pose;

    public MoveToState(Hardware robot,Gamepad gamepad1, Telemetry telemetry, Pose2D pose, String label, boolean intakeOn) {
        super(robot, gamepad1, telemetry);
        this.label = label;
        this.pose = pose;
    }

    @NonNull
    @Override
    public String toString() {
        return "MoveTo " + label;
    }

    //TODO change parameters so the function sets done to true when it is finished moving
    //TODO change update to return void

    @Override
    public boolean update() {
        if (gamepad1.bWasPressed()) {
            telemetry.addLine("B button was pressed.");
            done = true;
        } else {
            Pose2D currentPose = this.robot.pinpoint.getPosition();
            robot.moveTowardsRelField(this.pose, currentPose);
            telemetry.addLine("Press B when done moving.");

        }
            return false;
    }

    @Override
    public void enter() {

    }

    @Override
    public boolean isEnded() {
        return done;
    }
}

// TODO: advance to next state when Y button pressed
class ShootBallsState extends BaseAbstractState {
    ElapsedTime timer = new ElapsedTime(0);

    public ShootBallsState(Hardware robot, Gamepad gamepad1, Telemetry telemetry) {
        super(robot, gamepad1, telemetry);
    }

    @NonNull
    @Override
    public String toString() {
        return "ShootBalls";
    }

    @SuppressLint("DefaultLocal")
    @Override
    public boolean update() {
        if (timer.seconds() > 5) {
            telemetry.addLine("Shoot balls.");
            done = true;
        } else {
            double countdown = 5 - timer.seconds();
            telemetry.addLine(String.format("Balls will be done shooting in %f seconds.", countdown));

        }
        return false;
    }    @Override
    public void enter() {

    }

    @Override
    public boolean isEnded() {
        return done;
    }
}