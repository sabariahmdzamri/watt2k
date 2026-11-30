package com.example.watt2k;

import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.util.Log;
import android.text.Editable;
import android.text.TextWatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.SeekBar;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Title bar
    private View titleBar, titleBarDivider;

    // Navigation components
    private LinearLayout navCalculator, navHistory, navAbout;
    private FrameLayout bgNavCalculator, bgNavHistory, bgNavAbout;
    private ImageView iconCalculator, iconHistory, iconAbout;
    private TextView txtNavCalculator, txtNavHistory, txtNavAbout;

    // Page layouts
    private FrameLayout contentContainer;
    private View calculatorView, historyView, detailsView, editView;

    // Page tracking
    private static final int PAGE_CALCULATOR = 0;
    private static final int PAGE_HISTORY = 1;
    private static final int PAGE_ABOUT = 2;
    private static final int PAGE_DETAILS = 3;
    private static final int PAGE_EDIT = 4;

    private int currentPage = PAGE_CALCULATOR;

    // Calculator components
    private Spinner spinnerMonth;
    private EditText edtUsage;
    private SeekBar seekBarRebate;
    private TextView txtRebateValue;
    private TextView txtTotalCharges, txtFinalCost;
    private Button btnCalculate, btnReset, btnSave;

    // History components
    private ListView listViewBills;
    private LinearLayout emptyHistory, historyHeader;
    private TextView txtHistoryNotice;
    private ArrayList<Bill> billList;
    private BillAdapter billAdapter;

    // Bill Details components
    private TextView txtDetailsSummaryMonth;
    private TextView txtDetailsSummaryCost;
    private TextView txtDetailsMonth;
    private TextView txtDetailsUnits;
    private TextView txtDetailsTotal;
    private TextView txtDetailsRebate;
    private TextView txtDetailsFinal;
    private Button btnPrevious, btnEdit, btnDelete;

    // Edit Bill components
    private Spinner spinnerEditMonth;
    private EditText edtEditUsage;
    private SeekBar seekBarEditRebate;
    private TextView txtEditRebateValue;
    private TextView txtEditTotalCharges, txtEditFinalCost;
    private Button btnEditPrevious;
    private Button btnEditCalculate;
    private Button btnEditCancel;
    private Button btnUpdateBill;

    // Selected records
    private Bill selectedBill;
    private Bill editingBill;

    // Calculator calculation status
    private int selectedRebate = 0;
    private double totalCharges = 0.0;
    private double finalCost = 0.0;

    private boolean isCalculated = false;
    private boolean isSaved = false;

    private String calculatedMonth = "";
    private int calculatedUnits = 0;
    private int calculatedRebate = 0;

    // Edit Bill calculation status
    private boolean isLoadingEditBill = false;
    private boolean hasEditChanges = false;
    private boolean isEditCalculated = false;

    private int selectedEditRebate = 0;

    private String editCalculatedMonth = "";
    private int editCalculatedUnits = 0;
    private int editCalculatedRebate = 0;

    private double editTotalCharges = 0.0;
    private double editFinalCost = 0.0;

    // SQLite database
    private DatabaseHelper databaseHelper;
    private boolean isDatabaseReady = false;

    private static final String TAG = "WATT2K_DATABASE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle system bars and keyboard
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    Insets keyboard = insets.getInsets(
                            WindowInsetsCompat.Type.ime());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            Math.max(systemBars.bottom,
                                    keyboard.bottom));

                    return insets;
                });

        // Connect title bar
        titleBar = findViewById(R.id.titleBar);
        titleBarDivider = findViewById(R.id.titleBarDivider);

        // Connect navigation components
        navCalculator = findViewById(R.id.navCalculator);
        navHistory = findViewById(R.id.navHistory);
        navAbout = findViewById(R.id.navAbout);

        bgNavCalculator = findViewById(R.id.bgNavCalculator);
        bgNavHistory = findViewById(R.id.bgNavHistory);
        bgNavAbout = findViewById(R.id.bgNavAbout);

        iconCalculator = findViewById(R.id.iconCalculator);
        iconHistory = findViewById(R.id.iconHistory);
        iconAbout = findViewById(R.id.iconAbout);

        txtNavCalculator = findViewById(R.id.txtNavCalculator);
        txtNavHistory = findViewById(R.id.txtNavHistory);
        txtNavAbout = findViewById(R.id.txtNavAbout);

        contentContainer = findViewById(R.id.contentContainer);

        // Load Calculator layout
        calculatorView = getLayoutInflater().inflate(
                R.layout.layout_calculator,
                contentContainer,
                false);

        spinnerMonth = calculatorView.findViewById(R.id.spinnerMonth);
        edtUsage = calculatorView.findViewById(R.id.edtUsage);
        seekBarRebate = calculatorView.findViewById(R.id.seekBarRebate);

        txtRebateValue = calculatorView.findViewById(R.id.txtRebateValue);
        txtTotalCharges = calculatorView.findViewById(R.id.txtTotalCharges);
        txtFinalCost = calculatorView.findViewById(R.id.txtFinalCost);

        btnCalculate = calculatorView.findViewById(R.id.btnCalculate);
        btnReset = calculatorView.findViewById(R.id.btnReset);
        btnSave = calculatorView.findViewById(R.id.btnSave);

        // Initialise database and pages
        initialiseDatabase();

        setupMonthSpinner();
        setupRebateSeekBar();
        setupInputListeners();

        setupHistory();
        setupBillDetails();
        setupEditBill();
        setupBackNavigation();

        // Calculator button listeners
        btnCalculate.setOnClickListener(v -> calculateBill());
        btnReset.setOnClickListener(v -> resetCalculator());
        btnSave.setOnClickListener(v -> saveBill());

        updateSaveButton();

        // Default page
        showCalculator();

        // Bottom navigation
        navCalculator.setOnClickListener(
                v -> navigateToPage(PAGE_CALCULATOR));

        navHistory.setOnClickListener(
                v -> navigateToPage(PAGE_HISTORY));

        navAbout.setOnClickListener(
                v -> navigateToPage(PAGE_ABOUT));
    }

    // Android Back navigation
    private void setupBackNavigation() {

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (currentPage == PAGE_EDIT) {

                            requestLeaveEdit(
                                    () -> showBillDetails(selectedBill));

                        } else if (currentPage == PAGE_DETAILS) {

                            showHistory();

                        } else if (currentPage == PAGE_HISTORY
                                || currentPage == PAGE_ABOUT) {

                            showCalculator();

                        } else {

                            setEnabled(false);

                            try {
                                getOnBackPressedDispatcher()
                                        .onBackPressed();
                            } finally {
                                setEnabled(true);
                            }
                        }
                    }
                });
    }

    // Handle bottom navigation
    private void navigateToPage(int page) {

        Runnable navigationAction = () -> {

            if (page == PAGE_CALCULATOR) {
                showCalculator();

            } else if (page == PAGE_HISTORY) {
                showHistory();

            } else if (page == PAGE_ABOUT) {
                showAbout();
            }
        };

        if (currentPage == PAGE_EDIT) {
            requestLeaveEdit(navigationAction);
        } else {
            navigationAction.run();
        }
    }

    // Initialise SQLite database
    private void initialiseDatabase() {

        try {

            databaseHelper = new DatabaseHelper(this);
            databaseHelper.getWritableDatabase();

            isDatabaseReady = true;

            Log.d(TAG, "SQLite database connected successfully.");

        } catch (SQLiteException e) {

            isDatabaseReady = false;

            Log.e(TAG, "Database connection failed.", e);

            Toast.makeText(
                    this,
                    "Unable to initialise database.",
                    Toast.LENGTH_LONG).show();
        }
    }

    // Set up Calculator month Spinner
    private void setupMonthSpinner() {

        ArrayAdapter<CharSequence> monthAdapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.billing_months,
                        R.layout.item_spinner_month);

        monthAdapter.setDropDownViewResource(
                R.layout.item_spinner_dropdown);

        spinnerMonth.setAdapter(monthAdapter);
        spinnerMonth.setSelection(0);
    }

    // Set up Calculator rebate slider
    private void setupRebateSeekBar() {

        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        selectedRebate = 0;

        txtRebateValue.setText(R.string.default_rebate);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        selectedRebate = progress;

                        txtRebateValue.setText(
                                selectedRebate + "%");

                        invalidateCalculation();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });
    }

    // Detect Calculator input changes
    private void setupInputListeners() {

        spinnerMonth.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        String month = parent
                                .getItemAtPosition(position)
                                .toString();

                        if (!month.equals(calculatedMonth)) {
                            invalidateCalculation();
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {

                        invalidateCalculation();
                    }
                });

        edtUsage.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                edtUsage.setError(null);
                invalidateCalculation();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // Validate Calculator inputs
    private boolean validateInputs() {

        if (spinnerMonth.getSelectedItemPosition() <= 0) {

            Toast.makeText(
                    this,
                    R.string.error_month,
                    Toast.LENGTH_SHORT).show();

            spinnerMonth.requestFocus();
            return false;
        }

        String usageInput = edtUsage.getText().toString().trim();

        if (usageInput.isEmpty()) {

            edtUsage.setError(
                    getString(R.string.error_empty_usage));

            edtUsage.requestFocus();
            return false;
        }

        int units;

        try {
            units = Integer.parseInt(usageInput);

        } catch (NumberFormatException e) {

            edtUsage.setError(
                    getString(R.string.error_invalid_usage));

            edtUsage.requestFocus();
            return false;
        }

        if (units < 1 || units > 1000) {

            edtUsage.setError(
                    getString(R.string.error_usage_range));

            edtUsage.requestFocus();
            return false;
        }

        edtUsage.setError(null);
        return true;
    }

    // Calculate electricity bill
    private void calculateBill() {

        invalidateCalculation();

        if (!validateInputs()) {
            return;
        }

        calculatedMonth = spinnerMonth.getSelectedItem().toString();

        calculatedUnits = Integer.parseInt(
                edtUsage.getText().toString().trim());

        calculatedRebate = selectedRebate;

        totalCharges = calculateTotalCharges(calculatedUnits);

        finalCost = totalCharges -
                (totalCharges * calculatedRebate / 100.0);

        txtTotalCharges.setText(formatCurrency(totalCharges));
        txtFinalCost.setText(formatCurrency(finalCost));

        isCalculated = true;
        isSaved = false;

        updateSaveButton();

        hideKeyboard();
        edtUsage.clearFocus();

        calculatorView.setFocusableInTouchMode(true);
        calculatorView.requestFocus();
    }

    // Shared electricity tariff calculation
    private double calculateTotalCharges(int units) {

        double charges;

        if (units <= 200) {

            charges = units * 0.218;

        } else if (units <= 300) {

            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return charges;
    }

    // Save calculated bill into SQLite
    private void saveBill() {

        if (!isCalculated) {

            Toast.makeText(
                    this,
                    R.string.error_calculate,
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (isSaved) {
            return;
        }

        if (!isDatabaseReady || databaseHelper == null) {

            Toast.makeText(
                    this,
                    "Database is unavailable.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        try {

            long result = databaseHelper.insertBill(
                    calculatedMonth,
                    calculatedUnits,
                    calculatedRebate,
                    totalCharges,
                    finalCost);

            if (result != -1) {

                isSaved = true;
                updateSaveButton();

                Toast.makeText(
                        this,
                        R.string.success_save,
                        Toast.LENGTH_SHORT).show();

                Log.d(TAG, "Bill saved successfully. ID: " + result);

            } else {

                Toast.makeText(
                        this,
                        R.string.error_save,
                        Toast.LENGTH_SHORT).show();
            }

        } catch (SQLiteException e) {

            Toast.makeText(
                    this,
                    R.string.error_save,
                    Toast.LENGTH_SHORT).show();

            Log.e(TAG, "Unable to save bill.", e);
        }
    }

    // Set up History layout
    private void setupHistory() {

        historyView = getLayoutInflater().inflate(
                R.layout.layout_history,
                contentContainer,
                false);

        listViewBills = historyView.findViewById(R.id.listViewBills);
        emptyHistory = historyView.findViewById(R.id.emptyHistory);
        historyHeader = historyView.findViewById(R.id.historyHeader);
        txtHistoryNotice = historyView.findViewById(R.id.txtHistoryNotice);

        billList = new ArrayList<>();
        billAdapter = new BillAdapter(this, billList);

        listViewBills.setAdapter(billAdapter);

        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Bill bill = billAdapter.getItem(position);
                    showBillDetails(bill);
                });
    }

    // Retrieve saved bills from SQLite
    private void loadBills() {

        billList.clear();

        if (!isDatabaseReady || databaseHelper == null) {
            showHistoryError();
            return;
        }

        try (Cursor cursor = databaseHelper.getAllBills()) {

            int idIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_ID);

            int monthIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_MONTH);

            int unitsIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_UNITS);

            int rebateIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_REBATE);

            int totalIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_TOTAL);

            int finalIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_FINAL);

            while (cursor.moveToNext()) {

                Bill bill = new Bill(
                        cursor.getInt(idIndex),
                        cursor.getString(monthIndex),
                        cursor.getInt(unitsIndex),
                        cursor.getInt(rebateIndex),
                        cursor.getDouble(totalIndex),
                        cursor.getDouble(finalIndex));

                billList.add(bill);
            }

            billAdapter.notifyDataSetChanged();
            updateHistoryState();

            Log.d(TAG, "Total bills loaded: " + billList.size());

        } catch (SQLiteException | IllegalArgumentException e) {

            Log.e(TAG, "Unable to load bill history.", e);
            showHistoryError();
        }
    }

    // Handle History retrieval errors
    private void showHistoryError() {

        billList.clear();
        billAdapter.notifyDataSetChanged();

        listViewBills.setVisibility(View.GONE);
        emptyHistory.setVisibility(View.GONE);
        historyHeader.setVisibility(View.GONE);

        txtHistoryNotice.setText(
                "Unable to load saved bills. Please try again.");

        txtHistoryNotice.setVisibility(View.VISIBLE);

        Toast.makeText(
                this,
                "Unable to load bill history.",
                Toast.LENGTH_SHORT).show();
    }

    // Update History empty state
    private void updateHistoryState() {

        boolean hasBills = !billList.isEmpty();

        listViewBills.setVisibility(
                hasBills ? View.VISIBLE : View.GONE);

        emptyHistory.setVisibility(
                hasBills ? View.GONE : View.VISIBLE);

        historyHeader.setVisibility(
                hasBills ? View.VISIBLE : View.GONE);

        txtHistoryNotice.setText(R.string.notice_history);

        txtHistoryNotice.setVisibility(
                hasBills ? View.VISIBLE : View.GONE);
    }

    // Set up Bill Details layout
    private void setupBillDetails() {

        detailsView = getLayoutInflater().inflate(
                R.layout.layout_details,
                contentContainer,
                false);

        txtDetailsSummaryMonth = detailsView.findViewById(
                R.id.txtDetailsSummaryMonth);

        txtDetailsSummaryCost = detailsView.findViewById(
                R.id.txtDetailsSummaryCost);

        txtDetailsMonth = detailsView.findViewById(R.id.txtDetailsMonth);
        txtDetailsUnits = detailsView.findViewById(R.id.txtDetailsUnits);
        txtDetailsTotal = detailsView.findViewById(R.id.txtDetailsTotal);
        txtDetailsRebate = detailsView.findViewById(R.id.txtDetailsRebate);
        txtDetailsFinal = detailsView.findViewById(R.id.txtDetailsFinal);

        btnPrevious = detailsView.findViewById(R.id.btnPrevious);
        btnEdit = detailsView.findViewById(R.id.btnEdit);
        btnDelete = detailsView.findViewById(R.id.btnDelete);

        btnPrevious.setOnClickListener(v -> showHistory());

        btnEdit.setOnClickListener(v -> {

            if (selectedBill != null) {
                showEditBill(selectedBill);
            }
        });

        btnDelete.setOnClickListener(
                v -> showDeleteConfirmation());
    }

    // Delete Bill confirmation dialog
    private void showDeleteConfirmation() {

        if (selectedBill == null
                || currentPage != PAGE_DETAILS) {

            return;
        }

        final Bill billToDelete = selectedBill;

        AlertDialog deleteDialog =
                new AlertDialog.Builder(this)

                        .setTitle(R.string.delete_title)

                        .setMessage(R.string.delete_message)

                        .setIcon(R.drawable.ic_delete)

                        .setNegativeButton(
                                R.string.btn_cancel,
                                (dialog, which) -> dialog.dismiss())

                        .setPositiveButton(
                                R.string.btn_delete,
                                (dialog, which) ->
                                        deleteSelectedBill(billToDelete))

                        .create();

        deleteDialog.show();

        deleteDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(
                        ContextCompat.getColor(this, R.color.error));

        deleteDialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(
                        ContextCompat.getColor(this, R.color.accent));
    }

    // Delete selected bill from SQLite
    private void deleteSelectedBill(Bill bill) {

        if (bill == null || currentPage != PAGE_DETAILS) {
            return;
        }

        if (selectedBill == null
                || selectedBill.getId() != bill.getId()) {
            return;
        }

        if (!isDatabaseReady || databaseHelper == null) {

            Toast.makeText(
                    this,
                    "Database is unavailable.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int billId = bill.getId();

        btnDelete.setEnabled(false);

        try {

            int rowsDeleted = databaseHelper.deleteBill(billId);

            if (rowsDeleted == 1) {

                Log.d(TAG, "Bill deleted successfully. ID: " + billId);
                Log.d(TAG, "Rows deleted: " + rowsDeleted);

                selectedBill = null;
                editingBill = null;

                hasEditChanges = false;
                isLoadingEditBill = false;

                resetEditCalculation();
                updateEditButton();

                showHistory();

                Toast.makeText(
                        this,
                        R.string.success_delete,
                        Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(
                        this,
                        R.string.error_delete,
                        Toast.LENGTH_SHORT).show();

                Log.e(TAG, "Delete failed. Rows deleted: " + rowsDeleted);

                if (rowsDeleted == 0) {
                    selectedBill = null;
                    showHistory();
                }
            }

        } catch (SQLiteException e) {

            Toast.makeText(
                    this,
                    R.string.error_delete,
                    Toast.LENGTH_SHORT).show();

            Log.e(TAG, "Unable to delete bill ID: " + billId, e);

        } finally {

            btnDelete.setEnabled(true);
        }
    }

    // Display selected Bill Details
    private void showBillDetails(Bill bill) {

        if (bill == null) {
            return;
        }

        selectedBill = bill;

        txtDetailsSummaryMonth.setText(bill.getMonth());

        txtDetailsSummaryCost.setText(
                formatCurrency(bill.getFinalCost()));

        txtDetailsMonth.setText(bill.getMonth());

        txtDetailsUnits.setText(
                getString(R.string.units_format, bill.getUnits()));

        txtDetailsTotal.setText(
                formatCurrency(bill.getTotalCharges()));

        txtDetailsRebate.setText(
                getString(R.string.rebate_format, bill.getRebate()));

        txtDetailsFinal.setText(
                formatCurrency(bill.getFinalCost()));

        if (detailsView.getParent() != contentContainer) {

            contentContainer.removeAllViews();
            contentContainer.addView(detailsView);
        }

        detailsView.scrollTo(0, 0);

        currentPage = PAGE_DETAILS;

        updateNavigation(1);
    }

    // Set up Edit Bill layout
    private void setupEditBill() {

        editView = getLayoutInflater().inflate(
                R.layout.layout_edit,
                contentContainer,
                false);

        spinnerEditMonth = editView.findViewById(R.id.spinnerEditMonth);
        edtEditUsage = editView.findViewById(R.id.edtEditUsage);
        seekBarEditRebate = editView.findViewById(R.id.seekBarEditRebate);

        txtEditRebateValue = editView.findViewById(R.id.txtEditRebateValue);
        txtEditTotalCharges = editView.findViewById(R.id.txtEditTotalCharges);
        txtEditFinalCost = editView.findViewById(R.id.txtEditFinalCost);

        btnEditPrevious = editView.findViewById(R.id.btnEditPrevious);
        btnEditCalculate = editView.findViewById(R.id.btnEditCalculate);
        btnEditCancel = editView.findViewById(R.id.btnEditCancel);
        btnUpdateBill = editView.findViewById(R.id.btnUpdateBill);

        setupEditMonthSpinner();
        setupEditRebateSeekBar();
        setupEditInputListeners();

        btnEditPrevious.setOnClickListener(
                v -> requestLeaveEdit(
                        () -> showBillDetails(selectedBill)));

        btnEditCancel.setOnClickListener(
                v -> requestLeaveEdit(
                        () -> showBillDetails(selectedBill)));

        btnEditCalculate.setOnClickListener(
                v -> calculateEditedBill());

        btnUpdateBill.setOnClickListener(
                v -> updateEditedBill());

        updateEditButton();
    }

    // Set up Edit Bill month Spinner
    private void setupEditMonthSpinner() {

        ArrayAdapter<CharSequence> monthAdapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.billing_months,
                        R.layout.item_spinner_month);

        monthAdapter.setDropDownViewResource(
                R.layout.item_spinner_dropdown);

        spinnerEditMonth.setAdapter(monthAdapter);
        spinnerEditMonth.setSelection(0);
    }

    // Set up Edit Bill rebate slider
    private void setupEditRebateSeekBar() {

        seekBarEditRebate.setMax(5);

        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        selectedEditRebate = progress;

                        txtEditRebateValue.setText(
                                getString(
                                        R.string.rebate_format,
                                        selectedEditRebate));

                        detectEditChanges();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });
    }

    // Detect Edit Bill input changes
    private void setupEditInputListeners() {

        spinnerEditMonth.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        detectEditChanges();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {

                        detectEditChanges();
                    }
                });

        edtEditUsage.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                edtEditUsage.setError(null);
                detectEditChanges();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // Display Edit Bill page
    private void showEditBill(Bill bill) {

        if (bill == null) {
            return;
        }

        editingBill = bill;

        isLoadingEditBill = true;

        resetEditCalculation();

        String[] months = getResources()
                .getStringArray(R.array.billing_months);

        int monthPosition = 0;

        for (int i = 0; i < months.length; i++) {

            if (months[i].equals(bill.getMonth())) {
                monthPosition = i;
                break;
            }
        }

        spinnerEditMonth.setSelection(monthPosition);

        edtEditUsage.setText(String.valueOf(bill.getUnits()));
        edtEditUsage.setError(null);

        selectedEditRebate = bill.getRebate();

        seekBarEditRebate.setProgress(selectedEditRebate);

        txtEditRebateValue.setText(
                getString(R.string.rebate_format, selectedEditRebate));

        txtEditTotalCharges.setText(
                formatCurrency(bill.getTotalCharges()));

        txtEditFinalCost.setText(
                formatCurrency(bill.getFinalCost()));

        hasEditChanges = false;

        updateEditButton();

        isLoadingEditBill = false;

        if (editView.getParent() != contentContainer) {

            contentContainer.removeAllViews();
            contentContainer.addView(editView);
        }

        currentPage = PAGE_EDIT;

        edtEditUsage.clearFocus();

        editView.setFocusableInTouchMode(true);
        editView.requestFocus();

        editView.scrollTo(0, 0);

        updateNavigation(1);

        Log.d(TAG, "Editing bill ID: " + editingBill.getId());
    }

    // Detect changes in Edit Bill
    private void detectEditChanges() {

        if (isLoadingEditBill
                || editingBill == null
                || currentPage != PAGE_EDIT) {

            return;
        }

        Object selectedMonthItem =
                spinnerEditMonth.getSelectedItem();

        String month = selectedMonthItem == null
                ? ""
                : selectedMonthItem.toString();

        String usage = edtEditUsage.getText().toString().trim();

        boolean monthChanged =
                !month.equals(editingBill.getMonth());

        boolean usageChanged =
                !usage.equals(String.valueOf(editingBill.getUnits()));

        boolean rebateChanged =
                selectedEditRebate != editingBill.getRebate();

        hasEditChanges = monthChanged
                || usageChanged
                || rebateChanged;

        boolean matchesCalculation =
                isEditCalculated
                        && month.equals(editCalculatedMonth)
                        && usage.equals(String.valueOf(editCalculatedUnits))
                        && selectedEditRebate == editCalculatedRebate;

        if (matchesCalculation) {

            updateEditButton();
            return;
        }

        resetEditCalculation();

        if (hasEditChanges) {

            txtEditTotalCharges.setText(R.string.default_amount);
            txtEditFinalCost.setText(R.string.default_amount);

        } else {

            txtEditTotalCharges.setText(
                    formatCurrency(editingBill.getTotalCharges()));

            txtEditFinalCost.setText(
                    formatCurrency(editingBill.getFinalCost()));
        }

        updateEditButton();
    }

    // Validate Edit Bill inputs
    private boolean validateEditInputs() {

        if (editingBill == null) {
            return false;
        }

        if (spinnerEditMonth.getSelectedItemPosition() <= 0) {

            Toast.makeText(
                    this,
                    R.string.error_month,
                    Toast.LENGTH_SHORT).show();

            spinnerEditMonth.requestFocus();
            return false;
        }

        String usageInput = edtEditUsage.getText().toString().trim();

        if (usageInput.isEmpty()) {

            edtEditUsage.setError(
                    getString(R.string.error_empty_usage));

            edtEditUsage.requestFocus();
            return false;
        }

        int units;

        try {

            units = Integer.parseInt(usageInput);

        } catch (NumberFormatException e) {

            edtEditUsage.setError(
                    getString(R.string.error_invalid_usage));

            edtEditUsage.requestFocus();
            return false;
        }

        if (units < 1 || units > 1000) {

            edtEditUsage.setError(
                    getString(R.string.error_usage_range));

            edtEditUsage.requestFocus();
            return false;
        }

        if (selectedEditRebate < 0 || selectedEditRebate > 5) {

            Toast.makeText(
                    this,
                    "Rebate must be between 0% and 5%.",
                    Toast.LENGTH_SHORT).show();

            return false;
        }

        edtEditUsage.setError(null);
        return true;
    }

    // Recalculate edited electricity bill
    private void calculateEditedBill() {

        if (currentPage != PAGE_EDIT || editingBill == null) {
            return;
        }

        resetEditCalculation();

        txtEditTotalCharges.setText(R.string.default_amount);
        txtEditFinalCost.setText(R.string.default_amount);

        if (!validateEditInputs()) {

            updateEditButton();
            return;
        }

        editCalculatedMonth =
                spinnerEditMonth.getSelectedItem().toString();

        editCalculatedUnits = Integer.parseInt(
                edtEditUsage.getText().toString().trim());

        editCalculatedRebate = selectedEditRebate;

        isLoadingEditBill = true;

        edtEditUsage.setText(String.valueOf(editCalculatedUnits));

        isLoadingEditBill = false;

        editTotalCharges = calculateTotalCharges(editCalculatedUnits);

        editFinalCost = editTotalCharges -
                (editTotalCharges * editCalculatedRebate / 100.0);

        txtEditTotalCharges.setText(formatCurrency(editTotalCharges));
        txtEditFinalCost.setText(formatCurrency(editFinalCost));

        isEditCalculated = true;

        hasEditChanges =
                !editCalculatedMonth.equals(editingBill.getMonth())
                        || editCalculatedUnits != editingBill.getUnits()
                        || editCalculatedRebate != editingBill.getRebate();

        updateEditButton();

        hideKeyboard();

        edtEditUsage.clearFocus();

        editView.setFocusableInTouchMode(true);
        editView.requestFocus();

        Log.d(TAG, "Edited bill calculated. ID: " + editingBill.getId());
    }

    // Reset Edit Bill calculation state
    private void resetEditCalculation() {

        isEditCalculated = false;

        editCalculatedMonth = "";
        editCalculatedUnits = 0;
        editCalculatedRebate = 0;

        editTotalCharges = 0.0;
        editFinalCost = 0.0;
    }

    // Control Update Bill button
    private void updateEditButton() {

        boolean canUpdate =
                editingBill != null
                        && hasEditChanges
                        && isEditCalculated
                        && isDatabaseReady;

        btnUpdateBill.setEnabled(canUpdate);

        btnUpdateBill.setAlpha(canUpdate ? 1.0f : 0.5f);
    }

    // Update existing bill in SQLite
    private void updateEditedBill() {

        if (currentPage != PAGE_EDIT || editingBill == null) {
            return;
        }

        detectEditChanges();

        if (!validateEditInputs()) {
            return;
        }

        if (!isEditCalculated) {

            Toast.makeText(
                    this,
                    R.string.error_calculate,
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (!hasEditChanges) {

            Toast.makeText(
                    this,
                    "No changes to update.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (!isDatabaseReady || databaseHelper == null) {

            Toast.makeText(
                    this,
                    "Database is unavailable.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int billId = editingBill.getId();

        Bill updatedBill = new Bill(
                billId,
                editCalculatedMonth,
                editCalculatedUnits,
                editCalculatedRebate,
                editTotalCharges,
                editFinalCost);

        btnUpdateBill.setEnabled(false);
        btnUpdateBill.setAlpha(0.5f);

        try {

            int rowsUpdated = databaseHelper.updateBill(
                    billId,
                    editCalculatedMonth,
                    editCalculatedUnits,
                    editCalculatedRebate,
                    editTotalCharges,
                    editFinalCost);

            if (rowsUpdated == 1) {

                Log.d(TAG, "Bill updated successfully. ID: " + billId);

                leaveEditPage(
                        () -> showBillDetails(updatedBill));

                Toast.makeText(
                        this,
                        R.string.success_update,
                        Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(
                        this,
                        R.string.error_update,
                        Toast.LENGTH_SHORT).show();

                Log.e(TAG, "Update failed. Rows updated: " + rowsUpdated);

                updateEditButton();
            }

        } catch (SQLiteException e) {

            Toast.makeText(
                    this,
                    R.string.error_update,
                    Toast.LENGTH_SHORT).show();

            Log.e(TAG, "Unable to update bill ID: " + billId, e);

            updateEditButton();
        }
    }

    // Handle leaving Edit Bill
    private void requestLeaveEdit(Runnable navigationAction) {

        if (currentPage != PAGE_EDIT) {

            navigationAction.run();
            return;
        }

        detectEditChanges();

        if (!hasEditChanges) {

            leaveEditPage(navigationAction);
            return;
        }

        new AlertDialog.Builder(this)

                .setTitle(R.string.discard_title)

                .setMessage(R.string.discard_message)

                .setNegativeButton(
                        R.string.btn_continue_editing,
                        (dialog, which) -> dialog.dismiss())

                .setPositiveButton(
                        R.string.btn_discard,
                        (dialog, which) ->
                                leaveEditPage(navigationAction))

                .show();
    }

    // Clear editing state and navigate
    private void leaveEditPage(Runnable navigationAction) {

        hideKeyboard();

        hasEditChanges = false;
        isLoadingEditBill = false;

        resetEditCalculation();

        editingBill = null;

        updateEditButton();

        navigationAction.run();
    }

    // Format currency
    private String formatCurrency(double amount) {

        return String.format(Locale.US, "RM %.2f", amount);
    }

    // Clear outdated Calculator results
    private void invalidateCalculation() {

        isCalculated = false;
        isSaved = false;

        calculatedMonth = "";
        calculatedUnits = 0;
        calculatedRebate = 0;

        totalCharges = 0.0;
        finalCost = 0.0;

        txtTotalCharges.setText(R.string.default_amount);
        txtFinalCost.setText(R.string.default_amount);

        updateSaveButton();
    }

    // Control Save Bill button
    private void updateSaveButton() {

        boolean canSave =
                isCalculated && isDatabaseReady && !isSaved;

        btnSave.setEnabled(canSave);
        btnSave.setAlpha(canSave ? 1.0f : 0.5f);
    }

    // Reset Calculator
    private void resetCalculator() {

        spinnerMonth.setSelection(0);

        edtUsage.setText("");
        edtUsage.setError(null);

        seekBarRebate.setProgress(0);

        selectedRebate = 0;

        txtRebateValue.setText(R.string.default_rebate);

        invalidateCalculation();

        hideKeyboard();

        edtUsage.clearFocus();

        calculatorView.setFocusableInTouchMode(true);
        calculatorView.requestFocus();
    }

    // Hide keyboard
    private void hideKeyboard() {

        InputMethodManager inputMethodManager =
                (InputMethodManager) getSystemService(
                        Context.INPUT_METHOD_SERVICE);

        View focusedView = getCurrentFocus();

        if (inputMethodManager != null && focusedView != null) {

            inputMethodManager.hideSoftInputFromWindow(
                    focusedView.getWindowToken(), 0);
        }
    }

    // Display Calculator page
    private void showCalculator() {

        if (calculatorView.getParent() != contentContainer) {

            contentContainer.removeAllViews();
            contentContainer.addView(calculatorView);
        }

        currentPage = PAGE_CALCULATOR;

        updateNavigation(0);
    }

    // Display History page
    private void showHistory() {

        hideKeyboard();

        if (historyView.getParent() != contentContainer) {

            contentContainer.removeAllViews();
            contentContainer.addView(historyView);
        }

        loadBills();

        currentPage = PAGE_HISTORY;

        updateNavigation(1);
    }

    // Display About page
    private void showAbout() {

        hideKeyboard();

        View aboutView = getLayoutInflater().inflate(
                R.layout.layout_about,
                contentContainer,
                false);

        contentContainer.removeAllViews();
        contentContainer.addView(aboutView);

        currentPage = PAGE_ABOUT;

        updateNavigation(2);
    }

    // Update selected navigation item
    private void updateNavigation(int selectedPage) {

        // Hide watt2k title bar on About page only
        boolean isAboutPage = selectedPage == PAGE_ABOUT;

        titleBar.setVisibility(
                isAboutPage ? View.GONE : View.VISIBLE);

        titleBarDivider.setVisibility(
                isAboutPage ? View.GONE : View.VISIBLE);

        // Update bottom navigation styles
        setNavStyle(
                bgNavCalculator,
                iconCalculator,
                txtNavCalculator,
                selectedPage == 0);

        setNavStyle(
                bgNavHistory,
                iconHistory,
                txtNavHistory,
                selectedPage == 1);

        setNavStyle(
                bgNavAbout,
                iconAbout,
                txtNavAbout,
                selectedPage == 2);

        navCalculator.setSelected(selectedPage == 0);
        navHistory.setSelected(selectedPage == 1);
        navAbout.setSelected(selectedPage == 2);
    }

    // Apply navigation style
    private void setNavStyle(
            FrameLayout background,
            ImageView icon,
            TextView label,
            boolean isSelected) {

        if (isSelected) {

            background.setBackgroundResource(R.drawable.bg_nav_selected);

            icon.setColorFilter(
                    ContextCompat.getColor(this, R.color.primary));

            label.setTextColor(
                    ContextCompat.getColor(this, R.color.text_primary));

            label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        } else {

            background.setBackgroundColor(Color.TRANSPARENT);

            icon.setColorFilter(
                    ContextCompat.getColor(this, R.color.nav_unselected));

            label.setTextColor(
                    ContextCompat.getColor(this, R.color.nav_unselected));

            label.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        }
    }

    // Close database
    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}