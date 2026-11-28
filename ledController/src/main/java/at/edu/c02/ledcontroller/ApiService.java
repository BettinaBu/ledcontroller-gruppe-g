package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.IOException;

public interface ApiService {
    //alle Lichter
    JSONObject getLights() throws IOException;

    //einzelnes Licht
    JSONObject getLight(int id) throws IOException;
}
