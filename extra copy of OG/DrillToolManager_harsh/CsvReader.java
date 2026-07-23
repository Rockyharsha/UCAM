import java.io.*;
import java.util.*;

public class CsvReader {

    public static Map<String, List<DrillTemplateDialog.DrillToleranceRule>> readAllTemplates(String fileName) {

    Map<String, List<DrillTemplateDialog.DrillToleranceRule>> templateMap = new LinkedHashMap<>();
    File file = new File(fileName);

    if (!file.exists()) {
        System.out.println("CSV file not found.");
        return templateMap;
    }

    try (Scanner scanner = new Scanner(file)) {

        if (scanner.hasNextLine()) {
            scanner.nextLine(); // Skip header
        }

        while (scanner.hasNextLine()) {

            String line = scanner.nextLine();
            String[] parts = line.split(",");

            if (parts.length >= 6) {

                String templateName = parts[0].trim(); // uppercase key
                String type = parts[1].trim();         // store type in rule

                double fromDia = Double.parseDouble(parts[2]);
                double toDia = Double.parseDouble(parts[3]);
                double tolPlus = Double.parseDouble(parts[4]);
                double tolMinus = Double.parseDouble(parts[5]);

                DrillTemplateDialog.DrillToleranceRule rule =
                        new DrillTemplateDialog.DrillToleranceRule();

                rule.type = type;     //important
                rule.fromDia = fromDia;
                rule.toDia = toDia;
                rule.tolPlus = tolPlus;
                rule.tolMinus = tolMinus;

                // Group by templateName only
                templateMap.computeIfAbsent(templateName, k -> new ArrayList<>()).add(rule);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return templateMap;
}
}