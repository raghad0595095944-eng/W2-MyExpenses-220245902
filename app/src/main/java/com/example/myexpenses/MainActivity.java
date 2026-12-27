package com.example.myexpenses;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.myexpenses.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ExpenseDatabase db;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = ExpenseDatabase.getDatabase(this);

        adapter = new CategoryAdapter(new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onClick(CategoryTotal category) {
                Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
                intent.putExtra("category_id", category.id);
                intent.putExtra("category_name", category.name);
                startActivity(intent);
            }

            @Override
            public void onLongClick(CategoryTotal category) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("حذف التصنيف")
                        .setMessage("حذف " + category.name + " وكل مصاريفه؟")
                        .setPositiveButton("حذف", (dialog, which) -> {
                            Category item = new Category(category.name, category.budget);
                            item.id = category.id;
                            ExpenseDatabase.databaseWriteExecutor.execute(() -> db.categoryDao().delete(item));
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
            }
        });

        binding.recyclerCategories.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerCategories.setAdapter(adapter);

        db.categoryDao().getCategoriesWithTotal().observe(this, categories -> {
            adapter.setCategories(categories);

            double total = 0;
            for (CategoryTotal item : categories) {
                total += item.total;
            }
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Total: " + total);
            }
        });

        binding.btnAddCategory.setOnClickListener(v -> {
            String name = binding.etCategoryName.getText().toString().trim();
            String budgetText = binding.etCategoryBudget.getText().toString().trim();

            if (name.isEmpty() || budgetText.isEmpty()) {
                Toast.makeText(this, "أدخل الاسم والميزانية", Toast.LENGTH_SHORT).show();
                return;
            }

            double budget;
            try {
                budget = Double.parseDouble(budgetText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "أدخل رقم صحيح", Toast.LENGTH_SHORT).show();
                return;
            }

            Category category = new Category(name, budget);
            ExpenseDatabase.databaseWriteExecutor.execute(() -> db.categoryDao().insert(category));

            binding.etCategoryName.getText().clear();
            binding.etCategoryBudget.getText().clear();
        });
    }
}