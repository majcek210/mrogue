public class Enemy {
    boolean dead;
    int reward;

    Enemy() {
        this.dead = false;
        this.reward = Math.round((int)(Math.random() * 10));
    }

    int hit() {
        this.dead = true;
        return this.reward;
    }
}
