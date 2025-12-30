# 🎨 COLOR WORLD - KIDS EDITION

**Color World** is an educational Java Swing game suite designed for primary school students and preschoolers. The project aims to teach color recognition, enhance visual memory, and improve hand-eye coordination through interactive gameplay.

## 🎮 Game Modes

The application features three distinct mini-games, accessible via a main menu:

### 1. 🧠 Memory Game (Color Sequence)

* **Objective:** Watch the sequence of lighting colors and listen to the sounds, then repeat the pattern exactly.
* **Mechanics:** The sequence gets longer and faster with every level.
* **Scoring:** +10 Points for every completed level.

### 2. ⚡ Catch Game (Reflexes)

* **Objective:** Move the paddle (Box) using the mouse to catch falling balls that match the **Target Color**.
* **Mechanics:**
* Catching the correct color: **+25 Points**.
* Catching the wrong color or missing the target: **Lose a Life**.
* The game speeds up every 100 points.


* **Stats:** Tracks High Score and remaining Lives.

### 3. 🃏 Matching Game (Card Memory)

* **Objective:** Flip cards to find matching color pairs in the shortest time possible.
* **Difficulty Levels:**
* **Easy:** 4x4 Grid
* **Medium:** 6x6 Grid
* **Hard:** 8x8 Grid.


* **Stats:** Tracks the **Best Time** for each difficulty level separately.

---

## 🛠️ Tech Stack

* **Language:** Java (JDK 8+)
* **GUI Framework:** Java Swing & AWT
* **Database:** SQLite (JDBC) - Used for local persistence of high scores and best times.
* **Audio:** Java Sound API (`javax.sound.sampled`) - Custom `SoundPlayer` class for dynamic resource loading.
* **IDE:** Compatible with IntelliJ IDEA, Eclipse, or NetBeans.

---

## ✨ Key Features

* **💾 Database Persistence:** Uses a centralized `DataBaseManager` to automatically save and retrieve scores using SQLite. Data persists even after the application is closed.
* **🎨 Custom UI Components:** Features custom-painted `JButton` components with rounded edges ("bubble" effect) and anti-aliasing for a child-friendly aesthetic.
* **🔊 Robust Audio System:** Implements a `SoundPlayer` that utilizes `getResourceAsStream`, ensuring audio files play correctly even when the project is exported as a JAR file.
* **🛡️ Thread Safety:** The application initializes on the Event Dispatch Thread (EDT) using `SwingUtilities.invokeLater` to prevent freezing and UI artifacts.

---

## 🚀 Installation & Setup

To run this project locally, follow these steps:

1. **Clone the Repository:**
```bash
git clone https://github.com/yourusername/color-world.git

```


2. **Import into IDE:**
Open the project in your preferred Java IDE (IntelliJ, Eclipse, etc.).
3. **Add Dependencies:**
* You **must** add the `sqlite-jdbc` JAR library to your project's Classpath/Libraries. Without this, the database connection will fail.


4. **Run the Application:**
* Locate the `ColorGame.java` file in the `colorgame` package.
* Run the `main` method to start the application.



---

## 📂 Project Structure

* `ColorGame.java`: Main entry point. Initializes the GUI safely.
* `GameCenter.java`: The main JFrame that manages navigation between the Menu and Game panels using `CardLayout`.
* `DataBaseManager.java`: Handles SQL connections, table creation, and queries (`INSERT`, `MAX`, `MIN`).
* `SoundPlayer.java`: Handles audio playback dynamics.
* `ColorSequence.java`: Logic and UI for the Sequence Memory game.
* `CatchGame.java`: Logic and UI for the Ball Catching game.
* `ColorMatchGame.java`: Logic and UI for the Card Matching game.

---

## 🔮 Future Improvements

* 🌍 **Online Leaderboard:** Global ranking system to compete with other students.
* ✨ **Visual Effects:** Particle effects and advanced animations.
* 🏆 **Achievements:** Badge system for reaching specific milestones.

---

## 👥 Team

* **Fatma Sena ŞEN**
* **Rukiye Naz YAZGAN**
