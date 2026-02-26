import javax.swing.SwingUtilities;

/**
 * TicTacToeRunner launches the TicTacToe GUI on the Swing Event Dispatch Thread.
 */
public class TicTacToeRunner {
    static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToeFrame::new);
    }
}
