package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.IOException;

public interface ApiService {
    //alle Lichter
    JSONObject getLights() throws IOException;

    //einzelnes Licht
    JSONObject getLight(int id) throws IOException;

    //Farbe und Zustand (an/aus) einer LED setzen
    JSONObject setLight(int id, String color, boolean state) throws IOException;
}
