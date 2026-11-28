package at.edu.c02.ledcontroller;

import org.json.*;
import org.junit.Assume;
import org.junit.Test;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import static org.junit.Assert.*;


public class ApiServiceEndToEndTest {

    private final ApiService apiService = new ApiServiceImpl();
    private final LedController ledController = new LedControllerImpl(apiService);

    @Test
    public void getLights_returnsNonEmptyLightList() throws IOException {
        JSONObject response = apiService.getLights();

        assertNotNull(response);
        JSONArray lights = response.getJSONArray("lights");
        assertTrue("Es sollte mindestens eine LED geben", lights.length() > 0);
    }

    @Test
    public void getGroupLeds_returnsOnlyOwnGroup() throws IOException {
        JSONObject[] leds = ledController.getGroupLeds();

        assertTrue("Es sollte mindestens eine LED der Gruppe geben", leds.length > 0);
        for (JSONObject led : leds) {
            assertEquals("G", led.getJSONObject("groupByGroup").getString("name"));
        }
    }

    @Test
    public void getLight_returnsRequestedLed() throws IOException {
        int id = firstLightId();

        JSONObject response = apiService.getLight(id);

        JSONObject light = response.getJSONArray("lights").getJSONObject(0);
        assertEquals(id, light.getInt("id"));
    }

    @Test
    public void setLight_changesColorAndState_thenRestoresOriginal() throws IOException {
        JSONObject[] leds = ledController.getGroupLeds();
        Assume.assumeTrue("Keine LED der Gruppe G vorhanden", leds.length > 0);

        // ID und Originalzustand direkt aus der eigenen Gruppe nehmen
        JSONObject original = leds[0];
        int id = original.getInt("id");
        String originalColor = original.getString("color");
        boolean originalOn = original.getBoolean("on");

        try {
            // LED ändern
            apiService.setLight(id, "#00ff00", true);

            // Änderung am Server verifizieren (wieder nur über die eigene Gruppe)
            JSONObject changed = null;
            for (JSONObject led : ledController.getGroupLeds()) {
                if (led.getInt("id") == id) {
                    changed = led;
                }
            }
            assertNotNull("LED nicht mehr in der Gruppe gefunden", changed);
            assertEquals("#00ff00", changed.getString("color").toLowerCase());
            assertTrue(changed.getBoolean("on"));
        } finally {
            // Zustand wiederherstellen, auch wenn ein Assert fehlschlägt
            apiService.setLight(id, originalColor, originalOn);
        }
    }

    @Test
    public void getLight_withInvalidId_throwsOrReturnsEmpty() {
        try {
            JSONObject response = apiService.getLight(-1);
            JSONArray lights = response.optJSONArray("lights");
            assertTrue(lights == null || lights.length() == 0);
        } catch (IOException e) {
            // Auch ok: Server antwortet mit Fehlercode
            assertNotNull(e.getMessage());
        }
    }

    private int firstLightId() throws IOException {
        return apiService.getLights()
                .getJSONArray("lights")
                .getJSONObject(0)
                .getInt("id");
    }
}
