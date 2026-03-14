package hw1;

/**
 * Model of a Monopoly-like game. Two players take turns
 * rolling dice to move around a board. The game ends
 * when one of the players has at least MONEY_TO_WIN
 * money or one of the players goes bankrupt (they have
 * negative money).
 * 
 * @author YOUR_NAME_HERE
 */
public class CyGame {
	/**
	 * The endzone square type.
	 */
	public static final int ENDZONE = 0;
	/**
	 * The CyTown square type.
	 */
	public static final int CYTOWN = 1;
	/**
	 * The pay rent square type.
	 */
	public static final int PAY_RENT = 2;
	/**
	 * The fall behind square type.
	 */
	public static final int FALL_BEHIND = 3;
	/**
	 * The blizzard square type.
	 */
	public static final int BLIZZARD = 4;
	/**
	 * The pass class square type.
	 */
	public static final int PASS_CLASS = 5;
	/**
	 * Points awarded when landing on or passing over the endzone square.
	 */
	public static final int ENDZONE_PRIZE = 200;
	/**
	 * The standard rent payed to the other player when landing on a
	 * pay rent square.
	 */
	public static final int STANDARD_RENT_PAYMENT = 80;
	/**
	 * The cost to by CyTown.
	 */
	public static final int CYTOWN_COST = 200;
	/**
	 * The amount of money required to win.
	 */
	public static final int MONEY_TO_WIN = 400;

	/**
	 * Number of squares on the board.
	 */
	private int boardSize;

	/**
	 * Amount of money player 1 currently has.
	 */
	private int player1Money;

	/**
	 * Amount of money player 2 currently has.
	 */
	private int player2Money;

	/**
	 * Current square for player 1.
	 */
	private int player1Square;

	/**
	 * Current square for player 2.
	 */
	private int player2Square;

	/**
	 * Which player currently owns CyTown: 0 none, 1 player 1, 2 player 2.
	 */
	private int cyTownOwner;

	/**
	 * Whose turn it currently is, either 1 or 2.
	 */
	private int currentPlayer;

	/**
	 * True when the current player is allowed to buy CyTown before turn ends.
	 */
	private boolean canBuyCyTown;

	/**
	 * True when the game has ended.
	 */
	private boolean gameEnded;

	
	public CyGame() {
		this(16, 200);
	}

	/**
	 * Constructs a game with the given board size and starting money.
	 *
	 * @param givenBoardSize number of squares on the board
	 * @param startingMoney amount of money each player starts with
	 */
	public CyGame(int givenBoardSize, int startingMoney) {
		boardSize = givenBoardSize;
		player1Money = startingMoney;
		player2Money = startingMoney;
		player1Square = 0;
		player2Square = 0;
		cyTownOwner = 0;
		currentPlayer = 1;
		canBuyCyTown = false;
		gameEnded = false;
	}

	/**
	 * Returns the number of squares on the board.
	 *
	 * @return board size
	 */
	public int getBoardSize() {
		return boardSize;
	}

	/**
	 * Returns which player's turn it is.
	 *
	 * @return 1 if it is player 1's turn, otherwise 2
	 */
	public int getCurrentPlayer() {
		return currentPlayer;
	}

	/**
	 * Returns the square occupied by the given player.
	 *
	 * @param player player number, either 1 or 2
	 * @return current square for that player
	 */
	public int getPlayerSquare(int player) {
		if (player == 1) {
			return player1Square;
		}
		return player2Square;
	}

	/**
	 * Returns the current amount of money held by the given player.
	 *
	 * @param player player number, either 1 or 2
	 * @return the player's money
	 */
	public int getPlayerMoney(int player) {
		if (player == 1) {
			return player1Money;
		}
		return player2Money;
	}

	/**
	 * Returns true if player 1 owns CyTown.
	 *
	 * @return true when player 1 owns CyTown
	 */
	public boolean isPlayer1CyTownOwner() {
		return cyTownOwner == 1;
	}

	/**
	 * Returns true if player 2 owns CyTown.
	 *
	 * @return true when player 2 owns CyTown
	 */
	public boolean isPlayer2CyTownOwner() {
		return cyTownOwner == 2;
	}

	/**
	 * Returns whether the game has ended.
	 *
	 * @return true if the game is over
	 */
	public boolean isGameEnded() {
		return gameEnded;
	}

	/**
	 * Returns the type for the given board square.
	 *
	 * @param square square index on the board
	 * @return one of the square type constants
	 */
	public int getSquareType(int square) {
		if (square == 0) {
			return ENDZONE;
		}
		if (square == boardSize - 1) {
			return CYTOWN;
		}
		if (square % 5 == 0) {
			return PAY_RENT;
		}
		if (square % 7 == 0 || square % 11 == 0) {
			return FALL_BEHIND;
		}
		if (square % 3 == 0) {
			return BLIZZARD;
		}
		return PASS_CLASS;
	}

	/**
	 * Rolls the die for the current player and performs the turn action.
	 *
	 * @param value die roll value
	 */
	public void roll(int value) {
		if (gameEnded) {
			return;
		}

		canBuyCyTown = false;

		int square = getPlayerSquare(currentPlayer);

		if (getSquareType(square) == BLIZZARD && value % 2 == 0) {
			endTurn();
			return;
		}

		int destination = (square + value) % boardSize;
		boolean passedEndzone = square + value >= boardSize;

		if (passedEndzone) {
			addMoney(currentPlayer, ENDZONE_PRIZE);
		}

		setPlayerSquare(currentPlayer, destination);
		applySquareAction(currentPlayer, true);

		if (gameEnded) {
			return;
		}

		if (!canBuyCyTown) {
			endTurn();
		}
	}

	/**
	 * Buys CyTown for the current player when allowed.
	 */
	public void buyCyTown() {
		if (gameEnded) {
			return;
		}

		if (canBuyCyTown && cyTownOwner == 0 && getPlayerMoney(currentPlayer) >= CYTOWN_COST) {
			addMoney(currentPlayer, -CYTOWN_COST);
			cyTownOwner = currentPlayer;
		}

		if (canBuyCyTown) {
			canBuyCyTown = false;
			checkForGameEnd();
			if (!gameEnded) {
				endTurn();
			}
		}
	}

	/**
	 * Applies the effect of the square currently occupied by the given player.
	 *
	 * @param player player whose square action should be processed
	 * @param allowMoveSquares true if pass-class and fall-behind should move once
	 */
	private void applySquareAction(int player, boolean allowMoveSquares) {
		int square = getPlayerSquare(player);
		int type = getSquareType(square);

		if (type == ENDZONE) {
			addMoney(player, ENDZONE_PRIZE);
			checkForGameEnd();
			return;
		}

		if (type == CYTOWN) {
			if (cyTownOwner == 0) {
				canBuyCyTown = true;
			}
			return;
		}

		if (type == PAY_RENT) {
			int otherPlayer = otherPlayer(player);
			int rent = STANDARD_RENT_PAYMENT;
			if (cyTownOwner == otherPlayer) {
				rent *= 2;
			}
			addMoney(player, -rent);
			addMoney(otherPlayer, rent);
			checkForGameEnd();
			return;
		}

		if (type == FALL_BEHIND) {
			if (allowMoveSquares) {
				int newSquare = square - 1;
				if (newSquare < 0) {
					newSquare += boardSize;
				}
				setPlayerSquare(player, newSquare);
				applySquareAction(player, false);
			}
			return;
		}

		if (type == PASS_CLASS) {
			if (allowMoveSquares) {
				int newSquare = (square + 4) % boardSize;
				if (square + 4 >= boardSize) {
					addMoney(player, ENDZONE_PRIZE);
				}
				setPlayerSquare(player, newSquare);
				applySquareAction(player, false);
			}
			return;
		}
	}

	/**
	 * Returns the other player's number.
	 *
	 * @param player player number
	 * @return the other player number
	 */
	private int otherPlayer(int player) {
		if (player == 1) {
			return 2;
		}
		return 1;
	}

	/**
	 * Sets the current square for the given player.
	 *
	 * @param player player number
	 * @param square new square
	 */
	private void setPlayerSquare(int player, int square) {
		if (player == 1) {
			player1Square = square;
		} else {
			player2Square = square;
		}
	}

	/**
	 * Adds the given amount of money to the selected player.
	 *
	 * @param player player number
	 * @param amount amount to add, possibly negative
	 */
	private void addMoney(int player, int amount) {
		if (player == 1) {
			player1Money += amount;
		} else {
			player2Money += amount;
		}
	}

	/**
	 * Ends the current turn and switches to the other player.
	 */
	private void endTurn() {
		currentPlayer = otherPlayer(currentPlayer);
	}

	/**
	 * Updates the game-ended flag if a winning condition has been reached.
	 */
	private void checkForGameEnd() {
		if (player1Money >= MONEY_TO_WIN || player2Money >= MONEY_TO_WIN
				|| player1Money < 0 || player2Money < 0) {
			gameEnded = true;
		}
	}

	/**
	 * Returns a one-line string representation of the current game state. The
	 * format is:
	 * <p>
	 * <tt>Player 1*: (0, false, $0) Player 2: (0, false, $0)</tt>
	 * <p>
	 * The asterisks next to the player's name indicates which players turn it
	 * is. The values (0, false, $0) indicate which square the player is on,
	 * if the player is the owner of CyTown, and how much money the player has
	 * respectively.
	 * 
	 * @return one-line string representation of the game state
	 */
	public String toString() {
		String fmt = "Player 1%s: (%d, %b, $%d) Player 2%s: (%d, %b, $%d)";
		String player1Turn = "";
		String player2Turn = "";
		if (getCurrentPlayer() == 1) {
			player1Turn = "*";
		} else {
			player2Turn = "*";
		}
		return String.format(fmt,
				player1Turn, getPlayerSquare(1), isPlayer1CyTownOwner(), getPlayerMoney(1),
				player2Turn, getPlayerSquare(2), isPlayer2CyTownOwner(), getPlayerMoney(2));
	}
}