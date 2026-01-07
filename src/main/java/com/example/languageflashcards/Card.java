package com.example.languageflashcards;

import android.os.Parcel;
import android.os.Parcelable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;

public class Card implements Parcelable {
    //the word that is the "key" for this card
    private String word;
    //all the translations of the word
    private ArrayList<String> definitions;

    private boolean learnt;
    //user can hard set that they don't want to practice
    //word anymore (but it stays in list for lookup)
    private LocalDate dateLastLearnt;

    private short attempts;
    private short correct;

    /**
     * Constructor for objects of class Card
     * Takes word and definitons array as parameters
     * @param word
     * @param definitions
     */
    public Card(String word, ArrayList<String> definitions){
        this.word = word;
        this.definitions = definitions;
        this.attempts = 0;
        this.correct = 0;
        this.learnt = false;
        dateLastLearnt = LocalDate.now();
    }

    public Card(String word, String definition){
        this.word = word;
        this.attempts = 0;
        this.correct = 0;
        this.definitions = new ArrayList<String>(1);
        definitions.add(definition);
        this.learnt = false;
        dateLastLearnt = LocalDate.now();
    }
    /*
    /**
     * Polymorphic constructor that takes an array as parameter because that's useful sometimes
     * @param word
     * @param definitions

    public Card(String word, String[] definitions){
        this.definitions = new ArrayList<String>(Arrays.asList(definitions));
        this.word = word;
        this.learnt = false;
    }
    */
/*//////////////////////////////////////////
START OF PARCELABLE INTERFACE STUFF
 */
    public int describeContents(){
        return 0;
    }

    public void writeToParcel(Parcel out, int flags){
        out.writeBoolean(learnt);
        out.writeLong(dateLastLearnt.toEpochDay());
        out.writeString(word);
        out.writeByteArray(split(attempts));
        out.writeByteArray(split(correct));
        //seems sensible to put it last because then doesn't need to worry about size
        out.writeStringList(definitions);
    }

    private byte[] split(short x){
        byte[] arrayToReturn = new byte[2];
        arrayToReturn[0] = (byte) ((x & 0b1111111100000000) >> 8);
        arrayToReturn[1] = (byte) ((x & 0b0000000011111111));
        return arrayToReturn;
    }

    private short unsplit(byte[] arr){
        return (short) (((short) arr[0] << 8) + (short) arr[1]);
    }
    private Card(Parcel in){
        //have to read in the same order they were written
        this.learnt = in.readBoolean();
        this.dateLastLearnt = LocalDate.ofEpochDay(in.readLong());
        this.word = in.readString();
        byte[] attemptBytes =  new byte[2];
        byte[] correctBytes =  new byte[2];
        in.readByteArray(attemptBytes);
        in.readByteArray(correctBytes);
        this.attempts = unsplit(attemptBytes);
        this.correct = unsplit(correctBytes);
        //seems sensible to put it last because then doesn't need to worry about size
        this.definitions = in.createStringArrayList();
    }

    public static final Parcelable.Creator<Card> CREATOR
            = new Parcelable.Creator<Card>(){
        public Card createFromParcel(Parcel in){
            return new Card(in);
        }
        public Card[] newArray(int size){
            return new Card[size];
        }
    };
    ////////////////////////END OF PARCELABLE STUFF
    /////////////////////////GETTERS AND SETTERS START
    public ArrayList<String> getDefs(){
        return definitions;
    }

    public String getWord(){
        return word;
    }

    public void addDef(String newDef){
        definitions.add(newDef);
    }

    public int numDefs(){
        return definitions.size();
    }
    public boolean isLearnt(){
        return learnt;
    }

    public boolean outOfDate(){
        //catching the things added before implementing this feature
        if(dateLastLearnt == null){
            reset();
        }
        return dateLastLearnt.until(LocalDate.now(), ChronoUnit.DAYS) > 7L;
    }
    public boolean hasDef(String def){
        return definitions.contains(def);
    }
    /*
    public void missingDefs(String[] newDefs){
        ArrayList<String> missing = new ArrayList<String>(newDefs.length);
        for(int i = 0; i < newDefs.length; i++){
            if(!this.hasDef(newDefs[i])){
                this.definitions.add(newDefs[i]);
            }
        }

    }
    */

    public void missingDefs(ArrayList<String> newDefs){
        ArrayList<String> missing = new ArrayList<String>(newDefs.size());
        for(int i = 0; i < newDefs.size(); i++){
            if(!this.hasDef(newDefs.get(i))){
                this.definitions.add(newDefs.get(i));
            }
        }

    }

    public void addAttempt(){
        attempts++;

    }

    public void addCorrect(){
        correct++;

        //update whether learnt
        if(!isLearnt() && attempts >= 10 && getAccuracy() > 75){
            learnt = true;
            reset();
        }else if(isLearnt() && attempts >= 2 && getAccuracy() > 75){
            reset();
        }
    }

    /**
     * Sets last learnt date to current and resets attempts and correct to 0
     */
    private void reset(){
        dateLastLearnt = LocalDate.now();
        attempts = 0;
        correct = 0;
    }
    public double getAccuracy(){
        return ((double) correct / (double) attempts) * 100;
    }
}
