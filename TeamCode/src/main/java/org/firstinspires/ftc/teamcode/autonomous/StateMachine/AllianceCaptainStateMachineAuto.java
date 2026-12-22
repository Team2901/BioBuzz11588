package org.firstinspires.ftc.teamcode.autonomous.StateMachine;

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
import org.firstinspires.ftc.teamcode.hardware.Hardware;

import java.util.ArrayList;

@Autonomous(name = "AllianceCaptainStateMachineAuto")
public class AllianceCaptainStateMachineAuto extends OpMode {
    //TODO find where located

    private final static Pose2D START_POSE = new Pose2D(DistanceUnit.INCH, 63.0, -12.0, AngleUnit.DEGREES,-180);
    private final static Pose2D GARDEN_POSE = new Pose2D(DistanceUnit.INCH,61.16,-62.10, AngleUnit.DEGREES,-90);
    private final static Pose2D NEAR_SHOOTING_POSE = new Pose2D(DistanceUnit.INCH, 47.71, -26.22, AngleUnit.DEGREES, -90);
    private final static Pose2D NEAR_FLOWER_POSE = new Pose2D(DistanceUnit.INCH,24.02,-57.11, AngleUnit.DEGREES,-90);
    private final static Pose2D PARKING_POSE = new Pose2D(DistanceUnit.INCH,-22.12,-60.84, AngleUnit.DEGREES,-90);
    private final static boolean INTAKE_ON = true;
    private final static boolean INTAKE_OFF = false;
    private boolean automaticallyAdvance = false;


    public Hardware robot = new Hardware();
    boolean isDebugging = false;
    StateMachine stateMachine;

    @Override
    public void init_loop() {
        super.init_loop();
        telemetry.addData("isDebugging", isDebugging);
        telemetry.addLine("Press Y to debug.");
        telemetry.addLine("Press A to skip debug.");
        if (gamepad1.yWasPressed()) {
            isDebugging = true;
        }
        if (gamepad1.aWasPressed()) {
            isDebugging = false;
        }
    }

    @Override
    public void init() {
        robot.init(hardwareMap, telemetry);
        robot.pinpoint.setPosition(START_POSE);
        MoveToState moveToGarden = new MoveToState(robot,gamepad1,telemetry,GARDEN_POSE,"GardenPose", INTAKE_ON);
        ShootBallsState shootBalls = new ShootBallsState(robot,gamepad1,telemetry);
        MoveToState moveToNearShootingPose = new MoveToState(robot,gamepad1,telemetry,NEAR_SHOOTING_POSE, "Avoid contact near flower", INTAKE_ON);
        MoveToState moveToNearFlower = new MoveToState(robot,gamepad1,telemetry,NEAR_FLOWER_POSE, "Near flower", INTAKE_ON);
        MoveToState moveToParkingZone = new MoveToState(robot,gamepad1,telemetry,PARKING_POSE, "Parking zone ", INTAKE_OFF);

        ArrayList<State> listOfStates = new ArrayList<State>();
        listOfStates.add(shootBalls);
        listOfStates.add(moveToGarden);
        listOfStates.add(moveToNearShootingPose);
        listOfStates.add(shootBalls);
        listOfStates.add(moveToNearFlower);
        listOfStates.add(moveToNearShootingPose);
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
        if (gamepad1.xWasPressed()) {
            automaticallyAdvance = true;
        }
        boolean canContinue = gamepad1.bWasPressed() || automaticallyAdvance || !isDebugging;
        if (isDebugging) {
            telemetry.addLine("Select X to automatically advance between states, or press B to advance state by state. ");
            telemetry.addData("Automatically Advance", automaticallyAdvance);
        }
        stateMachine.update(canContinue);
        robot.genValues();
    }
}
class MoveToState extends BaseAbstractState {
    String label;
    Pose2D pose;
    private boolean intakeOn;
    ElapsedTime timer = new ElapsedTime(0);

    public MoveToState(Hardware robot,Gamepad gamepad1, Telemetry telemetry, Pose2D pose, String label, boolean intakeOn) {
        super(robot, gamepad1, telemetry);
        this.label = label;
        this.pose = pose;
        this.intakeOn = intakeOn;



    }

    @NonNull
    @Override
    public String toString() {
        return "MoveTo " + label;
    }

    @Override
    public void update() {
        if (timer.seconds() > 5) {
            done = true;
            telemetry.addLine("Too much time on state continuing to next.");
        }
        else {
            Pose2D currentPose = this.robot.pinpoint.getPosition();
            robot.moveTowardsRelField(this.pose, currentPose);
        }
    }

    @Override
    public void enter() {
        if (intakeOn) {
            robot.intake.setPower(1);
        }
        timer.reset();
    }

    @Override
    public boolean isEnded() {
        if (intakeOn && ! robot.isDriveBusy()) {
            robot.intake.setPower(0);
        }
        return !robot.isDriveBusy();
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
    public void update() {
        if (timer.seconds() > 5) {
            telemetry.addLine("Shoot balls.");
            done = true;
        } else {
            double countdown = 5 - timer.seconds();
            telemetry.addLine(String.format("Balls will be done shooting in %f seconds.", countdown));

        }
    }    @Override
    public void enter() {
        done = false;
        robot.launcher.setPower(1);
        robot.transfer.goToEnd();
        timer.reset();
    }

    @Override
    public boolean isEnded() {
        if (! robot.transfer.isMoving()) {
            robot.transfer.goToStart();
        }
        if (done) {
            robot.launcher.setPower(0);
        }
        return done;
    }

}