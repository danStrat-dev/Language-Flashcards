package com.example.languageflashcards;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Maps characters/strings to a list of replacement characters in a given language
 */
public class AccentMap {
    private HashMap<String, ArrayList<String>> alts;

    private int maxKeyLength = 0;

    public AccentMap(){
        this.alts = new HashMap<String, ArrayList<String>>();
    }

    public void add(String correct, String alt){
        if(correct.length() > maxKeyLength){
            maxKeyLength = correct.length();
        }
        ArrayList<String> altChars = alts.get(correct);
        if(altChars == null){
            //add new entry
            altChars = new ArrayList<String>(1);
            altChars.add(alt);
            alts.put(correct, altChars);
        }else{
            altChars.add(alt);
        }
    }

    public ArrayList<String> getAltChars(String correct){
        return alts.get(correct);
    }

    public int getMaxKeyLength(){
        return maxKeyLength;
    }
}
