package com.example.chatcircuit;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatcircuit.databinding.ActivityMainBinding;

import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private ChatHistoryAdapter chatHistoryAdapter;

    private final ActivityResultLauncher<Intent> speechRecognizerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    List<String> results = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (results != null && !results.isEmpty()) {
                        binding.appBarMain.contentMain.promptInput.setText(results.get(0));
                    }
                }
            });

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startSpeechToText();
                } else {
                    Toast.makeText(this, "Permission to record audio is required for voice input.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> modelSelectorLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    viewModel.initializeModelFromUri(result.getData().getData());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(MainViewModel.class);

        setSupportActionBar(binding.appBarMain.toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                binding.appBarMain.toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });

        setupNavDrawer();
        setupChatUi();
        observeViewModel();

        binding.appBarMain.contentMain.selectModelButton.setOnClickListener(v -> launchModelPicker());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_toolbar, menu);
        MenuItem changeModel = menu.findItem(R.id.action_change_model);
        if (changeModel != null && changeModel.getActionView() != null) {
            changeModel.getActionView().setOnClickListener(v -> launchModelPicker());
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_change_model) {
            launchModelPicker();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void launchModelPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        modelSelectorLauncher.launch(intent);
    }

    private void setupNavDrawer() {
        chatHistoryAdapter = new ChatHistoryAdapter(
                chatHistory -> {
                    viewModel.loadChatHistory(chatHistory.getId());
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                },
                this::showDeleteConfirmationDialog);

        RecyclerView list = binding.chatHistoryList;
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(chatHistoryAdapter);

        binding.navView.findViewById(R.id.nav_new_chat).setOnClickListener(v -> {
            viewModel.newChat();
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        });

        binding.navView.findViewById(R.id.nav_clear_history).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Clear All History")
                    .setMessage("Are you sure you want to delete all chat sessions?")
                    .setPositiveButton("Delete All", (dialog, which) -> viewModel.deleteAllChatHistory())
                    .setNegativeButton("Cancel", null)
                    .show();
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        });
    }

    private void setupChatUi() {
        binding.appBarMain.contentMain.sendPromptButton.setOnClickListener(v -> {
            String prompt = binding.appBarMain.contentMain.promptInput.getText().toString();
            if (!prompt.isEmpty()) {
                binding.appBarMain.contentMain.promptInput.getText().clear();
                viewModel.generateResponse(prompt);
            }
        });

        binding.appBarMain.contentMain.voiceInputButton.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startSpeechToText();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });
    }

    private void observeViewModel() {
        viewModel.getUiState().observe(this, state -> {
            if (state == null) {
                return;
            }
            if (state instanceof UiState.Loading) {
                binding.appBarMain.contentMain.loadingText.setVisibility(View.VISIBLE);
                binding.appBarMain.contentMain.chatHistory.setVisibility(View.GONE);
                binding.appBarMain.contentMain.inputBar.setVisibility(View.GONE);
                binding.appBarMain.contentMain.selectModelButton.setVisibility(View.GONE);
            } else if (state instanceof UiState.ModelNotSelected) {
                binding.appBarMain.contentMain.loadingText.setVisibility(View.GONE);
                binding.appBarMain.contentMain.chatHistory.setVisibility(View.GONE);
                binding.appBarMain.contentMain.inputBar.setVisibility(View.GONE);
                binding.appBarMain.contentMain.selectModelButton.setVisibility(View.VISIBLE);
            } else if (state instanceof UiState.Ready) {
                UiState.Ready ready = (UiState.Ready) state;
                binding.appBarMain.contentMain.loadingText.setVisibility(View.GONE);
                binding.appBarMain.contentMain.chatHistory.setVisibility(View.VISIBLE);
                binding.appBarMain.contentMain.inputBar.setVisibility(View.VISIBLE);
                binding.appBarMain.contentMain.selectModelButton.setVisibility(View.GONE);

                ChatAdapter chatAdapter = new ChatAdapter(ready.getMessages());
                binding.appBarMain.contentMain.chatHistory.setAdapter(chatAdapter);
                binding.appBarMain.contentMain.chatHistory.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                if (!ready.getMessages().isEmpty()) {
                    binding.appBarMain.contentMain.chatHistory.scrollToPosition(ready.getMessages().size() - 1);
                }
            } else if (state instanceof UiState.Error) {
                UiState.Error error = (UiState.Error) state;
                binding.appBarMain.contentMain.loadingText.setText(error.getMessage());
                binding.appBarMain.contentMain.loadingText.setVisibility(View.VISIBLE);
                binding.appBarMain.contentMain.chatHistory.setVisibility(View.GONE);
                binding.appBarMain.contentMain.inputBar.setVisibility(View.GONE);
                binding.appBarMain.contentMain.selectModelButton.setVisibility(View.GONE);
            }
        });

        viewModel.getAllChatHistory().observe(this, sessions -> {
            if (sessions != null) {
                chatHistoryAdapter.submitList(sessions);
            }
        });
    }

    private void showDeleteConfirmationDialog(@NonNull ChatHistory chat) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Chat")
                .setMessage("Are you sure you want to delete this chat session?")
                .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteChatHistory(chat.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startSpeechToText() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...");
        try {
            speechRecognizerLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition is not available on this device.", Toast.LENGTH_SHORT).show();
        }
    }
}
