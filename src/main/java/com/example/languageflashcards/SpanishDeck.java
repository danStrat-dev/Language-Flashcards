package com.example.languageflashcards;

import android.content.Context;

public class SpanishDeck extends Deck{
    /**
     * Instantiate a deck with the accent map for spanish
     */
    public SpanishDeck(){
        super();
        spanishMap();
    }

    public SpanishDeck(Context context, String fileName){
        super(context, fileName);
        spanishMap();
    }

    private void spanishMap(){
        AccentMap map = new AccentMap();
        map.add("á","a");
        map.add("é","e");
        map.add("í","i");
        map.add("ó","o");
        map.add("ú","u");
        //for verguenza
        map.add("ü","u");
        map.add("ñ","n");
        accentMap = map;


    }
}
