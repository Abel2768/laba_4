package org.example;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReaderBuilder;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

public class CsvReaderExample {

    public List<Person> readPeopleFromCsv(String csvFilePath, char separator) throws IOException, CsvValidationException {
        List<Person> people = new ArrayList<>();
        Map<String, Department> departments = new HashMap<>();

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(csvFilePath)) {
            if (in == null) {
                throw new FileNotFoundException("File not found in resources: " + csvFilePath);
            }

            try (CSVReader reader = new CSVReaderBuilder(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .withCSVParser(new CSVParserBuilder().withSeparator(separator).build())
                    .build()) {

                // Пропускаем заголовок (если есть)
                reader.readNext();

                String[] nextLine;
                while ((nextLine = reader.readNext()) != null) {
                    if (nextLine.length < 6) {
                        System.out.println("Skipping line (insufficient data): " + Arrays.toString(nextLine));
                        continue;
                    }

                    try {
                        int id = Integer.parseInt(nextLine[0].trim());
                        String name = nextLine[1].trim();
                        String gender = nextLine[2].trim();

                        // Ручной парсинг даты формата "dd.MM.yyyy"
                        String[] dateParts = nextLine[3].trim().split("\\.");
                        if (dateParts.length != 3) {
                            throw new IllegalArgumentException("Invalid date format: " + nextLine[3]);
                        }
                        int day = Integer.parseInt(dateParts[0]);
                        int month = Integer.parseInt(dateParts[1]);
                        int year = Integer.parseInt(dateParts[2]);
                        LocalDate birthDate = LocalDate.of(year, month, day);

                        String departmentName = nextLine[4].trim();
                        double salary = Double.parseDouble(nextLine[5].trim());

                        Department department = departments.computeIfAbsent(departmentName, Department::new);
                        Person person = new Person(id, name, gender, department, salary, birthDate);
                        people.add(person);

                    } catch (Exception e) {
                        System.out.println("Parsing error in line: " + Arrays.toString(nextLine));
                        System.out.println("Error: " + e.getMessage());
                    }
                }
            }
        }

        return people;
    }

    public static void main(String[] args) {
        CsvReaderExample reader = new CsvReaderExample();

        try {
            String csvFilePath = "foreign_names.csv";
            char separator = ';';

            List<Person> people = reader.readPeopleFromCsv(csvFilePath, separator);

            System.out.println("Read " + people.size() + " records:");
            for (Person person : people) {
                System.out.println(person);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
