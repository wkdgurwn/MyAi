package com.portfolio.school;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.common.util.concurrent.ListenableFuture;
import com.portfolio.school.adapter.GeminiAdapter;
import com.portfolio.school.model.DataResponse;

import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText editText;
    private FloatingActionButton button;
    private ImageView imageView;
    private RecyclerView recyclerView;
    private Bitmap bitmap = null;
    private Uri imageUri = null;
    private ArrayList<DataResponse> responseData = new ArrayList<>();
    private GeminiAdapter adapter;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    try {
                        bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                        imageView.setImageURI(uri);

                    } catch (IOException e) {
                        Log.e("PhotoPicker", "Error getting bitmap from URI", e);
                    }
                } else {
                    Log.d("PhotoPicker", "No media selected");
                }
            });


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editText = findViewById(R.id.ask_edit_text);
        button = findViewById(R.id.ask_button);
        imageView = findViewById(R.id.select_iv);
        recyclerView = findViewById(R.id.recycler_view_id);

        adapter = new GeminiAdapter(this, responseData);
        recyclerView.setAdapter(adapter);

        imageView.setOnClickListener(v ->
                pickMedia.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));


        button.setOnClickListener(v -> {
            String prompt = editText.getText().toString();
            if (!prompt.isEmpty()) {

                editText.setText("");

                responseData.add(new DataResponse(0, prompt, imageUri != null ? imageUri.toString() : ""));
                adapter.notifyItemInserted(responseData.size() - 1);
                recyclerView.scrollToPosition(responseData.size() - 1); // Scroll to the new message


                new Thread(() -> {
                    try {
                        GenerativeModel gm = new GenerativeModel(
                                "gemini-2.5-flash",
                                getString(R.string.api_key)
                        );

                        GenerativeModelFutures model = GenerativeModelFutures.from(gm);

                        Content.Builder contentBuilder = new Content.Builder();
                        if (bitmap != null) {
                            contentBuilder.addImage(bitmap);
                        }
                        contentBuilder.addText(prompt);
                        Content content = contentBuilder.build();

                        ListenableFuture<GenerateContentResponse> responseFuture = model.generateContent(content);

                        GenerateContentResponse response = responseFuture.get();

                        String resultText = response.getText();

                        // Switch back to the main thread to update the UI
                        runOnUiThread(() -> {
                            responseData.add(new DataResponse(1, resultText, ""));
                            adapter.notifyItemInserted(responseData.size() - 1);
                            recyclerView.scrollToPosition(responseData.size() - 1);


                            bitmap = null;
                            imageUri = null;
                            imageView.setImageURI(null);
                        });

                    } catch (Exception e) {
                        Log.e("GeminiAPI", "Error generating content", e);

                        runOnUiThread(() -> {
                            responseData.add(new DataResponse(1, "Error: " + e.getMessage(), ""));
                            adapter.notifyItemInserted(responseData.size() - 1);
                            recyclerView.scrollToPosition(responseData.size() - 1);
                        });
                    }
                }).start();
            }
        });
    }
}
