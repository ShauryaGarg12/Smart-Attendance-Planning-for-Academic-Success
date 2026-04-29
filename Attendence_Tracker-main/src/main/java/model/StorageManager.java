package model;

import java.io.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {

    private static final String DATA_DIR = "data/";
    private static final String USERS_FILE = DATA_DIR + "users.txt";

    public static String currentUser = "";
    public static int totalWorkingWeeks = 0;

    static {
        File directory = new File("data");
        if (!directory.exists()) {
            directory.mkdir();
        }
    }

    public static boolean registerUser(String username, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[0].equals(username)) {
                    return false;
                }
            }
        } catch (IOException e) {
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            writer.write(username + "," + password);
            writer.newLine();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean loginUser(String username, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[0].equals(username) && parts[1].equals(password)) {
                    currentUser = username;
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println("No users registered yet.");
        }
        return false;
    }

    private static String getUserConfigFile() {
        return DATA_DIR + currentUser + "_config.txt";
    }

    public static boolean loadConfig() {
        File file = new File(getUserConfigFile());
        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            totalWorkingWeeks = Integer.parseInt(reader.readLine().trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void saveConfig(int weeks) {
        totalWorkingWeeks = weeks;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getUserConfigFile()))) {
            writer.write(String.valueOf(weeks));
        } catch (IOException e) {
            System.out.println("Error saving config.");
        }
    }

    private static String getUserDataFile() {
        return DATA_DIR + currentUser + "_data.txt";
    }

    private static String getUserAcademicCalendarFile() {
        return DATA_DIR + currentUser + "_academic_calendar.txt";
    }

    private static String getUserWeeklyTimetableFile() {
        return DATA_DIR + currentUser + "_weekly_timetable.txt";
    }

    public static void saveSubjects(List<Subject> subjects) {
        if (currentUser.isEmpty()) return;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getUserDataFile()))) {
            for (Subject subject : subjects) {
                String line = subject.getName() + "," +
                        subject.getTotalClassesHeld() + "," +
                        subject.getClassesAttended() + "," +
                        subject.getClassesPerWeek();
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static List<Subject> loadSubjects() {
        List<Subject> subjects = new ArrayList<>();
        if (currentUser.isEmpty()) return subjects;

        File file = new File(getUserDataFile());
        if (!file.exists()) return subjects;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    String name = parts[0];
                    int total = Integer.parseInt(parts[1]);
                    int attended = Integer.parseInt(parts[2]);
                    int classesPerWeek = Integer.parseInt(parts[3]);
                    subjects.add(new Subject(name, total, attended, classesPerWeek));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
        return subjects;
    }

    private static String escapeField(String s) {
        if (s == null) return "";
        return s
                .replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private static String unescapeField(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        boolean escaping = false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (escaping) {
                if (ch == 'n') out.append('\n');
                else out.append(ch);
                escaping = false;
            } else {
                if (ch == '\\') escaping = true;
                else out.append(ch);
            }
        }
        if (escaping) out.append('\\');
        return out.toString();
    }

    private static String[] splitEscaped(String line, int expectedParts) {
        List<String> parts = new ArrayList<>(expectedParts);
        StringBuilder current = new StringBuilder();
        boolean escaping = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (escaping) {
                current.append('\\').append(ch);
                escaping = false;
                continue;
            }
            if (ch == '\\') {
                escaping = true;
                continue;
            }
            if (ch == '|' && parts.size() < expectedParts - 1) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        parts.add(current.toString());
        while (parts.size() < expectedParts) parts.add("");
        return parts.toArray(new String[0]);
    }

    public static List<AcademicEvent> loadAcademicEvents() {
        List<AcademicEvent> events = new ArrayList<>();
        if (currentUser.isEmpty()) return events;

        File file = new File(getUserAcademicCalendarFile());
        if (!file.exists()) return events;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = splitEscaped(line, 3);
                LocalDate date = LocalDate.parse(parts[0]);
                String title = unescapeField(parts[1]);
                String notes = unescapeField(parts[2]);
                events.add(new AcademicEvent(date, title, notes));
            }
        } catch (Exception e) {
            System.out.println("Error loading academic calendar: " + e.getMessage());
        }

        return events;
    }

    public static void saveAcademicEvents(List<AcademicEvent> events) {
        if (currentUser.isEmpty()) return;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getUserAcademicCalendarFile()))) {
            for (AcademicEvent ev : events) {
                writer.write(ev.getDate() + "|" + escapeField(ev.getTitle()) + "|" + escapeField(ev.getNotes()));
                writer.newLine();
            }
        } catch (Exception e) {
            System.out.println("Error saving academic calendar: " + e.getMessage());
        }
    }

    public static List<TimetableEntry> loadWeeklyTimetable() {
        List<TimetableEntry> entries = new ArrayList<>();
        if (currentUser.isEmpty()) return entries;

        File file = new File(getUserWeeklyTimetableFile());
        if (!file.exists()) return entries;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = splitEscaped(line, 5);
                DayOfWeek day = DayOfWeek.valueOf(parts[0]);
                LocalTime start = LocalTime.parse(parts[1]);
                LocalTime end = LocalTime.parse(parts[2]);
                String subject = unescapeField(parts[3]);
                String location = unescapeField(parts[4]);
                entries.add(new TimetableEntry(day, start, end, subject, location));
            }
        } catch (Exception e) {
            System.out.println("Error loading weekly timetable: " + e.getMessage());
        }

        return entries;
    }

    public static void saveWeeklyTimetable(List<TimetableEntry> entries) {
        if (currentUser.isEmpty()) return;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getUserWeeklyTimetableFile()))) {
            for (TimetableEntry e : entries) {
                writer.write(
                        e.getDay().name() + "|" +
                                e.getStartTime() + "|" +
                                e.getEndTime() + "|" +
                                escapeField(e.getSubject()) + "|" +
                                escapeField(e.getLocation())
                );
                writer.newLine();
            }
        } catch (Exception e) {
            System.out.println("Error saving weekly timetable: " + e.getMessage());
        }
    }
}