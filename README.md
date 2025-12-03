# Escape Room – Group 20
A JavaFX-based point-and-click / text-driven Escape Room engine for CS2212.

This project loads scenario data from JSON or XML and allows the player to:
- Move between rooms
- Interact with objects
- Talk to characters
- Use items with attributes (sharp, reflective, hot, etc.)
- Solve puzzles and escape before the turn limit expires

The system is data-driven and supports adding new Escape Room scenarios by simply swapping the data file.

# How to Run the Project

## Prerequisites
Make sure you have:

### Java 17 or higher
Check with:
```bash
java -version
```
### Maven installed
Check with:
```bash
mvn -v
```
### JavaFX dependencies
These are automatically downloaded by Maven using the pom.xml included in the project.

# Running the Game
There are two ways to run the JavaFX app:
1. Using IntelliJ (recommended) or
2. Using Maven from the command line

## 1️Run Using IntelliJ IDEA (Recommended)
1. Open IntelliJ
2. Click File → Open…
2. Select the folder:
```css
group20-main/EscapeRoom
```
4. IntelliJ will detect this is a Maven project – accept the prompt.
5. Wait for Maven to download JavaFX libraries (first run only).
6. In the project tree, open:
```bash
src/main/java/gp2212/escaperoom/HelloApplication.java
```
7. Right-click → Run 'HelloApplication.main()'
The game window should open.


## How to run Jdataloader
1. JDataLoader implements Dataloader interface.
2. A test_scenario.json and the test cases were put in the resources tab.
3. Google gson was used, so the pom.xml file was edited to include com.google.gson group id
4. While running JDataLoader you need to add the info to module-info.java, if you hover over the error sign in intellij you can 
ask the system to add it by independently.

## How to use "Use" command in the command line:
1. If an object is interactable with another in the command line say "(Object 1) with (Object 2)"
2. For example: "Brass Key with Locked Iron Door" 
3. The useRules are based off the id on the JSON file, if you go to the objects portion you can see everything

## Full Story GamePlay Loop

### Main Story Loop
1. `Examine` old picture frame
2. `Pickup` brass key
3. `Examine` red bowl
4. `Pick up` crumpled note
5. `Use` brass key with locked iron door
6. `Go` north
7. `Go` west 
8. `Use` crumpled note with sealed chamber door
9. `Pickup` wooden stick 
10. `Go` north
11. `Use` wooden stick with glass display case
12. `Pickup` ancient spell book
13. `Go` south 
14. `Give` ancient spell book to mysterious wizard
15. `Use` ailver key with locked iron chest
16. `Pick up` gold coin
17. `Go` east
18. `Go` north
19. `Give` gold coin to dungeon guard
20. `Use` exit key with heavy exit door
21. `Go` north
22. End of the game!

### Secret Story Loop
1. `Examine` gold picture frame
2. `Pickup` brass key 
3. `Use` brass key with locked iron door
4. `Go` north
5. `Go` west 
6. `Pick` up rusty key
7. `Go` east
8. `Go` south
9. `Give` rusty key to old prisoner
10. `Pick Up` concealed weapon
11. `Go` north
12. `Go` north
13. `Use` concealed weapon on dungeon guard
14. `Examine` dead guard
15. `Pickup` exit key
16. `Use` exit key with exit door
17. `Go` north
18. End of the game!



## Run from Command Line (Maven)
1. Navigate into the project directory:
```bash
cd EscapeRoom
```
2. Run the JavaFX app:
```bash
./mvnw clean javafx:run
```
If everything is set up, the Escape Room UI will launch.

# Project Structure
```bash
EscapeRoom/
│   .idea/
│   ├── .gitignore
│   ├── encodings.xml
│   ├── misc.xml
│   └── vcs.xml
├── .mvn/
│   └── wrapper/
│       ├── maven-wrapper.jar
│       └── maven-wrapper.properties
├── src/
│   └── main/
│       ├── java/
│       │   └── gp2212/
│       │       ├── escaperoom/
│       │       │   ├── Character.java
│       │       │   ├── Command.java
│       │       │   ├── ComprehensiveTest.java
│       │       │   ├── Connection.java
│       │       │   ├── DataLoader.java
│       │       │   ├── DropCommand.java
│       │       │   ├── ExamineCommand.java
│       │       │   ├── GameData.java
│       │       │   ├── GameEngine.java
│       │       │   ├── GameObject.java
│       │       │   ├── GameUi.java
│       │       │   ├── GiveCommand.java
│       │       │   ├── GiveRule.java
│       │       │   ├── GoCommand.java
│       │       │   ├── HelloApplication.java
│       │       │   ├── HelloController.java
│       │       │   ├── InstructionController.java
│       │       │   ├── JDataLoader.java
│       │       │   ├── Launcher.java
│       │       │   ├── Location.java
│       │       │   ├── MainMenuConroller.java
│       │       │   ├── PickUpCommand.java
│       │       │   ├── Player.java
│       │       │   ├── TalkCommand.java
│       │       │   ├── UseCommand.java
│       │       │   └── UseRule.java
│       │       └── module-info.java
│       └── resources/
│           └── gp2212/
│               └── escaperoom/
│                   ├── images/
│                   │   ├── bowl.png
│                   │   ├── brokenmirror.png
│                   │   ├── chamberdoor.png
│                   │   ├── death.jpg
│                   │   ├── frame.png
│                   │   ├── freedom.jpg
│                   │   ├── glassdisplaycase.png
│                   │   ├── irondoor.png
│                   │   ├── mysteriouswizard.png
│                   │   ├── oldprisoner.png
│                   │   ├── room1.png
│                   │   ├── room2.png
│                   │   ├── room3.png
│                   │   ├── room4.png
│                   │   ├── room5.png
│                   │   ├── rustyknife.png
│                   │   ├── spider.png
│                   │   ├── stonepedestal.png
│                   │   ├── stool.png
│                   │   ├── table.png
│                   │   ├── thickvines.png
│                   │   ├── woodenchest.png
│                   │   └── woodenstick.png
│                   ├── game-view.fxml
│                   ├── hello-view.fxml
│                   ├── main-menu.fxml
│                   ├── MainMenuController.java
│                   └── styles.css
├── target/
│   ├── classes/
│   │   ├── gp2212/
│   │   │   └── escaperoom/
│   │   │       └── images/
│   │   │       │   ├── bowl.png
│   │   │       │   ├── brokenmirror.png
│   │   │       │   ├── chamberdoor.png
│   │   │       │   ├── death.jpg
│   │   │       │   ├── frame.png
│   │   │       │   ├── freedom.jpg
│   │   │       │   ├── glassdisplaycase.png
│   │   │       │   ├── irondoor.png
│   │   │       │   ├── mysteriouswizard.png
│   │   │       │   ├── oldprisoner.png
│   │   │       │   ├── room1.png
│   │   │       │   ├── room2.png
│   │   │       │   ├── room3.png
│   │   │       │   ├── room4.png
│   │   │       │   ├── room5.png
│   │   │       │   ├── rustyknife.png
│   │   │       │   ├── spider.png
│   │   │       │   ├── stonepedestal.png
│   │   │       │   ├── stool.png
│   │   │       │   ├── table.png
│   │   │       │   ├── thickvines.png
│   │   │       │   ├── woodenchest.png
│   │   │       │   └── woodenstick.png
│   │   │       ├── Character.class
│   │   │       ├── Command.class
│   │   │       ├── CommandResult.class
│   │   │       ├── ComprehensiveTest.class
│   │   │       ├── Connection.class
│   │   │       ├── DataLoader.class
│   │   │       ├── DropCommand.class
│   │   │       ├── ExamineCommand.class
│   │   │       ├── game-view.fxml
│   │   │       ├── GameData.class
│   │   │       ├── GameEngine.class
│   │   │       ├── GameException.class
│   │   │       ├── GameObject.class
│   │   │       ├── GameUi.class
│   │   │       ├── GiveCommand.class
│   │   │       ├── GiveRule.class
│   │   │       ├── GoCommand.class
│   │   │       ├── HelloApplication.class
│   │   │       ├── HelloController.class
│   │   │       ├── instruction-view.fxml
│   │   │       ├── InstructionController.class
│   │   │       ├── JDataLoader.class
│   │   │       ├── JDataLoader$SimpleItem.class
│   │   │       ├── Launcher.class
│   │   │       ├── Location.class
│   │   │       ├── main-menu.fxml
│   │   │       ├── MainMenuConroller.class
│   │   │       ├── PickUpCommand.class
│   │   │       ├── Player.class
│   │   │       ├── styles.css
│   │   │       ├── TalkCommand.class
│   │   │       ├── test_scenario.json
│   │   │       ├── UseCommand.class
│   │   │       ├── UseCommand$CharacterProxy.class
│   │   │       └── UseRule.class
│   │   └── module-info.class
│   ├── generated-sources/
│   │   └── annotations/
│   └── maven-status/
│       └── maven-compiler-plugin/
│           └── compile/
│               └── default-compile/
│                   ├── createdFiles.lst
│                   └── inputFiles.lst
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

# Running a Scenario (Once Implemented)
1. Click **New Game**
2. Pick a .json or .xml scenario file (you will create these once the DataLoader is implemented)
Game loads the first room and you can type commands like:
```bash
look
go north
take key
use key on door
talk guard
```

# Troubleshooting
## JavaFX "ClassNotFoundException" errors
Run using Maven (mvn javafx:run).
This ensures JavaFX modules are provided correctly.

## IntelliJ cannot find JavaFX
- Ensure Project SDK = Java 17 (File → Project Structure → Project SDK)
- Ensure Maven auto-import is ON (File → Settings → Build Tools → Maven → Importing)

## White/empty window
This usually means:
- The FXML path is wrong
- Controller package is wrong
Make sure the file names match:
```bash
resources/gp2212/escaperoom/game-view.fxml
java/gp2212/escaperoom/GameUi.java
```

# Authors (Group 20)
- Emily Berlinghoff
- Zachary Alexander Hettich
- Ilia Mehdizadeh-Hakak
- Tamanna Nair
- Melvin Clemens Roger

# Resources
- https://chatgpt.com/share/69273da4-3228-8000-abc5-354af59bedd6 to generate background images

Western University – CS2212A Fall 2025