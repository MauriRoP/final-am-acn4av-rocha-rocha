package com.example.techquote;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;

public class SolicitudServiceActivity extends AppCompatActivity {

    private String horarioSeleccionado = "09:00 hs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_solicitud);

        TextView txtServicioNombre = findViewById(R.id.txtServicioNombre);
        TextView txtServicioPrecio = findViewById(R.id.txtServicioPrecio);
        EditText etNombre = findViewById(R.id.etNombreCliente);
        EditText etDireccion = findViewById(R.id.etDireccionCliente);
        RadioGroup rgMetodoPago = findViewById(R.id.rgMetodoPago);
        EditText etSelectDate = findViewById(R.id.etSelectDate);
        EditText etNumeroTarjeta = findViewById(R.id.etNumeroTarjeta);
        EditText etVencimientoTarjeta = findViewById(R.id.etVencimientoTarjeta);
        EditText etCvvTarjeta = findViewById(R.id.etCvvTarjeta);
        View btnVolver = findViewById(R.id.btnVolver);
        TextView btnAyuda = findViewById(R.id.btnAyuda);
        Button btnContinuar = findViewById(R.id.btnContinuarResumen);

        LinearLayout btnHorario1 = findViewById(R.id.btnHorario1);
        LinearLayout btnHorario2 = findViewById(R.id.btnHorario2);
        LinearLayout btnHorario3 = findViewById(R.id.btnHorario3);

        LinearLayout layoutTransferencia = findViewById(R.id.layoutTransferencia);
        LinearLayout layoutTarjeta = findViewById(R.id.layoutTarjeta);

        // Lógica de visibilidad
        rgMetodoPago.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbTransferencia) {
                layoutTransferencia.setVisibility(View.VISIBLE);
                layoutTarjeta.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbTarjeta) {
                layoutTransferencia.setVisibility(View.GONE);
                layoutTarjeta.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.rbEfectivo) {
                layoutTransferencia.setVisibility(View.GONE);
                layoutTarjeta.setVisibility(View.GONE);
            }
        });

        Intent intentRecibido = getIntent();
        final String servicio = intentRecibido.getStringExtra("EXTRA_SERVICIO_TITULO");
        final int precio = intentRecibido.getIntExtra("EXTRA_SERVICIO_PRECIO", 0);

        if (servicio != null) {
            txtServicioNombre.setText(getString(R.string.txt_servicio_seleccionado, servicio));
            txtServicioPrecio.setText(getString(R.string.txt_precio_base, precio));
        }

        // Calendario
        etSelectDate.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    SolicitudServiceActivity.this,
                    (view, anio, mes, dia) -> {
                        String fechaElegida = dia + "/" + (mes + 1) + "/" + anio;
                        etSelectDate.setText(fechaElegida);
                    },
                    year, month, day);

            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();
        });

        // Selección dinámica de horarios
        View.OnClickListener selectorHorario = v -> {
            btnHorario1.setBackgroundResource(android.R.drawable.editbox_background_normal);
            btnHorario2.setBackgroundResource(android.R.drawable.editbox_background_normal);
            btnHorario3.setBackgroundResource(android.R.drawable.editbox_background_normal);

            v.setBackgroundColor(Color.parseColor("#DBEAFE"));

            if (v.getId() == R.id.btnHorario1) horarioSeleccionado = "09:00 hs";
            else if (v.getId() == R.id.btnHorario2) horarioSeleccionado = "10:30 hs";
            else if (v.getId() == R.id.btnHorario3) horarioSeleccionado = "11:30 hs";
        };

        btnHorario1.setOnClickListener(selectorHorario);
        btnHorario2.setOnClickListener(selectorHorario);
        btnHorario3.setOnClickListener(selectorHorario);

        if (btnVolver != null) {
            btnVolver.setOnClickListener(v -> finish());
        }

        if (btnAyuda != null) {
            btnAyuda.setOnClickListener(v ->
                    new AlertDialog.Builder(SolicitudServiceActivity.this)
                            .setTitle("Centro de Ayuda - TechQuote")
                            .setMessage("Si tenés dudas con tu solicitud o el retiro del equipo, comunicate con nosotros:\n\n" +
                                    "• Correo: soporte@techquote.com.ar\n" +
                                    "• Horario: Lunes a Viernes de 9:00 a 18:00 hs\n" +
                                    "• Cobertura: CABA y GBA")
                            .setPositiveButton("Entendido", null)
                            .show()
            );
        }

        btnContinuar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();
            String fechaSeleccionada = etSelectDate.getText().toString().trim();

            if (nombre.isEmpty() || direccion.isEmpty() || fechaSeleccionada.isEmpty()) {
                Toast.makeText(this, "Completá nombre, dirección y fecha", Toast.LENGTH_SHORT).show();
                return;
            }

            // RadioButton
            String metodoPago = "Efectivo";
            int selectedId = rgMetodoPago.getCheckedRadioButtonId();
            if (selectedId != -1) {
                RadioButton rbSeleccionado = findViewById(selectedId);
                metodoPago = rbSeleccionado.getText().toString();
            }

            if (selectedId == R.id.rbTarjeta) {
                String numTarjeta = etNumeroTarjeta.getText().toString().trim();
                String vencimiento = etVencimientoTarjeta.getText().toString().trim();
                String cvv = etCvvTarjeta.getText().toString().trim();

                if (numTarjeta.length() < 16) {
                    Toast.makeText(this, "Ingresá los 16 dígitos de la tarjeta", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!vencimiento.matches("^(0[1-9]|1[0-2])/[0-9]{2}$")) {
                    Toast.makeText(this, "Usá formato de vencimiento MM/AA (ej: 08/28)", Toast.LENGTH_SHORT).show();
                    return;
                }

                String[] partes = vencimiento.split("/");
                int mesIngresado = Integer.parseInt(partes[0]);
                int anioIngresado = 2000 + Integer.parseInt(partes[1]);

                Calendar hoy = Calendar.getInstance();
                int anioActual = hoy.get(Calendar.YEAR);
                int mesActual = hoy.get(Calendar.MONTH) + 1;

                if (anioIngresado < anioActual || (anioIngresado == anioActual && mesIngresado < mesActual)) {
                    Toast.makeText(this, "La tarjeta está vencida", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (cvv.length() < 3) {
                    Toast.makeText(this, "Ingresá un CVV válido (3 o 4 dígitos)", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Deshabilitamos el botón mientras consulta Firestore para evitar doble clic
            btnContinuar.setEnabled(false);
            String metodoPagoFinal = metodoPago;

            // Consultamos en Firestore si ya existe un turno para esa fecha y hora
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("Solicitudes")
                    .whereEqualTo("fecha", fechaSeleccionada)
                    .whereEqualTo("hora", horarioSeleccionado)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        btnContinuar.setEnabled(true);
                        if (!queryDocumentSnapshots.isEmpty()) {
                            // Ya hay un turno reservado en esa fecha y hora
                            Toast.makeText(this,
                                    "El turno del " + fechaSeleccionada + " a las " + horarioSeleccionado + " ya está reservado. Elegí otro horario.",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            // Turno libre: avanzamos al resumen
                            Intent intentResumen = new Intent(SolicitudServiceActivity.this, ResumenOrderActivity.class);
                            intentResumen.putExtra("RESUMEN_TITULO", servicio);
                            intentResumen.putExtra("RESUMEN_PRECIO", precio);
                            intentResumen.putExtra("RESUMEN_NOMBRE", nombre);
                            intentResumen.putExtra("RESUMEN_DIRECCION", direccion);
                            intentResumen.putExtra("RESUMEN_FECHA", fechaSeleccionada);
                            intentResumen.putExtra("RESUMEN_HORA", horarioSeleccionado);
                            intentResumen.putExtra("RESUMEN_PAGO", metodoPagoFinal);
                            startActivity(intentResumen);
                        }
                    })
                    .addOnFailureListener(e -> {
                        btnContinuar.setEnabled(true);
                        Toast.makeText(this, "Error al verificar disponibilidad: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}