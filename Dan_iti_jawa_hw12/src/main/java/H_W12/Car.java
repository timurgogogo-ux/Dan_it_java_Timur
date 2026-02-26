package H_W12;

public class Car {
    public String name;
    public int sped;
    private static int counter;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSped() {
        return sped;
    }

    public void setSped(int sped) {
        this.sped = sped;
    }

    public static int getCounter() {
        return counter;
    }

    public static void setCounter(int counter) {
        Car.counter = counter;
    }

    @Override
    public String toString() {
        return "Car{" +
                "name='" + name + '\'' +
                ", sped=" + sped +
                '}';
    }

    public Car(String name, int sped) {
        this.name = name;
        this.sped = sped;
        counter++;
    }
}


