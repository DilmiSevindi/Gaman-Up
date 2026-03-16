package lk.dilmi.gamanup.activity;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityHumanVerificationBinding;

public class HumanVerificationActivity extends AppCompatActivity implements SensorEventListener{

    private ActivityHumanVerificationBinding binding;

    private SensorManager sensorManager;

    private Sensor light;

    private static final float THRESHOLD = 5.0f; // Define your lux threshold

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHumanVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_waterfall);
        binding.main.setLayoutAnimation(controller);
        binding.main.scheduleLayoutAnimation();

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

    }

    @Override
    protected void onResume() {
        super.onResume();
        if(light != null){
            sensorManager.registerListener(this, light, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }


    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float lux = event.values[0];

            if (lux < THRESHOLD) {

                Toast.makeText(this, "Sensor is covered", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(HumanVerificationActivity.this,PassengerHomeActivity.class);
                startActivity(intent);

                overridePendingTransition(R.anim.animationnewscreen,R.anim.animeoldscreen );

                finish();

            }
        }
    }
}