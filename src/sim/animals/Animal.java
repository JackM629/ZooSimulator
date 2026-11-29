package sim.animals;


public abstract class Animal {

    private final int id;
    private float health;
    private boolean alive;

    public Animal(int id) {
        this.id = id;
        this.health = 100.0f;
        this.alive = true;
    }

    public int getId() {
        return id;
    }

    public float getHealth() {
        return health;
    }

    public boolean isAlive() {
        return alive;
    }

    public void takeDamage(float percentage) {

        if (!alive) {
            return;
        }

        health -= health * (percentage / 100.0f);

        if (health < 0) {
            health = 0;
        }

        checkHealth();
    }

    public void feed(float percentage) {

        if (!alive) {
            return;
        }

        health += health * (percentage / 100.0f);

        if (health > 100.0f) {
            health = 100.0f;
        }

        checkHealth();
    }

    protected abstract void checkHealth();

    public abstract String getType();

    public String getStatus() {
        return alive ? "Alive" : "Dead";
    }

    protected void die() {
        alive = false;
        health = 0;
    }
}
