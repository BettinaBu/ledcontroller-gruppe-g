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

    /**
     * Returns the status of a single LED.
     *
     * @param id LED id
     * @return The LED as JSON object (id, color, on, ...)
     * @throws IOException If the LED could not be loaded or does not exist
     */
    JSONObject getLightStatus(int id) throws IOException;
}