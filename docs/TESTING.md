# Testing

## Automated tests

```
gradle testDebugUnitTest
```

Unit tests cover the data model, the cell and JSON codecs, validation rules, progress bits, entity mapping, and repository logic (using an in-memory fake of the database).

## Manual checklist (1.3.0, Perler beads and board shapes)

Install 1.2.0 first with a pattern, then update to 1.3.0.

- After updating, your patterns are intact and square.
- New pattern → Perler beads: a "Board shape" drop-down (Square, Circle, Hexagon) appears. With another craft chosen it disappears again.
- Circle: one "Diameter" field; creating a 29 gives a round board with the corners dimmed to the background. Hexagon: a "Width" field and a note with the resulting size; the board has a flat top and bottom with the corners cut.
- Try every tool near the edge and in the corners: nothing can be drawn outside the outline. Fill stays on the board. Brush sizes, mirror, line and rectangle only paint inside.
- Select all, copy, paste and move: nothing lands outside the outline.
- Resize a circle larger and smaller: the outline stays, stitches outside it are removed.
- Library thumbnail shows the shape. The tracker shows the same outline and counts only board cells.
- Export PNG, PDF and the shopping list: no stitches outside the outline.
- Back up, delete, restore: the shape comes back.

## Manual checklist (1.2.0, crafts)

- New pattern → the craft list has Pixel art. Create one of each craft and open the editor.
- Cross stitch: pencil options show Fill and Half / quarter; line options show Backstitch; the menu has Track and Symbols.
- Crochet, Beading, Embroidery, Other: no Half / quarter and no Backstitch; Track and Symbols are there.
- Pixel art: no Half / quarter, no Backstitch, no Track, no Symbols in the editor menu. In the library the pattern shows no progress bar and its menu has no Track. Details show only craft, size and dates.
- Import an image as Pixel art: it opens in the editor with the same limited functions.
- The color strip at the top is slim; colors are still easy to tap and the arrow hides it.

## Manual checklist (1.1.0, editor layout)

- Top bar shows back, undo, redo and a three-dot menu. Undo and redo are greyed out when unavailable and work.
- Menu: Track, Export, Resize, Replace color (greyed with fewer than 2 colors), Mirror (cycles; label changes), Symbols / Numbers / Grid (tick shows when on), Fit. Row and column numbers are on by default.
- Color strip: circles for every color; tap selects (ring), long press edits or removes. Scrolls sideways with many colors. The arrow hides and shows it.
- Bottom bar has icons only, in this order: pencil, eraser, picker, color, line, area. The active one is highlighted. Buttons with a small corner triangle have options.
- Pencil: options show 1×1, 2×2, 3×3, Fill and Half / quarter. Brush sizes paint squares (3×3 at a corner only paints inside the grid). Fill fills an area. Half / quarter shows its kinds above.
- Eraser: 1×1, 2×2, 3×3 erase squares, including half stitches in those cells. One stroke undoes in one step.
- Picker: tap a stitch to take its color; the tool goes back to what you used before.
- Line group: Line, Rectangle, Circle, Ellipse (Filled switch appears for the three shapes), Backstitch (hint appears).
- Area: the selection actions work as before (select, copy, cut, paste, flip, rotate, move).
- Color button: shows the current color. Tabs: Picker (drag in the square, slide the hue, type a hex code; the RGB numbers follow; Add adds it), Palette (search and pick a DMC thread), Recent (tap a color of the pattern to select it).
- TalkBack: every icon button announces a name and the active tool is announced as selected.

## Manual checklist (1.0.0, privacy and quality)

- Library → ⋮ → Privacy policy opens a scrollable page with headings; back returns to the library.
- Settings → Apps → StitchGrid → Permissions shows no permissions.
- With airplane mode on, every feature works the same (nothing needs the network).
- TalkBack on: the library, editor toolbar, palette (colors are announced and selected state is read), tracker controls, export and backup screens can all be used. Buttons announce a name, not just "button".
- Font size at the largest setting and display size at the largest: no text is cut off in the library, dialogs, editor toolbar or tracker controls; dialogs scroll.
- Light and dark theme (system setting): every screen is readable; the grid, symbols and highlights stand out in both.
- Rotate on every screen: no state is lost (search text, selected tool, tracker position).
- Set the device language to another language: the app still opens (it falls back to English text); dates follow the device language.

## Manual checklist (0.9.0, timer and stats)

Install 0.8.0 first with a partly ticked pattern, then update to 0.9.0.

- After updating, patterns are intact. Details show "Time stitched: Under 1 min" and a note about speed.
- Open the tracker: "Time: …" shows under the progress. Tap some stitches for a few minutes; the time grows (updates every 15 seconds).
- Stop touching for 3 minutes: the line changes to "paused". Tap a stitch: it counts again.
- Press Home or lock the phone, wait, come back: the away time is not counted.
- Leave the tracker and open Details: the time matches. After 5+ minutes with ticked stitches, speed and estimated time left appear.
- Duplicate the pattern: the copy starts at zero. Back up, delete, restore: the time comes back.

## Manual checklist (0.8.0, library)

Install 0.7.0 first, create a few patterns, then update to 0.8.0 to test the upgrade.

- After updating, all patterns are still there, with progress, and have no folder.
- Each pattern shows a thumbnail matching its colors; after editing a pattern and going back, the thumbnail updates. An empty pattern shows a plain grey picture.
- Search: type part of a name (any case); only matches stay. Two words must both match. The clear button empties the box. No match shows a message.
- Menu → Move to folder…: choose "New folder name", type a name, Save. The pattern shows "Folder: …" and chips appear (All, No folder, the folder).
- Chips filter the list and combine with search. Move the last pattern out of a folder: its chip disappears and the list shows everything.
- Duplicate a pattern in a folder: the copy is in the same folder.
- Back up all, delete everything, restore: folders come back.
- Rotate the phone: search text and the selected chip are kept.

## Manual checklist (0.7.0, export and backup)

Use a pattern with several colors, a half stitch and a backstitch, and some ticked progress.

### Export
- Library → pattern menu → Export… opens the Export screen; the editor's More → Export… does too.
- Save PNG with symbols and grid on, then off: the file opens in a gallery and matches the options.
- Save PDF: opens in a PDF viewer; first pages list the colors with symbols, then numbered chart pages that cover the whole pattern.
- Save shopping list: a text file with one line per color and the counts. An empty pattern shows the "no stitches" note.
- Cancelling the file picker shows no error.

### Backup and restore
- Library → More → Backup and restore → Back up all patterns: file saved, "Last backup" shows the time.
- Delete a pattern, restore the file: the patterns come back with colors, stitches, backstitches and progress. Restoring again adds copies.
- Choose a non-backup file (for example a photo): "not a StitchGrid backup". Edit the backup in a text editor to damage it: "damaged".
- Set the reminder to weekly, then (with a backup older than a week) return to the library: the banner shows; "Later" hides it; "Back up" opens the screen. Never hides it.

## Manual checklist (1.5.0, New pattern and pixel-art import)

- Library: a round "+" button. Tap it: a menu with "Image" and "Pattern" appears at the button. Pattern opens New pattern, Image opens the pixel art / normal image choice.
- New pattern dialog: Craft, Size (and for Perler beads Board shape) are drop-down lists. The size list has Standard, 8 × 8 … 250 × 250 and Custom size.
- Custom size shows width and height fields; 0 or 251 keeps "Create" disabled. With Circle only a diameter field shows, with Hexagon a width field and the derived height.
- Create with a preset: the editor opens with that size. Back goes to the library.
- Library → "+" → Image asks "Import pixel art" or "Import normal image". Cancel closes the dialog.
- Pixel art, picture of scaled-up pixels: "Detected grid: W × H" matches the cell count, craft is Pixel art, preview matches. Also try a chart with grid lines, a bead picture and a stitched-fabric picture, cropped to the grid.
- Pixel art with a photo shows "No grid found". Turning off "Detect grid automatically" shows the size slider.
- Changing the crop re-detects the grid. Changing other options does not change the grid.
- Normal image behaves as in 0.6.0 below.

## Manual checklist (0.6.0, image import)

Test on a real device with a few pictures: a photo, a logo with a plain background, and a PNG with transparency.

### Opening
- Library → New pattern → Import image → either choice opens the system picker without asking for any permission. Pick a picture.
- Cancelling the picker shows the "Choose picture" button. A file that is not a picture shows an error and a way to choose another.
- A photo taken in portrait shows upright (rotation applied).

### Crop and preview
- Drag on the picture: the chosen part stays bright, the rest dims, and the preview updates. A tiny drag is ignored. Use whole picture resets it.
- The preview shows size and color count. It matches what the editor shows after creating.

### Options
- Automatic size: long side up to 64. Turning it off shows a slider (8 to 250); the preview follows.
- Automatic colors: up to 16. The slider goes 2 to 54; fewer colors give fewer palette entries.
- Match DMC threads on: palette colors have DMC codes (check in the editor's color dialog). Off: plain colors.
- Dithering on: smooth areas become a mix of two colors instead of flat bands.
- Remove background on a logo with a plain background: the background is empty; raise the tolerance if some remains. If everything is removed, a message explains and Create is disabled.
- A PNG with transparency: transparent areas are empty even with Remove background off.

### Creating
- Create pattern needs a name. The pattern opens in the editor; the library lists it with the right size and stitch count.
- Rotate the phone on the import screen: the picture and settings stay.
- Back from the import screen returns to the library without creating anything.

## Manual checklist (0.5.0, half stitches and backstitch)

Test on a real device with at least two colors.

### Half / quarter
- Choose Half / quarter: a row of six options appears (two halves, four quarters). Tap a cell: a diagonal line in the selected color appears; quarters reach from the chosen corner to the cell center.
- Drag across several cells: each gets a stitch. Two stitches of different kinds in one cell can coexist; the same kind is replaced by the new color.
- Mirror on: a ╱ on the left becomes a ╲ on the right. Quarters mirror to the matching corner.
- Eraser over a cell removes both the full stitch and its half/quarter stitches. Undo restores them.
- Put a half stitch in an empty cell, open the tracker: the cell is tickable and counts in the progress total.

### Backstitch
- Choose Backstitch (a hint is shown). Drag from one grid corner to another: a line follows the finger and stays when you lift. A second finger cancels the line.
- Tap right next to a line (within about half a cell): it is removed. Tap far from any line: nothing happens.
- Mirror on: the line is mirrored across the axis.
- Undo and redo work for drawing and removing. Replace color recolors lines.
- Close and reopen the app: half/quarter stitches and lines are still there, in the editor and in the tracker.

## Manual checklist (0.4.0, advanced editing)

Test on a real device with a pattern that has at least two colors.

### Select tool
- Choose Select and drag on the grid: a highlighted rectangle and its size appear. Two fingers still pan and zoom (a second finger clears the half-made selection).
- Copy, then Paste: the copy lands at the selection's top-left corner and becomes the selection. Paste stays disabled until something is copied.
- Cut and Delete remove the stitches. Undo brings them back, one step each.
- Flip ↔ and Flip ↕ mirror the stitches inside the selection. Rotate turns it a quarter turn; a long strip that cannot fit shows a message.
- Move ←↑↓→ moves the stitches by one cell with the selection and stops at the edge.
- Switching to another tool hides the selection.

### Resize
- More → Resize grid shows the current size. Invalid sizes (0, over 250) disable Resize.
- Grow to the right with Left kept: stitches stay put. Keep Right or Center: they shift. Same for Top, Center, Bottom.
- Shrink: a warning is shown; stitches outside are gone; undo history is empty afterwards.
- Tick some stitches in the tracker, resize, reopen the tracker: progress sits on the same stitches.
- Close and reopen the app: the new size and design are kept.

### Replace color
- More → Replace color (needs two colors) shows two rows of colors. Replace is disabled when both are the same.
- After replacing, the first color has no stitches and can be removed from the palette. Undo restores them.
- Replacing a color that has no stitches shows "Nothing to replace".

### Numbers
- Numbers switch shows or hides row and column numbers in the editor. At low zoom the numbers show every 5th, 10th or more; zoomed in, every cell.
- The tracker shows numbers; with Rows from bottom the row numbers count up from the bottom.

## Manual checklist (0.3.0, tracker)

Test on a real device. Use a pattern with a few colors and at least 10 rows.

### Opening
- Library menu → Track opens the tracker. In the editor, Track opens it too; Edit returns to the editor.
- A new empty pattern shows "No stitches yet".

### Ticking
- Tap a stitch: it dims (or shows a check mark with Dim done off). Tap again: it is unmarked.
- Tapping an empty cell does nothing. Dragging one finger pans without ticking. Pinch zooms.
- Undo reverts the last tick; the progress bar and percentage follow.

### Rows
- Previous and Next move the highlighted row and scroll to it. The label shows "Row n of N" with an arrow.
- Mark row done ticks the rest of the row and moves on; Undo reverts both. On a finished row a message says nothing is left.
- Direction cycles the arrow side; Alternating flips it each row. Rows from bottom renumbers rows.
- Highlight cycles off, row, column, row and column.

### Lock, screen and saving
- Lock on: taps do nothing and a hint shows; panning, zooming and buttons still work.
- Keep screen on stops the screen from sleeping; leaving the tracker restores normal sleep.
- Close the app and reopen the tracker: progress, row and settings are kept. The library shows the new progress.
- Delete a pattern, create another: it starts with no saved position.
- Light and dark mode both look right; TalkBack reads the grid description.

## Manual checklist (0.2.0, editor)

Test on a real device, in light and dark mode. Create a new pattern for these checks.

### Opening and colors
- [ ] Tapping a pattern opens the editor with the whole grid centered.
- [ ] With no colors, the palette shows "Add a color to start drawing", and touching the grid does nothing and shows no message.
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

## Manual checklist (1.6.0, selection bar)

- Area tool: the options bar looks like the other tools' bar, with icons and short labels: All, Copy, Cut, Paste, Delete, Flip H, Flip V, Rotate, Move, None. A small line above it says how many cells are selected, or how to select.
- Without a selection only All and Paste (after a copy) are active; the others are greyed out.
- Move opens an arrow pad above the button. Each arrow moves the selection one cell. Tapping outside closes the pad.
- Drawing with no color selected does nothing and shows no message.

## Manual checklist (1.7.0, picking a picture)

- "+" → Image → either choice opens a system picture chooser without any permission prompt. Choose a JPEG and a PNG: both open.
- Cancel the chooser: the screen offers "Choose picture" again.
- Test on an older phone (Android 8–12) and a newer one (13+) if possible.

## Manual checklist (1.8.0, tracker)

- Library: tapping a Cross stitch, Crochet, Beading, Perler, Embroidery or Other pattern opens the tracker. A Pixel art pattern opens the editor.
- Tracker top bar: back, undo, redo, pencil, three dots. Pencil opens the editor for this pattern.
- Tick some cells, Undo, Redo: ticks and the progress percentage follow. A new tick after an undo disables Redo. Mark row done, Undo, Redo restores the row.
- Three-dot menu: Highlight, Direction, Dim done, Rows from bottom, Symbols, Keep screen on (checkboxes follow the state), Fit.
- Below the grid: previous/next row, "Mark row done", Lock.

## Manual checklist (1.9.0, library grid)

- The library shows two columns of cards. Each card: large picture, name, "size · craft", progress bar and percentage (trackable crafts), "Time: ..." once time was tracked, and the folder when set.
- Tap a card: opens the tracker (editor for Pixel art). The three dots on the picture open the same menu as before.
- Long names are cut with "…". Cards in one row may differ slightly in height; none is cut off.
- Search, folder filter and the "+" button still work; the last row is not hidden behind "+".
- Check portrait and landscape, and a large font size.

## Manual checklist (1.10.0, library home)

- Update from 1.9.x: all patterns are still there, none is a favorite.
- Pattern menu → Add to favorites: a star appears (card and list), the pattern moves to the top, and a "Favorites" chip appears. The chip shows only favorites. Removing the last favorite hides the chip.
- Sort chip: Recent, Name, Progress, Newest reorder the list; favorites stay first. Close and reopen the app: the choice is kept.
- List/grid button: switches the layout; the choice is kept after reopening.
- Long-press a pattern: selection mode (round marks, count in the top bar, "+" hidden, menus hidden). Tap to select or unselect; deselecting the last one leaves selection mode.
- Selection bar: star toggles favorite for all selected; trash asks "Delete N patterns?"; menu → Select all and Move to folder.
- Rotate the phone while selecting: the selection stays.
- Backup and restore: favorites come back.

## Manual checklist (1.11.0, preview)

- Pattern menu → Preview opens a full-screen view. Cross stitch opens as Stitched, Perler and Beading as Beads, Pixel art and Other as Flat.
- The chips Flat, Stitched and Beads change the look. Fit and double-tap return to the whole pattern. Pinch zooms, one finger pans.
- A circular or hexagonal Perler pattern shows only its board shape.
- Backstitches show as lines in Flat and Stitched.
- A pattern with no stitches shows an empty fabric or board without errors. A deleted pattern shows "This pattern no longer exists."
- The preview does not change the pattern (no save, no progress change).

## Manual checklist (1.12.0, share and print)

- Library → pattern menu → Export: a "Share or print" section has Share picture, Share PDF chart and Print chart.
- Share picture: the share sheet opens; send it to another app (messages, mail, Drive) and open it there: it is the chart picture.
- Share PDF chart: the receiving app opens a PDF with the title, color legend and chart pages.
- Print chart: the system print dialog shows the chart pages; choose "Save as PDF" or a printer.
- Buttons are disabled while a file is being made. With no app able to receive, "No app is available to do that" shows.
- Save as PNG / PDF (file dialog) still work as before.

## 1.13.0 Symmetry and shapes

- [ ] Circle: press on the centre and drag out; a round shape follows the finger and is drawn on release. Outline and Filled both work. One undo removes it.
- [ ] Ellipse: drag from corner to corner; the shape fits the box. Near the edge or on a circle/hexagon board nothing is painted outside.
- [ ] Menu > Mirror cycles Off, Left–right, Top–bottom, Both, Diagonal, Rotate ×4. Diagonal shows a line from the top-left corner; Rotate shows the centre cross.
- [ ] Diagonal on a square grid: a pixel at (1, 3) also appears at (3, 1). A backstitch line is copied across the diagonal too.
- [ ] Rotate ×4 on a square grid: one stroke appears four times, turned a quarter each.
- [ ] Menu > Repeat cycles Off, 2 × 2, 3 × 3, 4 × 4. With 2 × 2 on a 10×10 grid, one pencil dot appears in each quarter at the same spot. Undo removes all copies at once.
- [ ] Repeat and symmetry can be on together.

## 1.13.2 Import and new pattern

- [ ] Library > + > Pattern > Create: the new empty pattern opens in the editor (back returns to the library, where it is listed).
- [ ] Library > + > Image: pick a PNG, a JPEG and a large photo; each opens with a preview instead of "That picture could not be opened".

## 1.14.0 Import layout and tools off

- [ ] Import (either type): the picture fills the top; drag a corner and the frame resizes, drag inside and it moves. "Whole picture" resets it. The preview and grid size update after each change.
- [ ] Tabs Preview, Size, Colors, Clean-up, Details each show their options; Create pattern stays visible. Name and craft type are under Details.
- [ ] Editor: tap the highlighted tool button; it un-highlights, the options row disappears, and dragging with one finger moves the grid without drawing. Tap a tool or the color button to draw again.

## 1.14.1 Zoom on large patterns

- [ ] Import a photo (many colors, 100+ cells wide), open it in the tracker with symbols on, and pinch in and out repeatedly, also with many stitches ticked: no crash, symbols stay centred in their cells.
- [ ] Same in the editor with symbols on. Switching symbols off still hides them.

## 1.15.0 Library layout and source files

- [ ] The library shows three columns of square pictures with the name and a ⋮ button. The + sits centered in a bar at the bottom and is hidden while patterns are selected. The list view still works.
- [ ] ⋮ opens a bottom sheet with icons. Each entry works: Track, Favorite, Preview, Export…, Export source file, Folder…, Rename, Duplicate, Delete, Details.
- [ ] Export source file: choose a place; a .stitchgrid file is saved and "File saved" shows.
- [ ] + > Open source file: choose that file; the pattern is added with its progress. A non-StitchGrid file shows an error and nothing is added.

## 1.16.0 Tracker extras

- [ ] Open a pattern in the tracker: under the row counter it says "No note for this row" with Add note. Add a note; it shows under the counter and the button now says Edit. Move to another row: that row shows its own note.
- [ ] Save a blank note: the note is removed. A note longer than 200 characters is cut.
- [ ] Close and reopen the app: notes are still there. Back up, delete the pattern and restore: notes are restored. Resize the grid anchored at the bottom: notes stay with their rows.
- [ ] Menu > Color progress lists every color with done / total and a bar; the numbers change as you tick stitches. Close returns to the tracker.
- [ ] Upgrade test: install over an older version; existing patterns open and keep their progress.

## 1.17.0 Daily goal and streak

- [ ] Tracker header shows "Today: 0 stitches". Tick some stitches: the number rises; untick or undo: it falls (not below 0).
- [ ] Menu > Daily goal: enter 50 and save. The header shows "Today: n / 50 stitches" with a bar. Empty the field and save: the goal is off.
- [ ] Reach the goal: after the first goal day the header adds "1 day streak". Change the phone date to the next day and reach it again: the streak says 2. Skip a day: it resets.
- [ ] Ticking in a different pattern counts toward the same day. Close and reopen the app: the numbers are kept.

## 1.18.0 Reference image

- [ ] Editor menu > Reference image…: with none set you only see Choose picture. Pick a photo: it appears faded behind the grid, under your stitches, and moves and zooms with the grid.
- [ ] Strength slider changes how strong it looks. Show picture off hides it, on shows it again. Fit inside keeps the picture's shape centred; Stretch to grid fills the whole grid.
- [ ] Close and reopen the editor: the picture and settings are still there. Replace picture works. Remove deletes it.
- [ ] Draw over the picture: stitches are fully solid. The picture does not appear in the tracker, preview or exports.
- [ ] Delete the pattern: no error. A file that is not a picture shows "That picture could not be used".

## 1.19.0 Standard sizes

- [ ] Open the library, a pattern in the editor and the tracker, Import, Preview, Details, Export, Backup and Privacy: every top bar has the same height, back button position, title size and three-dot menu where it had one.
- [ ] Library selection mode (long press a pattern): the bar shows the count and the actions at the same height.
- [ ] Editor: the tool bar at the bottom is 80 dp tall with the same look as before; all tool buttons still work. The grid area is a little larger than before at the top.
- [ ] Library cards: the ⋮ button is easy to hit and the menu sheet opens.
- [ ] Status bar area is filled by the top bar on every screen, in light and dark theme.

## 1.20.0 Library header and tracker menu
- Library title reads "StitchGrid"; top bar shows a funnel and a menu (hamburger) button.
- Funnel hidden by default: tap shows search, folders and sort; tap again hides them and clears filters.
- Menu button opens Backup and Privacy.
- Import an image from the home: after Create the tracker opens; back returns to the library.
- Tracker ⋮ menu: Preview, Export and Details open the matching screens and return to the tracker.

## 1.20.1 Import and library fixes
- Import a pixel-art image: Create opens the tracker.
- Library shows no bar behind the +; the last row can scroll clear of it.

## 1.20.2 Open in tracker
- Tap a pixel-art or imported-image pattern in the library: the tracker opens. The pencil opens the editor.

## 1.21.0 Craft cell styles
- Make a pattern of each craft, draw a few cells: cross stitch shows X marks, Perler round beads with a hole, beading tall seed beads, crochet rounded blocks, embroidery slanted strokes, pixel art squares.
- Open each in the tracker: same style, check marks and dimming still readable.
- Zoom far out: cells fall back to plain squares and stay fast.

## 1.22.0 Library menus
- Tap +: the three choices appear centered right above the button; each one works; tap outside closes it.
- Tap the menu button: a panel slides from the right; tap the dimmed left strip or Back to close.
- Panel: My folders shows the folder chips, Backup and Privacy open their screens, version matches the app.
- Sort and grid/list are always visible above the patterns; the funnel toggles only search and folders.

## 1.23.0 Crop canvas and floating options
- Pick a tool with options (pencil, shapes): the option pill floats over the canvas; the canvas does not move or resize.
- Editor menu: Crop canvas… opens a full-screen frame. Drag an edge outwards to add cells, inwards to remove; the size line updates.
- − and + buttons change each side by one cell; Reset clears; Apply keeps content in place (check partials, backstitches, tracker progress).
- Removing cells shows the warning; undo history starts again after Apply.
- Editor and tracker ⋮ menu opens under the button at the right edge.

## 1.24.0 Editor and tracker layout
- Open a pattern in the editor: no tool is highlighted; touching the grid only pans.
- Track icon beside the three dots opens the tracker (crafts with tracking only); the menu has no Track item.
- Color strip floats over the top of the canvas; the first circle opens the color dialog; the arrow hides the row.
- Area tool: two rows of small icons; no Cut; move arrows shift the selection one cell.
- Tracker: bottom bar icons previous/next row, mark row done, note, lock; row card floats over the canvas.

## 1.25.0 Layers
- Editor bottom bar: layers button last. The list shows the top layer first; tap a layer to select it; the selected one shows rename, up, down, delete.
- Add a layer, draw on it, hide the layer below: only the top one shows. Draw on layer 1 under a stitch of layer 2: layer 2 stays on top.
- Hide or lock the selected layer: drawing shows "This layer is locked or hidden".
- Delete a layer after the confirmation; the last layer can not be deleted; the 9th layer is refused.
- Leave and reopen the pattern: layers, names, hidden and locked flags are kept. The tracker shows the combined picture.
- Crop or resize the canvas with several layers: every layer moves with the pattern.
- Backup and restore a pattern with layers; restore an older backup: opens with one layer.
- Delete a color used by another layer: refused (color in use).

## 1.26.0 New look
- Light and dark theme: cream or warm dark background, ink primary buttons, yellow selected states; check text is readable everywhere (dialogs, sheets, bars, tracker).
- Cards, dialogs, sheets and buttons have rounder corners; headings are bold.
- Editor tool icons, undo/redo, selection icons, layers, lock, track, funnel, menu and arrows are outline icons and still tint correctly when active or disabled.

## 1.27.0 Settings
- Right menu > Settings opens a screen with Editor, Tracker and App groups; back returns to the library.
- Turn grid, numbers and color strip off, set the tool to Pencil: open a pattern in the editor and check each.
- Change keep awake, dim, direction and goal here; open the tracker and check they match, then change one in the tracker menu and check Settings.
- Theme: Light and Dark switch at once; System follows the phone.
- Default craft: + > Pattern opens with that craft and its standard size.
- Backup reminder choice is also shown on the Backup screen.

## 1.27.2 Tracker arrows
- Highlight set to Column or Both: left and right arrows move the column highlight; up and down move the row highlight; the canvas does not move or zoom.
- Mark row done still moves on and centers the next row; the row note is in the tracker menu.

## 1.28.0 Tracker marking
- Tap the grid: only the row and column highlight move; nothing is marked.
- Arrows move the highlight; the canvas stays still.
- Check marks the highlighted cell (again unmarks it); row check and column check mark the rest of that row or column; undo reverts each.
- Menu: no direction items; Lock is a checkbox; with lock on, the check buttons show "Touch lock is on".
- Settings has no reading direction.

## 1.29.0 Remembered view and cleanup
- [ ] Zoom and scroll in the tracker, go back to the library and open the pattern again: same zoom and position. Same in the editor. Close the app fully and reopen: still restored.
- [ ] A pattern never opened before still fits (or focuses on the last position) as before. Menu > Fit still works.
- [ ] No arrow in the first cell of the highlighted row; row and column highlight still show.
- [ ] No daily goal or streak in the tracker header, tracker menu or Settings.
- [ ] Row with a note: the tracker menu says "Edit note"; without a note it says "Add note".
- [ ] Editor top bar: the Track button is an eye icon and opens the tracker.
- [ ] New pattern and Settings: Pixel is first in the craft list and the default.
- [ ] Library right menu has no "My folders"; Settings, Backup and Privacy remain.

## 1.30.0 App icon
- [ ] The launcher shows a dark pixel heart on a blush background, with one light cell, in round and square masks.
- [ ] Android 13+: with themed icons on, the icon is a single-color heart that takes the wallpaper color.
- [ ] The heart is not cut off by the mask.

## 1.30.1 Resize canvas
- [ ] Editor menu has "Resize canvas…" and no "Resize grid…".
- [ ] The dialog shows Reset, Cancel and Save pinned at the bottom, above the system buttons, on a small phone and in landscape.
- [ ] Drag edges or use − and +, then Save: the grid changes size and the pattern is kept.
- [ ] Save is disabled until something changes.

## 1.30.2 Resize canvas buttons
- [ ] Resize canvas: Cancel (left) and Save (right) are in the top bar, always visible; Reset is under the − / + controls.
- [ ] The − / + rows are not covered by the navigation buttons.

## 1.31.0 Select by fill and invert
- [ ] Select tool: the bar has 7 icons on each row (all, none, invert, copy, paste, delete, rotate / fill, flip H, flip V, four arrows).
- [ ] Tap the fill button (it lights up), then tap a colored area: exactly the touching cells of that color are tinted with an outline around the region only.
- [ ] Tap inside the selected region again: it is unselected. Tap another area: both are selected.
- [ ] Tap an empty (blank) area: the whole blank region is selected.
- [ ] Invert: selected and unselected swap. With nothing selected it selects everything; inverting a full selection clears it.
- [ ] With a region selected: Delete clears only that region; Copy then Paste puts only the region's stitches; arrows move only the region; Flip and Rotate keep the shape. Undo reverts each.
- [ ] Turn the fill button off: dragging on the grid selects a rectangle again.
- [ ] Leaving the Select tool clears the selection as before.

## 1.32.0 Layers panel
- [ ] The Layers button opens a panel from the right edge; tapping the dimmed area on the left closes it.
- [ ] Each layer row shows a small picture of only that layer's stitches (empty layer = empty box).
- [ ] Draw on the selected layer, then reopen the panel: its picture shows the new stitches; other layers are unchanged.
- [ ] Hiding a layer dims its picture; add, delete, move, rename, lock still work.
- [ ] The panel is not covered by the status or navigation bar and scrolls with 8 layers.

## 1.33.0 Replace custom color, layer drag, selection bar
- [ ] Editor menu > Replace color: the "With" row ends with a "+" tile. Tap it, pick a color: the tile shows it and is selected; Replace changes every stitch of the first color to it and the color appears in the palette.
- [ ] The "+" tile also works with the thread palette and recent tabs; with a one-color pattern Replace is still available.
- [ ] Layers: each row has eye, picture, name, rename, delete, lock. Press and hold a row, drag up or down: other rows make room; lift the finger and the order changes (and the selected layer stays selected).
- [ ] A short drag without holding scrolls the panel instead.
- [ ] Select bar rows: all, none, fill, invert, copy, paste, delete / rotate, flip H, flip V, left, right, up, down.

## 1.34.0 Row label, stitch options, layer pictures
- [ ] Tracker: the card at the top reads "Row N of M" with no arrow.
- [ ] Editor, Half / quarter tool: all six choices (two Half, four quarter) are visible without scrolling, on two lines.
- [ ] Draw a half stitch, a quarter stitch and a back stitch, open Layers: the selected layer's picture shows them; other layers' pictures show only their own full stitches.
- [ ] The half, quarter and back stitches are still visible on the canvas and in the tracker.

## 1.35.0 Stitches per layer, stitch icons
- [ ] Half/quarter tool: a single card with six icons (two half, four quarter), selected one highlighted; long-press or screen reader gives the name. It does not cover more than one line of the canvas.
- [ ] Draw a half stitch and a back stitch on layer 1, add layer 2 and draw others there. Hide layer 2: its half and back stitches disappear from the canvas; show it: they return.
- [ ] Hide a layer, then open the tracker, Preview and Export: its half, quarter and back stitches are not shown, like its full stitches.
- [ ] Layers panel: each picture shows that layer's own half, quarter and back stitches.
- [ ] Delete a layer: its stitches go; the others keep theirs. Drag a layer to another position: its half/back stitches move with it (hide it to check).
- [ ] Eraser on layer 2 does not remove half stitches drawn on layer 1; tapping a back stitch line only removes lines of the selected layer.
- [ ] Older patterns: half and back stitches still show (they sit on the bottom layer).

## 1.36.0 Export screen and remembered view
- [ ] Zoom and move the canvas in the editor, the tracker and Preview, leave, reopen: each returns to its zoom and position. Also after closing the app and after rotating the phone (the middle of the canvas stays in the middle).
- [ ] Export: a preview of the picture shows at the top and changes when you change an option (grid, symbols, title and legend, watermark, shadow, size).
- [ ] PNG: Save asks for a file name and writes a picture matching the preview (Size L/M/S gives larger/smaller pictures). Share opens the share sheet with the PNG.
- [ ] PDF: Size and Shadow are greyed out. Save/Share/Print give a PDF with the legend page only when "Title and legend" is on, and the chosen grid, symbols and watermark.
- [ ] Grid on: "Bold line every" Off, 5 and 10 change the heavier lines; grid off hides the row.
- [ ] Add preset: name it, it appears as a chip; change options, tap the chip, options return. Same name replaces; press and hold asks to delete; empty name or 12 presets shows an error.
- [ ] Shopping list card saves a text file; Backup card saves a .stitchgrid file; Print opens the print dialog.
- [ ] The bottom bar stays visible above the navigation buttons while scrolling.

## 1.36.1 Cleanup

- [ ] Tracker: the row card shows "Row N of M"; grid numbers count from the top; the checks, arrows and saved positions still work.
- [ ] Open Settings, Export, Backup, Import, Layers and the tracker: texts read well and nothing is cut off.

## 1.37.0 Wand, Lasso and Box

- [ ] Area button: the row above the icons shows Wand, Lasso and Box; the chosen one is highlighted.
- [ ] Wand, Touching: tap a cell, the connected cells of that color are selected; tap one of them again, they are unselected; tap another color to add it.
- [ ] Wand, Whole pattern: tap a cell, every cell of that color is selected.
- [ ] Lasso: draw a loop with one finger; the cells inside and under the line are selected while you draw. A new loop replaces the old selection.
- [ ] Box works as before. Copy, paste, delete, rotate, flip, move and invert work for all three kinds of selection.
- [ ] Switching to another tool clears the selection.

## 1.37.1 Build fix

- [ ] Wand (Touching and Whole pattern) still selects and unselects as in 1.37.0.

## 1.38.0 Area tool list

- [ ] Tap the area button: a vertical list shows Wand, Wand all, Lasso, Box; the current one is colored. Choosing one closes the list and the button shows its icon.
- [ ] Tap the button again while an area tool is on: the list opens again.
- [ ] The bar above the tools shows labeled icons on two pages; swipe sideways, the dots follow. The hint or size text is readable on any canvas color.
- [ ] Wand: touching cells; Wand all: every cell of that color. Lasso and Box as before. Copy, paste, delete, rotate, flip and move work.
- [ ] Choosing the pencil or another group clears the selection.

## 1.38.1 View memory and layer spacing

- [ ] Editor: zoom in and move the canvas, press back, reopen the pattern: same zoom and position. Same after swiping the app away and opening it again.
- [ ] Same check in the tracker and in Preview.
- [ ] Editor to tracker and back: each keeps its own zoom and position.
- [ ] Layers panel: the rows have a gap between them; long-press drag still reorders.

## 1.39.0 Boxes everywhere, shapes in Export

- [ ] Create patterns of different crafts (cross stitch, Perler, beading, crochet, embroidery): the editor and the tracker show plain colored boxes for all of them.
- [ ] Preview opens flat for every craft; Stitch and Bead still work from its buttons.
- [ ] Export: the Shape row shows Box, Cross, Bead; the preview and the saved PNG and PDF change accordingly. With symbols on, symbols stay readable on Cross and Bead.
- [ ] Add a preset with Cross, change the shape, tap the preset: the shape returns.

## 1.40.0 Lasso line, icon list, tracker reset

- [ ] Area button: the list shows five icons (wand, wand all, lasso line, lasso fill, box); the current one is highlighted; each has a spoken name.
- [ ] Lasso line selects only the cells under the finger, with no gaps on fast moves. Lasso fill still fills the inside.
- [ ] Tracker menu, Reset progress…: greyed out with nothing marked; otherwise asks first; Cancel changes nothing; Reset unmarks all, the counter shows 0 and undo has nothing to undo. Not possible while the touch lock is on (message shown).
- [ ] Tracker: row and column highlights are clearly visible on light and dark patterns; the chosen cell has a frame.

## 1.41.0 Center, clear and lock

- [ ] Menu, Center content: the drawing moves to the middle, including half stitches and back stitches of that layer; undo puts it back. A centered or empty layer shows "Nothing to change".
- [ ] On a non-square shape, content that would leave the shape shows a message and nothing moves.
- [ ] Menu, Clear canvas…: asks first; Clear empties only the selected layer (other layers keep their stitches); undo brings it back.
- [ ] Menu, Lock canvas: ticked while on. Drawing, erasing, fill, selection edits and clear show "Canvas is locked"; panning, zooming, color picking and selecting still work. Untick to edit again.

## 1.42.0 Outline, assistant grid, long-press pick

- [ ] Outline subject: with a color selected, a one-cell outline appears around the drawing on the selected layer (corners too); undo removes it. With no color: "Pick a color first". Empty layer: "Nothing to change".
- [ ] Assistant grid: the menu item cycles Off, every 2, 3, 4, 5, 6, 8; the extra lines show over the pattern and follow zoom and pan.
- [ ] Long-press color pick on: hold still on a colored cell with the pencil, the color strip jumps to that color and nothing is drawn. A short tap still draws one cell; dragging still draws a line from where the finger started; two-finger pan and zoom still work.
- [ ] Long-press pick off: holding draws as before. Works the same with eraser, fill and shape tools off (no pick with the area tools or the eyedropper).

## 1.42.1 Menu groups and layers width

- [ ] Editor menu opens with three titles: Pattern, Drawing, View. Tapping a title opens its items and closes the other group; tapping it again closes it. Every item still works and closes the menu; ticks show for Long-press pick, Lock canvas, Numbers, Grid (and Symbols where the craft has them).
- [ ] With a group open on a small phone the menu scrolls to the last item.
- [ ] Layers panel leaves a strip of the canvas visible on the left; all icons fit in each row.

## 1.43.0 Knot chart

- [ ] Export, Chart row: Pixels and Knots. Pixels works as before (grid, guides, shape, symbols).
- [ ] Knots with a two-color pattern (for example a small heart on a plain background, 8 to 12 wide): the preview shows string letters with colored dots on top, brick-shaped rows of oval knots with arrows, row numbers left and right. Arrows off hides the arrows.
- [ ] Follow the first rows by hand: each knot shows the color of the left string for a right arrow (forward) and of the right string for a left arrow (backward); after each knot the two strings swap places.
- [ ] A pattern with three colors, an empty pattern and a pattern wider than 20 show their message and disable Share, Save and Print chart.
- [ ] Save PNG and PDF in Knots: the PDF is cut into pages and nothing is missing. Presets remember the Knots choice.
- [ ] Back on Pixels everything is unchanged.

## 1.44.0 Knot types and colors

- [ ] Export, Knots: a Type row with Alpha and Normal. Alpha shows only sideways arrows; Normal shows diagonal arrows and some double-shaft knots.
- [ ] A three or four color pattern (stripes, a simple flag) builds a chart in both types; the preview follows by hand (Normal: double-shaft knots do not swap the strings).
- [ ] A very detailed multi-color drawing either builds or shows the "couldn't be knotted" message without freezing the screen; switching Type may fix it.
- [ ] More than 12 colors shows the color limit message.
- [ ] Presets remember the Type; older presets open as Alpha.

## 1.45.0 Remove unused colors

- [ ] Editor, three-dot menu, Pattern: Remove unused colors. Add two colors you never draw with, run it: they disappear, the drawn colors keep their stitches and symbols.
- [ ] Run it again: "Nothing to change" message.
- [ ] With several layers, a color used only on another layer stays. Undo still works for drawing after the removal; the canvas lock blocks it.

## 1.46.0 Bracelet craft

- [ ] New pattern: Bracelet is in the craft list; the canvas starts 8 x 30.
- [ ] Draw a small shape with two or three colors, open Export: the Knots chart is already selected. The unused last cell of every second row does not change the chart.
- [ ] Other crafts still open Export on Pixels. Existing patterns are unchanged.

## 1.47.0 Bracelet board

- [ ] New pattern, craft Bracelet: no shape picker; width and height can be typed under Custom size.
- [ ] In the editor the last cell of rows 2, 4, 6 ... is greyed out; pencil, fill, line, rectangle and eraser do nothing there; selection and mirror skip it.
- [ ] Export (Knots) is unchanged. Perler still offers Square, Circle and Hexagon only.
- [ ] Bracelet patterns made in 1.46.0 are still square boards (all cells usable) and still work.

## 1.48.0 Bracelet tracker steps

- [ ] Track a Bracelet pattern with up to a few colors: the row card under the canvas shows the current row's knots, for example "AB ↘   CD ↙", and changes with the row arrows.
- [ ] Row 1 starts with the strings in order A, B, C ... The first knot of row 2 uses the strings left after row 1's swaps.
- [ ] A drawing that can't be knotted, other crafts, and empty patterns show no steps line.

## 1.49.0 Bracelet chart import

- [ ] Library, Import image: a third choice, Import bracelet chart. Pick a chart picture (oval knots with dark outlines, such as the chart you sent) and crop to the chart without the title.
- [ ] The preview shows the knots as a small pattern; the Details tab has the name; Size, Colors and Clean-up tabs are not shown.
- [ ] Create: a Bracelet pattern opens with the greyed last cell in every second row, and its Export (Knots) looks like the picture.
- [ ] A picture without knots shows "No knots found" and Create stays disabled.
- [ ] Charts with dark knots (navy, black) are read too. Knots hidden by a watermark or text stay empty cells.

## 1.50.0 Knot strings

- [ ] Export, Knots: a Strings row with a colored square per string (A, B, C ...) shows the start colors.
- [ ] Tap a string: its square gets a thick outline and takes the next color; the preview redraws with that string starting in that color and the knot colors unchanged. Tap through all colors: it becomes free again.
- [ ] Fix a string to a color that makes the drawing impossible: the "couldn't be knotted" message shows; free the string and the chart returns.
- [ ] Free all strings resets. Share, Save and Print use the fixed strings. Switching Alpha/Normal keeps them.

## 1.50.1 Free pan and zoom

- [ ] Editor, tracker and preview: drag the grid in every direction, also with a small grid; it no longer snaps to the corners and can go far past the edges, always leaving a strip in view.
- [ ] Pinch zooms out to a quarter of the fitted size and in to larger cells. Fit still centers the grid.

## 1.50.2 Chart import, dark knots

- [ ] Import the blue and white 3-column chart (dark navy, light blue, white knots): 12 rows, 3 columns, 3 colors; a knot or two under the watermark may be empty.

## 1.51.0 Chart import from photos

- [ ] Import bracelet chart from a screenshot of a chart in a photo or collage (chart small, other things around): crop loosely; the chart is found. Rows, columns and colors match the picture.
- [ ] A blue/white/orange 6-column, 24-row chart reads with 3 colors; check a few knots by eye.
- [ ] A hand drawing or a picture with no chart shows "No knots found".

## 1.51.1 Bracelet size in sets

- [ ] New pattern, Bracelet: the size list offers Standard (2 sets, 30 rows) and Custom only; Custom has Sets and Rows fields and a line "N sets = 2N strings".
- [ ] Create with the default: the canvas is 2 wide, and the Knots export shows 4 strings (A B B A style) with 2 arrows in the first row.
- [ ] Switching craft back to another one still offers the usual size list.

## 1.52.0 Knot chart look

- [ ] Export, Knots: strings are thick outlined bands; the two outer strings swing out in the rows with one knot fewer; letter tags sit at both ends of every string and the bottom letters follow the strings through the knots.
- [ ] A strip of colored squares above the chart shows the pattern lying along the bracelet. It matches the knot colors.
- [ ] Fixing a string (Strings row) recolors its band and its top tag position as before; PNG, PDF and print match the preview.

## 1.53.0 Bracelet editor as knots

- [ ] Open a Bracelet pattern: round knots, odd rows moved half a knot over, short rows have one knot fewer; faint lines join the knots.
- [ ] Pencil, line, fill and eraser change the knot you touch (also on the shifted rows); pinch zoom and Fit show the whole bracelet.
- [ ] Other crafts still draw squares. Selection boxes and mirror lines on a bracelet are drawn on the square grid and may sit up to half a knot off.
- [ ] Older bracelet patterns (1.46.0 square boards) also open as knots.

## 1.54.0 Bracelet chart in the editor

- [ ] Open a bracelet with two or three colors: after a moment the knots get arrows, strings appear as bands, tags with letters sit above and below, and a strip of squares above shows the pattern lying along the bracelet.
- [ ] Draw a knot: the bands and arrows update about 0.2 seconds later; the strip follows at once.
- [ ] Touch a tag at the top: that string gets a thick outline and the next color of the chart; the chart adjusts; touching through all colors frees it. Drawing on the knots below still works.
- [ ] A drawing that can not be knotted shows thin lines instead of bands and no arrows; drawing it simpler brings the bands back.
- [ ] Zoom and Fit show the strip and both tag rows; a large bracelet (20 sets, 150 rows) stays usable.

## 1.54.1 Zoom with a tool active

- [ ] Pencil on, Long-press color pick on: put two fingers down at once or one after the other: pinch zoom and two-finger pan work right away and nothing is drawn.
- [ ] One finger: a short drag still draws; holding still for half a second still picks the color under the finger; a tap draws one cell.
- [ ] With Long-press color pick off, zoom still works as before.

## 1.55.0 Finished look beside the chart

- [ ] Open a bracelet with two or three colors: right of the knot chart a strip of diamonds shows the bracelet with the first row at the top, zigzags like a real bracelet.
- [ ] Every second row has a triangle at the left and right edge; its color is the outer string of that row. Change a knot: the strip follows after a moment.
- [ ] Nothing sits above the chart any more except the string tags; Fit shows the chart and the strip together; touching the strip draws nothing.

## 1.55.1 String colors: undo and failed pins

- [ ] Bracelet with three colors: tap a string tag several times to set colors; Undo steps back through each change, Redo forward again.
- [ ] Draw after setting a string color: Undo first undoes the drawing, then the string color.
- [ ] Set string colors until one cannot be knotted: the chart does not disappear; a message appears and the last working string colors come back.

## 1.55.2 String colors stay put

- [ ] Bracelet with two colors: tap tag D; only D changes color, A, B and C stay as they were. Tap B, then D again: the others stay.
- [ ] Undo and Redo step through these changes.
- [ ] Draw a knot after fixing strings: if the chart cannot be made with the fixed strings, a message appears and the strings are chosen again; otherwise they stay.

## 1.56.0 Edit the diamonds, bracelet thumbnails

- [ ] Bracelet in the editor: with the pencil, tap and drag on the diamonds beside the chart: the same knots change in the chart, and the diamonds follow. Fill, line and eyedropper also work there.
- [ ] Taps on the edge triangles or between diamonds draw nothing.
- [ ] The library list and grid show a bracelet as diamonds running down, with triangles at the edges in every second row.

## 1.56.1

- [ ] Unit tests pass on CI (only a test expectation changed; nothing new to check by hand).

## 1.57.0 Bracelet tracker

- [ ] Track a bracelet with two or three colors: the chart with bands and arrows is on the left, the diamonds on the right; Fit shows both.
- [ ] The current row is highlighted on the diamonds only; the board has no highlight. The ticked knot has a thicker outline on the diamonds.
- [ ] Tap a knot on the board and a diamond: the highlight moves to that knot. Row/column arrows move it too and the view scrolls to the row.
- [ ] Check a knot, a row: they are marked done on both the chart and the diamonds. Toggle "dim done" in the menu: dimmed or check marks on both.
- [ ] Undo and reset still work; progress percent counts the knots.
- [ ] A bracelet that cannot be knotted shows the plain board with the row highlighted around the knots.

## 1.57.1 New colors and transparent blanks

- [ ] Bracelet with two colors: tap a string tag, then add a third color and draw with it: no error message; the chart is made again and the new color appears in the chart and the diamonds.
- [ ] Blank knots show no fill in the diamonds (only the outline); the edge triangles of blank strings are empty too. Same in the tracker.
- [ ] The library thumbnail of a bracelet has transparent blanks.
- [ ] Setting a string to a color that cannot be knotted still shows the message and goes back.

## 1.57.2 Any palette color on a string

- [ ] Bracelet drawn in two colors, a third color in the palette: tap a string tag repeatedly: it cycles through every palette color, including the unused one; the chart stays and that string shows the color at the top.
- [ ] Export screen, Knots: tapping a string letter also cycles through all palette colors.

## 1.58.0 Strings change the picture

- [ ] Bracelet with two or three colors: tap tag D repeatedly: D cycles through every palette color, every time; the knots that take their color from D change to it in the chart and the diamonds. No message appears.
- [ ] A, B and C keep their colors when D changes.
- [ ] Undo reverts the change of the knots; Redo applies it again.
- [ ] Drawing a knot afterwards still works.

## 1.58.1 String gets the selected color

- [ ] Select a palette color, tap a string tag: that string gets exactly that color and the knots it feeds change. Select another color and tap again: it follows.
- [ ] Tapping a string that already has the selected color changes nothing. Undo/Redo still work.

## 1.59.0 Edit the triangles, simpler bracelet toolbar

- [ ] Bracelet: select a palette color and tap an edge triangle of the diamonds: that outer string gets the color, the triangle and the knots it feeds change; Undo reverts it.
- [ ] The bottom bar of a bracelet shows only pencil, eraser and picker; other crafts still show line, area and layers.

## 1.59.1 One triangle at a time

- [ ] Select a color, tap one edge triangle: only that triangle changes; the string, knots and other triangles stay. Undo reverts it.
- [ ] With the eraser, tap a changed triangle: it shows its string's color again.
- [ ] Leave and reopen the bracelet: the triangle colors are still there; the tracker and the library thumbnail show them.
- [ ] Tapping a string tag still changes the whole string and its knots.

## 1.59.2 Bracelet pencil and eraser

- [ ] Bracelet: choosing the pencil or the eraser shows no options row above the toolbar; drawing changes one knot at a time, even if a larger brush was chosen in another pattern.
- [ ] Other crafts still show brush sizes, fill and partial options.

## 1.60.0 Arrows

- [ ] Bracelet editor: four arrows (Forward, Backward, Fwd-back, Back-fwd) above the toolbar. Choose one, touch a knot: the arrow on the knot changes and the colors of that knot and the ones below it follow; Undo reverts.
- [ ] Choose the same arrow again: back to the pencil. Choosing a color, the pencil or the eraser also leaves the arrow mode.
- [ ] Reopen the bracelet: the arrows you set are still there; the tracker and the export use them.
- [ ] A change that leaves no knot chart shows the plain board; undo brings it back.

## 1.60.1 Arrow drawing

- [ ] The arrow row of a bracelet shows four arrows without words: single down-right, single down-left, and two bent arrows that mirror each other.
- [ ] The knots in the editor chart, the tracker and the exported knot chart use the same arrows; Alpha charts still point sideways.

## 1.60.2 Unused colors on a bracelet

- [ ] Bracelet with several palette colors of which only some are on the knots, edge triangles or strings: menu, Remove unused colors: only the unused ones go; this also works after setting arrows.
- [ ] Back up and restore a bracelet with arrows set: it restores and keeps its arrows.

## 1.60.3 Old knot types

- [ ] A bracelet whose arrows were set in an older version: menu, Remove unused colors: the first color goes too when only the arrows used it.
- [ ] A red edge triangle you did not mean to keep: choose the eraser and tap the triangle: it shows its string's color again; the red is then unused and can be removed.

## 1.60.4 New bracelet

- [ ] Create a new bracelet: the chart with strings and arrows and the diamonds beside it show at once, all blank. Tap a string tag with a color selected: the knots it feeds get that color. The arrow row works too.

## 1.60.5 Blank strings

- [ ] New bracelet without colors: the strings are dark like the blank knots, not white. After a string is given a color it shows that color.

## 1.61.0 Arrow button

- [ ] Bracelet: the bottom bar is pencil, eraser, arrow button, picker. Tap the arrow button: the four arrows pop up; tap one: they close and the button shows it, lit. Tap a knot: it is tied that way.
- [ ] Tap the pencil, eraser or picker: arrow mode ends and the button is plain again. Tap the arrow button with no arrow chosen: the four arrows open; tap it again: they close.
- [ ] A new bracelet without colors shows no arrows on the knots; they appear as soon as something is drawn.

## 1.61.1 Arrow button like a tool

- [ ] Bracelet toolbar: pencil and eraser have no corner mark. Tap the arrow button: it lights up (pencil goes plain), the four arrows open as a small menu; choose one: the button shows it. Tap a knot: it is tied that way.
- [ ] Tap the lit arrow button: arrow mode ends. Tap it again: it starts with the last arrow you chose.
- [ ] Choosing the pencil, eraser or picker ends arrow mode.
- [ ] No frame around the string chart.

## 1.61.2 Arrow bar and unused colors

- [ ] Bracelet: the arrow button has a corner mark. Tap it: it lights up and a horizontal bar with the four arrows appears above the toolbar; the chosen arrow is highlighted.
- [ ] Choose another arrow in the bar: the button shows it; tap a knot: it is tied that way. Tap the lit button: the bar goes away.
- [ ] Open a bracelet whose palette has colors that are not used: they are gone from the palette.

## 1.61.3 Bracelet menu

- [ ] Bracelet: open the three-dot menu: only Export, Resize canvas, Remove unused colors and Clear canvas, no group titles, no Drawing/View, no Center content.
- [ ] Other patterns: the menu still has the three groups.

## 1.61.4 Bracelet resize preview

- [ ] Bracelet, menu, Resize canvas: the preview shows diamonds like the finished strip, with colors; blank knots are faint.
- [ ] Drag the frame edges and use the +/- buttons: the frame follows, and rows are added or removed as before. The size text matches.
- [ ] Other patterns: the resize preview still shows squares.

## 1.61.5 Bracelet tracking highlight

- [ ] Track a bracelet: the current row is highlighted on the string chart and on the diamonds; the ticked knot has a stronger outline on both.
- [ ] The bottom bar has the four arrows and the single check only; no row or column check.
- [ ] Other patterns keep all check buttons.

## 1.61.6 Bracelet tracker menu

- [ ] Track a bracelet, open the menu: no Symbols and no Preview; the other items work.
- [ ] Other patterns still show both.

## 1.62.0 Bracelet chart import

- [ ] Import a picture as a bracelet chart: the Preview tab shows diamonds with the chart colors.
- [ ] Details tab: only the Bracelet craft is listed. Create pattern still works.
- [ ] Import as a normal picture: preview is squares and all crafts are listed.

## 1.62.1 Arrows only when chosen

- [ ] Import a bracelet chart from a picture, open it in the editor and the tracker: no arrows on the knots.
- [ ] Choose an arrow with the arrow tool and tap a knot: that knot shows its arrow in the editor and the tracker; others stay plain.
- [ ] Row hints in the tracker (e.g. AB / CD) are unchanged.

## 1.62.2 Only the four arrows

- [ ] Import a bracelet chart: every knot shows one of the four bent arrows, no sideways arrows, in the editor and the tracker.
- [ ] An empty bracelet still shows no arrows. Hand-set arrows still work.
- [ ] Export a bracelet chart: arrows are the bent ones.

## 1.63.0 Sort by craft

- [ ] Library, sort menu: a Craft option is listed. Choose it: patterns are grouped by craft, newest change first inside a group; favorites stay on top.
- [ ] Close and reopen the app: the Craft sort is remembered.

## 1.64.0 Bracelet export

- [ ] Export a bracelet: no Chart row, no Type row, no presets, no shopping list, no string letters below the arrows switch. Format, Size, arrows, title, watermark, shadow and Share/Save/Print still work.
- [ ] The picture has the string chart with the four bent arrows and the diamond pattern beside it; the preview, PNG and PDF match.
- [ ] Export a normal pattern: all options and the shopping list are still there.

## 1.64.1 Same chart in export

- [ ] Export a bracelet: the knots, arrows, string letters and diamonds match the editor and the tracker, in the preview, the PNG and the PDF.

## 1.65.0 Diamond strip like the online charts

- [ ] Export a bracelet: beside the chart is a narrow tall strip of diamonds with straight top and bottom, the pattern repeated three times, with colored triangles at the left and right edges of every other row.
- [ ] Preview, PNG and PDF match; the strip is about as tall as the chart.
- [ ] A pattern with an odd number of rows shows a half-diamond shift where the stacks meet (known).

## 1.66.0 One strip look

- [ ] Export a bracelet: the diamond strip is a closed rectangle (lines along the top and bottom too).
- [ ] Editor and tracker: the strip beside the chart has straight top and bottom, framed; tapping and editing diamonds still works; the tracker highlight and done marks stay inside the frame.
- [ ] Library: the bracelet thumbnail is a tall straight-cut strip, the pattern three times.

## 1.67.0 Craft dropdown

- [ ] Library, Sort: Craft: a second chip appears with a dropdown of All crafts and every craft. Choose one: those patterns come first, the rest follow grouped by craft.
- [ ] Other sorts: the chip is not shown.
- [ ] Bracelet thumbnails show the pattern twice.

## 1.68.0 Two stacks, letters by color

- [ ] Editor and tracker: the diamond strip shows the pattern twice. Tap a diamond in the lower stack with the pencil: the same knot changes. Tracker: the current row, the ticked knot and done marks show in both stacks.
- [ ] String tags: strings of the same color have the same letter (first color A, next B...). Top and bottom tags, tracker row hints and exported chart agree.
- [ ] Tapping a tag still sets that string's color.

## 1.69.0 Big charts and more picture styles

- [ ] Import the rainbow chart (12 strings, about 28 rows): the editor and tracker now show strings, tags and arrows, and export works.
- [ ] Import the dark blue "Wave" chart: knots are found now (if not, send the picture).
- [ ] Small charts still give the same strings as before; empty or hand-arrow bracelets still work.

## 1.69.1 Sharper bracelet thumbnails

- [ ] Library: bracelet thumbnails look crisp, with smooth diamond edges, in grid and list.
- [ ] Other thumbnails are unchanged.

## 1.70.0 Dark charts and big patterns

- [ ] Import the dark blue "Wave" chart cropped to the chart: all columns and rows are read (about 5 knots wide), not just the light ones.
- [ ] Import the rainbow chart: strings, tags and arrows show in the editor and tracker.
- [ ] Charts that worked before import the same; a pattern that cannot be knotted still shows no strings.

## 1.70.1 Reader stays on the chart

- [ ] Import a chart picture with plain background around the chart: no extra rows or columns of background color are added.

## 1.71.0 Knots in the shape row

- [ ] Export a normal pattern: no Chart row and no Type row; the Shape row has Box, Cross, Bead and Knots.
- [ ] Choose Knots: the preview is the alpha knot chart with the arrows switch and string letters; choose Box again: the grid options come back.
- [ ] A bracelet export is unchanged.

## 1.71.1 Strip overlap and big charts

- [ ] Bracelet with an odd number of rows whose first and last row are equal: the stacked strips share that row, no gap or black dots at the seam (editor, tracker, thumbnail, export).
- [ ] Tapping and tracking work on both stacks.
- [ ] Import a big chart (7 knots wide, 32 rows, about 12 colors): strings and arrows are generated (may take a few seconds).

## 1.72.0 Thumbnail cache and crop side handles

- [ ] Open the library with bracelets: first time thumbnails appear, after closing and reopening the app they appear at once.
- [ ] Edit a pattern: its thumbnail updates.
- [ ] Import image: the crop frame shows a bar in the middle of each side; dragging a bar changes only the width or height; corners and moving still work.

## 1.72.1 Build fix

- [ ] The app builds; import crop side handles work as in 1.72.0.

## 1.72.2 Faster big bracelets

- [ ] Open a big bracelet from the library, leave, open it again: the strings and arrows appear much faster the second time.
- [ ] Editor, tracker and export of the same bracelet show the same chart.
- [ ] Change one knot: the chart updates.

## 1.72.3 Export shape row and sharpness

- [ ] Export a normal pattern: "Shape" is on one line with the four choices below it.
- [ ] Save a PNG in L and zoom in: the legend text, symbols and lines are sharp; M and S are smaller but also sharp.
- [ ] Very big patterns still save without running out of memory.

## 1.72.4 Bracelet export without row counts

- [ ] Bracelet export: no numbers beside the chart rows and no "rows" in the line under the title; the chart and the diamond strip are unchanged.

## 1.73.0 Knots as a straight grid

- [ ] Export a normal pattern with Shape > Knots: a straight grid, row 1 arrows point right, row 2 left, and so on.
- [ ] Each color has one letter (A, B, C ... in order of first appearance). A letter sits at the side a row starts on where its color first appears, and at the side the row ends on where it appears last.
- [ ] A thread is drawn from the end of one run of its color to the start of its next run in the next row where it appears.
- [ ] Arrows switch, Title, Size, Shadow, Watermark, PNG and PDF all work; no string-color row is shown.
- [ ] Bracelet export is unchanged.

## 1.73.1 Test fix

- [ ] Unit tests pass; nothing to check in the app.

## 1.73.2 Cleaner knot grid

- [ ] Export Knots: between knots of a row there is only a thin rail; thick lines appear only where a thread goes from the end of one run to the start of the next.
- [ ] Letters, arrows and thread links are as in 1.73.0.

## 1.74.0 Knots view in the tracker

- [ ] Open the tracker of a normal pattern: the menu has "Knots view" (not for bracelets). It is off at first.
- [ ] Turn it on with a narrow pattern in portrait: pixel grid left, knot grid right; tap in either: the same row and column are highlighted in both.
- [ ] Wide pattern in portrait: the knot grid fills the screen; the same menu item switches back. Rotate to landscape: both are shown.
- [ ] The strip over the knot grid shows the row direction, the threads with knot counts (e.g. A x3 · B x5), and "B comes in" / "B leaves" where that happens.
- [ ] Check cell, row and column buttons mark knots; done knots are dimmed (or checked when dimming is off); progress is the same in both views.
- [ ] Fit (menu) fits both grids; pan and pinch work in both.

## 1.74.1 Round knots

- [ ] Knots export and tracker knot view: every knot is a circle, rows are as tall as the columns are wide.

## 1.75.0 Library tabs, search field and thin icons

- [ ] The library opens on Patterns: rounded search field, filter button and three-dot menu on top; Patterns, Folders and Progress tabs at the bottom. The add button is bottom right (not on Progress).
- [ ] Search narrows the list; the x clears it.
- [ ] Filter: opens a sheet with All and Only show (craft types, Favorites when there are favorites); Cancel keeps the old filter, OK applies it; the filter icon is colored while a filter is on.
- [ ] Menu > Sort and view: sort choices, craft shown first (with Craft sort), List or Grid. Settings, Backup and Privacy are still in the menu.
- [ ] Folders tab: a tile per folder (and "No folder" when some patterns have none) with a count; tap shows that folder on Patterns with a chip; tap the chip to show all. With no folders a hint shows.
- [ ] Progress tab: only started, unfinished patterns; tap opens the tracker.
- [ ] Long-press a pattern: "N selected" on top; Favorite, Move, Select all and Delete at the bottom; closing selection brings the tabs back.
- [ ] Icons across the app (editor, tracker, export, settings, dialogs) are thinner; back, add, close, more, check, share, info, play, edit and delete still work.

## 1.75.1 Patterns list and funnel

- [ ] A fresh start shows all patterns on the Patterns tab (no "No patterns match your search").
- [ ] The funnel opens "Sort and filter": All / Only show crafts and Favorites, Sort by, Craft shown first (with Craft sort), List or Grid; changes apply at once and Done closes it.
- [ ] The three-dot menu has Settings, Backup and Privacy only.

## 1.76.0 Folders and back

- [ ] Folders tab: + asks for a folder name; Create adds a tile marked "Empty"; it survives restarting the app; its x removes it.
- [ ] Blank names cannot be created; an existing folder name is not duplicated.
- [ ] Move to folder lists the new empty folder; after moving a pattern in, the tile shows its picture.
- [ ] Patterns tab: + still offers image, pattern and source file; Progress tab has no +.
- [ ] Select patterns, press back: selection clears. Press back again: "Press back again to exit"; a second press within 2 seconds exits; after 2 seconds it shows the hint again.
