package com.example.myexpenses;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.myexpenses.databinding.ActivityExpensesBinding;

public class ExpensesActivity extends AppCompatActivity {

    private ActivityExpensesBinding binding;
    private ExpenseDatabase db;
    private ExpenseAdapter adapter;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpensesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryId = getIntent().getIntExtra("category_id", -1);
        String categoryName = getIntent().getStringExtra("category_name");

        if (getSupportActionBar() != null && categoryName != null) {
            getSupportActionBar().setTitle(categoryName);
        }

        db = ExpenseDatabase.getDatabase(this);

        adapter = new ExpenseAdapter(expense -> {
            new AlertDialog.Builder(ExpensesActivity.this)
                    .setTitle("حذف المصروف")
                    .setMessage("حذف " + expense.title + "؟")
                    .setPositiveButton("حذف", (dialog, which) ->
                            ExpenseDatabase.databaseWriteExecutor.execute(() -> db.expenseDao().delete(expense))
                    )
                    .setNegativeButton("إلغاء", null)
                    .show();
        });

        binding.recyclerExpenses.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerExpenses.setAdapter(adapter);

        db.expenseDao().getByCategory(categoryId).observe(this, expenses -> {
            adapter.setExpenses(expenses);
        });

        binding.btnAddExpense.setOnClickListener(v -> {
            String title = binding.etExpenseTitle.getText().toString().trim();
            String amountText = binding.etExpenseAmount.getText().toString().trim();

            if (title.isEmpty() || amountText.isEmpty()) {
                Toast.makeText(this, "أدخل الوصف والمبلغ", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "أدخل مبلغ صحيح", Toast.LENGTH_SHORT).show();
                return;
            }

            if (categoryId == -1) {
                Toast.makeText(this, "التصنيف غير موجود", Toast.LENGTH_SHORT).show();
                return;
            }

            Expense expense = new Expense(categoryId, title, amount, System.currentTimeMillis());
            ExpenseDatabase.databaseWriteExecutor.execute(() -> db.expenseDao().insert(expense));

            binding.etExpenseTitle.getText().clear();
            binding.etExpenseAmount.getText().clear();
        });
    }
}
