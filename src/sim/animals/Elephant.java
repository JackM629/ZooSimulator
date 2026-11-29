package sim.animals;


public class Elephant extends Animal {

    private boolean recoveryRequired = false;

    public Elephant(int id) {
        super(id);
    }

    @Override
    protected void checkHealth() {
        if (getHealth() < 70.0f) {
            recoveryRequired = true;
        } else {
            recoveryRequired = false;
        }
    }

    public boolean canWalk() {
        return isAlive() && getHealth() >= 70.0f;
    }

    public void checkRecovery() {
        if (recoveryRequired && getHealth() < 70.0f) {
            die();
        }
    }

    @Override
    public String getType() {
        return "Elephant";
    }

    @Override
    public String getStatus() {
        if (!isAlive()) {
            return "Dead";
        }

        if (!canWalk()) {
            return "Cannot walk - recovering";
        }

        return "Alive - walking";
    }
}
