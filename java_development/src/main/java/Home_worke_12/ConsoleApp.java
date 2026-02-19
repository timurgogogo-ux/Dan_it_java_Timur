package Home_worke_12;

public class ConsoleApp {

    public static void main(String[] args) {

        FamilyDao dao = new CollectionFamilyDao();
        FamilyService service = new FamilyService(dao);
        FamilyController controller = new FamilyController(service);

        Woman mother = new Woman("Anna", "Smith", 1985);
        Man father = new Man("John", "Smith", 1980);

        controller.createNewFamily(mother, father);

        controller.displayAllFamilies();

        System.out.println("Families bigger than 2 members:");
        controller.getFamiliesBiggerThan(2)
                .forEach(System.out::println);
    }
}
