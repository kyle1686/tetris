import java.awt.Color;
import java.util.concurrent.Semaphore;
/**
 * The Tetrad class that contains the different types of Tetris blocks
 * 
 * @author  Kyle Li
 * @version 3/20/23
 */
public class Tetrad {
    
    private Block[] blocks;
    private MyBoundedGrid<Block> gr;
    private Semaphore lock;
    /**
     * The constructor for the Tetrad class. It creates a random new
     * tetrad and puts it into the grid.
     *
     * @param grid  the grid that the tetrad should be initialized in
     */
    public Tetrad(MyBoundedGrid<Block> grid)
    {
        blocks = new Block[4];
        for(int i = 0; i < 4; i++)
            blocks[i] = new Block();
        gr = grid;
        int rand = (int)(Math.random() * 7);
        Location locs[] = new Location[4];

        lock = new Semaphore(1,true);

        //i block
        if(rand == 0)
        {
            for(int i = 0; i < 4; i++)
                blocks[i].setColor(Color.RED);
            
            for(int i = 0; i < 4; i++)
                locs[i] = new Location(i, 4);

            Location temp = locs[0];
            locs[0] = locs[1];
            locs[1] = temp; 

            addToLocations(gr, locs);
        }

        //t block
        if(rand == 1)
        {
            for(int i = 0; i < 4; i++)
                blocks[i].setColor(Color.GRAY);
            
            for(int i = 0; i < 3; i++)
                locs[i] = new Location(0, i + 3);
            locs[3] = new Location(1, 4);

            Location temp = locs[0];
            locs[0] = locs[1];
            locs[1] = temp; 

            addToLocations(gr, locs);
        }

        //o block
        if(rand == 2)
        {
            for(int i = 0; i < 4; i++)
                blocks[i].setColor(Color.CYAN);

            for(int i = 0; i < 2; i++)
                locs[i] = new Location(0, i + 4);
            for(int i = 2; i < 4; i++)
                locs[i] = new Location(1, i + 2);

            addToLocations(gr, locs);
        }

        //l block
        if(rand == 3)
        {
            for(int i = 0; i < 4; i++)
                blocks[i].setColor(Color.YELLOW);

            for(int i = 0; i < 3; i++)
                locs[i] = new Location(i, 4);
            locs[3] = new Location(2, 5);

            Location temp = locs[0];
            locs[0] = locs[1];
            locs[1] = temp; 

            addToLocations(gr, locs);
        }

        //j block
        if(rand == 4)
        {
            for(int i = 0; i < 4; i++)
                blocks[i].setColor(Color.MAGENTA);

            for(int i = 0; i < 3; i++)
                locs[i] = new Location(i, 5);
            locs[3] = new Location(2, 4);

            Location temp = locs[0];
            locs[0] = locs[1];
            locs[1] = temp; 

            addToLocations(gr, locs);
        }
        
        //s block
        if(rand == 5)
        {
            for(int i = 0; i < 4; i++)
                blocks[i].setColor(Color.BLUE);

            for(int i = 0; i < 2; i++)
                locs[i] = new Location(0, i + 4);
            for(int i = 2; i < 4; i++)
                locs[i] = new Location(1, i + 1);

            addToLocations(gr, locs);
        }

        //z block
        if(rand == 6)
        {
            for(int i = 0; i < 4; i++)
                blocks[i].setColor(Color.GREEN);

                for(int i = 0; i < 2; i++)
                locs[i] = new Location(0, i + 3);
            for(int i = 2; i < 4; i++)
                locs[i] = new Location(1, i + 2);

            Location temp = locs[0];
            locs[0] = locs[1];
            locs[1] = temp; 

            addToLocations(gr, locs);
        }
    }
    /**
     * Adds blocks into the grid at the given location to make a tetrad
     * 
     * @param grid  the grid that the blocks should be put in
     * @param locs  the locations at which the blocks should be put in
     * 
     * @precondition blocks are not in any grid;
     *               locs.length = 4.
     * @postcondition The locations of blocks match locs,
     *                and blocks have been put in the grid.
     *
     */
    private void addToLocations(MyBoundedGrid<Block> grid,
    Location[] locs)
    {
        for(int i = 0; i < 4; i++)
            blocks[i].putSelfInGrid(grid, locs[i]);
    }

    /**
     * Removes the tetrad from the grid
     * 
     * @precondition Blocks are in the grid.
     * @postcondition Returns old locations of blocks;
     *                blocks have been removed from grid.
     * 
     * @return  the old locations of the blocks that have been removed
     */
    private Location[] removeBlocks()
    {
        Location locs[] = new Location[4];
        for(int i = 0; i < 4; i++)
        {
            locs[i] = blocks[i].getLocation();
            blocks[i].removeSelfFromGrid();
        }
        return locs;
    }

    /**
     * Checks if the locations in locs are empty and valid locations
     * 
     * @param grid  the grid to check the locations 
     * @param locs  the locations to be checked
     * 
     * @postcondition: Returns true if each of locs is
     *                 valid and empty in grid;
     *                 false otherwise.
     * 
     * @return  a boolean statement indicating whether or not the locs
     *          are valid and the positions at those locs are empty
     */
    private boolean areEmpty(MyBoundedGrid<Block> grid,
    Location[] locs)
    {
        for(Location loc : locs)
            if(!grid.isValid(loc) || !(grid.get(loc) == null))
                return false;
        return true;
    }

    /**
     * Tries to move the current tetrad down deltaRow and sideways deltaCol,
     * returns true if the tetrad was moved correctly and false otherwise
     * 
     * @param deltaRow  the number of rows to shift down
     * @param deltaCol  the number of rows to shift sideways
     * 
     * @postcondition Attempts to move this tetrad deltaRow
     *                rows down and deltaCol columns to the
     *                right, if those positions are valid
     *                and empty; returns true if successful
     *                and false otherwise.
     * 
     * @return  a boolean statement indicating whether or not the translation
     *          was successful
     */
    public boolean translate(int deltaRow, int deltaCol)
    {
        try
        {
            lock.acquire();
            Location locs[] = new Location[4];
            for(int i = 0; i < 4; i++)
                locs[i] = new Location(blocks[i].getLocation().getRow() + deltaRow, blocks[i].getLocation().getCol() + deltaCol);

            Location temp[] = removeBlocks();
            if(!areEmpty(gr, locs))
            {
                addToLocations(gr, temp);
                return false;
            }
        
            addToLocations(gr, locs);
            return true;
        }
        catch (InterruptedException e)
        {
            // did not modify the tetrad
            return false;
        }
        finally
        {
            lock.release();
        }

    }

    /**
     * Rotates the tetrad 90 degrees clockwise if it can be rotated
     * into a valid location
     * 
     * @postcondition Attempts to rotate this tetrad
     * clockwise by 90 degrees about its
     * center, if the necessary positions
     * are empty; returns true if successful
     * and false otherwise.
     * 
     * @return  a boolean value indicating whether or not the tetrad
     *          has been successfully rotated
     */
    public boolean rotate()
    {
        try
        {
            //don't rotate o block
            if(blocks[0].getColor() == Color.CYAN)
                return true;
                
            lock.acquire();
            Location locs[] = new Location[4];

            locs[0] = blocks[0].getLocation();
            int row = locs[0].getRow();
            int col = locs[0].getCol();
    
            for(int i = 1; i < 4; i++)
                locs[i] = new Location(row - col + blocks[i].getLocation().getCol(), row + col - blocks[i].getLocation().getRow());
            
            Location temp[] = removeBlocks();
            if(!areEmpty(gr, locs))
            {
                addToLocations(gr, temp);
                return false;
            }
            
            addToLocations(gr, locs);
            return true;
        }
        catch (InterruptedException e)
        {
            // did not modify the tetrad
            return false;
        }
        finally
        {
            lock.release();
        }
    }
}
