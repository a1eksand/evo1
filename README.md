# evo1

![It's alive!](img/evo1.png)

An artificial-life / neuroevolution sandbox in plain Java (no external dependencies).

A toroidal 1024×1024 grid is populated with cells. Each cell is controlled by its own small
feed-forward neural network. Every step the network looks at the cell's surroundings and picks an
action — move, rotate, sleep, attack, divide or regenerate a neighbour. Cells spend and gain energy,
die of exhaustion or old age, and reproduce by division with occasional random mutation of their
network weights. Selection is implicit: whatever survives, spreads.

The world is rendered live in a Swing window, and the simulation is controlled from a console REPL.

## Requirements

- JDK 17+ (uses `java.util.random.RandomGenerator`, text blocks, switch expressions)

## Build & run

From the project root:

```sh
javac -d out/production/evo1 $(find src -name '*.java')
java -cp out/production/evo1 ui.MainWindow
```

Or open the project in IntelliJ IDEA (`evo1.iml`) and run `ui.MainWindow`.
`src/META-INF/MANIFEST.MF` sets `ui.MainWindow` as `Main-Class` for a jar artifact.

The simulation starts **paused** — type `start` in the console.

## Controls

### Window

| Action                | Effect                                         |
|-----------------------|------------------------------------------------|
| Drag with left button | Pan the view (applied on release)              |
| Mouse wheel           | Zoom in / out (pixels per cell, min 1)         |
| Click on a cell       | Print the cell id to stderr                    |

The overlay in the top-right corner shows, top to bottom: render FPS, simulation iterations per
second, cell updates per second, view offset `x`/`y`, scale `s`, current step `ST` and cell count `CC`.

### Console commands

| Command                    | Description                                                       |
|----------------------------|-------------------------------------------------------------------|
| `start`                    | Resume the simulation                                             |
| `stop`                     | Pause the simulation                                              |
| `save [PREFIX]`            | Serialize the full world to `PREFIX<timestamp>.state.jsd`         |
| `snap [PREFIX]`            | Write cell positions + network signatures to `PREFIX<timestamp>.state.csv` |
| `load FILE`                | Load a `.state.jsd` (full state) or `.state.csv` (snapshot) file  |
| `logger [CLASS LEVEL]`     | Show logger levels, or set the level for a class                  |
| `vars [NAME VALUE]`        | Show simulation parameters, or change one at runtime              |

Any other input prints the help.

## Simulation model

### Cells

Each cell has energy, an age counter, a facing direction (E/N/W/S) and a neural net. Its colour is
derived from a hash of the net's weights, so related lineages look alike.

A cell dies when its energy drops to ≤ 0 or its age exceeds `MAX_ITERATIONS`.

**Inputs (7):** own energy, energy of the cell in front, sum of energy of the 4 orthogonal
neighbours, sum of energy of all 8 neighbours, genome difference to the cell in front, summed genome
difference to the orthogonal neighbours, and whether the front cell is occupied.

**Outputs (7)** — the action(s) with the maximal output value are executed:

| Action       | Effect                                                                                     |
|--------------|--------------------------------------------------------------------------------------------|
| move         | Step forward if the front cell is free (`ACTION_COST_MOVE`)                                |
| rotate       | Turn to a random other direction (`ACTION_COST_ROTATE_1`)                                  |
| sleep        | Gain `ACTION_SLEEP_PRISE` energy                                                           |
| attack 1     | If weaker, the target is eaten; otherwise the target loses energy equal to the attacker's  |
| attack 2     | Drain `ACTION_ATTACK_2_PRISE` energy from the target, killing it if it has less            |
| divide       | Spawn a (possibly mutated) child in front, giving it half the energy; if blocked, rotate   |
| regenerate   | Transfer `ACTION_COST_REGENERATE` energy to the cell in front                              |

### Neural network & mutation

`netbase.Net` is a fully connected net with 4 hidden layers of 7 neurons and linear activations
(sigmoid, tanh and step are also available). All weights and activation parameters are stored in a
flat `double[]` *signature*, which acts as the genome: it is used for colouring, genome-difference
inputs, CSV snapshots and mutation. On division, with probability 1/50 one random gene is shifted by
up to ±0.01.

### Parameters (`vars`)

| Name                     | Default |
|--------------------------|---------|
| `INITIAL_ENERGY`         | 20      |
| `MAX_ITERATIONS`         | 25      |
| `ACTION_COST_MOVE`       | 5       |
| `ACTION_COST_ROTATE_1`   | 1       |
| `ACTION_COST_ROTATE_2`   | 1       |
| `ACTION_SLEEP_PRISE`     | 5       |
| `ACTION_COST_ATTACK_1`   | 15      |
| `ACTION_COST_ATTACK_2`   | 5       |
| `ACTION_ATTACK_2_PRISE`  | 10      |
| `ACTION_COST_REGENERATE` | 10      |

Example: `vars ACTION_COST_MOVE 10`.

World size (`Field.SIZE = 1024`), RNG seed (`Field.SEED = 37`) and initial population
(`10 × SIZE`) are constants in `universe.Field` / `ui.MainWindow`.

## Concurrency

The world is updated by `orchestration.SeveralSingleThreadExecutorUpdater` (4 threads by default).
The field is split into `2 × N` vertical stripes; even stripes are processed in parallel first, then
odd ones, so neighbouring stripes are never updated at the same time. Each worker thread has its own
seeded RNG (`utils.TLRandom`), keeping runs reproducible. Alternative updaters
(`FixedThreadPoolUpdater`, `ForkJoinTaskUpdater`) are available in the same package.

Simulation and rendering run on separate threads with independent rate limits (60 IPS / 30 FPS by
default, see `Orchestrator`).

## Project layout

```
src/
  netbase/        neural network: Net, activation functions, NetTest
  netbase/impl/   layers, neurons, weight iterator
  universe/       Field interface, simulation parameters
  universe/impl/  FieldImpl (grid, wrap-around, cell pool), CellImpl (cell logic)
  orchestration/  Orchestrator (update/render loops), updaters, OrchestratorTest
  ui/             MainWindow (entry point, REPL), Canvas (Swing renderer)
  utils/          Logger, thread-local RNG/queue, serialization helpers
```

## Tests

There is no test framework; tests are plain `main` classes:

```sh
java -cp out/production/evo1 netbase.NetTest
java -cp out/production/evo1 orchestration.OrchestratorTest
```

- `NetTest` checks network outputs against known values for a fixed seed.
- `OrchestratorTest` runs a headless simulation for 400 steps, prints throughput (cells/ms) and writes
  `OrchestratorTest1.csv` and `OrchestratorTest2.csv` (the second run starts from the first snapshot).
  Verify determinism against the committed checksums:

  ```sh
  md5sum -c OrchestratorTest1.csv.md5sum OrchestratorTest2.csv.md5sum
  ```
