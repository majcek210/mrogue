public class Player {
    int health;
    int score;
    Player() {
        this.health = 100;
        this.score = 0;
    }


    //return isAlive
    boolean damage(int damage) {
        int target = this.health - damage;
        if (target <= 0) {
            this.health = 0;
            return false;
        }
        this.health = target;
        return true;
    }

    void addPoints(int number) {
        this.score += number;
    }
}
