import javax.sound.sampled.*;
import java.io.File;
/**
 * The tetris class that supports playing a game of tetris, using the block class
 * 
 * @author  Kyle Li
 * @version 3/20/23
 */
public class Tetris implements ArrowListener {

    private MyBoundedGrid<Block> grid;
    private TetrisBlockDisplay display;
    private Tetrad curr;
    private boolean gameState;
    private int totalRowsCleared;
    private int points;
    private Clip music;

    /**
     * The constructor for the tetris class
     */
    public Tetris()
    {
        grid = new MyBoundedGrid(20, 10);

        display = new TetrisBlockDisplay(grid);

        totalRowsCleared = 0;
        points = 0;

        display.setTitle("Tetris: lvl 1, 0 pts");

        display.setArrowListener(this);
        curr = new Tetrad(grid);
        gameState = true;

        try 
        {
            music = AudioSystem.getClip();
            File file = new File("tetristheme.wav");
            AudioInputStream ais = AudioSystem.getAudioInputStream(file.toURI().toURL());
            music.open(ais);
            music.loop(Clip.LOOP_CONTINUOUSLY);
            music.start();
        } 
        catch (Exception e)
        {
            throw new RuntimeException("failed");
        }

        display.showBlocks();
    }

    /**
     * Accessor for the game state
     * 
     * @return  a boolean value indicating if the game is still going or not
     */
    public boolean getGameState()
    {
        return gameState;
    }

    /**
     * When the up key pressed, rotates the current tetrad 90 degrees 
     */
    public void upPressed()
    {
        curr.rotate();
        display.showBlocks();
    }
    /**
     * Shifts the current tetrad down by one block when down key is pressed
     */
    public void downPressed()
    {
        curr.translate(1, 0);
        display.showBlocks();
    }
    /**
     * Shifts the current tetrad left by one block when left key is pressed
     */
    public void leftPressed()
    {
        curr.translate(0, -1);
        display.showBlocks();
    }
    /**
     * Shifts the current tetrad right by one block when right key is pressed
     */
    public void rightPressed()
    {
        curr.translate(0, 1);
        display.showBlocks();
    }

    /**
     * Shifts the current tetrad as far down as possible when space is pressed
     */
    public void spacePressed()
    {
        while(curr.translate(1, 0));
        display.showBlocks();
    }

    /**
     * Checks if a given row in the grid is full or not
     * 
     * @param row   the row to check
     * 
     * @precondition 0 <= row < number of rows
     * @postcondition Returns true if every cell in the
     *                given row is occupied;
     *                returns false otherwise.
     * @return a boolean value indicating if the row is full
     */
    private boolean isCompletedRow(int row)
    {
        for(int col = 0; col < grid.getNumCols(); col++)
            if(grid.get(new Location(row, col)) == null)
                return false;
        return true;
    }
    /**
     * Checks the given row, and clears it if it's full
     * 
     * @param row   the row to be checked
     * 
     * @precondition: 0 <= row < number of rows;
     *                given row is full of blocks
     * @postcondition Every block in the given row has been
     *                removed, and every block above row
     *                has been moved down one row.
     */
    private void clearRow(int row)
    {
        for(int i = 0; i < grid.getNumCols(); i++)
            grid.put(new Location(row, i), null);
    }

    /**
     * Clears all completed rows from the grid
     * 
     * @postcondition All completed rows have been cleared.
     */
    private void clearCompletedRows()
    {
        int rowsCleared = 0;
        for(int row = 0; row < grid.getNumRows(); row++)
        {
            if(isCompletedRow(row))
            {
                rowsCleared++;
                totalRowsCleared++;

                clearRow(row);

                if(row == 0)
                    continue;
                 
                for(int col = 0; col < grid.getNumCols(); col++)
                {
                    int row2 = row - 1;
                    while(grid.get(new Location(row2, col)) != null && grid.get(new Location(row2 + 1, col)) == null)
                    {
                        Block temp = grid.remove(new Location(row2, col));
                        grid.put(new Location(row2 + 1, col), temp);
                        row2--;
                    }
                }
                display.showBlocks();
            }
        }
        if(rowsCleared == 1)
            points += 40;
        else if(rowsCleared == 2)
            points += 100;
        else if(rowsCleared == 3)
            points += 300;
        else if(rowsCleared == 4)
            points += 1200;
        int level = 1 + (totalRowsCleared / 10);
        display.setTitle("Tetris: lvl " + level + ", " + points + " pts");
    }

    /**
     * Moves in tetris--moves the block down once, if the block
     * is unable to move check for completed rows and remove them. 
     * If the game is lost / level 10 is reached, end the game.
     */
    public void play()
    {
        try
        {
            if(totalRowsCleared >= 100)
            {
                System.out.println("YOU WIN");
                gameState = false;
                display.setArrowListener(null);
                return;
            }
            else
            {
                Thread.sleep(1000 - (totalRowsCleared / 10) * 100);
            }
            
            if(!curr.translate(1, 0))
            {
                curr = null;
                clearCompletedRows();
                for(int col = 0; col < grid.getNumCols(); col++)
                {
                    if(grid.get(new Location(0, col)) != null)
                    {
                        System.out.println("GAME OVER");
                        gameState = false;
                        display.setArrowListener(null);
                        music.stop();
                        return;
                    }
                }
                curr = new Tetrad(grid);
            }
            display.showBlocks();
        }
        catch(InterruptedException e)
        {
            //ignore
        }
    }
    
    public static void main(String[] args)
    {
        Tetris t = new Tetris();
        while(t.getGameState())
            t.play();
    }
}