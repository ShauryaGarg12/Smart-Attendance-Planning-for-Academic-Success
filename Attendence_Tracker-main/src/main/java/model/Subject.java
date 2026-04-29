package model;

public class Subject {

    private String name;
    private int totalClassesHeld;
    private int classesAttended;
    private int classesPerWeek;

    public Subject(String name, int totalClassesHeld, int classesAttended, int classesPerWeek) {
        this.name = name;
        this.totalClassesHeld = totalClassesHeld;
        this.classesAttended = classesAttended;
        this.classesPerWeek = classesPerWeek;
    }

    public Subject(String name, int classesPerWeek) {
        this.name = name;
        this.totalClassesHeld = 0;
        this.classesAttended = 0;
        this.classesPerWeek = classesPerWeek;
    }

    public void markAttended() {
        this.totalClassesHeld++;
        this.classesAttended++;
    }

    public void markMissed() {
        this.totalClassesHeld++;
    }

    public double getAttendancePercentage() {
        return AttendanceCalculator.calculatePercentage(totalClassesHeld, classesAttended);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTotalClassesHeld() {
        return totalClassesHeld;
    }

    public void setTotalClassesHeld(int totalClassesHeld) {
        if (totalClassesHeld >= 0) {
            this.totalClassesHeld = totalClassesHeld;
        }
    }

    public int getClassesAttended() {
        return classesAttended;
    }

    public void setClassesAttended(int classesAttended) {
        if (classesAttended >= 0 && classesAttended <= this.totalClassesHeld) {
            this.classesAttended = classesAttended;
        }
    }

    public int getClassesPerWeek() {
        return classesPerWeek;
    }

    public void setClassesPerWeek(int classesPerWeek) {
        this.classesPerWeek = classesPerWeek;
    }

    public int getMaxSemesterClasses(int totalWorkingWeeks) {
        return this.classesPerWeek * totalWorkingWeeks;
    }

    @Override
    public String toString() {
        return name + " - Attended: " + classesAttended + "/" + totalClassesHeld;
    }
}
