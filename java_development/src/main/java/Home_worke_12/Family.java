package Home_worke_12;

import java.util.ArrayList;
import java.util.List;

public class Family {

    private Human mother;
    private Human father;
    private List<Human> children = new ArrayList<>();
    private Pet pet;

    public Family(Human mother, Human father) {
        this.mother = mother;
        this.father = father;
    }

    public void addChild(Human child) {
        children.add(child);
    }

    public void bornChild(String maleName, String femaleName) {
        String name = Math.random() > 0.5 ? maleName : femaleName;
        children.add(new Human(name, father.surname, 2024));
    }

    public int countFamily() {
        return 2 + children.size();
    }

    public List<Human> getChildren() {
        return children;
    }

    public void removeChildrenOlderThan(int age) {
        children.removeIf(child -> child.getAge() > age);
    }

    public String prettyFormat() {
        return "Mother: " + mother +
                "\nFather: " + father +
                "\nChildren: " + children +
                "\nPet: " + pet;
    }

    @Override
    public String toString() {
        return prettyFormat();
    }
}
