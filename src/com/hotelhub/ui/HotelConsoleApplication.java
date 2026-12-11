package com.hotelhub.ui;

import java.util.Objects;

public class HotelConsoleApplication {
    private final ConsoleReader consoleReader;
    private final ReceptionistMenu receptionistMenu;
    private final HousekeepingMenu housekeepingMenu;
    private final ManagerMenu managerMenu;
    private final AcceptanceScenarioRunner scenarioRunner;

    public HotelConsoleApplication(
            ConsoleReader consoleReader,
            ReceptionistMenu receptionistMenu,
            HousekeepingMenu housekeepingMenu,
            ManagerMenu managerMenu,
            AcceptanceScenarioRunner scenarioRunner) {
        this.consoleReader = Objects.requireNonNull(consoleReader);
        this.receptionistMenu = Objects.requireNonNull(receptionistMenu);
        this.housekeepingMenu = Objects.requireNonNull(housekeepingMenu);
        this.managerMenu = Objects.requireNonNull(managerMenu);
        this.scenarioRunner = Objects.requireNonNull(scenarioRunner);
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=================================");
            System.out.println("   HotelHub Management System    ");
            System.out.println("=================================");
            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("4. Run acceptance scenarios");
            System.out.println("0. Exit");

            int selectedOption = consoleReader.readInt("Select role or action: ");
            switch (selectedOption) {
                case 1 -> receptionistMenu.display();
                case 2 -> housekeepingMenu.display();
                case 3 -> managerMenu.display();
                case 4 -> scenarioRunner.runAllScenarios();
                case 0 -> {
                    running = false;
                    System.out.println("Goodbye.");
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }
}
