# Climate Change Simulation

A Java-based climate change simulation developed as a group project for the *Programmierparadigmen* course at TU Wien. The project models climate mitigation strategies, dynamic budgets, economic impacts, and natural disasters over a 100-year timeframe (90 days per year) while exploring multiple programming paradigms.

## Overview

The simulation evolves across multiple assignments, moving from a basic parameterized model to a modular, multi-paradigm architecture:

- **Environmental & Economic Modeling:** Tracks core climate metrics (`Temperatur`, `Wasservorrat`, `CO2-Konzentration`, `Wohlbefinden`), dynamic annual budgets driven by societal well-being, mitigation measures (e.g., `Staudamm`, `Aufforstung`), and sudden natural disasters (`Waldbrand`, `Gewitter`).
- **Multi-Paradigm Architecture:** Combines **object-oriented** design (interfaces, encapsulation, polymorphism), **procedural** control flow (time-step simulation loops), and **functional** analysis (Java Streams, lambdas, higher-order functions, pure functions, and referential transparency).
- **Design by Contract:** Documents interfaces and classes with explicit preconditions, postconditions, invariants, and history constraints, alongside `STYLE:`, `GOOD:`, and `BAD:` code-quality annotations.
- **Generic Containers & Subtyping:** Implements custom generic data structures (`Set`, `Set2`, `ESet`, `Store`, `Check`, `BackCheck`) without relying on standard `java.util` collections for core storage.

## Project Structure

Core simulation and analysis classes include:

| Area | Key Files |
| :--- | :--- |
| **Climate Metrics & State** | `Kennzahl.java`, `BasisKennzahl.java`, `KlimaZustand.java` |
| **Economy, Budget & Measures** | `Wirtschaft.java`, `KlimaBudget.java`, `Massnahme.java`, `Staudamm.java`, `Aufforstung.java` |
| **Natural Disasters & Simulation** | `Naturkatastrophe.java`, `Waldbrand.java`, `Gewitter.java`, `Simulation.java`, `Test.java` |
| **Functional Analysis** | `FunktionaleAnalyse.java` (side-effect-free snapshots, filtering, reduction, decade grouping, longest crisis streak) |
| **Actions & Generic Containers** | `Action.java`, `LocalAction.java`, `Shadowing.java`, `GreenUmbrella.java`, `UrbanLandscaping.java`, `Set.java`, `Set2.java`, `ESet.java`, `Check.java`, `BackCheck.java` |

*(Depending on the branch or folder, files correspond to individual course assignments.)*

## Getting Started

### Prerequisites

- **Java Development Kit (JDK)** (uses only standard Java packages; tested with JDK 25 / modern Java supporting `Stream.toList()` and `Map.of()`).

### Compile & Run

Clone the repository, navigate to the directory containing the `.java` files, and run:

```bash
javac *.java
java Test
