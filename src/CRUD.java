import java.io.*;
import java.util.*;

//The CRUD class manages Cat breed records, allowing users to Create, Read, Update, Delete
// as well as calculate suitability scores and upload cat data from a file
public class CRUD {
    // Attributes
    private List<Cat> cats;
    private Scanner sc;
    private InputValidator validator;

    // Constructor
    public CRUD() {
        this.cats = new ArrayList<>();
        this.sc = new Scanner(System.in);
        this.validator = new InputValidator(sc);
    }

    // ================= Helper: Suitability Score =================
    // Calculates a "suitability score" for a cat based on average weight, lifespan, and energy level
    private String calculateSuitability(double averageWeightKg, int lifespan, int energyLevel) {
        double avg = (averageWeightKg + lifespan + energyLevel) / 3.0;
        if (avg <= 2.5) return "Low";
        else if (avg <= 3.5) return "Medium";
        else return "High";
    }

    // ================= Add Cat Manually =================
    public void addCat() {
        // Prompts the user to enter all details for a new cat breed and adds it to the list
        int breedID = validator.getInt("Enter Breed ID (numbers only): ");
        String name = validator.getString("Enter Breed Name: ");
        String origin = validator.getString("Enter Breed Origin: ");
        double averageWeightKg = validator.getDouble("Enter Breed Average Weight (kg): ");
        int lifespan = validator.getInt("Enter Breed Lifespan (years): ");
        boolean hypoallergenic = validator.getBoolean("Is the Breed Hypoallergenic (true/false): ");
        String description = validator.getDescription("Enter Breed Description: ");
        int energyLevel = validator.getIntInRange("Enter Breed Energy Level (1-5): ", 1, 5);

        String suitabilityScore = calculateSuitability(averageWeightKg, lifespan, energyLevel);

        cats.add(new Cat(breedID, name, origin, averageWeightKg, lifespan, hypoallergenic, description, energyLevel, suitabilityScore));
        System.out.println("Cat breed added successfully with Suitability Score: " + suitabilityScore);
    }

    // ================= Display All Cats =================
    // Returns a formatted string listing all cat breeds, or a message if the list is empty
    public String displayAll() {
        if (cats.isEmpty()) {
            return "No Cat Breed in the system.";
        }
        StringBuilder result = new StringBuilder("\n--- Cat Breed List ---\n");
        for (Cat c : cats) {
            result.append(c.display()).append("\n");
        }
        return result.toString();
    }

    // ================= Update Cat =================
    // Updates a cat breed's details based on its Breed ID
    public void updateCat() {
        int breedID = validator.getInt("Enter Breed ID to update: ");
        for (Cat c : cats) {
            if (c.getBreedID() == breedID) {
                c.setName(validator.getString("New Name: "));
                c.setOrigin(validator.getString("New Origin: "));
                c.setAverageWeightKg(validator.getDouble("New Average Weight (kg): "));
                c.setLifespanYear(validator.getInt("New Lifespan (years): "));
                c.setHypoallergenic(validator.getBoolean("New Hypoallergenic status (true/false): "));
                c.setDescription(validator.getDescription("New Description: "));
                int newEnergyLevel = validator.getIntInRange("New Energy Level (1-5): ", 1, 5);
                c.setEnergyLevel(newEnergyLevel);

                // Recalculate and update suitability score
                String newScore = calculateSuitability(c.getAverageWeightKg(), c.getLifespanYear(), c.getEnergyLevel());
                c.setSuitabilityScore(newScore);

                System.out.println("Cat breed updated successfully. New Suitability Score: " + newScore);
                return;
            }
        }
        System.out.println("Cat Breed not found.");
    }

    // ================= Delete Cat =================
    // Deletes a cat breed based on Breed ID
    public void deleteCat() {
        int breedID = validator.getInt("Enter Breed ID to delete: ");
        boolean removed = cats.removeIf(c -> c.getBreedID() == breedID);
        if (removed) System.out.println("Cat Breed ID " + breedID + " deleted successfully!");
        else System.out.println("Cat Breed ID " + breedID + " not found!");
    }

    // ================= Calculate Suitability Score =================
    // Allows the user to recalculate the suitability score for a specific cat breed
    public void calculateSuitabilityScore() {
        int breedID = validator.getInt("Enter Breed ID to calculate score for: ");
        for (Cat c : cats) {
            if (c.getBreedID() == breedID) {
                String score = calculateSuitability(c.getAverageWeightKg(), c.getLifespanYear(), c.getEnergyLevel());
                c.setSuitabilityScore(score);
                System.out.println("Calculated Suitability Score for " + c.getName() + ": " + score);
                return;
            }
        }
        System.out.println("Cat Breed not found.");
    }

    // ================= Upload Cats from File (No validation) =================
    // Reads cat breed data from a text file and adds them to the list
    // Each cat requires 8 lines in the correct format
    public void uploadCatsFromFile() {
        Scanner fileScanner = new Scanner(System.in);
        System.out.print("Enter file name (e.g., CatBreed.txt): ");
        String filePath = fileScanner.nextLine(); // No validation, accepts any file name

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int count = 0;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // Read 8 lines for each cat
                String breedIDLine = line;
                String nameLine = br.readLine();
                String originLine = br.readLine();
                String weightLine = br.readLine();
                String lifespanLine = br.readLine();
                String hypoLine = br.readLine();
                String descLine = br.readLine();
                String energyLine = br.readLine();

                // Parse each line to extract values
                int breedID = Integer.parseInt(breedIDLine.split(":")[1].trim());
                String name = nameLine.split(":")[1].trim();
                String origin = originLine.split(":")[1].trim();
                double averageWeightKg = Double.parseDouble(weightLine.split(":")[1].trim());
                int lifespanYear = Integer.parseInt(lifespanLine.split(":")[1].trim());
                boolean hypoallergenic = Boolean.parseBoolean(hypoLine.split(":")[1].trim());
                String description = descLine.split(":")[1].trim();
                int energyLevel = Integer.parseInt(energyLine.split(":")[1].trim());

                String suitabilityScore = calculateSuitability(averageWeightKg, lifespanYear, energyLevel);

                cats.add(new Cat(breedID, name, origin, averageWeightKg, lifespanYear, hypoallergenic, description, energyLevel, suitabilityScore));
                count++;
            }
            System.out.println("Successfully loaded " + count + " cat breeds from file!");
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Error parsing file: Please make sure the format matches exactly.");
        }
    }

    // ================= Add Cat Menu =================
    // Provides a menu to either upload cats from a file or enter data manually
    private void addCatMenu() {
        System.out.println("\n--- Add Cat Breed Menu ---");
        System.out.println("1. Upload File");
        System.out.println("2. Enter Data Manually");
        int option = validator.getInt("Enter choice: ");
        switch (option) {
            case 1:
                uploadCatsFromFile();
                break;
            case 2:
                addCat();
                break;
            default:
                System.out.println("Invalid choice. Returning to main menu.");
        }
    }

    // ================= Main Menu =================
    // Provides the main menu for all CRUD operations
    public void runCat() {
        int choice;
        do {
            System.out.println("\n--- Cat Breed Management Menu ---\n");
            System.out.println("1. Add Breed");
            System.out.println("2. View All Breeds");
            System.out.println("3. Update Breeds");
            System.out.println("4. Delete Breeds");
            System.out.println("5. Calculate Suitability Score");
            System.out.println("6. Exit");

            choice = validator.getInt("Enter choice: ");

            switch (choice) {
                case 1:
                    addCatMenu();
                    break;
                case 2:
                    System.out.println(displayAll());
                    break;
                case 3:
                    updateCat();
                    break;
                case 4:
                    deleteCat();
                    break;
                case 5:
                    calculateSuitabilityScore();
                    break;
                case 6:
                    System.out.println("Exiting system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 6.");
            }
        } while (choice != 6);
        sc.close();
    }

    // ================= Main Method =================
    // Entry point for the program
    public static void main(String[] args) {
        CRUD manager = new CRUD();
        manager.runCat();
    }
}
