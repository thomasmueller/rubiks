# Rubiks
Rubik's Cube Beginner Solution in 7 Steps
(Not affiliated with Rubik's Brand Ltd.)

## Solving Instructions (German)

https://github.com/thomasmueller/rubiks/blob/main/docs/german.pdf

## 2D Cube

https://thomasmueller.github.io/rubiks/

## 3D Cube (Work in Progress)

https://thomasmueller.github.io/rubiks/cube3d.html

## Java Build & Run

Requires a JDK (Java 11+). No build tool needed — compile directly with `javac`:

```sh
mkdir -p out
javac -d out src/org/cube/*.java
```

- Run the unit tests (ported from `docs/js/test-cube.js`):
  ```sh
  java -cp out org.cube.TestCube
  ```
- Print the solved cube state:
  ```sh
  java -cp out org.cube.CubeTool
  ```
- Launch the interactive GUI (ported from `docs/js/cube-ui.js`):
  ```sh
  java -cp out org.cube.Gui
  ```
