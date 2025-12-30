
package colorgame;

import javax.swing.SwingUtilities;

public class ColorGame {

    public static void main(String[] args) {
       SwingUtilities.invokeLater(() -> new GameCenter());
    }
    
}
