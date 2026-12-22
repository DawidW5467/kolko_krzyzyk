package ru.example.kolko_i_krzyzyk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button pvpBtn;
    Button pVEbtn;


    protected void showToast(String text){
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

        pvpBtn = findViewById(R.id.btnPvP);
        pVEbtn = findViewById(R.id.btnPvE);




        pvpBtn.setOnClickListener(v -> {
            showToast("Wybrales PVP");
            Intent intent = new Intent(getApplicationContext(),PVPActivity.class);
            startActivity(intent);
        });

        pVEbtn.setOnClickListener(v -> {
            showToast("Wybrales gre z komputerem");
            Intent intent = new Intent(getApplicationContext(), PVEActivity.class);
            startActivity(intent);
        });



    }
}