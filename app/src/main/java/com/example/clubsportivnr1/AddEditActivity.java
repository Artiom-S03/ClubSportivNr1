
package com.example.clubsportivnr1;

import android.os.Bundle;
import android.content.Intent;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.Switch;
import android.widget.SeekBar;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

// Activitatea pentru adaugarea si modificarea membrilor
public class AddEditActivity extends AppCompatActivity {

    private boolean editMode = false;
    private int memberId = -1;

    // Campurile formularului
    private EditText etName, etSurname, etPhone;
    private EditText etWeight, etHeight;

    // Controalele pentru selectarea optiunilor
    private RadioGroup rgGender;
    private Spinner spTraining, spSubscription;
    private CheckBox cbWeightLoss;

    // Controale noi
    private Switch swMemberActive;
    private SeekBar seekFitnessGoal;
    private ProgressBar progressFitnessGoal;
    private TextView tvFitnessGoal;

    // Butoanele formularului
    private Button btnSaveMember, btnCancel;
    private Button btnEnrollmentDate, btnTrainingTime;

    // Datele membrului
    private String enrollmentDate = "";
    private String trainingTime = "09:00";

    private boolean memberActive = true;
    private int fitnessGoal = 50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_edit);

        Intent intent = getIntent();

        editMode = intent.getBooleanExtra("editMode", false);
        memberId = intent.getIntExtra("memberId", -1);

        // Identificam campurile de introducere
        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);
        etPhone = findViewById(R.id.etPhone);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);

        // Identificam controalele
        rgGender = findViewById(R.id.rgGender);
        spTraining = findViewById(R.id.spTraining);
        spSubscription = findViewById(R.id.spSubscription);
        cbWeightLoss = findViewById(R.id.cbWeightLoss);

        // Controale noi
        swMemberActive = findViewById(R.id.swMemberActive);
        seekFitnessGoal = findViewById(R.id.seekFitnessGoal);
        progressFitnessGoal = findViewById(R.id.progressFitnessGoal);
        tvFitnessGoal = findViewById(R.id.tvFitnessGoal);

        // Identificam butoanele
        btnSaveMember = findViewById(R.id.btnSaveMember);
        btnCancel = findViewById(R.id.btnCancel);
        btnEnrollmentDate = findViewById(R.id.btnEnrollmentDate);
        btnTrainingTime = findViewById(R.id.btnTrainingTime);

        // Data curenta este selectata implicit
        Calendar calendar = Calendar.getInstance();

        enrollmentDate = String.format(
                Locale.getDefault(),
                "%02d.%02d.%04d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR)
        );

        updateEnrollmentDateButton();

        btnEnrollmentDate.setOnClickListener(v -> showDatePicker());

        // Ora implicita
        btnTrainingTime.setText("Ora antrenamentului: " + trainingTime);

        btnTrainingTime.setOnClickListener(v -> showTimePicker());

        // Tipurile de antrenament
        String[] trainingTypes = {
                "Fitness",
                "Cardio",
                "Bodybuilding",
                "Aerobic",
                "Pilates"
        };

        // Tipurile de abonament
        String[] subscriptionTypes = {
                "Basic - 1 lună - 300 lei",
                "Standard - 3 luni - 800 lei",
                "Premium - 6 luni - 1400 lei"
        };

        // Adaptor pentru antrenamente
        ArrayAdapter<String> trainingAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                trainingTypes
        );

        trainingAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spTraining.setAdapter(trainingAdapter);

        // Adaptor pentru abonamente
        ArrayAdapter<String> subscriptionAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subscriptionTypes
        );

        subscriptionAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spSubscription.setAdapter(subscriptionAdapter);

        // Configuram SeekBar si ProgressBar
        seekFitnessGoal.setMax(100);
        progressFitnessGoal.setMax(100);

        seekFitnessGoal.setProgress(fitnessGoal);
        progressFitnessGoal.setProgress(fitnessGoal);

        updateFitnessGoalText();

        seekFitnessGoal.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {
                        fitnessGoal = progress;

                        progressFitnessGoal.setProgress(progress);
                        updateFitnessGoalText();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Completam formularul in modul de editare
        if (editMode) {

            etName.setText(intent.getStringExtra("name"));
            etSurname.setText(intent.getStringExtra("surname"));
            etPhone.setText(intent.getStringExtra("phone"));

            etWeight.setText(intent.getStringExtra("weight"));
            etHeight.setText(intent.getStringExtra("height"));

            String savedDate = intent.getStringExtra("enrollmentDate");

            if (savedDate != null && !savedDate.isEmpty()) {
                enrollmentDate = savedDate;
                updateEnrollmentDateButton();
            }

            // Primim ora antrenamentului
            String savedTime = intent.getStringExtra("trainingTime");

            if (savedTime != null && !savedTime.isEmpty()) {
                trainingTime = savedTime;
                btnTrainingTime.setText(
                        "Ora antrenamentului: " + trainingTime
                );
            }

            // Primim statutul membrului
            memberActive = intent.getBooleanExtra("memberActive", true);
            swMemberActive.setChecked(memberActive);

            // Primim obiectivul de fitness
            fitnessGoal = intent.getIntExtra("fitnessGoal", 50);

            if (fitnessGoal < 0 || fitnessGoal > 100) {
                fitnessGoal = 50;
            }

            seekFitnessGoal.setProgress(fitnessGoal);
            progressFitnessGoal.setProgress(fitnessGoal);
            updateFitnessGoalText();

            String gender = intent.getStringExtra("gender");

            if ("Masculin".equals(gender)) {
                rgGender.check(R.id.rbMale);
            } else if ("Feminin".equals(gender)) {
                rgGender.check(R.id.rbFemale);
            }

            cbWeightLoss.setChecked(
                    intent.getBooleanExtra("weightLoss", false)
            );

            String training = intent.getStringExtra("training");
            String subscription = intent.getStringExtra("subscription");

            int trainingPosition = trainingAdapter.getPosition(training);
            int subscriptionPosition =
                    subscriptionAdapter.getPosition(subscription);

            if (trainingPosition >= 0) {
                spTraining.setSelection(trainingPosition);
            }

            if (subscriptionPosition >= 0) {
                spSubscription.setSelection(subscriptionPosition);
            }
        }

        // Modificam textul butonului in functie de operatie
        if (editMode) {
            btnSaveMember.setText("Salvează modificările");
        } else {
            btnSaveMember.setText("Adaugă membrul");
        }

        btnSaveMember.setOnClickListener(v -> saveMember());

        btnCancel.setOnClickListener(v -> finish());
    }

    // Deschiderea calendarului
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        String[] dateParts = enrollmentDate.split("\\.");

        int day = Integer.parseInt(dateParts[0]);
        int month = Integer.parseInt(dateParts[1]) - 1;
        int year = Integer.parseInt(dateParts[2]);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    enrollmentDate = String.format(
                            Locale.getDefault(),
                            "%02d.%02d.%04d",
                            selectedDay,
                            selectedMonth + 1,
                            selectedYear
                    );

                    updateEnrollmentDateButton();
                },
                year,
                month,
                day
        );

        datePickerDialog.show();
    }

    // Deschiderea selectorului de ora
    private void showTimePicker() {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        try {
            String[] timeParts = trainingTime.split(":");

            hour = Integer.parseInt(timeParts[0]);
            minute = Integer.parseInt(timeParts[1]);

        } catch (Exception e) {
            // Pastram ora curenta daca formatul nu este valid
        }

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    trainingTime = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    btnTrainingTime.setText(
                            "Ora antrenamentului: " + trainingTime
                    );
                },
                hour,
                minute,
                true
        );

        timePickerDialog.show();
    }

    // Actualizam textul butonului cu data selectata
    private void updateEnrollmentDateButton() {
        btnEnrollmentDate.setText(
                "Data înscrierii: " + enrollmentDate
        );
    }

    // Actualizam textul obiectivului de fitness
    private void updateFitnessGoalText() {
        tvFitnessGoal.setText("Obiectiv: " + fitnessGoal + "%");
    }

    // Verificarea si transmiterea datelor
    private void saveMember() {

        // Date personale
        String name = etName.getText().toString().trim();
        String surname = etSurname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Greutate si inaltime
        String weightText = etWeight.getText().toString().trim()
                .replace(',', '.');

        String heightText = etHeight.getText().toString().trim()
                .replace(',', '.');

        // Verificam campurile obligatorii
        if (name.isEmpty() || surname.isEmpty() || phone.isEmpty()
                || weightText.isEmpty() || heightText.isEmpty()) {

            Toast.makeText(
                    this,
                    "Completați toate câmpurile obligatorii!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        double weight;
        double height;

        try {
            weight = Double.parseDouble(weightText);
            height = Double.parseDouble(heightText);

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Introduceți valori numerice valide!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Verificam intervalele
        if (weight < 20 || weight > 300) {

            Toast.makeText(
                    this,
                    "Greutatea trebuie să fie între 20 și 300 kg!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (height < 100 || height > 250) {

            Toast.makeText(
                    this,
                    "Înălțimea trebuie să fie între 100 și 250 cm!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Calculam IMC
        double heightInMeters = height / 100.0;
        double bmi = weight / (heightInMeters * heightInMeters);

        // Verificam genul
        int selectedGenderId = rgGender.getCheckedRadioButtonId();

        if (selectedGenderId == -1) {

            Toast.makeText(
                    this,
                    "Selectați genul membrului!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        RadioButton selectedGender = findViewById(selectedGenderId);
        String gender = selectedGender.getText().toString();

        // Antrenament si abonament
        String training = spTraining.getSelectedItem().toString();
        String subscription = spSubscription.getSelectedItem().toString();

        // Obiectiv personal
        boolean weightLoss = cbWeightLoss.isChecked();

        // Statutul si obiectivul de fitness
        memberActive = swMemberActive.isChecked();
        fitnessGoal = seekFitnessGoal.getProgress();

        // Cream Intent pentru transmiterea datelor
        Intent resultIntent = new Intent();

        resultIntent.putExtra("editMode", editMode);
        resultIntent.putExtra("memberId", memberId);

        resultIntent.putExtra("name", name);
        resultIntent.putExtra("surname", surname);
        resultIntent.putExtra("phone", phone);
        resultIntent.putExtra("gender", gender);
        resultIntent.putExtra("training", training);
        resultIntent.putExtra("subscription", subscription);
        resultIntent.putExtra("weightLoss", weightLoss);

        // Date fizice
        resultIntent.putExtra("weight", weight);
        resultIntent.putExtra("height", height);
        resultIntent.putExtra("bmi", bmi);

        // Data si ora
        resultIntent.putExtra("enrollmentDate", enrollmentDate);
        resultIntent.putExtra("trainingTime", trainingTime);

        // Statut si obiectiv
        resultIntent.putExtra("memberActive", memberActive);
        resultIntent.putExtra("fitnessGoal", fitnessGoal);

        setResult(RESULT_OK, resultIntent);

        finish();
    }
}
