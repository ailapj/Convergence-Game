package convergence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.junit.Test;

/**
 * Unit test for simple App.
 */
public class AppTest 
{
    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue()
    {
        try {
            App game = new App("/filteredNouns.txt"); 
        } catch (IOException e1) {
            new IOException(); 
        }
        assertTrue( true );
        assertTrue(App.match("ocean", "ocean")); 
        assertTrue(App.match("babies", "baby"));
    }

}
