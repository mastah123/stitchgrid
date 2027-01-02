# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.76.0] - 2027-01-02

### Added
- The + on the Folders tab makes a new folder (it stays, even empty, until removed with its x); on the Patterns tab + still adds a pattern.
- Back while patterns are selected clears the selection; back again at the top level shows "Press back again to exit" and a second press exits.

## [1.75.1] - 2027-01-01

### Fixed
- The Patterns tab showed "No patterns match your search": an empty craft filter was read as the craft "Other".
- The funnel button now opens one sheet for sorting and filtering (Only show, Sort by, Craft shown first, List or Grid); changes apply at once. The separate "Sort and view" menu entry is gone.

## [1.75.0] - 2027-01-01

### Changed
- Library layout: a rounded search field with a filter button and the menu at the top, and three tabs at the bottom: Patterns, Folders and Progress.
- Folders tab: a tile for each folder with the picture of its latest pattern; a tap shows that folder's patterns (with a chip to leave the folder).
- Progress tab: patterns that are started but not finished, the one worked on last first.
- Filter button opens a sheet: All, or Only show crafts (and Favorites). Sort, craft-first and list/grid view moved to "Sort and view" in the menu.
- Selecting patterns: the actions (Favorite, Move, Select all, Delete) are at the bottom with labels.
- Thinner icons in the whole app: line icons are thinner and the remaining filled icons (add, close, more, check, back, share, info, play, edit, delete) are thin line icons.

## [1.74.1] - 2026-12-30

### Fixed
- Knots in the Knots export and in the tracker's knot view are round again, not narrow ovals.

## [1.74.0] - 2026-12-29

### Added
- Tracker: a "Knots view" option in the menu (patterns other than bracelets). It shows the knot grid beside the pixel grid (on a wide screen, or in portrait for patterns up to 20 columns wide) or on the whole screen for wider patterns. Both use the same progress and highlight, and a strip tells what to tie in the current row: its direction, the threads with their knot counts, and which thread comes in or leaves.

### Changed
- The tracker's touch handling is shared by the pixel grid and the knot grid.

## [1.73.2] - 2026-12-29

### Changed
- Knots grid: thin rails between the knots of a row instead of thick colored bars, so only the thread going from one run of a color to the next is drawn thick; smaller ovals and slightly taller rows, like the reference.

## [1.73.1] - 2026-12-29

### Fixed
- Unit test for the row directions used an empty drawing, which has no chart.

## [1.73.0] - 2026-12-29

### Changed
- Export Knots (patterns other than bracelets) is now a straight grid of knots: one thread per color, rows tied left to right then right to left, arrows in every knot, a thread letter where a thread comes in and where it leaves, and the thread drawn from one run of its color to the next.

## [1.72.4] - 2026-12-29

### Changed
- Bracelet export no longer shows the row numbers beside the chart or the row count under the title.

## [1.72.3] - 2026-12-29

### Fixed
- The Shape label in Export is no longer written one letter per line; the choices have their own line.
- Exported PNG charts are drawn up to 3 times sharper (text, legend and cells), and the preview is scaled down more smoothly.

## [1.72.2] - 2026-12-29

### Fixed
- Big bracelets load faster: the knot chart search is done once and reused by the editor, tracker, thumbnail and export, and charts that cannot be knotted are not searched for again.

## [1.72.1] - 2026-12-29

### Fixed
- Build error in the crop frame handles (mixed number types).

## [1.72.0] - 2026-12-29

### Added
- Crop frame has a handle in the middle of each side, to change only the width or only the height.

### Changed
- Library thumbnails are saved on the device, so bracelet thumbnails no longer load slowly each time.

## [1.71.1] - 2026-12-29

### Fixed
- Bracelet strips now overlap by one row when the pattern ends with the same row it starts with, in the editor, tracker, thumbnail and export.
- Big imported charts get a knot chart more often: the search for arrows now tries larger limits.

## [1.71.0] - 2026-12-29

### Changed
- Export of patterns other than bracelets: the Chart (Pixels/Knots) and Type rows are gone; Knots (alpha style only) is now the fourth choice of the Shape row, after Box, Cross and Bead.

## [1.70.1] - 2026-12-28

### Fixed
- The chart reader no longer goes on over plain background: a place only counts as a knot when it has an even ring and an arrow in the middle (fixes the failing KnotChartReaderTest).

## [1.70.0] - 2026-12-28

### Changed
- Importing a bracelet chart picture: knots that are not found one by one (a string of their own color runs into them, as in dark charts) are now read from the grid that the found knots give, going on in every direction while the places still look like knots. The first row no longer has to start at the leftmost knot.
- Big patterns get their strings and arrows: after a quick depth-first try, the search keeps the best few thousand ways the strings can lie, row after row, which also proves when a pattern cannot be knotted.

## [1.69.1] - 2026-12-28

### Fixed
- Bracelet thumbnails are sharper: drawn at twice the size and smoothed along the slanted edges of the diamonds.

## [1.69.0] - 2026-12-28

### Changed
- Knot charts of big patterns are found: the normal-style search checks the next row at once and starts over with another order of its choices, instead of giving up after one long search (a 12-string, 28-row chart was left without a chart before).
- Importing a bracelet chart picture tries looser settings when nothing is found with the strict ones, so more chart styles (dark ones, thin arrows, joined strings) are read.

## [1.68.0] - 2026-12-28

### Changed
- The finished-look strip in the editor and the tracker shows the pattern two times, one above the other; tapping a diamond in either stack edits that knot, and the tracker marks both.
- String tags (and the row hints in the tracker, and the exported chart) are lettered by color only: the first color is A, the next B, and so on.

## [1.67.0] - 2026-12-28

### Added
- With the Craft sort, a dropdown chooses which craft comes first (or All crafts).

### Changed
- The bracelet thumbnail stacks the pattern two times instead of three.

## [1.66.0] - 2026-12-28

### Changed
- The exported diamond strip has a line along the top and the bottom, completing the rectangle.
- The editor and tracker strip are cut straight through the first and last row and framed the same way.
- The bracelet thumbnail is the same straight-cut strip with the pattern stacked three times.

## [1.65.0] - 2026-12-28

### Changed
- Bracelet export: the finished-look diamonds are a long straight-cut rectangle with the edge triangles at the sides, the pattern stacked three times, about as tall as the chart.

## [1.64.1] - 2026-12-28

### Fixed
- A bracelet is exported with the same string chart the editor and tracker show (alpha when it works, else normal). 1.64.0 forced the normal style, which gave a different but equal chart.

## [1.64.0] - 2026-12-28

### Changed
- Bracelet export: no Chart, Type, presets, shopping list or string-color row; it is always the Normal knot chart with the arrows toggle.
- The exported bracelet chart shows the finished pattern as diamonds beside the chart instead of the small square strip above it.

## [1.63.0] - 2026-12-28

### Added
- Library sort by craft: patterns are grouped by craft, most recent first inside each group.

## [1.62.2] - 2026-12-28

### Fixed
- Computed arrows are back on every knot (1.62.1 had removed them), and they always use the four bent arrows; the sideways arrows are gone from the editor, tracker and exported chart.

## [1.62.1] - 2026-12-28

### Changed
- Bracelet knots show an arrow only where one was chosen with the arrow tool. Imported and drawn patterns no longer get computed arrows.

## [1.62.0] - 2026-12-28

### Changed
- Importing a bracelet chart previews the knots as interlocking diamonds.
- Importing a bracelet chart offers only the Bracelet craft.

## [1.61.6] - 2026-12-28

### Changed
- The tracker menu of a bracelet no longer has Symbols and Preview.

## [1.61.5] - 2026-12-28

### Changed
- Tracking a bracelet: the current row and the ticked knot are highlighted on the string chart too, not only on the diamonds.
- Tracking a bracelet: the row-done and column-done buttons are hidden.

## [1.61.4] - 2026-12-28

### Changed
- Resizing a bracelet shows its knots as interlocking diamonds (rows half a knot high, odd rows shifted) instead of squares.

## [1.61.3] - 2026-12-28

### Changed
- The bracelet menu lists Export, Resize canvas, Remove unused colors and Clear canvas directly, without the Pattern, Drawing and View groups and without Center content.

## [1.61.2] - 2026-12-28

### Changed
- The bracelet arrow button has the small corner mark like the other tools, and the four arrows open as a horizontal bar above the toolbar.
- A bracelet drops palette colors it does not use when it is opened.

## [1.61.1] - 2026-12-28

### Changed
- The arrow button of the bracelet editor works like the tools: a tap selects it (with the last arrow, forward at first) and opens the four arrows to choose from, a tap while it is selected deselects it, and the pencil is not lit while arrow mode is on. The arrow row that floated above the toolbar is gone.
- The bracelet pencil and eraser no longer show the "more tools" corner mark.
- The frame around the string chart is no longer drawn (it stays on the plain board shown when there is no chart).

## [1.61.0] - 2026-12-28

### Changed
- Bracelet editor: the four arrows are no longer always on screen. A button between the eraser and the picker shows the chosen arrow and opens the four arrows; choosing one closes them and starts arrow mode, choosing a tool leaves it.
- A bracelet with nothing drawn shows no arrows on its knots.

## [1.60.5] - 2026-12-28

### Fixed
- A bracelet without colors showed its strings in white as if they had a color. Blank strings now look like blank knots (unless the palette has white).

## [1.60.4] - 2026-12-27

### Fixed
- A new, empty bracelet showed only a plain board. It now shows the bare knot chart (strings, arrows) and the finished-look diamonds beside it, so the strings and arrows can be used from the start.

## [1.60.3] - 2026-12-27

### Fixed
- Bracelets whose knot types were set in 1.60.0 or 1.60.1 kept the first palette color from being removed. Knot types are now never counted as using a color, and are cleaned of their old color number when a color is removed.

## [1.60.2] - 2026-12-27

### Fixed
- On a bracelet, setting a knot type with the arrows kept the first palette color from being removed by "Remove unused colors", because the stored type counted as using color 1. A knot type now belongs to no color; it also no longer counts as a partial stitch in the shopping list. Backups with knot types restore correctly. (Knot types set in 1.60.0 and 1.60.1 still count as using the first color until you set them again.)

## [1.60.1] - 2026-12-27

### Changed
- The arrow buttons of the bracelet editor show only the arrows, no words (the names stay for screen readers).
- The arrows on the knots, in the editor, the tracker and the exported chart, are drawn like the online charts: forward and backward are single arrows down to the right and to the left; forward-backward and backward-forward are bent arrows that are mirror images of each other (replacing the double-shaft arrows).

## [1.60.0] - 2026-12-27

### Added
- Bracelet editor: an arrow row above the toolbar with the four knot types (forward, backward, forward-backward, backward-forward). Choose one and touch a knot to tie it that way. The strings and the other knots stay, so the colors of that knot and of the knots the changed route reaches are worked out again, as one undoable edit. The type is saved with the pattern (as a half or quarter stitch, which a bracelet does not otherwise use) and the knot chart, the export, the tracker and the thumbnail keep it. Touch the arrow again to go back to the pencil.

## [1.59.2] - 2026-12-27

### Changed
- On a bracelet the pencil and the eraser draw one knot at a time: the brush sizes, fill and partial options are gone, and a brush size or mirror set in another pattern no longer applies.

## [1.59.1] - 2026-12-27

### Changed
- An edge triangle is edited on its own: tapping one gives only that triangle the selected color; the string, the knots and the other triangles stay. Tapping a triangle with the eraser gives it back the color of its string. The color is saved with the pattern (as a quarter stitch, which a bracelet does not otherwise use) and shows in the editor, the tracker and the library thumbnail. The string tags still change a whole string.

## [1.59.0] - 2026-12-27

### Added
- The edge triangles beside a bracelet chart can be edited: tapping one gives the outer string it shows the selected palette color, like tapping its tag, and the knots that string feeds change with it.

### Changed
- On a bracelet the editor's bottom bar has no line, area-selection or layers buttons.

## [1.58.1] - 2026-12-27

### Changed
- Tapping a string tag in the editor now gives the string the color selected in the palette, instead of cycling through colors. With no color selected a message asks to pick one.

## [1.58.0] - 2026-12-27

### Changed
- Tapping a string tag (A, B, C ...) in the editor now always works: the string gets the next palette color and every knot that takes its color from that string changes with it, as one undoable edit (the undo button reverts it). The other strings do not move and no message about knotting appears any more. The strings are the source of the picture, as on a real bracelet.

### Removed
- The "cannot be knotted, went back" message and the separate undo of string colors, which the edit above replaces.

## [1.57.2] - 2026-12-27

### Fixed
- String colors could only be set to colors that were drawn on the knots. A string can now be set to any color of the palette, also one the drawing does not use yet, in the editor and in the export screen.

## [1.57.1] - 2026-12-27

### Fixed
- Drawing a new color on a bracelet whose strings were fixed showed an error and the new color was not used, because the fixed strings had none of that color. The strings are now chosen again without a message, so every color of the drawing is used. The message stays for string colors that cannot be knotted when you set them.
- Blank knots are transparent, not white, in the finished-look diamonds and in the library thumbnail; outer strings that are blank are left out too (unless the palette has white).

## [1.57.0] - 2026-12-26

### Changed
- The tracker shows a bracelet like the editor: the knot chart with strings and arrows, and the finished-look diamonds beside it. Done knots are marked on both (dimmed, or with a check mark, as set in the menu). The current row and the ticked knot are highlighted on the diamonds only. Tapping a knot or a diamond moves the highlight there. Without a knot chart the plain board is shown.

## [1.56.1] - 2026-12-26

### Fixed
- Unit test of the bracelet thumbnail expected the wrong width (the picture is sized by its height); only the test changed.

## [1.56.0] - 2026-12-26

### Added
- The diamonds beside a bracelet chart in the editor can be edited: every tool works on them like on the knots of the chart. The edge triangles are not knots and cannot be drawn on.

### Changed
- Library thumbnails of bracelets show the finished look (diamonds running down, with the outer-string triangles) instead of squares.

## [1.55.2] - 2026-12-26

### Fixed
- Setting a string color in the editor moved other strings, because they were worked out again. Tapping a string tag now fixes all other strings at the colors they have, so only the tapped string changes; tapping again goes to the next color.

### Changed
- If later drawing makes the fixed strings impossible to knot, the strings are chosen again and a message says so.
- The tags no longer show a ring for fixed strings, since all of them are fixed after the first tap.

## [1.55.1] - 2026-12-26

### Fixed
- Setting a third color on a string could make the knot chart disappear (the colors could not be knotted), leaving no tags to fix it. The editor now goes back to the last working string colors and says so.

### Added
- Undo and redo also work for the string start colors: the undo button steps back through changes of the strings and the edits in the order they were made.

## [1.55.0] - 2026-12-26

### Changed
- The finished-look strip of a bracelet now lies beside the knot chart, running down like the chart. Every knot is a diamond, so the rows meet in zigzags like a real bracelet, and in every second row the outer strings show as half diamonds (triangles) at the two edges.

## [1.54.1] - 2026-12-26

### Fixed
- Zoom and pan did not work with the pen (or any drawing tool) active while "Long-press color pick" was on: the app waited half a second for a hold and ignored a second finger meanwhile. A second finger now starts pan and zoom at once.

## [1.54.0] - 2026-12-26

### Added
- Bracelet editor shows the whole chart: strings as thick bands, an arrow in every knot, lettered tags at both ends of the strings, and the finished look as a strip of squares above. The strings are worked out in the background a moment after each change (Alpha first, then Normal); if the drawing can not be knotted, thin lines join the knots instead.
- Touch a tag at the top to fix that string's start color (each touch moves to the next color, then frees it). Fixed strings are kept only while the editor is open.

## [1.53.0] - 2026-12-26

### Changed
- Bracelet patterns are edited as knots: round knots in rows that sit half a knot over each other, joined by the lines the strings take. Touch, drawing and fill work on the knots. The knot arrows, string colors and the pixel strip are still shown only in Export.

## [1.52.0] - 2026-12-26

### Changed
- Knot chart looks like the online charts: strings are thick outlined bands in their colors, the outer strings swing out in the short rows, and every string has a lettered tag at the top and the bottom.
- The finished look is shown as a strip above the chart: one small square per knot, lying along the bracelet.

## [1.51.1] - 2026-12-26

### Changed
- New Bracelet pattern: size is counted in sets, where each arrow of the first row is a set (two strings). The default is 2 sets and 30 rows; custom size has Sets and Rows fields and shows the number of strings.

## [1.51.0] - 2026-12-26

### Changed
- Bracelet chart import reads the color inside each knot, and uses the arrow to tell knots from the gaps and strings around them. The chart no longer has to fill the picture: it is found inside photos and collages (the biggest group of same-size knots). Every place of the grid is read, so knots that touch their strings or are hidden by a watermark are still read. Checked on six sample pictures with a prototype of the same method: the purple, orange, blue and pink charts read with the right rows, columns and colors.

### Known
- The arrow shapes (forward, backward, bent) are not stored: a pattern holds colors only, and the knot types are worked out again in Export.

## [1.50.2] - 2026-12-25

### Fixed
- Bracelet chart import found no knots in charts with dark blue (or other dark) knots. The picture is now split into areas of one color instead of by dark outlines, so knots of any color are found. Checked against a screenshot of a 3-column, 12-row chart: 29 of 33 knots found, 12 rows and 3 columns read; the rest were hidden by a watermark and stay empty.

## [1.50.1] - 2026-12-25

### Fixed
- Zooming and panning are free: the grid can be moved anywhere (a strip of it stays on screen) instead of sticking to the edges, and it can be zoomed out further and in closer.

## [1.50.0] - 2026-12-25

### Added
- Knot chart: a Strings row shows every string with its start color. Tap a string to fix its color (cycling through the chart's colors, then free again); the chart is rebuilt around it, with the knots keeping their colors. "Free all strings" resets them. Fixed strings apply to the preview, PNG, PDF and print, and are not saved in presets.

## [1.49.0] - 2026-12-25

### Added
- Import a bracelet chart: Import image has a new choice, "Import bracelet chart". The oval knots and their colors are read from a picture of a knot chart and become a Bracelet pattern in the brick layout.

### Changed
- Knot chart outlines are a little thicker so they read better and are easier to import again.

## [1.48.0] - 2026-12-25

### Added
- Bracelet tracker: the row card shows the knots of the current row as written steps, for example "AB ↘   CD ↙" (the two strings in the knot and the knot's arrow).

## [1.47.0] - 2026-12-25

### Added
- Bracelet patterns now have a board shape: the last cell of every second row is greyed out and cannot be drawn on, matching the knot rows that have one knot fewer.

## [1.46.0] - 2026-12-25

### Added
- New craft "Bracelet" (default 8 wide, 30 rows). Its export opens as a knot chart. Each cell is one knot; the last cell of every second row is not used.

## [1.45.0] - 2026-12-25

### Added
- Editor menu, Pattern: "Remove unused colors" removes every palette color that no stitch, partial stitch or backstitch uses (empty cells are ignored).

## [1.44.0] - 2026-12-25

### Added
- Knot chart: two types, Alpha (forward and backward knots only) and Normal (also forward-backward and backward-forward knots, drawn with a double shaft).
- Knot chart now supports up to 12 colors. Complicated drawings may still fail; the message suggests fewer colors, a simpler shape or the other type.

## [1.43.0] - 2026-12-25

### Added
- Export: a Pixels / Knots switch. Knots draws a friendship-bracelet knot chart (PNG or PDF) from a two-color pattern: strings with letters and start colors, rows numbered on both sides, and a forward or backward arrow on every knot. The width of the pattern is the number of knots in an even row (strings = 2 x width), and in every second row the last column is not used. Up to 20 wide and 150 rows. A pattern that uses more than two colors, or a drawing that cannot be knotted, shows a message and Share, Save and Print are off.

## [1.42.1] - 2026-12-24

### Changed
- Editor menu: grouped into Pattern, Drawing and View, which open and close by tapping their title, so the menu is short and fits the screen (it still scrolls).
- Layers panel is narrower.

## [1.42.0] - 2026-12-24

### Added
- Editor menu: Outline subject (a one-cell outline in the selected color around the drawing on the selected layer), Assistant grid (extra guide lines every 2, 3, 4, 5, 6 or 8 cells, or off) and Long-press color pick.
- Long-press color pick: hold a finger still on a cell with any drawing tool to pick its color, without drawing. It is on by default and can be switched off in the menu.

## [1.41.0] - 2026-12-24

### Added
- Editor menu: Center content (moves everything on the selected layer to the middle), Clear canvas… (empties the selected layer, with a confirmation) and Lock canvas (blocks drawing and editing; panning and zooming still work). Center and clear can be undone.

## [1.40.0] - 2026-12-24

### Added
- Area tools: Lasso line (selects only the cells you draw over) next to Lasso fill. The tool list now shows icons only: Wand, Wand all, Lasso line, Lasso fill, Box.
- Tracker: "Reset progress…" in the menu, with a confirmation. It unmarks every stitch.

### Changed
- Tracker: the highlighted row and column are stronger, and the selected cell has its own frame.

## [1.39.0] - 2026-12-24

### Added
- Export: a Shape choice (Box, Cross, Bead) for the PNG and PDF chart. Presets keep it; older presets use Box.

### Changed
- Every craft is now drawn with plain boxes in the editor and the tracker. Preview opens with the flat style for every craft (Stitch and Bead can still be chosen there).

### Removed
- The per-craft cell drawing code.

## [1.38.1] - 2026-12-24

### Fixed
- The canvas zoom and position are now saved a moment after every zoom or move (and when the app is paused or the screen is closed), not only when the screen closes, in the editor, the tracker and Preview.
- Layers: more space between the rows.

## [1.38.0] - 2026-12-24

### Changed
- The area button opens a vertical list: Wand, Wand all, Lasso and Box. The row of tool options above the canvas is gone, so less of the canvas is covered.
- The selection bar has two swipeable pages with labeled icons (select all, none, invert, copy, paste, delete / rotate, flips, moves) and its text sits inside the bar.

## [1.37.1] - 2026-12-24

### Fixed
- Build error in the wand selection (IntArray passed where a list was expected).

## [1.37.0] - 2026-12-24

### Added
- Area selector has three tools: Wand, Lasso and Box. The Lasso selects everything inside the loop you draw. The Wand selects the touching cells of one color or, with "Whole pattern", every cell of that color; tap again to unselect.

### Changed
- The "select by fill" button is replaced by the Wand tool. Invert stays in the bar.

## [1.36.1] - 2026-12-24

### Changed
- Shorter, clearer wording in messages and hints; the tracker description no longer says a tap marks a stitch.

### Removed
- Unused code (old tracker highlight, direction and row-order options) and unused texts. Nothing visible changes.

## [1.36.0] - 2026-12-24

### Added
- New Export screen: a live preview of the exported picture on top, then cards for format (PNG or PDF), size (L, M, S), grid with a bold line every 5 or 10 cells, symbols, title and legend, watermark and shadow. Share and Save sit in a bar at the bottom.
- Export presets: save the current options under a name, tap to use, press and hold to delete (up to 12).
- Chart options (grid, guide lines, symbols, title and legend, watermark) now also apply to the PDF chart.

### Fixed
- The zoom and position of the editor, tracker and preview are kept when the canvas changes size (before, a size change could throw the remembered position away).
- The preview screen now remembers its zoom and position too.

### Changed
- Print, shopping list and backup are now cards at the bottom of the Export screen.

## [1.35.0] - 2026-12-24

### Changed
- Half, quarter and back stitches now belong to the layer they were drawn on: hiding a layer hides them too (editor, tracker, preview, export, shopping list), and each layer's picture shows its own. Deleting or reordering layers moves them along. Eraser and back stitch removal only touch the layer being edited.
- The half/quarter stitch choices are six icons in a card like the other tool options (they took three lines before).

## [1.34.0] - 2026-12-23

### Changed
- Tracker: the row card says "Row 14 of 44" without an arrow.
- Half/quarter stitch choices wrap onto two lines so all six are visible (they used to run off the screen).
- Layers panel: the selected layer's picture also shows half, quarter and back stitches (they belong to the whole pattern, not to one layer).

## [1.33.1] - 2026-12-23

### Fixed
- Build error in the replace color dialog (the "Replace" color row passed its selection callback as a trailing lambda).

## [1.33.0] - 2026-12-23

### Added
- Replace color: the "With" row ends with a custom color; pick any color (picker, thread palette or recent) and it is added to the palette and used.
- Layers can be reordered by pressing and holding a row and dragging it.

### Changed
- Layer rows show rename and delete beside lock; the up/down arrows are gone.
- Select bar order: all, none, fill, invert, copy, paste, delete / rotate, flip H, flip V, left, right, up, down.

## [1.32.1] - 2026-12-23

### Fixed
- Unit test for moving a selected region had a wrong expected result (the test, not the app).

## [1.32.0] - 2026-12-23

### Changed
- The Layers panel opens from the right side instead of the bottom.
- Each layer shows a small picture of what is on it, which updates as you draw.

## [1.31.0] - 2026-12-23

### Added
- Select by fill: in the Select tool, turn on the fill button and tap a cell to select the whole touching region of that color (empty areas too). Tap a selected region again to take it out. Regions add up.
- Invert selection button (selects what is not selected).
- Delete, copy, paste, move, flip and rotate work on a region and keep its shape.

## [1.30.2] - 2026-12-23

### Fixed
- Resize canvas: Save was still hidden under the navigation buttons. Cancel and Save are now in the top bar; Reset sits under the controls.

## [1.30.1] - 2026-12-23

### Changed
- "Crop canvas" is now "Resize canvas"; its button says Save.

### Removed
- The separate "Resize grid" dialog (Resize canvas does the same, with a preview).

### Fixed
- The Save button of the resize dialog could be hidden behind the system bars; it is now pinned at the bottom.

## [1.30.0] - 2026-12-23

### Changed
- New app icon: a pixel heart on blush, matching the app's colors. Includes a single-color version for themed icons (Android 13+).

## [1.29.0] - 2026-12-23

### Added
- The tracker and the editor remember zoom and position for each pattern and return to it when reopened.

### Changed
- Pixel is now first in the craft list and the default craft.
- The editor's Track button is now an eye icon.
- The tracker menu says "Edit note" when the row has a note.

### Removed
- The direction arrow in the highlighted row.
- Daily goal and day streak (tracker header, tracker menu, Settings).
- "My folders" in the library menu.

## [1.28.1] - 2026-12-23

### Fixed
- Build error in the tracker screen (a leftover `state` argument on the bottom bar).

## [1.28.0] - 2026-12-23

### Changed
- Tracker: tapping the grid only moves the highlight. The bottom bar has the arrows (up, down, left, right) and three check buttons: mark the highlighted cell, the row or the column done.
- The row and column highlight are always shown; the highlight option is gone.
- Reading direction and start-from-bottom are removed from the tracker menu and from Settings.
- Touch lock moved to the three-dot menu and now blocks the check buttons.

## [1.27.2] - 2026-12-23

### Fixed
- Tracker arrows: left and right move the column highlight, up and down move the row highlight, and the canvas no longer scrolls when they are pressed.

### Changed
- Tracker bottom bar: left, up, down, right, mark row done, lock. Row note moved into the tracker menu.

## [1.27.1] - 2026-12-22

### Fixed
- Build error in the settings store (a nullable text passed where a plain one was expected).

## [1.27.0] - 2026-12-22

### Added
- Settings screen, opened from the right menu. Editor: grid, numbers, color strip open, tool when the editor opens. Tracker: keep screen awake, dim done stitches, reading direction, daily goal. App: theme (system, light, dark), default craft for new patterns, backup reminder.
- Tracker options and the daily goal are the same values as in the tracker menu, so a change in either place shows in both.

## [1.26.0] - 2026-12-22

### Changed
- New look: warm cream and ink with butter yellow, blush pink, mint and sky blue accents (light and dark themes), rounder corners and bolder headings.
- Editor, selection, library and tracker icons redrawn as rounded outline icons.

### Removed
- Unused icons `ic_sel_cut` and `ic_sel_move`.

## [1.25.0] - 2026-12-22

### Added
- Layers: a layers button at the end of the editor bottom bar opens the layer list. Add (up to 8), select, rename, show or hide, lock, move up or down and delete layers. Drawing, selection and replace color work on the selected layer; hidden or locked layers can not be drawn on.
- Layers are saved with the pattern (database version 7) and in backups and source files. Older backups restore as one layer; older apps read the combined picture.

### Notes
- The tracker, preview, export and thumbnails use the combined picture of all visible layers.
- Switching, adding, moving or deleting layers starts the undo history again; hiding, locking and renaming do not.
- A color can only be deleted when no layer uses it.

## [1.24.0] - 2026-12-21

### Changed
- Editor: Track is an icon next to the three dots; the color strip floats over the canvas and its color button is the first circle of the strip; the bottom bar no longer has a color button.
- Area selector: Cut removed; all options in two small-icon rows (all, none, copy, paste, delete, rotate / flip H, flip V, move left, up, down, right).
- The editor opens with no tool active.
- Tracker matches the editor: a bottom bar of icons (previous row, next row, mark row done, note, lock) and the row card floating over the canvas.

## [1.23.0] - 2026-12-21

### Added
- Crop canvas (editor menu): drag the frame edges or use the − and + buttons to add or remove rows and columns on any side.

### Changed
- The tool options (brush size, shapes, selection actions) float over the bottom of the canvas, so the canvas no longer moves when they open.
- The three-dot menu opens under its button at the right edge (editor and tracker).

## [1.22.0] - 2026-12-21

### Changed
- The + choices (Image, Pattern, Open source file) are centered above the button.
- The menu button opens a side panel from the right with My folders, Backup and restore, Privacy policy and the app version. My folders opens the folder chips.
- Sort and grid/list stay above the patterns; the funnel now only shows or hides search and folders.
- New outlined funnel icon.

## [1.21.0] - 2026-12-21

### Added
- Each craft draws its cells in its own style in the editor and tracker: cross stitch as crosses, Perler as round beads, beading as seed beads, crochet as rounded stitches, embroidery as thread strokes. Pixel art stays square.

## [1.20.2] - 2026-12-21

### Fixed
- Tapping any pattern in the library (including pixel art and imported images) opens the tracker; the editor is reached with the pencil button.

## [1.20.1] - 2026-12-21

### Fixed
- An image imported from the home screen now always opens in the tracker (pixel-art patterns opened in the editor before).
- The library no longer has a bottom bar; only the floating + remains.

## [1.20.0] - 2026-12-21

### Changed
- Library title is now "StitchGrid"; the top-bar ⋮ became a menu (hamburger) button.
- Search and sort are behind a funnel button and hidden until tapped; closing the panel clears its filters.
- A pattern created from an image opens in the tracker (editor for crafts without tracking).
- Tracker menu now has Preview, Export and Details.

## [1.19.0] - 2026-12-21

### Changed
- Standard sizes from the editor layout on every screen: one shared top bar (56 dp high) for the library, selection, tracker, editor, import, preview, details, export, backup and privacy screens; the editor tool bar is 80 dp high like the library's bottom bar; the menu button on pattern cards is 40 dp.
- The shared values live in `ui/Dimens.kt`.

## [1.18.0] - 2026-12-22

### Added
- Reference image: Editor menu > Reference image… puts a faded picture behind the grid so you can trace over it. Choose or replace the picture, show or hide it, set its strength (10–90%), and choose Fit inside (keeps its shape) or Stretch to grid. Remove deletes it.

### Notes
- The picture is shrunk and kept in the app's private storage, per pattern. It is not part of backups or source files, and it is deleted with the pattern.
- It is shown in the editor only, not in the tracker, preview or exports.

## [1.17.0] - 2026-12-21

### Added
- Daily goal: set it in the tracker menu (Daily goal), in stitches per day over all patterns. Leave it empty for no goal.
- The tracker header shows today's stitches (with a bar when there is a goal) and your streak: days in a row on which you reached the goal, or did any stitch when there is no goal. Today not yet reaching the goal does not break the streak.

### Notes
- Counts are kept on the device only (not in backups) and follow the net change: unticking or undoing lowers today's count. The last 400 days are kept.

## [1.16.0] - 2026-12-21

### Added
- Tracker: row notes. Each row can have a short note (up to 200 characters), shown under the row counter with an Add note / Edit button. Notes are saved with the pattern, included in backups and source files, and move with their rows when the grid is resized.
- Tracker: Color progress (in the menu) shows done and total full stitches for every color.

### Fixed
- Resizing a pattern no longer resets its favorite mark.

### Notes
- Database version 6 (new column for notes); existing patterns are upgraded automatically.
- Color progress counts full stitches only, not half or quarter stitches.
- Daily goal and streak are planned for the next release.

## [1.15.1] - 2026-12-21

### Fixed
- Build error in `LibraryScreen.kt`: missing import for `fillMaxWidth`.

## [1.15.0] - 2026-12-21

### Added
- Library: the pattern menu is now a bottom sheet with icons (Track, Favorite, Preview, Export, Export source file, Folder, Rename, Duplicate, Delete, Details).
- Export source file: saves one pattern with its progress as a `.stitchgrid` file. Open source file (in the + menu) adds the patterns from such a file.

### Changed
- Library grid has three columns of square pictures with the name and menu button below. A thin progress bar shows under the picture for trackable patterns.
- The + button sits in a bottom bar, centered.

## [1.14.2] - 2026-12-21

### Fixed
- Build error in `GridRenderer.kt`: missing import for `nativeCanvas`.

## [1.14.1] - 2026-12-21

### Fixed
- Zooming a large, many-colored pattern (such as one made from an image) in the tracker could close the app. Symbols are now drawn directly instead of building a text layout per cell, check marks on done stitches are drawn as one path per color, and a broken pinch reading is ignored. The same drawing is used in the editor.

## [1.14.0] - 2026-12-22

### Changed
- Import image: the picture fills the top of the screen with a crop frame. Drag a corner to resize it, or drag inside it to move it. The options below are in tabs: Preview, Size, Colors, Clean-up and Details, with Create pattern always visible.
- Editor: tap the active tool button again to switch the tools off. Then one finger pans and zooms and nothing can be drawn. Tap any tool (or pick a color) to draw again.

## [1.13.2] - 2026-12-22

### Fixed
- Pictures could never be opened in Import image: the size check treated the normal "no bitmap" result of a bounds-only read as a failure.

### Changed
- Creating a new pattern now opens it in the editor straight away.

## [1.13.1] - 2026-12-22

### Fixed
- Unit test for the mirror cycle now expects the six modes.

## [1.13.0] - 2026-12-22

### Added
- Circle and Ellipse tools in the shape group, outline or filled. Circle is drawn from its centre; Ellipse from corner to corner.
- Two more symmetry modes in the menu: Diagonal (mirror across the top-left to bottom-right line) and Rotate ×4 (quarter turns around the centre). Both also mirror backstitches.
- Repeat: draws the same stroke in every tile of a 2×2, 3×3 or 4×4 split of the grid, for repeating motifs.

### Notes
- Repeat and the new symmetry modes do not copy half and quarter stitches. Diagonal and Rotate work best on square grids; copies that would fall outside the grid are skipped.
- A text tool is not included.

## [1.12.0] - 2026-12-21

### Added
- Share and print on the Export screen: share the picture or the PDF chart (with its color legend) through the system share sheet, or print the PDF chart with the system print dialog. No permission is needed; the app only makes a temporary copy that it hands to the app you pick.

### Changed
- Privacy policy mentions Share and Print.

## [1.11.0] - 2026-12-21

### Added
- Preview: a full-screen, zoomable look at a finished pattern from the pattern menu. Three looks: Flat, Stitched (crossed threads on fabric) and Beads (round beads on a board). It opens in the look that fits the craft. Round and hexagonal boards keep their shape.

## [1.10.0] - 2026-12-20

### Added
- Favorites: mark a pattern from its menu; favorites show a star, come first in every order, and have a "Favorites" filter chip.
- Sort the library by Recent, Name, Progress or Newest. The choice is remembered.
- Grid/list switch: the two-column grid of cards or a compact list. The choice is remembered.
- Multi-select: long-press a pattern, tap others, then favorite, move to a folder or delete them together. "Select all" is in the bar's menu.
- Backups keep the favorite mark; older backups restore as not favorite.

### Changed
- Database version 5 (adds the favorite column; existing patterns are kept).

## [1.9.0] - 2026-12-20

### Changed
- The library shows patterns as a two-column grid of cards: a large picture on top, then name, size and craft, a progress bar with percentage, the time stitched and the folder. The card menu moved onto the picture's corner.

## [1.8.1] - 2026-12-20

### Fixed
- Build error in `EditorScreen.kt`: the editor's menu lambda was passed to the wrong parameter after `extraActions` was added to `EditorTopBar`. `extraActions` now comes before `menuContent`.

## [1.8.0] - 2026-12-20

### Changed
- Tapping a pattern in the library opens the tracker (for crafts that can be tracked; Pixel art opens the editor).
- Tracker top bar now matches the editor: back, undo, redo, an edit (pencil) icon and the three-dot menu. The display options (highlight, direction, dim done, rows from bottom, symbols, keep screen on, fit) moved into the menu. Below the grid only the row counter, "Mark row done" and Lock remain.

### Added
- Redo in the tracker.

## [1.7.0] - 2026-12-20

### Changed
- The library has a floating "+" button. Tapping it opens a small menu with "Image" (import) and "Pattern" (new pattern). The extended "New pattern" button and the top-bar "Import image" button are gone.

### Fixed
- Picking a picture for import: uses the system photo picker where the phone has one and otherwise the file chooser, and shows "could not open" instead of failing silently if neither can start. No permission is needed for either.
- A failure while building the import preview no longer crashes the screen.

## [1.6.0] - 2026-12-20

### Changed
- The Area tool's options are icon buttons in the same bar style as the other tools. Move opens a pop-up with up, down, left and right arrows.

### Removed
- The "Add and select a color first" message when touching the grid without a color.

## [1.5.0] - 2026-12-20

### Added
- Import type choice after "Import image": "Import pixel art" or "Import normal image".
- Pixel-art import finds the cell grid of a picture by itself: scaled-up blocks, charts with grid lines, round bead pictures, stitched fabric, and slightly blurred or JPEG pictures. It reads one color per cell (merging near-identical colors) and preselects the Pixel art craft. Crop the picture to the grid first, without number labels.
- New pattern dialog: craft, board shape and size are drop-down lists. Size offers the craft's standard size, presets from 8 × 8 to 250 × 250, and a custom size.
- `ImportOptions.gridSize` for a fixed number of columns and rows.

### Changed
- If no grid is found, the screen says so and the normal size slider is available.

### Removed
- The Create canvas screen from 1.4.0. New pattern is a dialog again, and Import image is back in the library top bar.

## [1.4.0] - 2026-12-19

### Added
- Create canvas screen (replaced in 1.5.0), a first grid detector for scaled-up blocks only (replaced in 1.5.0).

## [1.3.0] - 2026-12-19

### Added
- "Perler beads" craft (default 29 × 29, the size of the large square pegboard).
- Board shape: when Perler beads is chosen in New pattern, a "Board shape" choice appears: Square, Circle or Hexagon. A circle is set by its diameter. A hexagon is set by its width and its height follows from the shape.
- Cells outside a circle or hexagon are drawn as background and can not be edited: every tool, fill, brush, mirror, selection and paste stays on the board. They never count as stitches, so progress and the shopping list only cover the board.
- The shape is kept when you resize (stitches that end up outside the new outline are removed), duplicate, back up and restore, and shows in thumbnails, the tracker and exported pictures.
- Unit tests for the shapes, editing and filling inside them, resizing, backups and saving.

### Changed
- The database is upgraded to version 4 (a shape column). Existing patterns are square. Older backups without a shape restore as square.

### Known limits
- Circle and hexagon boards are a square grid of pegs cut to an outline. Staggered (honeycomb) layouts are not supported.
- Image import always makes square boards, even for Perler beads.
- In exported PDF and PNG charts the grid lines still show over the whole rectangle; only stitches outside the shape are left out.

## [1.2.0] - 2026-12-19

### Added
- "Pixel art" as a craft type when creating or importing a pattern.

### Changed
- Each craft now shows only the functions it uses:
  - Half / quarter stitches and Backstitch: cross stitch only.
  - Tracking (Track in the editor and library menus, progress bar, time, speed and stitch count in details): every craft except pixel art.
  - Show symbols: every craft except pixel art.
  - Everything else (drawing tools, brush sizes, selection, resize, replace color, export, backup) is the same for all crafts.
- Existing patterns keep their data. A non-cross-stitch pattern that already has half stitches or backstitches still shows and exports them, but the tools to add more are hidden.
- The color strip at the top of the editor is thinner: smaller circles, less padding and a slimmer arrow.
- Unit tests for the craft functions.

## [1.1.0] - 2026-12-19

### Changed
- New editor layout. Top bar: back, undo, redo and a three-dot menu (Track, Export, Resize, Replace color, Mirror, show Symbols / Numbers / Grid, Fit). Below it a color strip of the pattern's colors that scrolls sideways and can be hidden with the arrow. Then the grid with its row and column numbers. At the bottom, icon-only buttons: pencil, eraser, picker, color, line and area.
- Each tool button has an options bar above the toolbar. Pencil: brush size, Fill, Half / quarter stitch. Eraser: brush size. Line: Line, Rectangle (with Filled) and Backstitch. Area: the selection actions. The button shows the tool in use.
- The Color button opens a new color dialog with three tabs: Picker (drag in a square for saturation and brightness, a hue slider, RGB values and a hex field), Palette (DMC threads) and Recent (colors already in the pattern). Long press a color in the strip to edit or remove it, as before.

### Added
- Brush sizes 1×1, 2×2 and 3×3 for the pencil and the eraser. Mirror works with them; one stroke is one undo step.
- Icons for all tools, undo, redo and the strip arrow (vector drawables, no new dependency).
- Unit tests for the brush.

### Removed
- The two rows of text chips above the palette. Everything they did is in the new menu, options bars or color dialog.

## [1.0.0] - 2026-12-19

### Added
- Privacy policy screen (Library → ⋮ → Privacy policy) and `docs/PRIVACY.md` with the same text. It states that the app has no permissions, no network access, no accounts, ads or analytics, that data stays on the device, and where exported files go.
- Accessibility and localization checklist in `docs/TESTING.md`.

### Changed
- README status updated: all planned features are implemented.

### Review notes
- All visible text is in string resources (the only literal is the "#" prefix of the hex color field). Grids, previews and the crop view have screen reader descriptions; list thumbnails are decorative.

## [0.9.0] - 2026-12-19

### Added
- Stitching timer: the tracker counts the time you spend stitching and shows it under the progress bar. It counts only while the tracker is on screen, stops after 3 minutes without a tap, undo or row change ("paused"), and continues on the next one. Time is saved every 15 seconds and when you leave.
- Pattern details now show time stitched, speed (stitches per hour) and an estimate of the time left. Speed appears after 5 minutes of tracked time and at least one done stitch.
- Tracked time is included in backup files; older backups restore with no time.

### Changed
- The database is upgraded to version 3 (a new time column). Existing patterns are kept and start at zero time. Duplicates start at zero time.
- Unit tests for the timer, the speed and time-left calculation, saving time, and time in backups.

### Known limits
- Stitches ticked before this version have no time, so the first speed estimates can be optimistic.
- Panning or zooming alone does not count as activity.

## [0.8.0] - 2026-12-19

### Added
- Library thumbnails: each pattern shows a small picture of its design.
- Library search: type to find patterns by name or folder; every word must match.
- Folders: "Move to folder…" in the pattern menu puts a pattern in an existing or new folder. Folder chips filter the list (All, No folder, each folder). A folder disappears when its last pattern leaves it. Duplicates stay in the same folder.
- Folders are included in backup files. Older backups without folders still restore.

### Changed
- The database is upgraded to version 2 (a new folder column). Existing patterns are kept and start without a folder.
- Unit tests for search and folder filtering, thumbnail drawing, moving patterns, and folders in backups.

### Not yet
- Stitching timer and stats (planned for 0.9.0).

## [0.7.0] - 2026-12-07

### Added
- Export screen (pattern menu in the library, and More in the editor): save a PNG picture (with or without symbols and grid), a PDF chart (legend pages, then the chart split into numbered pages), a shopping list as text (full, half/quarter stitches and backstitch length per thread), or a single-pattern `.stitchgrid` backup. Files are saved where you choose, with the system file picker; no storage permission.
- Backup and restore screen (library menu): back up all patterns and progress to one versioned `.stitchgrid` file, and restore from one. Restoring only adds patterns; existing ones are never changed. Files from a newer app version, other files and damaged files are rejected with a clear message.
- Backup reminder: optional in-app banner in the library (never, weekly or monthly; default monthly) when no backup has been made for that long. It is not a notification and needs no permission.
- Unit tests for the shopping list, chart paging, backup format (round trip, validation, errors), reminder timing and restoring into the library.

## [0.6.0] - 2026-12-07

### Added
- Import image (library top bar): choose a picture with the system photo picker (no storage permission; the picture is read on the device only and is not stored), drag on it to crop, and see a live preview of the pattern.
- Automatic size (longest side up to 64 cells, never enlarging a small picture) and automatic colors (up to 16), each with a manual slider: size up to 250, colors 2 to 54.
- Match DMC threads: colors are snapped to the nearest DMC thread (compared in L*a*b*), and the pattern keeps the thread code and name.
- Dithering (Floyd–Steinberg) switch.
- Remove background: clears the edge color and everything connected to it within a tolerance; fully or mostly transparent pixels are always left empty.
- Name and craft type for the new pattern; it opens in the editor when created.
- Camera rotation (EXIF) is applied, and very large pictures are shrunk while reading.
- Unit tests for cropping, scaling, color picking, matching, dithering, background removal and saving an imported pattern.

### Known limitations
- The crop is a free rectangle; there is no fixed aspect ratio or zoom inside the crop view.
- Photos of backgrounds with gradients may need a higher tolerance than the default.
- DMC color values are still approximate (see 0.1.0).

## [0.5.1] - 2026-12-06

### Fixed
- Build error: a duplicated `@StringRes` annotation in `EditorLabels.kt`.

## [0.5.0] - 2026-12-06

### Added
- Half / quarter tool: place a half stitch (╱ or ╲) or a quarter stitch (one of the four corners). Tap or drag across cells. Works with the mirror setting, which flips the stitch direction to match.
- Backstitch tool: drag between grid corners to draw a line; tap a line to remove it. Works with the mirror setting.
- The eraser also removes half/quarter stitches in the cells it touches.
- Half/quarter stitches and backstitches are shown in the editor and in the tracker, and are saved with the pattern. A cell with only a half or quarter stitch counts as one stitch to tick in the tracker.
- Undo and redo cover these stitches; Replace color recolors them too.
- Unit tests for the new stitch types, mirroring, undo and erasing.

### Known limitations
- Backstitch lines are not ticked off in the tracker and do not count toward progress.
- Select, copy, move, flip and rotate affect full stitches only; half/quarter stitches and backstitches stay where they are.
- Stitch symbols are not drawn on half/quarter stitches.

## [0.4.1] - 2026-12-06

### Fixed
- A unit test used a progress array of the correct size for a 3 × 2 grid as its "wrong size" example, so it failed. It now uses a genuinely wrong size. No app code changed.

## [0.4.0] - 2026-12-06

### Added
- Select tool: drag to select an area, then Copy, Cut, Paste, Delete, Flip (horizontal or vertical), Rotate a quarter turn, or move it one cell at a time with the arrow buttons. Select all and Deselect. Every action is one undo step; pasted and moved cells keep what is under their empty cells.
- Resize grid (More menu): new width and height up to 250, keeping the left, center or right side and the top, center or bottom. Progress moves with the stitches. Cells outside the new size are removed and the undo history starts again.
- Replace color (More menu): turns every stitch of one color into another color, as one undo step.
- Row and column numbers on the grid, in the editor (Numbers switch) and in the tracker. They thin out when zoomed out and follow "rows from bottom" in the tracker.
- Unit tests for selection actions, resizing and color replacing.

### Changed
- The width and height field is shared between the new pattern and resize dialogs.

### Known limitations
- Half stitches and backstitch editing move to 0.5.0, and every later planned release moves up by one.
- Selection actions, resize and color replace work on full stitches; half stitches and backstitches are carried by resize only.

## [0.3.0] - 2026-12-06

### Added
- Tracker (view mode), opened from the editor's Track button or the pattern's menu in the library. Tap a stitch to mark it done (the whole cell at once); tap again to unmark. One finger pans, two fingers zoom.
- Undo for ticks, up to 200 steps.
- Progress bar with percentage and stitch count; progress is saved automatically after every change.
- Resume: the tracker reopens at the row and position where you stopped.
- Row counter with Previous and Next, and Mark row done (ticks the rest of the row, moves to the next row, undoes as one step).
- Row and column highlight, and dimming of finished stitches (or check marks when dimming is off).
- Reading direction (left to right, right to left, alternating) shown by an arrow on the row, and an option to count rows from the bottom.
- Touch lock: blocks accidental taps on the grid while pan, zoom and buttons keep working.
- Keep screen on while tracking, and a Symbols switch.
- Tracker settings are remembered; saved positions are removed when a pattern is deleted.
- Unit tests for tracking logic, reading order and saving progress.

### Changed
- The grid drawing code is shared between the editor and the tracker.

## [0.2.0] - 2026-12-04

### Added
- Grid editor, opened by tapping a pattern in the library. One finger draws, two fingers pan and zoom.
- Tools: pencil, eraser, fill, color picker, line and rectangle (outline or filled), with a live preview for line and rectangle.
- Mirror drawing: left–right, top–bottom or both, with the mirror axis shown on the grid.
- Undo and redo, capped at 100 steps and a total size limit so large grids stay light on memory.
- Color palette: add custom colors (hue, saturation, brightness, hex code) or pick from a starter DMC list; edit a color by long pressing it; remove colors that are not used.
- A unique symbol for each color, with a Symbols switch to show them on the grid. Up to 54 colors per pattern.
- Grid lines with a stronger line every 10 cells, and a Grid switch.
- Automatic saving after every change. Progress is kept, except on cells that no longer have a stitch.
- Details screen is now reached from the pattern's menu.
- Unit tests for shapes, fill, mirror, history, the editor, colors, the thread palette file and saving.

### Changed
- Tapping a pattern in the library now opens the editor instead of the details screen.

### Notes
- The DMC list is a starter set with approximate screen colors. Check it against your thread card.
- Row and column numbers, selection tools, resizing, color replace, half stitches and backstitch editing are planned for 0.4.0.

## [0.1.0] - 2026-12-02

### Added
- Android project setup: Kotlin, Jetpack Compose, Material 3, Room, minimum Android 8.0 (API 26).
- Pattern library screen with an empty state, a create dialog (name, size 1–250, craft type with default sizes), and rename, duplicate and delete actions with a confirmation for delete.
- Pattern details screen showing craft, size, stitch count, progress and dates.
- Local storage for patterns. The data model already supports a color palette with symbols, half and quarter stitches, backstitch lines, and per-cell progress.
- Light and dark themes that follow the system setting.
- Unit tests for the data model, codecs, validation and repository.
- GitHub Actions workflow that runs tests, builds a debug APK, and builds a signed release APK when signing secrets are present.
- README, MIT license and a manual testing checklist.

### Notes
- Duplicating a pattern copies its design and starts progress again from zero.
- The app asks for no permissions and keeps all data on the device.

[Unreleased]: #unreleased
[0.2.0]: #020---2026-12-04
[0.1.0]: #010---2026-12-02
