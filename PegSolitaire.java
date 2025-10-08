/**
 *	pegsolitaire game.
 *	a single player game where the player tries to remove all but one peg
 *	from a 7x7 board by jumping over adjacent pegs into empty spaces. 
 *  + the 2x2 cutout corners are not included in the game
 *
 *	@author	Jason He
 *	@since	10/1/25
 *
 *	the game uses a pegboard class to manage board state and a location class
 *	to represent board positions. players select a peg to move and the game
 *	determines valid jump moves. the goal is to end with only one peg
 *	remaining on the board. 
 */
public class PegSolitaire 
{
	private PegBoard board;		// the game board
	private boolean gameOver;	// tracks if the game has ended
	
	/** 
	 * initializes the game board and sets up the starting state
	 */
	public PegSolitaire() 
	{ 
		board = new PegBoard();
		gameOver = false;
	}
	
	/**
	 *	print the introduction to the game
	 */
	public void printIntroduction() 
	{
		System.out.println("  _____              _____       _ _ _        _ ");
		System.out.println(" |  __ \\            / ____|     | (_) |      (_)");
		System.out.println(" | |__) |__  __ _  | (___   ___ | |_| |_ __ _ _ _ __ ___ ");
		System.out.println(" |  ___/ _ \\/ _` |  \\___ \\ / _ \\| | | __/ _` | | '__/ _ \\");
		System.out.println(" | |  |  __/ (_| |  ____) | (_) | | | || (_| | | | |  __/");
		System.out.println(" |_|   \\___|\\__, | |_____/ \\___/|_|_|\\__\\__,_|_|_|  \\___|");
		System.out.println("             __/ |");
		System.out.println("            |___/");
		System.out.println("\nWelcome to Peg Solitaire!!!\n");
		System.out.println("Peg Solitaire is a game for one player. The " +
							"goal is to remove all\n" +
							"but one of the 32 pegs from a special board. " +
							"The board is a 7x7\n" +
							"grid with the corners cut out (shown below)." +
							" Pegs are placed in all");
		System.out.println("grid locations except the center which is " +
							"left empty. Pegs jump\n" +
							"over other pegs either horizontally or " +
							"vertically into empty\n" +
							"locations and the jumped peg is removed. Play " +
							"continues until\n" +
							"there are no more jumps possible, or there " +
							"is one peg remaining.");
		System.out.println("\nLet's play!!!\n");
	}
	
	/**
	 * main method
	 */
	public static void main(String[] args) 
	{
		PegSolitaire game = new PegSolitaire();
		game.play();
	}
	
	/**
	 * main game loop that handles everything.
	 * displays the board, gets user input, processes moves, and 
	 * determines game end
	 */
	public void play() 
	{
		printIntroduction();
		
		// loop - continues until game is over
		while (!gameOver) 
		{
			// display current board state
			board.printBoard();
			
			// get valid jumper peg from user
			Location jumperPeg = getJumperPeg();
			if (jumperPeg == null) 
			{
				// user chose to quit
				System.out.println("Thanks for playing Peg Solitaire!");
				gameOver = true; // set game over to exit loop
			}
			else 
			{
				// find all possible moves for the selected peg
				Location[] possibleMoves = findPossibleMoves(jumperPeg);
			
				if (possibleMoves.length > 0) 
				{
					if (possibleMoves.length == 1) 
					{
						// only one possible move - execute it automatically
						executeMove(jumperPeg, possibleMoves[0]);
					} 
					else 
					{
						// multiple moves available - let user choose
						Location chosenMove = chooseMove(possibleMoves);
						if (chosenMove != null) 
						{
							executeMove(jumperPeg, chosenMove);
						}
					}
				}
				else 
				{
					// no valid moves for this peg
					System.out.println("Invalid jumper peg -> " + jumperPeg);
				}
				
				// check if game is over
				checkGameOver();
			}
		}
	}
	
	/**
	 * gets a valid jumper peg location from the user
	 * handles input validation and allows user to quit with q.
	 * @return location of the jumper peg, or null if user quits program
	 */
	public Location getJumperPeg() 
	{
		boolean validInput = false;
		Location result = null;
		
		while (!validInput) 
		{
			String input = Prompt.getString("Jumper peg - row col (ex. "+
				"3 5, q=quit) -> ");
			
			// first check if user wants to quit
			if (input.trim().toLowerCase().equals("q")) 
			{
				return null;
			}
			
			// handle the input (taken from instructions)
			String[] values = input.trim().split(" +");
			
			// validate input format
			if (values.length == 2) 
			{
				try 
				{
					int row = Integer.parseInt(values[0]);
					int col = Integer.parseInt(values[1]);
					
					// check if location is valid on the board
					if (board.isValidLocation(row, col)) 
					{
						// check if theres actually a peg at this location
						if (board.isPeg(row, col)) 
						{
							// create new location object to store coords
							result = new Location(row, col);
							validInput = true;
						}
						else 
						{
							System.out.println("Invalid jumper peg -> (" + 
								row + ", " + col + ")");
						}
					}
					else 
					{
						System.out.println("Invalid location!! just "+
							"follow the instructions.");
					}
				} 
				catch (NumberFormatException e) 
				{
					System.out.println("Invalid input!! just " +
						"follow the instructions.");
				}
			}
			else 
			{
				System.out.println("Invalid input!! just " +
					"follow the instructions.");
			}
		}
		
		return result;
	}
	
	/**
	 * finds all possible jump moves for a given peg.
	 * checks all four directions for valid jumps
	 * @param jumperpeg the location of the peg to move
	 * @return array of valid destination locations
	 */
	public Location[] findPossibleMoves(Location jumperPeg) 
	{
		Location[] moves = new Location[4]; // maximum 4 possible moves
		int count = 0;
		int row = jumperPeg.getRow();
		int col = jumperPeg.getCol();
		
		// check all four directions for possible jumps
		// up (row - 2)
		if (canJump(row, col, row - 2, col)) 
		{
			moves[count] = new Location(row - 2, col);
			count++;
		}
		
		// down (row + 2)
		if (canJump(row, col, row + 2, col)) 
		{
			moves[count] = new Location(row + 2, col);
			count++;
		}
		
		// left (col - 2)
		if (canJump(row, col, row, col - 2)) 
		{
			moves[count] = new Location(row, col - 2);
			count++;
		}
		
		// right (col + 2)
		if (canJump(row, col, row, col + 2)) 
		{
			moves[count] = new Location(row, col + 2);
			count++;
		}
		
		// create new array with only the valid moves
		Location[] result = new Location[count];
		for (int i = 0; i < count; i++) 
		{
			result[i] = moves[i];
		}
		
		return result;
	}
	
	/**
	 * determines if a jump from one location to another is valid
	 * a valid jump requires: destination is valid, destination is empty,
	 * and there's a peg to jump over in between
	 * @param fromrow starting row
	 * @param fromcol starting column
	 * @param torow destination row
	 * @param tocol destination column
	 * @return true if the jump is valid, false otherwise
	 */
	public boolean canJump(int fromRow, int fromCol, int toRow, int toCol) 
	{
		// check if destination is a valid location on the board
		if (!board.isValidLocation(toRow, toCol)) 
		{
			return false;
		}
		
		// check if destination is empty
		if (board.isPeg(toRow, toCol)) 
		{
			return false;
		}
		
		// calculate the middle position (the peg being jumped over)
		int middleRow = (fromRow + toRow) / 2;
		int middleCol = (fromCol + toCol) / 2;
		
		// check if middle position is valid and has a peg
		if (!board.isValidLocation(middleRow, middleCol)) 
		{
			return false;
		}
		
		if (!board.isPeg(middleRow, middleCol)) 
		{
			return false;
		}
		
		// check that the jump is exactly 2 spaces in one direction
		int rowDiff = Math.abs(toRow - fromRow);
		int colDiff = Math.abs(toCol - fromCol);
		
		return (rowDiff == 2 && colDiff == 0) || (rowDiff == 0 && colDiff == 2);
	}
	
	/**
	 * allows user to choose from multiple possible moves
	 * displays all options and gets user selection
	 * @param possiblemoves array of valid move locations
	 * @return the chosen move location, or null if not valid
	 */
	public Location chooseMove(Location[] possibleMoves) 
	{
		System.out.println("Possible peg jump locations:");
		for (int i = 0; i < possibleMoves.length; i++) 
		{
			System.out.println((i + 1) + ". " + possibleMoves[i]);
		}
		
		while (true) 
		{
			String input = Prompt.getString("Choose move (1-" + 
				possibleMoves.length + ", q=quit) -> ");
			
			if (input.trim().toLowerCase().equals("q")) 
			{
				return null;
			}
			
			try 
			{
				int choice = Integer.parseInt(input.trim());
				if (choice >= 1 && choice <= possibleMoves.length) 
				{
					return possibleMoves[choice - 1];
				} 
				else 
				{
					System.out.println("Please enter a number between 1 and "+ 
						possibleMoves.length);
				}
			} 
			catch (NumberFormatException e) 
			{
				System.out.println("Please enter a valid number.");
			}
		}
	}
	
	/**
	 * executes a move by jumping the peg and removing the jumped peg
	 * @param from starting location of the peg
	 * @param to destination location of the peg
	 */
	public void executeMove(Location from, Location to) 
	{
		int fromRow = from.getRow();
		int fromCol = from.getCol();
		int toRow = to.getRow();
		int toCol = to.getCol();
		
		// calculate the middle position (peg to be removed)
		int middleRow = (fromRow + toRow) / 2;
		int middleCol = (fromCol + toCol) / 2;
		
		// execute the move
		board.removePeg(fromRow, fromCol); // remove peg from starting position
		board.putPeg(toRow, toCol);			// place peg at destination
		board.removePeg(middleRow, middleCol);	// remove the jumped peg
		
		System.out.println("Move executed: " + from + " -> " + to);
	}
	
	/**
	 * checks if the game is over by seeing if there are any valid moves left
	 * if no moves are available, ends game and displays final score
	 */
	public void checkGameOver() 
	{
		// check every peg on the board to see if it has any valid moves
		boolean hasValidMoves = false;
		
		// nested fors for row and column
		for (int row = 0; row < board.getBoardSize() && !hasValidMoves; row++) 
		{
			for (int col = 0; col < board.getBoardSize() && !hasValidMoves; col++) 
			{
				if (board.isValidLocation(row, col) && board.isPeg(row, col)) 
				{
					Location[] moves = findPossibleMoves(new Location(row, col));
					if (moves.length > 0) 
					{
						// keeps going until no valid move left
						hasValidMoves = true;
					}
				}
			}
		}
		
		// if no valid moves found, game is over
		if (!hasValidMoves) 
		{
			gameOver = true;
			board.printBoard();
			System.out.println("Game Over! No more valid moves available.");
			System.out.println("Your score: " + board.pegCount() + 
				" pegs remaining.");
			
			// determine if player won (only 1 peg left)
			if (board.pegCount() == 1) 
			{
				System.out.println("Congratulations! You won with only "+
					"1 peg remaining!");
			} 
			else 
			{
				System.out.println("Thanks for playing Peg Solitaire!");
			}
		}
	}
	
}
