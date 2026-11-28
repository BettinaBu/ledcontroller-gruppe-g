package at.edu.c02.ledcontroller;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.*;

public class LedControllerTest {

    /** Creates a light in the same format as the server response. */
    private JSONObject light(int id, String group) {
        return new JSONObject()
                .put("id", id)
                .put("color", "#fff")
                .put("on", false)
                .put("groupByGroup", new JSONObject().put("name", group));
    }

    @Test
    public void testGetGroupLedsReturnsOnlyOwnGroup() throws Exception {
        // Setup: mocked ApiService – no request is sent to the real server
        ApiService apiService = mock(ApiService.class);
        JSONObject response = new JSONObject().put("lights", new JSONArray()
                .put(light(1, "A"))
                .put(light(25, "G"))
                .put(light(26, "G"))
                .put(light(17, "C")));
        when(apiService.getLights()).thenReturn(response);

        LedController ledController = new LedControllerImpl(apiService);

        // Execute
        JSONObject[] groupLeds = ledController.getGroupLeds();

        // Verify: only the two LEDs of group G
        assertEquals(2, groupLeds.length);
        assertEquals(25, groupLeds[0].getInt("id"));
        assertEquals(26, groupLeds[1].getInt("id"));

        // Verify: getLights was called exactly once, nothing else
        verify(apiService).getLights();
        verifyNoMoreInteractions(apiService);
    }

    @Test
    public void testGetGroupLedsWithoutOwnLedsReturnsEmptyArray() throws Exception {
        ApiService apiService = mock(ApiService.class);
        JSONObject response = new JSONObject().put("lights", new JSONArray()
                .put(light(1, "A"))
                .put(light(9, "B")));
        when(apiService.getLights()).thenReturn(response);

        LedController ledController = new LedControllerImpl(apiService);

        JSONObject[] groupLeds = ledController.getGroupLeds();

        assertEquals(0, groupLeds.length);
        verify(apiService).getLights();
        verifyNoMoreInteractions(apiService);
    }

    @Test
    public void testTurnOffAllLedsTurnsOffEveryGroupLed() throws Exception {
        // Setup: mocked ApiService – no request is sent to the real server
        ApiService apiService = mock(ApiService.class);
        LedController ledController = new LedControllerImpl(apiService);

        // Execute
        ledController.turnOffAllLeds();

        // Verify: every group LED (25–32) was turned off exactly once
        for (int id = 25; id <= 32; id++) {
            verify(apiService).setLight(id, "#000", false);
        }
        // Verify: no other LED was touched and no other API call was made
        verifyNoMoreInteractions(apiService);
    }

    // ---------- Status einer einzelnen LED ----------

    @Test
    public void testGetLightStatusReturnsMatchingLed() throws Exception {
        ApiService apiService = mock(ApiService.class);
        JSONObject response = new JSONObject().put("lights", new JSONArray()
                .put(light(1, "A"))
                .put(light(30, "G"))
                .put(light(31, "G")));
        when(apiService.getLights()).thenReturn(response);
        LedController ledController = new LedControllerImpl(apiService);

        JSONObject status = ledController.getLightStatus(30);

        assertEquals(30, status.getInt("id"));
        assertFalse(status.getBoolean("on"));
        verify(apiService).getLights();
        verifyNoMoreInteractions(apiService);
    }

    @Test(expected = IOException.class)
    public void testGetLightStatusWithUnknownIdThrows() throws Exception {
        ApiService apiService = mock(ApiService.class);
        JSONObject response = new JSONObject().put("lights", new JSONArray()
                .put(light(1, "A"))
                .put(light(30, "G")));
        when(apiService.getLights()).thenReturn(response);
        LedController ledController = new LedControllerImpl(apiService);

        ledController.getLightStatus(999);
    }
    @Test
    public void testSetLedSetsColorAndTurnsLedOn() throws Exception {
        ApiService apiService = mock(ApiService.class);
        LedController ledController = new LedControllerImpl(apiService);

        ledController.setLed(25, "#f00");

        verify(apiService).setLight(25, "#f00", true);
        verifyNoMoreInteractions(apiService);
    }
}