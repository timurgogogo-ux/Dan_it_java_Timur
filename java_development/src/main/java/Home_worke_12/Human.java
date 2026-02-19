package Home_worke_12;

import java.util.Map;

public class Human {

    protected String name;
    protected String surname;
    protected int year;
    protected int iq;
    protected Map<String, String> schedule;

    public Human(String name, String surname, int year) {
        this.name = name;
        this.surname = surname;
        this.year = year;
    }

    public Human(String name, String surname, int year, int iq, Map<String, String> schedule) {
        this(name, surname, year);
        this.iq = iq;
        this.schedule = schedule;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return 2024 - year;
    }

    @Override
    public String toString() {
        return name + " " + surname + ", age=" + getAge();
    }
}
