package com.example.languageflashcards;

import android.util.Log;

import java.util.ArrayList;

public class CardsUtil {
    //define char constants for use
    public static final char COMMA = (new String(",")).charAt(0);
    public static final char SPACE = (new String(" ")).charAt(0);
    public static ArrayList<String> csvToList(String csv){
        ArrayList<String> listToReturn = new ArrayList<String>(1);
        int startWord = 0;
        int endWord = -1;
        for(int i = 0; i < csv.length(); i++){
            //could change to chars later
            char thisChar = csv.charAt(i);
            if((thisChar != SPACE) && (thisChar != COMMA)){
                //no change to start or end yet
                if(startWord > endWord){
                    //found the start of a word
                    startWord = i;
                }
                endWord = i;
            }else if(startWord <= endWord && thisChar == COMMA){
                //store word
                listToReturn.add(csv.substring(startWord, endWord + 1));
                startWord = i;
            }
        }
        //need to store last value even if no comma on end
        if(startWord <= endWord && csv.charAt(csv.length()-1) != COMMA){
            listToReturn.add(csv.substring(startWord, endWord + 1));
        }

        return listToReturn;
    }






}
