package com.example.languageflashcards;

import android.content.Context;
import android.graphics.Color;
import android.os.Parcel;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.Log;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.text.Collator;

public class Deck {
    //store, for example Spanish to English direction
    //and the eng->span direction as a pair in an array
    //when entering words, need to specify target or native language as key
    private ArrayList<Card>[] dirDecks;

    private HashMap<String, Card>[] maps;

    protected static final byte TARGET = 0;
    protected static final byte NATIVE = 1;

    protected AccentMap accentMap;
    public Deck(){
        dirDecks = new ArrayList[2];
        dirDecks[0] =  new ArrayList<Card>();
        dirDecks[1] = new ArrayList<Card>();
        maps[0] = new HashMap<String, Card>();
        maps[1] = new HashMap<String, Card>();
    }
    /*
    public void addTargetWord(String word, String[] definitions){
        this.addWord(word, definitions, TARGET);
    }

    public void addNativeWord(String word, String[] definitions){
        this.addWord(word, definitions, NATIVE);
    }
     */

    public void addTargetWord(String word, ArrayList<String> definitions){
        this.addWord(word, definitions, TARGET);
    }

    public void addNativeWord(String word, ArrayList<String> definitions){
        this.addWord(word, definitions, NATIVE);
    }

    public void addSymmetric(String word, String definition, byte language){
        ArrayList<Card> deck = getDeck(language);

        //check if word already in deck
        Card nextCard = getMap(language).get(word);
        if(nextCard != null && !nextCard.hasDef(definition)){
            nextCard.addDef(definition);
        }else{
            nextCard = new Card(word, definition);
            deck.add(nextCard);
            mapWord(word, nextCard, language);
        }
        privAddSymmetric(definition, word, this.swapDirection(language));
    }

    private byte swapDirection(byte direction){
        if(direction == NATIVE){
            return TARGET;
        }else{
            return NATIVE;
        }
    }
    private void privAddSymmetric(String word, String definition, byte language){
        ArrayList<Card> deck = getDeck(language);

        //check if word already in deck
        Card nextCard = getMap(language).get(word);
        if(nextCard != null && !nextCard.hasDef(definition)){
            nextCard.addDef(definition);
        }else{
            nextCard = new Card(word, definition);
            deck.add(nextCard);
            mapWord(word, nextCard, language);
        }
    }

    /*
    private void addWord(String word, String[] definitions, byte direction){
        //objects by reference so can store the arraylist as a variable
        ArrayList<Card> deck = getDeck(direction);
        boolean foundWord = false;
        //check if word already in deck
        for(int i = 0; i < deck.size(); i++){
            Card nextCard = deck.get(i);
            if(nextCard.getWord().equals(word)){
                //store what definitions are not already there
                nextCard.missingDefs(definitions);
                foundWord = true;
            }
        }
        //if word not already there, add it
        if(!foundWord) {
            Card newCard = new Card(word, definitions);
            deck.add(newCard);
            mapWord(word, newCard, direction);

        }
    }
    */


    private void mapWord(String word, Card card, byte direction){
        HashMap<String, Card> map = getMap(direction);
        map.put(word, card);
    }

    private HashMap<String, Card> getMap(byte direction){
        return maps[direction];
    }


    private void addWord(String word, ArrayList<String> definitions, byte direction){
        //objects by reference so can store the arraylist as a variable
        ArrayList<Card> deck = getDeck(direction);

        //check if word already in deck
        Card nextCard = getMap(direction).get(word);
        if(nextCard != null) {
            //store what definitions are not already there
            nextCard.missingDefs(definitions);
        }

        //if word not already there, add it
        else{
            nextCard = new Card(word, definitions);
            deck.add(nextCard);
            mapWord(word, nextCard, direction);
        }
    }
    public boolean hasTargetWord(String word){
        return hasWord(word, TARGET);
    }

    public boolean hasNativeWord(String word){
        return hasWord(word, NATIVE);
    }

    private boolean hasWord(String word, byte direction){
        return getMap(direction).containsKey(word);
    }

    private int indOfWord(String word, byte direction){
        ArrayList<Card> deck = getDeck(direction);
        for(int i = 0; i < deck.size(); i++){
            if(deck.get(i).getWord().equals(word)){
                return i;
            }
        }
        return -1;
    }

    public int indOfTargetWord(String word){
        return indOfWord(word, TARGET);
    }

    public int indOfNativeWord(String word){
        return indOfWord(word, NATIVE);
    }
    private ArrayList<Card> getTargetList(){
        return getDeck(TARGET);
    }
    private ArrayList<Card> getNativeList(){
        return getDeck(NATIVE);
    }
    public int numNativeWords(){
        return getNativeList().size();
    }

    private ArrayList<Card> getDeck(byte direction){
        return dirDecks[direction];
    }
    public int numTargetWords(){
        return getTargetList().size();
    }

    public Card getWord(String word, byte direction){
        try {
            return getDeck(direction).get(indOfWord(word, direction));
        }catch(IndexOutOfBoundsException e){
            return null;
        }
    }
    public Card getTargetWord(String word){
        return getWord(word, TARGET);
    }

    public Card getNativeWord(String word){
        return getWord(word, NATIVE);
    }

    public void saveDeck(Context context, String fileName){
        Log.d("mytest", "start saveDeck");
        for(byte i = 0; i < dirDecks.length; i++){
            ArrayList<Card> deck = getDeck(i);
            Parcel parcel = Parcel.obtain();
            try{
                //write size of list to parcel
                parcel.writeInt(deck.size());
                //write each card into the parcel
                for(Card card : deck){
                    card.writeToParcel(parcel, 0);
                }
                //convert parcel to a byte array
                byte[] data = parcel.marshall();
                //save to internal storage
                try (FileOutputStream fos = context.openFileOutput(fileName + i, Context.MODE_PRIVATE)){
                    fos.write(data);
                }

            }catch(Exception e){
                Log.d("mytest", "Save Failed" + e.getMessage());
            }finally{
                parcel.recycle();
            }
        }
    }

    public Deck(Context context, String fileName){
        Log.d("mytest", "start load deck");
        this.dirDecks = new ArrayList[2];
        this.maps = new HashMap[2];
        for(int i = 0; i < dirDecks.length; i++){
            ArrayList<Card> deck = new ArrayList<Card>();
            HashMap<String, Card> map = new HashMap<String, Card>();
            Parcel parcel = Parcel.obtain();

            try{
                //read byte array from storage
                FileInputStream fis = context.openFileInput(fileName + i);
                byte[] data = new byte[fis.available()];
                fis.read(data);
                fis.close();

                //load byte array into parcel
                parcel.unmarshall(data, 0, data.length);
                parcel.setDataPosition(0);

                //read list size (written first)
                int size = parcel.readInt();

                //read each object
                for(int j = 0; j < size; j++){
                    Card newCard = Card.CREATOR.createFromParcel(parcel);
                    deck.add(newCard);
                    map.put(newCard.getWord(), newCard);
                }
            }catch(Exception e){
                //TODO: improve this error handling to pass up
                Log.d("mytest", "Load Failed" + e.getMessage());
            }finally{
                parcel.recycle();
            }

            dirDecks[i] = deck;
            maps[i] = map;

        }
    }

    public byte getTargetByte(){
        return TARGET;
    }

    public byte getNativeByte(){
        return NATIVE;
    }

    public Card getRandomNativeWord(){
        return randCard(getNativeList());
    }
    public Card getRandomTargetWord(){
        return randCard(getTargetList());
    }

    public Card getRandWord(byte language){
        return randCard(getDeck(language));
    }

    public Card getRandWord(){
        //pick random pair
        return randCard(dirDecks[(int) (Math.random()* dirDecks.length)]);
    }

    public int randLang(){
        return (int) (Math.random()* dirDecks.length);
    }

    public String getDef(String prompt, byte language){
        Card card = getWord(prompt, language);
        if(card == null){
            return null;
        }
        return card.getDefs().get(0);
    }

    public RightString checkCorrect(String prompt, String ans, byte lang){
        Card cardBeingPractised = getWord(prompt, lang);
        ArrayList<String> defs = cardBeingPractised.getDefs();
        cardBeingPractised.addAttempt();
        for(int i = 0; i < defs.size(); i++){
            //if they are just exactly equal, then return correct
            if(ans.equalsIgnoreCase(defs.get(i))){
                cardBeingPractised.addCorrect();
                return new RightString(Color.GREEN, true);
            }
            //cases of accents or capitals incorrect - could ignore caps tbh with ignoreCase in correct one#
            //might as well individually check accents because there's only a few so not too bad then can highlight where
            //only relevant if word is being pulled from native lang deck so user is writing in target language
            else if(lang == NATIVE && accentMatch(ans, defs.get(i))){
                cardBeingPractised.addCorrect();
                return new RightString(Color.rgb(255,195,42), true);
            }

        }
        return new RightString(Color.RED, false);
    }

    public double getAccuracy(String word, byte language){
        return getWord(word,language).getAccuracy();
    }


    public boolean accentMatch(String answer, String correct) {
       Collator collator = Collator.getInstance();
       collator.setStrength(Collator.PRIMARY);
       return (collator.compare(answer, correct) == 0);


    }

    public static Card randCard(ArrayList<Card> list){
        if(list.size() == 0){
            return null;
        }
        Card card;
        do {
            card = list.get((int) (Math.random() * list.size()));
        }while(card.isLearnt() && !card.outOfDate());
        return card;
    }

}
