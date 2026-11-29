package sim;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import java.awt.*;

import sim.animals.*;

public class Main {

    private static final List<Animal> animals = new ArrayList<>();

    private static LocalDateTime zooTime = LocalDateTime.now();

    private static final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private static JFrame frame;
    private static JTextArea outputArea;
    private static JLabel clockLabel;

    public static void main(String[] args) {

        // Create five animals of each type
        for (int i = 0; i < 5; i++) {
            animals.add(new Monkey(i + 1));
            animals.add(new Giraffe(i + 1));
            animals.add(new Elephant(i + 1));
        }

        // Create the graphical interface
        SwingUtilities.invokeLater(() -> {
            createWindow();
            displayStatus();
        });

        // Advance the simulation by one hour every 20 seconds
        scheduler.scheduleAtFixedRate(
                () -> SwingUtilities.invokeLater(Main::advanceHour),
                20,
                20,
                TimeUnit.SECONDS
        );
    }

    private static void createWindow() {

        frame = new JFrame("Java Zoo Simulator");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(650, 550);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        // Header and zoo clock
        JPanel headerPanel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("Zoo Simulator", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        clockLabel = new JLabel("", SwingConstants.CENTER);
        clockLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(clockLabel, BorderLayout.SOUTH);

        frame.add(headerPanel, BorderLayout.NORTH);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();

        JButton feedButton = new JButton("Feed");
        JButton statusButton = new JButton("Status");
        JButton quitButton = new JButton("Quit");

        feedButton.addActionListener(e -> feedAnimals());
        statusButton.addActionListener(e -> displayStatus());
        quitButton.addActionListener(e -> quitZoo());

        buttonPanel.add(feedButton);
        buttonPanel.add(statusButton);
        buttonPanel.add(quitButton);

        frame.add(buttonPanel, BorderLayout.SOUTH);

        // Handle closing the window
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quitZoo();
            }
        });

        frame.setVisible(true);
        updateClock();
    }

    // Prints to the console and updates the GUI output area
    private static void output(String message) {

        System.out.println(message);

        if (outputArea != null) {
            outputArea.append(message + "\n");
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        }
    }

    // Advances the simulation by one hour
    private static void advanceHour() {

        zooTime = zooTime.plusHours(1);

        output("\n========== ONE HOUR HAS PASSED ==========");

        // Check elephants that were already below 70% health
        for (Animal animal : animals) {
            if (animal instanceof Elephant && animal.isAlive()) {
                ((Elephant) animal).checkRecovery();
            }
        }

        // Apply random damage to living animals
        for (Animal animal : animals) {

            if (!animal.isAlive()) {
                continue;
            }

            float damage = ThreadLocalRandom.current().nextFloat(0, 20.01f);

            float previousHealth = animal.getHealth();

            animal.takeDamage(damage);

            if (!animal.isAlive()) {
                output(animal.getType() + " " + animal.getId()
                        + " has died!");
            } else if (previousHealth != animal.getHealth()) {
                output(animal.getType() + " " + animal.getId()
                        + " has taken " + String.format("%.2f", damage)
                        + "% damage.");
            }
        }

        updateClock();
        displayStatus();
    }

    // Feeds all living animals
    private static void feedAnimals() {

        output("\n========== FEEDING ANIMALS ==========");

        float monkeyFood = randomFoodAmount();
        float giraffeFood = randomFoodAmount();
        float elephantFood = randomFoodAmount();

        output("Monkey food: " + String.format("%.2f", monkeyFood) + "%");
        output("Giraffe food: " + String.format("%.2f", giraffeFood) + "%");
        output("Elephant food: " + String.format("%.2f", elephantFood) + "%");

        for (Animal animal : animals) {

            if (!animal.isAlive()) {
                continue;
            }

            if (animal instanceof Monkey) {
                animal.feed(monkeyFood);
            } else if (animal instanceof Giraffe) {
                animal.feed(giraffeFood);
            } else if (animal instanceof Elephant) {
                animal.feed(elephantFood);
            }
        }

        displayStatus();
    }

    // Generates a random feeding percentage between 10 and 25
    private static float randomFoodAmount() {
        return ThreadLocalRandom.current().nextFloat(10, 25.01f);
    }

    // Displays all animals, including dead animals
    private static void displayStatus() {

        output("\n========== ZOO STATUS ==========");
        output("Zoo time: " + zooTime.format(timeFormatter));

        int livingCount = 0;
        int deadCount = 0;

        for (Animal animal : animals) {

            output(animal.getType() + " " + animal.getId()
                    + " | Health: " + String.format("%.2f", animal.getHealth())
                    + "% | Status: " + animal.getStatus());

            if (animal.isAlive()) {
                livingCount++;
            } else {
                deadCount++;
            }
        }

        output("--------------------------------");
        output("Living animals: " + livingCount);
        output("Dead animals: " + deadCount);
        output("Total animals: " + animals.size());
        output("================================");

        updateClock();
    }

    // Updates the displayed zoo clock
    private static void updateClock() {

        if (clockLabel != null) {
            clockLabel.setText(
                    "Zoo Time: " + zooTime.format(timeFormatter)
            );
        }
    }

    // Stops the simulation and closes the application
    private static void quitZoo() {

        output("\nClosing Zoo Simulator...");

        scheduler.shutdownNow();

        if (frame != null) {
            frame.dispose();
        }

        System.exit(0);
    }
}
