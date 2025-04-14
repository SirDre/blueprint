[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/UrxCzplg)
# COMP1502 A3-Phase 3 Starting Template

## Memory Diagram:
A representation of the classes: ([+] public [-] private [~] Emum):
    ###Main application classes
    class BlueprintsScoringApp {
        +run(): void
    }
    BlueprintsScoringApp --> ScoringResult
    
    ### Core domain classes
    
    class Blueprint {
        -String BLUEPRINT
        +isOpenSpace(Space): boolean
        +isProhibitedSpace(Space): boolean
        +heightTargetAt(Space): int
        +getHeight(Space): int
        +toString(): String
    }

    class Building {
        -DiceStack[][] building
        -int height
        -boolean isValid
        -int numberOfDice
        -int maxStack
        -ViolationList buildingRuleViolations
        +add(Die, Space): void
        +add(DiceStack, Space): void
        +isEmpty(): boolean
        +isValid(): boolean
        +getDie(Space, int): Die
        +getStack(Space): DiceStack
        +getHeight(): int
        +getViolations(): ViolationList
        +all(Material): ArrayList~Die~
        +allOnLevel(Material, int): ArrayList~Die~
        +allAdjacentTo(Material): ArrayList~Die~
    }

    class Die {
        -Material material
        -int face
        +getMaterial(): Material
        +getFace(): int
        +toString(): String
    }

    class DiceStack {
        -ArrayList~Die~ dieStackArrayList
        -int height
        -ViolationList violationList
        +add(Die): void
        +isEmpty(): boolean
        +isValid(): boolean
        +getDie(int): Die
        +getDice(): ArrayList~Die~
        +getHeight(): int
        +getViolations(): ViolationList
    }

    ### Enums
    class Material {
        <<enumeration>>
        WOOD
        RECYCLED
        STONE
        GLASS
    }

    class RuleViolation {
        <<enumeration>>
        DESCENDING_DICE
        BUILDING_OVERLARGE
        STACK_OVERLARGE
        INVALID_PLACEMENT
    }

    ### Position related classes
    class Position {
        <<abstract>>
        -int val
        -List~Die~ dice
        +getVal(): int
        +addDie(Die): void
        +getDice(): List~Die~
    }

    class Row {
        +static at(int): Row
    }

    class Col {
        +static at(int): Col
    }

    class Space {
        -Row row
        -Col col
        +static from(Row, Col): Space
        +static from(Col, Row): Space
        +rowVal(): int
        +colVal(): int
    }

    ### Scorer classes
    class GlassScorer {
        -Building building
        +score(): int
        +static score(Building): int
    }

    class RecycledScorer {
        -Building building
        +score(): int
        +static score(Building): int
    }

    class StoneScorer {
        -Building building
        +score(): int
        +static score(Building): int
    }

    class WoodScorer {
        -Building building
        +score(): int
        +static score(Building): int
    }

    ### Result and violation classes
    class ScoringResult {
        -Blueprint blueprint
        -Building building
        -ViolationList violations
        -int glassScore
        -int recycledScore
        -int stoneScore
        -int woodScore
        -int bonusScore
        -int totalScore
        +getBlueprint(): Blueprint
        +getBuilding(): Building
        +getViolations(): ViolationList
        +getGlassScore(): int
        +getRecycledScore(): int
        +getStoneScore(): int
        +getWoodScore(): int
        +getBonusScore(): int
        +getTotalScore(): int
    }

    class ViolationList {
        -EnumSet~RuleViolation~ violations
        +hasViolations(): boolean
        +add(RuleViolation): void
        +addAll(ViolationList): void
        +toString(): String
    }

    ### File I/O classes
    class BlueprintFileReader {
        +static load(String): Blueprint
    }

    class BuildingFileReader {
        +static load(String): Building
        +static load(String, Loggable): Building
    }

    class ScoringResultFileWriter {
        -ScoringResult result
        +write(String): void
    }

    ### Logging classes
    class Loggable {
        <<interface>>
        +log(String): void
    }

    class SimpleLogger {
        -List~String~ messages
        +log(String): void
        +getMessages(): List~String~
    }

    ### Exceptions
    class InvalidBuildingException {
    }

    class InvalidPlacementException {
    }

    class InvalidBlueprintTemplateException {
    }

    class InvalidColException {
    }

    class InvalidRowException {
    }

    class InvalidDieFaceException {
    }

    class InvalidDieMaterialException {
    }

    class InvalidLevelException {
    }
