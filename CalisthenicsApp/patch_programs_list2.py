import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/ui/programs/ProgramsListScreen.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """        background = {
            val direction = dismissState.dismissDirection ?: return@SwipeToDismiss
            val color = when (direction) {
                DismissDirection.StartToEnd -> Color.Blue.copy(alpha = 0.5f) // Edit
                DismissDirection.EndToStart -> Color.Red.copy(alpha = 0.5f) // Delete
            }
            val alignment = when (direction) {
                DismissDirection.StartToEnd -> Alignment.CenterStart
                DismissDirection.EndToStart -> Alignment.CenterEnd
            }
            val icon = when (direction) {
                DismissDirection.StartToEnd -> Icons.Default.Edit
                DismissDirection.EndToStart -> Icons.Default.Delete
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                Icon(icon, contentDescription = null, tint = Color.White)
            }
        },"""

good_text = """        background = {
            val direction = dismissState.dismissDirection
            val color by androidx.compose.animation.animateColorAsState(
                when (dismissState.targetValue) {
                    DismissValue.Default -> Color.Transparent
                    DismissValue.DismissedToEnd -> NeonLime
                    DismissValue.DismissedToStart -> Color(0xFFFF5252)
                }, label = ""
            )
            val alignment = when (direction) {
                DismissDirection.StartToEnd -> Alignment.CenterStart
                DismissDirection.EndToStart -> Alignment.CenterEnd
                else -> Alignment.Center
            }
            val icon = when (direction) {
                DismissDirection.StartToEnd -> Icons.Default.Edit
                DismissDirection.EndToStart -> Icons.Default.Delete
                else -> Icons.Default.Delete
            }
            val iconColor = when (direction) {
                DismissDirection.StartToEnd -> DarkBackground
                DismissDirection.EndToStart -> Color.White
                else -> Color.White
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                Icon(icon, contentDescription = null, tint = iconColor)
            }
        },"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed ProgramsListScreen background!")
else:
    print("Not found ProgramsListScreen background")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

