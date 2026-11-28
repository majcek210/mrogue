import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

public class Game {

    static final int W = 40, H = 10;

    static public class gameRoomIndex {
        int xIndex = 1;
        int yIndex = 1;
    }
  
    static class GameRoom {
        char[][] room;

        GameRoom(int width, int height) {
            room = new char[height][width];
        }
    }

    static GameRoom[][] rooms = new GameRoom[H][W];
    static gameRoomIndex currentRoom = new gameRoomIndex();

    public static GameRoom retriveRoom(int xIndex, int yIndex) {
        return rooms[yIndex][xIndex];
    }

    public static void createRoom(int xIndex, int yIndex) {
        rooms[yIndex][xIndex] = new GameRoom(W,H);
    }



    

    static int px =  W / 2;
    static int py = H / 2;
    private static char latestInput = ' ';

    static int fps = 60;


    private static boolean draw(int xRoomIndex, int yRoomIndex) {
        final GameRoom map = retriveRoom(xRoomIndex, yRoomIndex);
        if (map == null) {
            return false;
        }
        for (int yIndex = 0; yIndex < H; yIndex++) {
            for (int xIndex = 0; xIndex < W; xIndex++) {
                if (xIndex == 0 || xIndex == W - 1) {
                    map.room[yIndex][xIndex] = '#';
                    continue;
                } else if (yIndex == 0 || yIndex == H - 1) {
                    map.room[yIndex][xIndex] = '#';
                    continue;

                }
                map.room[yIndex][xIndex] = '.';
            }
        }
        if ((px > 0 && px < W) && (py > 0 && py < H)) {
            map.room[py][px] = '@';
        }
        return true;
    }

    private static void render() {
        final GameRoom map = retriveRoom(currentRoom.xIndex, currentRoom.yIndex);
        if (map == null) {
            return;
        }
        for (int yLevel = 0; yLevel < H; yLevel++) {
            System.out.println(map.room[yLevel]);
        }
    }


    public enum gameCordinate { X , Y }

    private static boolean move(gameCordinate direction, int steps) {

        final GameRoom map = retriveRoom(currentRoom.xIndex, currentRoom.yIndex);
        if (direction == gameCordinate.X) {
            int target = px + steps;

            boolean isValid = (py >= 0 && py < H && target >= 0 && target <= W && map.room[py][target] != '#');
            if (isValid) {
                px = target;
            }
            return isValid;
        } else if (direction == gameCordinate.Y) {
            int target = py + steps;
            boolean isValid = (px >= 0 && px < W && target >= 0 && target <= H && map.room[target][px] != '#');

            if (isValid) {
                py = target;
            }
            return isValid;
        }
        return false;
    }

    static final long frameWait = 1000 / fps;


    public static void game() {


        createRoom(1,1);
        try (Terminal terminal = TerminalBuilder.builder()
            .system(true)
            .jansi(false)
            .jna(false)
            .build()
        ) {
            terminal.enterRawMode();
            
        while (true) {

            if (terminal.reader().ready()) {
                latestInput = (char) terminal.reader().read();
            } else {
                latestInput = ' ';
            }
            System.out.println(latestInput);

            switch (latestInput) {
                case 'q':
                    break;
                case 'w':
                    move(gameCordinate.Y, -1);
                    break;
                case 's':
                    move(gameCordinate.Y, 1);
                    break;
                case 'd':
                    move(gameCordinate.X, 1);
                    break;
                case 'a':
                    move(gameCordinate.X, -1);
                    break;
                
            }
            if (latestInput == 'q') {
                break;
            }
            long startTime = System.currentTimeMillis();
            draw(currentRoom.xIndex, currentRoom.yIndex);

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