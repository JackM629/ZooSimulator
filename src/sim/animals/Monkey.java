package sim.animals;


public class Monkey extends Animal {

    public Monkey(int id) {
        super(id);
    }

    @Override
    protected void checkHealth() {
        if (getHealth() < 30.0f) {
            die();
        }
    }

    @Override
    public String getType() {
        return "Monkey";
    }
}
