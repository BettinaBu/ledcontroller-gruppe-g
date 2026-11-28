package at.edu.c02.ledcontroller;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Story 3.2: Tests für das Spinning Wheel.
 * Der ApiService wird gemockt – es werden keine echten Requests an den Server geschickt.
 */
public class SpinningWheelTest {
    private static final int[] IDS = LedControllerImpl.GROUP_LED_IDS;
    // Startzustand: jede LED hat eine andere Farbe, jede zweite LED ist eingeschaltet
    private static final String[] COLORS = {"#f00", "#0f0", "#ff0", "#00f", "#f0f", "#0ff", "#fff", "#888"};
    private static final boolean[] STATES = {true, false, true, false, true, false, true, false};

    private ApiService apiService;
    private LedControllerImpl ledController;

    @Before
    public void setUp() throws Exception {
        apiService = mock(ApiService.class);
        ledController = new LedControllerImpl(apiService);
        // Im Test nicht wirklich 1 Sekunde pro Schritt warten
        ledController.spinningDelayMs = 0;

        // Server-Antwort nachbauen: unsere 8 LEDs + eine LED einer anderen Gruppe
        JSONArray lights = new JSONArray().put(led(1, "A", "#abc", true));
        for (int i = 0; i < IDS.length; i++) {
            lights.put(led(IDS[i], "G", COLORS[i], STATES[i]));
        }
        when(apiService.getLights()).thenReturn(new JSONObject().put("lights", lights));
    }

    private JSONObject led(int id, String group, String color, boolean on) {
        return new JSONObject()
                .put("id", id)
                .put("color", color)
                .put("on", on)
                .put("groupByGroup", new JSONObject().put("name", group));
    }

    /** Index der LED, die nach 'steps' Schritten ihren Zustand an Position i weitergegeben hat. */
    private int sourceIndex(int i, int steps) {
        return Math.floorMod(i - steps, IDS.length);
    }

    @Test
    public void testRotateClockwiseMatchesExampleFromSlide() {
        String[] colors = {"rot", "grün", "gelb"};

        LedControllerImpl.rotateClockwise(colors);
        assertArrayEquals(new String[]{"gelb", "rot", "grün"}, colors);

        LedControllerImpl.rotateClockwise(colors);
        assertArrayEquals(new String[]{"grün", "gelb", "rot"}, colors);
    }

    @Test
    public void testSpinningWheelOneStepRotatesColorsAndStates() throws Exception {
        ledController.spinningWheel(1);

        // Zuerst wird der aktuelle Zustand genau einmal ausgelesen
        verify(apiService).getLights();
        // Jede LED bekommt Farbe und Zustand ihres Vorgängers (die erste bekommt den der letzten)
        for (int i = 0; i < IDS.length; i++) {
            int from = sourceIndex(i, 1);
            verify(apiService).setLight(IDS[i], COLORS[from], STATES[from]);
        }
        verifyNoMoreInteractions(apiService);
    }

    @Test
    public void testSpinningWheelSeveralSteps() throws Exception {
        int steps = 3;
        ledController.spinningWheel(steps);

        verify(apiService).getLights();
        for (int step = 1; step <= steps; step++) {
            for (int i = 0; i < IDS.length; i++) {
                int from = sourceIndex(i, step);
                verify(apiService).setLight(IDS[i], COLORS[from], STATES[from]);
            }
        }
        // Pro Schritt werden alle 8 LEDs gesetzt
        verify(apiService, times(steps * IDS.length)).setLight(anyInt(), anyString(), anyBoolean());
        verifyNoMoreInteractions(apiService);
    }

    @Test
    public void testSpinningWheelZeroStepsChangesNothing() throws Exception {
        ledController.spinningWheel(0);

        verify(apiService).getLights();
        verify(apiService, never()).setLight(anyInt(), anyString(), anyBoolean());
        verifyNoMoreInteractions(apiService);
    }
}
