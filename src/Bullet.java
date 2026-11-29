public class Bullet {
    int tick = 0;

    int x, y ;
    int dx, dy;

    boolean alive = true;


    static final int TICKS_PER_MOVE = 1;
    static final int MAX_TICK = 60;



    Bullet(int x, int y, int dx, int dy) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
    }

    void tick(char[][] tiles) {
        this.tick += 1;

        if (tick > MAX_TICK) {
            alive = false;
            return;
        }

        if (tick % TICKS_PER_MOVE != 0) return;

        int nx = x + dy;
        int ny = y + dy;

         if (ny < 0 || ny >= tiles.length || nx < 0 || nx >= tiles[0].length) {
            alive = false;
            return;
        }

        
        if (tiles[ny][nx] != '.') {
            alive = false;
            return;
        }

        x = nx;
        y = ny;

    }
}
