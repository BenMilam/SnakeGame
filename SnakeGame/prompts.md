prompt 1:
    I'm building a Snake game in Java using Swing. Create a single file called SnakeGame.java. It should have a main method that opens a JFrame window that is 600 by 600 pixels and titled Snake. Inside the frame, add a JPanel subclass called GamePanel. Do not add any game logic yet. Just get the window to open correctly.
prompt 2:
    Now extend SnakeGame.java. Keep it as one file. Add a dark background grid and draw a starting snake that is three segments long near the center of the board, facing right. Each cell should be a 30x30 pixel square. Draw the snake in green and the background in dark gray. Do not add movement yet.
prompt 3:
    Make the snake move automatically using a Swing timer that ticks every 150 milliseconds. Add arrow key controls so the player can steer, but don't allow the snake to reverse direction. For now, have the snake wrap around the edges instead of dying. Make sure the panel can receive keyboard input.
prompt 4:
    Add a food pellet that spawns at a random empty cell. When the snake eats it, grow by one segment and spawn new food. Add collision detection: hitting a wall or the snake's own body should end the game, stop movement, and show a "Game Over" message with the final score. Display the current score in the top-left corner during play. When the game is over, let the player press R to reset everything and play again.

    When done, compile and check errors
Source: Lecture notes

Prompt 2:
    1. i will like to have my background be similar to SNES Tetris. Have the background be SNES Tetris themed with the Snake matching the theme, but still visible to the player.
    2. Not exactly what I wanted. I wanted it to be more colorful instead of a few cells being slightly off. 
    3. Make the colors of the Snake less vibrant. It's hurting my eyes.
Results 1: The first time this prompt executed it only had the Tetris block hardly visible. It improved in the next prompt. Still does not give me what I wanted, but I'm guessing I won't get it due to copyright.

Prompt 2:
    1. I will like to add a speed-up to add difficulty. When the player collected 10 speed up the game by 10%. Do this for each increment of 10.
    2. Add underneath the score a statement like "X percent faster" and change it each time it becomes faster.
    My change: I changed it to increase by 15 percent rather than 10 for every single apple eaten.
Results 2: The code run
Prompt 3:
    1. Create random obstacles that block a way to reach the apple and move it to a poistion where the player is not and is close to the apple
    2. Have them be in a straight line and disapears after some time in a different position
Results 3:
    1. Created blocks in a random position that is not in a straigt line.
    2. Created a single barrier line.

Prompt 4: 
    1. Have another apple called rottenApple that is a disgusting green color that reduces your side instead of add to it.
    1. If the cell size of the snake is 1 cell size and they eat a rotten apple, display a game over screen.
Results 4: 
    1. Created a rotten apple that reduces your side.
    2-17: Did not kill the player once they ate a rotten apple when they are one cell size.

Prompt 5:
    1. Create a self-moving 5-cell entity called Bird that hones on the player and once it makes contact it should kill the player.
    2. Have it follow a predetermined path across the board that is random each time.
    3. Have it more natural and less like it is suffering from a stroke and on psychedelic mushrooms
    4. Have it not phased through walls
    5. Make sure it doesn't die once it collided with a wall
Results 5:
    1. Created a yellow entity called Bird and it was a bit unfair.
    2. Bird did not move. After making the AI have it moved it looked like it was suffering from a stroke and was on the Mario mushroom
    3. It phased through walls
    4. Bird died when it hit a wall.

