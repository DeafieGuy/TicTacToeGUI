import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * TicTacToeFrame builds a GUI Tic Tac Toe board using a 3x3 GridLayout of
 * TicTacToeButton objects and a single ActionListener for all board buttons.
 *
 * <p>All user notifications use JOptionPane. After a win or tie the user is
 * prompted to play another game; selecting Yes resets the board and starts a
 * new game, selecting No leaves the board disabled so the user may quit.
 */
public class TicTacToeFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    /**
     * 3x3 board of TicTacToeButton (row, col).
     */
    private final TicTacToeButton[][] board = new TicTacToeButton[3][3];

    /**
     * Single shared listener for all board buttons.
     */
    private final ActionListener boardListener = new BoardListener();

    /**
     * UI components
     */
    private final JTextArea logArea = new JTextArea(8, 28);
    private final JLabel currentPlayerLabel = new JLabel();
    private final JLabel movesLabel = new JLabel();

    private char currentPlayer = 'X';
    private int movesPlayed = 0;
    private boolean gameOver = false;

    /**
     * Constructs the frame and builds the GUI.
     */
    public TicTacToeFrame() {
        super("Tic Tac Toe GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Title
        JLabel title = new JLabel("Tic Tac Toe", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        // Center: 3x3 board using GridLayout
        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 4, 4));
        boardPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Board", TitledBorder.CENTER, TitledBorder.TOP));
        Font squareFont = new Font(Font.SANS_SERIF, Font.BOLD, 36);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                TicTacToeButton btn = new TicTacToeButton(r, c);
                btn.setFont(squareFont);
                btn.setActionCommand(r + "," + c); // encode coordinates
                btn.addActionListener(boardListener); // single listener instance
                board[r][c] = btn;
                boardPanel.add(btn);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Right: game info and control buttons
        JPanel right = new JPanel(new GridBagLayout());
        right.setBorder(BorderFactory.createTitledBorder("Game Info"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        right.add(new JLabel("Current Player:"), gbc);
        gbc.gridx = 1;
        currentPlayerLabel.setText(String.valueOf(currentPlayer));
        right.add(currentPlayerLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        right.add(new JLabel("Moves Played:"), gbc);
        gbc.gridx = 1;
        movesLabel.setText(String.valueOf(movesPlayed));
        right.add(movesLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton reset = new JButton("Reset");
        reset.addActionListener(e -> resetGame());
        right.add(reset, gbc);

        gbc.gridy = 3;
        JButton quit = new JButton("Quit");
        quit.addActionListener(e -> handleQuit());
        right.add(quit, gbc);

        add(right, BorderLayout.EAST);

        // Bottom: log area (read-only)
        logArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(logArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createTitledBorder("Move Log"));
        add(scroll, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Prompt the user to play another game. If Yes, reset the board and start a new game.
     * If No, leave the board disabled so the user may quit or inspect the result.
     */
    private void promptPlayAgain() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Play another game?", "Play Again",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            resetGame();
        } else {
            // leave board disabled; user can press Quit or Reset later
            // optionally show a short info message
            JOptionPane.showMessageDialog(this,
                    "Press Quit to exit or Reset to start a new game later.",
                    "Game Paused", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Reset the board and game state.
     */
    private void resetGame() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c].setMark('\0');
                board[r][c].setBackground(null);
                board[r][c].setEnabled(true);
            }
        }
        currentPlayer = 'X';
        movesPlayed = 0;
        gameOver = false;
        currentPlayerLabel.setText(String.valueOf(currentPlayer));
        movesLabel.setText(String.valueOf(movesPlayed));
        logArea.append("Game reset.\n");
    }

    /**
     * Disable all board buttons (used after game over).
     */
    private void disableBoard() {
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) board[r][c].setEnabled(false);
    }

    /**
     * Returns true if all squares are occupied.
     */
    private boolean isBoardFull() {
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) if (board[r][c].isEmpty()) return false;
        return true;
    }

    /**
     * Check whether the given player has a winning line.
     */
    private boolean checkWin(char player) {
        String p = String.valueOf(player);
        // rows
        for (int r = 0; r < 3; r++) {
            if (p.equals(board[r][0].getText()) && p.equals(board[r][1].getText()) && p.equals(board[r][2].getText()))
                return true;
        }
        // cols
        for (int c = 0; c < 3; c++) {
            if (p.equals(board[0][c].getText()) && p.equals(board[1][c].getText()) && p.equals(board[2][c].getText()))
                return true;
        }
        // diagonals
        if (p.equals(board[0][0].getText()) && p.equals(board[1][1].getText()) && p.equals(board[2][2].getText()))
            return true;
        return p.equals(board[0][2].getText()) && p.equals(board[1][1].getText()) && p.equals(board[2][0].getText());
    }

    /**
     * Check whether either player has a winning line.
     */
    private boolean checkAnyWin() {
        return checkWin('X') || checkWin('O');
    }

    /**
     * Highlight the winning line by changing the background color of the three winning buttons.
     */
    private void highlightWinningLine(char player) {
        String p = String.valueOf(player);
        Color winColor = new Color(173, 216, 230); // light blue

        // rows
        for (int r = 0; r < 3; r++) {
            if (p.equals(board[r][0].getText()) && p.equals(board[r][1].getText()) && p.equals(board[r][2].getText())) {
                board[r][0].setBackground(winColor);
                board[r][1].setBackground(winColor);
                board[r][2].setBackground(winColor);
                return;
            }
        }
        // cols
        for (int c = 0; c < 3; c++) {
            if (p.equals(board[0][c].getText()) && p.equals(board[1][c].getText()) && p.equals(board[2][c].getText())) {
                board[0][c].setBackground(winColor);
                board[1][c].setBackground(winColor);
                board[2][c].setBackground(winColor);
                return;
            }
        }
        // diagonals
        if (p.equals(board[0][0].getText()) && p.equals(board[1][1].getText()) && p.equals(board[2][2].getText())) {
            board[0][0].setBackground(winColor);
            board[1][1].setBackground(winColor);
            board[2][2].setBackground(winColor);
            return;
        }
        if (p.equals(board[0][2].getText()) && p.equals(board[1][1].getText()) && p.equals(board[2][0].getText())) {
            board[0][2].setBackground(winColor);
            board[1][1].setBackground(winColor);
            board[2][0].setBackground(winColor);
        }
    }

    /**
     * Confirm quit with the user using JOptionPane and close the frame if confirmed.
     */
    private void handleQuit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to quit?", "Confirm Quit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
        }
    }

    /**
     * Subclass of JButton that stores its board coordinates and current mark.
     */
    private static class TicTacToeButton extends JButton {
        private final int row;
        private final int col;
        private char mark = '\0'; // 'X', 'O', or '\0' for empty

        TicTacToeButton(int row, int col) {
            super("");
            this.row = row;
            this.col = col;
            setFocusPainted(false);
        }

        int getRow() {
            return row;
        }

        int getCol() {
            return col;
        }

        char getMark() {
            return mark;
        }

        void setMark(char m) {
            mark = m;
            setText(m == '\0' ? "" : String.valueOf(m));
        }

        boolean isEmpty() {
            return mark == '\0';
        }
    }

    /**
     * Single ActionListener for all board buttons. Uses the action command "r,c".
     */
    private class BoardListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent ae) {
            if (gameOver) {
                JOptionPane.showMessageDialog(TicTacToeFrame.this,
                        "The game is over. Press Reset to start a new game.",
                        "Game Over", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String cmd = ae.getActionCommand();
            String[] parts = cmd.split(",");
            int r = Integer.parseInt(parts[0]);
            int c = Integer.parseInt(parts[1]);
            TicTacToeButton btn = board[r][c];

            // Illegal move: occupied square
            if (!btn.isEmpty()) {
                JOptionPane.showMessageDialog(TicTacToeFrame.this,
                        "Illegal move: square already occupied. Choose another square.",
                        "Illegal Move", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Make move
            btn.setMark(currentPlayer);
            movesPlayed++;
            movesLabel.setText(String.valueOf(movesPlayed));
            logArea.append(String.format("Move %d: %s -> (%d,%d)%n", movesPlayed, currentPlayer, r + 1, c + 1));

            // Check for win starting with 5th move
            if (movesPlayed >= 5 && checkWin(currentPlayer)) {
                gameOver = true;
                highlightWinningLine(currentPlayer);
                JOptionPane.showMessageDialog(TicTacToeFrame.this,
                        "Player " + currentPlayer + " wins after " + movesPlayed + " moves!",
                        "Game Won", JOptionPane.INFORMATION_MESSAGE);
                logArea.append(String.format("Player %s wins after %d moves.%n", currentPlayer, movesPlayed));
                currentPlayerLabel.setText("-");
                disableBoard();
                promptPlayAgain();
                return;
            }

            // Check for tie when board full and no winner
            if (isBoardFull() && !checkAnyWin()) {
                gameOver = true;
                JOptionPane.showMessageDialog(TicTacToeFrame.this,
                        "Game ends in a tie.",
                        "Tie Game", JOptionPane.INFORMATION_MESSAGE);
                logArea.append("Game ends in a tie.\n");
                currentPlayerLabel.setText("-");
                disableBoard();
                promptPlayAgain();
                return;
            }

            // Switch player
            currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
            currentPlayerLabel.setText(String.valueOf(currentPlayer));
        }
    }
}
