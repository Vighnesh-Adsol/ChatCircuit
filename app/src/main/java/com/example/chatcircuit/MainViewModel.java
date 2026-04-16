package com.example.chatcircuit;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.mediapipe.tasks.genai.llminference.LlmInference;

public class MainViewModel extends AndroidViewModel {

    private static final String PREFS_NAME = "chat_circuit_prefs";
    private static final String KEY_MODEL_URI = "model_uri";
    private static final String CACHE_MODEL_NAME = "imported_model.bin";

    private final MutableLiveData<UiState> uiState = new MutableLiveData<>(new UiState.Loading());
    private final LiveData<List<ChatHistory>> allChatHistory;
    private final ChatHistoryDao chatHistoryDao;
    private final SharedPreferences sharedPreferences;
    private final ModelRepository modelRepository = new ModelRepository();
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    private List<ChatMessage> chatHistory = new ArrayList<>();
    private Long currentChatId;

    public MainViewModel(@NonNull Application application) {
        super(application);
        chatHistoryDao = AppDatabase.getDatabase(application).chatHistoryDao();
        allChatHistory = chatHistoryDao.getAll();
        sharedPreferences = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        String savedUriString = sharedPreferences.getString(KEY_MODEL_URI, null);
        if (savedUriString == null) {
            uiState.setValue(new UiState.ModelNotSelected());
        } else {
            ioExecutor.execute(() -> initializeModelFromUri(Uri.parse(savedUriString)));
        }
    }

    @NonNull
    public LiveData<UiState> getUiState() {
        return uiState;
    }

    @NonNull
    public LiveData<List<ChatHistory>> getAllChatHistory() {
        return allChatHistory;
    }

    public void initializeModelFromUri(@NonNull Uri uri) {
        ioExecutor.execute(() -> {
            uiState.postValue(new UiState.Loading());
            try {
                File modelFile = new File(getApplication().getCacheDir(), CACHE_MODEL_NAME);
                if (!modelFile.exists() || modelFile.length() == 0L) {
                    InputStream inputStream = getApplication().getContentResolver().openInputStream(uri);
                    if (inputStream == null) {
                        throw new Exception("Could not open input stream for URI");
                    }
                    try (InputStream in = inputStream; FileOutputStream out = new FileOutputStream(modelFile)) {
                        byte[] buffer = new byte[8192];
                        int n;
                        while ((n = in.read(buffer)) != -1) {
                            out.write(buffer, 0, n);
                        }
                    }
                }

                LlmInference inference = modelRepository.getOrLoad(getApplication(), modelFile.getAbsolutePath());
                if (inference == null) {
                    uiState.postValue(new UiState.Error("Error loading model"));
                    return;
                }

                sharedPreferences.edit().putString(KEY_MODEL_URI, uri.toString()).apply();
                uiState.postValue(new UiState.Ready(new ArrayList<>(chatHistory)));
            } catch (Throwable e) {
                e.printStackTrace();
                uiState.postValue(new UiState.Error("Error loading model: " + e.getMessage()));
            }
        });
    }

    public void generateResponse(@NonNull String prompt) {
        ioExecutor.execute(() -> {
            LlmInference inference = modelRepository.getOrLoad(getApplication(), null);
            if (inference == null) {
                File cacheModel = new File(getApplication().getCacheDir(), CACHE_MODEL_NAME);
                if (cacheModel.exists() && cacheModel.length() > 0) {
                    inference = modelRepository.getOrLoad(getApplication(), cacheModel.getAbsolutePath());
                }
            }
            if (inference == null) {
                uiState.postValue(new UiState.ModelNotSelected());
                return;
            }

            try {
                chatHistory.add(new ChatMessage(prompt, MessageAuthor.USER));
                uiState.postValue(new UiState.Ready(new ArrayList<>(chatHistory)));

                String response = inference.generateResponse(prompt);

                chatHistory.add(new ChatMessage(response, MessageAuthor.AI));
                uiState.postValue(new UiState.Ready(new ArrayList<>(chatHistory)));

                Long id = currentChatId;
                if (id == null) {
                    ChatHistory newChat = new ChatHistory(prompt, new ArrayList<>(chatHistory));
                    long newId = chatHistoryDao.insert(newChat);
                    currentChatId = newId;
                } else {
                    ChatHistory existingChat = chatHistoryDao.getChatHistoryById(id);
                    if (existingChat != null) {
                        ChatHistory updated = new ChatHistory(
                                existingChat.getId(),
                                existingChat.getTitle(),
                                new ArrayList<>(chatHistory),
                                existingChat.getTimestamp()
                        );
                        chatHistoryDao.update(updated);
                    }
                }
            } catch (Exception e) {
                uiState.postValue(new UiState.Error("Error generating response: " + e.getMessage()));
            }
        });
    }

    public void newChat() {
        chatHistory.clear();
        currentChatId = null;
        uiState.postValue(new UiState.Ready(new ArrayList<>(chatHistory)));
    }

    public void loadChatHistory(long id) {
        ioExecutor.execute(() -> {
            try {
                ChatHistory history = chatHistoryDao.getChatHistoryById(id);
                if (history != null) {
                    chatHistory = new ArrayList<>(history.getMessages());
                    currentChatId = id;
                    uiState.postValue(new UiState.Ready(new ArrayList<>(chatHistory)));
                }
            } catch (Exception e) {
                uiState.postValue(new UiState.Error("Error loading chat history: " + e.getMessage()));
            }
        });
    }

    public void deleteChatHistory(long id) {
        ioExecutor.execute(() -> {
            chatHistoryDao.delete(id);
            if (currentChatId != null && currentChatId == id) {
                newChat();
            }
        });
    }

    public void deleteAllChatHistory() {
        ioExecutor.execute(() -> {
            chatHistoryDao.deleteAll();
            newChat();
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        modelRepository.release();
        ioExecutor.shutdown();
    }
}
