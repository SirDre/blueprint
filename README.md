[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/P7tvyd22)
# COMP1502 Assignment 2

## Instructions
https://docs.google.com/document/d/1mE16fA_jwJFQojebg2FZoSbkSTRxZOfYgid7KoClAZI/edit?usp=sharing

## Coding Guidelines
https://docs.google.com/document/d/1U1hqg2SA_-B1W0YXaSHK1pHQLBtWSMVByfWmb7cD8xE/edit?usp=sharing

## Javadoc Generation
You can generate JavaDoc for this project by running `javadoc -d doc -sourcepath src -subpackages main`.

## General Information:
https://drive.google.com/drive/folders/12SKWh0bfTTOgTZeLHBbkSgtP0Io9c-eQ?usp=drive_link

a2-2025-03-10-tests
    the schedule
    Tests will be released on this schedule:

    Monday, March 3
    Thursday, March 6
    Monday, March 10 
    Thursday, March 13
    instructions
    Replace the src/test directory you currently have in your project with the one present in this repo.
    Replace the res/marking directory you currently have in your project with the one present in this repo.

## Memory Diagram:
A representation of the classes: ([+] public [-] private [~] Emum):

    class Building {
	    +MAX_ROWS = 3
	    +MAX_COLS = 2
	    -DiceStack[][] building
	    -int height
	    -boolean isValid
	    -int numberOfDice
	    -int maxStack
	    -ViolationList buildingRuleViolations
	    +add(Die, row, column)
	    +getDie(row, column, level)
	    +getHeight(row, column)
	    +getViolations()
	    +isValid()
    }
    class BlueprintsScoringApp {
	    -String buildingPath
	    -String blueprintPath
	    -String resultPath
	    +BlueprintsScoringApp(buildingPath, blueprintPath, resultPath)
	    +run()
    }
    class DiceStack {
	    -ArrayList~Die~ dieStackArrayList
	    -int height
	    -ViolationList violationList
	    +add(Die)
	    +getDie(level)
	    +getHeight()
	    +getViolations()
	    +isValid()
    }

    class Die {
	    -Material material
	    -int face
	    +getMaterial()
	    +getFace()
    }

    class Material {
	    WOOD
	    RECYCLED
	    STONE
	    GLASS
    }

    class Blueprint {
	    -String BLUEPRINT
	    +isOpenSpace(row, column)
	    +isProhibitedSpace(row, column)
	    +heightTargetAt(row, column)
	    +getHeight(row, column)
    }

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
	    +getGlassScore()
	    +getRecycledScore()
	    +getStoneScore()
	    +getWoodScore()
	    +getBonusScore()
	    +getTotalScore()
	    +getViolations()
    }

    class RuleViolation {
	    DESCENDING_DICE
	    BUILDING_OVERLARGE
	    STACK_OVERLARGE
	    INVALID_PLACEMENT
    }

    class ViolationList {
	    -EnumSet~RuleViolation~ violations
	    +add(RuleViolation)
	    +hasViolations()
    }

    class BlueprintFileReader {
	    +load(filenamePath)
    }

    class BuildingFileReader {
	    +load(filenamePath)
    }

    class ScoringResultFileWriter {
	    -ScoringResult result
	    +write(resultPath)
    }

    class GlassScorer {
	    -Building building
	    +score()
	    +score(Building)
    }

    class WoodScorer {
	    -Building building
	    +score()
	    +score(Building)
    }

    class StoneScorer {
	    -Building building
	    +score()
	    +score(Building)
    }

    class RecycledScorer {
	    -Building building
	    +score()
	    +score(Building)
    }

	<<enumeration>> Material
	<<enumeration>> RuleViolation
	<<utility>> BlueprintFileReader
	<<utility>> BuildingFileReader
