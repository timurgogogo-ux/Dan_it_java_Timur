package H_W12;

public class program {
    public static void main(String[] args) {
        Car FirstCar = new Car("BMW", 230);
        Car SecondCar = new Car("Nisan", 330);
        Car rrrr = new Car("rrr", 345);
        System.out.println(FirstCar);
        System.out.println(SecondCar);
        System.out.println(rrrr);
        System.out.println(FirstCar.equals(SecondCar));
        System.out.println(Car.getCounter());
    }
}
