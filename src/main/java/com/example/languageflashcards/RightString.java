package com.example.languageflashcards;

import android.graphics.Color;

/**
 * Basically a colour paired with a boolean right or wrong
 */
public class RightString {
    private int colour;
    private boolean correct;

    public RightString(int col, boolean right){
        this.colour = col;
        this.correct = right;
    }

    public boolean isCorrect(){
        return correct;
    }

    public int getColour(){
        return colour;
    }
}
