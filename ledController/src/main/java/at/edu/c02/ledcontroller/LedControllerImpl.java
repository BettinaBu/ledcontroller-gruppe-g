package at.edu.c02.ledcontroller;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class handles the actual logic
 */
public class LedControllerImpl implements LedController {
    private static final String GROUP_NAME = "G";
    // IDs of our group LEDs (group G on the server)
    static final int[] GROUP_LED_IDS = {25, 26, 27, 28, 29, 30, 31, 32};
    // Color that is sent when turning a LED off
    static final String OFF_COLOR = "#000";
    // Wartezeit pro LED beim Lauflicht in Millisekunden (im Test auf 0 gesetzt)
    long spinningDelayMs = 1000;

    private final ApiService apiService;

    public LedControllerImpl(ApiService apiService)
    {
        this.apiService = apiService;
    }

    @Override
    public void demo() throws IOException
    {
        // Call `getLights`, the response is a json object in the form `{ "lights": [ { ... }, { ... } ] }`
        JSONObject response = apiService.getLights();
        // get the "lights" array from the response
        JSONArray lights = response.getJSONArray("lights");
        // read the first json object of the lights array
        JSONObject firstLight = lights.getJSONObject(0);
        // read int and string properties of the light
        System.out.println("First light id is: " + firstLight.getInt("id"));
        System.out.println("First light color is: " + firstLight.getString("color"));
    }

    @Override
    public JSONObject[] getGroupLeds() throws IOException
    {
        JSONArray lights = apiService.getLights().getJSONArray("lights");
        List<JSONObject> groupLeds = new ArrayList<>();

        for (int i = 0; i < lights.length(); i++) {
            JSONObject light = lights.getJSONObject(i);
            // each light has the form { "id": 1, "color": "#fff", "on": false, "groupByGroup": { "name": "A" } }
            String group = light.getJSONObject("groupByGroup").getString("name");
            if (GROUP_NAME.equals(group)) {
                groupLeds.add(light);
            }
        }

        return groupLeds.toArray(new JSONObject[0]);
    }

    @Override
    public void turnOffAllLeds() throws IOException
    {
        for (int id : GROUP_LED_IDS) {
            apiService.setLight(id, OFF_COLOR, false);
        }
    }

    @Override
    public JSONObject getLightStatus(int id) throws IOException
    {
        // getLight(id) is not usable yet (server returns 404), so we look the LED up in getLights()
        JSONArray lights = apiService.getLights().getJSONArray("lights");

        for (int i = 0; i < lights.length(); i++) {
            JSONObject light = lights.getJSONObject(i);
            if (light.getInt("id") == id) {
                return light;
            }
        }
        throw new IOException("LED " + id + " not found");
    }

    @Override
    public void spinningLed(String color, int turns) throws IOException, InterruptedException
    {
        // 1. Zuerst alle Gruppen-LEDs ausschalten
        turnOffAllLeds();

        // 2. Lauflicht: jede LED der Reihe nach einschalten, 1s warten, wieder ausschalten
        for (int turn = 0; turn < turns; turn++) {
            for (int id : GROUP_LED_IDS) {
                apiService.setLight(id, color, true);
                Thread.sleep(spinningDelayMs);
                apiService.setLight(id, OFF_COLOR, false);
            }
        }

        // 3. Am Ende alle LEDs ausschalten
        turnOffAllLeds();
    }



    @Override
    public void spinningWheel(int steps) throws IOException, InterruptedException
    {
        // 1. Aktuellen Zustand aller Gruppen-LEDs auslesen (ein einziger API-Call)
        String[] colors = new String[GROUP_LED_IDS.length];
        boolean[] states = new boolean[GROUP_LED_IDS.length];
        JSONObject[] groupLeds = getGroupLeds();

        for (int i = 0; i < GROUP_LED_IDS.length; i++) {
            JSONObject led = findLed(groupLeds, GROUP_LED_IDS[i]);
            colors[i] = led.getString("color");
            states[i] = led.getBoolean("on");
        }

        // 2. Jede Sekunde alles um einen Platz im Uhrzeigersinn weiterdrehen
        for (int step = 0; step < steps; step++) {
            Thread.sleep(spinningDelayMs);
            rotateClockwise(colors);
            rotateClockwise(states);
            for (int i = 0; i < GROUP_LED_IDS.length; i++) {
                apiService.setLight(GROUP_LED_IDS[i], colors[i], states[i]);
            }
        }
    }

    /** Sucht die LED mit der gegebenen ID; wirft eine IOException, wenn sie fehlt. */
    private JSONObject findLed(JSONObject[] leds, int id) throws IOException
    {
        for (JSONObject led : leds) {
            if (led.getInt("id") == id) {
                return led;
            }
        }
        throw new IOException("LED " + id + " not found in group");
    }

    /** Dreht ein Array um einen Platz weiter: der letzte Wert kommt nach vorne. */
    static void rotateClockwise(String[] values)
    {
        String last = values[values.length - 1];
        System.arraycopy(values, 0, values, 1, values.length - 1);
        values[0] = last;
    }

    static void rotateClockwise(boolean[] values)
    {
        boolean last = values[values.length - 1];
        System.arraycopy(values, 0, values, 1, values.length - 1);
        values[0] = last;
    }
}