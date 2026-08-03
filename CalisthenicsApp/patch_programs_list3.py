import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/ui/programs/ProgramsListScreen.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """    val dismissState = rememberDismissState(
        confirmValueChange = {
            when (it) {
                DismissValue.DismissedToEnd -> { // StartToEnd (Swipe right) -> Edit
                    onEdit()
                    false
                }
                DismissValue.DismissedToStart -> { // EndToStart (Swipe left) -> Delete
                    onDelete()
                    false
                }
                else -> false
            }
        }
    )"""

good_text = """    val haptic = LocalHapticFeedback.current
    val dismissState = rememberDismissState(
        confirmValueChange = {
            when (it) {
                DismissValue.DismissedToEnd -> { // StartToEnd (Swipe right) -> Edit
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onEdit()
                    false
                }
                DismissValue.DismissedToStart -> { // EndToStart (Swipe left) -> Delete
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDelete()
                    true
                }
                else -> false
            }
        }
    )"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed ProgramsListScreen dismissState!")
else:
    print("Not found ProgramsListScreen dismissState")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

