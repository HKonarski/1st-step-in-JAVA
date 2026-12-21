import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class Main 
{
	private static final Color BACKGROUND = new Color(247, 245, 235);
	private static final Color SURFACE = new Color(255, 253, 246);
	private static final Color INK = new Color(30, 43, 36);
	private static final Color GRID_COLOR = Color.BLACK;
	private static final Color X_COLOR = new Color(220, 38, 38);
	private static final Color O_COLOR = new Color(37, 99, 235);
	private static final Color GREEN = new Color(31, 119, 92);
	private static final Color LIME = new Color(215, 243, 111);
	private static final Color MUTED = new Color(103, 117, 107);
	private static final ImageIcon X_ICON = createSymbolIcon('X', X_COLOR);
	private static final ImageIcon O_ICON = createSymbolIcon('O', O_COLOR);

	private final char[][] board = new char[3][3];
	private final JButton[][] cells = new JButton[3][3];
	private final JComboBox<String> modeSelector = new JComboBox<>(new String[] {"2 jogadores", "Contra a Máquina"});
	private final JComboBox<String> playerSymbolSelector = new JComboBox<>(new String[] {"X", "O"});
	private final JTextField playerXField = new JTextField();
	private final JTextField playerOField = new JTextField();
	private final JLabel status = new JLabel("Informe os nomes e inicie a partida.", SwingConstants.CENTER);
	private final JButton startButton = new JButton("Iniciar partida");
	private final JButton restartButton = new JButton("Reiniciar partida");

	private String playerX = "Jogador 1";
	private String playerO = "Jogador 2";
	private char humanSymbol = 'X';
	private char computerSymbol = 'O';
	private char currentSymbol = 'X';
	private int moves = 0;
	private boolean gameActive = false;
	private boolean vsMachine = false;

	private Main() 
    {
		createWindow();
	}

	private void createWindow() 
    {
		JFrame window = new JFrame("Jogo da Velha");
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window.setResizable(false);

		JPanel content = new JPanel(new BorderLayout(20, 20));
		content.setBackground(BACKGROUND);
		content.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));

		JPanel heading = new JPanel(new BorderLayout(0, 16));
		heading.setOpaque(false);

		JPanel titleBlock = new JPanel(new GridLayout(0, 1, 0, 4));
		titleBlock.setOpaque(false);
		JLabel eyebrow = new JLabel("DESAFIO DE ESTRATÉGIA");
		eyebrow.setFont(new Font("Dialog", Font.BOLD, 11));
		eyebrow.setForeground(GREEN);
		JLabel title = new JLabel("JOGO DA VELHA");
		title.setFont(new Font("Dialog", Font.BOLD, 29));
		title.setForeground(INK);
		JLabel subtitle = new JLabel("Escolha seu modo e faça a primeira jogada.");
		subtitle.setFont(new Font("Dialog", Font.PLAIN, 13));
		subtitle.setForeground(MUTED);
		titleBlock.add(eyebrow);
		titleBlock.add(title);
		titleBlock.add(subtitle);
		heading.add(titleBlock, BorderLayout.NORTH);

		JPanel setup = new JPanel(new BorderLayout(0, 10));
		setup.setBackground(SURFACE);
		setup.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(226, 226, 211), 1),
				BorderFactory.createEmptyBorder(12, 14, 12, 14)));
		modeSelector.setFont(new Font("Dialog", Font.PLAIN, 15));
		modeSelector.setBackground(SURFACE);
		modeSelector.setForeground(INK);
		modeSelector.addActionListener(event -> updateModeFields());
		JPanel options = new JPanel(new GridLayout(1, 2, 10, 0));
		options.setOpaque(false);
		JPanel modeChoice = new JPanel(new BorderLayout(0, 5));
		modeChoice.setOpaque(false);
		JLabel modeLabel = new JLabel("Modo de jogo");
		modeLabel.setFont(new Font("Dialog", Font.BOLD, 13));
		modeLabel.setForeground(MUTED);
		modeChoice.add(modeLabel, BorderLayout.NORTH);
		modeChoice.add(modeSelector, BorderLayout.CENTER);
		JPanel symbolChoice = new JPanel(new BorderLayout(0, 5));
		symbolChoice.setOpaque(false);
		JLabel symbolLabel = new JLabel("Símbolo do Jogador 1");
		symbolLabel.setFont(new Font("Dialog", Font.BOLD, 13));
		symbolLabel.setForeground(MUTED);
		playerSymbolSelector.setFont(new Font("Dialog", Font.PLAIN, 15));
		playerSymbolSelector.setBackground(SURFACE);
		playerSymbolSelector.setForeground(INK);
		symbolChoice.add(symbolLabel, BorderLayout.NORTH);
		symbolChoice.add(playerSymbolSelector, BorderLayout.CENTER);
		options.add(modeChoice);
		options.add(symbolChoice);
		setup.add(options, BorderLayout.NORTH);

		JPanel players = new JPanel(new GridLayout(1, 2, 05, 0));
		players.setOpaque(false);
		players.add(createPlayerInput("Jogador 1", playerXField));
		players.add(createPlayerInput("Jogador 2 / Computador", playerOField));
		setup.add(players, BorderLayout.CENTER);
		heading.add(setup, BorderLayout.CENTER);
		content.add(heading, BorderLayout.NORTH);

		JPanel grid = new JPanel(new GridLayout(3, 3, 3, 3));
		grid.setOpaque(false);
		for (int row = 0; row < 3; row++) 
        {
			for (int column = 0; column < 3; column++) 
            {
				final int selectedRow = row;
				final int selectedColumn = column;
				JButton cell = new JButton("");
				cell.setFont(new Font("Dialog", Font.BOLD, 40));
				cell.setForeground(INK);
				cell.setBackground(SURFACE);
				cell.setBorder(BorderFactory.createLineBorder(GRID_COLOR, 1));
				cell.setFocusPainted(false);
				cell.setMargin(new java.awt.Insets(0, 0, 0, 0));
				cell.setEnabled(false);
				cell.addActionListener(event -> play(selectedRow, selectedColumn));
				cells[row][column] = cell;
				grid.add(cell);
			}
		}
		grid.setBackground(GRID_COLOR);
		grid.setOpaque(true);
		grid.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
		grid.setPreferredSize(new java.awt.Dimension(200	, 200));
		grid.setMinimumSize(new java.awt.Dimension(200, 200));
		grid.setMaximumSize(new java.awt.Dimension(200, 200));
		JPanel boardArea = new JPanel(new java.awt.GridBagLayout());
		boardArea.setOpaque(false);
		boardArea.add(grid);
		content.add(boardArea, BorderLayout.CENTER);

		JPanel footer = new JPanel(new BorderLayout(0, 12));
		footer.setOpaque(false);
		status.setFont(new Font("Dialog", Font.BOLD, 16));
		status.setForeground(INK);
		status.setOpaque(true);
		status.setBackground(new Color(255, 240, 218));
		status.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
		footer.add(status, BorderLayout.NORTH);

		JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
		actions.setOpaque(false);
		JLabel credit = new JLabel("Feito por Higor Konarski", SwingConstants.RIGHT);
		credit.setFont(new Font("Dialog", Font.PLAIN, 11));
		credit.setForeground(MUTED);
		styleButton(startButton, true);
		styleButton(restartButton, false);
		restartButton.setEnabled(false);
		startButton.addActionListener(event -> startGame());
		restartButton.addActionListener(event -> resetRound());
		actions.add(startButton);
		actions.add(restartButton);
		footer.add(actions, BorderLayout.CENTER);
		footer.add(credit, BorderLayout.SOUTH);
		content.add(footer, BorderLayout.SOUTH);

		window.setContentPane(content);
		window.setSize(520, 760);
		window.setLocationRelativeTo(null);
		window.setVisible(true);
	}

	private JPanel createPlayerInput(String labelText, JTextField field) 
	{
		JPanel panel = new JPanel(new BorderLayout(0, 5));
		panel.setOpaque(false);
		JLabel label = new JLabel(labelText);
		label.setFont(new Font("Dialog", Font.BOLD, 13));
		label.setForeground(MUTED);
		field.setFont(new Font("Dialog", Font.PLAIN, 15));
		field.setForeground(INK);
		field.setBackground(SURFACE);
		field.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(218, 220, 206), 1),
				BorderFactory.createEmptyBorder(7, 9, 7, 9)));
		panel.add(label, BorderLayout.NORTH);
		panel.add(field, BorderLayout.CENTER);
		return panel;
	}

	private void styleButton(JButton button, boolean primary) 
	{
		button.setFont(new Font("Dialog", Font.BOLD, 14));
		button.setFocusPainted(false);
		button.setBackground(primary ? LIME : SURFACE);
		button.setForeground(INK);
		button.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
		button.setOpaque(true);
	}

	private void startGame() 
	{
		vsMachine = modeSelector.getSelectedIndex() == 1;
		String firstPlayer = playerXField.getText().trim();
		String secondPlayer = playerOField.getText().trim();
		if (firstPlayer.isEmpty())
		{
			status.setText("Digite o nome do Jogador 1 antes de iniciar.");
			playerXField.requestFocusInWindow();
			return;
		}
		if (!vsMachine && secondPlayer.isEmpty())
		{
			status.setText("Digite o nome do Jogador 2 antes de iniciar.");
			playerOField.requestFocusInWindow();
			return;
		}
		if (vsMachine)
		{
			secondPlayer = "Computador";
		}
		humanSymbol = playerSymbolSelector.getSelectedIndex() == 0 ? 'X' : 'O';
		computerSymbol = humanSymbol == 'X' ? 'O' : 'X';
		playerX = humanSymbol == 'X' ? firstPlayer : secondPlayer;
		playerO = humanSymbol == 'O' ? firstPlayer : secondPlayer;

		playerXField.setEditable(false);
		playerOField.setEditable(false);
		modeSelector.setEnabled(false);
		playerSymbolSelector.setEnabled(false);
		gameActive = true;
		startButton.setEnabled(false);
		startButton.setText("Partida em andamento");
		restartButton.setEnabled(true);
		resetRound();
	}

	private void play(int row, int column) 
	{
		if (!gameActive || board[row][column] != '\0') 
		{
			return;
		}

		applyMove(row, column);
		if (gameActive && vsMachine && currentSymbol == computerSymbol)
		{
			int[] computerMove = chooseComputerMove();
			applyMove(computerMove[0], computerMove[1]);
		}
	}

	private void applyMove(int row, int column) 
	{
		board[row][column] = currentSymbol;
		JButton cell = cells[row][column];
		cell.setText("");
		cell.setIcon(currentSymbol == 'X' ? X_ICON : O_ICON);
		cell.setDisabledIcon(cell.getIcon());
		cell.setForeground(currentSymbol == 'X' ? X_COLOR : O_COLOR);
		cell.setEnabled(false);
		moves++;

		int[][] winningLine = findWinningLine(currentSymbol);
		if (winningLine != null) 
		{
			for (int[] position : winningLine) 
			{
				cells[position[0]][position[1]].setBackground(LIME);
			}
			finishGame("" + currentPlayer() + " venceu!");
		} else if (moves == 9) 
		{
			finishGame("Empate! Ninguém venceu.");
		} else 
		{
			currentSymbol = currentSymbol == 'X' ? 'O' : 'X';
			updateTurnMessage();
		}
		printConsoleState();
	}

	private int[] chooseComputerMove() 
	{
		int bestScore = Integer.MIN_VALUE;
		int bestRow = -1;
		int bestColumn = -1;

		for (int row = 0; row < 3; row++) 
		{
			for (int column = 0; column < 3; column++) 
			{
				if (board[row][column] == '\0') 
				{
					board[row][column] = computerSymbol;
					int score = minimax(false, 0);
					board[row][column] = '\0';
					if (score > bestScore) 
					{
						bestScore = score;
						bestRow = row;
						bestColumn = column;
					}
				}
			}
		}
		return new int[] {bestRow, bestColumn};
	}

	private int minimax(boolean maximizing, int depth) 
	{
		if (findWinningLine(computerSymbol) != null) 
		{
			return 10 - depth;
		}
		if (findWinningLine(humanSymbol) != null) 
		{
			return depth - 10;
		}
		if (movesOccupied() == 9) 
		{
			return 0;
		}

		int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
		char symbol = maximizing ? computerSymbol : humanSymbol;
		for (int row = 0; row < 3; row++) 
		{
			for (int column = 0; column < 3; column++) 
			{
				if (board[row][column] == '\0') {
					board[row][column] = symbol;
					int score = minimax(!maximizing, depth + 1);
					board[row][column] = '\0';
					bestScore = maximizing ? Math.max(bestScore, score) : Math.min(bestScore, score);
				}
			}
		}
		return bestScore;
	}

	private int movesOccupied() 
	{
		int occupied = 0;
		for (char[] row : board) 
		{
			for (char cell : row) 
			{
				if (cell != '\0') 
				{
					occupied++;
				}
			}
		}
		return occupied;
	}

	private int[][] findWinningLine(char symbol) 
	{
		for (int index = 0; index < 3; index++) 
		{
			if (board[index][0] == symbol && board[index][1] == symbol && board[index][2] == symbol) 
			{
				return new int[][] {{index, 0}, {index, 1}, {index, 2}};
			}
			if (board[0][index] == symbol && board[1][index] == symbol && board[2][index] == symbol) 
			{
				return new int[][] {{0, index}, {1, index}, {2, index}};
			}
		}

		if (board[0][0] == symbol && board[1][1] == symbol && board[2][2] == symbol) 
		{
			return new int[][] {{0, 0}, {1, 1}, {2, 2}};
		}
		if (board[0][2] == symbol && board[1][1] == symbol && board[2][0] == symbol) 
		{
			return new int[][] {{0, 2}, {1, 1}, {2, 0}};
		}
		return null;
	}

	private String currentPlayer() 
	{
		return currentSymbol == 'X' ? playerX : playerO;
	}

	private static ImageIcon createSymbolIcon(char symbol, Color color)
	{
		int size = 64;
		BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setColor(color);
		graphics.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		if (symbol == 'X')
		{
			graphics.drawLine(17, 17, 47, 47);
			graphics.drawLine(47, 17, 17, 47);
		}
		else
		{
			graphics.drawOval(17, 17, 30, 30);
		}
		graphics.dispose();
		return new ImageIcon(image);
	}

	private void updateTurnMessage() 
	{
		status.setText("Vez de " + currentPlayer() + " (" + currentSymbol + ")");
	}

	private void updateModeFields() {
		boolean computerSelected = modeSelector.getSelectedIndex() == 1;
		playerOField.setText(computerSelected ? "Computador" : "");
		playerOField.setEditable(!computerSelected);
		playerOField.setEnabled(!computerSelected);
	}

	private void printConsoleState() 
	{
		System.out.println("\n" + status.getText());
		System.out.println("+---+---+---+");
		for (int row = 0; row < 3; row++) 
		{
			System.out.print("|");
			for (int column = 0; column < 3; column++) 
			{
				char symbol = board[row][column] == '\0' ? ' ' : board[row][column];
				System.out.print(" " + symbol + " |");
			}
			System.out.println("\n+---+---+---+");
		}
	}

	private void finishGame(String message) {
		gameActive = false;
		status.setText(message);
		for (JButton[] row : cells) 
		{
			for (JButton cell : row)
			{
				cell.setEnabled(false);
			}
		}
		playerXField.setEditable(true);
		playerOField.setEditable(modeSelector.getSelectedIndex() == 0);
		playerOField.setEnabled(modeSelector.getSelectedIndex() == 0);
		modeSelector.setEnabled(true);
		playerSymbolSelector.setEnabled(true);
		startButton.setEnabled(true);
		startButton.setText("Jogar novamente");
		restartButton.setEnabled(false);
	}

	private void resetRound() 
	{
		moves = 0;
		currentSymbol = 'X';
		for (int row = 0; row < 3; row++) 
		{
			for (int column = 0; column < 3; column++) 
			{
				board[row][column] = '\0';
				cells[row][column].setText("");
				cells[row][column].setIcon(null);
				cells[row][column].setDisabledIcon(null);
				cells[row][column].setBackground(SURFACE);
				cells[row][column].setEnabled(gameActive);
			}
		}
		updateTurnMessage();
		if (vsMachine && currentSymbol == computerSymbol)
		{
			int[] computerMove = chooseComputerMove();
			applyMove(computerMove[0], computerMove[1]);
			return;
		}
		printConsoleState();
	}

	public static void main(String[] args) 
	{
		SwingUtilities.invokeLater(Main::new);
	}
}