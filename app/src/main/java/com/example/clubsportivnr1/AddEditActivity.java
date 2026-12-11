
package com.example.clubsportivnr1;

// Importăm clasele necesare pentru funcționarea formularului
import android.os.Bundle;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Activitatea pentru adăugarea și modificarea membrilor
public class AddEditActivity extends AppCompatActivity {

    // Declarăm câmpurile formularului
    private EditText etName, etSurname, etPhone;

    // Declarăm controalele pentru selectarea opțiunilor
    private RadioGroup rgGender;
    private Spinner spTraining, spSubscription;
    private CheckBox cbWeightLoss;

    // Declarăm butoanele formularului
    private Button btnSaveMember, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Asociem activitatea cu interfața XML
        setContentView(R.layout.activity_add_edit);

        // Identificăm câmpurile de introducere a datelor
        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);
        etPhone = findViewById(R.id.etPhone);

        // Identificăm controalele pentru selectarea opțiunilor
        rgGender = findViewById(R.id.rgGender);
        spTraining = findViewById(R.id.spTraining);
        spSubscription = findViewById(R.id.spSubscription);
        cbWeightLoss = findViewById(R.id.cbWeightLoss);

        // Identificăm butoanele
        btnSaveMember = findViewById(R.id.btnSaveMember);
        btnCancel = findViewById(R.id.btnCancel);

        // Definim tipurile disponibile de antrenament
        String[] trainingTypes = {
                "Fitness",
                "Cardio",
                "Bodybuilding",
                "Aerobic",
                "Pilates"
        };

        // Definim tipurile disponibile de abonament
        String[] subscriptionTypes = {
                "Basic - 1 lună - 300 lei",
                "Standard - 3 luni - 800 lei",
                "Premium - 6 luni - 1400 lei"
        };

        // Creăm adaptorul pentru lista de antrenamente
        ArrayAdapter<String> trainingAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                trainingTypes
        );

        // Stabilim aspectul listei derulante
        trainingAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        // Asociem adaptorul cu Spinner-ul de antrenamente
        spTraining.setAdapter(trainingAdapter);

        // Creăm adaptorul pentru lista de abonamente
        ArrayAdapter<String> subscriptionAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subscriptionTypes
        );

        // Stabilim aspectul listei derulante
        subscriptionAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        // Asociem adaptorul cu Spinner-ul de abonamente
        spSubscription.setAdapter(subscriptionAdapter);

        // Configurăm butonul de salvare
        btnSaveMember.setOnClickListener(v -> saveMember());

        // Configurăm butonul de anulare
        btnCancel.setOnClickListener(v -> finish());
    }

    // Metodă pentru verificarea și transmiterea datelor membrului
    private void saveMember() {

        // Citim datele introduse în câmpurile formularului
        String name = etName.getText().toString().trim();
        String surname = etSurname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Verificăm dacă numele, prenumele și telefonul sunt completate
        if (name.isEmpty() || surname.isEmpty() || phone.isEmpty()) {
            Toast.makeText(
                    this,
                    "Completați toate câmpurile obligatorii!",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Verificăm dacă a fost selectat genul
        int selectedGenderId = rgGender.getCheckedRadioButtonId();

        if (selectedGenderId == -1) {
            Toast.makeText(
                    this,
                    "Selectați genul membrului!",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Obținem valoarea selectată pentru gen
        android.widget.RadioButton selectedGender =
                findViewById(selectedGenderId);

        String gender = selectedGender.getText().toString();

        // Obținem tipul de antrenament și abonamentul selectat
        String training = spTraining.getSelectedItem().toString();
        String subscription = spSubscription.getSelectedItem().toString();

        // Verificăm dacă membrul are ca obiectiv scăderea în greutate
        boolean weightLoss = cbWeightLoss.isChecked();

        // Creăm un Intent pentru transmiterea datelor către MainActivity
        Intent resultIntent = new Intent();

        resultIntent.putExtra("name", name);
        resultIntent.putExtra("surname", surname);
        resultIntent.putExtra("phone", phone);
        resultIntent.putExtra("gender", gender);
        resultIntent.putExtra("training", training);
        resultIntent.putExtra("subscription", subscription);
        resultIntent.putExtra("weightLoss", weightLoss);

        // Transmitem rezultatul către activitatea anterioară
        setResult(RESULT_OK, resultIntent);

        // Închidem formularul
        finish();
    }
}
