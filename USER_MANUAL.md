# Schrodinger's Note User Manual

## Your notes and saved work

- Write a topic and the problem you got wrong, then choose **Log mistake**.
- Your own notes, corrections, reflections, attached-photo paths, review counts, fixed status, and XP are saved automatically on this device.
- On the welcome screen, choose **Continue with saved notes** when saved notes are available. Your saved notes and review progress are restored when the app starts.
- **Load demo notes** adds temporary examples for trying the app. Unedited demo notes are not saved and will be gone the next time you open the app. If you edit one and choose **Save changes**, that edited note is saved as your own.
- The **Undo** button removes the latest note added during the current app session.
- Chat history and the exact card you were viewing are not saved. In Review mode, scroll the answer area to see long solutions; click an attached photo to open a larger viewer, where **Actual size** and **Fit window** let you inspect it. Attached photos remain at their original file locations, so moving or deleting a photo can make it unavailable.

The notebook data is stored locally in `.schrodingers-note/notebook.json` inside your user home folder. It is not uploaded by the app.

## Editing and deleting

1. Search for a note in **Search & edit** and select it.
2. Change its fields and choose **Save changes** to keep your edits.
3. Choose **Delete selected** only when you want to remove that selected note. Schrödinger will confirm which note you chose; choose **Keep note** to cancel or **Delete note** to proceed.

## Review

- Use **Review mode** or **Recall Lab** to practice saved notes.
- Mark a note fixed when you remember it; review results and XP are saved automatically.
- Use **How to use** in the app for the guided walkthrough. Schrödinger switches tabs for you as the steps move through Review mode, Recall Lab, Chat, and Notebook; use **Back** to return to the previous section.

## Data structures

Saving to a local JSON file is persistence, not a new data-structure algorithm. The app still uses its singly linked list for notes, linked FIFO queue for review, and array-backed stack for Undo.
