
package com.example.clubsportivnr1;

// Importăm clasele necesare
import android.os.Bundle;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Activitatea principală a aplicației
public class MainActivity extends AppCompatActivity {

    // Declarăm elementele interfeței
    private TextView tvMemberCount;
    private EditText etSearch;
    private ListView lvMembers;
    private Button btnAddMember;

    // Colecția în care păstrăm membrii înregistrați
    private ArrayList<String> memberList;

    // Adaptorul pentru afișarea membrilor
    private ArrayAdapter<String> adapter;

    // Obiect pentru deschiderea formularului și preluarea rezultatului
    private ActivityResultLauncher<Intent> addMemberLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Asociem activitatea cu interfața XML
        setContentView(R.layout.activity_main);

        // Identificăm elementele din interfață
        tvMemberCount = findViewById(R.id.tvMemberCount);
        etSearch = findViewById(R.id.etSearch);
        lvMembers = findViewById(R.id.lvMembers);
        btnAddMember = findViewById(R.id.btnAddMember);

        // Inițializăm lista de membri
        memberList = new ArrayList<>();

        // Adăugăm membri demonstrativi
        memberList.add("Ion Popescu");
        memberList.add("Maria Ionescu");
        memberList.add("Andrei Rusu");

        // Creăm adaptorul pentru ListView
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                memberList
        );

        // Asociem adaptorul cu lista
        lvMembers.setAdapter(adapter);

        // Actualizăm numărul membrilor
        updateMemberCount();

        // Configurăm preluarea rezultatului din formular
        addMemberLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    // Verificăm dacă formularul a fost salvat cu succes
                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        // Preluăm datele transmise prin Intent
                        Intent data = result.getData();

                        String name = data.getStringExtra("name");
                        String surname = data.getStringExtra("surname");
                        String phone = data.getStringExtra("phone");

                        // Construim numele complet al membrului
                        String fullName = name + " " + surname;

                        // Adăugăm membrul în lista principală
                        memberList.add(fullName);

                        // Actualizăm afișarea listei
                        adapter.notifyDataSetChanged();

                        // Actualizăm numărul membrilor
                        updateMemberCount();

                        // Confirmăm înregistrarea
                        Toast.makeText(
                                this,
                                "Membrul a fost adăugat cu succes!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        // Configurăm funcția de căutare
        etSearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                // Filtrăm lista după textul introdus
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // Configurăm butonul de adăugare a membrilor
        btnAddMember.setOnClickListener(v -> {

            // Deschidem formularul de înregistrare
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEditActivity.class
            );

            addMemberLauncher.launch(intent);
        });
    }

    // Metodă pentru actualizarea numărului de membri
    private void updateMemberCount() {
        tvMemberCount.setText(
                "Membri înregistrați: " + memberList.size()
        );
    }
}
