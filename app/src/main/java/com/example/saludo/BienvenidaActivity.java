package com.example.saludo;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class BienvenidaActivity extends AppCompatActivity {

    private TextView textBienvenida;
    private TextView textDui;
    private TextView textCorreo;
    private TextView textEdad;
    private Button   botonVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bienvenida);

        // Conectar variables con el XML
        textBienvenida = findViewById(R.id.textBienvenida);
        textDui        = findViewById(R.id.textDui);
        textCorreo     = findViewById(R.id.textCorreo);
        textEdad       = findViewById(R.id.textEdad);
        botonVolver    = findViewById(R.id.botonVolver);

        // ── Recibir datos del Intent ──
        String nombre   = getIntent().getStringExtra("NOMBRE");
        String apellido = getIntent().getStringExtra("APELLIDO");
        String dui      = getIntent().getStringExtra("DUI");
        String correo   = getIntent().getStringExtra("CORREO");
        String edad     = getIntent().getStringExtra("EDAD");

        // Mostrar: "Juan García, Bienvenido"
        textBienvenida.setText(nombre + " " + apellido + ", Bienvenido");

        // Mostrar los demás datos
        textDui.setText(dui);
        textCorreo.setText(correo);
        textEdad.setText(edad + " " + getString(R.string.sufijo_anos));

        // Botón volver
        botonVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}