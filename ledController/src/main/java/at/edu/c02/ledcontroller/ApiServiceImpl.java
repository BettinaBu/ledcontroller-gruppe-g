package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * This class should handle all HTTP communication with the server.
 * Each method here should correspond to an API call, accept the correct parameters and return the response.
 * Do not implement any other logic here - the ApiService will be mocked to unit test the logic without needing a server.
 */
public class ApiServiceImpl implements ApiService {
    /**
     * This method calls the `GET /getLights` endpoint and returns the response.
     * TODO: When adding additional API calls, refactor this method. Extract/Create at least one private method that
     * handles the API call + JSON conversion (so that you do not have duplicate code across multiple API calls)
     * return `getLights` response JSON object
     * throws IOException Throws if the request could not be completed successfully
     */

    private static final String BASE_URL = "https://campus02-led-server.vercel.app/api/rest/";
    private static final String GROUP_KEY = loadGroupKey();

    private static String loadGroupKey() {
        try {
            return java.nio.file.Files.readString(java.nio.file.Path.of("GroupKey")).trim();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Datei 'GroupKey' nicht gefunden. Lege sie im Ordner ledController an.", e);
        }
    }

    @Override //vervollständigt Base-URL mit "getLights" → alle LEDs
    public JSONObject getLights() throws IOException {
        return sendRequest("GET", "getLights", null);
    }


    @Override //vervollständigt Base-URL mit "getLight" → eine LED
    public JSONObject getLight(int id) throws IOException {
        return sendRequest("GET", "lights/" + id, null);
    }

    @Override //setzt Farbe und Zustand (an/aus) einer LED
    public JSONObject setLight(int id, String color, boolean state) throws IOException {
        JSONObject body = new JSONObject();
        body.put("id", id);
        body.put("color", color);
        body.put("state", state);
        return sendRequest("PUT", "setLight", body);
    }



    //Hilfsmethode ausgelagert
    //private JSONObject sendGetRequest(String endpoint) throws IOException {
    private JSONObject sendRequest(String method, String endpoint, JSONObject body) throws IOException {
        URL url = new URL(BASE_URL + endpoint);
        //Connect to server
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        // and send a GET request
        connection.setRequestMethod(method);
        connection.setRequestProperty("X-LED-Group-Key", GROUP_KEY);

        // Request Body (JSON) mitschicken, falls vorhanden
        if (body != null) {
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            try (OutputStream os = connection.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        // Read the response code
        int responseCode = connection.getResponseCode();
        /*if (responseCode != HttpURLConnection.HTTP_OK) {
            // Something went wrong with the request
            throw new IOException("Error: " + endpoint + " request failed with response code " + responseCode);
        }*/

        if (responseCode != HttpURLConnection.HTTP_OK) {
            String errorBody = "";
            if (connection.getErrorStream() != null) {
                try (BufferedReader er = new BufferedReader(
                        new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8))) {
                    errorBody = er.lines().collect(java.util.stream.Collectors.joining("\n"));
                }
            }
            throw new IOException("Error: " + url + " failed with response code "
                    + responseCode + " " + errorBody);
        }

        StringBuilder sb = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            int character;
            // Read the response, character by character. The response ends when we read -1.
            while ((character = reader.read()) != -1) {
                sb.append((char) character);
            }
        }

        String jsonText = sb.toString();
        // Convert response into a json object
        return new JSONObject(jsonText);
    }
}
