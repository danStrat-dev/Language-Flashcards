package com.example.languageflashcards;

import org.junit.Test;

import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class CardsUtilTest{
    @Test
    public void csvToListWorksWithNormalSpaces() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList("hello, there, general"));
    }

    @Test
    public void csvToListWorksWithNoSpaces() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList("hello,there,general"));
    }
    @Test
    public void csvToListWorksWithOneWordNoCommas() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        assertEquals(expectedList, CardsUtil.csvToList("hello"));
    }
    
    @Test
    public void csvToListWorksWithMultipleItemsCommaOnEnd() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList("hello, there, general,"));
    }

    @Test
    public void csvToListWorksWithMultipleItemsCommaAtStart() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList(",hello, there, general"));
    }

    @Test
    public void csvToListWorksWithMultipleItemsCommaBothEnds() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList(",hello, there, general,"));
    }

    @Test
    public void csvToListWorksWithOneWordEndComma() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        assertEquals(expectedList, CardsUtil.csvToList("hello,"));
    }

    @Test
    public void csvToListWorksWithOneWordStartComma() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        assertEquals(expectedList, CardsUtil.csvToList(",hello"));
    }
    @Test
    public void csvToListWorksWithOneWordCommaEachEnd() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        assertEquals(expectedList, CardsUtil.csvToList(",hello,"));
    }

    @Test
    public void csvToListWorksWithDoubleCommaAndSpace() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList("hello, there,, general"));
    }

    @Test
    public void csvToListWorksWithMultipleCommaNoSpace() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList("hello,there,,general,,,"));
    }

    @Test
    public void csvToListWorksWithLotsOfThings() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        expectedList.add("hello");
        expectedList.add("there");
        expectedList.add("general");
        assertEquals(expectedList, CardsUtil.csvToList(" , , , hello , , , there,general, "));
    }

    @Test
    public void csvToListWorksWithOnlyCommas() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        assertEquals(expectedList, CardsUtil.csvToList(",,,,,"));
    }

    @Test
    public void csvToListWorksWithEmptyString() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        assertEquals(expectedList, CardsUtil.csvToList(""));
    }
    @Test
    public void csvToListWorksWithOnlySpaces() {
        ArrayList<String> expectedList = new ArrayList<String>(3);
        assertEquals(expectedList, CardsUtil.csvToList("    "));
    }

    //add more tests if things start to break
}
