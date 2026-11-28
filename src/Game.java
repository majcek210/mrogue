import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import java.util.Scanner;

public class Game {

    static final int W = 40, H = 7;

    static char[][] map = new char[H][W];

    static int px =  W / 2;
    static int py = H / 2;
    private static char latestInput = ' ';

    static int fps = 20;


    private static void draw() {
        for (int yIndex = 0; yIndex < H; yIndex++) {
            for (int xIndex = 0; xIndex < W; xIndex++) {
                if (xIndex == 0 || xIndex == W - 1) {
                    map[yIndex][xIndex] = '#';
                    continue;
                } else if (yIndex == 0 || yIndex == H - 1) {
                    map[yIndex][xIndex] = '#';
                    continue;

                }
                map[yIndex][xIndex] = '.';
            }
        }
        if ((px > 0 && px < W) && (py > 0 && py < H)) {
            map[py][px] = 'o';
        }
    }

    private static void render() {
        for (int yLevel = 0; yLevel < H; yLevel++) {
            System.out.println(map[yLevel]);
        }
    }


    public enum gameCordinate { X , Y }

    private static boolean move(gameCordinate direction, int steps) {
        if (direction == gameCordinate.X) {
            int target = px + steps;

            boolean isValid = (py >= 0 && py < H && target >= 0 && target <= W && map[py][target] != '#');
            if (isValid) {
                px = target;
            }
            return isValid;
        } else if (direction == gameCordinate.Y) {
            int target = py + steps;
            boolean isValid = (px >= 0 && px < W && target >= 0 && target <= H && map[target][px] != '#');

            if (isValid) {
                py = target;
            }
            return isValid;
        }
        return false;
    }

    static final long frameWait = 1000 / fps;


    public static void game() {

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
            draw();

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