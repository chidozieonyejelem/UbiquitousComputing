package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class SurveyActivity extends AppCompatActivity {

    private String eventId;
    private ArrayList<String> questions = new ArrayList<>();
    private ArrayList<String> answers = new ArrayList<>();
    private int position = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_survey);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        eventId = intent.getStringExtra("event_id");

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("surveys").child(eventId).child("questions");
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    questions.add(snapshot.getValue(String.class));
                }
                showQuestion();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }

    private void showQuestion() {
        if (position < questions.size()) {
            TextView textQuestion = findViewById(R.id.textQuestion);
            textQuestion.setText(questions.get(position));
        }
    }

    public void onNextClick(View view) {
        if (questions.isEmpty()) {
            return;
        }

        EditText editAnswer = findViewById(R.id.editAnswer);
        String answer = editAnswer.getText().toString().trim();

        if (answer.isEmpty()) {
            editAnswer.setError("Please enter an answer");
            return;
        }

        answers.add(answer);
        editAnswer.setText("");
        position++;

        if (position < questions.size()) {
            showQuestion();
        } else {
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseDatabase.getInstance().getReference()
                    .child("surveyResponses").child(eventId).child(uid).child("answers").setValue(answers);
            Toast.makeText(this, "Thank you for your feedback", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
