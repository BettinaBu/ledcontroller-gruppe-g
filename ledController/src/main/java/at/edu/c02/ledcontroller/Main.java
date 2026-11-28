package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {
    /**
     * This is the main program entry point. TODO: add new commands when implementing additional features.
     */
    public static void main(String[] args) throws IOException {
        LedController ledController = new LedControllerImpl(new ApiServiceImpl());

        String input = "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while(!input.equalsIgnoreCase("exit"))
        {
            System.out.println("=== LED Controller ===");
            System.out.println("Enter 'demo' to send a demo request");
            System.out.println("Enter 'groupstatus' to show the status of all group LEDs");
            System.out.println("Enter 'status' to show the status of a single LED");
            System.out.println("Enter 'off' to turn off all group LEDs");
            System.out.println("Enter 'setled' to set the color of a LED");
            System.out.println("Enter 'exit' to exit the program");
            input = reader.readLine();
            if(input.equalsIgnoreCase("demo"))
            {
                ledController.demo();
            }
            else if(input.equalsIgnoreCase("groupstatus"))
            {
                for (JSONObject light : ledController.getGroupLeds()) {
                    System.out.println(formatStatus(light));
                }
            }
            else if(input.equalsIgnoreCase("status"))
            {
                System.out.println("Please specify LED ID:");
                String idInput = reader.readLine();
                try {
                    int id = Integer.parseInt(idInput.trim());
                    System.out.println(formatStatus(ledController.getLightStatus(id)));
                } catch (NumberFormatException e) {
                    System.out.println("Invalid LED ID: '" + idInput + "' is not a number.");
                } catch (IOException e) {
                    System.out.println("Could not load LED status: " + e.getMessage());
                }
            }
            else if(input.equalsIgnoreCase("off"))
            {
                ledController.turnOffAllLeds();
                System.out.println("All group LEDs turned off.");
            }
            else if(input.equalsIgnoreCase("setled"))
            {
                System.out.println("Which LED?");
                String idInput = reader.readLine();
                System.out.println("Which color?");
                String color = reader.readLine().trim();
                try {
                    int id = Integer.parseInt(idInput.trim());
                    ledController.setLed(id, color);
                    System.out.println("LED color set!");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid LED ID: '" + idInput + "' is not a number.");
                } catch (IOException e) {
                    System.out.println("Could not set LED: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Formats the status of a single LED, e.g. "LED 25 is currently off. Color: #000"
     */
    private static String formatStatus(JSONObject light) {
        String state = light.getBoolean("on") ? "on" : "off";
        return "LED " + light.getInt("id") + " is currently " + state + ". Color: " + light.getString("color");
    }
}