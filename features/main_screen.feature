Feature: Main Screen
  As a user of the ReferenceAndroid app
  I want the main screen to load correctly and respond to my interactions
  So that I can use the app reliably in all conditions

  # ── App Launch ──────────────────────────────────────────────────────────────

  Scenario: Toolbar is visible on launch
    Given the app is launched
    Then the toolbar should be displayed on screen

  Scenario: Toolbar displays the correct application title
    Given the app is launched
    Then the toolbar should show the title "ReferenceAndroid"

  Scenario: Main content text is displayed on launch
    Given the app is launched
    Then the text "Hello World!" should be visible on screen

  Scenario: FAB button is visible on launch
    Given the app is launched
    Then the floating action button should be visible in the bottom-right corner

  # ── Options Menu ────────────────────────────────────────────────────────────

  Scenario: Settings menu item appears when overflow menu is opened
    Given the app is launched
    When the user taps the overflow menu button
    Then a menu item with the label "Settings" should be displayed

  # ── FAB Interaction ─────────────────────────────────────────────────────────

  Scenario: Tapping the FAB shows a snackbar with the correct message
    Given the app is launched
    When the user taps the floating action button
    Then a snackbar should appear with the message "Replace with your own action"

  # ── Screen Rotation ─────────────────────────────────────────────────────────

  Scenario: Main content text remains visible after rotating to landscape
    Given the app is launched
    When the device is rotated to landscape orientation
    Then the text "Hello World!" should still be visible on screen

  Scenario: FAB remains visible after rotating to landscape
    Given the app is launched
    When the device is rotated to landscape orientation
    Then the floating action button should still be visible on screen

  Scenario: FAB remains functional after rotating to landscape
    Given the app is launched
    When the device is rotated to landscape orientation
    And the user taps the floating action button
    Then a snackbar should appear with the message "Replace with your own action"
