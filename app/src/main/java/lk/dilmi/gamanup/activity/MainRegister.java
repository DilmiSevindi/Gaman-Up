package lk.dilmi.gamanup.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityMainRegisterBinding;

public class
MainRegister extends AppCompatActivity {


    private ActivityMainRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnPassenger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainRegister.this, PassengerRegisterActivity.class);
                startActivity(intent);

                //screen transition animation
                overridePendingTransition(R.anim.animationnewscreen,R.anim.animeoldscreen );
            }
        });

        binding.btnBusOwner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainRegister.this,OwnerRegisterActivity.class);
                startActivity(intent);
                finish();

                //screen transition animation
                overridePendingTransition(R.anim.animationnewscreen,R.anim.animeoldscreen );
            }
        });

    }
}