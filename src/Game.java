import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import java.util.ArrayList;
import java.util.List;

public class Game {

    static final int W = 40, H = 10;
    static final int RGW = 40, RGH = 40; //how many cells / rooms there can be
    static final int fps = 20;
    static boolean gameActive = true;

    // Score

    static Player player = new Player();



    enum RoomType {
        Start,
        HorizontalHall,
        MainHall;
    }

    public enum CordDirecton {
        N, S, E, W
    }

    static public class RoomIndex {
        int x;
        int y;

        RoomIndex(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
  
    static class GameRoom {
        char[][] titles;

        RoomType type;

        boolean visited = false;

        List<Enemy> enemies = new ArrayList<>();


        GameRoom(RoomType type) {
            this.type = type;
            this.titles = new char[H][W];

            generate();
        }

        void generate() {

            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    if ( x == 0 || x == W -1 || y == 0 || y == H - 1) {
                        titles[y][x] = '#';
                    } else {
                        titles[y][x] = '.';
                    }
                }
            }

            switch (type) {

                case Start:
                    generateStartRoom();
                    break;
                case MainHall:
                    generateMainHall();
                    break;
                case HorizontalHall:
                    generateHorizontalHall();
                    break;
            }
        }
            
        private void generateStartRoom() {
            // fisrt do something for start room
            addDoor(CordDirecton.E);
        }
        private void generateMainHall() {
            addDoor(CordDirecton.E);
            addDoor(CordDirecton.N);
            addDoor(CordDirecton.S);
            addDoor(CordDirecton.W);

            int enemyCount = 1 + (int)(Math.random() * 3); // 1 to 3 enemies

            for (int i = 0; i < enemyCount; i++) {
                Enemy enemy = new Enemy();
                // spawn away from the walls so it never sits on a door entry spot
                enemy.x = 5 + (int)(Math.random() * (W - 10));
                enemy.y = 2 + (int)(Math.random() * (H - 4));
                enemies.add(enemy);
            }
            //draw it somehow
        }
        private void generateHorizontalHall() {
                //do something here 
                addDoor(CordDirecton.E);
        }

        
        void addDoor(CordDirecton direction) {

            switch (direction) {

                case N:
                    titles[0][W / 2] = '-';
                    break;

                case S:
                    titles[H - 1][W / 2] = '-';
                    break;

                case E:
                    titles[H / 2][W - 1] = '|';
                    break;

                case W:
                    titles[H / 2][0] = '|';
                    break;
            }
        }
    }


    static GameRoom[][] rooms = new GameRoom[RGH][RGW];
    static RoomIndex currentRoom = new RoomIndex(
        RGW / 2,
        RGH / 2
    );

    static int px =  W / 2;
    static int py = H / 2;
    private static char latestInput = ' ';

    static List<Bullet> bullets = new ArrayList<>();
    static CordDirecton facing = CordDirecton.E; // last direction the player moved

    static final int ENEMY_MOVE_EVERY = 10; // frames between enemy steps (0.5 s at 20 fps)
    static int enemyTimer = 0;

    
    static GameRoom retriveRoom(int xIndex, int yIndex) {
        if (xIndex < 0 || xIndex >= RGW || yIndex < 0 || yIndex >= RGH) {
            return null;
        }

        return rooms[yIndex][xIndex];
    }

    static boolean validateRoom(int x, int y) {
        return x >= 0 && x < RGW && y >= 0 && y < RGH;
    }

    static RoomType generateRoomType() {

        int chose = (int)(Math.random() * 101); // found this formula on some wiki

        if (chose > 50) {
            return RoomType.HorizontalHall;
        }
        // decide here some how
        return RoomType.MainHall;
    }

    static GameRoom createRoom(int x, int y, RoomType type) {

        if (!validateRoom(x, y)) {
            return null;
        }

        if (rooms[y][x] != null) {
            return rooms[y][x];
        }

        GameRoom room = new GameRoom(type);

        rooms[y][x] = room;

        return room;
    }


    static GameRoom guaranteRoom(int x, int y) {
        if (!validateRoom(x, y)) {
            return null;
        }

        GameRoom room = retriveRoom(x, y);

        if (room == null) {
            room = createRoom(x, y, generateRoomType());
        }

        return room;
    }

    //connect the rooms

    static int getRoomX(CordDirecton direction) {
        switch (direction) {
            case E:
                return 1;
            case W:
                return -1;
            default: 
                return 0;
        }
    }

    static int getRoomY(CordDirecton directon) {

        switch (directon) {

            case S:
                return 1;
            case N:
                return -1;
            default:
                return 0;
        }
    }

    static CordDirecton reverseDirection(CordDirecton direction) {
        switch (direction) {
            case N:
                return CordDirecton.S;
            case S:
                return CordDirecton.N;
            case E:
                return CordDirecton.W;
            case W:
                return CordDirecton.E;
        }
        return null;
    }

    static void connectTwoRooms(int x, int y, CordDirecton direction) {
        int nextX = x + getRoomX(direction);
        int nextY = y + getRoomY(direction);

        if (!validateRoom(nextX, nextY)) return;

        GameRoom current = retriveRoom(x, y);
        GameRoom next = guaranteRoom(nextX, nextY);

        if (current == null || next == null) return;

        current.addDoor(direction);
        next.addDoor(reverseDirection(direction));
    }

    static boolean changeRoom(CordDirecton direction) {
        int nextX = currentRoom.x + getRoomX(direction);
        int nextY = currentRoom.y + getRoomY(direction);

        if (!validateRoom(nextX, nextY)) return false;

        GameRoom current = retriveRoom(
            currentRoom.x,
            currentRoom.y
        );

        GameRoom next = guaranteRoom(nextX, nextY);

        if (current == null || next == null) {
            return false;
        }

        connectTwoRooms(currentRoom.x, currentRoom.y, direction);

        currentRoom.x = nextX;
        currentRoom.y = nextY;

        bullets.clear();
        enemyTimer = 0;

        switch (direction) { 

            case E:
                px = 1;
                py = H / 2;
                break;

            case W:
                px = W - 2;
                py = H / 2;
                break;

            case N:
                px = W / 2;
                py = H - 2;
                break;

            case S:
                px = W / 2;
                py = 1;
                break;
        }

        next.visited = true;

        return true;

    }

    private static void gameOver() {
        System.out.print("\033[?25l\033[2J\033[H");
        System.out.flush();

        gameActive = false;

        System.out.println("------------------------------");
        System.out.println("           Game over!         ");
        System.out.println("------------------------------");
        System.out.println("You finished with score: " + player.score);

    }

    private static void removeHeath(int numb) {
        boolean isAlive = player.damage(numb);

        if (!isAlive) gameOver();

    }

    private static void shoot() {
        //projective logic here
        GameRoom room = retriveRoom(currentRoom.x, currentRoom.y);
        if (room == null) return;

        int dx = getRoomX(facing);
        int dy = getRoomY(facing);
        int bx = px + dx;
        int by = py + dy;

        if (bx < 0 || bx >= W || by < 0 || by >= H) return;
        if (room.titles[by][bx] != '.') return; // standing against a wall

        bullets.add(new Bullet(bx, by, dx, dy));
    }

    private static void updateBullets() {
        GameRoom room = retriveRoom(currentRoom.x, currentRoom.y);
        if (room == null) return;

        for (Bullet b : bullets) {
            hitEnemy(room, b); // enemy may have walked onto the bullet
            b.tick(room.titles);
            hitEnemy(room, b);
        }
        bullets.removeIf(b -> !b.alive);
        room.enemies.removeIf(e -> e.dead);
    }

    private static void hitEnemy(GameRoom room, Bullet b) {
        if (!b.alive) return;

        Enemy enemy = enemyAt(room, b.x, b.y);
        if (enemy != null) {
            player.score += enemy.hit();
            b.alive = false;
        }
    }

    private static Enemy enemyAt(GameRoom room, int x, int y) {
        for (Enemy e : room.enemies) {
            if (!e.dead && e.x == x && e.y == y) return e;
        }
        return null;
    }

    private static void updateEnemies() {
        GameRoom room = retriveRoom(currentRoom.x, currentRoom.y);
        if (room == null) return;

        enemyTimer++;
        if (enemyTimer < ENEMY_MOVE_EVERY) return;
        enemyTimer = 0;

        for (Enemy e : room.enemies) {
            if (e.dead) continue;

            int distX = px - e.x;
            int distY = py - e.y;

            // step one tile toward the player, along the longer axis first
            int nx = e.x;
            int ny = e.y;
            if (Math.abs(distX) >= Math.abs(distY)) {
                nx += Integer.signum(distX);
            } else {
                ny += Integer.signum(distY);
            }

            if (nx == px && ny == py) {
                removeHeath(1); // enemy attacks instead of moving onto the player
                if (!gameActive) return;
                continue;
            }

            if (room.titles[ny][nx] == '.' && enemyAt(room, nx, ny) == null && !isBulletAt(nx, ny)) {
                e.x = nx;
                e.y = ny;
            }
        }
    }

    private static boolean isBulletAt(int x, int y) {
        for (Bullet b : bullets) {
            if (b.x == x && b.y == y) return true;
        }
        return false;
    }


    private static void render() {
        GameRoom room = retriveRoom(currentRoom.x, currentRoom.y);

        if (room == null) return;

        
        for (int y = 0; y < H; y++) {

            StringBuilder line = new StringBuilder();

            for (int x = 0; x < W; x++) {

                if (x == px && y == py) {
                    line.append('@');
                } else if (enemyAt(room, x, y) != null) {
                    line.append('E');
                } else if (isBulletAt(x, y)) {
                    line.append('*');
                } else {
                    line.append(room.titles[y][x]);
                }
            }

            System.out.println(line);
        }

        System.out.println("Room: (" + currentRoom.x + ", " + currentRoom.y + ") | Pos: (" + px + ", " + py + ")");

        System.out.println("Health: " + player.health + " | Score: " + player.score);

        
    }


    public enum gameCordinate { X , Y }

    private static boolean move(CordDirecton direction) {
        facing = direction;

        int targetX = px;
        int targetY = py;

        switch (direction) {

            case N:
                targetY--;
                break;
            case S: 
                targetY++;
                break;
            case E:
                targetX++;
                break;
            case W:
                targetX--;
                break;
        }

        GameRoom room = retriveRoom(currentRoom.x, currentRoom.y);

        if (room == null) {
            return false;
        }
        if (targetX < 0 || targetX >= W ||
            targetY < 0 || targetY >= H) {

            return false;
        }

        char targetTile = room.titles[targetY][targetX];

        if (targetTile == '#') {
            return false;
        }

        if (targetTile == '|' || targetTile == '-') {

            CordDirecton doorDirection = null;

            if (targetX == W - 1) {
                doorDirection = CordDirecton.E;
            } else if (targetX == 0) {
                doorDirection = CordDirecton.W;
            } else if (targetY == 0) {
                doorDirection = CordDirecton.N;
            } else if (targetY == H - 1) {
                doorDirection = CordDirecton.S;
            }

            if (doorDirection == null) {
                return false;
            }

            return changeRoom(doorDirection);
        }

        if (enemyAt(room, targetX, targetY) != null) {
            return false; // can't walk into an enemy
        }

        px = targetX;
        py = targetY;


        return true;


    }

    static final long frameWait = 1000 / fps;


    public static void game() {


        createRoom(currentRoom.x, currentRoom.y, RoomType.Start);
    
        try (Terminal terminal = TerminalBuilder.builder()
            .system(true)
            .jansi(false)
            .jna(false)
            .build()
        ) {
            terminal.enterRawMode();
            
            System.out.println("-----------------------------------------------------");
            System.out.println("Welcome to mrogue");
            System.out.println("Tap(NOT HOLD) WASD for movement | e to shoot | @ - you | E - enemy | q to quit");
            System.out.println("Get as much points as you can!");
            System.out.println("-----------------------------------------------------");
            System.out.println("Press any key to continue | v1(alpha) | made by @majcek210");


            terminal.reader().read();
        while (true) {

            int key = terminal.reader().read(1); // waits max 1 ms, returns negative if no key
            if (key >= 0) {
                latestInput = (char) key;
            } else {
                latestInput = ' ';
            }

            switch (latestInput) {
                case 'q':
                    gameActive = false;
                    gameOver();
                    break;
                case 'w':
                    move(CordDirecton.N);
                    break;
                case 's':
                    move(CordDirecton.S);
                    break;
                case 'd':
                    move(CordDirecton.E);
                    break;
                case 'a':
                    move(CordDirecton.W);
                    break;
                case 'e':
                    shoot();
                    break;
                
            }
            if (gameActive != true) {
                break;
            }

            updateBullets();
            updateEnemies();

            if (gameActive != true) {
                break;
            }

            long startTime = System.currentTimeMillis();

            System.out.print("\033[?25l\033[2J\033[H");
            System.out.flush();

            render();

            long elapsed = System.currentTimeMillis() - startTime;
            long remainingWait = frameWait - elapsed;

            if (remainingWait > 0) {
                try {
                    Thread.sleep(remainingWait);
                } catch(InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}