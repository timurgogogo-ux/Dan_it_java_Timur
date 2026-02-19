package Home_worke_12;

public class Pet {

    protected String nickname;
    protected int age;

    public Pet(String nickname, int age) {
        this.nickname = nickname;
        this.age = age;
    }

    public void respond() {
        System.out.println("Hello, owner!");
    }

    @Override
    public String toString() {
        return "Pet{nickname='" + nickname + "', age=" + age + "}";
    }
}
