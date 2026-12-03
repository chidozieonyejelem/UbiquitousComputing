package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class SurveyBuilderActivity extends AppCompatActivity {

    private String eventId;
    private ArrayList<String> questions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_survey_builder);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        eventId = intent.getStringExtra("event_id");
    }

    public void onAddQuestionClick(View view) {
        EditText editQuestion = findViewById(R.id.editQuestion);
        String question = editQuestion.getText().toString().trim();

        if (question.isEmpty()) {
            editQuestion.setError("Please enter a question");
        } else {
            questions.add(question);
            editQuestion.setText("");
            Toast.makeText(this, "Question " + questions.size() + " added", Toast.LENGTH_SHORT).show();
        }
    }

    public void onSaveSurveyClick(View view) {
        if (questions.isEmpty()) {
            Toast.makeText(this, "Please add at least one question", Toast.LENGTH_SHORT).show();
        } else {
            FirebaseDatabase.getInstance().getReference()
                    .child("surveys").child(eventId).child("questions").setValue(questions);
            Toast.makeText(this, "Survey saved", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
