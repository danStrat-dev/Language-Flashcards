package com.example.languageflashcards;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Switch;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    public static final String DECKFILENAME = "newalpha";
    public Deck deck;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ((Switch) findViewById(R.id.symSwitch)).setChecked(true);
        //maybe catch non load out here?
        loadDeck();
    }

    @Override
    protected void onStop(){
        super.onStop();
        //save the deck
        saveDeck();
    }

    @Override
    protected void onStart(){
        super.onStart();
        loadDeck();
        Log.d("mytest", "load done, breakpoint reached");
    }


    private void loadDeck(){
        deck = new Deck(this, DECKFILENAME);
    }

    private void saveDeck(){
        deck.saveDeck(this, DECKFILENAME);
    }
    public void storeVals(View v){
        Log.d("mytest", "Start of storeVals call");
        //get strings from both boxes
        EditText wordIn = (EditText) findViewById(R.id.wordIn);
        EditText defsIn = (EditText) findViewById(R.id.defs);
        String newWord = wordIn.getText().toString();
        String defsStr = defsIn.getText().toString();
        ArrayList<String> defs = CardsUtil.csvToList(defsStr);
        //get whether adding native or target word
        byte language = getLanguage();
        //for now - can only do symmetric if one-to-one which is probably sensible

        if(getSymmetric() && defs.size() == 1){
            deck.addSymmetric(newWord, defs.get(0), language);
        }
        else if (language == getNativeByte()){
            deck.addNativeWord(newWord, defs);
            Log.d("mytest", "Native word stored");
        }
        else{
            deck.addTargetWord(newWord, defs);
            Log.d("mytest", "Native word stored");
        }
        wordIn.setText("");
        defsIn.setText("");
    }

    public void reload(View v){
        saveDeck();
        loadDeck();
        Log.d("mytest", "load done, breakpoint reached");
    }
    private byte getLanguage(){
        Switch toggle = (Switch) findViewById(R.id.langSwitch);
        if(toggle.isChecked()){
            //toggle is off by default so if checked, do the less common behaviour of storing an English word
            return getNativeByte();
        }else{
            return getTargetByte();
        }
    }

    private boolean getSymmetric(){
        return ((Switch) findViewById(R.id.symSwitch)).isChecked();
    }

    private byte getNativeByte(){
        return deck.getNativeByte();
    }
    private byte getTargetByte(){
        return deck.getTargetByte();
    }

    public void startPrac(View v){
        saveDeck();
        Intent intent = new Intent(getApplicationContext(), PracActivity.class);
        //store what language setting it is on
        intent.putExtra("language", this.getLanguage());
        intent.putExtra("filename", DECKFILENAME);
        startActivity(intent);
    }


}