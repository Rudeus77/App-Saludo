package com.example.saludo;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // ── Declaración de widgets ──
    private EditText editNombre;
    private EditText editApellido;
    private EditText editDui;
    private EditText editCorreo;
    private Spinner  spinnerEdad;
    private Button   botonEnviar;

    // Guarda la edad que eligió el usuario en el Spinner
    private String edadSeleccionada = "";

    // Variable para controlar el TextWatcher del DUI
    // Evita que el watcher entre en un bucle infinito
    private boolean estaEditandoDui = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ── Conectar variables con el XML ──
        editNombre   = findViewById(R.id.editNombre);
        editApellido = findViewById(R.id.editApellido);
        editDui      = findViewById(R.id.editDui);
        editCorreo   = findViewById(R.id.editCorreo);
        spinnerEdad  = findViewById(R.id.spinnerEdad);
        botonEnviar  = findViewById(R.id.botonEnviar);

        // ── Configurar el Spinner de Edad ──────────────────────
        // ArrayAdapter conecta el array de strings con el Spinner
        // android.R.layout.simple_spinner_item → diseño de cada opción
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.edades,
                android.R.layout.simple_spinner_item
        );
        // Define cómo se ve la lista desplegada
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        // Asignar el adapter al Spinner
        spinnerEdad.setAdapter(adapter);

        // Escuchar cuando el usuario elige una opción del Spinner
        spinnerEdad.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent,
                                               View view, int position, long id) {
                        if (position == 0) {
                            // Posición 0 = "-- Selecciona tu edad --"
                            // No es una edad válida, limpiamos la variable
                            edadSeleccionada = "";
                        } else {
                            // Guardamos el texto de la opción elegida
                            edadSeleccionada = parent.getItemAtPosition(position)
                                    .toString();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        edadSeleccionada = "";
                    }
                }
        );

        // ── TextWatcher para el DUI ────────────────────────────
        // TextWatcher escucha cada cambio en el EditText del DUI.
        // Cuando el usuario escribe 8 dígitos, insertamos el guión
        // automáticamente para que quede: 12345678-9
        editDui.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s,
                                          int start, int count, int after) {
                // No necesitamos hacer nada antes del cambio
            }

            @Override
            public void onTextChanged(CharSequence s,
                                      int start, int before, int count) {
                // No necesitamos hacer nada durante el cambio
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Si ya estamos editando (para evitar bucle infinito)
                // salimos inmediatamente
                if (estaEditandoDui) return;

                // Activamos la bandera: estamos modificando el campo
                estaEditandoDui = true;

                // Obtenemos el texto actual sin el guión
                String texto = s.toString().replace("-", "");

                // Si hay exactamente 8 dígitos, insertamos el guión
                // Resultado: "12345678" → "12345678-"
                if (texto.length() == 8) {
                    editDui.setText(texto + "-");
                    // Movemos el cursor al final del texto
                    editDui.setSelection(editDui.getText().length());
                }

                // Desactivamos la bandera: ya terminamos de editar
                estaEditandoDui = false;
            }
        });

        // ── Botón ENVIAR ──────────────────────────────────────
        botonEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Leer los campos
                String nombre   = editNombre.getText().toString().trim();
                String apellido = editApellido.getText().toString().trim();
                String dui      = editDui.getText().toString().trim();
                String correo   = editCorreo.getText().toString().trim();

                // ── Validaciones una por una ──
                if (nombre.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            getString(R.string.error_nombre),
                            Toast.LENGTH_SHORT).show();
                    editNombre.requestFocus();
                    return;
                }

                if (apellido.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            getString(R.string.error_apellido),
                            Toast.LENGTH_SHORT).show();
                    editApellido.requestFocus();
                    return;
                }

                // Validar DUI: debe tener exactamente 10 caracteres
                // con el formato 00000000-0 (8 dígitos + guión + 1 dígito)
                if (dui.isEmpty() || dui.length() < 10) {
                    Toast.makeText(MainActivity.this,
                            getString(R.string.error_dui),
                            Toast.LENGTH_SHORT).show();
                    editDui.requestFocus();
                    return;
                }

                if (correo.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            getString(R.string.error_correo),
                            Toast.LENGTH_SHORT).show();
                    editCorreo.requestFocus();
                    return;
                }

                if (edadSeleccionada.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            getString(R.string.error_edad),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // ── Todos los campos válidos ──
                // Guardamos los datos en variables finales para usarlos
                // dentro del AlertDialog (deben ser final o effectively final)
                final String nombreFinal   = nombre;
                final String apellidoFinal = apellido;
                final String duiFinal      = dui;
                final String correoFinal   = correo;
                final String edadFinal     = edadSeleccionada;

                // ── Mostrar AlertDialog de confirmación ──────────
                // AlertDialog.Builder construye el cuadro de diálogo
                AlertDialog.Builder builder =
                        new AlertDialog.Builder(MainActivity.this);

                // Título del diálogo
                builder.setTitle(getString(R.string.alerta_titulo));

                // Mensaje del diálogo
                builder.setMessage(getString(R.string.alerta_mensaje));

                // Botón positivo: al presionar, navega a la segunda pantalla
                builder.setPositiveButton(
                        getString(R.string.alerta_boton),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Crear el Intent para ir a BienvenidaActivity
                                Intent intent = new Intent(
                                        MainActivity.this,
                                        BienvenidaActivity.class
                                );
                                // Enviar todos los datos
                                intent.putExtra("NOMBRE",   nombreFinal);
                                intent.putExtra("APELLIDO", apellidoFinal);
                                intent.putExtra("DUI",      duiFinal);
                                intent.putExtra("CORREO",   correoFinal);
                                intent.putExtra("EDAD",     edadFinal);
                                startActivity(intent);
                            }
                        }
                );

                // Evitar que se cierre tocando fuera del diálogo
                builder.setCancelable(false);

                // Construir y mostrar el diálogo
                builder.create().show();
            }
        });
    }
}