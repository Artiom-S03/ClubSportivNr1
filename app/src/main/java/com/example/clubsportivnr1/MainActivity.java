
package com.example.clubsportivnr1;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.PopupMenu;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView tvMemberCount;
    private EditText etSearch;
    private ListView lvMembers;
    private Button btnAddMember;
    private Button btnMenu;

    private DatabaseHelper databaseHelper;

    private ArrayList<Bundle> memberList;
    private ArrayList<String> displayList;

    private ArrayAdapter<String> adapter;

    private ActivityResultLauncher<Intent> addMemberLauncher;
    private ActivityResultLauncher<Intent> detailsLauncher;
    private ActivityResultLauncher<Intent> editMemberLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        tvMemberCount = findViewById(R.id.tvMemberCount);
        etSearch = findViewById(R.id.etSearch);
        lvMembers = findViewById(R.id.lvMembers);
        btnAddMember = findViewById(R.id.btnAddMember);
        btnMenu = findViewById(R.id.btnMenu);

        displayList = new ArrayList<>();
        memberList = databaseHelper.getAllMembers();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );

        lvMembers.setAdapter(adapter);

        updateDisplayList();

        // Primim datele de la formularul de adaugare
        addMemberLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        Intent data = result.getData();

                        Bundle member = new Bundle();

                        member.putString("name", data.getStringExtra("name"));
                        member.putString("surname", data.getStringExtra("surname"));
                        member.putString("phone", data.getStringExtra("phone"));
                        member.putString("gender", data.getStringExtra("gender"));
                        member.putString("training", data.getStringExtra("training"));
                        member.putString("subscription", data.getStringExtra("subscription"));

                        member.putString("enrollmentDate",
                                data.getStringExtra("enrollmentDate"));

                        member.putString("trainingTime",
                                data.getStringExtra("trainingTime"));

                        member.putBoolean("weightLoss",
                                data.getBooleanExtra("weightLoss", false));

                        member.putBoolean("memberActive",
                                data.getBooleanExtra("memberActive", true));

                        member.putInt("fitnessGoal",
                                data.getIntExtra("fitnessGoal", 50));

                        double weight = data.getDoubleExtra("weight", 0);
                        double height = data.getDoubleExtra("height", 0);
                        double bmi = data.getDoubleExtra("bmi", 0);

                        boolean saved = databaseHelper.insertMember(
                                member.getString("name"),
                                member.getString("surname"),
                                member.getString("phone"),
                                member.getString("gender"),
                                member.getString("training"),
                                member.getString("subscription"),
                                member.getBoolean("weightLoss"),
                                weight,
                                height,
                                bmi,
                                member.getString("enrollmentDate"),
                                member.getString("trainingTime", "09:00"),
                                member.getBoolean("memberActive", true),
                                member.getInt("fitnessGoal", 50)
                        );

                        if (saved) {

                            memberList = databaseHelper.getAllMembers();
                            updateDisplayList();

                            Toast.makeText(
                                    this,
                                    "Membrul a fost adaugat cu succes!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Eroare la salvarea membrului!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        );

        // Primim rezultatele de la pagina cu detalii
        detailsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getData() == null) {
                        return;
                    }

                    int memberIndex = result.getData()
                            .getIntExtra("memberIndex", -1);

                    if (memberIndex < 0 || memberIndex >= memberList.size()) {
                        return;
                    }

                    // Stergerea membrului din pagina de detalii
                    if (result.getResultCode() == RESULT_FIRST_USER) {

                        int memberId = memberList.get(memberIndex).getInt("id");

                        boolean deleted = databaseHelper.deleteMember(memberId);

                        if (deleted) {

                            memberList = databaseHelper.getAllMembers();
                            updateDisplayList();

                            Toast.makeText(
                                    this,
                                    "Membrul a fost sters!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Eroare la stergerea membrului!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    // Editarea membrului din pagina de detalii
                    else if (result.getResultCode() == RESULT_OK) {

                        Intent data = result.getData();

                        int memberId = memberList.get(memberIndex).getInt("id");

                        double weight = data.getDoubleExtra("weight", 0);
                        double height = data.getDoubleExtra("height", 0);
                        double bmi = data.getDoubleExtra("bmi", 0);

                        boolean updated = databaseHelper.updateMember(
                                memberId,
                                data.getStringExtra("name"),
                                data.getStringExtra("surname"),
                                data.getStringExtra("phone"),
                                data.getStringExtra("gender"),
                                data.getStringExtra("training"),
                                data.getStringExtra("subscription"),
                                data.getBooleanExtra("weightLoss", false),
                                weight,
                                height,
                                bmi,
                                data.getStringExtra("enrollmentDate"),
                                data.getStringExtra("trainingTime"),
                                data.getBooleanExtra("memberActive", true),
                                data.getIntExtra("fitnessGoal", 50)
                        );

                        if (updated) {

                            memberList = databaseHelper.getAllMembers();
                            updateDisplayList();

                            Toast.makeText(
                                    this,
                                    "Datele membrului au fost actualizate!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Eroare la actualizarea datelor!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        );

        // Primim rezultatul editarii directe din meniul contextual
        editMemberLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        Intent data = result.getData();

                        int memberId = data.getIntExtra("memberId", -1);

                        if (memberId == -1) {
                            return;
                        }

                        double weight = data.getDoubleExtra("weight", 0);
                        double height = data.getDoubleExtra("height", 0);
                        double bmi = data.getDoubleExtra("bmi", 0);

                        boolean updated = databaseHelper.updateMember(
                                memberId,
                                data.getStringExtra("name"),
                                data.getStringExtra("surname"),
                                data.getStringExtra("phone"),
                                data.getStringExtra("gender"),
                                data.getStringExtra("training"),
                                data.getStringExtra("subscription"),
                                data.getBooleanExtra("weightLoss", false),
                                weight,
                                height,
                                bmi,
                                data.getStringExtra("enrollmentDate"),
                                data.getStringExtra("trainingTime"),
                                data.getBooleanExtra("memberActive", true),
                                data.getIntExtra("fitnessGoal", 50)
                        );

                        if (updated) {

                            memberList = databaseHelper.getAllMembers();
                            updateDisplayList();

                            Toast.makeText(
                                    this,
                                    "Membrul a fost actualizat!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Eroare la actualizarea membrului!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        );

        // Functia de cautare
        etSearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // Deschidem formularul de adaugare
        btnAddMember.setOnClickListener(v -> openAddMember());

        // Deschidem meniul cu trei puncte
        btnMenu.setOnClickListener(v -> showAppMenu());

        // Deschidem detaliile printr-o apasare simpla
        lvMembers.setOnItemClickListener((parent, view, position, id) -> {

            String selectedName = adapter.getItem(position);
            int memberIndex = findMemberIndex(selectedName);

            if (memberIndex != -1) {
                openDetails(memberIndex);
            }
        });

        // Deschidem meniul contextual prin apasare lunga
        lvMembers.setOnItemLongClickListener((parent, view, position, id) -> {

            String selectedName = adapter.getItem(position);
            int memberIndex = findMemberIndex(selectedName);

            if (memberIndex != -1) {
                showContextMenu(view, memberIndex);
            }

            return true;
        });
    }

    // Cautam membrul selectat in lista
    private int findMemberIndex(String selectedName) {

        if (selectedName == null) {
            return -1;
        }

        for (int i = 0; i < memberList.size(); i++) {

            Bundle member = memberList.get(i);

            String fullName = member.getString("name")
                    + " " + member.getString("surname");

            if (fullName.equals(selectedName)) {
                return i;
            }
        }

        return -1;
    }

    // Deschidem pagina cu detaliile membrului
    private void openDetails(int memberIndex) {

        Bundle member = memberList.get(memberIndex);

        Intent intent = new Intent(
                MainActivity.this,
                DetailsActivity.class
        );

        intent.putExtras(member);
        intent.putExtra("memberIndex", memberIndex);

        detailsLauncher.launch(intent);
    }

    // Afisam meniul contextual
    private void showContextMenu(View view, int memberIndex) {

        PopupMenu popupMenu = new PopupMenu(this, view);

        popupMenu.getMenuInflater().inflate(
                R.menu.menu_contextual,
                popupMenu.getMenu()
        );

        popupMenu.setOnMenuItemClickListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.context_details) {

                openDetails(memberIndex);
                return true;

            } else if (itemId == R.id.context_edit) {

                openEditMember(memberIndex);
                return true;

            } else if (itemId == R.id.context_delete) {

                confirmDeleteMember(memberIndex);
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    // Deschidem formularul pentru editare
    private void openEditMember(int memberIndex) {

        Bundle member = memberList.get(memberIndex);

        Intent intent = new Intent(
                MainActivity.this,
                AddEditActivity.class
        );

        intent.putExtra("editMode", true);
        intent.putExtra("memberId", member.getInt("id"));

        intent.putExtra("name", member.getString("name"));
        intent.putExtra("surname", member.getString("surname"));
        intent.putExtra("phone", member.getString("phone"));
        intent.putExtra("gender", member.getString("gender"));
        intent.putExtra("training", member.getString("training"));
        intent.putExtra("subscription", member.getString("subscription"));

        intent.putExtra("weightLoss", member.getBoolean("weightLoss"));

        intent.putExtra("weight", member.getString("weight"));
        intent.putExtra("height", member.getString("height"));

        intent.putExtra("enrollmentDate",
                member.getString("enrollmentDate"));

        intent.putExtra("trainingTime",
                member.getString("trainingTime", "09:00"));

        intent.putExtra("memberActive",
                member.getBoolean("memberActive", true));

        intent.putExtra("fitnessGoal",
                member.getInt("fitnessGoal", 50));

        editMemberLauncher.launch(intent);
    }

    // Confirmam stergerea membrului
    private void confirmDeleteMember(int memberIndex) {

        Bundle member = memberList.get(memberIndex);

        String fullName = member.getString("name")
                + " " + member.getString("surname");

        new AlertDialog.Builder(this)
                .setTitle("Stergere membru")
                .setMessage(
                        "Esti sigur ca doresti sa stergi membrul "
                                + fullName + "?"
                )
                .setPositiveButton("Sterge", (dialog, which) -> {

                    int memberId = member.getInt("id");

                    boolean deleted = databaseHelper.deleteMember(memberId);

                    if (deleted) {

                        memberList = databaseHelper.getAllMembers();
                        updateDisplayList();

                        Toast.makeText(
                                this,
                                "Membrul a fost sters!",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "Eroare la stergerea membrului!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Anuleaza", null)
                .show();
    }

    // Afisam meniul principal
    private void showAppMenu() {

        PopupMenu popupMenu = new PopupMenu(this, btnMenu);

        popupMenu.getMenuInflater().inflate(
                R.menu.menu_main,
                popupMenu.getMenu()
        );

        popupMenu.setOnMenuItemClickListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.menu_home) {

                etSearch.setText("");
                memberList = databaseHelper.getAllMembers();
                updateDisplayList();

                Toast.makeText(
                        this,
                        "Pagina principala",
                        Toast.LENGTH_SHORT
                ).show();

                return true;

            } else if (itemId == R.id.menu_add_member) {

                openAddMember();
                return true;

            } else if (itemId == R.id.menu_about) {

                new AlertDialog.Builder(this)
                        .setTitle("Despre aplicatie")
                        .setMessage(
                                "Club Sportiv Nr.1\n\n"
                                        + "Aplicatie pentru gestionarea membrilor unui club sportiv.\n\n"
                                        + "Functionalitati:\n"
                                        + "- Adaugarea membrilor\n"
                                        + "- Modificarea datelor\n"
                                        + "- Stergerea membrilor\n"
                                        + "- Calcularea indicelui IMC\n"
                                        + "- Salvarea datelor in SQLite"
                        )
                        .setPositiveButton("Inchide", null)
                        .show();

                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    // Deschidem formularul de adaugare
    private void openAddMember() {

        Intent intent = new Intent(
                MainActivity.this,
                AddEditActivity.class
        );

        addMemberLauncher.launch(intent);
    }

    // Actualizam lista cu numele membrilor
    private void updateDisplayList() {

        displayList.clear();

        for (Bundle member : memberList) {

            String fullName = member.getString("name")
                    + " " + member.getString("surname");

            displayList.add(fullName);
        }

        adapter.notifyDataSetChanged();
        updateMemberCount();
    }

    // Actualizam numarul membrilor
    private void updateMemberCount() {

        tvMemberCount.setText(
                "Membri inregistrati: " + memberList.size()
        );
    }
}
