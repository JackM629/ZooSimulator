package sim.animals;


public class Giraffe extends Animal {

    public Giraffe(int id) {
        super(id);
    }

    @Override
    protected void checkHealth() {
        if (getHealth() < 50.0f) {
            die();
        }
    }

    @Override
    public String getType() {
        return "Giraffe";
    }
}
