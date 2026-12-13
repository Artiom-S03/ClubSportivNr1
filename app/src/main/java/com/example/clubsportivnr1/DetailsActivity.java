
package com.example.clubsportivnr1;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    // Elementele interfetei
    TextView tvName, tvSurname, tvPhone;
    TextView tvGender, tvTraining, tvSubscription;
    TextView tvWeightLoss;
    TextView tvWeight, tvHeight, tvBMI;
    TextView tvEnrollmentDate;

    // Elementele noi
    TextView tvTrainingTime;
    TextView tvMemberActive;
    TextView tvFitnessGoal;

    Button btnBack;
    Button btnEditMember, btnDeleteMember;

    private ActivityResultLauncher<Intent> editMemberLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        // Primim rezultatul de la formularul de editare
        editMemberLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        Intent resultIntent = result.getData();

                        resultIntent.putExtra(
                                "memberIndex",
                                getIntent().getIntExtra("memberIndex", -1)
                        );

                        setResult(RESULT_OK, resultIntent);
                        finish();
                    }
                }
        );

        // Legam elementele Java de cele din XML
        tvName = findViewById(R.id.tvDetailName);
        tvSurname = findViewById(R.id.tvDetailSurname);
        tvPhone = findViewById(R.id.tvDetailPhone);
        tvGender = findViewById(R.id.tvDetailGender);
        tvTraining = findViewById(R.id.tvDetailTraining);
        tvSubscription = findViewById(R.id.tvDetailSubscription);
        tvWeightLoss = findViewById(R.id.tvDetailWeightLoss);

        tvWeight = findViewById(R.id.tvDetailWeight);
        tvHeight = findViewById(R.id.tvDetailHeight);
        tvBMI = findViewById(R.id.tvDetailBMI);
        tvEnrollmentDate = findViewById(R.id.tvDetailEnrollmentDate);

        // Legam campurile noi
        tvTrainingTime = findViewById(R.id.tvDetailTrainingTime);
        tvMemberActive = findViewById(R.id.tvDetailMemberActive);
        tvFitnessGoal = findViewById(R.id.tvDetailFitnessGoal);

        btnBack = findViewById(R.id.btnBack);
        btnEditMember = findViewById(R.id.btnEditMember);
        btnDeleteMember = findViewById(R.id.btnDeleteMember);

        // Primim datele transmise prin Intent
        Intent receivedIntent = getIntent();

        String name = receivedIntent.getStringExtra("name");
        String surname = receivedIntent.getStringExtra("surname");
        String phone = receivedIntent.getStringExtra("phone");
        String gender = receivedIntent.getStringExtra("gender");
        String training = receivedIntent.getStringExtra("training");
        String subscription = receivedIntent.getStringExtra("subscription");
        String enrollmentDate = receivedIntent.getStringExtra("enrollmentDate");

        boolean weightLoss =
                receivedIntent.getBooleanExtra("weightLoss", false);

        String weight = receivedIntent.getStringExtra("weight");
        String height = receivedIntent.getStringExtra("height");
        String bmi = receivedIntent.getStringExtra("bmi");

        // Primim valorile noi
        String trainingTime =
                receivedIntent.getStringExtra("trainingTime");

        boolean memberActive =
                receivedIntent.getBooleanExtra("memberActive", true);

        int fitnessGoal =
                receivedIntent.getIntExtra("fitnessGoal", 50);

        // Afisam informatiile membrului
        tvName.setText("Nume: " + name);
        tvSurname.setText("Prenume: " + surname);
        tvPhone.setText("Telefon: " + phone);
        tvGender.setText("Gen: " + gender);
        tvTraining.setText("Antrenament: " + training);
        tvSubscription.setText("Abonament: " + subscription);

        if (weightLoss) {
            tvWeightLoss.setText("Obiectiv: Slăbire");
        } else {
            tvWeightLoss.setText("Obiectiv: Nu a fost selectat");
        }

        // Afisam ora antrenamentului
        if (trainingTime != null && !trainingTime.isEmpty()) {
            tvTrainingTime.setText("Ora antrenamentului: " + trainingTime);
        } else {
            tvTrainingTime.setText("Ora antrenamentului: 09:00");
        }

        // Afisam statutul membrului
        if (memberActive) {
            tvMemberActive.setText("Statut membru: Activ");
        } else {
            tvMemberActive.setText("Statut membru: Inactiv");
        }

        // Afisam obiectivul de fitness
        tvFitnessGoal.setText("Obiectiv fitness: " + fitnessGoal + "%");

        // Afisam data inscrierii
        if (enrollmentDate != null && !enrollmentDate.isEmpty()) {
            tvEnrollmentDate.setText("Data înscrierii: " + enrollmentDate);
        } else {
            tvEnrollmentDate.setText("Data înscrierii: Nedisponibilă");
        }

        // Afisam greutatea
        if (weight != null && !weight.isEmpty()) {
            tvWeight.setText("Greutate: " + weight + " kg");
        } else {
            tvWeight.setText("Greutate: Nedisponibilă");
        }

        // Afisam inaltimea
        if (height != null && !height.isEmpty()) {
            tvHeight.setText("Înălțime: " + height + " cm");
        } else {
            tvHeight.setText("Înălțime: Nedisponibilă");
        }

        // Afisam IMC-ul
        if (bmi != null && !bmi.isEmpty()) {

            try {
                double bmiValue = Double.parseDouble(bmi);

                tvBMI.setText(String.format(
                        Locale.getDefault(),
                        "IMC: %.2f",
                        bmiValue
                ));

            } catch (NumberFormatException e) {
                tvBMI.setText("IMC: Nedisponibil");
            }

        } else {
            tvBMI.setText("IMC: Nedisponibil");
        }

        // Butonul de revenire
        btnBack.setOnClickListener(v -> finish());

        // Butonul de editare
        btnEditMember.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailsActivity.this,
                    AddEditActivity.class
            );

            intent.putExtra("editMode", true);

            intent.putExtra("name", receivedIntent.getStringExtra("name"));
            intent.putExtra("surname", receivedIntent.getStringExtra("surname"));
            intent.putExtra("phone", receivedIntent.getStringExtra("phone"));
            intent.putExtra("gender", receivedIntent.getStringExtra("gender"));
            intent.putExtra("training", receivedIntent.getStringExtra("training"));
            intent.putExtra("subscription", receivedIntent.getStringExtra("subscription"));

            intent.putExtra(
                    "weightLoss",
                    receivedIntent.getBooleanExtra("weightLoss", false)
            );

            // Transmitem datele fizice
            intent.putExtra("weight", receivedIntent.getStringExtra("weight"));
            intent.putExtra("height", receivedIntent.getStringExtra("height"));

            // Transmitem data inscrierii
            intent.putExtra("enrollmentDate", enrollmentDate);

            // Transmitem valorile noi
            intent.putExtra("trainingTime", trainingTime);
            intent.putExtra("memberActive", memberActive);
            intent.putExtra("fitnessGoal", fitnessGoal);

            editMemberLauncher.launch(intent);
        });

        // Butonul de stergere
        btnDeleteMember.setOnClickListener(v -> {

            new AlertDialog.Builder(DetailsActivity.this)
                    .setTitle("Ștergere membru")
                    .setMessage("Sigur dorești să ștergi acest membru?")
                    .setPositiveButton("Da", (dialog, which) -> {

                        int memberIndex =
                                receivedIntent.getIntExtra("memberIndex", -1);

                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("memberIndex", memberIndex);

                        setResult(RESULT_FIRST_USER, resultIntent);
                        finish();
                    })
                    .setNegativeButton("Nu", null)
                    .show();
        });
    }
}
