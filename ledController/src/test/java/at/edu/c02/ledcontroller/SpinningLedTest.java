package at.edu.c02.ledcontroller;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

    /**
     * Story 2.3: Tests für das Lauflicht.
     * Der ApiService wird gemockt – es werden keine echten Requests an den Server geschickt.
     */
    public class SpinningLedTest {
        private static final String COLOR = "#f00";
        private static final int[] IDS = LedControllerImpl.GROUP_LED_IDS;
        private static final String OFF = LedControllerImpl.OFF_COLOR;

        private ApiService apiService;
        private LedControllerImpl ledController;

        @Before
        public void setUp() {
            apiService = mock(ApiService.class);
            ledController = new LedControllerImpl(apiService);
            // Im Test nicht wirklich 1 Sekunde pro LED warten
            ledController.spinningDelayMs = 0;
        }

        @Test
        public void testSpinningLedRunsInCorrectOrder() throws Exception {
            ledController.spinningLed(COLOR, 1);

            InOrder order = inOrder(apiService);
            // 1. Zuerst werden alle Gruppen-LEDs ausgeschaltet
            for (int id : IDS) {
                order.verify(apiService).setLight(id, OFF, false);
            }
            // 2. Dann läuft die LED einmal rundherum: an, dann wieder aus, dann die nächste
            for (int id : IDS) {
                order.verify(apiService).setLight(id, COLOR, true);
                order.verify(apiService).setLight(id, OFF, false);
            }
            // 3. Am Ende werden wieder alle LEDs ausgeschaltet
            for (int id : IDS) {
                order.verify(apiService).setLight(id, OFF, false);
            }
            verifyNoMoreInteractions(apiService);
        }

        @Test
        public void testSpinningLedRunsGivenNumberOfTurns() throws Exception {
            int turns = 3;
            ledController.spinningLed(COLOR, turns);

            for (int id : IDS) {
                // Jede LED wird pro Umdrehung genau einmal eingeschaltet
                verify(apiService, times(turns)).setLight(id, COLOR, true);
                // Ausgeschaltet: 1x am Anfang + 1x pro Umdrehung + 1x am Ende
                verify(apiService, times(turns + 2)).setLight(id, OFF, false);
            }
            verifyNoMoreInteractions(apiService);
        }

        @Test
        public void testSpinningLedWithZeroTurnsOnlyTurnsLedsOff() throws Exception {
            ledController.spinningLed(COLOR, 0);

            // Keine LED wird eingeschaltet
            verify(apiService, never()).setLight(anyInt(), anyString(), eq(true));
            for (int id : IDS) {
                verify(apiService, times(2)).setLight(id, OFF, false);
            }
            verifyNoMoreInteractions(apiService);

    }
}
