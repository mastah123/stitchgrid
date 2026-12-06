# Testing

## Automated tests

```
gradle testDebugUnitTest
```

Unit tests cover the data model, the cell and JSON codecs, validation rules, progress bits, entity mapping, and repository logic (using an in-memory fake of the database).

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
- [ ] Tapping a card opens its details (craft, size, stitches, progress, created, last changed).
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
