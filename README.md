# Queue Brew (CS 2114 Project 3, Group 94)

A coffee-shop game built around a first-in, first-out queue. Customers arrive on their own and join a fixed-size, array-based line of 6. The player makes the front customer's drink by clicking its ingredients into a cup (the recipe card is in the window), then clicks **Complete Order**. A wrong cup is dumped and locks the buttons for 3 seconds. The customer at the front walks out after 15 seconds if they are not served, which costs a life. A customer who arrives to a full line is turned away, and each customer still waiting at closing time also costs a life. Survive 7 days (60 seconds each, with customers arriving faster every day) with at least one of 3 lives to win. The game ends on a win or lose screen with a **Play Again** button.

Source: https://github.com/jcvjr/CS2114-Project3-Group94

## Final status

| Item | Status |
|---|---|
| Compiles and runs | Yes. An Eclipse project, or the `javac` commands under "How to compile and run". |
| MVP works | Yes: automatic arrivals into the array-based queue, view of the line front to back, complete an order, queue size and capacity on screen, lives, 7 days with a countdown, and win/lose. |
| Change feature works | Yes: the **patience timer**. Only the customer at the front of the line walks out, so nobody is removed from the middle and FIFO order holds. |
| Clean model / view separation | Yes. The model has no Swing code. `QueueBrewGUI`, `GameInfo` and `GameListener` never mention `GameState`: the view reads the model only through the read-only `GameInfo`, and the model reaches the view only through `GameListener.gameChanged()`. Whole games are tested with no window. |
| Queue implemented and used | `Line`, an array-based FIFO queue with a fixed capacity of 6. It is the only queue, and `GameState` owns the only instance. |
| Stretch goals | **Built:** patience timer, rising difficulty. **Not built:** food queue, preparation times. |
| Bad input handled | Yes, see the table below. |
| JUnit tests run | 127 tests in 7 files, all passing. |
| Individual writeups | In [`writeups/`](writeups/). |

### Bad input and where it is tested

| Bad input | What happens | Tested in |
|---|---|---|
| Complete an order with nobody in line | Message "Queue is empty, cannot remove orders at this time."; no life lost | `GameStateTest`, `QueueBrewGUITest` |
| A customer arrives to a full line | Turned away; the player loses a life | `GameStateTest` |
| Complete with an empty cup, or with a wrong cup | Message; a wrong cup is dumped and the buttons lock for 3 s | `GameStateTest`, `QueueBrewGUITest` |
| Add to a full cup | Message; the cup is unchanged | `GameStateTest`, `QueueBrewGUITest` |
| Unknown or null ingredient; blank or null names, drinks or recipes; non-positive capacity, patience or jitter | `IllegalArgumentException` | `OrderAndCustomerTest`, `MenuAndOrderTest`, `LineTest`, `GameStateTest` |
| Enqueue null or into a full line; dequeue or peek on an empty line | `false` or `null`, and the line is unchanged | `LineTest` |
| Any action after the game ends or between days | Ignored | `GameStateTest` |
| Click a disabled button during the lockout | Nothing happens | `QueueBrewGUITest` |

## How to compile and run

Requires Java 11 or newer (developed with Java 21). This is an Eclipse project (`.classpath` and `.project` are included, with JUnit 5 on the classpath).

### In Eclipse

1. *File > Import > Existing Projects into Workspace*, and choose this folder.
2. **Run the game:** right-click `src/queuebrew/QueueBrew.java` > *Run As > Java Application*.
3. **Run the tests:** right-click the `test` folder > *Run As > JUnit Test*. All 127 should pass. The 15 tests in `QueueBrewGUITest` drive the real window and need a display. They are skipped, not failed, on a machine without one.
4. **Run the model without any window:** run `queuebrew.ModelDriver` (see below).

### From a command line

Compile and run the program (no JUnit needed):

```
javac -d bin src/queuebrew/*.java
java -cp "bin;src" queuebrew.QueueBrew
java -cp bin queuebrew.ModelDriver
```

The game loads its pictures from `src/queuebrew/sprites`, which is why `src` is on the classpath. On macOS or Linux write `bin:src` instead of `bin;src`. (Eclipse copies the pictures for you.)

To run the tests without Eclipse, download the `junit-platform-console-standalone` jar (version 1.10 or newer) from Maven Central and put it in this folder. We run the tests from Eclipse, and have not run this command-line variant:

```
javac -d bin -cp junit-platform-console-standalone.jar src/queuebrew/*.java test/queuebrew/*.java
java -jar junit-platform-console-standalone.jar execute --class-path "bin;src" --scan-class-path
```

### The console driver

`queuebrew.ModelDriver` plays a whole 7-day game in the console with a seeded `Random`, with no window. The simulated player makes each drink correctly and completes it, at 3 clicks per second by default (it wins). Pass a number to change the clicks per second (1 loses on day 6, 2 or more wins), or `lazy` for a player who never serves anyone, which loses. The robot never misclicks, so a human is slower than it.

### How to play

Click ingredient buttons to fill the cup so it matches the front customer's recipe (the recipe card is on the right), then click Complete Order. Clear Cup empties the cup. A wrong cup locks all the buttons for 3 seconds. The line stands at the counter with the front customer on the left, each with a bubble showing the drink they want; the front customer's bar and angry face show they are about to leave. The front customer leaves after 15 seconds if you have not served them, and you lose a life. When a day ends, the game pauses and a popup says you completed the day. Click OK to start the next one. The line is empty at the start of each day, but each customer still in line when a day ends costs a life. When the game ends, a win or lose screen offers Play Again.

### Layout

```
src/queuebrew/
  Line                              model: array-based FIFO queue of customers
  Customer, Order, Menu             model: who is waiting, what they ordered, each drink's recipe
  GameState                         model: lives, day, clock, arrivals, cup, patience, win/lose
  GameStatus                        model: PLAYING, WON or LOST
  TimeUtil                          model: seconds to "2:05" text
  GameInfo, GameListener            the model/view boundary (read-only getters + one callback)
  QueueBrew                         controller: owns the 1-second Timer, forwards clicks, wires model and view
  QueueBrewGUI                      view: the game screen and the win/lose screen
  Art, Sprites                      view: custom-painted pieces, and the picture loader
  sprites/                          the pixel-art PNGs
  ModelDriver                       console driver: plays a full game, no window
test/queuebrew/
  OrderAndCustomerTest, MenuAndOrderTest, LineTest, TimeUtilTest, GameStateTest   JUnit 5, model only, no window
  QueueBrewGUITest                  JUnit 5, drives the real view and controller around a real model
  SpritesTest                       JUnit 5, every picture the view asks for exists
tools/
  make_sprites.py                   draws all the sprites (Python + Pillow); rerun it to change the art
docs/
  QueueBrew-slides.pptx             draft slide deck for the lightning demo
  patience-timer-plan.md            the plan and class-change prediction for the change feature
writeups/                           each team member's individual reflection
```

## Attribution

One row per class and test file: who worked on it and how. This is the team's own account of who did what, so each member should check their rows before submission. **Git history alone does not show it:** commits on `main` are almost all by JC Valencia, plus the repository's initial commit and one commit by a teammate, `verxnic2026S`, who added tests to `MenuAndOrderTest`.

| File | Who | How |
|---|---|---|
| `Line.java` | Nandini | Wrote from the spec; added `clear()` later. GenAI-assisted |
| `Customer.java` | Veronica | Wrote from the spec; GenAI-assisted |
| `Order.java` | Veronica | Wrote from the spec; recipe support added later. GenAI-assisted (Claude drafted the first version) |
| `Menu.java` | Veronica | Added with the cup feature; GenAI-assisted |
| `TimeUtil.java` | Nandini | Wrote from the spec; GenAI-assisted |
| `GameState.java` | Veronica, Nandini | Wrote and revised from the spec; later rules (cup, lockout, random and faster arrivals, day pause, leftover lives, patience timer, restart) GenAI-assisted |
| `GameStatus.java` | JC | Moved out of `GameState` in the final build to close a boundary leak; GenAI-assisted |
| `GameInfo.java` | JC | Wrote from the spec's boundary section; getters added as features grew; GenAI-assisted |
| `GameListener.java` | JC | Wrote from the spec's boundary section; GenAI-assisted |
| `QueueBrew.java` | JC | Wrote the controller; later click handlers and Play Again GenAI-assisted |
| `QueueBrewGUI.java` | Shea | Wrote the thin view; later additions (ingredient buttons, popup, patience countdown, win/lose screen) GenAI-assisted |
| `Art.java` | JC | Custom-painted view pieces (shop, customers, cup, hearts, buttons); GenAI-generated at our request |
| `Sprites.java`, `sprites/`, `tools/make_sprites.py` | JC | Picture loader and all pixel art; GenAI-generated at our request |
| `ModelDriver.java` | JC | GenAI-assisted (not in the spec) |
| `LineTest.java` | Nandini | Tested; interleaved FIFO test added later. GenAI-assisted |
| `OrderAndCustomerTest.java` | Veronica | Tested; GenAI-assisted |
| `MenuAndOrderTest.java` | Veronica | Tested; GenAI-assisted. A teammate added the `isIngredient` and `getIngredients` tests |
| `TimeUtilTest.java` | Nandini | Tested; GenAI-assisted |
| `SpritesTest.java` | JC | GenAI-assisted |
| `GameStateTest.java` | Veronica | Tested; later tests for the new rules GenAI-assisted |
| `QueueBrewGUITest.java` | JC | Wrote and tested the view and controller tests; GenAI-assisted |
| `README.md`, `docs/` | JC | GenAI-assisted; slide deck drafted with GenAI and edited by the team |

### GenAI note

We used Claude (Claude Code) throughout. Most of the code and tests were drafted by Claude from our spec and from feature requests that came out of playtests. We read the results, ran them, and decided what to keep.

**Deliverables 1 and 2 (scope and spec).** GenAI helped structure the concept, answered feasibility questions about timers and automatic orders, drafted the class design, system diagram, model/view boundary and data and state sections, and checked the method signatures and test plan for gaps. Every suggestion was reviewed by a teammate before it went into the document.

**Deliverable 3 (Prototype 1).** We gave Claude the scope, spec and assignment and asked it to implement the model, a thin Swing view and controller, JUnit tests, a console driver and the README. We kept the spec's class design and signatures. Claude found that the spec said both "every 5 seconds" and "8 seconds" for arrivals, followed the constants table, and removed the unused `secondsWaiting` field, and we kept both choices. It ran the 38 tests, the driver, and a short launch of the GUI.

**Deliverable 4 (Prototype 2).** We asked Claude to add the drink-making cup, a wrong-order lockout, random and faster arrivals, a pause and popup between days, clearing the line at closing, a life lost for each customer left waiting, the patience timer, a win/lose screen with Play Again, GUI tests and an interleaved FIFO test, and to keep a change log of every departure from the spec. For the change feature we first asked for a plan with a prediction of which classes would change, and that prediction matched what happened. Its new tests caught a real bug (`Menu.isIngredient(null)` threw a `NullPointerException` instead of returning false), which it fixed. We also had it break the code on purpose (no walk-outs, no restart, dropped clicks) to confirm the new tests fail when they should.

**Since Deliverable 4 (final build).** We asked Claude to close the two boundary leaks (move `GameStatus` into its own enum and add `GameInfo.getTotalDays()`), to finish this README, and to draft the slide deck, which it built with `python-pptx` and checked by rendering every slide. We then asked it for a more game-like window: it drew all of the pixel art with a Python script, rebuilt the view around it, and checked screenshots of the result. The artwork is GenAI-made. 127 tests pass. We also asked it to explain how the sprites and the model/view/controller split work, and to check the slides against the assignment rubric.

**JC:** I had Claude do almost everything, gave it specific instructions, and tested thoroughly, trying to break everything. I playtested and asked for changes from what I found (for example, that the game was too easy).

[TEAM: other members add what you personally reviewed or changed, what you asked Claude, and anything you rejected.]

## Project history

The rest of this file records how the project changed. It is kept as a log, in order: the prototype timeline, the change-log tables (one row per departure from the scope and spec, with the reason), a commit-by-commit comparison, and the reflections and next-step plans written for Deliverables 3 and 4 (the Deliverable 3 ones exactly as handed in).

## Prototype timeline

| | Prototype 1 (Deliverable 3) | Prototype 2 (Deliverable 4) |
|---|---|---|
| What it is | The first working slice. The model stands alone, with a thin view. One **Complete Order** button removes the front customer. | The same game made deeper and harder: making the drink, a wrong-order lockout, random and faster arrivals, a day-end popup, and lives lost for customers left waiting. The patience timer is the change feature. |
| Code | Commit `7b1a2e5`, exactly as handed in for Deliverable 3 | Every commit after it (`7519ee0` onward) up to the current code |
| Tests | 38 | 127 |
| Change-log rows | 1 to 8 | 9 onward |
| README sections | "Prototype 1 Reflection" and "Prototype 1 Next Steps" (kept exactly as submitted) | "Reflection" and "Next Steps" |

**The transition:** Prototype 1 is frozen at the Deliverable 3 hand-in. Prototype 2 starts with the next commit and carries on from there. [Changes between prototypes](#changes-between-prototypes) lists exactly what moved, and the change-log tables give the reason for each change. The patience-timer plan for Prototype 2 is in [docs/patience-timer-plan.md](docs/patience-timer-plan.md). The final build (after Deliverable 4) closes the boundary leaks and finishes the README.

## Changes from Spec / Scope to Prototype

**Prototype 1 changes are rows 1 to 8** (in the Deliverable 3 hand-in, commit `7b1a2e5`). **Prototype 2 changes are rows 9 onward**, in the second table. Every new change goes at the bottom of the Prototype 2 table.

This is a running log. Every time the prototype departs from the Scope or the Specification, add a row (newest last) and say why. "Scope" is the Group 94 Scope document; "Spec" is the QueueBrew Specification.

### Prototype 1 changes (in the Deliverable 3 hand-in)

| # | Area | Scope / Spec said | Prototype does | Why |
|---|---|---|---|---|
| 1 | Architecture (Scope to Spec) | Scope: model and view only, view talks to the model. | Spec and prototype add a controller, `QueueBrew`, between them. | Done in the Spec (its section 9). The controller owns the timer and forwards clicks, so the model has no Swing code. |
| 2 | Arrival timing | Spec prose: a customer every 5 s. Constants table, formula and day-2 test: 8 s on day 1. | 8 s on day 1, 1 s faster per day. | The spec contradicted itself. We followed the table, formula and day-2 test. The "tick 5 times, expect one customer" test became "8 ticks". |
| 3 | `Customer.secondsWaiting` | Spec field, read by the patience-timer stretch goal. | Not built. | Nothing reads it yet and the spec gave it no getter. Add it with the patience timer, if we do that. (Prototype 2: not needed after all. The model keeps one countdown for the front customer, see row 23.) |
| 4 | Validation strictness | `Order`/`Customer` reject null or empty. | Also reject blank (whitespace-only) text. | The spec's own test table hinted at it, and a name of spaces is as bad as an empty one. |
| 5 | Messages | Spec gave two message texts, and never said when a message goes away. | Messages are public constants in `GameState`. `tick()` clears the message at the start of each tick, and a successful action clears it. | Fills a gap, and keeps tests and the view from retyping the text. |
| 6 | `arrivalIntervalForDay` | Spec: private, and "can be static". | `private static`, tested through behavior (8 s on day 1, 7 s on day 2). | Spec had it private. Behavior tests are enough. |
| 7 | Test plan | One normal and one bad-input test per public method. | Tests are grouped by behavior (127 now). Trivial getters are covered inside scenario tests. Added tests the spec did not list (see rows below). | Fewer, more meaningful tests. Every spec'd case is still covered. |
| 8 | Console driver | Not in the spec. | `ModelDriver` plays a whole game with no window. | The "tiny driver" the Deliverable 3 rubric asks for. |

### Prototype 2 changes (after the Deliverable 3 hand-in)

Same columns. Rows 9 to 22 were made in commits `7519ee0` to `050ea57`, row 24 in `e429481`, row 23 (the patience timer) in `1e21d4d`, rows 25 to 27 in `694fa56`, and rows 28 and 29 in the final build. Add a row for every new change.

| # | Area | Scope / Spec said | Prototype 2 does | Why |
|---|---|---|---|---|
| 9 | **Making the drink** (new) | Scope MVP: one "Complete Order" button that removes the front order. Scope "What we don't know": "How do we complete the order? Choosing buttons that are the components of the coffee?" Spec: `Order` holds only a drink name. | The player adds ingredients to a cup with buttons, then clicks Complete Order. It only serves the front customer if the cup matches that drink's recipe. | Answers that Scope unknown, and makes the game more than clicking one button. |
| 10 | `Menu` class (new) | Not in the spec. | `Menu` holds the ingredient list, each drink's recipe, the recipe card text and random order generation. | Recipes had to live somewhere in the model. It replaces the `DRINKS` array inside `GameState`. |
| 11 | `Order` (new) | `Order(String drink)` and `getDrink()` only. | Adds `getIngredients()` and `matches(cup)`, plus a second constructor `Order(drink, ingredients)`. `Order(drink)` now looks the recipe up in `Menu` and rejects drinks not on the menu. Matching ignores order and checks counts. | Needed to check a cup. |
| 12 | `GameState` (new) | Spec: `completeFrontOrder()` removes the front customer, and fails only on an empty line. | New `addIngredient(String)` and `clearCup()`, plus constants `CUP_CAPACITY` (6) and new messages. `completeFrontOrder()` now also fails on an empty cup (message, customer stays) and on a wrong cup (cup dumped, message, customer stays). | Wrong order was an open question in the Scope ("what are the impacts of this?"). We chose: no life lost, but the cup is dumped, which costs the player time. |
| 13 | `GameInfo` (new) | Eight getters. | Adds `getCup()`, `getIngredients()` and `getRecipeCard()`. | The view needs these to draw buttons and the cup without touching `Menu` or `GameState` internals. |
| 14 | `QueueBrew` and view (new) | One controller method, `onCompleteClicked()`. | Adds `onIngredientClicked(String)` and `onClearCupClicked()`. The view gets ingredient buttons, a Clear Cup button, a cup display and a recipe card. | Wiring for row 9. The controller still has no rules, it only forwards clicks. |
| 15 | Arrival speed floor (new) | Spec: minimum interval 3 s. | Minimum interval 5 s, so arrivals go 8, 7, 6, 5, 5, 5, 5 s by day. | Making a drink takes several clicks, so 3 s arrivals on days 6 and 7 would be impossible. Not yet playtested by a person. |
| 16 | Driver (new) | Driver completed the front order on a timer. | Driver now builds each drink correctly, one ingredient per second. `lazy` argument shows a loss. | Same reason as row 9. |
| 17 | Tests (new) | Spec tests assume `completeFrontOrder()` removes the front customer directly. | A test helper makes the correct cup first. New tests cover the cup, wrong order, empty cup, full cup, unknown ingredient, and `Menu`/`Order` recipes. Spec test cases for tick and the getters are otherwise unchanged. | Follows from rows 9 to 13. |
| 18 | **Wrong-order time penalty** (new) | Scope: "Making the wrong order, what are the impacts of this?" was open. Row 12 first answered it with only a dumped cup. | A wrong cup also locks the player out for `WRONG_ORDER_PENALTY_SECONDS` (3) seconds. During that time `addIngredient`, `clearCup` and `completeFrontOrder` do nothing and return false, and the view disables the buttons and shows a countdown. `GameInfo` gets `getPenaltySecondsLeft()`. The penalty counts down in `tick()`. | A dumped cup alone cost almost nothing, since the player could just rebuild it. A time penalty makes mistakes matter without costing a life. 3 s is a first guess to be playtested. 4 new tests. |
| 19 | **Random arrival gaps** (new) | Scope: orders "arrive on their own at a steady rate". Spec: a fixed interval per day (8 s on day 1, minus 1 s per day). | Each gap is the day's interval plus or minus up to `ARRIVAL_JITTER_SECONDS` (2) seconds, picked after every arrival and at the start of each day, and never below `MIN_ARRIVAL_GAP_SECONDS` (2). Day 1 gaps are 6 to 10 s, and days 5 to 7 are 3 to 7 s. The average is unchanged. New constructor `GameState(Random, int jitter)`. The old constructors use the default jitter, and tests pass 0 for exact timing. | Playtest feedback: the fixed 5 s interval was predictable and a little easy. Bursts of customers make the line harder to plan for. The scope's "steady rate" is deliberately dropped. |
| 20 | **Pause and popup between days** (new) | Scope/Spec: day 1 ends and day 2 starts immediately, with no message. | When a day ends (days 1 to 6), the model enters a paused "between days" state: `tick()` and all cup actions do nothing until `startNextDay()` is called. The view sees `GameInfo.isBetweenDays()` and shows a popup, "Congratulations! You completed day X", with lives left. Clicking OK calls the controller's `onNextDayClicked()`, which calls `startNextDay()`. Day 7 still goes straight to the win message. (What happens to the line is row 21.) | Player request. The pause is a model rule (not just a popup) so the clock does not keep running behind a dialog, and so it can be tested without a window. |
| 21 | **Line clears at the end of each day** (new) | Spec: nothing said about customers still in line when a day ends, so they carried over into the next day. | At the end of days 1 to 6 the line, the cup and any wrong-order penalty are all cleared. The next day starts with an empty line. (Whether leftover customers cost lives is row 22.) New method `Line.clear()` (the spec's `Line` had none), and the popup says the line clears. | Playtest feedback: customers carrying over made later days snowball. A fresh line each day makes each day its own round. |
| 22 | **Lives lost for customers left in line at closing** (new) | Spec: lives are lost only when a customer arrives to a full line. | When any day ends (including day 7), the player loses one life per customer still in line (never below 0). If that reaches 0 lives the game is LOST, even on day 7. The model writes the message ("2 customers were still in line at closing: -2 lives."), and the end-of-day popup shows it. Also, no customer arrives in the last 3 seconds of a day (`CLOSING_SECONDS_WITHOUT_ARRIVALS`; `tick()` skips arrivals once 2 or fewer seconds are left). | Player request: otherwise the line clearing (row 21) let the player ignore the queue at the end of a day. The quiet period at closing is our addition (first one second, then widened to 3 seconds at the player's request). Without it, days 3, 5, 6 and 7 (gaps of 6 s or 5 s that divide 60) would always drop a customer on the closing second that nobody could serve. Not in the scope or spec. 7 new tests. |
| 23 | **Patience timer** (built) | Scope stretch goal: a timer per order, and customers who wait past a limit walk out, "while maintaining FIFO". | Only the customer at the **front** of the line is impatient. Their countdown starts at `PATIENCE_SECONDS` (15) when they become the front. If it reaches 0 they walk out, the cup is dumped, and the player loses a life ("<name> got tired of waiting and left: -1 life."). Customers behind the front have no timer, so nobody leaves from the middle and FIFO order holds. The clock keeps running during the wrong-order lockout, and is frozen between days and after game over. The view shows "Front customer will leave in Ns". New `GameInfo.getFrontPatienceLeft()`, and a constructor `GameState(Random, int jitter, int patienceSeconds)` so tests can switch walk-outs off. | The scope left "how do we keep FIFO?" open, and timing only the front customer answers it. Replaces the D3 plan's change feature (preparation times), see the Prototype 2 reflection. Classes touched: `GameState`, `GameInfo`, `QueueBrewGUI` plus tests, as predicted in [docs/patience-timer-plan.md](docs/patience-timer-plan.md). 11 new tests. |
| 24 | **Harder arrivals toward the final day** (Prototype 2) | Rows 15 and 19: average gap 8 s on day 1, down 1 s per day to a floor of 5 s, with each gap varying by up to 2 s. The game was too easy. | The average gap now shrinks evenly from 8 s on day 1 to `FINAL_DAY_ARRIVAL_INTERVAL_SECONDS` (3 s) on day 7: 8, 7, 6, 5, 5, 4, 3 s by day. The random variation shrinks on later days (about a third of the interval, at least 1 s), so day 7 gaps are **2 to 4 seconds**. Constants `ARRIVAL_INTERVAL_DECREASE_PER_DAY` and `MIN_ARRIVAL_INTERVAL_SECONDS` are removed. `ModelDriver` now takes a clicks-per-second argument (default 3). | Playtest feedback: the game was way too easy. Rows 15 and 19 are superseded for days 4 to 7 (days 1 to 3 are unchanged). A perfect robot at 1 click per second now loses on day 6 and one at 2 or more wins, so it is winnable but tight. Not yet playtested by a person. 2 new tests. |
| 25 | **Restart and a win/lose screen** (Prototype 2) | Scope MVP: "a win/lose screen". Prototype 1 only showed a line of text and disabled the buttons, so the window had to be closed and reopened to play again. | The game now ends on its own **end screen**: "YOU WIN!" or "GAME OVER", the reason (for example "6 customers were still in line at closing"), the day reached or lives left, and a **Play Again** button. New `GameState.restart()` resets everything and keeps the listeners. The controller gets `onPlayAgainClicked()`, which also restarts the one-second clock, and a second constructor `QueueBrew(GameState)` so tests can supply a game. The view uses a card layout. `GameInfo` did not change. | A gap found when checking the scope against the prototype. 5 new model tests. |
| 26 | **GUI tests** (Prototype 2) | Prototype 1 had no automated test for the view or controller. | `QueueBrewGUITest` (15 tests) builds the real view and controller around a real model and looks components up by name. It clicks buttons and ticks the model directly, so nothing waits for real time. It checks that the view shows the model's state, that clicks flow through the controller into the model, the bad-input cases (complete with nobody in line, an empty cup, a wrong order, a full cup), both end screens, and Play Again. Skipped on a machine with no display. Components now have names, and `QueueBrew.getGui()` and `QueueBrewGUI.getFrame()` are package-private for tests. | The Deliverable 4 rubric asks for the view to be connected to the model and shown to work. The model tests still carry the coverage, and these only add the view. |
| 27 | **More model tests** (Prototype 2) | Rubric "Exceeds": tests check order after interleaved enqueues and dequeues. | `LineTest` gains a test that mixes enqueues and dequeues (including a full line and an empty one) and compares every step with a plain `ArrayDeque`. Also added: tests for `GameState.getIngredients()` and `getRecipeCard()` (and that the view cannot change the menu through them), `Menu.getDrinks()`, and the `isIngredient` and `getIngredients` tests a teammate added to `MenuAndOrderTest`. | Closes gaps found in a review of the tests against the rubric. |
| 28 | **Boundary leaks closed** (final build) | The spec's class table lists a `GameStatus` class. Prototypes 1 and 2 nested it inside the rules class as `GameState.Status`, and the view read `GameState.TOTAL_DAYS` directly. | `GameStatus` is now its own top-level enum, and `GameInfo.getStatus()` returns it. New `GameInfo.getTotalDays()` replaces the view's use of `GameState.TOTAL_DAYS`. `QueueBrewGUI`, `GameInfo` and `GameListener` no longer mention `GameState` at all. | Both leaks were listed in the Prototype 1 reflection and again as "what design change would make the next feature cheaper". A view that cannot see `GameState` cannot reach the rules by accident. 2 new tests. |
| 29 | **Pixel-art game window** (final build) | Scope and Spec: a plain window with labels, a list, and a button. | The view now draws the shop with sprites: customers standing in line with a bubble showing their drink, an angry face and a patience bar on the front customer, pictures on the ingredient buttons and the menu board, a mug that fills in layers as you add ingredients, hearts for lives, and trophy or spilled-cup end screens. New view classes `Art` and `Sprites`, with 37 PNGs drawn by `tools/make_sprites.py`. The model gains one getter, `GameInfo.getPatienceSeconds()`, so the view can draw a patience bar. The controller did not change. A missing picture shows a placeholder instead of crashing. | Player request: the game should look and feel more like a game. The rules did not move, which shows the model/view boundary doing its job. 5 new tests. |

## Changes between prototypes

What is different between the **Deliverable 3 hand-in** (commit `7b1a2e5`) and the code now. The detailed reasons for each change are in the change-log tables above (row numbers in the last column). Prototype 1 is the first row below. Prototype 2 is every row after it.

### By commit

| Commit | What changed for the player | Change-log rows | Tests |
|---|---|---|---|
| `7b1a2e5` (D3 hand-in) | One **Complete Order** button removes the front customer. Customers arrive every 8 s on day 1, 1 s faster each day. Seven 60-second days, three lives. | 1 to 8 | 38 |
| `7519ee0` | Players now **make the drink**: click ingredients into a cup (recipe card shown), then Complete Order. A wrong cup is dumped and locks the buttons for 3 s. Arrival floor raised from 3 s to 5 s. | 9 to 18 | 60 |
| `91771fb` | **Random arrival gaps** (plus or minus 2 s). A **"you completed day X" popup** pauses the game between days. | 19, 20 | 68 |
| `0b9e2d6` | The **line clears at the end of each day**, and each customer left in line costs a **life** (day 7 included). | 21, 22 | 78 |
| `050ea57` | No customer arrives in the **last 3 seconds** of a day. | 22 | 79 |
| `e429481` (Prototype 2 begins) | **Harder arrivals**: the average gap shrinks to 3 s on day 7, with gaps of 2 to 4 s. Prototype 2 README and the patience-timer plan added. | 24 | 81 |
| `1e21d4d` | **Patience timer**: the customer at the front of the line walks out after 15 s, costing a life, while the customers behind keep their place. The view shows a countdown. | 23 | 92 |
| `694fa56` | **Restart and win/lose screen**: a separate YOU WIN / GAME OVER screen with the reason and a Play Again button. **GUI tests** that drive the real window. A dedicated interleaved FIFO test and more model tests, including a teammate's. | 25, 26, 27 | 120 |
| `9cf35fb` | **Boundary leaks closed**: `GameStatus` is its own enum and the view gets the day count from `GameInfo.getTotalDays()`, so the view never mentions `GameState`. README finished and a draft slide deck added in `docs/`. | 28 | 122 |
| `4cee38d` | **Pixel-art window**: sprites for customers, drinks, ingredients and the shop, a filling mug, hearts and new end screens. | 29 | 127 |

### At a glance: D3 hand-in versus now

| Part | D3 hand-in | Now |
|---|---|---|
| Model classes | `Order`, `Customer`, `Line`, `TimeUtil`, `GameState` | Adds `Menu` and `GameStatus`. `Order` gains `getIngredients()`, `matches()` and a recipe constructor. `Line` gains `clear()`. |
| `GameState` | `tick()`, `completeFrontOrder()`, `addListener()` | Adds `addIngredient()`, `clearCup()`, `startNextDay()`, `restart()` and constructors taking an arrival jitter and a patience length. New rules: the front customer walks out after 15 s, cup matching, wrong-order lockout, random arrival gaps that shrink toward day 7, pause between days, line clears at closing, lives lost for leftover customers, quiet last 3 seconds. |
| `GameInfo` (what the view can read) | 8 getters | 16: adds `getCup()`, `getIngredients()`, `getRecipeCard()`, `getPenaltySecondsLeft()`, `isBetweenDays()`, `getFrontPatienceLeft()`, `getTotalDays()` and `getPatienceSeconds()`. |
| Controller (`QueueBrew`) | `onCompleteClicked()` | Adds `onIngredientClicked()`, `onClearCupClicked()`, `onNextDayClicked()` and `onPlayAgainClicked()`, plus a constructor that takes a game. Still no game rules in it. |
| View (`QueueBrewGUI`) | Labels, line list, one button | Adds ingredient buttons, Clear Cup, a cup display, a recipe card, the lockout countdown, the end-of-day popup, and a separate win/lose screen with Play Again. Still keeps no game state of its own. |
| `ModelDriver` | Plays a game by completing orders on a timer | Builds each drink and takes a clicks-per-second argument (default 3). |
| Tests | 38, in 4 files | 127, in 7 files (adds `MenuAndOrderTest`, `QueueBrewGUITest` and `SpritesTest`). |
| Not built | Patience timer, food queue, preparation times | Patience timer is built in Prototype 2 ([plan](docs/patience-timer-plan.md)). Food queue and preparation times are dropped. |

### What stayed the same

- `Line` is still the only queue, with the same `enqueue`, `dequeue`, `peek`, `isEmpty`, `getSize`, `getCapacity` and `toArray` behaviour, so FIFO order never changed.
- The model still has no Swing imports. Everything above was tested without a window.
- `GameInfo` and `GameListener` are still the only way the view sees the model, and now the view does not mention `GameState` either.

## Changes between Prototype 2 and Final

Prototype 2 here means the code at the end of the Deliverable 4 week (commit `d7036e8`, Nov 20). Everything after it is the final build.

| Part | Prototype 2 | Final |
|---|---|---|
| Model/view boundary | The view read `GameState.Status` and `GameState.TOTAL_DAYS`, and `GameInfo` depended on the class that implements it. | `GameStatus` is its own enum and `GameInfo.getTotalDays()` was added. The view never mentions `GameState` (change-log row 28). |
| Game window | Plain labels, a text list of the line, and text buttons. | Pixel art: the shop, customer sprites with drink bubbles, a patience bar and angry face, picture buttons and menu, a mug that fills, hearts, and illustrated end screens (row 29). |
| New files | | `GameStatus.java`, `Art.java`, `Sprites.java`, `sprites/`, `tools/make_sprites.py`, `SpritesTest.java` |
| `GameInfo` | 14 getters | 16: adds `getTotalDays()` and `getPatienceSeconds()` |
| Game rules | Cup, lockout, faster random arrivals, day pause, closing penalty, patience timer, Play Again | **Unchanged** |
| Controller (`QueueBrew`) | Forwards clicks and runs the timer | Same behaviour |
| Tests | 120 in 6 files | 127 in 7 files |
| Documents | README organised by prototype | README opens with final status, run instructions, attribution and GenAI note. Adds a slide deck and `writeups/`. |

## Prototype 1 Reflection (Deliverable 3, as handed in)

*This is the reflection exactly as submitted for Deliverable 3 (commit `7b1a2e5`). It describes Prototype 1 only. Everything that changed afterwards is in the Prototype 2 sections.*

### What changed from our specification?

The classes and method signatures in the spec were built as written. The differences, and why:

- **Arrival timing: the spec contradicted itself.** Section 4 said "one new customer every 5 seconds" in prose, but its constants table, the `arrivalIntervalForDay` formula and the day-2 test all assume 8 seconds on day 1 (down 1 second per day, minimum 3). The test plan also said "tick 5 times, expect one customer". We followed the table and formula (8 s), so that test became "7 ticks: nobody; 8th tick: one customer" (`firstCustomerArrivesAfterEightSeconds`).
- **`Customer.secondsWaiting` was not built.** The spec listed the field, but nothing reads it until the patience-timer stretch goal, and it had no getter or setter. We will add it with that feature, if we attempt it.
- **Stricter validation.** `Order` and `Customer` reject blank (whitespace-only) text as well as null and empty, using `isBlank()`. The spec's test table itself hints at this ("whitespace-only text if such input is rejected").
- **Message handling filled in a gap.** The spec never said when a message goes away. `tick()` clears the message at the start of each tick, and a successful `completeFrontOrder()` clears it. The empty-line and turned-away messages are public constants in `GameState` so tests and the view do not retype them.
- **`GameState.arrivalIntervalForDay` is `private static`.** We test it through behavior (day 1 arrives at 8 s, day 2 at 7 s) instead of calling it directly.
- **Tests are grouped differently.** The spec had one normal and one bad-input test per method. We wrote 38 tests grouped by behavior. Trivial getters are covered inside the scenario tests (for example `getQueueCapacity` inside `queueSizeNeverExceedsCapacity`). We added a few the spec did not list: FIFO order after dequeue-then-enqueue on a full line, message clearing, and same-seed repeatability.
- **Added `ModelDriver`**, a console driver that plays a complete game with no window. It is not in the spec. It is the "tiny driver" the rubric asks for.
- **Validation lives where the spec said.** Rules live in the model (`Line`, `GameState`, the `Order`/`Customer` constructors). The view only displays `getMessage()`. The controller does not validate anything.

### Did the model really stand alone?

Yes. Nothing in the five model classes imports Swing or `java.awt`, and `GameState` never references `QueueBrew` or `QueueBrewGUI`. All the tests and `ModelDriver` play full games using only the model. Its one outward call is `GameListener.gameChanged()`. Nothing had to move across the line to make it run. Where the line is still not clean:

- `GameInfo.getStatus()` returns `GameState.Status`, so the read-only interface depends on the class that implements it. Moving `Status` into its own top-level enum would fix this, and the view would then stop importing a model class.
- The view also reads constants from `GameState` (`GameState.TOTAL_DAYS` for the "Day x of 7" label) instead of getting them from `GameInfo`. We should add `getTotalDays()` to `GameInfo`.
- The wording of the win/lose text is in the view, but the wording of the empty-line and turned-away messages is in the model. That matches the spec (the model writes gameplay messages) but is worth defending, since it is a judgement call.

### What happened to our unknowns?

| Unknown from the scope | Status |
|---|---|
| Language and GUI toolkit | **Answered:** Java, Swing (`JFrame`, `JList`, `javax.swing.Timer`). |
| Implementing automatic arrivals and the day countdown | **Answered:** the controller's 1-second `Timer` calls `GameState.tick()`. The model counts seconds itself, so no real clock is needed to test it. |
| How to test this kind of game | **Answered for the model:** inject a seeded `Random`, call `tick()` in a loop, assert on state. No GUI is needed. **Open for the view:** we have no automated GUI tests. |
| Queue capacity | **Provisional:** 6. Not yet playtested by a person. |
| Arrival rate, and whether it should change per day | **Provisional:** 8 s on day 1, 1 s faster each day, minimum 3 s. In the driver, a player who serves every 6 s survives until day 6 and then loses, so days 6 and 7 (3 to 4 s arrivals) may be too hard. Needs playtesting. |
| Day length / game length for a demo | **Open:** `SECONDS_PER_DAY` is a single constant, so it is easy to change. Not yet decided. |
| Manual "add order" form | **Dropped:** automatic arrivals plus the seeded driver cover testing, so the form is not needed. |
| Score | **Open:** win/lose only for now. |
| Patience timers while keeping FIFO | **Open:** not started. The idea is to check only the front customer, since removing from the middle breaks FIFO. (Answered in Prototype 2: only the front customer has a timer, see change-log row 23.) |
| How to complete an order (coffee-component buttons?) and what a wrong order does | **Open:** the MVP uses one Complete Order button, so a wrong order cannot happen yet. |

### What doesn't work yet?

- No automated tests for `QueueBrew` or `QueueBrewGUI`. The GUI launched and ran for several seconds without an exception, but nobody has played a full game in it yet.
- There is no score, and no way to restart after a win or loss (the window must be closed and reopened).
- The turned-away message is only visible for one second, because the next tick clears it.
- The game balance (capacity, arrival speed on days 6 and 7) has not been checked by a human player.
- No spec'd tests are failing. The only intentional gaps are the GUI tests above.

## Prototype 1 Next Steps (written for Deliverable 4, as handed in)

*As submitted for Deliverable 3. The Prototype 2 section further down says what actually changed from this plan.*

### Finishing the MVP, in order

1. **Playtest and tune** the constants (capacity, arrival interval, day length) with a human at the keyboard, and record what we chose and why.
2. **Fix the boundary leaks** above: move `Status` out of `GameState`, add `getTotalDays()` to `GameInfo`.
3. **Polish the view:** keep the turned-away message visible longer, show the "next order" clearly, and add a Play Again button (through the controller).
4. **GUI smoke test:** one scripted check that builds `QueueBrewGUI` against a `GameState` and calls `gameChanged()` through a full game.

### Our change feature: preparation times

Different drinks take different amounts of time to make, so a black coffee is quick and a Vanilla Caramel Latte is slow. Clicking Complete Order starts preparing the front customer, and the order only leaves the line when its preparation seconds have run out. The line moves at a different speed depending on what is at the front. This changes model state and logic, and the player reaches it through the existing button and a progress display.

Prediction of what it will touch:

| Class | Change? | Why |
|---|---|---|
| `Order` | **Yes (model)** | Add `getPrepSeconds()`; a constructor taking prep time (the old one gets a default). |
| `GameState` | **Yes (model)** | New state: the order being prepared and seconds left. `tick()` counts it down and finishes the order. `completeFrontOrder()` now means "start preparing". It needs rules for clicking while already preparing. |
| `GameInfo` | **Yes (boundary)** | One new getter for the prep seconds left, so the view can show it. |
| `QueueBrewGUI` | **Yes (view)** | Display the progress and disable the button while preparing. |
| `Line`, `Customer`, `TimeUtil`, `GameListener` | **No** | The queue still only enqueues, dequeues and peeks. Nothing about FIFO changes. |
| `QueueBrew` | **Should not** | `onCompleteClicked()` still just forwards the click to the model. If it has to change, that is a boundary problem we should report. |

*GenAI tip from the assignment: check this list with GenAI before committing.* [TEAM: ask Claude which classes the feature forces you to edit, compare to this table, and note what you asked in the GenAI note below.]

### Stretch goals

- **Committing to:** preparation times (above, as the change feature).
- **Already done:** rising difficulty. Arrivals speed up each day, implemented in `GameState` and tested.
- **Dropping:** the food queue (a second queue is a lot of extra UI and model state) and patience timers (we do not have a good answer for FIFO yet). We can revisit patience timers if there is time after the change feature.

### New tests needed

- `Order`: prep seconds stored; rejects zero or negative prep time (bad input).
- `GameState`: clicking starts prep and the order stays in line; the order leaves exactly when the prep seconds end; clicking while preparing changes nothing and gives a message; clicking on an empty line still gives the empty-line message; no prep progress after the game ends; the line cannot lose its front customer mid-prep.
- `Line`: no new tests, since it is unchanged. That is part of the prediction.

### Who does what

Roles follow the spec's Division of Work. [TEAM: confirm each owner before submitting.]

| Item | Owner |
|---|---|
| Playtest and tune constants | Everyone, recorded by Veronica |
| Boundary fixes (`Status`, `getTotalDays`) | Nandini |
| Preparation times in the model (`Order`, `GameState`, `GameInfo`) and their tests | Veronica, Nandini |
| View changes (progress display, Play Again, message timing) | Shea |
| Controller (restart wiring) and GUI smoke test | JC |
| Reflection and README update for Deliverable 4 | JC |

## Prototype 2 Reflection (Deliverable 4)

*Prototype 2 (Deliverable 4). The patience timer is built, so the results are filled in below. The prediction it is compared with is in [docs/patience-timer-plan.md](docs/patience-timer-plan.md).*

### How did the design absorb the change?

**Features already built in Prototype 2 (before the timer).** Classes touched, from the commit history:

| Feature | Model | Controller | View | Not touched |
|---|---|---|---|---|
| Making the drink and wrong-order lockout (rows 9 to 18) | `Order`, `Menu` (new), `GameState`, `GameInfo` | `QueueBrew` (2 new methods) | `QueueBrewGUI` | `Line`, `Customer`, `TimeUtil` |
| Random arrival gaps, harder arrivals toward day 7 (rows 19, 24) | `GameState` | none | none | everything else |
| Day-end popup and pause (row 20) | `GameState`, `GameInfo` | `QueueBrew` (1 new method) | `QueueBrewGUI` | `Line`, `Customer`, `Order`, `Menu` |
| Line clears and lives lost for leftovers, quiet last 3 seconds (rows 21, 22) | `Line`, `GameState` | none | `QueueBrewGUI` (message text only) | `Customer`, `Order`, `Menu` |

`ModelDriver` was also updated in the cup, popup and arrival commits so it can still play a full game. The arrival-timing changes stayed entirely inside `GameState` (plus the driver's clicks-per-second setting), which is what we wanted from keeping the rules in one model class. The cup and the popup both needed the controller to forward new clicks, because each added a new player action.

**The patience timer (built).**

- **Predicted (before building):** the timer should touch `GameState` (new countdown state and walk-out rule) and `GameInfo` (one new getter) in the model, and `QueueBrewGUI` in the view. It should **not** touch `Line`, `Customer`, `Order`, `Menu` or the controller `QueueBrew`.
- **Actual:** the timer touched exactly the predicted classes. `GameState` gained the countdown (`frontPatienceLeft`, `PATIENCE_SECONDS`, a private `frontWalksOut()`, and resets where the front customer changes: serving, an arrival into an empty line, and closing time). `GameInfo` gained one getter, `getFrontPatienceLeft()`. `QueueBrewGUI` gained one label. `GameStateTest` gained 11 tests. `Line`, `Customer`, `Order`, `Menu`, `QueueBrew` and `ModelDriver` were **not** touched, matching the prediction.
- **What matched:** the model-only prediction held. `Line.peek()` and `dequeue()` were enough, so the timer needed no change to the queue, which is the point of timing only the front customer.
- **What surprised us:** (1) existing tests that wait a long time without serving would now see customers walk out, so `GameState` needed a second extra constructor, `GameState(Random, int, int patienceSeconds)`, to switch walk-outs off. The plan listed this as an open question, but it is a new public signature we had not predicted. (2) The timer makes doing nothing lose faster: the "lazy" driver now loses after 52 seconds instead of 60.

### Did the change cross the model/view line?

No. The view learned exactly one new thing, `GameInfo.getFrontPatienceLeft()`, and only formats it as text. The controller needed no change because the player takes no new action. When someone walks out and what it costs live only in `GameState`.

### What changed from our Deliverable 3 plan?

- **We built more than planned, before the planned feature.** The Prototype 1 Next Steps listed a short MVP to-do list and one change feature (preparation times). Since the hand-in we also built, from playtest feedback: making the drink from ingredients (change-log row 9), a wrong-order lockout (18), random arrival gaps (19), a day-end popup that pauses the game (20), clearing the line each day (21), losing a life for each customer left at closing and no arrivals in the last 3 seconds (22), and arrivals that get faster toward day 7 (24). None of these were in the D3 plan. They are listed with reasons in the Prototype 2 change table, and by commit in [Changes between prototypes](#changes-between-prototypes).
- **The change feature switched.** The Prototype 1 Next Steps named *preparation times* as the Deliverable 4 change feature. We used the *patience timer* instead, because the scope already listed it as a stretch goal and we had settled how to keep FIFO (only the front customer can walk out).
- Preparation times were not built. They are listed as dropped under the stretch goals below.

### What doesn't work yet?

- The patience length (15 s) and its cost (one life) are defaults chosen without a playtest, and the walk-out message is visible for only one second because the next tick clears it.
- There is no score, and game balance (arrival gaps, patience, lockout, life loss for leftover customers) is only lightly playtested.
- The window now uses pixel art (row 29) but has no animation or sound. (The two boundary leaks this section used to list, `Status` inside `GameState` and the view reading `GameState.TOTAL_DAYS`, are fixed in change-log row 28.)

### What design change would make the next feature cheaper?

- **Done in the final build:** move `GameStatus` into its own enum and add `getTotalDays()` to `GameInfo`, so the view stops importing model internals.
- **Split `GameState`.** It has grown to about 480 lines and now holds the arrival schedule, the day clock, the cup and the patience clock as well as the rules. Pulling the arrival timing and the day clock into small classes would make the next rule change touch less code.
- **Gather the tuning constants in one place** (day length, arrival schedule, patience, lockout), because every playtest asked us to change one of them.
- **Keep new graphics behind the same boundary.** Art, sound and animation should read `GameInfo` and listen for `gameChanged()` like the current view does, so the model needs no change for them.
## Prototype 2 Next Steps (written for Deliverable 4, and how they ended)

### What was left, in order

1. ~~Patience timer~~ **Done** in the model, view and tests (see the plan).
2. ~~Fix the existing tests~~ **Done**: they use the patience-off constructor, and the patience tests use the real 15 s.
3. ~~Fix the boundary leaks~~ **Done** in the final build (change-log row 28).
4. ~~Play Again button~~ **Done**, with a win/lose screen. Still open: show the turned-away and walk-out messages for longer than one second.
5. **Playtest and tune** the constants together: only partly done.
6. ~~GUI smoke test~~ **Done**: `QueueBrewGUITest` has 15 tests that drive the real window.
7. ~~Finish the README~~ **Done**.

### Stretch goals

- **Built:** patience timer (the change feature) and rising difficulty (arrivals speed up each day).
- **Dropped:** preparation times (replaced as the change feature) and the food queue (too much extra model and view state).

### What we would do next

- ~~Make the GUI feel more like a game~~ pixel art is **done** (row 29). Still open: animation and sound, behind the same boundary.
- A score, and message text that stays on screen longer than one second.
- A proper playtest of the balance with people who have not seen the game.

