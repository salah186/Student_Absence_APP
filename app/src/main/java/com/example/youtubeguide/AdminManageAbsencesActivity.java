// This Activity implements a cascading filter system (Specialty -> Semester -> Module -> Group) alongside dual search and tabs functionality for Admin Records.
package com.example.youtubeguide;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminManageAbsencesActivity extends AppCompatActivity {

    ImageButton backArrowButton;
    TextView tabAbsences, tabAppeals;
    LinearLayout absencesLayout, appealsMainLayout, appealsEmptyStateLayout;
    EditText searchEditText, searchAppealsEditText;
    RecyclerView adminStudentsRecyclerView, adminAppealsRecyclerView;
    TextView chipPending, chipResolved, chipRejected;
    ImageView emptyStateIcon;
    TextView emptyStateTitle, emptyStateSubTitle;

    Spinner spinnerSpecialty, spinnerSemester, spinnerModule, spinnerGroup;

    AdminAbsenceAdapter absenceAdapter;
    AdminAppealAdapter appealAdapter;
    List<JSONObject> allStudentsList = new ArrayList<>();
    List<JSONObject> displayStudentList = new ArrayList<>();
    List<JSONObject> allAppealsList = new ArrayList<>();
    List<JSONObject> displayAppealsList = new ArrayList<>();

    HashMap<String, String> specialtyMap = new HashMap<>();
    HashMap<String, String> moduleMap = new HashMap<>();

    List<String> specialtyNames = new ArrayList<>();
    List<String> semesterNames = new ArrayList<>();
    List<String> moduleNames = new ArrayList<>();
    List<String> groupNames = new ArrayList<>();

    String currentAppealFilter = "Pending";
    String selectedSpecialtyId = "";
    String selectedSemester = "";
    String selectedModuleId = "";
    String selectedGroup = "All Groups";

    String baseUrl = Constants.BASE_URL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_absences);

        initViews();
        setupTabsAndChips();
        setupSearchBars();
        setupSpinners();

        loadSpecialties();
        fetchAppealsData();
    }

    private void initViews() {
        backArrowButton = findViewById(R.id.backArrowButton);
        tabAbsences = findViewById(R.id.tabAbsences);
        tabAppeals = findViewById(R.id.tabAppeals);
        absencesLayout = findViewById(R.id.absencesLayout);
        appealsMainLayout = findViewById(R.id.appealsMainLayout);
        appealsEmptyStateLayout = findViewById(R.id.appealsEmptyStateLayout);
        searchEditText = findViewById(R.id.searchEditText);
        searchAppealsEditText = findViewById(R.id.searchAppealsEditText);
        adminStudentsRecyclerView = findViewById(R.id.adminStudentsRecyclerView);
        adminAppealsRecyclerView = findViewById(R.id.adminAppealsRecyclerView);
        chipPending = findViewById(R.id.chipPending);
        chipResolved = findViewById(R.id.chipResolved);
        chipRejected = findViewById(R.id.chipRejected);
        emptyStateIcon = findViewById(R.id.emptyStateIcon);
        emptyStateTitle = findViewById(R.id.emptyStateTitle);
        emptyStateSubTitle = findViewById(R.id.emptyStateSubTitle);

        spinnerSpecialty = findViewById(R.id.spinnerSpecialty);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerModule = findViewById(R.id.spinnerModule);
        spinnerGroup = findViewById(R.id.spinnerGroup);

        backArrowButton.setOnClickListener(v -> finish());
        adminStudentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adminAppealsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupTabsAndChips() {
        updateTabsUI(true);
        updateChipStyles("Pending");

        tabAbsences.setOnClickListener(v -> {
            updateTabsUI(true);
            absencesLayout.setVisibility(View.VISIBLE);
            appealsMainLayout.setVisibility(View.GONE);
        });

        tabAppeals.setOnClickListener(v -> {
            updateTabsUI(false);
            absencesLayout.setVisibility(View.GONE);
            appealsMainLayout.setVisibility(View.VISIBLE);
        });

        chipPending.setOnClickListener(v -> updateChipStyles("Pending"));
        chipResolved.setOnClickListener(v -> updateChipStyles("Resolved"));
        chipRejected.setOnClickListener(v -> updateChipStyles("Rejected"));
    }

    private void setupSearchBars() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudentsLocally();
            }
        });

        searchAppealsEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAppealsLocally();
            }
        });
    }

    private void setupSpinners() {
        spinnerSpecialty.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedName = specialtyNames.get(position);
                if (selectedName.equals("Select Specialty...")) return;

                selectedSpecialtyId = specialtyMap.get(selectedName);
                clearStudentsList(); // 🔴 مسح الطلبة القدامى
                loadSemesters(selectedSpecialtyId);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSemester = semesterNames.get(position);
                if (selectedSemester.equals("Select Semester...")) return;

                clearStudentsList();
                loadModules(selectedSpecialtyId, selectedSemester);
                loadGroups(selectedSpecialtyId, selectedSemester);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerModule.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedName = moduleNames.get(position);
                if (selectedName.equals("Select Module...")) return;

                selectedModuleId = moduleMap.get(selectedName);
                fetchStudentsData();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerGroup.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedGroup = groupNames.get(position);
                filterStudentsLocally();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadSpecialties() {
        StringRequest request = new StringRequest(Request.Method.POST, baseUrl + "get_specialties.php", response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray arr = json.getJSONArray("data");
                    specialtyNames.clear();
                    specialtyMap.clear();
                    specialtyNames.add("Select Specialty...");

                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        String name = obj.optString("specialty_name", "Unknown"); // افترضنا اسم العمود specialty_name
                        String id = obj.optString("specialty_id", "");
                        specialtyNames.add(name);
                        specialtyMap.put(name, id);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, specialtyNames);
                    spinnerSpecialty.setAdapter(adapter);
                }
            } catch (Exception e) {}
        }, error -> {});
        Volley.newRequestQueue(this).add(request);
    }

    private void loadSemesters(String specialtyId) {
        StringRequest request = new StringRequest(Request.Method.POST, baseUrl + "get_semesters.php", response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray arr = json.getJSONArray("data");
                    semesterNames.clear();
                    semesterNames.add("Select Semester...");
                    for (int i = 0; i < arr.length(); i++) {
                        semesterNames.add(arr.getJSONObject(i).optString("semester", ""));
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, semesterNames);
                    spinnerSemester.setAdapter(adapter);
                }
            } catch (Exception e) {}
        }, error -> {}) {
            @Override protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("specialty_id", specialtyId);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void loadModules(String specialtyId, String semester) {
        StringRequest request = new StringRequest(Request.Method.POST, baseUrl + "get_modules.php", response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray arr = json.getJSONArray("data");
                    moduleNames.clear();
                    moduleMap.clear();
                    moduleNames.add("Select Module...");
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        String name = obj.optString("module_name", "");
                        String id = obj.optString("module_id", "");
                        moduleNames.add(name);
                        moduleMap.put(name, id);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, moduleNames);
                    spinnerModule.setAdapter(adapter);
                }
            } catch (Exception e) {}
        }, error -> {}) {
            @Override protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("specialty_id", specialtyId);
                params.put("semester", semester);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void loadGroups(String specialtyId, String semester) {
        StringRequest request = new StringRequest(Request.Method.POST, baseUrl + "get_groups.php", response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray arr = json.getJSONArray("data");
                    groupNames.clear();
                    groupNames.add("All Groups"); // الخيار الافتراضي
                    for (int i = 0; i < arr.length(); i++) {
                        groupNames.add(arr.getJSONObject(i).optString("student_group", ""));
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, groupNames);
                    spinnerGroup.setAdapter(adapter);
                }
            } catch (Exception e) {}
        }, error -> {}) {
            @Override protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("specialty_id", specialtyId);
                params.put("semester", semester);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void fetchStudentsData() {
        if (selectedSpecialtyId.isEmpty() || selectedSemester.isEmpty() || selectedModuleId.isEmpty()) {
            return;
        }

        StringRequest request = new StringRequest(Request.Method.POST, baseUrl + "get_admin_students.php", response -> {
            try {
                if (response.startsWith("<")) return;
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray array = json.getJSONArray("data");
                    allStudentsList.clear();
                    for (int i = 0; i < array.length(); i++) {
                        allStudentsList.add(array.getJSONObject(i));
                    }
                    filterStudentsLocally();
                }
            } catch (Exception e) {}
        }, error -> Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show()) {
            @Override protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("specialty_id", selectedSpecialtyId);
                params.put("semester", selectedSemester);
                params.put("module_id", selectedModuleId);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void filterStudentsLocally() {
        displayStudentList.clear();
        String query = searchEditText.getText().toString().toLowerCase().trim();

        for (JSONObject student : allStudentsList) {
            String name = student.optString("full_name", "").toLowerCase();
            String reg = student.optString("registration_number", "").toLowerCase();
            String group = student.optString("student_group", "");

            boolean matchesSearch = query.isEmpty() || name.contains(query) || reg.contains(query);
            boolean matchesGroup = selectedGroup.equals("All Groups") || group.equalsIgnoreCase(selectedGroup);

            if (matchesSearch && matchesGroup) {
                displayStudentList.add(student);
            }
        }

        absenceAdapter = new AdminAbsenceAdapter(this, displayStudentList, selectedModuleId);
        adminStudentsRecyclerView.setAdapter(absenceAdapter);
    }

    private void fetchAppealsData() {
        StringRequest request = new StringRequest(Request.Method.POST, baseUrl + "get_admin_appeals.php", response -> {
            try {
                if (response.startsWith("<")) return;
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray array = json.getJSONArray("data");
                    allAppealsList.clear();
                    for (int i = 0; i < array.length(); i++) {
                        allAppealsList.add(array.getJSONObject(i));
                    }
                    appealAdapter = new AdminAppealAdapter(this, displayAppealsList, () -> fetchAppealsData());
                    adminAppealsRecyclerView.setAdapter(appealAdapter);
                    filterAppealsLocally();
                }
            } catch (Exception e) {}
        }, error -> Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show());
        Volley.newRequestQueue(this).add(request);
    }

    private void filterAppealsLocally() {
        displayAppealsList.clear();
        String query = searchAppealsEditText.getText().toString().toLowerCase().trim();

        for (JSONObject appeal : allAppealsList) {
            String status = appeal.optString("status", "Pending");
            if (status.equalsIgnoreCase(currentAppealFilter)) {
                String name = appeal.optString("full_name", "").toLowerCase();
                String reg = appeal.optString("registration_number", "").toLowerCase();
                if (query.isEmpty() || name.contains(query) || reg.contains(query)) {
                    displayAppealsList.add(appeal);
                }
            }
        }

        if (appealAdapter != null) appealAdapter.notifyDataSetChanged();

        if (displayAppealsList.isEmpty()) {
            adminAppealsRecyclerView.setVisibility(View.GONE);
            appealsEmptyStateLayout.setVisibility(View.VISIBLE);

            if (currentAppealFilter.equals("Pending")) {
                emptyStateTitle.setText("No Pending Appeals");
                emptyStateSubTitle.setText("All student appeals have been\nreviewed and resolved.");
            } else if (currentAppealFilter.equals("Resolved")) {
                emptyStateTitle.setText("No Resolved Appeals");
                emptyStateSubTitle.setText("You haven't approved any\nappeals yet.");
            } else {
                emptyStateTitle.setText("No Appeals Found");
                emptyStateSubTitle.setText("There are no rejected appeals at\nthe moment.");
            }
        } else {
            adminAppealsRecyclerView.setVisibility(View.VISIBLE);
            appealsEmptyStateLayout.setVisibility(View.GONE);
        }
    }

    private void updateTabsUI(boolean isAbsenceActive) {
        GradientDrawable activeBg = new GradientDrawable();
        activeBg.setColor(Color.parseColor("#FFFFFF"));
        activeBg.setCornerRadius(100f);

        if (isAbsenceActive) {
            tabAbsences.setBackground(activeBg);
            tabAbsences.setTextColor(Color.parseColor("#1E3A8A"));
            tabAppeals.setBackgroundColor(Color.TRANSPARENT);
            tabAppeals.setTextColor(Color.parseColor("#888888"));
        } else {
            tabAppeals.setBackground(activeBg);
            tabAppeals.setTextColor(Color.parseColor("#1E3A8A"));
            tabAbsences.setBackgroundColor(Color.TRANSPARENT);
            tabAbsences.setTextColor(Color.parseColor("#888888"));
        }
    }

    private void updateChipStyles(String filter) {
        currentAppealFilter = filter;

        GradientDrawable unselectedBg = new GradientDrawable();
        unselectedBg.setColor(Color.parseColor("#FFFFFF"));
        unselectedBg.setStroke(2, Color.parseColor("#EAECEF"));
        unselectedBg.setCornerRadius(50f);

        chipPending.setBackground(unselectedBg);
        chipPending.setTextColor(Color.parseColor("#888888"));
        chipResolved.setBackground(unselectedBg);
        chipResolved.setTextColor(Color.parseColor("#888888"));
        chipRejected.setBackground(unselectedBg);
        chipRejected.setTextColor(Color.parseColor("#888888"));

        GradientDrawable selectedBg = new GradientDrawable();
        selectedBg.setCornerRadius(50f);

        if (filter.equals("Pending")) {
            selectedBg.setColor(Color.parseColor("#FFF3E0"));
            chipPending.setBackground(selectedBg);
            chipPending.setTextColor(Color.parseColor("#E65100"));
        } else if (filter.equals("Resolved")) {
            selectedBg.setColor(Color.parseColor("#E8F5E9"));
            chipResolved.setBackground(selectedBg);
            chipResolved.setTextColor(Color.parseColor("#2E7D32"));
        } else if (filter.equals("Rejected")) {
            selectedBg.setColor(Color.parseColor("#FFEBEE"));
            chipRejected.setBackground(selectedBg);
            chipRejected.setTextColor(Color.parseColor("#C62828"));
        }

        filterAppealsLocally();
    }
    private void clearStudentsList() {
        allStudentsList.clear();
        displayStudentList.clear();
        if (absenceAdapter != null) {
            absenceAdapter.notifyDataSetChanged();
        }
    }
}