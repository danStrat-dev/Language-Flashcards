package com.example.languageflashcards;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.util.ArrayList;

public class PracActivity extends AppCompatActivity {
    private Deck deck;
    private byte language;
    private String DECKFILENAME;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prac);
        Intent intent = getIntent();

        //default is target language in case don't read it properly
        language = intent.getByteExtra("language", (byte) 0);//breaks here
        DECKFILENAME = intent.getStringExtra("filename");
        //load in deck
        loadDeck();
        if(savedInstanceState != null){
            //reload whatever variables activity might need

        }
        randWord();

    }

    @Override
    protected void onStop(){
        super.onStop();
        //save the deck
        saveDeck();
    }
    private void loadDeck(){
        deck = new Deck(this, DECKFILENAME);
    }

    /**
     * Set text box to random element of deck
     */
    private void randWord(){
        language = (byte) deck.randLang();
        Card firstCard = deck.getRandWord(language);

        setWord(firstCard);
        EditText answerBox = (EditText) findViewById(R.id.answer);
        answerBox.setText("");
    }

    /**
     * Sets the UI to practise the given card
     */
    private void setWord(Card card){
        //get the text box
        TextView promptBox = (TextView) findViewById(R.id.prompt);
        if(card == null){
            promptBox.setText("No cards in deck");
        }else {
            promptBox.setText(card.getWord());
        }
    }
    private void saveDeck(){
        deck.saveDeck(this, DECKFILENAME);
    }
    public void submit(View v){
        //get content of edit text
        EditText answerBox = (EditText) findViewById(R.id.answer);
        String ans =  answerBox.getText().toString();

        //check whether correct or not - also need string in prompt box
        TextView promptBox = (TextView) findViewById(R.id.prompt);
        String prompt = promptBox.getText().toString();
        RightString rightness = deck.checkCorrect(prompt, ans, language);
        SpannableStringBuilder str = new SpannableStringBuilder();
        //WORKING HERE: NEED TO DO BOOLEAN CORRECT STUFF AND ALSO THE DISPLAY
        TextView correct = (TextView) findViewById(R.id.correct);
        String textToDisplay = Double.toString(deck.getAccuracy(prompt,language)) + "%";
        if(rightness.isCorrect()){
            textToDisplay = "Correct | " + textToDisplay;
        }else{
            textToDisplay = "Incorrect | " + textToDisplay + " | " + deck.getDef(prompt, language);
        }

        str.append(textToDisplay);
        str.setSpan(new ForegroundColorSpan(rightness.getColour()), 0, str.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        correct.setText(str);

        Button button = (Button) findViewById(R.id.submitanswer);
        button.setText("Next");
        button.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                newWord();
            }
        });

    }

    public void newWord(){
        randWord();
        Button button = (Button) findViewById(R.id.submitanswer);
        button.setText("Submit");
        ((TextView) findViewById(R.id.correct)).setText("");
        button.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v){
                submit(button);
            }
        });
    }
    public byte getLanguage(){
        return language;
    }

    public void startMain(View v){
        saveDeck();
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        //store what language setting it is on
        intent.putExtra("language", this.getLanguage());
        intent.putExtra("filename", DECKFILENAME);
        PracActivity.this.startActivity(intent);
    }


}