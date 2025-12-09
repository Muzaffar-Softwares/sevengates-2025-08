# Requirements Document

## Introduction

This document specifies the removal of the redundant "Quick adjust" weight buttons from the Log Session screen. The current implementation provides two ways to adjust weight values: a stepper control with ±2.5kg increments and a separate "Quick adjust" row with ±2.5kg and ±5kg chips. The stepper control already provides sufficient functionality for weight adjustments, making the Quick adjust row redundant and adding unnecessary UI clutter.

## Glossary

- **Log Session Screen**: The screen where users record their workout sets, including reps, weight, and RIR (Reps In Reserve)
- **Quick Adjust Row**: A row of AssistChip buttons providing -5kg, -2.5kg, +2.5kg, +5kg weight delta adjustments
- **Weight Stepper**: The primary weight control using StepperRow with ±2.5kg increment/decrement buttons
- **SetEditorCard**: The Compose component that displays controls for editing a single workout set

## Requirements

### Requirement 1

**User Story:** As a user logging a workout session, I want a streamlined weight input interface, so that I can quickly adjust weights without redundant controls cluttering the screen.

#### Acceptance Criteria

1. WHEN the Log Session screen displays a set editor THEN the system SHALL show only the Weight stepper control for weight adjustments
2. WHEN the Quick adjust row is removed THEN the system SHALL preserve all existing Weight stepper functionality unchanged
3. WHEN a user adjusts weight using the stepper THEN the system SHALL continue to increment or decrement by 2.5kg per tap

### Requirement 2

**User Story:** As a developer maintaining the codebase, I want unused code removed, so that the codebase remains clean and maintainable.

#### Acceptance Criteria

1. WHEN the Quick adjust feature is removed THEN the system SHALL remove the WeightQuickAdjustRow composable function
2. WHEN the Quick adjust feature is removed THEN the system SHALL remove the onWeightDelta/onWeightQuickAdjust callback parameters from all affected composables
3. WHEN the Quick adjust feature is removed THEN the system SHALL remove the adjustSetWeight function from AppViewModel
4. WHEN the Quick adjust feature is removed THEN the system SHALL remove any associated test code for the Quick adjust functionality
