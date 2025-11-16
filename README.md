# Grouper – Auto Organizer for Downloads Folder

Grouper is a small Java utility that automatically organizes your `Downloads` folder:

- **Moves existing files** into categorized subfolders (Photos, Music, Videos, etc.).
- **Watches for new downloads** and instantly moves them to the right folder based on file extension.

No GUI, no nonsense – just a background utility that keeps your `Downloads` from turning into a junkyard.

---

## How It Works

When you run the program:

1. It scans your `Downloads` folder.
2. For each file, it checks the extension and moves it into the mapped folder.
3. After cleaning existing files, it **watches the folder**.
4. Whenever a new file is downloaded, it:
   - Waits a bit so the browser finishes downloading.
   - Checks the file extension.
   - Moves it to the correct subfolder.

---

## Folder Mapping

By default, these extensions are handled:

```java
// Images
".jpg", ".jpeg", ".png", ".gif"      -> "Photos"

// Music
".mp3", ".wav", ".flac"             -> "Music"

// Videos
".mp4", ".mkv", ".avi"              -> "Videos"

// Documents / PDFs
".pdf"                              -> "PDFs"
".doc", ".docx",
".ppt", ".pptx",
".xls", ".xlsx"                     -> "Documents"

// Archives
".zip", ".rar", ".7z"               -> "Archives"

// Applications
".exe", ".msi", ".apk"              -> "Applications"
