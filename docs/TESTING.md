# Testing

## Automated tests

```
gradle testDebugUnitTest
```

Unit tests cover the data model, the cell and JSON codecs, validation rules, progress bits, entity mapping, and repository logic (using an in-memory fake of the database).

## Manual checklist (0.2.0, editor)

Test on a real device, in light and dark mode. Create a new pattern for these checks.

### Opening and colors
- [ ] Tapping a pattern opens the editor with the whole grid centered.
- [ ] With no colors, the palette shows "Add a color to start drawing", and touching the grid shows "Add and select a color first".
- [ ] "Add color" → Custom: the sliders and the hex field stay in sync, and "Add" adds the color and selects it.
- [ ] A hex code that is not 6 valid characters shows an error and does not change the color.
- [ ] "Add color" → DMC: the list loads, searching "blue" or "310" filters it, and tapping a row adds that color.
- [ ] Adding the same color twice does not create a duplicate.
- [ ] Long press a color: Edit color opens. Saving a changed color updates the grid. A color that is used cannot be removed (message). A color that is unused can be removed.
- [ ] The Symbols switch shows a different symbol on each color, readable on light and dark colors.

### Drawing
- [ ] Pencil: tap draws one cell, dragging draws a continuous line, even when dragging fast.
- [ ] Eraser clears cells. Fill fills a closed area only. Picker selects the color under the finger and returns to the previous tool.
- [ ] Line and Rectangle: a preview follows the finger and the result is drawn on release. The Filled switch appears only for Rectangle.
- [ ] Mirror cycles Off, Left–right, Top–bottom, Both, shows the axis, and paints the mirrored cells.
- [ ] Touching outside the grid does nothing.

### View
- [ ] Two fingers pan and zoom. Starting a two-finger gesture does not leave a stray dot.
- [ ] Fit returns to the whole grid. The grid cannot be dragged completely out of view.
- [ ] Grid switch hides the thin lines. A stronger line appears every 10 cells.

### Undo, redo and saving
- [ ] Each stroke is one undo step. Undo and Redo buttons enable and disable correctly.
- [ ] Close the app completely and reopen the pattern: the drawing and colors are still there.
- [ ] Leave the editor right after drawing and reopen it: the last stroke is saved.
- [ ] The library card shows the new stitch count, and "0% done" progress.
- [ ] Rotate the device in the editor: nothing is lost.

### Large grid
- [ ] A 250 × 250 pattern pans and zooms smoothly, fills in under a second, and undoes the fill.

## Manual checklist (0.1.0)

Test on a real device or emulator, in both light and dark mode.

### Install and first launch
- [ ] The app installs and opens without asking for any permission.
- [ ] The first screen shows "No patterns yet" and a "New pattern" button.

### Create a pattern
- [ ] Tapping "New pattern" opens the dialog with Cross stitch selected and 50 × 50.
- [ ] "Create" is disabled while the name is empty or only spaces.
- [ ] Choosing another craft changes the width and height to that craft's defaults.
- [ ] A width or height of 0 or 251 shows an error and disables "Create".
- [ ] A size of 1 and a size of 250 are both accepted.
- [ ] Creating a pattern closes the dialog, shows "Pattern created", and adds it to the list.
- [ ] A name longer than 60 characters is cut at 60.

### Library list
- [ ] Each card shows the name, size, craft, and "No stitches yet".
- [ ] The newest or most recently changed pattern is at the top.
- [ ] The last card is not hidden behind the "New pattern" button.

### Rename
- [ ] Menu → Rename opens a dialog with the current name.
- [ ] "Save" is disabled for an empty name.
- [ ] Saving shows "Pattern renamed" and the list updates.

### Duplicate
- [ ] Menu → Duplicate adds "<name> (copy)" with the same size and craft.
- [ ] A message "Pattern duplicated" appears.

### Delete
- [ ] Menu → Delete asks for confirmation and names the pattern.
- [ ] Cancel keeps the pattern.
- [ ] Delete removes it and shows "Pattern deleted".
- [ ] Deleting the last pattern shows the empty state again.

### Details
- [ ] Menu → Details shows craft, size, stitches, progress, created and last changed.
- [ ] The back arrow and the system back gesture both return to the library.

### Persistence and state
- [ ] Close the app completely and reopen it: patterns are still there.
- [ ] Rotate the device with a dialog open: the dialog and its text stay.
- [ ] Turn on airplane mode: everything still works.

### Appearance and accessibility
- [ ] Light and dark themes both look correct and follow the system setting.
- [ ] With the largest system font size, text is readable and nothing is cut off.
- [ ] With TalkBack on, the menu button reads "More options for <name>" and the back button reads "Back".
- [ ] All buttons are easy to tap (at least about 48 dp).

### Release build
- [ ] The release APK from CI installs and runs.
- [ ] The release APK is signed with the project keystore (`apksigner verify --print-certs`).
