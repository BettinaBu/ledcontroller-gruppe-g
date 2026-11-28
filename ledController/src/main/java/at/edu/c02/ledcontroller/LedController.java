package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.IOException;

public interface LedController {
    void demo() throws IOException;

    /**
     * Returns the status of all LEDs that belong to our group.
     *
     * @return Array of all group LEDs (each a JSON object with id, color, on, groupByGroup)
     * @throws IOException If the lights could not be loaded
     */
    JSONObject[] getGroupLeds() throws IOException;

    /**
     * Turns off all LEDs that belong to our group.
     *
     * @throws IOException If a light could not be turned off
     */
    void turnOffAllLeds() throws IOException;
}