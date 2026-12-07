Core functionalities

Button that counts your presses within a time limit shown by a timer (topic 1 2 and 3)
UI that stays functional and clear on rotation (topic 3)
Maintanable and scaleable design (topic 7)
Item screen that lets you spend clicks on upgrades ( Topic 6)
Hotbar at bottom that lets you switch screens (topic 8)
Highscore screen that pulls and sends data from firebase (topic 9)
Error handling and feedback to user


Orientation Wireframes: The screenshots showing the apps design in vertical and horizontal are in this same folder as "VerticalReference" and "HorizontalReference"


Widgets / Composables 

Text -	Displays scores, timers, titles and messages.

Button - Receives user input on actions.

Column - Arranges elements vertically.

Row -	Arranges elements horizontally.

Card -	Groups related information, such as shop items and leaderboard entries.

LazyColumn -	Displays scrollable lists of shop items and leaderboard entries.

Box - Positions elements, particularly loading indicators and messages.

CircularProgressIndicator - Indicates loading and uploading operations.


State hoisting

Stateless composables:

These composables are stateless:

   ClickerGame() receives GameUiState.

   UploadStatus() receives GameUiState.

  ItemScreen() receives GameUiState 

  LeaderboardScreen() receives LeaderboardUiState 

These composables display information and communicate user actions to the ViewModel through callbacks.

State hoisting location:
State is hoisted to the GameViewModel, rather than being stored directly inside the individual screen composables.


Responsive Design:

The application uses responsive layouts to adapt dynamically to different device orientations and screen dimensions.

The ClickerGame() composable uses LocalConfiguration.current to determine the device's current screen dimensions.

It checks whether the device is in landscape orientation using:

val isLandscape =
    configuration.screenWidthDp > configuration.screenHeightDp

In portrait mode, the application uses a column layout to arrange the  game elements vertically. This arrangement makes the games buttons and features easy to reach on a held device. 

In landscape mode, the application switches to a row layout to arrange the main game elements horizontally. This makes better use of the wider screen and prevents the interface from becoming unnecessarily stretched vertically. 
		


ViewModel

The application uses a GameViewModel to manage the game state and leaderboard state. It exposes two StateFlow objects to the UI:

   GameUiState: which contains the player's score, multiplier, purchased items, remaining time, game status and Firebase upload status.

  And LeaderboardUiState: which contains leaderboard entries, the loading status and error messages.

The ViewModel uses MutableStateFlow to update state and StateFlow to expose read-only state to the UI. As it extends Android's ViewModel, its state is retained during configuration changes, such as screen rotation, as long as the ViewModel remains alive.



Unidirectional Data Flow

As an example, when a player presses the main button:

  The View sends an onTap() event to the GameViewModel.

   The ViewModel checks whether the game has finished.

  It applies the game logic and increases the score according to the current multiplier.

   The ViewModel updates GameUiState through MutableStateFlow.

   The UI observes the updated StateFlow and displays the new score.


Model (Data Layer)

The application uses a FirebaseRepository to communicate with Firebase Realtime Database. This repository handles authentication, score uploads and leaderboard retrieval. The repository separates remote data operations from the ViewModel.


Data Schemas
The leaderboard data is stored remotely in Firebase as JSON:
{
  "playerName": "Player",
  "score": 250,
  "timestamp": 1730000000000
}
	


Navigation: The application has three primary composable destinations:

Those being ClickerGame, ItemScreen, and LeaderboardScreen. 

Navigation is done through a navbar at the bottom and its 3 icons to represent each screen

State and Argument Passing: Game data is managed by GameViewModel and passed to composables through GameUiState and LeaderboardUiState. User actions are communicated through callback functions.

Error Handling: Network and Firebase errors are captured using try-catch blocks in GameViewModel. The friendlyError() function converts exceptions into messages. These are stored in the UI state and displayed through UploadStatus and LeaderboardScreen.
