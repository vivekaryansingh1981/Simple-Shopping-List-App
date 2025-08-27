package com.example.shoppinglist;

import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.*;

public class MainActivity extends AppCompatActivity implements ShoppingAdapter.Callbacks {

    private RecyclerView recyclerView;
    private ShoppingAdapter adapter;
    private List<ShoppingItem> items;
    private FloatingActionButton fab;
    private SharedPreferences prefs;
    private static final String PREFS = "shopping_prefs";
    private static final String KEY_LIST = "shopping_list";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        recyclerView = findViewById(R.id.recyclerView);
        fab = findViewById(R.id.fabAdd);

        items = loadList();
        adapter = new ShoppingAdapter(this, items, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add item");

        View view = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, null);
        final EditText inputName = new EditText(this);
        inputName.setHint("Item name");
        inputName.setInputType(InputType.TYPE_CLASS_TEXT);
        final EditText inputQty = new EditText(this);
        inputQty.setHint("Quantity (optional)");
        inputQty.setInputType(InputType.TYPE_CLASS_NUMBER);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 0);
        layout.addView(inputName);
        layout.addView(inputQty);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            int qty = 0;
            if (!inputQty.getText().toString().trim().isEmpty()) {
                try { qty = Integer.parseInt(inputQty.getText().toString().trim()); } catch (NumberFormatException ignored) {}
            }
            if (name.isEmpty()) {
                Toast.makeText(MainActivity.this, "Enter item name", Toast.LENGTH_SHORT).show();
            } else {
                items.add(0, new ShoppingItem(name, qty, false));
                adapter.notifyItemInserted(0);
                recyclerView.scrollToPosition(0);
                saveList();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    // Persistence: save/load list as JSON in SharedPreferences
    private void saveList() {
        Gson gson = new Gson();
        String json = gson.toJson(items);
        prefs.edit().putString(KEY_LIST, json).apply();
    }

    private List<ShoppingItem> loadList() {
        String json = prefs.getString(KEY_LIST, null);
        if (json == null) return new ArrayList<>();
        Gson gson = new Gson();
        Type type = new TypeToken<List<ShoppingItem>>() {}.getType();
        List<ShoppingItem> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }

    // Adapter callbacks
    @Override
    public void onDelete(int position) {
        items.remove(position);
        adapter.notifyItemRemoved(position);
        saveList();
    }

    @Override
    public void onToggleDone(int position, boolean done) {
        ShoppingItem it = items.get(position);
        it.setDone(done);
        adapter.notifyItemChanged(position);
        saveList();
    }
}
